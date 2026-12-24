package uwukozhurok.daamky.ui.settings;

import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;
import uwukozhurok.daamky.system.ThemeFeature;

public final class SettingsSidebar extends Element {
   private final float mc;
   private final SpringAnimation bk = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   private final SettingsSidebar.Mode a;
   @Nullable Runnable l;
   @Nullable Runnable j;
   boolean cm;
   @Nullable Runnable i;

   public static void a(Canvas canvas2, float amount, float amount2, float amount3, float amount4, float amount5, boolean enabled, float amount6) {
      canvas2.a(amount, amount2, amount3, amount4, amount5, enabled ? GlassStyle.c : GlassStyle.b, 1.0F);
      if (amount6 > 0.01F) {
         canvas2.a(amount, amount2, amount3, amount4, amount5, Canvas.a(385875967, amount6), Canvas.a(150994943, amount6), 0, false);
      }
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics) {
      return true;
   }

   @Override
   public void p_method191(float amount7) {
      this.bk.c(this.a != SettingsSidebar.Mode.CARD || !this.bc_method55() && !this.cm ? 0.0F : 1.0F);
      this.bk.s(amount7);
      super.p_method191(amount7);
   }

   public SettingsSidebar(SettingsSidebar.Mode mode, float amount8) {
      this.a = mode;
      this.mc = amount8;
   }

   @Override
   public void a(LayoutMetrics layoutMetrics2, boolean enabled2) {
      if (enabled2) {
         Runnable runnable = layoutMetrics2.ey == 1 && this.l != null ? this.l : (layoutMetrics2.ey == 2 && this.j != null ? this.j : this.i);
         if (runnable != null) {
            if (runnable == this.i) {
               UiFeedback.a(UiFeedback.State.PRESS);
            }

            runnable.run();
         }
      }
   }

   @Override
   protected void e(UiContext uiContext) {
      float amount9 = uiContext.gr;
      if (!ThemeFeature.bb()) {
         a(
            uiContext.a,
            this.bounds.tx * amount9,
            this.bounds.nt * amount9,
            this.bounds.qu * amount9,
            this.bounds.mj * amount9,
            this.mc * amount9,
            this.a == SettingsSidebar.Mode.SHEET,
            Math.max(0.0F, this.bk.eg)
         );
      } else {
         byte value = switch (this.a) {
            case SHEET -> 0;
            case CARD -> 1;
            case BANNER -> 2;
         };
         uiContext.a
            .c(
               this.bounds.tx * amount9,
               this.bounds.nt * amount9,
               this.bounds.qu * amount9,
               this.bounds.mj * amount9,
               this.mc * amount9,
               value,
               Math.max(0.0F, this.bk.eg)
            );
      }
   }

   public enum Mode {
      SHEET,
      CARD,
      BANNER;
   }
}
