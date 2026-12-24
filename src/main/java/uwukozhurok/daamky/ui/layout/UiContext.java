package uwukozhurok.daamky.ui.layout;

import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.render.canvas.Canvas;

public final class UiContext {
   public @Nullable Element o;
   public @Nullable Element m;
   float ev;
   float ge;
   public float fe;
   public float cl;
   public Canvas a;
   float ha;
   public @Nullable Element c;
   float pu;
   public boolean bo;
   public float gr = 1.0F;

   public float w(float amount) {
      return Math.round(amount * this.fe) / this.fe;
   }

   public boolean a(Bounds bounds) {
      return bounds.a_method37(this.ge, this.ha, this.pu, this.ev);
   }

   public boolean c(float amount2, float amount3) {
      return amount3 >= this.ha && amount2 <= this.ev;
   }

   public boolean c(Element element) {
      return element.d_method52(this.o);
   }

   public UiContext() {
      this.fe = 1.0F;
      this.ge = -Float.MAX_VALUE;
      this.ha = -Float.MAX_VALUE;
      this.pu = Float.MAX_VALUE;
      this.ev = Float.MAX_VALUE;
   }

   public boolean a(Element element2) {
      return this.bo && this.c == element2;
   }

   public float aa(float amount4) {
      return amount4 * this.gr;
   }
}
