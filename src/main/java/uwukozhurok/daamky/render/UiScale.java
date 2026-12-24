package uwukozhurok.daamky.render;

import uwukozhurok.daamky.core.ClientSettings;

public final class UiScale {
   public static final float el = 0.6F;
   public static final float sy = 3.0F;

   private UiScale() {
   }

   public static float a(int value, int value2, float amount) {
      if (value > 0 && value2 > 0) {
         float amount2 = Math.min(value2 / 1080.0F, value / 1920.0F) * amount * ClientSettings.db;
         return Math.max(0.6F, Math.min(3.0F, amount2));
      } else {
         return 1.0F;
      }
   }
}
