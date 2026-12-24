package uwukozhurok.daamky.ui.controls;

import java.util.function.Supplier;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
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

public class ColorControl extends Element {
   private final ColorControl.Handler2 a_recovered1;
   private boolean dt;
   private boolean db;
   private final Bounds e;
   private final ColorControl.Handler a_recovered2;
   private final ColorControl.Handler3 a_recovered3;
   private final float ik;
   private final SpringAnimation r;
   private static final float lz = 14.0F;
   private final float sh;
   private final Supplier k;
   private final float gq;
   private final SpringAnimation bt = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   private final SpringAnimation bb;
   private final float mw;
   private final FocusRing g;
   private static final FontStyle y = FontStyle.a(FontFace.GOLOS_500, 12.0F);

   @Override
   public void a_method58(LayoutMetrics layoutMetrics) {
      if (this.db) {
         if (layoutMetrics.bg()) {
            this.a(this.a_recovered1.bz() + layoutMetrics.sr / this.at() * this.bb() * 0.1F, true);
         } else {
            this.a(this.gq + (layoutMetrics.bm - this.ca()) / this.at() * this.bb(), false);
         }
      }
   }

   public ColorControl(Supplier supplier, float amount, float amount2, float amount3, float amount4, ColorControl.Handler2 handler2, ColorControl.Handler3 handler3, ColorControl.Handler handler) {
      this.r = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      this.bb = SpringAnimation.b(0.0F, SpringPreset.STIFF);
      this.g = new FocusRing();
      this.e = new Bounds();
      this.k = supplier;
      this.gq = amount;
      this.sh = Math.max(amount2, amount + 1.0E-6F);
      this.ik = amount3;
      this.mw = amount4;
      this.a_recovered1 = handler2;
      this.a_recovered3 = handler3;
      this.a_recovered2 = handler;
      this.c(true);
   }

   @Override
   protected void e(UiContext uiContext) {
      Canvas canvas2 = uiContext.a;
      float amount5 = uiContext.gr;
      float amount6 = this.bounds.r();
      float amount7 = this.ca();
      float amount8 = this.at();
      float amount9 = Math.max(0.0F, Math.min(1.0F, this.bb.eg));
      float amount10 = amount7 + amount8 * amount9;
      float amount11 = this.co() ? 0.4F : 1.0F;
      float amount12 = Math.max(0.0F, this.bt.eg);
      float amount13 = Math.max(0.0F, this.r.eg);
      canvas2.a(amount7 * amount5, (amount6 - 2.0F) * amount5, amount8 * amount5, 4.0F * amount5, 2.0F * amount5, Canvas.a(822083583, amount11), Canvas.a(587202559, amount11), 0, false);
      if (amount10 - amount7 > 0.5F) {
         canvas2.b(amount7 * amount5, (amount6 - 2.0F) * amount5, (amount10 - amount7) * amount5, 4.0F * amount5, 2.0F * amount5, ThemeColors.w(Math.round(102.0F * amount11)), 6.0F);
         canvas2.a(amount7 * amount5, (amount6 - 2.0F) * amount5, (amount10 - amount7) * amount5, 4.0F * amount5, 2.0F * amount5, Canvas.a(ThemeColors.ws, amount11), Canvas.a(ThemeColors.jh, amount11), 0, false);
      }

      int value = this.ik > 0.0F ? Math.round(this.bb() / this.ik) : 0;
      if (value > 0 && value <= 20 && amount8 / value >= 12.0F) {
         for (int index = 0; index <= value; index++) {
            float amount14 = amount7 + amount8 * index / value;
            canvas2.a(
               amount14 * amount5,
               amount6 * amount5,
               1.2F * amount5,
               Canvas.a(amount14 <= amount10 ? -2147085798 : 1442840575, amount11),
               Canvas.a(amount14 <= amount10 ? -2147085798 : 1442840575, amount11),
               0
            );
         }
      }

      float amount15 = amount7 + amount8 * (this.mw - this.gq) / this.bb();
      canvas2.a((amount15 - 1.0F) * amount5, (amount6 - 6.0F) * amount5, 2.0F * amount5, 12.0F * amount5, 1.0F * amount5, Canvas.a(ThemeColors.na, amount11), Canvas.a(ThemeColors.na, amount11), 0, false);
      float amount16 = 7.0F + amount12 * 1.0F + amount13 * 1.5F;
      this.e.a_method36(amount10 - amount16, amount6 - amount16, 2.0F * amount16, 2.0F * amount16);
      canvas2.b(
         (amount10 - amount16) * amount5,
         (amount6 - amount16) * amount5,
         2.0F * amount16 * amount5,
         2.0F * amount16 * amount5,
         amount16 * amount5,
         ThemeColors.w(Math.round((85.0F + 64.0F * Math.max(amount12, amount13)) * amount11)),
         8.0F
      );
      canvas2.a(amount10 * amount5, amount6 * amount5, amount16 * amount5, Canvas.a(-167772161, amount11), Canvas.a(-2889741, amount11), 90);
      canvas2.a((amount10 - amount16) * amount5, (amount6 - amount16) * amount5, 2.0F * amount16 * amount5, 2.0F * amount16 * amount5, amount16 * amount5, 1.5F * amount5, Canvas.a(ThemeColors.nh, amount11));
      float amount17 = Math.max(amount12, amount13);
      if (amount17 > 0.02F && TextMetrics.a_method38(y)) {
         String text = this.a_recovered2.g(this.a_recovered1.bz());
         float amount18 = TextMetrics.a(y, text);
         float amount19 = amount18 + 14.0F;
         float amount20 = 20.0F;
         float amount21 = amount6 - amount16 - 8.0F - amount20 + (1.0F - amount17) * 4.0F;
         canvas2.a(
            (amount10 - amount19 * 0.5F) * amount5,
            amount21 * amount5,
            amount19 * amount5,
            amount20 * amount5,
            amount20 * 0.5F * amount5,
            Canvas.a(ThemeColors.pg, amount17),
            Canvas.a(ThemeColors.pg, amount17),
            Math.round(40.0F * amount17),
            false
         );
         canvas2.a(y, text, (amount10 - amount18 * 0.5F) * amount5, canvas2.a(y, (amount21 + amount20 * 0.5F) * amount5), Canvas.a(-788999, amount17));
      }
   }

   @Override
   public void a(LayoutMetrics layoutMetrics2, boolean enabled) {
      this.db = false;
   }

   @Override
   public String ci() {
      return (String)this.k.get() + ": " + this.a_recovered2.g(this.a_recovered1.bz());
   }

   @Override
   protected void a(float amount22, float amount23, float[] values) {
      values[0] = 220.0F;
      values[1] = 28.0F;
   }

   private float at() {
      return Math.max(1.0F, this.bounds.qu - 14.0F);
   }

   @Override
   public boolean e(int value2, int value3) {
      float amount24 = (value3 & 1) != 0 ? 0.1F : ((value3 & 2) != 0 ? 10.0F : 1.0F);
      switch (value2) {
         case 262:
            this.a(this.a_recovered1.bz() + this.ac() * amount24, amount24 < 1.0F);
            break;
         case 263:
            this.a(this.a_recovered1.bz() - this.ac() * amount24, amount24 < 1.0F);
            break;
         case 264:
         case 265:
         case 266:
         case 267:
         default:
            return false;
         case 268:
            this.a(this.gq, true);
            break;
         case 269:
            this.a(this.sh, true);
      }

      return true;
   }

   @Override
   public boolean a(LayoutMetrics layoutMetrics3, float amount25) {
      if (!this.m_method54()) {
         return false;
      }

      this.a(this.a_recovered1.bz() + Math.signum(amount25) * this.ac(), false);
      return true;
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics4) {
      if (layoutMetrics4.ey == 1) {
         this.a(this.mw, true);
         return true;
      }

      if (layoutMetrics4.ey != 0) {
         return false;
      }

      this.db = true;
      this.a(this.gq + (layoutMetrics4.bm - this.ca()) / this.at() * this.bb(), false);
      return true;
   }

   @Override
   public void p_method191(float amount26) {
      float amount27 = (this.a_recovered1.bz() - this.gq) / this.bb();
      if (!this.dt) {
         this.dt = true;
         this.bb.a_method1(amount27);
      }

      this.bb.c(amount27);
      this.bt.c(this.bc_method55() && !this.co() ? 1.0F : 0.0F);
      this.r.c(this.db ? 1.0F : 0.0F);
      this.bb.s(amount26);
      this.bt.s(amount26);
      this.r.s(amount26);
      this.g.b(amount26, this.ei());
      super.p_method191(amount26);
   }

   private float ac() {
      return this.ik > 0.0F ? this.ik : this.bb() / 100.0F;
   }

   private float ca() {
      return this.bounds.tx + 7.0F;
   }

   public void a(float amount28, boolean enabled2) {
      amount28 = Math.max(this.gq, Math.min(this.sh, amount28));
      if (this.ik > 0.0F && !enabled2) {
         amount28 = this.gq + Math.round((amount28 - this.gq) / this.ik) * this.ik;
      }

      if (Math.abs(amount28 - this.mw) <= this.bb() * 0.02F) {
         amount28 = this.mw;
      }

      amount28 = Math.max(this.gq, Math.min(this.sh, amount28));
      if (amount28 != this.a_recovered1.bz()) {
         this.a_recovered3.i(amount28);
         UiFeedback.a(UiFeedback.State.SLIDER_TICK, 0.85F + 0.4F * (amount28 - this.gq) / Math.max(1.0E-6F, this.bb()));
      }
   }

   @Override
   protected void a(UiContext uiContext2) {
      this.g.a(uiContext2, this.e, this.e.qu * 0.5F);
   }

   private float bb() {
      return this.sh - this.gq;
   }

   @FunctionalInterface
   public interface Handler {
      String g(float amount29);
   }

   @FunctionalInterface
   public interface Handler2 {
      float bz();
   }

   @FunctionalInterface
   public interface Handler3 {
      void i(float amount30);
   }
}
