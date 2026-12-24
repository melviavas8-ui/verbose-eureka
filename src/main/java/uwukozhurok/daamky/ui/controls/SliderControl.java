package uwukozhurok.daamky.ui.controls;

import java.util.Arrays;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.TextMetrics;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.ui.layout.FocusRing;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;

public class SliderControl extends Element {
   private final FocusRing k;
   private final Supplier h;
   private int vp;
   private static final float oi = 32.0F;
   private static final float hi = 14.0F;
   private final SpringAnimation ba_recovered1;
   private final float[] l;
   private float ow;
   private static final float gm = 6.0F;
   private final IntConsumer c;
   private static final float ay = 3.0F;
   private boolean ek;
   private final IntSupplier a;
   private final SpringAnimation b = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   private float le;
   private final float[] d;
   private boolean aa;
   private final List r;
   private final float[] ac_recovered1;
   private static final FontStyle ba_recovered2 = FontStyle.a(FontFace.GOLOS_500, 13.5F);
   private final int[] ac_recovered2;

   private float e(int value) {
      return this.bounds.nt + value * 38.0F;
   }

   @Override
   public void p_method191(float amount) {
      int asInt = this.a.getAsInt();
      if (!this.aa) {
         this.aa = true;
         this.b.a_method1(asInt);
      }

      this.b.c(asInt);
      int value2 = this.bc_method55() ? this.a(this.ai(), this.ab()) : -1;
      this.ba_recovered1.c(value2);
      this.b.s(amount);
      this.ba_recovered1.s(amount);
      this.k.b(amount, this.ei());
      super.p_method191(amount);
   }

   @Override
   public String ci() {
      int asInt2 = this.a.getAsInt();
      return (String)this.h.get() + ": " + (asInt2 >= 0 && asInt2 < this.r.size() ? (String)((Supplier)this.r.get(asInt2)).get() : "");
   }

   private static void c(Canvas canvas2, float amount2, float amount3, float amount4, float amount5, float amount6, float amount7) {
      canvas2.b(amount3 * amount2, amount4 * amount2, amount5 * amount2, amount6 * amount2, amount6 * 0.5F * amount2, ThemeColors.w(Math.round(112.0F * amount7)), 7.0F);
      canvas2.a(amount3 * amount2, amount4 * amount2, amount5 * amount2, amount6 * amount2, amount6 * 0.5F * amount2, Canvas.a(ThemeColors.ws, amount7), Canvas.a(ThemeColors.jh, amount7), 60, false);
   }

   @Override
   public void a(LayoutMetrics layoutMetrics, boolean enabled) {
      int value3 = this.a(layoutMetrics.bm, layoutMetrics.po);
      if (enabled && value3 >= 0 && !this.co()) {
         if (value3 != this.a.getAsInt()) {
            UiFeedback.a(UiFeedback.State.PRESS);
         }

         this.c.accept(value3);
      }
   }

   private int o(float amount8) {
      int value4 = this.r.size();
      int value5 = 1;
      float amount9 = 2.0F * this.le;

      for (int index = 0; index < value4; index++) {
         float amount10 = this.ac_recovered1[index] + (amount9 > 2.0F * this.le ? this.ow : 0.0F);
         if (amount9 + amount10 > amount8 + 0.5F && amount9 > 2.0F * this.le) {
            value5++;
            amount9 = 2.0F * this.le;
            amount10 = this.ac_recovered1[index];
         }

         amount9 += amount10;
      }

      for (int index2 = value5; index2 <= value4; index2++) {
         int value6 = (value4 + index2 - 1) / index2;
         boolean enabled2 = true;
         float amount11 = 2.0F * this.le;

         for (int index3 = 0; index3 < value4; index3++) {
            if (index3 % value6 == 0) {
               amount11 = 2.0F * this.le;
            } else {
               amount11 += this.ow;
            }

            amount11 += this.ac_recovered1[index3];
            if (amount11 > amount8 + 0.5F && index3 % value6 != 0) {
               enabled2 = false;
            }
         }

         if (enabled2) {
            for (int index4 = 0; index4 < value4; index4++) {
               this.ac_recovered2[index4] = index4 / value6;
            }

            return (value4 + value6 - 1) / value6;
         }
      }

      int value7 = 0;

      while (value7 < value4) {
         this.ac_recovered2[value7] = value7++;
      }

      return value4;
   }

   private int a(float amount12, float amount13) {
      for (int index5 = 0; index5 < this.l.length; index5++) {
         float amount14 = this.e(this.ac_recovered2[index5]);
         if (amount12 >= this.l[index5] && amount12 < this.l[index5] + this.d[index5] && amount13 >= amount14 - 3.0F && amount13 < amount14 + 32.0F + 3.0F) {
            return index5;
         }
      }

      return -1;
   }

   @Override
   protected void a(UiContext uiContext) {
      this.k.a(uiContext, this.bounds, Math.min(this.bounds.mj, 32.0F) * 0.5F);
   }

   @Override
   public boolean e(int value8, int value9) {
      int asInt3 = this.a.getAsInt();
      int value10 = value8 == 263 ? asInt3 - 1 : (value8 == 262 ? asInt3 + 1 : asInt3);
      if (value10 != asInt3 && value10 >= 0 && value10 < this.r.size()) {
         UiFeedback.a(UiFeedback.State.PRESS);
         this.c.accept(value10);
         return true;
      } else {
         return false;
      }
   }

   private float ap() {
      float amount15 = 2.0F * this.le + this.ow * Math.max(0, this.r.size() - 1);

      for (int index6 = 0; index6 < this.r.size(); index6++) {
         this.ac_recovered1[index6] = TextMetrics.a(ba_recovered2, (String)((Supplier)this.r.get(index6)).get()) + 28.0F;
         amount15 += this.ac_recovered1[index6];
      }

      return amount15;
   }

   public SliderControl a() {
      this.ek = true;
      this.le = 0.0F;
      this.ow = 8.0F;
      this.io();
      return this;
   }

   public int ah() {
      return this.vp;
   }

   @Override
   protected void e(UiContext uiContext2) {
      Canvas canvas3 = uiContext2.a;
      float amount16 = uiContext2.gr;
      float amount17 = this.co() ? 0.4F : 1.0F;
      int value11 = this.r.size();
      if (this.ek) {
         for (int index7 = 0; index7 < value11; index7++) {
            float amount18 = this.e(this.ac_recovered2[index7]);
            canvas3.a(
               this.l[index7] * amount16, amount18 * amount16, this.d[index7] * amount16, 32.0F * amount16, 16.0F * amount16, Canvas.a(452984831, amount17), Canvas.a(251658239, amount17), 30, false
            );
         }
      } else {
         for (int index8 = 0; index8 < this.vp; index8++) {
            float amount19 = this.e(index8);
            canvas3.a(
               this.bounds.tx * amount16,
               amount19 * amount16,
               this.bounds.qu * amount16,
               32.0F * amount16,
               16.0F * amount16,
               Canvas.a(486539263, amount17),
               Canvas.a(285212671, amount17),
               30,
               false
            );
            if (amount17 > 0.4F) {
               canvas3.c(this.bounds.tx * amount16, amount19 * amount16, this.bounds.qu * amount16, 32.0F * amount16, 16.0F * amount16);
            }
         }
      }

      if (value11 != 0) {
         float amount20 = Math.max(0.0F, Math.min(value11 - 1.0F, this.b.eg));
         int value12 = (int)Math.floor(amount20);
         int value13 = Math.min(value11 - 1, value12 + 1);
         float amount21 = amount20 - value12;
         float amount22 = 32.0F - 2.0F * this.le;
         if (this.ac_recovered2[value12] == this.ac_recovered2[value13]) {
            float amount23 = this.l[value12] + (this.l[value13] - this.l[value12]) * amount21;
            float amount24 = this.d[value12] + (this.d[value13] - this.d[value12]) * amount21;
            c(canvas3, amount16, amount23, this.e(this.ac_recovered2[value12]) + this.le, amount24, amount22, amount17);
         } else {
            if (amount21 < 0.999F) {
               c(canvas3, amount16, this.l[value12], this.e(this.ac_recovered2[value12]) + this.le, this.d[value12], amount22, amount17 * (1.0F - amount21));
            }

            if (amount21 > 0.001F) {
               c(canvas3, amount16, this.l[value13], this.e(this.ac_recovered2[value13]) + this.le, this.d[value13], amount22, amount17 * amount21);
            }
         }

         if (TextMetrics.a_method38(ba_recovered2)) {
            int value14 = Math.round(this.ba_recovered1.eg);

            for (int index9 = 0; index9 < value11; index9++) {
               String text = (String)((Supplier)this.r.get(index9)).get();
               float amount25 = TextMetrics.a(ba_recovered2, text);
               float amount26 = Math.max(0.0F, 1.0F - Math.abs(index9 - amount20));
               int value15 = index9 == value14 ? -788999 : ThemeColors.ua;
               int value16 = ThemeColors.a(value15, ThemeColors.uy, amount26);
               canvas3.a(
                  ba_recovered2,
                  text,
                  (this.l[index9] + (this.d[index9] - amount25) * 0.5F) * amount16,
                  canvas3.a(ba_recovered2, (this.e(this.ac_recovered2[index9]) + 16.0F) * amount16),
                  Canvas.a(value16, amount17)
               );
            }
         }
      }
   }

   public SliderControl(Supplier supplier, List items, IntSupplier intSupplier, IntConsumer intConsumer) {
      this.ba_recovered1 = SpringAnimation.b(-1.0F, SpringPreset.SNAPPY);
      this.k = new FocusRing();
      this.vp = 1;
      this.le = 3.0F;
      this.h = supplier;
      this.r = items;
      this.a = intSupplier;
      this.c = intConsumer;
      this.l = new float[items.size()];
      this.d = new float[items.size()];
      this.ac_recovered1 = new float[items.size()];
      this.ac_recovered2 = new int[items.size()];
      this.c(true);
   }

   @Override
   protected void r_method50() {
      int value17 = this.r.size();
      float amount27 = this.ap();
      if (!(amount27 <= this.bounds.qu + 0.5F) && value17 >= 2) {
         this.vp = this.o(this.bounds.qu);
      } else {
         this.vp = 1;
         Arrays.fill(this.ac_recovered2, 0);
      }

      for (int index10 = 0; index10 < this.vp; index10++) {
         float amount28 = 0.0F;
         int value18 = 0;

         for (int index11 = 0; index11 < value17; index11++) {
            if (this.ac_recovered2[index11] == index10) {
               amount28 += this.ac_recovered1[index11];
               value18++;
            }
         }

         float amount29 = value18 == 0 ? 0.0F : Math.max(0.0F, this.bounds.qu - 2.0F * this.le - amount28 - this.ow * Math.max(0, value18 - 1)) / value18;
         float amount30 = this.bounds.tx + this.le;

         for (int index12 = 0; index12 < value17; index12++) {
            if (this.ac_recovered2[index12] == index10) {
               this.d[index12] = this.ac_recovered1[index12] + amount29;
               this.l[index12] = amount30;
               amount30 += this.d[index12] + this.ow;
            }
         }
      }
   }

   @Override
   protected void a(float amount31, float amount32, float[] values) {
      float amount33 = this.ap();
      if (!(amount33 <= amount31 + 0.5F) && this.r.size() >= 2) {
         int value19 = this.o(amount31);
         values[0] = amount31;
         values[1] = value19 * 32.0F + (value19 - 1) * 6.0F;
      } else {
         values[0] = amount33;
         values[1] = 32.0F;
      }
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics2) {
      return layoutMetrics2.ey == 0;
   }
}
