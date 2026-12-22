package ru.morevisuals.world;

import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.world.attribute.EnvironmentAttributes;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;

public final class AmbienceFeature extends Feature {
   private SettingTypes.EnumSetting bc;
   private SettingTypes.EnumSetting am;
   public static final String eo = "world.ambience";
   private SettingTypes.FloatSetting bb;

   static int e(int value, int value2, float amount) {
      if (amount <= 0.0F) {
         return value;
      }

      float amount2 = (value >> 16 & 0xFF) / 255.0F;
      float amount3 = (value >> 8 & 0xFF) / 255.0F;
      float amount4 = (value & 0xFF) / 255.0F;
      float amount5 = (value2 >> 16 & 0xFF) / 255.0F;
      float amount6 = (value2 >> 8 & 0xFF) / 255.0F;
      float amount7 = (value2 & 0xFF) / 255.0F;
      float amount8 = 0.21260001F * amount2 + 0.71520007F * amount3 + 0.07220001F * amount4;
      float amount9 = Math.max(0.001F, 0.21260001F * amount5 + 0.71520007F * amount6 + 0.07220001F * amount7);
      float amount10 = amount8 / amount9;
      amount2 += (Math.min(1.0F, amount5 * amount10) - amount2) * amount;
      amount3 += (Math.min(1.0F, amount6 * amount10) - amount3) * amount;
      amount4 += (Math.min(1.0F, amount7 * amount10) - amount4) * amount;
      return value & 0xFF000000 | Math.round(amount2 * 255.0F) << 16 | Math.round(amount3 * 255.0F) << 8 | Math.round(amount4 * 255.0F);
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.am = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".look", AmbienceFeature.Mode.class, AmbienceFeature.Mode.ICE));
      this.bb = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".strength", 0.0F, 1.0F, 0.6F, 0.05F));
      this.bc = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".edge", AmbienceFeature.Mode2.class, AmbienceFeature.Mode2.SOFT));
   }

   public AmbienceFeature() {
      super(
         FeatureDescriptor.b("world.ambience")
            .a(FeatureCategory.WORLD)
            .a("mountain")
            .a(0, 0)
            .c("ambience", "custom fog", "fog color", "sky color", "атмосфера", "туман", "цвет неба")
            .a()
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      MvHooks.environment = this::a;
      MvHooks.fog = this::a;
   }

   @Override
   protected void ah() {
      MvHooks.environment = MvHooks.NO_ENV;
      MvHooks.fog = MvHooks.NO_FOG;
   }

   private Object a(Object result, Object result2, Object result3) {
      ClientWorld world2 = MinecraftClient.getInstance().world;
      if (world2 != null && result == world2.getEnvironmentAttributes() && result3 instanceof Integer result4) {
         AmbienceFeature.Mode mode = (AmbienceFeature.Mode)this.am.a();
         float amount11 = (Float)this.bb.a();
         if (result2 == EnvironmentAttributes.SKY_COLOR_VISUAL) {
            return e(result4, mode.yl, amount11);
         } else if (result2 == EnvironmentAttributes.FOG_COLOR_VISUAL) {
            return e(result4, mode.rl, amount11);
         } else if (result2 == EnvironmentAttributes.SKY_LIGHT_COLOR_VISUAL) {
            return e(result4, mode.kc, amount11 * 0.5F);
         } else {
            return result2 == EnvironmentAttributes.CLOUD_COLOR_VISUAL ? e(result4, mode.ec, amount11 * 0.6F) : result3;
         }
      } else {
         return result3;
      }
   }

   private float a(float amount12, float amount13) {
      AmbienceFeature.Mode2 mode2 = (AmbienceFeature.Mode2)this.bc.a();
      if (mode2 == AmbienceFeature.Mode2.VANILLA) {
         return amount12;
      } else {
         MinecraftClient instance = MinecraftClient.getInstance();
         if (instance.player != null
            && instance.gameRenderer.getCamera().getSubmersionType() == CameraSubmersionType.NONE
            && !instance.player.hasStatusEffect(StatusEffects.BLINDNESS)
            && !instance.player.hasStatusEffect(StatusEffects.DARKNESS)) {
            return mode2 == AmbienceFeature.Mode2.SOFT ? Math.min(amount12, amount13 * 0.55F) : Math.max(amount12, amount13 - 2.0F);
         } else {
            return amount12;
         }
      }
   }

   public enum Mode {
      ICE(-8395777, -6103566, -3280897, -1837313),
      DAWN(-20342, -14686, -8772, -6442),
      SUNSET(-34212, -1143188, -15718, -14666),
      NEON(-6521601, -9347879, -3556609, -2306049);

      final int rl;
      final int yl;
      final int ec;
      final int kc;

      Mode(int value3, int value4, int value5, int value6) {
         this.yl = value3;
         this.rl = value4;
         this.kc = value5;
         this.ec = value6;
      }
   }

   public enum Mode2 {
      VANILLA,
      SOFT,
      FAR;
   }
}
