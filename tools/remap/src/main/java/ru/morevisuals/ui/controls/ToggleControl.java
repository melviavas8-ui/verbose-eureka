package ru.morevisuals.ui.controls;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import ru.morevisuals.text.Translations;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.animation.SpringPreset;
import ru.morevisuals.animation.SpringAnimation;
import ru.morevisuals.ui.layout.Element;
import ru.morevisuals.ui.layout.Bounds;
import ru.morevisuals.ui.layout.UiContext;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.ui.layout.UiFeedback;
import ru.morevisuals.ui.layout.FocusRing;
import ru.morevisuals.ui.layout.LayoutMetrics;

public class ToggleControl extends Element {
   private boolean cb;
   private final BooleanSupplier c_recovered1;
   private final FocusRing b;
   private final Supplier<String> p;
   private final SpringAnimation ae = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   public static final float tm = 40.0F;
   public static final float kq = 18.0F;
   private final Bounds c_recovered2;
   public static final float kf = 22.0F;
   private final SpringAnimation bd;
   private final SpringAnimation ai = SpringAnimation.b(0.0F, SpringPreset.SOFT);
   private final Consumer<Boolean> a;

   @Override
   public boolean e(int value, int value2) {
      if (value != 32 && value != 257 && value != 335) {
         return false;
      }

      this.eb();
      return true;
   }

   public ToggleControl(Supplier<String> supplier, BooleanSupplier booleanSupplier, Consumer<Boolean> consumer) {
      this.bd = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      this.b = new FocusRing();
      this.c_recovered2 = new Bounds();
      this.p = supplier;
      this.c_recovered1 = booleanSupplier;
      this.a = consumer;
      this.c(true);
      this.a_recovered2.dc = 0.0F;
   }

   @Override
   public void a(LayoutMetrics layoutMetrics, boolean enabled) {
      if (enabled) {
         this.eb();
      }
   }

   public boolean dq() {
      return this.c_recovered1.getAsBoolean();
   }

   @Override
   public String ci() {
      return (String)this.p.get() + " — " + Translations.y(this.c_recovered1.getAsBoolean() ? "morevisuals.optic.on" : "morevisuals.optic.off");
   }

   @Override
   protected void e(UiContext uiContext) {
      Canvas canvas2 = uiContext.a;
      float amount = uiContext.gr;
      float amount2 = this.co() ? 0.4F : 1.0F;
      float amount3 = this.bounds.tx + (this.bounds.qu - 40.0F) * 0.5F;
      float amount4 = this.bounds.r() - 11.0F;
      float amount5 = 11.0F;
      this.c_recovered2.a_method36(amount3, amount4, 40.0F, 22.0F);
      float amount6 = Math.max(0.0F, this.bd.eg);
      canvas2.a(
         amount3 * amount,
         amount4 * amount,
         40.0F * amount,
         22.0F * amount,
         amount5 * amount,
         Canvas.a(ThemeColors.a(654311423, 956301311, amount6), amount2),
         Canvas.a(ThemeColors.a(352321535, 587202559, amount6), amount2),
         34,
         false
      );
      float amount7 = Math.max(0.0F, Math.min(1.0F, this.ai.eg));
      if (amount7 > 0.01F) {
         float amount8 = 22.0F + 18.0F * amount7;
         canvas2.b(amount3 * amount, amount4 * amount, amount8 * amount, 22.0F * amount, amount5 * amount, ThemeColors.w(Math.round(128.0F * Math.min(1.0F, amount7) * amount2)), 8.0F);
         canvas2.a(
            amount3 * amount,
            amount4 * amount,
            amount8 * amount,
            22.0F * amount,
            amount5 * amount,
            Canvas.a(ThemeColors.ws, amount2 * Math.min(1.0F, amount7 * 1.6F)),
            Canvas.a(ThemeColors.jh, amount2 * Math.min(1.0F, amount7 * 1.6F)),
            50,
            false
         );
      }

      float amount9 = Math.max(-0.10000001F, Math.min(1.1F, this.ae.eg));
      float amount10 = Math.min(8.0F, Math.abs(this.ae.jt) * 0.9F);
      float amount11 = 18.0F + amount10;
      float amount12 = 18.0F - amount10 * 0.2F;
      float amount13 = amount3 + amount5 + 18.0F * amount9;
      float amount14 = amount4 + amount5;
      canvas2.a(
         (amount13 - amount11 * 0.5F) * amount,
         (amount14 - amount12 * 0.5F) * amount,
         amount11 * amount,
         amount12 * amount,
         amount12 * 0.5F * amount,
         Canvas.a(-1, amount2),
         Canvas.a(-6306858, amount2),
         110,
         false
      );
      canvas2.a((amount13 - amount11 * 0.18F) * amount, (amount14 - amount12 * 0.2F) * amount, amount12 * 0.2F * amount, Canvas.a(-637534209, amount2), Canvas.a(16777215, amount2), 0);
   }

   @Override
   protected void a(UiContext uiContext2) {
      this.b.a(uiContext2, this.c_recovered2, 11.0F);
   }

   @Override
   public void p_method191(float amount15) {
      float amount16 = this.c_recovered1.getAsBoolean() ? 1.0F : 0.0F;
      if (!this.cb) {
         this.cb = true;
         this.ae.a_method1(amount16);
         this.ai.a_method1(amount16);
      }

      this.ae.c(amount16);
      this.ai.c(amount16);
      this.bd.c(this.bc_method55() && !this.co() ? 1.0F : 0.0F);
      this.ae.s(amount15);
      this.ai.s(amount15);
      this.bd.s(amount15);
      this.b.b(amount15, this.ei());
      super.p_method191(amount15);
   }

   @Override
   protected void a(float amount17, float amount18, float[] values) {
      values[0] = 40.0F;
      values[1] = 22.0F;
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics2) {
      return layoutMetrics2.ey == 0;
   }

   public void eb() {
      if (!this.co()) {
         boolean enabled2 = !this.c_recovered1.getAsBoolean();
         this.a.accept(enabled2);
         UiFeedback.a(enabled2 ? UiFeedback.State.TOGGLE_ON : UiFeedback.State.TOGGLE_OFF);
      }
   }
}
