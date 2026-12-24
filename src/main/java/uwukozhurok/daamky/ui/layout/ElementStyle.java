package uwukozhurok.daamky.ui.layout;

public final class ElementStyle {
   public float og;
   public float ok;
   public ElementStyle.Alignment c_recovered1;
   public float mg;
   public float kx;
   public final Insets a_recovered1;
   public SizeSpec c_recovered2 = SizeSpec.d;
   public float dc;
   public SizeSpec a_recovered2 = SizeSpec.d;
   public float rw = Float.MAX_VALUE;

   float z(float amount) {
      return Math.max(this.og, Math.min(this.kx, amount));
   }

   public ElementStyle() {
      this.kx = Float.MAX_VALUE;
      this.a_recovered1 = new Insets();
      this.dc = 1.0F;
      this.c_recovered1 = ElementStyle.Alignment.AUTO;
   }

   float i(float amount2) {
      return Math.max(this.mg, Math.min(this.rw, amount2));
   }

   public enum Alignment {
      AUTO,
      START,
      CENTER,
      END,
      STRETCH;
   }
}
