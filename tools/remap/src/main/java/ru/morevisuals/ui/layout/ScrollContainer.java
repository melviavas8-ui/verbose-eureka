package ru.morevisuals.ui.layout;

import org.jspecify.annotations.Nullable;
import ru.morevisuals.render.canvas.Canvas;

public class ScrollContainer extends Element {
   private boolean b;
   public static final float du = 32.0F;
   private float dq;
   float nn;
   public static final float gc = 56.0F;
   protected final Element j;
   public static final float nw = 3.0F;
   float eu;
   private float jb;
   private float fn;
   public static final float qy = 0.8F;
   private static final int xh = -1;
   public static final float ng = 12.0F;
   private float d = 99.0F;

   public final Element f() {
      return this.j;
   }

   private float d() {
      float amount = this.aq();
      float amount2 = amount <= 0.0F ? 0.0F : g(this.eu, 0.0F, amount) / amount;
      return this.bj() + (this.bv_method59() - this.bk()) * amount2;
   }

   @Override
   public boolean q() {
      return true;
   }

   @Override
   public void p_method191(float amount3) {
      super.p_method191(amount3);
      this.d += amount3;
      this.jb += amount3;
      float amount4 = this.aq();
      if (!this.b && this.jb > 0.12F) {
         this.nn = g(this.nn, 0.0F, amount4);
      }

      if (!this.b) {
         float amount5 = this.eu;
         this.eu = this.eu + (this.nn - this.eu) * (1.0F - (float)Math.exp(-amount3 * 16.0F));
         if (Math.abs(this.nn - this.eu) < 0.05F) {
            this.eu = this.nn;
         }

         if (this.eu != amount5) {
            this.d = 0.0F;
            this.bv_method60();
         }
      }

      boolean enabled = amount4 > 0.5F && (this.d < 0.8F || this.b || this.bc_method55());
      this.fn = this.fn + ((enabled ? 1.0F : 0.0F) - this.fn) * (1.0F - (float)Math.exp(-amount3 * (enabled ? 18.0F : 8.0F)));
   }

   @Override
   public boolean e(int value, int value2) {
      if (this.aq() <= 0.5F) {
         return false;
      }

      float amount6 = this.bp() * 0.9F;
      switch (value) {
         case 266:
            this.c(this.nn - amount6, false);
            break;
         case 267:
            this.c(this.nn + amount6, false);
            break;
         case 268:
            this.c(0.0F, false);
            break;
         case 269:
            this.c(this.aq(), false);
            break;
         default:
            return false;
      }

      return true;
   }

   public void c(float amount7, boolean enabled2) {
      this.nn = g(amount7, 0.0F, this.aq());
      if (enabled2) {
         this.eu = this.nn;
         this.bv_method60();
      }

      this.d = 0.0F;
   }

   @Override
   public float cj() {
      return this.eu;
   }

   public ScrollContainer(Element element) {
      this.jb = 99.0F;
      this.j = this.c(element);
      this.a_recovered3 = new ScrollContainer.Entry();
   }

   @Override
   public void a_method58(LayoutMetrics layoutMetrics) {
      if (this.b) {
         this.q(layoutMetrics.po);
      }
   }

   @Override
   public void a(LayoutMetrics layoutMetrics2, boolean enabled3) {
      this.b = false;
   }

   public void c(float amount8, float amount9) {
      float amount10 = amount8 - this.aa();
      float amount11 = 8.0F;
      float amount12 = this.bp();
      float amount13 = this.nn;
      if (amount10 < amount13 + amount11) {
         amount13 = amount10 - amount11;
      } else if (amount10 + amount9 > amount13 + amount12 - amount11) {
         amount13 = amount10 + amount9 - amount12 + amount11;
      }

      if (amount13 != this.nn) {
         this.c(amount13, false);
      }
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics3) {
      if (!(this.aq() <= 0.5F) && !(layoutMetrics3.bm < this.bounds.ba() - 12.0F)) {
         float amount14 = this.d();
         float amount15 = this.bk();
         this.dq = layoutMetrics3.po >= amount14 && layoutMetrics3.po < amount14 + amount15 ? layoutMetrics3.po - amount14 : amount15 * 0.5F;
         this.b = true;
         this.q(layoutMetrics3.po);
         return true;
      } else {
         return false;
      }
   }

   private void q(float amount16) {
      float amount17 = this.bv_method59() - this.bk();
      float amount18 = amount17 <= 0.0F ? 0.0F : g((amount16 - this.dq - this.bj()) / amount17, 0.0F, 1.0F);
      this.nn = this.eu = amount18 * this.aq();
      this.d = 0.0F;
      this.bv_method60();
   }

   protected @Nullable Element hitTestSelf(float amount19, float amount20) {
      return this.aq() > 0.5F && amount19 >= this.bounds.ba() - 12.0F ? this : null;
   }

   private float bk() {
      float amount21 = this.bp();
      float amount22 = Math.max(amount21, this.j.bounds.mj);
      return Math.max(24.0F, this.bv_method59() * amount21 / amount22);
   }

   @Override
   public boolean a(LayoutMetrics layoutMetrics4, float amount23) {
      if (this.aq() <= 0.5F) {
         return false;
      }

      this.nn = g(this.nn - amount23 * 56.0F, -32.0F, this.aq() + 32.0F);
      this.jb = 0.0F;
      this.d = 0.0F;
      return true;
   }

   public final float a() {
      return this.eu;
   }

   public final float ag() {
      return this.nn;
   }

   static float g(float amount24, float amount25, float amount26) {
      return Math.max(amount25, Math.min(amount26, amount24));
   }

   public final float aq() {
      return Math.max(0.0F, this.j.bounds.mj - this.bp());
   }

   @Override
   public void c(UiContext uiContext) {
      if (this.ge) {
         this.e(uiContext);
         Canvas canvas2 = uiContext.a;
         float amount27 = uiContext.gr;
         float amount28 = this.am();
         float amount29 = this.aa();
         float amount30 = this.bc_method56();
         float amount31 = this.bp();
         float amount32 = uiContext.ge;
         float amount33 = uiContext.ha;
         float amount34 = uiContext.pu;
         float amount35 = uiContext.ev;
         canvas2.b(amount28 * amount27, amount29 * amount27, amount30 * amount27, amount31 * amount27);
         canvas2.a_method108().getMatrices().pushMatrix();

         try {
            canvas2.a_method108().getMatrices().translate(0.0F, -uiContext.w(this.eu * amount27));
            uiContext.ge = amount28;
            uiContext.ha = amount29 + this.eu;
            uiContext.pu = amount28 + amount30;
            uiContext.ev = amount29 + amount31 + this.eu;
            this.j.c(uiContext);
         } finally {
            canvas2.a_method108().getMatrices().popMatrix();
            canvas2.bm();
            uiContext.ge = amount32;
            uiContext.ha = amount33;
            uiContext.pu = amount34;
            uiContext.ev = amount35;
         }

         if (this.fn > 0.01F) {
            float amount36 = this.b ? 4.5F : 3.0F;
            float amount37 = this.bounds.ba() - amount36 - 3.0F;
            float amount38 = this.d();
            float amount39 = this.bk();
            canvas2.a(
               amount37 * amount27, amount38 * amount27, amount36 * amount27, amount39 * amount27, amount36 * 0.5F * amount27, Canvas.a(-1, 0.42F * this.fn), Canvas.a(-1, 0.3F * this.fn), 0, false
            );
         }

         this.a(uiContext);
      }
   }

   private float bj() {
      return this.aa() + 4.0F;
   }

   private float bv_method59() {
      return Math.max(0.0F, this.bp() - 8.0F);
   }

   protected void bv_method60() {
   }

   private final class Entry implements Layout {
      @Override
      public void a(Element element2, float amount40, float amount41, float[] values) {
         ScrollContainer.this.j.e(amount40, Float.POSITIVE_INFINITY);
         values[0] = ScrollContainer.this.j.jm;
         values[1] = Math.min(ScrollContainer.this.j.iy, amount41);
      }

      @Override
      public void a_method44(Element element3, float amount42, float amount43, float amount44, float amount45) {
         ScrollContainer.this.j.e(amount44, Float.POSITIVE_INFINITY);
         ScrollContainer.this.j.c(amount42, amount43, amount44, Math.max(amount45, ScrollContainer.this.j.iy));
         float amount46 = ScrollContainer.this.aq();
         ScrollContainer.this.nn = ScrollContainer.g(ScrollContainer.this.nn, 0.0F, amount46);
         ScrollContainer.this.eu = ScrollContainer.g(ScrollContainer.this.eu, 0.0F, amount46);
      }
   }
}
