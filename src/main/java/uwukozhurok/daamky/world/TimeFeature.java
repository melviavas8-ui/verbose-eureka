package uwukozhurok.daamky.world;

import java.time.LocalTime;
import java.util.Locale;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.policy.PolicyCapability;

public final class TimeFeature extends Feature {
   private double b = Double.NaN;
   private SettingTypes.FloatSetting bg;
   public static final String am = "world.time";
   private long eb;
   private SettingTypes.EnumSetting h;
   private static final double n = 24000.0;

   @Override
   protected void ah() {
      QjangleHooks.dayTime = null;
   }

   public TimeFeature() {
      super(FeatureDescriptor.b("world.time").a(FeatureCategory.RENDER).a("sun").a(0, 0).a(new PolicyCapability[]{PolicyCapability.WORLD_CLIENT}).c("time changer", "time", "время", "день", "ночь").a());
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.b = Double.NaN;
      this.eb = 0L;
      QjangleHooks.dayTime = this::a;
   }

   static String a(float amount) {
      int value = Math.round(amount * 60.0F) % 1440;
      return String.format(Locale.ROOT, "%d:%02d", value / 60, value % 60);
   }

   private long a(long time2) {
      double amount2 = a(this.h.a() == TimeFeature.Mode.REAL ? LocalTime.now().toSecondOfDay() / 3600.0 : ((Float)this.bg.a()).floatValue());
      if (Double.isNaN(this.b)) {
         this.b = Math.floorMod(time2, 24000L);
      }

      long timestamp = System.nanoTime();
      if (timestamp - this.eb > 1000000L) {
         float amount3 = this.eb == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.eb) / 1.0E9F);
         this.eb = timestamp;
         double amount4 = amount2 - this.b;
         if (amount4 > 12000.0) {
            amount4 -= 24000.0;
         }

         if (amount4 < -12000.0) {
            amount4 += 24000.0;
         }

         this.b = this.b + amount4 * Math.min(1.0, amount3 * 2.1999999999999997);
         this.b = (this.b % 24000.0 + 24000.0) % 24000.0;
      }

      return Math.floorDiv(time2, 24000L) * 24000L + (long)this.b;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.h = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".mode", TimeFeature.Mode.class, TimeFeature.Mode.FIXED));
      this.bg = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".hour", 0.0F, 24.0F, 12.0F, 0.25F).a(TimeFeature::a));
   }

   static double a(double amount5) {
      return Math.floorMod(Math.round((amount5 - 6.0) * 1000.0), 24000L);
   }

   public enum Mode {
      FIXED,
      REAL;
   }
}
