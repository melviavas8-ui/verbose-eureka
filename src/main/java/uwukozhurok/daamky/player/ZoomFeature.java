package uwukozhurok.daamky.player;

import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import net.minecraft.client.Minecraft;
import uwukozhurok.daamky.animation.ExponentialAnimation;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.policy.PolicyCapability;

public final class ZoomFeature extends Feature {
   private SettingTypes.FloatSetting ay_recovered1;
   private long ay_recovered2;
   public static final String gl = "player.zoom";
   private float as;
   private final ExponentialAnimation f = new ExponentialAnimation(120, 0.1F);
   private final SpringAnimation d = SpringAnimation.b(1.0F, SpringPreset.SOFT);
   private SettingTypes.BooleanSetting bu;

   private boolean av() {
      Minecraft instance = Minecraft.getInstance();
      return instance.screen == null && instance.player != null && QjangleHooks.zoomHeld.getAsBoolean();
   }

   public float cc() {
      return Math.max(1.0F, this.d.eg);
   }

   @Override
   protected void ah() {
      QjangleHooks.fov = QjangleHooks.NO_FOV;
      QjangleHooks.scroll = QjangleHooks.NO_SCROLL;
      QjangleHooks.turnScale = 1.0;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ay_recovered1 = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".strength", 2.0F, 10.0F, 4.0F, 0.5F)
            .a(result -> "×" + (result.floatValue() == Math.rint(result.floatValue()) ? Integer.toString(Math.round(result)) : Float.toString(result)).replace('.', ','))
      );
      this.bu = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".wheel", true));
   }

   private boolean a(double amount) {
      if ((Boolean)this.bu.a() && this.av() && amount != 0.0) {
         this.as = Math.max(2.0F, Math.min(10.0F, this.as * (amount > 0.0 ? 1.25F : 0.8F)));
         return true;
      } else {
         return false;
      }
   }

   public ZoomFeature() {
      super(
         FeatureDescriptor.b("player.zoom")
            .a(FeatureCategory.PLAYER)
            .a("search")
            .a(0, 0)
            .a(new PolicyCapability[]{PolicyCapability.ZOOM})
            .c("zoom", "optifine zoom", "зум", "приближение", "бинокль")
            .a(true)
            .a()
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.as = (Float)this.ay_recovered1.a();
      this.d.a_method1(1.0F);
      this.ay_recovered2 = 0L;
      QjangleHooks.fov = this::b;
      QjangleHooks.scroll = this::a;
   }

   private float b(float amount2, boolean enabled) {
      if (!enabled) {
         return amount2;
      }

      long timestamp = System.nanoTime();
      float amount3 = this.ay_recovered2 == 0L ? 0.0F : (float)(timestamp - this.ay_recovered2) / 1.0E9F;
      this.ay_recovered2 = timestamp;
      boolean enabled2 = this.av();
      if (!enabled2) {
         this.as = (Float)this.ay_recovered1.a();
      }

      this.d.c(enabled2 ? this.as : 1.0F);

      for (int index = this.f.j(amount3); index > 0; index--) {
         this.d.s(this.f.bo());
      }

      float amount4 = Math.max(1.0F, this.d.eg);
      QjangleHooks.turnScale = 1.0 / amount4;
      return amount2 / amount4;
   }
}
