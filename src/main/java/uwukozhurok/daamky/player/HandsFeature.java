package uwukozhurok.daamky.player;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Locale;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;

public final class HandsFeature extends Feature {
   private SettingTypes.FloatSetting bf;
   private SettingTypes.FloatSetting s;
   private SettingTypes.FloatSetting bc;
   private SettingTypes.EnumSetting bj;
   public static final String dn = "player.hands";
   private SettingTypes.FloatSetting d;
   private SettingTypes.BooleanSetting aj;
   private SettingTypes.FloatSetting al;
   private SettingTypes.FloatSetting n;
   private SettingTypes.FloatSetting z;

   private void a(PoseStack matrices, boolean enabled, boolean enabled2) {
      HandsFeature.Preset preset2 = (HandsFeature.Preset)this.bj.a();
      float amount = enabled ? 1.0F : -1.0F;
      float amount2 = preset2.cr * (Float)this.bc.a();
      boolean enabled3 = (Boolean)this.aj.a();
      matrices.translate(
         (preset2.e + (enabled3 ? (Float)this.z.a() : 0.0F)) * amount, preset2.jl + (enabled3 ? (Float)this.s.a() : 0.0F), preset2.bu - (enabled3 ? (Float)this.bf.a() : 0.0F)
      );
      matrices.translate(0.56000006F * amount, -0.5199999F, -0.7200001F);
      if (enabled3) {
         matrices.mulPose(Axis.YP.rotationDegrees((Float)this.al.a() * amount));
         matrices.mulPose(Axis.XP.rotationDegrees((Float)this.n.a()));
         matrices.mulPose(Axis.ZP.rotationDegrees((Float)this.d.a() * amount));
      }

      matrices.scale(amount2, amount2, amount2);
      matrices.translate(-0.56000006F * amount, 0.5199999F, 0.7200001F);
   }

   public HandsFeature() {
      super(FeatureDescriptor.b("player.hands").a(FeatureCategory.PLAYER).a("hand").a(0, 0).c("viewmodel", "view model", "custom hand", "руки", "вьюмодель", "положение рук").a());
   }

   static String b(float amount3) {
      return (amount3 > 0.0F ? "+" : "") + Math.round(amount3) + "°";
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      QjangleHooks.hands = this::a;
   }

   static String k(float amount4) {
      return (amount4 > 0.0F ? "+" : "") + String.format(Locale.ROOT, "%.2f", amount4).replace('.', ',');
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.bj = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".preset", HandsFeature.Preset.class, HandsFeature.Preset.COMPACT));
      this.bc = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".size", 0.6F, 1.3F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %"));
      this.aj = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".fine", false));
      this.z = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".x", -0.5F, 0.5F, 0.0F, 0.01F).a(HandsFeature::k));
      this.s = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".y", -0.5F, 0.5F, 0.0F, 0.01F).a(HandsFeature::k));
      this.bf = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".z", -0.5F, 0.5F, 0.0F, 0.01F).a(HandsFeature::k));
      this.n = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".pitch", -60.0F, 60.0F, 0.0F, 1.0F).a(HandsFeature::b));
      this.al = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".yaw", -60.0F, 60.0F, 0.0F, 1.0F).a(HandsFeature::b));
      this.d = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".roll", -60.0F, 60.0F, 0.0F, 1.0F).a(HandsFeature::b));

      for (SettingTypes.FloatSetting floatSetting : new SettingTypes.FloatSetting[]{this.z, this.s, this.bf, this.n, this.al, this.d}) {
         floatSetting.a((java.util.function.BooleanSupplier)this.aj::a);
      }
   }

   @Override
   protected void ah() {
      QjangleHooks.hands = null;
   }

   public enum Preset {
      CLASSIC(0.0F, 0.0F, 0.0F, 1.0F),
      COMPACT(0.059999995F, -0.040000003F, -0.020000001F, 0.8F),
      LOW(0.0F, -0.14000002F, 0.0F, 0.95F),
      WIDE(0.12F, -0.050000004F, 0.040000003F, 0.9F);

      final float jl;
      final float bu;
      final float cr;
      final float e;

      Preset(float amount5, float amount6, float amount7, float amount8) {
         this.e = amount5;
         this.jl = amount6;
         this.bu = amount7;
         this.cr = amount8;
      }
   }
}
