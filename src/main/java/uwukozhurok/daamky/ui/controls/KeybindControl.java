package uwukozhurok.daamky.ui.controls;

import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.TextMetrics;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.FocusRing;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;

public class KeybindControl extends Element {
   private final Consumer e;
   private final SpringAnimation bf;
   private static final FontStyle ab = new FontStyle(FontFace.MONO_500, 12.5F, 0.0F, false);
   private static final float pn = 26.0F;
   private static final float oj = 54.0F;
   private float pp;
   private static final FontStyle bj = FontStyle.a(FontFace.GOLOS_500, 12.5F);
   private final FocusRing m;
   private final int jc;
   private final Supplier d_recovered1;
   private static final float go_recovered1 = 12.0F;
   private boolean go_recovered2;
   private final IntFunction a;
   private final SpringAnimation ao = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   private final IntSupplier d_recovered2;

   private String a() {
      return this.go_recovered2 ? Translations.y("qjangle.optic.key.press") : (String)this.a.apply(this.d_recovered2.getAsInt());
   }

   @Override
   public void p_method191(float amount) {
      if (this.go_recovered2 && !this.m_method54()) {
         this.go_recovered2 = false;
         this.io();
      }

      this.pp += amount;
      this.ao.c(this.bc_method55() && !this.co() ? 1.0F : 0.0F);
      this.bf.c(this.go_recovered2 ? 1.0F : 0.0F);
      this.ao.s(amount);
      this.bf.s(amount);
      this.m.b(amount, this.ei());
      super.p_method191(amount);
   }

   @Override
   protected void e(UiContext uiContext) {
      Canvas canvas2 = uiContext.a;
      float amount2 = uiContext.gr;
      float amount3 = this.co() ? 0.4F : 1.0F;
      float amount4 = Math.max(0.0F, this.ao.eg);
      float amount5 = Math.max(0.0F, Math.min(1.0F, this.bf.eg));
      float amount6 = this.bounds.tx;
      float amount7 = this.bounds.r() - 13.0F;
      float amount8 = this.bounds.qu;
      boolean enabled = this.d_recovered2.getAsInt() != this.jc;
      canvas2.a(amount6 * amount2, (amount7 + 2.0F) * amount2, amount8 * amount2, 26.0F * amount2, 6.0F * amount2, Canvas.a(805306368, amount3), Canvas.a(805306368, amount3), 0, false);
      canvas2.a(
         amount6 * amount2,
         amount7 * amount2,
         amount8 * amount2,
         26.0F * amount2,
         6.0F * amount2,
         Canvas.a(ThemeColors.a(788529151, 1090519039, amount4), amount3),
         Canvas.a(ThemeColors.a(419430399, 620756991, amount4), amount3),
         40,
         false
      );
      if (amount3 > 0.4F) {
         canvas2.c(amount6 * amount2, amount7 * amount2, amount8 * amount2, 26.0F * amount2, 6.0F * amount2);
      }

      if (amount5 > 0.01F) {
         float amount9 = 0.55F + 0.45F * (float)Math.sin(this.pp * 5.0);
         canvas2.a(amount6 * amount2, amount7 * amount2, amount8 * amount2, 26.0F * amount2, 6.0F * amount2, 1.5F * amount2, Canvas.a(ThemeColors.nh, amount3 * amount5 * amount9));
      }

      String text2 = this.a();
      FontStyle fontStyle = this.go_recovered2 ? bj : ab;
      if (TextMetrics.a_method38(fontStyle)) {
         float amount10 = TextMetrics.a(fontStyle, text2);
         int value = this.go_recovered2 ? ThemeColors.nh : (enabled ? -788999 : ThemeColors.na);
         canvas2.a(fontStyle, text2, (amount6 + (amount8 - amount10) * 0.5F) * amount2, canvas2.a(fontStyle, this.bounds.r() * amount2), Canvas.a(value, amount3));
      }
   }

   public boolean bd() {
      return this.go_recovered2;
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics) {
      return layoutMetrics.ey == 0 || layoutMetrics.ey == 1;
   }

   @Override
   public void a(LayoutMetrics layoutMetrics2, boolean enabled2) {
      if (enabled2 && !this.co()) {
         if (layoutMetrics2.ey == 1) {
            this.go_recovered2 = false;
            this.e.accept(this.jc);
         } else {
            this.go_recovered2 = !this.go_recovered2;
         }

         this.io();
      }
   }

   @Override
   public String ci() {
      return (String)this.d_recovered1.get() + " — " + this.a();
   }

   @Override
   protected void a(UiContext uiContext2) {
      this.m.a(uiContext2, this.bounds, 6.0F);
   }

   @Override
   public boolean e(int value2, int value3) {
      if (!this.go_recovered2) {
         if (value2 == 257 || value2 == 335 || value2 == 32) {
            this.go_recovered2 = true;
            this.io();
            return true;
         }

         if (value2 != 259 && value2 != 261) {
            return false;
         }

         this.e.accept(this.jc);
         this.io();
         return true;
      } else {
         this.go_recovered2 = false;
         if (value2 == 259 || value2 == 261) {
            this.e.accept(this.jc);
         } else if (value2 != 256) {
            this.e.accept(value2);
         }

         this.io();
         return true;
      }
   }

   @Override
   protected void a(float amount11, float amount12, float[] values) {
      String text3 = this.a();
      FontStyle fontStyle2 = this.go_recovered2 ? bj : ab;
      float amount13 = TextMetrics.a_method38(fontStyle2) ? TextMetrics.a(fontStyle2, text3) : text3.length() * 8.0F;
      values[0] = Math.max(54.0F, amount13 + 24.0F);
      values[1] = 26.0F;
   }

   public KeybindControl(Supplier supplier, IntSupplier intSupplier, Consumer consumer, IntFunction intFunction, int value4) {
      this.bf = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      this.m = new FocusRing();
      this.d_recovered1 = supplier;
      this.d_recovered2 = intSupplier;
      this.e = consumer;
      this.a = intFunction;
      this.jc = value4;
      this.c(true);
   }
}
