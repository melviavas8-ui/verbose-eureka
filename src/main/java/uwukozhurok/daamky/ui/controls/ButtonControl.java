package uwukozhurok.daamky.ui.controls;

import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.Bounds;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.TextMetrics;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.ui.layout.FocusRing;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;

public class ButtonControl extends Element {
   private final Runnable d_recovered1;
   private final SpringAnimation g;
   private final SpringAnimation bc;
   private @Nullable Icon d_recovered2;
   private float sg = 34.0F;
   private float nq;
   private String r = "";
   private final Supplier b;
   private final ButtonControl.Mode a;
   private static final FontStyle ao = FontStyle.a(FontFace.GOLOS_500, 14.0F);
   private boolean eo;
   private final FocusRing l;

   @Override
   public void a(LayoutMetrics layoutMetrics, boolean enabled) {
      if (enabled && !this.co()) {
         UiFeedback.a(UiFeedback.State.PRESS);
         this.d_recovered1.run();
      }
   }

   public ButtonControl a(float amount) {
      this.sg = amount;
      this.io();
      return this;
   }

   @Override
   public boolean e(int value, int value2) {
      if (value != 257 && value != 335 && value != 32) {
         return false;
      }

      this.by();
      return true;
   }

   @Override
   protected void e(UiContext uiContext) {
      Canvas canvas2 = uiContext.a;
      Bounds bounds2 = this.bounds;
      float amount2 = uiContext.gr;
      float amount3 = Math.max(0.0F, this.g.eg);
      float amount4 = 1.0F - 0.03F * Math.max(0.0F, this.bc.eg);
      float amount5 = -amount3;
      boolean enabled2 = this.co();
      int value3;
      int value4;
      int value5;
      byte value6;
      switch (this.a) {
         case PRIMARY:
            value3 = ThemeColors.a(ThemeColors.a(ThemeColors.ws, ThemeColors.nh, 0.35F), -1, 0.1F * amount3);
            value4 = ThemeColors.a(ThemeColors.z, ThemeColors.nh, 0.15F + 0.12F * amount3);
            value5 = ThemeColors.uy;
            value6 = 70;
            break;
         case SECONDARY:
         default:
            value3 = ThemeColors.a(620756991, 956301311, amount3);
            value4 = ThemeColors.a(318767103, 587202559, amount3);
            value5 = -788999;
            value6 = 40;
            break;
         case GHOST:
            value3 = Canvas.a(654311423, amount3);
            value4 = Canvas.a(419430399, amount3);
            value5 = ThemeColors.a(ThemeColors.ua, -788999, amount3);
            value6 = 0;
            break;
         case DANGER:
            value3 = ThemeColors.a(-30058, -23635, amount3);
            value4 = ThemeColors.a(ThemeColors.kn, -35967, amount3);
            value5 = -14940663;
            value6 = 60;
      }

      if (enabled2) {
         value3 = 352321535;
         value4 = 218103807;
         value5 = 1123284473;
         value6 = 0;
      }

      canvas2.a_method108().pose().pushMatrix();

      try {
         float amount6 = bounds2.b() * amount2;
         float amount7 = bounds2.r() * amount2;
         canvas2.a_method108().pose().translate(amount6, amount7 + amount5 * amount2);
         canvas2.a_method108().pose().scale(amount4, amount4);
         canvas2.a_method108().pose().translate(-amount6, -amount7);
         float amount8 = Math.min(bounds2.mj * 0.5F, this.eo ? bounds2.mj * 0.5F : 10.0F);
         if (this.a == ButtonControl.Mode.PRIMARY && !enabled2) {
            canvas2.b(
               bounds2.tx * amount2, bounds2.nt * amount2, bounds2.qu * amount2, bounds2.mj * amount2, amount8 * amount2, ThemeColors.w(Math.round(112.0F + 64.0F * amount3)), 12.0F + 4.0F * amount3
            );
         }

         canvas2.a(
            bounds2.tx * amount2,
            bounds2.nt * amount2,
            bounds2.qu * amount2,
            bounds2.mj * amount2,
            amount8 * amount2,
            value3,
            value4,
            value6,
            this.a != ButtonControl.Mode.GHOST && amount3 > 0.4F && !enabled2
         );
         String text = (String)this.b.get();
         float amount9 = 18.0F;
         float amount10 = TextMetrics.a(ao, text);
         float amount11 = this.d_recovered2 != null && !text.isEmpty() ? 8.0F : 0.0F;
         float amount12 = amount10 + (this.d_recovered2 != null ? amount9 + amount11 : 0.0F);
         float amount13 = bounds2.b() - amount12 * 0.5F;
         if (this.d_recovered2 != null) {
            canvas2.a(this.d_recovered2, amount13 * amount2, (bounds2.r() - amount9 * 0.5F) * amount2, amount9 * amount2, value5);
            amount13 += amount9 + amount11;
         }

         if (!text.isEmpty() && TextMetrics.a_method38(ao)) {
            canvas2.a(ao, text, amount13 * amount2, canvas2.a(ao, amount7), value5);
         }
      } finally {
         canvas2.a_method108().pose().popMatrix();
      }
   }

   @Override
   protected void a(float amount14, float amount15, float[] values) {
      this.r = (String)this.b.get();
      float amount16 = this.sg >= 40.0F ? 20.0F : (this.sg <= 28.0F ? 12.0F : 16.0F);
      values[0] = TextMetrics.a(ao, this.r) + (this.d_recovered2 != null ? 18.0F + (this.r.isEmpty() ? 0.0F : 8.0F) : 0.0F) + 2.0F * amount16;
      values[1] = this.sg;
   }

   @Override
   public void p_method191(float amount17) {
      if (!((String)this.b.get()).equals(this.r)) {
         this.io();
      }

      this.nq = Math.max(0.0F, this.nq - amount17);
      this.g.c(this.bc_method55() && !this.co() ? 1.0F : 0.0F);
      this.bc.c((!this.j() || !this.bc_method55()) && !(this.nq > 0.0F) ? 0.0F : 1.0F);
      this.g.s(amount17);
      this.bc.s(amount17);
      this.l.b(amount17, this.ei());
      super.p_method191(amount17);
   }

   @Override
   protected void a(UiContext uiContext2) {
      this.l.a(uiContext2, this.bounds, 10.0F);
   }

   public void by() {
      if (!this.co()) {
         this.nq = 0.12F;
         UiFeedback.a(UiFeedback.State.PRESS);
         this.d_recovered1.run();
      }
   }

   public ButtonControl a(@Nullable Icon icon) {
      this.d_recovered2 = icon;
      this.io();
      return this;
   }

   public ButtonControl a() {
      this.eo = true;
      return this;
   }

   @Override
   public String ci() {
      return (String)this.b.get();
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics2) {
      return layoutMetrics2.ey == 0;
   }

   public ButtonControl(Supplier supplier, ButtonControl.Mode mode, Runnable runnable) {
      this.g = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      this.bc = SpringAnimation.b(0.0F, SpringPreset.STIFF);
      this.l = new FocusRing();
      this.b = supplier;
      this.a = mode;
      this.d_recovered1 = runnable;
      this.c(true);
   }

   public enum Mode {
      PRIMARY,
      SECONDARY,
      GHOST,
      DANGER;
   }
}
