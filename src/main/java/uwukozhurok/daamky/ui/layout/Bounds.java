package uwukozhurok.daamky.ui.layout;

import java.util.Locale;

public final class Bounds {
   public float nt;
   public float tx;
   public float mj;
   public float qu;

   public float q() {
      return this.nt + this.mj;
   }

   public Bounds a_method36(float amount, float amount2, float amount3, float amount4) {
      this.tx = amount;
      this.nt = amount2;
      this.qu = amount3;
      this.mj = amount4;
      return this;
   }

   public boolean a_method37(float amount5, float amount6, float amount7, float amount8) {
      return this.tx < amount7 && this.tx + this.qu > amount5 && this.nt < amount8 && this.nt + this.mj > amount6;
   }

   public float b() {
      return this.tx + this.qu * 0.5F;
   }

   public float ba() {
      return this.tx + this.qu;
   }

   @Override
   public String toString() {
      return String.format(Locale.ROOT, "[%.1f, %.1f %.1f×%.1f]", this.tx, this.nt, this.qu, this.mj);
   }

   public Bounds a(Bounds bounds) {
      return this.a_method36(bounds.tx, bounds.nt, bounds.qu, bounds.mj);
   }

   public float r() {
      return this.nt + this.mj * 0.5F;
   }

   public boolean b(float amount9, float amount10) {
      return amount9 >= this.tx && amount10 >= this.nt && amount9 < this.tx + this.qu && amount10 < this.nt + this.mj;
   }
}
