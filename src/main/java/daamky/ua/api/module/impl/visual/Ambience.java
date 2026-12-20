package daamky.ua.api.module.impl.visual;

import daamky.ua.api.events.annotation.SubscribeEvent;
import daamky.ua.api.events.impl.PacketEvent;
import daamky.ua.api.events.impl.TickEvent;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.module.impl.visual.WorldSeason;
import daamky.ua.api.module.impl.visual.WorldTweaksEffects;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ColorSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.utils.render.post.heavenlywrath.HeavenlyWrathWorldRenderer;
import daamky.ua.utils.render.world.blackhole.BlackHoleSettings;
import daamky.ua.utils.render.world.blackhole.BlackHoleSkyRenderer;
import java.awt.Color;
import java.time.LocalDate;
import java.util.Random;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

public class Ambience
extends Module {
    private static Ambience instance;
    private final ModeSetting mode = this.register(new ModeSetting("Mode", "World time mode.", "Day", "Day", "Midday", "Night", "Midnight", "Custom"));
    private final NumberSetting customTime = this.register(new NumberSetting("Time", "Custom day time.", 1000.0, 0.0, 24000.0, 100.0));
    private final ModeSetting weather = this.register(new ModeSetting("Weather", "Client weather override.", "Sunny", "Sunny", "Auto", "Rain", "Thunder", "Snow", "Fog"));
    private final NumberSetting weatherIntensity = this.register(new NumberSetting("Precipitation Intensity", "Controls the strength of client-side rain and snow.", 100.0, 0.0, 100.0, 5.0));
    private final NumberSetting rainIntensity = this.register(new NumberSetting("Rain Intensity", "Strength of the downpour: lens droplets, wetness and rain haze.", 100.0, 0.0, 200.0, 5.0));
    private final ModeSetting snowStyle = this.register(new ModeSetting("Snow Style", "Choose the snow fall profile.", "Falling", "Falling", "Blizzard"));
    private final NumberSetting autoInterval = this.register(new NumberSetting("Auto Interval", "Minutes between automatic weather changes.", 8.0, 2.0, 60.0, 1.0));
    private final NumberSetting windStrength = this.register(new NumberSetting("Wind", "Wind strength for leaves, petals and snow.", 100.0, 0.0, 250.0, 10.0));
    private final NumberSetting windDirection = this.register(new NumberSetting("Wind Direction", "Wind direction in degrees.", 315.0, 0.0, 345.0, 15.0));
    private final BooleanSetting storm = this.register(new BooleanSetting("Storm Sounds", "Distant thunder during thunderstorms.", true));
    private final NumberSetting fogRange = this.register(new NumberSetting("Fog Range", "Visibility distance in Fog weather.", 40.0, 12.0, 160.0, 4.0));
    private final NumberSetting mist = this.register(new NumberSetting("Mist", "How white the Fog weather looks.", 100.0, 0.0, 200.0, 5.0));
    private final NumberSetting haze = this.register(new NumberSetting("Haze", "Warm haze in Fog weather.", 100.0, 0.0, 200.0, 5.0));
    private final BooleanSetting seasons = this.register(new BooleanSetting("Seasons", "Seasonal foliage colors, particles and daylight tint.", false));
    private final ModeSetting seasonMode = this.register(new ModeSetting("Season", "Season to display.", "Autumn", "Winter", "Spring", "Summer", "Autumn", "Calendar", "Cycle"));
    private final NumberSetting seasonCycle = this.register(new NumberSetting("Season Cycle", "Minutes per season in Cycle mode.", 20.0, 2.0, 120.0, 1.0));
    private final BooleanSetting seasonFoliage = this.register(new BooleanSetting("Season Foliage", "Tint grass and leaves by season.", true));
    private final BooleanSetting seasonLeaves = this.register(new BooleanSetting("Falling Leaves", "Falling leaves in autumn, petals in spring, snowflakes in winter.", true));
    private final BooleanSetting seasonFireflies = this.register(new BooleanSetting("Fireflies", "Fireflies on summer nights.", true));
    private final BooleanSetting seasonPollen = this.register(new BooleanSetting("Pollen", "Floating pollen in spring and summer.", true));
    private final BooleanSetting seasonDaylight = this.register(new BooleanSetting("Season Daylight", "Seasonal tint of the fog and horizon.", true));
    private final NumberSetting seasonDensity = this.register(new NumberSetting("Season Density", "Amount of season particles.", 100.0, 10.0, 300.0, 10.0));
    private final BooleanSetting seasonGround = this.register(new BooleanSetting("Season Ground", "Snow cover on grass and leaves in winter.", true));
    private final NumberSetting snowCover = this.register(new NumberSetting("Snow Cover", "How white grass and leaves get in snow, 100 = fully white.", 70.0, 0.0, 100.0, 5.0));
    private final NumberSetting saturation = this.register(new NumberSetting("Saturation", "World saturation multiplier offset.", 0.0, -1.0, 1.0, 0.05));
    private final NumberSetting brightness = this.register(new NumberSetting("Brightness", "World brightness offset.", 0.0, -1.0, 1.0, 0.05));
    private final NumberSetting light = this.register(new NumberSetting("Light", "World light boost, 0 = as in game.", 0.0, 0.0, 100.0, 5.0));
    private final NumberSetting colors = this.register(new NumberSetting("Colors", "World color strength, 100 = as in game.", 100.0, 0.0, 200.0, 5.0));
    private final BooleanSetting customFog = this.register(new BooleanSetting("Custom Fog", "Use custom fog color.", false));
    private final ColorSetting customFogColor = this.register(new ColorSetting("Fog Color", "Custom fog color.", new Color(247, 133, 255)));
    private final NumberSetting customFogDensity = this.register(new NumberSetting("Fog Density", "Custom fog thickness.", 2.0, 0.1, 8.0, 0.1));
    private final NumberSetting fogDistance = this.register(new NumberSetting("Fog Distance", "Visibility distance with Custom Fog.", 80.0, 10.0, 255.0, 5.0));
    private final BooleanSetting hideClouds = this.register(new BooleanSetting("No Clouds", "Hide vanilla clouds.", false));
    private final NumberSetting cloudDensity = this.register(new NumberSetting("Cloud Density", "Cloud opacity, 100 = as in game.", 100.0, 0.0, 100.0, 5.0));
    private final NumberSetting starBrightness = this.register(new NumberSetting("Star Brightness", "Star brightness, 100 = as in game.", 100.0, 0.0, 200.0, 5.0));
    private final BooleanSetting customSky = this.register(new BooleanSetting("Custom Sky", "Use shader sky waves.", true));
    private final ModeSetting customSkyMode = this.register(new ModeSetting("Sky Mode", "Custom sky shader style.", "Aurora", "Aurora", "Nebula", "Green Fog", "Galaxy", "Sakura", "Solar System", "Winter", "Void", "Prism", "Storm", "Heavenly Wrath", "Black Hole"));
    private final ColorSetting customSkyColor = this.register(new ColorSetting("Sky Color", "Base color for shader sky waves.", new Color(174, 55, 62, 255)));
    private final NumberSetting customSkySpeed = this.register(new NumberSetting("Sky Speed", "Shader sky animation speed.", 0.45, 0.05, 2.0, 0.05));
    private final NumberSetting customSkyIntensity = this.register(new NumberSetting("Sky Intensity", "Shader sky brightness and contrast.", 1.0, 0.2, 2.5, 0.05));
    private final BooleanSetting heavenlyWorldEffects = this.register(new BooleanSetting("World Lighting", "Tint terrain and cast moving cloud shadows in Heavenly Wrath mode.", true));
    private final NumberSetting heavenlyShadowStrength = this.register(new NumberSetting("Cloud Shadows", "Strength of moving shadows on terrain.", 0.62, 0.0, 1.0, 0.02));
    private final NumberSetting blackHoleOpacity = this.register(new NumberSetting("Black Hole Opacity", "How much of the vanilla sky is replaced.", 1.0, 0.0, 1.0, 0.02));
    private final NumberSetting blackHoleSize = this.register(new NumberSetting("Black Hole Size", "Apparent size of the black hole.", 1.35, 0.35, 2.5, 0.05));
    private final NumberSetting blackHoleBearing = this.register(new NumberSetting("Black Hole Bearing", "Compass direction of the black hole.", 0.0, 0.0, 360.0, 1.0));
    private final NumberSetting blackHoleElevation = this.register(new NumberSetting("Black Hole Elevation", "Height above the horizon.", 12.0, -20.0, 70.0, 1.0));
    private final NumberSetting blackHoleSpin = this.register(new NumberSetting("Black Hole Spin", "Accretion disk animation speed.", 1.0, 0.0, 4.0, 0.05));
    private final NumberSetting blackHoleBrightness = this.register(new NumberSetting("Black Hole Brightness", "Accretion disk brightness.", 1.0, 0.2, 3.0, 0.05));
    private final ColorSetting blackHoleInnerColor = this.register(new ColorSetting("Black Hole Inner", "Inner accretion disk color.", new Color(255, 246, 214)));
    private final ColorSetting blackHoleOuterColor = this.register(new ColorSetting("Black Hole Outer", "Outer accretion disk color.", new Color(255, 92, 16)));
    private final ColorSetting blackHoleSpaceColor = this.register(new ColorSetting("Black Hole Space", "Space background color.", new Color(26, 10, 24)));
    private static final long START_MILLIS;
    private long autoBucket = Long.MIN_VALUE;
    private String autoWeather = "Sunny";
    private int seasonSignature = Integer.MIN_VALUE;
    private float snowLevel;
    private int snowStep;
    private boolean weatherOverrideActive;
    private boolean cachedServerRaining;
    private float cachedServerRainLevel;
    private float cachedServerThunderLevel;
    private ClientLevel weatherSnapshotLevel;
    private final Random lightningRandom = new Random();
    private long nextLightningAt;
    private long lightningStartAt;
    private float lightningSeed;
    private float lensWetness;
    private boolean lensWipeActive;
    private long lensWipeStartMs;
    private long lensWipeDurationMs = 520L;
    private float lensWipeStartX;
    private float lensWipeStartY;
    private float lensWipeDirX = 1.0f;
    private float lensWipeDirY;
    private float lensWipeStrength;
    private long lensLastWipeMs;
    private long lensLastSwingMs;
    private long lensLastJumpMs;
    private boolean lensSwingPending;
    private boolean lensWipeFlip;
    private final Random lensRandom = new Random();

    public Ambience() {
        super("World Tweaks", "Client-side weather, seasons, sky and world atmosphere.", ModuleCategory.WORLD);
        this.customTime.visibleWhen(() -> this.mode.is("Custom"));
        this.weatherIntensity.visibleWhen(() -> !this.weather.is("Sunny") && !this.weather.is("Fog"));
        this.rainIntensity.visibleWhen(() -> this.weather.is("Rain") || this.weather.is("Thunder") || this.weather.is("Auto"));
        this.autoInterval.visibleWhen(() -> this.weather.is("Auto"));
        this.storm.visibleWhen(() -> this.weather.is("Thunder") || this.weather.is("Auto"));
        this.fogRange.visibleWhen(() -> this.weather.is("Fog") || this.weather.is("Auto"));
        this.mist.visibleWhen(() -> this.weather.is("Fog") || this.weather.is("Auto"));
        this.haze.visibleWhen(() -> this.weather.is("Fog") || this.weather.is("Auto"));
        this.seasonMode.visibleWhen(this.seasons::getValue);
        this.seasonCycle.visibleWhen(() -> (Boolean)this.seasons.getValue() != false && this.seasonMode.is("Cycle"));
        this.seasonFoliage.visibleWhen(this.seasons::getValue);
        this.seasonLeaves.visibleWhen(this.seasons::getValue);
        this.seasonFireflies.visibleWhen(this.seasons::getValue);
        this.seasonPollen.visibleWhen(this.seasons::getValue);
        this.seasonDaylight.visibleWhen(this.seasons::getValue);
        this.seasonDensity.visibleWhen(this.seasons::getValue);
        this.seasonGround.visibleWhen(this.seasons::getValue);
        this.snowCover.visibleWhen(() -> (Boolean)this.seasons.getValue() != false || this.weather.is("Snow") || this.weather.is("Auto"));
        this.fogDistance.visibleWhen(this.customFog::getValue);
        this.snowStyle.visibleWhen(() -> this.weather.is("Snow") || this.weather.is("Auto"));
        this.customFogColor.visibleWhen(this.customFog::getValue);
        this.customFogDensity.visibleWhen(this.customFog::getValue);
        this.customSkyMode.visibleWhen(this.customSky::getValue);
        this.customSkyColor.visibleWhen(() -> (Boolean)this.customSky.getValue() != false && !this.customSkyMode.is("Black Hole"));
        this.customSkySpeed.visibleWhen(() -> (Boolean)this.customSky.getValue() != false && !this.customSkyMode.is("Black Hole"));
        this.customSkyIntensity.visibleWhen(() -> (Boolean)this.customSky.getValue() != false && !this.customSkyMode.is("Black Hole"));
        this.heavenlyWorldEffects.visibleWhen(this::isHeavenlyWrathModeSelected);
        this.heavenlyShadowStrength.visibleWhen(() -> this.isHeavenlyWrathModeSelected() && (Boolean)this.heavenlyWorldEffects.getValue() != false);
        this.blackHoleOpacity.visibleWhen(this::isBlackHoleModeSelected);
        this.blackHoleSize.visibleWhen(this::isBlackHoleModeSelected);
        this.blackHoleBearing.visibleWhen(this::isBlackHoleModeSelected);
        this.blackHoleElevation.visibleWhen(this::isBlackHoleModeSelected);
        this.blackHoleSpin.visibleWhen(this::isBlackHoleModeSelected);
        this.blackHoleBrightness.visibleWhen(this::isBlackHoleModeSelected);
        this.blackHoleInnerColor.visibleWhen(this::isBlackHoleModeSelected);
        this.blackHoleOuterColor.visibleWhen(this::isBlackHoleModeSelected);
        this.blackHoleSpaceColor.visibleWhen(this::isBlackHoleModeSelected);
        instance = this;
    }

    public static Ambience getInstance() {
        return instance;
    }

    public float getBrightnessValue() {
        float boost = this.light.getFloat() / 100.0f;
        float offset = this.brightness.getFloat();
        return boost > 0.005f ? Math.max(offset, boost) : offset;
    }

    public float getSaturationFactor() {
        return Math.clamp((1.0f + this.saturation.getFloat()) * (this.colors.getFloat() / 100.0f), 0.0f, 2.0f);
    }

    public boolean hasCustomFog() {
        return this.isEnabled() && (Boolean)this.customFog.getValue() != false;
    }

    public int getCustomFogColor() {
        return ((Color)this.customFogColor.getValue()).getRGB();
    }

    public float getCustomFogDensity() {
        return this.customFogDensity.getFloat();
    }

    public boolean shouldHideClouds() {
        return this.isEnabled() && ((Boolean)this.hideClouds.getValue() != false || this.hasBlackHoleSky() || this.hasWeatherSkyOverlay());
    }

    public boolean hasCustomSky() {
        return this.isEnabled() && (Boolean)this.customSky.getValue() != false && !this.customSkyMode.is("Black Hole");
    }

    public boolean hasBlackHoleSky() {
        return this.isEnabled() && (Boolean)this.customSky.getValue() != false && this.customSkyMode.is("Black Hole") && !BlackHoleSkyRenderer.isDisabledAfterError();
    }

    public boolean shouldHideVanillaSky() {
        return this.hasBlackHoleSky() && this.blackHoleOpacity.getFloat() >= 0.999f;
    }

    public void renderBlackHole(RenderTarget target, Matrix4fc projectionMatrix, Matrix4fc viewMatrix) {
        if (this.hasBlackHoleSky() && target != null && !(this.blackHoleOpacity.getFloat() <= 0.0f)) {
            BlackHoleSkyRenderer.render(target, projectionMatrix, viewMatrix, this.buildBlackHoleSettings());
        }
    }

    public int getCustomSkyColor() {
        return ((Color)this.customSkyColor.getValue()).getRGB();
    }

    public float getCustomSkySpeed() {
        return this.customSkySpeed.getFloat();
    }

    public float getCustomSkyIntensity() {
        return this.customSkyIntensity.getFloat();
    }

    public boolean hasHeavenlyWrathWorldEffects() {
        return this.isEnabled() && (Boolean)this.customSky.getValue() != false && this.customSkyMode.is("Heavenly Wrath") && (Boolean)this.heavenlyWorldEffects.getValue() != false && !HeavenlyWrathWorldRenderer.isDisabledAfterError();
    }

    public float getHeavenlyShadowStrength() {
        return this.heavenlyShadowStrength.getFloat();
    }

    public int getCustomSkyModeId() {
        String var1;
        return switch (var1 = (String)this.customSkyMode.getValue()) {
            case "Aurora" -> 0;
            case "Nebula" -> 1;
            case "Void" -> 2;
            case "Prism" -> 3;
            case "Storm" -> 4;
            case "Heavenly Wrath" -> 5;
            case "Green Fog" -> 6;
            case "Galaxy" -> 7;
            case "Sakura" -> 8;
            case "Solar System" -> 9;
            case "Winter" -> 10;
            default -> 0;
        };
    }

    public String getWeatherModeName() {
        return this.activeWeather();
    }

    public boolean hasSeasonFoliage() {
        return this.isEnabled() && (Boolean)this.seasons.getValue() != false && (Boolean)this.seasonFoliage.getValue() != false;
    }

    public WorldSeason getCurrentSeason() {
        return switch ((String)this.seasonMode.getValue()) {
            case "Winter" -> WorldSeason.WINTER;
            case "Spring" -> WorldSeason.SPRING;
            case "Summer" -> WorldSeason.SUMMER;
            case "Calendar" -> WorldSeason.fromMonth(LocalDate.now().getMonthValue());
            case "Cycle" -> {
                long length = Math.max(1L, (long)(this.seasonCycle.getFloat() * 60000.0f));
                yield WorldSeason.values()[(int)Math.floorMod((System.currentTimeMillis() - START_MILLIS) / length, 4L)];
            }
            default -> WorldSeason.AUTUMN;
        };
    }

    public float getSnowAmount() {
        return this.isEnabled() ? (float)this.snowStep / 4.0f * (this.snowCover.getFloat() / 100.0f) : 0.0f;
    }

    public float getCloudOpacity() {
        return this.isEnabled() ? Math.clamp(this.cloudDensity.getFloat() / 100.0f, 0.0f, 1.0f) : 1.0f;
    }

    public float getStarScale() {
        return this.starBrightness.getFloat() / 100.0f;
    }

    public boolean hasWeatherFog() {
        return this.isEnabled() && this.isWeather("Fog");
    }

    public float getVanillaFogLimit() {
        float limit;
        if (!this.isEnabled()) {
            return -1.0f;
        }
        float f = limit = this.hasWeatherFog() ? this.fogRange.getFloat() : -1.0f;
        if (((Boolean)this.customFog.getValue()).booleanValue()) {
            float distance = this.fogDistance.getFloat();
            limit = limit < 0.0f ? distance : Math.min(limit, distance);
        }
        return limit;
    }

    public Vector4f adjustFogColor(Vector4f color) {
        if (!this.isEnabled() || color == null) {
            return color;
        }
        float r = color.x;
        float g = color.y;
        float b = color.z;
        if (this.hasWeatherFog()) {
            float mistAmount = Math.clamp(this.mist.getFloat() / 100.0f * 0.55f, 0.0f, 0.85f);
            r += (0.8f - r) * mistAmount;
            g += (0.82f - g) * mistAmount;
            b += (0.85f - b) * mistAmount;
            float hazeAmount = Math.clamp(this.haze.getFloat() / 100.0f * 0.22f, 0.0f, 0.5f);
            r += (1.0f - r) * hazeAmount;
            g += (0.88f - g) * hazeAmount;
            b += (0.7f - b) * hazeAmount;
        }
        if (((Boolean)this.seasons.getValue()).booleanValue() && ((Boolean)this.seasonDaylight.getValue()).booleanValue()) {
            int tint = this.getCurrentSeason().getFogTint();
            r += ((float)(tint >> 16 & 0xFF) / 255.0f - r) * 0.1f;
            g += ((float)(tint >> 8 & 0xFF) / 255.0f - g) * 0.1f;
            b += ((float)(tint & 0xFF) / 255.0f - b) * 0.1f;
        }
        return new Vector4f(r, g, b, color.w);
    }

    public long getInternalTime() {
        if (this.mode.is("Day")) {
            return 1000L;
        }
        if (this.mode.is("Midday")) {
            return 6000L;
        }
        if (this.mode.is("Night")) {
            return 13000L;
        }
        return this.mode.is("Midnight") ? 18000L : (long)((Double)this.customTime.getValue()).doubleValue();
    }

    public void syncWeather(ClientLevel level, net.minecraft.client.multiplayer.ClientLevel.ClientLevelData levelData) {
        if (level != null && levelData != null) {
            if (this.weatherSnapshotLevel != level) {
                this.clearWeatherSnapshot();
            }
            if (!this.weatherOverrideActive) {
                this.cachedServerRaining = levelData.isRaining();
                this.cachedServerRainLevel = level.getRainLevel(1.0f);
                this.cachedServerThunderLevel = level.getThunderLevel(1.0f);
                this.weatherOverrideActive = true;
                this.weatherSnapshotLevel = level;
            }
            float intensity = this.getEffectivePrecipitationIntensity();
            boolean raining = this.shouldForcePrecipitation() && intensity > 0.0f;
            levelData.setRaining(raining);
            level.setRainLevel(raining ? intensity : 0.0f);
            level.setThunderLevel(this.isWeather("Thunder") ? Math.min(1.0f, intensity) : 0.0f);
        } else {
            this.clearWeatherSnapshot();
        }
    }

    public net.minecraft.world.level.biome.Biome.Precipitation getForcedPrecipitation() {
        if (!this.isEnabled()) {
            return null;
        }
        if (this.getEffectivePrecipitationIntensity() <= 0.0f || this.isWeather("Sunny") || this.isWeather("Fog")) {
            return net.minecraft.world.level.biome.Biome.Precipitation.NONE;
        }
        if (this.isWeather("Snow")) {
            return net.minecraft.world.level.biome.Biome.Precipitation.SNOW;
        }
        return !this.isWeather("Rain") && !this.isWeather("Thunder") ? net.minecraft.world.level.biome.Biome.Precipitation.NONE : net.minecraft.world.level.biome.Biome.Precipitation.RAIN;
    }

    public boolean shouldForceSnow() {
        return this.getForcedPrecipitation() == net.minecraft.world.level.biome.Biome.Precipitation.SNOW;
    }

    public boolean isSnowWeather() {
        return this.isEnabled() && "Snow".equals(this.activeWeather());
    }

    public boolean isBlizzardWeather() {
        return this.isSnowWeather() && this.snowStyle.is("Blizzard");
    }

    /** Density multiplier for the decorative GUI snowfall. */
    public float getUiSnowDensity() {
        if (!this.isSnowWeather()) {
            return 1.0f;
        }
        return this.isBlizzardWeather() ? 1.45f : 1.18f;
    }

    /** Wind multiplier for the decorative GUI snowfall. */
    public float getUiSnowWind() {
        if (!this.isSnowWeather()) {
            return 1.0f;
        }
        float strength = Math.clamp(this.windStrength.getFloat() / 100.0f, 0.0f, 2.5f);
        return (this.isBlizzardWeather() ? 1.7f : 1.15f) * Math.max(0.25f, strength);
    }

    /** Fall-speed multiplier for the decorative GUI snowfall. */
    public float getUiSnowSpeed() {
        if (!this.isSnowWeather()) {
            return 1.0f;
        }
        return this.isBlizzardWeather() ? 1.45f : 1.10f;
    }

    /** 0 = no weather sky, 1 = rain, 2 = thunderstorm, 3 = snowfall. */
    public int getSkyWeatherType() {
        if (!this.isEnabled()) {
            return 0;
        }
        switch (this.activeWeather()) {
            case "Rain":
                return 1;
            case "Thunder":
                return 2;
            case "Snow":
                return 3;
            default:
                return 0;
        }
    }

    public float getWeatherVisualIntensity() {
        return this.isEnabled() ? this.getEffectivePrecipitationIntensity() : 0.0f;
    }

    /** Rain downpour slider factor (0 = no rain visuals, 1 = 100%, up to 2). */
    public float getRainSliderFactor() {
        return Math.clamp(this.rainIntensity.getFloat() / 100.0f, 0.0f, 2.0f);
    }

    public boolean hasWeatherSkyOverlay() {
        return this.isEnabled() && this.getSkyWeatherType() > 0 && this.getEffectivePrecipitationIntensity() > 0.001f;
    }

    /**
     * True when the local player is covered by blocks (indoors, under a roof,
     * underground, below thick foliage) and therefore must not see rain/snow.
     */
    public boolean isPlayerSheltered() {
        ClientLevel level = Ambience.mc.level;
        LocalPlayer player = Ambience.mc.player;
        if (level == null || player == null) {
            return false;
        }
        try {
            BlockPos eye = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
            // Heightmap check catches any motion-blocking ceiling above the eyes
            // (roofs, glass, leaves), while canSeeSky additionally rejects caves
            // and deep overhangs where raw sky light is reduced.
            int ceilingY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, eye.getX(), eye.getZ());
            if (ceilingY > eye.getY()) {
                return true;
            }
            return !level.canSeeSky(eye);
        }
        catch (Throwable ignored) {
            return false;
        }
    }

    public float getLensWetness() {
        return Math.clamp(this.lensWetness, 0.0f, 1.0f);
    }

    public float getWipeProgress() {
        if (!this.lensWipeActive) {
            return 1.0f;
        }
        long now = System.currentTimeMillis();
        float p = (float)(now - this.lensWipeStartMs) / (float)Math.max(1L, this.lensWipeDurationMs);
        if (p >= 1.0f) {
            this.lensWipeActive = false;
            this.lensWipeStrength = 0.0f;
            return 1.0f;
        }
        return Math.clamp(p, 0.0f, 1.0f);
    }

    public float getWipeStartX() {
        return this.lensWipeStartX;
    }

    public float getWipeStartY() {
        return this.lensWipeStartY;
    }

    public float getWipeDirX() {
        return this.lensWipeDirX;
    }

    public float getWipeDirY() {
        return this.lensWipeDirY;
    }

    public float getWipeStrength() {
        return this.lensWipeActive ? Math.clamp(this.lensWipeStrength, 0.0f, 1.0f) : 0.0f;
    }

    /** Called from the hand-swing mixin; schedules a lens wipe on the next tick. */
    public static void notifyHandSwing() {
        Ambience ambience = instance;
        if (ambience != null) {
            ambience.lensSwingPending = true;
        }
    }

    private void tickLens(ClientLevel level, LocalPlayer player) {
        long now = System.currentTimeMillis();
        int weatherType = this.getSkyWeatherType();
        boolean rainy = weatherType == 1 || weatherType == 2;
        float effective = this.getEffectivePrecipitationIntensity();
        boolean activeRain = rainy && effective > 0.001f;
        boolean sheltered = this.isPlayerSheltered();
        float slider = this.getRainSliderFactor();
        float rainPower = Math.clamp(effective * slider, 0.0f, 2.0f);

        boolean swing = this.lensSwingPending;
        this.lensSwingPending = false;

        if (!activeRain || sheltered || rainPower <= 0.001f) {
            // Under a roof / in a cave and when rain is disabled, drops must clear quickly.
            this.lensWetness = Math.max(0.0f, this.lensWetness - (sheltered ? 0.12f : 0.04f));
            if (this.lensWetness <= 0.001f) {
                this.lensWetness = 0.0f;
            }
            this.lensWipeActive = false;
            this.lensWipeStrength = 0.0f;
            return;
        }

        if (this.lensWipeActive && now - this.lensWipeStartMs >= this.lensWipeDurationMs) {
            this.lensWipeActive = false;
            this.lensWipeStrength = 0.0f;
        }

        Vec3 velocity = player.getDeltaMovement();
        double horizontalSq = velocity == null ? 0.0 : velocity.x * velocity.x + velocity.z * velocity.z;
        boolean sprinting = player.isSprinting() || horizontalSq > 0.23 * 0.23;
        boolean breaking = Ambience.mc.gameMode != null && Ambience.mc.gameMode.isDestroying();
        boolean jumping = !player.onGround() && velocity != null && velocity.y > 0.12;

        boolean wipe = false;
        float strength = 0.0f;
        if (sprinting && now - this.lensLastWipeMs >= 380L) {
            wipe = true;
            strength = 0.95f;
        }
        if (breaking && now - this.lensLastWipeMs >= 420L) {
            wipe = true;
            strength = Math.max(strength, 0.9f);
        }
        if (swing && now - this.lensLastSwingMs >= 320L && (now - this.lensLastWipeMs >= 260L || this.lensLastWipeMs == 0L)) {
            this.lensLastSwingMs = now;
            wipe = true;
            strength = Math.max(strength, 0.85f);
        }
        if (jumping && now - this.lensLastJumpMs >= 900L && now - this.lensLastWipeMs >= 500L) {
            this.lensLastJumpMs = now;
            wipe = true;
            strength = Math.max(strength, 0.5f);
        }

        if (wipe) {
            this.startLensWipe(now, strength);
        }

        float target = Math.clamp(0.30f + 0.55f * rainPower, 0.0f, 1.0f);
        if (this.lensWipeActive) {
            // Wiping drains droplets much faster than rain can re-wet the lens.
            float drain = 0.045f + 0.085f * Math.clamp(this.lensWipeStrength, 0.0f, 1.0f);
            this.lensWetness = Math.max(0.0f, this.lensWetness - drain);
            if (this.lensWetness <= 0.001f) {
                this.lensWetness = 0.0f;
            }
        } else if (this.lensWetness < target) {
            float rate = 0.006f + 0.022f * Math.min(1.0f, rainPower);
            this.lensWetness = Math.min(target, this.lensWetness + rate);
        } else {
            this.lensWetness = Math.max(target, this.lensWetness - 0.006f);
        }
    }

    private void startLensWipe(long now, float strength) {
        this.lensWipeActive = true;
        this.lensWipeStartMs = now;
        this.lensLastWipeMs = now;
        this.lensWipeDurationMs = strength >= 0.8f ? 520L : 430L;
        this.lensWipeStrength = Math.clamp(strength, 0.0f, 1.0f);
        this.lensWipeFlip = !this.lensWipeFlip;
        float sign = this.lensWipeFlip ? 1.0f : -1.0f;
        float dy = (this.lensRandom.nextFloat() - 0.5f) * 0.55f;
        if (this.lensRandom.nextBoolean()) {
            dy = -dy;
        }
        float len = (float)Math.sqrt(1.0f + dy * dy);
        this.lensWipeDirX = sign / len;
        this.lensWipeDirY = dy / len;
        this.lensWipeStartX = sign > 0.0f ? -0.12f : 1.12f;
        this.lensWipeStartY = 0.25f + this.lensRandom.nextFloat() * 0.5f;
    }

    /** Signed horizontal wind slant used by the world-space precipitation shader. */
    public float getWeatherWindSlant() {
        if (!this.isEnabled()) {
            return 0.0f;
        }
        double angle = Math.toRadians((Double)this.windDirection.getValue());
        float strength = Math.clamp(this.windStrength.getFloat() / 100.0f, 0.25f, 1.6f);
        return (float)(-Math.sin(angle)) * strength;
    }

    /**
     * Returns the current lightning flash intensity (0..1) for Thunder weather.
     * Lightning strikes are scheduled on wall-clock time with a short double
     * pulse so the sky, world overlay and lightning bolt all share one state.
     */
    public float getLightningFlash() {
        if (!this.isEnabled() || !"Thunder".equals(this.activeWeather()) || this.getEffectivePrecipitationIntensity() <= 0.001f) {
            this.nextLightningAt = 0L;
            this.lightningStartAt = 0L;
            return 0.0f;
        }
        long now = System.currentTimeMillis();
        if (this.nextLightningAt == 0L) {
            this.nextLightningAt = now + 1400L + (long)this.lightningRandom.nextInt(1800);
        }
        if (now >= this.nextLightningAt) {
            this.lightningStartAt = now;
            this.lightningSeed = this.lightningRandom.nextFloat();
            this.nextLightningAt = now + 4200L + (long)this.lightningRandom.nextInt(6200);
        }
        if (this.lightningStartAt == 0L) {
            return 0.0f;
        }
        long elapsedMs = now - this.lightningStartAt;
        if (elapsedMs < 0L || elapsedMs > 1050L) {
            return 0.0f;
        }
        float e = (float)elapsedMs / 1000.0f;
        float first = Math.min(1.0f, e / 0.028f) * (float)Math.exp(-e * 7.2f);
        float second = e > 0.14f ? Math.min(1.0f, (e - 0.14f) / 0.022f) * (float)Math.exp(-(e - 0.14f) * 12.0f) * 0.8f : 0.0f;
        float flicker = 0.80f + 0.20f * (float)Math.sin(e * 95.0f + this.lightningSeed * 24.0f);
        return Math.clamp((first + second) * flicker, 0.0f, 1.0f);
    }

    public float getLightningSeed() {
        return this.lightningSeed;
    }

    @Override
    protected void onDisable() {
        boolean hadSnow = this.snowStep != 0;
        this.snowLevel = 0.0f;
        this.snowStep = 0;
        if (hadSnow || this.seasonSignature != -1 && this.seasonSignature != Integer.MIN_VALUE) {
            this.seasonSignature = Integer.MIN_VALUE;
            this.rebuildChunks();
        }
        BlackHoleSkyRenderer.clear();
        HeavenlyWrathWorldRenderer.clear();
        this.nextLightningAt = 0L;
        this.lightningStartAt = 0L;
        this.resetLensState();
        ClientLevel var2 = Ambience.mc.level;
        if (var2 instanceof ClientLevel) {
            this.restoreWeather(var2, var2.getLevelData());
        } else {
            this.clearWeatherSnapshot();
        }
    }

    @SubscribeEvent
    private void onPacket(PacketEvent event) {
        if (event.isReceive()) {
            if (event.getPacket() instanceof ClientboundSetTimePacket && this.isEnabled()) {
                event.cancel();
            } else {
                ClientboundGameEventPacket packet;
                net.minecraft.network.protocol.game.ClientboundGameEventPacket.Type type;
                Packet<?> class_25962 = event.getPacket();
                if (class_25962 instanceof ClientboundGameEventPacket && Ambience.isWeatherPacket(type = (packet = (ClientboundGameEventPacket)class_25962).getEvent())) {
                    this.updateCachedWeather(packet);
                    if (this.isEnabled()) {
                        event.cancel();
                    }
                }
            }
        }
    }

    private boolean isWeather(String name) {
        return this.activeWeather().equals(name);
    }

    private String activeWeather() {
        String selected = (String)this.weather.getValue();
        if (!"Auto".equals(selected)) {
            return selected;
        }
        long interval = Math.max(1L, (long)(this.autoInterval.getFloat() * 60000.0f));
        long bucket = (System.currentTimeMillis() - START_MILLIS) / interval;
        if (bucket != this.autoBucket) {
            this.autoBucket = bucket;
            this.autoWeather = this.pickAutoWeather(bucket);
        }
        return this.autoWeather;
    }

    private String pickAutoWeather(long bucket) {
        int[] nArray;
        switch (this.seasonForAuto()) {
            default: {
                throw new MatchException(null, null);
            }
            case WINTER: {
                int[] nArray2 = new int[5];
                nArray2[0] = 35;
                nArray2[1] = 10;
                nArray2[2] = 0;
                nArray2[3] = 45;
                nArray = nArray2;
                nArray2[4] = 10;
                break;
            }
            case SPRING: {
                int[] nArray3 = new int[5];
                nArray3[0] = 40;
                nArray3[1] = 40;
                nArray3[2] = 10;
                nArray3[3] = 0;
                nArray = nArray3;
                nArray3[4] = 10;
                break;
            }
            case SUMMER: {
                int[] nArray4 = new int[5];
                nArray4[0] = 60;
                nArray4[1] = 15;
                nArray4[2] = 15;
                nArray4[3] = 0;
                nArray = nArray4;
                nArray4[4] = 10;
                break;
            }
            case AUTUMN: {
                int[] nArray5 = new int[5];
                nArray5[0] = 30;
                nArray5[1] = 40;
                nArray5[2] = 10;
                nArray5[3] = 0;
                nArray = nArray5;
                nArray5[4] = 20;
            }
        }
        int[] weights = nArray;
        String[] names = new String[]{"Sunny", "Rain", "Thunder", "Snow", "Fog"};
        Random random = new Random(bucket * -7046029254386353131L ^ 0x1B7C4E91DDL);
        int total = 0;
        for (int weight : weights) {
            total += weight;
        }
        int roll = random.nextInt(Math.max(total, 1));
        for (int i = 0; i < weights.length; ++i) {
            if ((roll -= weights[i]) >= 0) continue;
            return names[i];
        }
        return "Sunny";
    }

    private WorldSeason seasonForAuto() {
        return (Boolean)this.seasons.getValue() != false ? this.getCurrentSeason() : WorldSeason.fromMonth(LocalDate.now().getMonthValue());
    }

    private void rebuildChunks() {
        if (Ambience.mc.levelRenderer != null && Ambience.mc.level != null) {
            Ambience.mc.levelRenderer.allChanged();
        }
    }

    @Override
    protected void onEnable() {
        super.onEnable();
        WorldTweaksEffects.reset();
        this.seasonSignature = Integer.MIN_VALUE;
        this.snowLevel = 0.0f;
        this.snowStep = 0;
        this.resetLensState();
    }

    private void resetLensState() {
        this.lensWetness = 0.0f;
        this.lensWipeActive = false;
        this.lensWipeStrength = 0.0f;
        this.lensWipeStartMs = 0L;
        this.lensLastWipeMs = 0L;
        this.lensLastSwingMs = 0L;
        this.lensLastJumpMs = 0L;
        this.lensSwingPending = false;
    }

    @SubscribeEvent
    private void onTick(TickEvent.Post event) {
        if (this.isEnabled() && Ambience.mc.level != null && Ambience.mc.player != null) {
            boolean winterGround;
            WorldSeason season = null;
            boolean seasonsOn = (Boolean)this.seasons.getValue();
            int signature = -1;
            if (seasonsOn) {
                season = this.getCurrentSeason();
                signature = season.ordinal() * 2 + ((Boolean)this.seasonFoliage.getValue() != false ? 1 : 0);
            }
            if (signature != this.seasonSignature) {
                this.seasonSignature = signature;
                this.rebuildChunks();
            }
            boolean bl = winterGround = season == WorldSeason.WINTER && (Boolean)this.seasonGround.getValue() != false;
            this.snowLevel = winterGround ? 1.0f : Math.clamp(this.snowLevel + (this.isWeather("Snow") ? 0.0011f : -5.5E-4f), 0.0f, 1.0f);
            int snowStepNow = Math.round(this.snowLevel * 4.0f);
            if (snowStepNow != this.snowStep) {
                this.snowStep = snowStepNow;
                this.rebuildChunks();
            }
            float windScale = this.windStrength.getFloat() / 100.0f * 0.035f;
            double windAngle = Math.toRadians((Double)this.windDirection.getValue());
            String activeWeather = this.activeWeather();
            WorldTweaksEffects.tick(mc, season, (Boolean)this.seasonLeaves.getValue(), (Boolean)this.seasonFireflies.getValue(), (Boolean)this.seasonPollen.getValue(), this.seasonDensity.getFloat() / 100.0f, (float)(-Math.sin(windAngle)) * windScale, (float)Math.cos(windAngle) * windScale, activeWeather, (Boolean)this.storm.getValue(), this.getInternalTime(), this.shouldForcePrecipitation() && this.getEffectivePrecipitationIntensity() > 0.0f);
            this.tickLens(Ambience.mc.level, Ambience.mc.player);
        } else {
            this.lensSwingPending = false;
            if (this.lensWetness > 0.0f) {
                this.lensWetness = Math.max(0.0f, this.lensWetness - 0.02f);
            }
            if (!this.isEnabled() || Ambience.mc.player == null) {
                this.lensWipeActive = false;
                this.lensWipeStrength = 0.0f;
            }
        }
    }

    private boolean shouldForcePrecipitation() {
        return this.isWeather("Rain") || this.isWeather("Thunder") || this.isWeather("Snow");
    }

    private float getEffectivePrecipitationIntensity() {
        float intensity = this.weatherIntensity.getFloat() / 100.0f;
        if (this.isWeather("Snow") && this.snowStyle.is("Blizzard")) {
            intensity *= 1.5f;
        }
        return Math.clamp(intensity, 0.0f, 1.0f);
    }

    private boolean isBlackHoleModeSelected() {
        return (Boolean)this.customSky.getValue() != false && this.customSkyMode.is("Black Hole");
    }

    private boolean isHeavenlyWrathModeSelected() {
        return (Boolean)this.customSky.getValue() != false && this.customSkyMode.is("Heavenly Wrath");
    }

    private BlackHoleSettings buildBlackHoleSettings() {
        double yaw = Math.toRadians((Double)this.blackHoleBearing.getValue());
        double pitch = Math.toRadians((Double)this.blackHoleElevation.getValue());
        float directionX = (float)(-Math.sin(yaw) * Math.cos(pitch));
        float directionY = (float)Math.sin(pitch);
        float directionZ = (float)(Math.cos(yaw) * Math.cos(pitch));
        float cameraDistance = (float)(22.0 / Math.max(0.2, (Double)this.blackHoleSize.getValue()));
        Color hot = (Color)this.blackHoleInnerColor.getValue();
        Color cold = (Color)this.blackHoleOuterColor.getValue();
        Color space = (Color)this.blackHoleSpaceColor.getValue();
        return new BlackHoleSettings(directionX, directionY, directionZ, cameraDistance, (float)hot.getRed() / 255.0f, (float)hot.getGreen() / 255.0f, (float)hot.getBlue() / 255.0f, 2.7f, (float)cold.getRed() / 255.0f, (float)cold.getGreen() / 255.0f, (float)cold.getBlue() / 255.0f, 13.0f, 1.0f, 0.69f, 0.29f, 1.0f, (float)space.getRed() / 255.0f, (float)space.getGreen() / 255.0f, (float)space.getBlue() / 255.0f, 0.55f, this.blackHoleSpin.getFloat(), 0.6f, (float)Math.toRadians(1.0), this.blackHoleOpacity.getFloat(), 120.0f, this.blackHoleBrightness.getFloat(), 0.35f, 0.14f, 1.0f, 1.15f);
    }

    private void restoreWeather(ClientLevel level, net.minecraft.client.multiplayer.ClientLevel.ClientLevelData levelData) {
        if (this.weatherOverrideActive) {
            levelData.setRaining(this.cachedServerRaining);
            level.setRainLevel(this.cachedServerRainLevel);
            level.setThunderLevel(this.cachedServerThunderLevel);
            this.clearWeatherSnapshot();
        }
    }

    private void clearWeatherSnapshot() {
        this.weatherOverrideActive = false;
        this.weatherSnapshotLevel = null;
    }

    private void updateCachedWeather(ClientboundGameEventPacket packet) {
        net.minecraft.network.protocol.game.ClientboundGameEventPacket.Type type = packet.getEvent();
        if (type == ClientboundGameEventPacket.START_RAINING) {
            this.cachedServerRaining = true;
            this.cachedServerRainLevel = Math.max(this.cachedServerRainLevel, 1.0f);
        } else if (type == ClientboundGameEventPacket.STOP_RAINING) {
            this.cachedServerRaining = false;
            this.cachedServerRainLevel = 0.0f;
            this.cachedServerThunderLevel = 0.0f;
        } else if (type == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE) {
            this.cachedServerRainLevel = Math.clamp(packet.getParam(), 0.0f, 1.0f);
            this.cachedServerRaining = this.cachedServerRainLevel > 1.0E-4f;
        } else if (type == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE) {
            this.cachedServerThunderLevel = Math.clamp(packet.getParam(), 0.0f, 1.0f);
        }
    }

    private static boolean isWeatherPacket(net.minecraft.network.protocol.game.ClientboundGameEventPacket.Type type) {
        return type == ClientboundGameEventPacket.START_RAINING || type == ClientboundGameEventPacket.STOP_RAINING || type == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE || type == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE;
    }

    static {
        START_MILLIS = System.currentTimeMillis();
    }
}

