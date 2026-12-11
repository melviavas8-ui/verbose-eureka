package daamky.ua.api.module.impl.visual;

import com.mojang.blaze3d.pipeline.RenderTarget;
import daamky.ua.api.events.annotation.SubscribeEvent;
import daamky.ua.api.events.impl.PacketEvent;
import daamky.ua.api.events.impl.TickEvent;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ColorSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.utils.render.world.ambience.AmbienceOverlayRenderer;
import daamky.ua.utils.render.world.ambience.DimasikSkyRenderer;
import daamky.ua.utils.render.world.ambience.VolumetricCloudRenderer;
import java.awt.Color;
import java.util.Arrays;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientLevel.ClientLevelData;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket.Type;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fc;

/** Ambience ported from Dimasik: fog, world time, weather, sky shader and clouds. */
public class Ambience extends Module {
   private static Ambience instance;

   // Fog
   private final ModeSetting fog = this.register(new ModeSetting("Fog", "What to do with the world fog.", "Default", "Default", "Clear", "Override"));
   private final NumberSetting fogStart = this.register(new NumberSetting("Fog Start", "Where the fog begins, as a share of render distance.", 0.5, 0.1, 1.4, 0.1));
   private final NumberSetting fogEnd = this.register(new NumberSetting("Fog End", "Where the fog ends, as a share of render distance.", 1.0, 0.1, 1.5, 0.1));
   private final ColorSetting fogColor = this.register(new ColorSetting("Fog Color", "Fog color in Override mode.", new Color(255, 255, 255)));

   // Sky shader
   private final ModeSetting skyShader = this.register(new ModeSetting("Sky Shader", "Shader drawn instead of the vanilla sky.", "Default", "Default", "Aurora 2"));
   private final NumberSetting auroraStrength = this.register(new NumberSetting("Aurora Strength", "Brightness of the aurora.", 1.0, 0.1, 1.0, 0.05));
   private final NumberSetting auroraSpeed = this.register(new NumberSetting("Aurora Speed", "Animation speed of the aurora.", 1.0, 0.1, 3.0, 0.1));
   private final NumberSetting auroraScale = this.register(new NumberSetting("Aurora Scale", "Size of the aurora waves.", 1.1, 0.45, 3.0, 0.05));
   private final NumberSetting auroraStars = this.register(new NumberSetting("Aurora Stars", "Star amount behind the aurora.", 0.75, 0.0, 1.0, 0.05));
   private final ColorSetting auroraColor = this.register(new ColorSetting("Aurora Color 1", "Primary aurora color.", new Color(121, 230, 255)));
   private final ColorSetting auroraColor2 = this.register(new ColorSetting("Aurora Color 2", "Secondary aurora color.", new Color(255, 122, 230)));
   private final BooleanSetting vanillaSky = this.register(new BooleanSetting("Vanilla Sky", "Keep the vanilla sky under the aurora.", false));

   // World
   private final ModeSetting time = this.register(new ModeSetting("Time", "World time.", "Default", "Default", "Morning", "Day", "Evening", "Sunset", "Night", "Cycle"));
   private final ModeSetting worldColor = this.register(new ModeSetting("World Color", "Color overlay over the world.", "Default", "Default", "Custom"));
   private final ColorSetting worldTint = this.register(new ColorSetting("World Tint", "Color of the world overlay.", new Color(255, 255, 255)));
   private final NumberSetting worldColorStrength = this.register(new NumberSetting("World Color Strength", "Strength of the world overlay.", 0.08, 0.0, 0.25, 0.01));

   // Weather
   private final ModeSetting weather = this.register(new ModeSetting("Weather", "Client weather.", "Default", "Default", "Clear", "Rain", "Snow", "Blizzard"));
   private final NumberSetting weatherIntensity = this.register(new NumberSetting("Weather Intensity", "Amount of rain and snow.", 0.65, 0.1, 1.0, 0.05));
   private final NumberSetting weatherDistance = this.register(new NumberSetting("Weather Distance", "How far rain and snow are drawn.", 32.0, 12.0, 64.0, 1.0));
   private final NumberSetting fallSpeed = this.register(new NumberSetting("Fall Speed", "Speed of falling rain and snow.", 1.0, 0.25, 2.0, 0.05));
   private final NumberSetting weatherParticleSize = this.register(new NumberSetting("Weather Particle Size", "Size of rain and snow particles.", 1.0, 0.5, 2.0, 0.05));
   private final NumberSetting windSpeed = this.register(new NumberSetting("Wind Speed", "Wind speed pushing the precipitation.", 1.5, 0.0, 12.0, 0.1));
   private final NumberSetting windDirection = this.register(new NumberSetting("Wind Direction", "Wind direction in degrees.", 0.0, -180.0, 180.0, 5.0));
   private final BooleanSetting groundEffects = this.register(new BooleanSetting("Ground Weather Effects", "Splashes and flakes where precipitation lands.", true));
   private final NumberSetting groundEffectLifetime = this.register(new NumberSetting("Ground Effect Lifetime", "How long ground effects stay, in seconds.", 0.6, 0.15, 1.5, 0.05));
   private final NumberSetting groundEffectSize = this.register(new NumberSetting("Ground Effect Size", "Size of ground effects.", 0.45, 0.15, 1.2, 0.05));
   private final ColorSetting rainColor = this.register(new ColorSetting("Rain Color", "Color of the rain.", new Color(182, 197, 212)));
   private final ColorSetting snowColor = this.register(new ColorSetting("Snow Color", "Color of the snow.", new Color(255, 255, 255)));

   // Clouds
   private final BooleanSetting volumetricClouds = this.register(new BooleanSetting("Volumetric Clouds", "Replace vanilla clouds with volumetric ones.", false));
   private final NumberSetting cloudCount = this.register(new NumberSetting("Cloud Count", "Cloud coverage in percent.", 55.0, 10.0, 100.0, 5.0));
   private final NumberSetting cloudSpeed = this.register(new NumberSetting("Cloud Speed", "Cloud movement speed.", 1.0, 0.0, 5.0, 0.1));
   private final ModeSetting cloudQuality = this.register(new ModeSetting("Cloud Quality", "Volumetric cloud quality.", "Medium", "Low", "Medium", "High"));
   private final BooleanSetting removeClouds = this.register(new BooleanSetting("Remove Clouds", "Hide vanilla clouds.", false));

   private final VolumetricCloudRenderer cloudRenderer = new VolumetricCloudRenderer();
   private final AmbienceOverlayRenderer worldColorOverlay = new AmbienceOverlayRenderer("world_color");
   private final float[] overlayData = new float[AmbienceOverlayRenderer.FLOATS];
   private boolean cloudsActive;
   private long cycleTicks = -1L;
   private boolean weatherOverrideActive;
   private boolean cachedServerRaining;
   private float cachedServerRainLevel;
   private float cachedServerThunderLevel;
   private ClientLevel weatherSnapshotLevel;

   public Ambience() {
      super("Ambience", "Fog, time, weather, sky shader and clouds.", ModuleCategory.WORLD);
      this.fogStart.visibleWhen(() -> this.fog.is("Override"));
      this.fogEnd.visibleWhen(() -> this.fog.is("Override"));
      this.fogColor.visibleWhen(() -> this.fog.is("Override"));
      this.auroraStrength.visibleWhen(this::isAuroraSelected);
      this.auroraSpeed.visibleWhen(this::isAuroraSelected);
      this.auroraScale.visibleWhen(this::isAuroraSelected);
      this.auroraStars.visibleWhen(this::isAuroraSelected);
      this.auroraColor.visibleWhen(this::isAuroraSelected);
      this.auroraColor2.visibleWhen(this::isAuroraSelected);
      this.vanillaSky.visibleWhen(this::isAuroraSelected);
      this.weatherIntensity.visibleWhen(this::hasPrecipitationSelected);
      this.weatherDistance.visibleWhen(this::hasPrecipitationSelected);
      this.fallSpeed.visibleWhen(this::hasPrecipitationSelected);
      this.weatherParticleSize.visibleWhen(this::hasPrecipitationSelected);
      this.windSpeed.visibleWhen(this::hasPrecipitationSelected);
      this.windDirection.visibleWhen(this::hasPrecipitationSelected);
      this.groundEffects.visibleWhen(this::hasPrecipitationSelected);
      this.groundEffectLifetime.visibleWhen(() -> this.hasPrecipitationSelected() && this.groundEffects.getValue());
      this.groundEffectSize.visibleWhen(() -> this.hasPrecipitationSelected() && this.groundEffects.getValue());
      this.worldTint.visibleWhen(() -> this.worldColor.is("Custom"));
      this.worldColorStrength.visibleWhen(() -> this.worldColor.is("Custom"));
      this.cloudCount.visibleWhen(this.volumetricClouds::getValue);
      this.cloudSpeed.visibleWhen(this.volumetricClouds::getValue);
      this.cloudQuality.visibleWhen(this.volumetricClouds::getValue);
      this.removeClouds.visibleWhen(() -> !this.volumetricClouds.getValue());
      this.rainColor.visibleWhen(() -> this.weather.is("Rain"));
      this.snowColor.visibleWhen(() -> this.weather.is("Snow") || this.weather.is("Blizzard"));
      instance = this;
   }

   public static Ambience getInstance() {
      return instance;
   }

   private boolean isAuroraSelected() {
      return this.skyShader.is("Aurora 2");
   }

   private boolean hasPrecipitationSelected() {
      return this.weather.is("Rain") || this.weather.is("Snow") || this.weather.is("Blizzard");
   }

   // ---- fog ----

   public boolean hasFogOverride() {
      return this.isEnabled() && !this.fog.is("Default");
   }

   public boolean hasCustomFogColor() {
      return this.isEnabled() && this.fog.is("Override");
   }

   public int getCustomFogColor() {
      return this.fogColor.getValue().getRGB();
   }

   /** Moves a vanilla fog distance: Clear pushes it past the view distance, Override uses the share of render distance. */
   public float adjustFogDistance(float value, boolean start) {
      if (!this.isEnabled() || this.fog.is("Default")) {
         return value;
      }

      float view = Math.max(32.0F, (float)mc.options.getEffectiveRenderDistance() * 16.0F);
      if (this.fog.is("Clear")) {
         return Math.max(value, view * (start ? 1.5F : 2.5F));
      }

      float from = this.fogStart.getFloat();
      float to = Math.max(this.fogEnd.getFloat(), from + 0.05F);
      return (start ? from : to) * view;
   }

   // ---- sky ----

   public boolean hasCustomSky() {
      return this.isEnabled() && this.isAuroraSelected() && !DimasikSkyRenderer.isDisabledAfterError();
   }

   /** True when the aurora must replace the vanilla sky pass entirely. */
   public boolean replacesVanillaSky() {
      return this.hasCustomSky() && !this.vanillaSky.getValue();
   }

   /** True when the aurora is drawn on top of the vanilla sky pass. */
   public boolean overlaysVanillaSky() {
      return this.hasCustomSky() && this.vanillaSky.getValue();
   }

   public void renderCustomSky(RenderTarget target, Matrix4fc projectionMatrix, Matrix4fc viewMatrix) {
      if (target == null || projectionMatrix == null || viewMatrix == null || !this.hasCustomSky()) {
         return;
      }

      DimasikSkyRenderer.setMatrices(projectionMatrix, viewMatrix);
      DimasikSkyRenderer.renderAurora(
         target,
         this.auroraStrength.getFloat(),
         this.auroraSpeed.getFloat(),
         this.auroraScale.getFloat(),
         this.auroraStars.getFloat(),
         this.auroraColor.getValue().getRGB(),
         this.auroraColor2.getValue().getRGB(),
         this.vanillaSky.getValue()
      );
   }

   // ---- clouds ----

   public boolean shouldHideClouds() {
      return this.isEnabled() && (this.volumetricClouds.getValue() || this.removeClouds.getValue());
   }

   public void renderVolumetricClouds(RenderTarget target, Matrix4fc projection, Matrix4fc view, Vec3 cameraPos, float partialTick) {
      ClientLevel level = mc.level;
      if (!this.isEnabled() || !this.volumetricClouds.getValue() || level == null || mc.player == null || target == null
         || cameraPos == null || !level.dimensionType().hasSkyLight()) {
         if (this.cloudsActive) {
            this.cloudRenderer.close();
            this.cloudsActive = false;
         }

         return;
      }

      this.cloudsActive = true;

      float rain = this.weather.is("Clear") ? 0.0F : (this.hasPrecipitationSelected() ? this.getDimasikWeatherIntensity() : level.getRainLevel(partialTick));
      int quality = this.cloudQuality.is("High") ? 2 : (this.cloudQuality.is("Medium") ? 1 : 0);
      this.cloudRenderer.render(
         target, projection, view, cameraPos, this.cloudCount.getFloat() / 100.0F, this.cloudSpeed.getFloat(), quality,
         sunAngleRadians(level), rain, mc.isPaused()
      );
   }

   /** Sun angle in radians, 0 at noon: the same curve vanilla uses for the day cycle. */
   private static float sunAngleRadians(ClientLevel level) {
      double day = (double)Math.floorMod(level.getDayTime(), 24000L) / 24000.0 - 0.25;
      double d = day - Math.floor(day);
      double e = 0.5 - Math.cos(d * Math.PI) / 2.0;
      return (float)((d * 2.0 + e) / 3.0 * Math.PI * 2.0);
   }

   // ---- world color ----

   public void renderWorldColor(RenderTarget target) {
      if (!this.isEnabled() || !this.worldColor.is("Custom") || target == null || mc.level == null) {
         return;
      }

      float strength = Math.clamp(this.worldColorStrength.getFloat() * 2.0F, 0.0F, 0.6F);
      if (strength <= 0.001F) {
         return;
      }

      Color color = this.worldTint.getValue();
      Arrays.fill(this.overlayData, 0.0F);
      this.overlayData[0] = (float)color.getRed() / 255.0F;
      this.overlayData[1] = (float)color.getGreen() / 255.0F;
      this.overlayData[2] = (float)color.getBlue() / 255.0F;
      this.overlayData[3] = strength;
      this.worldColorOverlay.render(target, this.overlayData);
   }

   // ---- time ----

   public boolean overridesTime() {
      return this.isEnabled() && !this.time.is("Default");
   }

   public long getInternalTime() {
      if (this.time.is("Morning")) {
         return 23200L;
      } else if (this.time.is("Day")) {
         return 6000L;
      } else if (this.time.is("Evening")) {
         return 10500L;
      } else if (this.time.is("Sunset")) {
         return 12650L;
      } else if (this.time.is("Night")) {
         return 21000L;
      } else {
         return this.cycleTicks >= 0L ? this.cycleTicks : 6000L;
      }
   }

   // ---- weather ----

   public boolean overridesWeather() {
      return this.isEnabled() && !this.weather.is("Default");
   }

   /** 0 = off, 1 = rain, 2 = snow, 3 = blizzard. */
   public int getDimasikWeatherType() {
      if (!this.isEnabled()) {
         return 0;
      } else if (this.weather.is("Rain")) {
         return 1;
      } else if (this.weather.is("Snow")) {
         return 2;
      } else {
         return this.weather.is("Blizzard") ? 3 : 0;
      }
   }

   public float getDimasikWeatherIntensity() {
      return Math.clamp(this.weatherIntensity.getFloat(), 0.0F, 1.0F);
   }

   public float getDimasikWeatherDistance() {
      return this.weatherDistance.getFloat();
   }

   public float getDimasikFallSpeed() {
      return this.fallSpeed.getFloat();
   }

   public float getDimasikParticleSize() {
      return this.weatherParticleSize.getFloat();
   }

   public float getDimasikWindSpeed() {
      return this.windSpeed.getFloat();
   }

   public float getDimasikWindDirection() {
      return this.windDirection.getFloat();
   }

   public int getDimasikRainColor() {
      return this.rainColor.getValue().getRGB();
   }

   public int getDimasikSnowColor() {
      return this.snowColor.getValue().getRGB();
   }

   public boolean hasDimasikGroundEffects() {
      return this.isEnabled() && this.groundEffects.getValue();
   }

   public float getDimasikGroundEffectSize() {
      return this.groundEffectSize.getFloat();
   }

   public float getDimasikGroundEffectLifetime() {
      return this.groundEffectLifetime.getFloat();
   }

   /** Biome precipitation forced by the selected weather, or null when vanilla weather is untouched. */
   public Precipitation getForcedPrecipitation() {
      if (!this.overridesWeather()) {
         return null;
      } else if (this.weather.is("Rain")) {
         return Precipitation.RAIN;
      } else {
         return this.weather.is("Snow") || this.weather.is("Blizzard") ? Precipitation.SNOW : Precipitation.NONE;
      }
   }

   public void syncWeather(ClientLevel level, ClientLevelData levelData) {
      if (level == null || levelData == null) {
         this.clearWeatherSnapshot();
      } else if (!this.overridesWeather()) {
         this.restoreWeather(level, levelData);
      } else {
         if (this.weatherSnapshotLevel != level) {
            this.clearWeatherSnapshot();
         }

         if (!this.weatherOverrideActive) {
            this.cachedServerRaining = levelData.isRaining();
            this.cachedServerRainLevel = level.getRainLevel(1.0F);
            this.cachedServerThunderLevel = level.getThunderLevel(1.0F);
            this.weatherOverrideActive = true;
            this.weatherSnapshotLevel = level;
         }

         boolean raining = this.hasPrecipitationSelected();
         levelData.setRaining(raining);
         level.setRainLevel(raining ? this.getDimasikWeatherIntensity() : 0.0F);
         level.setThunderLevel(0.0F);
      }
   }

   // ---- lifecycle ----

   @Override
   protected void onEnable() {
      super.onEnable();
      this.cycleTicks = -1L;
   }

   @Override
   protected void onDisable() {
      this.cycleTicks = -1L;
      DimasikSkyRenderer.close();
      this.cloudRenderer.close();
      this.cloudsActive = false;
      this.worldColorOverlay.close();
      ClientLevel level = mc.level;
      if (level != null) {
         this.restoreWeather(level, level.getLevelData());
      } else {
         this.clearWeatherSnapshot();
      }
   }

   @SubscribeEvent
   private void onTick(TickEvent.Post event) {
      if (!this.isEnabled() || mc.level == null) {
         return;
      }

      if (this.time.is("Cycle")) {
         this.cycleTicks = this.cycleTicks < 0L ? Math.floorMod(mc.level.getDayTime(), 24000L) : (this.cycleTicks + 20L) % 24000L;
      } else {
         this.cycleTicks = -1L;
      }
   }

   @SubscribeEvent
   private void onPacket(PacketEvent event) {
      if (!event.isReceive()) {
         return;
      }

      if (event.getPacket() instanceof ClientboundSetTimePacket && this.overridesTime()) {
         event.cancel();
      } else if (event.getPacket() instanceof ClientboundGameEventPacket packet && isWeatherPacket(packet.getEvent())) {
         this.updateCachedWeather(packet);
         if (this.overridesWeather()) {
            event.cancel();
         }
      }
   }

   private void restoreWeather(ClientLevel level, ClientLevelData levelData) {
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
      Type type = packet.getEvent();
      if (type == ClientboundGameEventPacket.START_RAINING) {
         this.cachedServerRaining = true;
         this.cachedServerRainLevel = Math.max(this.cachedServerRainLevel, 1.0F);
      } else if (type == ClientboundGameEventPacket.STOP_RAINING) {
         this.cachedServerRaining = false;
         this.cachedServerRainLevel = 0.0F;
         this.cachedServerThunderLevel = 0.0F;
      } else if (type == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE) {
         this.cachedServerRainLevel = Math.clamp(packet.getParam(), 0.0F, 1.0F);
         this.cachedServerRaining = this.cachedServerRainLevel > 1.0E-4F;
      } else if (type == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE) {
         this.cachedServerThunderLevel = Math.clamp(packet.getParam(), 0.0F, 1.0F);
      }
   }

   private static boolean isWeatherPacket(Type type) {
      return type == ClientboundGameEventPacket.START_RAINING
         || type == ClientboundGameEventPacket.STOP_RAINING
         || type == ClientboundGameEventPacket.RAIN_LEVEL_CHANGE
         || type == ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE;
   }
}
