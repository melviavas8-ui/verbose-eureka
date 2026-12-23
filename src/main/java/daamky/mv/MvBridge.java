package daamky.mv;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import daamky.gui.Modules;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.module.ModuleManager;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ColorSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.api.settings.impl.StringSetting;
import daamky.ua.manager.Manager;
import java.awt.Color;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.core.Feature;
import ru.morevisuals.core.FeatureRegistry;
import ru.morevisuals.loader.MvHooks;

/**
 * Exposes every MoreVisuals feature as a Daamky module, so all ClickGUI styles can toggle and
 * configure it. MoreVisuals' own config stays the source of truth for its values.
 */
public final class MvBridge {
    private static final Map<String, Runnable> PULL = new HashMap<>();
    private static boolean syncing;

    private MvBridge() {
    }

    public static void install(FeatureRegistry registry, ConfigManager config) {
        try {
            Manager manager = Manager.getInstance();
            if (manager == null || manager.getModuleManager() == null) return;
            ModuleManager modules = manager.getModuleManager();

            firstHudSetup(registry, config);

            JsonObject en = lang("en_us");
            JsonObject ru = lang("ru_ru");
            Set<String> taken = new HashSet<>();
            for (Module m : modules.getModules()) taken.add(norm(m.getName()));

            for (Feature feature : registry.b()) {
                String id = feature.featureId();
                if (id.equals("ui.main_menu") || id.contains("kill")) continue;
                try {
                    String name = text(en, "morevisuals.feature." + id, pretty(id.substring(id.indexOf('.') + 1)));
                    if (duplicate(taken, name, id)) name = name + " New";
                    while (modules.getByName(name).isPresent()) name = name + " New";
                    String desc = text(ru, "morevisuals.feature." + id + ".desc", text(ru, "morevisuals.feature." + id, name));
                    modules.register(new MvModule(name, desc, category(id), registry, config, id, en, ru));
                } catch (Throwable t) {
                    System.err.println("[Daamky] module bridge failed for " + id + ": " + t);
                }
            }

            if (modules.getByName("MV Settings").isEmpty()) {
                modules.register(new MvOpener());
            }

            // MoreVisuals -> Daamky: reflect changes made in the MoreVisuals screens.
            config.c(setting -> {
                Runnable pull = PULL.get(setting.ce);
                if (pull != null) sync(pull);
            });

            // Daamky's config was loaded before these modules existed: load again so their binds return.
            manager.getConfigManager().loadAll();
            Modules.bindToTarget(modules);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    /** One time: exiled draws the MoreVisuals HUD, so its basic widgets start enabled. */
    private static void firstHudSetup(FeatureRegistry registry, ConfigManager config) {
        SettingTypes.BooleanSetting done = (SettingTypes.BooleanSetting) config.a_method105(
                new SettingTypes.BooleanSetting("system.daamky_hud_v1", false));
        if ((Boolean) done.a()) return;
        for (String id : new String[]{"hud.watermark", "hud.armor", "hud.effects", "hud.target"}) {
            if (registry.b(id) != null) registry.g(id, true);
        }
        done.a_method80(true);
    }

    static void sync(Runnable r) {
        if (syncing) return;
        syncing = true;
        try {
            r.run();
        } catch (Throwable t) {
            System.err.println("[Daamky] module bridge sync failed: " + t);
        } finally {
            syncing = false;
        }
    }

    private static ModuleCategory category(String id) {
        if (id.contains("sprint")) return ModuleCategory.MOVEMENT;
        String group = id.substring(0, Math.max(0, id.indexOf('.')));
        return switch (group) {
            case "combat" -> ModuleCategory.COMBAT;
            case "player" -> ModuleCategory.PLAYER;
            case "ui", "system" -> ModuleCategory.MISC;
            default -> ModuleCategory.VISUAL;
        };
    }

    private static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private static boolean duplicate(Set<String> taken, String name, String id) {
        String tail = norm(id.substring(id.indexOf('.') + 1));
        if (taken.contains(norm(name)) || taken.contains(tail)) return true;
        if (tail.contains("bright")) return taken.contains("fullbright");
        if (tail.contains("particle")) return taken.contains("particles");
        if (tail.contains("freelook")) return taken.contains("freelook");
        if (tail.contains("jump")) return taken.contains("jumpcircles") || taken.contains("jumpcircle");
        if (tail.contains("trail")) return taken.contains("dashtrail");
        if (tail.contains("swing")) return taken.contains("swinganimation");
        return false;
    }

    private static JsonObject lang(String code) {
        try (InputStream in = MvBridge.class.getResourceAsStream("/assets/morevisuals/lang/" + code + ".json")) {
            if (in == null) return new JsonObject();
            try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(r).getAsJsonObject();
            }
        } catch (Exception e) {
            return new JsonObject();
        }
    }

    private static String text(JsonObject o, String key, String fallback) {
        return o.has(key) ? o.get(key).getAsString() : fallback;
    }

    private static String pretty(String raw) {
        StringBuilder b = new StringBuilder();
        for (String part : raw.toLowerCase(Locale.ROOT).split("[_.]")) {
            if (part.isEmpty()) continue;
            if (b.length() > 0) b.append(' ');
            b.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return b.toString();
    }

    /** Opens the MoreVisuals screen (HUD layout editor and extra options) in any GUI style. */
    private static final class MvOpener extends Module {
        MvOpener() {
            super("MV Settings", "Редактор HUD и дополнительные настройки", ModuleCategory.MISC);
        }

        @Override
        public boolean shouldRestoreEnabledState() {
            return false;
        }

        @Override
        protected void onEnable() {
            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                setEnabled(false);
                MvHooks.key.pressed("atelier");
            });
        }
    }

    private static final class MvModule extends Module {
        private final FeatureRegistry registry;
        private final String id;

        MvModule(String name, String desc, ModuleCategory category, FeatureRegistry registry, ConfigManager config,
                 String id, JsonObject en, JsonObject ru) {
            super(name, desc, category);
            this.registry = registry;
            this.id = id;

            List<ru.morevisuals.config.Setting> own = new ArrayList<>();
            for (ru.morevisuals.config.Setting s : config.a()) {
                if (s.ce.startsWith(id + ".") && !s.ce.equals(id + ".enabled") && !s.ce.equals(id + ".key")) own.add(s);
            }
            Map<String, Integer> names = new LinkedHashMap<>();
            for (ru.morevisuals.config.Setting s : own) {
                String key = "morevisuals.setting." + s.ce;
                String label = text(en, key, pretty(s.ce.substring(id.length() + 1)));
                int n = names.merge(label, 1, Integer::sum);
                if (n > 1) label = label + " " + n;
                add(s, label, text(ru, key, label), key, en);
            }

            PULL.put(id + ".enabled", () -> setEnabled(registry.l(id)));
            sync(() -> setEnabled(registry.l(id)));
        }

        private void add(ru.morevisuals.config.Setting s, String label, String desc, String key, JsonObject en) {
            if (s instanceof SettingTypes.BooleanSetting) {
                BooleanSetting d = register(new BooleanSetting(label, desc, (Boolean) s.a()));
                d.addListener((x, o, n) -> sync(() -> s.a_method80(n)));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue((Boolean) s.a()));
            } else if (s instanceof SettingTypes.FloatSetting f) {
                double step = f.bl > 0f ? f.bl : Math.max(0.001, (f.r - f.ul) / 100.0);
                NumberSetting d = register(new NumberSetting(label, desc, ((Float) s.a()), f.ul, f.r, step));
                d.addListener((x, o, n) -> sync(() -> s.a_method80(n.floatValue())));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue((double) (Float) s.a()));
            } else if (s instanceof SettingTypes.EnumSetting e) {
                Enum[] values = e.options();
                String[] modes = new String[values.length];
                for (int i = 0; i < values.length; i++) {
                    String raw = values[i].name().toLowerCase(Locale.ROOT);
                    modes[i] = text(en, key + "." + raw, pretty(raw));
                }
                ModeSetting d = register(new ModeSetting(label, desc, modes[((Enum) s.a()).ordinal()], modes));
                d.addListener((x, o, n) -> sync(() -> {
                    for (int i = 0; i < modes.length; i++) {
                        if (modes[i].equals(n)) {
                            s.a_method80(values[i]);
                            break;
                        }
                    }
                }));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue(modes[((Enum) s.a()).ordinal()]));
            } else if (s instanceof SettingTypes.ColorSetting) {
                ColorSetting d = register(new ColorSetting(label, desc, new Color((Integer) s.a(), true)));
                d.addListener((x, o, n) -> sync(() -> s.a_method80(n.getRGB())));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue(new Color((Integer) s.a(), true)));
            } else if (s instanceof SettingTypes.ColorChoiceSetting c) {
                ColorSetting d = register(new ColorSetting(label, desc, new Color(c.f())));
                d.addListener((x, o, n) -> sync(() -> c.d(n.getRGB() & 0xFFFFFF)));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue(new Color(c.f())));
            } else if (s instanceof SettingTypes.StringSetting t) {
                StringSetting d = register(new StringSetting(label, desc, (String) s.a(), t.mj));
                d.addListener((x, o, n) -> sync(() -> s.a_method80(n)));
                d.visibleWhen(s::bq);
                PULL.put(s.ce, () -> d.setValue((String) s.a()));
            }
        }

        @Override
        public boolean shouldRestoreEnabledState() {
            return false;
        }

        @Override
        protected void onEnable() {
            sync(() -> registry.g(id, true));
        }

        @Override
        protected void onDisable() {
            sync(() -> registry.g(id, false));
        }
    }
}
