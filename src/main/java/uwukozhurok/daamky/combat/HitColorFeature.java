package uwukozhurok.daamky.combat;

import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.geometry.ColorProvider;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.events.Subscriptions;

public final class HitColorFeature extends Feature {
   public static final String gf = "combat.hit_color";
   private SettingTypes.ColorChoiceSetting n;
   private static boolean eu;
   static final int gl = -1291911168;
   private SettingTypes.FloatSetting ad;

   @Override
   protected void ah() {
      h(-1291911168);
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      h(this.j());
   }

   public int j() {
      float amount = ClientSettings.em ? Math.min((Float)this.ad.a(), 0.35F) : (Float)this.ad.a();
      return Math.round(amount * 255.0F) << 24 | this.n.f();
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.n = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", HitColorFeature.Preset.class, HitColorFeature.Preset.ICE));
      this.ad = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".strength", 0.2F, 0.9F, 0.6F, 0.05F));
      if (!eu) {
         eu = true;
         configManager.c(setting -> {
            if (setting.ce.startsWith("combat.hit_color.") && !setting.ce.endsWith(".enabled") && ClientRuntime.a_method249().c("combat.hit_color")) {
               h(this.j());
            }
         });
      }
   }

   public static void fw() {
      if (ClientRuntime.a_method249().b("combat.hit_color") instanceof HitColorFeature hitColorFeature && ClientRuntime.a_method249().c("combat.hit_color")) {
         h(hitColorFeature.j());
      }
   }

   public HitColorFeature() {
      super(FeatureDescriptor.b("combat.hit_color").a(FeatureCategory.RENDER).a("drop").a(0, 0).c("hit color", "hitcolor", "damage color", "цвет урона", "цвет удара").a());
   }

   private static void h(int value) {
      Minecraft instance = Minecraft.getInstance();
      if (instance.gameRenderer != null) {
         OverlayTexture overlayTexture = instance.gameRenderer.overlayTexture();
         DynamicTexture texture2 = overlayTexture.texture;
         NativeImage image = texture2.getPixels();
         if (image != null) {
            for (int index = 0; index < 8; index++) {
               for (int index2 = 0; index2 < 16; index2++) {
                  image.setPixel(index2, index, value);
               }
            }

            texture2.upload();
         }
      }
   }

   public static int bp() {
      NativeImage image2 = Minecraft.getInstance().gameRenderer.overlayTexture().texture.getPixels();
      return image2 == null ? 0 : image2.getPixel(0, 3);
   }

   public enum Preset implements ColorProvider {
      ICE(8381439),
      WHITE(16777215),
      GOLD(16767083),
      SCARLET(16724821),
      THEME(-1),
      RAINBOW(-2);

      final int ae;

      @Override
      public int aa() {
         return this == THEME
            ? ThemeColors.nh & 16777215
            : (this == RAINBOW ? ThemeColors.a((float)(System.nanoTime() / 1.0E9 * 0.07999999999999999 % 1.0), 0.6F, 1.0F) & 16777215 : this.ae);
      }

      Preset(int value2) {
         this.ae = value2;
      }
   }
}
