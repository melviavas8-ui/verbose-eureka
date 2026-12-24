package uwukozhurok.daamky.ui.controls;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.ui.layout.FocusRing;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;

public class ValueControl extends Element {
   private float cc;
   private static final float dd = 8.0F;
   private final IntSupplier b;
   private float tj;
   private final IntConsumer a;
   private final FocusRing f = new FocusRing();
   private static final float my = 10.0F;
   private static final float lj = 92.0F;
   private int kp;
   private static final float sm = 12.0F;
   private float gh;
   private int iu;

   private void ii() {
      int value = ThemeColors.a(this.gh, this.tj, this.cc) & 16777215;
      this.iu = value;
      this.a.accept(value);
   }

   @Override
   public void p_method191(float amount) {
      this.f.b(amount, this.ei());
      super.p_method191(amount);
   }

   @Override
   protected void a(UiContext uiContext) {
      this.f.a(uiContext, this.bounds, 4.0F);
   }

   @Override
   public boolean e(int value2, int value3) {
      this.gn();
      switch (value2) {
         case 262:
            this.gh = (this.gh + 0.01F) % 1.0F;
            break;
         case 263:
            this.gh = (this.gh + 0.98999995F) % 1.0F;
            break;
         case 264:
            this.cc = Math.max(0.0F, this.cc - 0.040000003F);
            break;
         case 265:
            this.cc = Math.min(1.0F, this.cc + 0.040000003F);
            break;
         default:
            return false;
      }

      this.ii();
      return true;
   }

   @Override
   protected void e(UiContext uiContext2) {
      this.gn();
      Canvas canvas2 = uiContext2.a;
      float amount2 = uiContext2.gr;
      float amount3 = this.ao();
      float amount4 = this.bounds.nt;
      float amount5 = this.n();
      int value4 = ThemeColors.a(this.gh, 1.0F, 1.0F);
      canvas2.a(amount3 * amount2, amount4 * amount2, amount5 * amount2, 92.0F * amount2, -1, value4);
      canvas2.a(amount3 * amount2, amount4 * amount2, amount5 * amount2, 92.0F * amount2, 0.0F, 0, -16777216, 0, false);
      canvas2.a(amount3 * amount2, amount4 * amount2, amount5 * amount2, 92.0F * amount2, 2.0F * amount2, 1.0F * amount2, 872415231);
      float amount6 = this.p();
      float amount7 = amount5 / 6.0F;

      for (int index = 0; index < 6; index++) {
         canvas2.a(
            (amount3 + index * amount7) * amount2,
            amount6 * amount2,
            (amount7 + 0.5F) * amount2,
            12.0F * amount2,
            ThemeColors.a(index / 6.0F, 1.0F, 1.0F),
            ThemeColors.a((index + 1) / 6.0F % 1.0F, 1.0F, 1.0F)
         );
      }

      canvas2.a(amount3 * amount2, amount6 * amount2, amount5 * amount2, 12.0F * amount2, 2.0F * amount2, 1.0F * amount2, 872415231);
      int value5 = ThemeColors.a(this.gh, this.tj, this.cc);
      float amount8 = amount3 + this.tj * amount5;
      float amount9 = amount4 + (1.0F - this.cc) * 92.0F;
      canvas2.a(amount8 * amount2, amount9 * amount2, 6.0F * amount2, value5, value5, 0);
      canvas2.a((amount8 - 7.0F) * amount2, (amount9 - 7.0F) * amount2, 14.0F * amount2, 14.0F * amount2, 7.0F * amount2, 2.0F * amount2, -1);
      float amount10 = amount3 + this.gh * amount5;
      canvas2.a((amount10 - 3.0F) * amount2, (amount6 - 3.0F) * amount2, 6.0F * amount2, 18.0F * amount2, 3.0F * amount2, -1, -2497812, 60, true);
      float amount11 = amount3 + amount5 + 12.0F + 8.0F;
      float amount12 = amount6 + 6.0F;
      canvas2.b((amount11 - 8.0F) * amount2, (amount12 - 8.0F) * amount2, 16.0F * amount2, 16.0F * amount2, 8.0F * amount2, value5 & 16777215 | -1728053248, 9.0F);
      canvas2.a(amount11 * amount2, amount12 * amount2, 8.0F * amount2, ThemeColors.a(value5, -1, 0.2F), ThemeColors.a(value5, -16777216, 0.25F), 70);
      canvas2.a((amount11 - 2.4F) * amount2, (amount12 - 2.7199998F) * amount2, 2.5599997F * amount2, -1275068417, 16777215, 0);
   }

   public ValueControl(IntSupplier intSupplier, IntConsumer intConsumer) {
      this.tj = 0.6F;
      this.cc = 1.0F;
      this.iu = Integer.MIN_VALUE;
      this.b = intSupplier;
      this.a = intConsumer;
      this.c(true);
   }

   @Override
   protected void a(float amount13, float amount14, float[] values) {
      values[0] = Math.min(Float.isInfinite(amount13) ? 300.0F : amount13, 300.0F);
      values[1] = 114.0F;
   }

   @Override
   public void a(LayoutMetrics layoutMetrics, boolean enabled) {
      if (this.kp != 0) {
         UiFeedback.a(UiFeedback.State.PRESS);
      }

      this.kp = 0;
   }

   private float n() {
      return this.bounds.qu - 16.0F - 12.0F;
   }

   private float p() {
      return this.bounds.nt + 92.0F + 10.0F;
   }

   private void b(float amount15, float amount16) {
      float amount17 = this.n();
      if (this.kp == 1) {
         this.tj = Math.max(0.0F, Math.min(1.0F, (amount15 - this.ao()) / amount17));
         this.cc = Math.max(0.0F, Math.min(1.0F, 1.0F - (amount16 - this.bounds.nt) / 92.0F));
      } else if (this.kp == 2) {
         this.gh = Math.max(0.0F, Math.min(0.99990004F, (amount15 - this.ao()) / amount17));
      }

      this.ii();
   }

   private float ao() {
      return this.bounds.tx;
   }

   @Override
   public void a_method58(LayoutMetrics layoutMetrics2) {
      if (this.kp != 0) {
         this.b(layoutMetrics2.bm, layoutMetrics2.po);
      }
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics3) {
      if (layoutMetrics3.ey == 0 && !this.co()) {
         this.gn();
         this.kp = layoutMetrics3.po >= this.p() - 4.0F ? 2 : 1;
         this.b(layoutMetrics3.bm, layoutMetrics3.po);
         return true;
      } else {
         return false;
      }
   }

   private void gn() {
      int value6 = this.b.getAsInt() & 16777215;
      if (value6 != this.iu && this.kp == 0) {
         this.iu = value6;
         float[] values2 = ThemeColors.a(value6);
         if (values2[1] > 0.02F && values2[2] > 0.02F) {
            this.gh = values2[0];
         }

         this.tj = values2[1];
         this.cc = values2[2];
      }
   }
}
