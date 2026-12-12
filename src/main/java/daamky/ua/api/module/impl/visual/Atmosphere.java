package daamky.ua.api.module.impl.visual;

import com.mojang.blaze3d.pipeline.RenderTarget;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.utils.render.world.ambience.AmbienceOverlayRenderer;
import java.util.Arrays;

/** Seasons ported from Dimasik: snowy winter, golden autumn, warm summer and blooming spring. */
public class Atmosphere extends Module {
   private static Atmosphere instance;

   private final ModeSetting season = this.register(new ModeSetting("Season", "Season look of the world.", "Winter", "Winter", "Autumn", "Summer", "Spring"));
   private final ModeSetting quality = this.register(new ModeSetting("Quality", "Amount of particle layers.", "Balanced", "Balanced", "Fast", "High"));
   private final NumberSetting overlayStrength = this.register(new NumberSetting("Overlay Strength", "How strongly the season tints the screen. 0 keeps only the particles.", 0.3, 0.0, 1.0, 0.05));
   private final BooleanSetting particles = this.register(new BooleanSetting("Particles", "Falling snow, leaves, pollen and petals.", true));

   private final AmbienceOverlayRenderer overlay = new AmbienceOverlayRenderer("atmosphere");
   private final float[] data = new float[AmbienceOverlayRenderer.FLOATS];

   public Atmosphere() {
      super("Atmosphere", "Seasons: snowy winter, golden autumn, warm summer and blooming spring.", ModuleCategory.WORLD);
      this.quality.visibleWhen(() -> this.particles.getValue());
      instance = this;
   }

   public static Atmosphere getInstance() {
      return instance;
   }

   @Override
   protected void onDisable() {
      this.overlay.close();
   }

   public void render(RenderTarget target) {
      if (!this.isEnabled() || target == null || mc.level == null || mc.player == null) {
         return;
      }

      Arrays.fill(this.data, 0.0F);
      // tint rgb + strength, haze rgb + strength, particle color + opacity
      if (this.season.is("Autumn")) {
         this.fill(16773323, 0.10F, 14468001, 0.10F, 15639623, 0.90F, 0.12F, 2.2F, 1.4F, 0.55F, 0.20F);
      } else if (this.season.is("Summer")) {
         this.fill(16774876, 0.07F, 14083532, 0.06F, 15073181, 0.55F, 0.08F, 0.8F, -0.35F, 0.60F, 0.05F);
      } else if (this.season.is("Spring")) {
         this.fill(0xFFF4F4, 0.07F, 0xE5E1EE, 0.10F, 0xFFE1EF, 0.85F, 0.18F, 1.5F, 0.8F, 0.70F, 0.15F);
      } else {
         this.fill(0xF2F7FF, 0.08F, 14082288, 0.14F, 0xFFFFFF, 0.90F, 0.55F, 1.0F, 1.0F, 0.25F, 0.10F);
      }

      float overlay = Math.clamp(this.overlayStrength.getFloat(), 0.0F, 1.0F);
      this.data[3] *= overlay;
      this.data[7] *= overlay;
      boolean withParticles = this.particles.getValue();
      if (!withParticles) {
         this.data[9] = 0.0F;
      }

      this.data[8] = (float)(System.currentTimeMillis() % 3600000L) / 1000.0F;
      this.data[16] = (float)target.width / (float)Math.max(1, target.height);
      this.data[17] = this.quality.is("Fast") ? 1.0F : (this.quality.is("High") ? 3.0F : 2.0F);
      this.overlay.render(target, this.data);
   }

   private void fill(int tint, float tintAlpha, int haze, float hazeAlpha, int particle, float particleAlpha,
                     float density, float size, float fall, float sway, float wind) {
      this.putRgb(0, tint, tintAlpha);
      this.putRgb(4, haze, hazeAlpha);
      this.data[9] = density;
      this.data[10] = size;
      this.data[11] = wind;
      this.putRgb(12, particle, particleAlpha);
      this.data[18] = fall;
      this.data[19] = sway;
   }

   private void putRgb(int offset, int rgb, float alpha) {
      this.data[offset] = (float)(rgb >> 16 & 0xFF) / 255.0F;
      this.data[offset + 1] = (float)(rgb >> 8 & 0xFF) / 255.0F;
      this.data[offset + 2] = (float)(rgb & 0xFF) / 255.0F;
      this.data[offset + 3] = alpha;
   }
}
