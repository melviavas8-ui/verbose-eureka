package uwukozhurok.daamky.ui.controls;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import org.joml.Matrix3x2fStack;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.ui.layout.FocusRing;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;

public class ChoiceControl extends Element {
   private static final float j = 8.0F;
   private final FocusRing d;
   private final List<java.util.function.Supplier<String>> bc;
   private boolean by;
   private static final float sj = 4.0F;
   private final float[] cl;
   private final SpringAnimation bp = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   private final IntUnaryOperator a;
   private static final float mi = 24.0F;
   private boolean ci;
   private final Supplier i;
   private int nb;
   private static final float jc = 10.0F;
   private final IntSupplier c;
   private final IntConsumer b;

   private float a(int value) {
      return this.bounds.nt + 4.0F + 12.0F + value / this.nb * 32.0F;
   }

   @Override
   protected void a(float amount, float amount2, float[] values) {
      int value2 = this.bc.size();
      int value3 = this.p_method190(amount);
      int value4 = Math.max(1, (value2 + value3 - 1) / value3);
      int value5 = Math.min(value2, value3);
      values[0] = value5 * 24.0F + Math.max(0, value5 - 1) * 10.0F + 8.0F;
      values[1] = value4 * 24.0F + (value4 - 1) * 8.0F + 8.0F;
   }

   public ChoiceControl a() {
      this.by = true;
      return this;
   }

   @Override
   public String ci() {
      int asInt = this.c.getAsInt();
      return (String)this.i.get() + ": " + (asInt >= 0 && asInt < this.bc.size() ? (String)((Supplier)this.bc.get(asInt)).get() : "");
   }

   @Override
   public boolean e(int value6, int value7) {
      int asInt2 = this.c.getAsInt();
      int value8 = value6 == 263 ? asInt2 - 1 : (value6 == 262 ? asInt2 + 1 : asInt2);
      if (value8 != asInt2 && value8 >= 0 && value8 < this.bc.size()) {
         UiFeedback.a(UiFeedback.State.PRESS);
         this.b.accept(value8);
         return true;
      } else {
         return false;
      }
   }

   private float i(int value9) {
      return this.bounds.tx + 4.0F + 12.0F + value9 % this.nb * 34.0F;
   }

   private void b(Canvas canvas2, float amount3, float amount4, float amount5, float amount6, int value10, float amount7) {
      int value11 = 0xFF000000 | this.a.applyAsInt(value10);
      canvas2.a(amount4 * amount3, amount5 * amount3, (amount6 + 5.0F) * amount3, Canvas.a(value11, 0.27999997F * amount7), Canvas.a(value11, 0.12F * amount7), 0);
      canvas2.a(
         (amount4 - amount6 - 3.5F) * amount3,
         (amount5 - amount6 - 3.5F) * amount3,
         31.0F * amount3,
         31.0F * amount3,
         (amount6 + 3.5F) * amount3,
         1.6F * amount3,
         Canvas.a(ThemeColors.a(value11, -1, 0.45F), amount7)
      );
   }

   private int p_method190(float amount8) {
      int value12 = Math.max(1, this.bc.size());
      int value13 = Float.isInfinite(amount8) ? value12 : Math.max(1, (int)((amount8 - 8.0F + 10.0F) / 34.0F + 0.001F));
      if (value13 >= value12) {
         return value12;
      }

      int value14 = (value12 + value13 - 1) / value13;
      return (value12 + value14 - 1) / value14;
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics) {
      return layoutMetrics.ey == 0;
   }

   @Override
   protected void r_method50() {
      this.nb = this.p_method190(this.bounds.qu);
   }

   @Override
   protected void e(UiContext uiContext) {
      Canvas canvas3 = uiContext.a;
      float amount9 = uiContext.gr;
      float amount10 = 12.0F;
      float amount11 = this.co() ? 0.4F : 1.0F;
      int value15 = this.bc.size();
      if (value15 != 0) {
         float amount12 = Math.max(0.0F, Math.min(value15 - 1.0F, this.bp.eg));
         int value16 = (int)Math.floor(amount12);
         int value17 = Math.min(value15 - 1, value16 + 1);
         float amount13 = amount12 - value16;
         if (value16 / this.nb == value17 / this.nb) {
            this.b(canvas3, amount9, this.i(value16) + (this.i(value17) - this.i(value16)) * amount13, this.a(value16), amount10, Math.round(amount12), amount11);
         } else {
            if (amount13 < 0.999F) {
               this.b(canvas3, amount9, this.i(value16), this.a(value16), amount10, value16, amount11 * (1.0F - amount13));
            }

            if (amount13 > 0.001F) {
               this.b(canvas3, amount9, this.i(value17), this.a(value17), amount10, value17, amount11 * amount13);
            }
         }

         for (int index = 0; index < value15; index++) {
            int value18 = 0xFF000000 | this.a.applyAsInt(index);
            float amount14 = this.i(index);
            float amount15 = this.a(index) - this.cl[index] * 1.5F;
            float amount16 = amount10 * (1.0F + this.cl[index] * 0.059999995F);
            canvas3.a(
               amount14 * amount9, amount15 * amount9, amount16 * amount9, Canvas.a(ThemeColors.a(value18, -1, 0.25F), amount11), Canvas.a(ThemeColors.a(value18, -16777216, 0.27999997F), amount11), 60
            );
            canvas3.a(
               (amount14 - amount16 * 0.3F) * amount9,
               (amount15 - amount16 * 0.33999997F) * amount9,
               amount16 * 0.32000002F * amount9,
               Canvas.a(-1275068417, amount11),
               Canvas.a(16777215, amount11),
               0
            );
         }

         if (this.by && value15 > 0) {
            float amount17 = this.i(value15 - 1);
            float amount18 = this.a(value15 - 1) - this.cl[value15 - 1] * 1.5F;
            Matrix3x2fStack matrices = canvas3.a_method108().pose();

            for (int index2 = 0; index2 < 12; index2++) {
               matrices.pushMatrix();

               try {
                  matrices.translate(amount17 * amount9, amount18 * amount9);
                  matrices.rotate((float)Math.toRadians(index2 * 30.0F));
                  matrices.translate(-amount17 * amount9, -amount18 * amount9);
                  canvas3.a(amount17 * amount9, amount18 * amount9, (amount10 + 3.0F) * amount9, 2.2F * amount9, 0.087333344F, Canvas.a(ThemeColors.a(index2 / 12.0F, 0.75F, 1.0F), amount11));
               } finally {
                  matrices.popMatrix();
               }
            }
         }

         this.d.a(uiContext, this.bounds, Math.min(this.bounds.mj, 32.0F) / 2.0F);
      }
   }

   @Override
   public void a(LayoutMetrics layoutMetrics2, boolean enabled) {
      int value19 = this.c(layoutMetrics2.bm, layoutMetrics2.po);
      if (enabled && value19 >= 0 && !this.co()) {
         if (value19 != this.c.getAsInt()) {
            UiFeedback.a(UiFeedback.State.PRESS);
         }

         this.b.accept(value19);
      }
   }

   private int c(float amount19, float amount20) {
      for (int index3 = 0; index3 < this.bc.size(); index3++) {
         if (Math.abs(amount19 - this.i(index3)) <= 17.0F && Math.abs(amount20 - this.a(index3)) <= 16.0F) {
            return index3;
         }
      }

      return -1;
   }

   @Override
   public void p_method191(float amount21) {
      int asInt3 = this.c.getAsInt();
      if (!this.ci) {
         this.ci = true;
         this.bp.a_method1(asInt3);
      }

      this.bp.c(asInt3);
      this.bp.s(amount21);
      int value20 = this.bc_method55() ? this.c(this.ai(), this.ab()) : -1;

      for (int index4 = 0; index4 < this.cl.length; index4++) {
         this.cl[index4] = this.cl[index4] + ((index4 == value20 ? 1.0F : 0.0F) - this.cl[index4]) * Math.min(1.0F, amount21 * 14.0F);
      }

      this.d.b(amount21, this.ei());
      super.p_method191(amount21);
   }

   public ChoiceControl(Supplier supplier, List<java.util.function.Supplier<String>> items, IntUnaryOperator intUnaryOperator, IntSupplier intSupplier, IntConsumer intConsumer) {
      this.d = new FocusRing();
      this.nb = Integer.MAX_VALUE;
      this.i = supplier;
      this.bc = items;
      this.a = intUnaryOperator;
      this.c = intSupplier;
      this.b = intConsumer;
      this.cl = new float[items.size()];
      this.c(true);
   }
}
