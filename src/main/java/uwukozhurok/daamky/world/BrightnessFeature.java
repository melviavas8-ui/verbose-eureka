package uwukozhurok.daamky.world;

import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.policy.PolicyCapability;

public final class BrightnessFeature extends Feature {
   private SettingTypes.EnumSetting t;
   public static final String fv = "world.brightness";
   private SettingTypes.FloatSetting e;

   private float a(int value, float amount) {
      LocalPlayer player2 = Minecraft.getInstance().player;
      if (player2 != null && !player2.hasEffect(MobEffects.DARKNESS) && !player2.hasEffect(MobEffects.BLINDNESS)) {
         float amount2 = (float)ClientRuntime.a_method248().b(this.featureId() + ".strength", ((Float)this.e.a()).floatValue());

         return switch ((BrightnessFeature.Mode)this.t.a()) {
            case SMART -> value == 0 ? Math.max(amount, 0.12F + 0.38000003F * amount2) : amount;
            case GAMMA -> value == 6 ? Math.max(amount, 1.0F + 4.0F * amount2) : amount;
            case NIGHT_VISION -> value == 3 ? Math.max(amount, amount2) : amount;
         };
      } else {
         return amount;
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.t = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".mode", BrightnessFeature.Mode.class, BrightnessFeature.Mode.SMART));
      this.e = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".strength", 0.0F, 1.0F, 0.6F, 0.05F));
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      QjangleHooks.light = this::a;
   }

   @Override
   protected void ah() {
      QjangleHooks.light = QjangleHooks.NO_LIGHT;
   }

   public BrightnessFeature() {
      super(
         FeatureDescriptor.b("world.brightness")
            .a(FeatureCategory.RENDER)
            .a("sun")
            .a(0, 0)
            .a(new PolicyCapability[]{PolicyCapability.BRIGHTNESS})
            .c("fullbright", "full bright", "gamma", "гамма", "яркость", "фулбрайт")
            .a()
      );
   }

   public enum Mode {
      SMART,
      GAMMA,
      NIGHT_VISION;
   }
}
