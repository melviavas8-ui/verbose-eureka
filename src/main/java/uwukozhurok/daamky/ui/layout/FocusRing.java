package uwukozhurok.daamky.ui.layout;

import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;

public final class FocusRing {
   private final SpringAnimation aq = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);

   public void a(UiContext uiContext, Bounds bounds, float amount) {
      float amount2 = Math.max(0.0F, Math.min(1.0F, this.aq.eg));
      if (!(amount2 <= 0.01F)) {
         Canvas canvas2 = uiContext.a;
         float amount3 = uiContext.gr;
         float amount4 = 2.0F + (1.0F - amount2) * 3.0F;
         float amount5 = (bounds.tx - amount4) * amount3;
         float amount6 = (bounds.nt - amount4) * amount3;
         float amount7 = (bounds.qu + 2.0F * amount4) * amount3;
         float amount8 = (bounds.mj + 2.0F * amount4) * amount3;
         float amount9 = (amount + amount4) * amount3;
         canvas2.a(
            amount5 - 2.0F * amount3, amount6 - 2.0F * amount3, amount7 + 4.0F * amount3, amount8 + 4.0F * amount3, amount9 + 2.0F * amount3, 4.0F * amount3, Canvas.a(ThemeColors.cf, amount2 * 0.55F)
         );
         canvas2.a(amount5, amount6, amount7, amount8, amount9, 2.0F * amount3, Canvas.a(ThemeColors.nh, amount2));
      }
   }

   public void b(float amount10, boolean enabled) {
      this.aq.c(enabled ? 1.0F : 0.0F);
      this.aq.s(amount10);
   }
}
