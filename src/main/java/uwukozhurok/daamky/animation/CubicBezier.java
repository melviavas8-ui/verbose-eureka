package uwukozhurok.daamky.animation;

public final class CubicBezier {
   public static final CubicBezier a = new CubicBezier(0.2F, 0.0F, 0.0F, 1.0F);
   public static final CubicBezier c = new CubicBezier(0.0F, 0.0F, 0.0F, 1.0F);
   public static final CubicBezier b = new CubicBezier(0.3F, 0.0F, 1.0F, 1.0F);
   private final float lf;
   private final float hb;
   private final float dy;
   public static final CubicBezier d = new CubicBezier(0.3F, 0.0F, 0.1F, 1.0F);
   private final float ui;

   public float a(float amount) {
      if (amount <= 0.0F) {
         return 0.0F;
      }

      if (amount >= 1.0F) {
         return 1.0F;
      }

      float amount2 = amount;

      for (int index = 0; index < 8; index++) {
         float amount3 = m(amount2, this.lf, this.dy) - amount;
         float amount4 = k(amount2, this.lf, this.dy);
         if (Math.abs(amount3) < 1.0E-5F || Math.abs(amount4) < 1.0E-6F) {
            break;
         }

         amount2 -= amount3 / amount4;
      }

      if (amount2 < 0.0F || amount2 > 1.0F || Math.abs(m(amount2, this.lf, this.dy) - amount) > 0.001F) {
         float amount5 = 0.0F;
         float amount6 = 1.0F;
         amount2 = amount;

         for (int index2 = 0; index2 < 24; index2++) {
            float amount7 = m(amount2, this.lf, this.dy);
            if (amount7 < amount) {
               amount5 = amount2;
            } else {
               amount6 = amount2;
            }

            amount2 = (amount5 + amount6) * 0.5F;
         }
      }

      return m(amount2, this.ui, this.hb);
   }

   private static float k(float amount8, float amount9, float amount10) {
      float amount11 = 1.0F - amount8;
      return 3.0F * amount11 * amount11 * amount9 + 6.0F * amount11 * amount8 * (amount10 - amount9) + 3.0F * amount8 * amount8 * (1.0F - amount10);
   }

   public CubicBezier(float amount12, float amount13, float amount14, float amount15) {
      this.lf = amount12;
      this.ui = amount13;
      this.dy = amount14;
      this.hb = amount15;
   }

   private static float m(float amount16, float amount17, float amount18) {
      float amount19 = 1.0F - amount16;
      return 3.0F * amount19 * amount19 * amount16 * amount17 + 3.0F * amount19 * amount16 * amount16 * amount18 + amount16 * amount16 * amount16;
   }
}
