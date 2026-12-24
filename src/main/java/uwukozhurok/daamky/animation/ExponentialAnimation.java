package uwukozhurok.daamky.animation;

public final class ExponentialAnimation {
   private float jp;
   private final float jv;
   private final float qc;

   public ExponentialAnimation(int value, float amount) {
      this.qc = 1.0F / value;
      this.jv = amount;
   }

   public float as() {
      return this.jp / this.qc;
   }

   public float bo() {
      return this.qc;
   }

   public int j(float amount2) {
      if (amount2 > this.jv) {
         amount2 = this.qc;
      }

      this.jp = this.jp + Math.max(0.0F, amount2);
      int value2 = (int)(this.jp / this.qc);
      this.jp = this.jp - value2 * this.qc;
      return value2;
   }
}
