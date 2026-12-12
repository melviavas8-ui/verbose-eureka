package daamky.ua.api.module.impl.visual;

import java.awt.Color;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

import daamky.ua.api.events.annotation.SubscribeEvent;
import daamky.ua.api.events.impl.AttackEvent;
import daamky.ua.api.events.impl.TickEvent;
import daamky.ua.api.events.impl.WorldRenderEvent;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.impl.combat.AuraModule;
import net.minecraft.world.entity.LivingEntity;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ColorSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.MultiModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;

/**
 * Daamky settings bridge for the bundled Pulse Kill Effect 1.0.22 runtime.
 * The original KillEffect module is intentionally not referenced or modified.
 */
public final class NewKillEffect extends Module {
    private static final String PULSE_CLIENT = "local.killeffect.KillEffectClient";
    private static NewKillEffect instance;
    private final EyeLaserKillEffect eyeLasers = new EyeLaserKillEffect();

    private final ModeSetting effect = this.register(new ModeSetting(
            "Effect", "Pulse kill-effect animation.", "Shahed",
            "Lightning", "Shockwave", "Spirit", "Burn", "Freeze", "Singularity",
            "Prison Realm", "Shahed", "Kneel", "Knockout", "Throw", "Telekinesis", "Eye Lasers"
    ));
    private final MultiModeSetting targets = this.register(new MultiModeSetting(
            "Targets", "Entity types that can trigger the effect.",
            new String[]{"Players", "Mobs", "Animals"}, "Players", "Mobs", "Animals"
    ));
    private final BooleanSetting requireNetherite = this.register(new BooleanSetting(
            "Require Netherite", "Only trigger on players wearing netherite armor.", false
    ));
    private final BooleanSetting sounds = this.register(new BooleanSetting(
            "Sounds", "Enable Pulse effect sounds.", true
    ));
    private final NumberSetting volume = this.register(new NumberSetting(
            "Volume", "Effect sound volume.", 80.0, 0.0, 100.0, 1.0
    ));
    private final ModeSetting colorMode = this.register(new ModeSetting(
            "Color Mode", "Automatic mode color or a custom color.", "Automatic", "Automatic", "Custom"
    ));
    private final ColorSetting color = this.register(new ColorSetting(
            "Color", "Primary effect color.", new Color(255, 255, 255, 255)
    ));
    private final ColorSetting starColor = this.register(new ColorSetting(
            "Star Color", "Accent color used by the star-burst effect.", new Color(255, 219, 128, 255)
    ));
    private final BooleanSetting starBurst = this.register(new BooleanSetting(
            "Star Burst", "Enable the additional star-burst animation.", false
    ));
    private final ModeSetting shahedPaint = this.register(new ModeSetting(
            "Shahed Paint", "Paint variant used by the Shahed scene.", "Gray", "Gray", "Black"
    ));
    private final NumberSetting laserGuySize = this.register(new NumberSetting(
            "Guy Size", "Height of the flying guy in blocks.", 2.6, 1.2, 5.0, 0.1
    ));
    private final BooleanSetting laserSparks = this.register(new BooleanSetting(
            "Sparks", "Sparks flying off the burning target.", true
    ));
    private final BooleanSetting debug = this.register(new BooleanSetting(
            "Debug", "Write Pulse diagnostic messages to the log.", false
    ));

    public NewKillEffect() {
        super("New Kill Effect", "Pulse kill effects integrated into Daamky.", ModuleCategory.VISUAL);
        instance = this;

        this.requireNetherite.visibleWhen(() -> this.targets.isSelected("Players"));
        this.volume.visibleWhen(this.sounds::getValue);
        this.color.visibleWhen(() -> this.colorMode.is("Custom"));
        this.starColor.visibleWhen(this.starBurst::getValue);
        this.starBurst.visibleWhen(() -> this.effect.is("Shahed"));
        this.shahedPaint.visibleWhen(() -> this.effect.is("Shahed"));
        this.laserGuySize.visibleWhen(() -> this.effect.is("Eye Lasers"));
        this.laserSparks.visibleWhen(() -> this.effect.is("Eye Lasers"));

        this.effect.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.targets.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.requireNetherite.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.sounds.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.volume.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.colorMode.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.color.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.starColor.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.starBurst.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.shahedPaint.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
        this.debug.addListener((setting, oldValue, newValue) -> this.syncPulseConfig());
    }

    @Override
    protected void onEnable() {
        this.syncPulseConfig();
    }

    @Override
    protected void onDisable() {
        this.syncPulseConfig();
        clearPulseEffects();
        this.eyeLasers.clear();
    }

    @Override
    public void onTick(net.minecraft.client.Minecraft client) {
        // Keeps the bundled runtime controlled by the Daamky module state.
        this.syncPulseConfig();
    }

    // ---- Eye Lasers (Daamky's own effect; the bundled Pulse runtime stays disabled while it is selected) ----

    private boolean eyeLasersActive() {
        return this.isEnabled() && this.effect.is("Eye Lasers");
    }

    @SubscribeEvent
    private void onEyeLaserAttack(AttackEvent event) {
        if (this.eyeLasersActive() && event.getTarget() instanceof LivingEntity target && this.laserTargetAllowed(target)) {
            this.eyeLasers.onAttack(target);
        }
    }

    @SubscribeEvent
    private void onEyeLaserTick(TickEvent.Post event) {
        if (!this.eyeLasersActive()) {
            return;
        }

        LivingEntity auraTarget = AuraModule.target;
        if (auraTarget != null && auraTarget.isAlive() && this.laserTargetAllowed(auraTarget)) {
            this.eyeLasers.onAttack(auraTarget);
        }

        this.eyeLasers.tick(mc, this.sounds.getValue(), this.volume.getFloat() / 100.0F);
    }

    @SubscribeEvent
    private void onEyeLaserRender(WorldRenderEvent event) {
        if (this.eyeLasersActive()) {
            int rgb = this.colorMode.is("Custom") ? this.color.getValue().getRGB() : 0xFF3030;
            this.eyeLasers.render(mc, event, rgb, this.laserGuySize.getFloat(), this.laserSparks.getValue());
        }
    }

    private boolean laserTargetAllowed(LivingEntity target) {
        return EyeLaserKillEffect.matches(
            mc, target, this.targets.isSelected("Players"), this.targets.isSelected("Mobs"), this.targets.isSelected("Animals")
        );
    }

    /** Called by the bridge mixin after Pulse has loaded its configuration. */
    public static void onPulseInitialized() {
        NewKillEffect module = instance;
        if (module == null) {
            setPulseEnabled(false);
            clearPulseEffects();
            return;
        }
        module.syncPulseConfig();
    }

    private void syncPulseConfig() {
        try {
            Class<?> clientClass = Class.forName(PULSE_CLIENT);
            Field instanceField = clientClass.getDeclaredField("instance");
            instanceField.setAccessible(true);
            Object pulseClient = instanceField.get(null);
            if (pulseClient == null) {
                return;
            }

            Field configField = clientClass.getDeclaredField("config");
            configField.setAccessible(true);
            Object config = configField.get(pulseClient);
            if (config == null) {
                return;
            }

            boolean own = this.effect.is("Eye Lasers");
            setField(config, "enabled", this.isEnabled() && !own);
            if (!own) {
                setField(config, "mode", enumValue("local.killeffect.EffectMode", this.effect.getValue().toUpperCase(Locale.ROOT).replace(' ', '_')));
            }
            setField(config, "targets", pulseTargets());
            setField(config, "requireNetherite", this.requireNetherite.getValue());
            setField(config, "sounds", this.sounds.getValue());
            setField(config, "volume", this.volume.getFloat() / 100.0f);
            setField(config, "starBurst", this.starBurst.getValue());
            setField(config, "shahedPaint", enumValue("local.killeffect.EffectConfig$ShahedPaint", this.shahedPaint.getValue().toUpperCase(Locale.ROOT)));
            setField(config, "color", this.colorMode.is("Custom") ? hex(this.color.getValue()) : "");
            setField(config, "starColor", hex(this.starColor.getValue()));
            setField(config, "debug", this.debug.getValue());
        } catch (ClassNotFoundException ignored) {
            // The nested Pulse mod has not been loaded yet; the initialization mixin retries.
        } catch (ReflectiveOperationException | RuntimeException exception) {
            System.err.println("[Daamky] Could not sync New Kill Effect settings: " + exception.getMessage());
        }
    }

    private EnumSet<?> pulseTargets() throws ReflectiveOperationException {
        Class<?> targetClass = Class.forName("local.killeffect.EffectConfig$Target");
        @SuppressWarnings({"rawtypes", "unchecked"})
        EnumSet targets = EnumSet.noneOf((Class<? extends Enum>) targetClass);
        if (this.targets.isSelected("Players")) {
            targets.add(enumValue(targetClass, "PLAYERS"));
        }
        if (this.targets.isSelected("Mobs")) {
            targets.add(enumValue(targetClass, "MOBS"));
        }
        if (this.targets.isSelected("Animals")) {
            targets.add(enumValue(targetClass, "ANIMALS"));
        }
        return targets;
    }

    private static Object enumValue(String className, String name) throws ReflectiveOperationException {
        return enumValue(Class.forName(className), name);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object enumValue(Class<?> enumClass, String name) {
        return Enum.valueOf((Class<? extends Enum>) enumClass.asSubclass(Enum.class), name);
    }

    private static void setField(Object owner, String name, Object value) throws ReflectiveOperationException {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(owner, value);
    }

    private static String hex(Color color) {
        return String.format(Locale.ROOT, "#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }

    private static void setPulseEnabled(boolean enabled) {
        try {
            Class<?> clientClass = Class.forName(PULSE_CLIENT);
            Field instanceField = clientClass.getDeclaredField("instance");
            instanceField.setAccessible(true);
            Object pulseClient = instanceField.get(null);
            if (pulseClient == null) {
                return;
            }
            Field configField = clientClass.getDeclaredField("config");
            configField.setAccessible(true);
            Object config = configField.get(pulseClient);
            if (config != null) {
                setField(config, "enabled", enabled);
            }
        } catch (ReflectiveOperationException ignored) {
        }
    }

    private static void clearPulseEffects() {
        try {
            Class<?> clientClass = Class.forName(PULSE_CLIENT);
            Field instanceField = clientClass.getDeclaredField("instance");
            instanceField.setAccessible(true);
            Object pulseClient = instanceField.get(null);
            if (pulseClient == null) {
                return;
            }

            Field levelField = clientClass.getDeclaredField("trackedLevel");
            levelField.setAccessible(true);
            Object level = levelField.get(pulseClient);

            Field effectsField = clientClass.getDeclaredField("effects");
            effectsField.setAccessible(true);
            Object effectsObject = effectsField.get(pulseClient);
            if (effectsObject instanceof Deque<?> effects) {
                if (level != null) {
                    for (Object effect : new ArrayList<>(effects)) {
                        for (Method method : effect.getClass().getDeclaredMethods()) {
                            if (method.getName().equals("clear") && method.getParameterCount() == 1) {
                                try {
                                    method.setAccessible(true);
                                    method.invoke(effect, level);
                                } catch (ReflectiveOperationException ignored) {
                                }
                                break;
                            }
                        }
                    }
                }
                effects.clear();
            }

            Field renderEffects = clientClass.getDeclaredField("renderEffects");
            renderEffects.setAccessible(true);
            renderEffects.set(null, List.of());
            clearMap(clientClass, pulseClient, "recentHits");
            clearMap(clientClass, pulseClient, "triggeredDeaths");
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    private static void clearMap(Class<?> ownerClass, Object owner, String name) throws ReflectiveOperationException {
        Field field = ownerClass.getDeclaredField(name);
        field.setAccessible(true);
        Object value = field.get(owner);
        if (value instanceof java.util.Map<?, ?> map) {
            map.clear();
        }
    }
}
