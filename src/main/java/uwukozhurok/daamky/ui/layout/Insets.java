package uwukozhurok.daamky.ui.layout;

public final class Insets {
   public float lx;
   public float jg;
   public float jj;
   public float bp;

   public float bt() {
      return this.jg + this.jj;
   }

   public Insets a(float amount) {
      return this.a(amount, amount, amount, amount);
   }

   public float bm() {
      return this.lx + this.bp;
   }

   public Insets a(float amount2, float amount3, float amount4, float amount5) {
      this.lx = amount2;
      this.jj = amount3;
      this.bp = amount4;
      this.jg = amount5;
      return this;
   }

   public Insets a(float amount6, float amount7) {
      return this.a(amount6, amount7, amount6, amount7);
   }
}
