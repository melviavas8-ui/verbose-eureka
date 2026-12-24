package uwukozhurok.daamky.ui.layout;

public final class SizeSpec {
   public static final SizeSpec d = new SizeSpec(SizeSpec.Unit.AUTO, 0.0F);
   public final float gp;
   public static final SizeSpec b = new SizeSpec(SizeSpec.Unit.FILL, 0.0F);
   public final SizeSpec.Unit a;

   public static SizeSpec b(float amount) {
      return new SizeSpec(SizeSpec.Unit.PERCENT, amount);
   }

   public static SizeSpec a(float amount2) {
      return new SizeSpec(SizeSpec.Unit.FIXED, amount2);
   }

   private SizeSpec(SizeSpec.Unit unit, float amount3) {
      this.a = unit;
      this.gp = amount3;
   }

   float b(float amount4, float amount5) {
      return switch (this.a) {
         case AUTO -> amount5;
         case FIXED -> this.gp;
         case PERCENT -> Float.isFinite(amount4) ? amount4 * this.gp : amount5;
         case FILL -> Float.isFinite(amount4) ? amount4 : amount5;
      };
   }

   public enum Unit {
      AUTO,
      FIXED,
      PERCENT,
      FILL;
   }
}
