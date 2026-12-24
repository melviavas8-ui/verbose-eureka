package uwukozhurok.daamky.ui.controls;

import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;

public class PanelControl extends Element {
   private final int dt;
   private final int ol;
   private final int pi;
   private final float ab;
   private int ez;
   private float ft;
   private final @Nullable GlassStyle a;
   private float rm = 1.0F;

   public static PanelControl a(GlassStyle glassStyle, float amount) {
      return new PanelControl(glassStyle, amount, 0, 0, 0);
   }

   public static PanelControl a(int value, int value2, float amount2, int value3) {
      return new PanelControl(null, amount2, value, value2, value3);
   }

   public PanelControl a(int value4, float amount3) {
      this.ez = value4;
      this.ft = amount3;
      return this;
   }

   @Override
   protected void e(UiContext uiContext) {
      float amount4 = uiContext.gr;
      if (this.ez != 0) {
         uiContext.a
            .b(
               this.bounds.tx * amount4,
               this.bounds.nt * amount4,
               this.bounds.qu * amount4,
               this.bounds.mj * amount4,
               this.ab * amount4,
               this.ez,
               this.ft
            );
      }

      if (this.a != null) {
         uiContext.a
            .a(
               this.bounds.tx * amount4,
               this.bounds.nt * amount4,
               this.bounds.qu * amount4,
               this.bounds.mj * amount4,
               this.ab * amount4,
               this.a,
               this.rm
            );
      } else {
         uiContext.a
            .a(
               this.bounds.tx * amount4,
               this.bounds.nt * amount4,
               this.bounds.qu * amount4,
               this.bounds.mj * amount4,
               this.ab * amount4,
               Canvas.a(this.ol, this.rm),
               Canvas.a(this.pi, this.rm),
               Math.round(this.dt * this.rm),
               false
            );
         if (this.rm > 0.4F) {
            uiContext.a.c(this.bounds.tx * amount4, this.bounds.nt * amount4, this.bounds.qu * amount4, this.bounds.mj * amount4, this.ab * amount4);
         }
      }
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics) {
      return true;
   }

   private PanelControl(@Nullable GlassStyle glassStyle2, float amount5, int value5, int value6, int value7) {
      this.a = glassStyle2;
      this.ab = amount5;
      this.ol = value5;
      this.pi = value6;
      this.dt = value7;
   }

   public PanelControl a(float amount6) {
      this.rm = amount6;
      return this;
   }
}
