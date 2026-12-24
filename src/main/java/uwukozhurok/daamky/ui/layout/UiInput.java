package uwukozhurok.daamky.ui.layout;

import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.render.canvas.Canvas;

public final class UiInput {
   private final UiContext a_recovered1 = new UiContext();
   private int ji;
   private float da;
   private float it;
   private Consumer<String> f_recovered1;
   public final Element b;
   private float bt;
   private float ex;
   private boolean et;
   private final LayoutMetrics a_recovered2 = new LayoutMetrics();
   private @Nullable Element l;
   private float bk;
   private @Nullable Element f_recovered2;
   private @Nullable Element e;

   public UiInput(Element element) {
      this.da = -1.0F;
      this.ex = -1.0F;
      this.bt = -1000000.0F;
      this.it = -1000000.0F;
      this.f_recovered1 = text -> {};
      this.b = element;
      element.b = this;
      element.a_recovered2.c_recovered2 = SizeSpec.b;
      element.a_recovered2.a_recovered2 = SizeSpec.b;
   }

   public void b(Consumer<String> consumer) {
      this.f_recovered1 = consumer;
   }

   public void h(float amount) {
      float amount2 = Math.min(amount, 0.05F);
      this.bk += amount2;
      this.b.p_method191(amount2);
      if (this.b.ch && this.da >= 0.0F) {
         this.a(this.da, this.ex);
      }

      if (this.f_recovered2 != null && (!this.b.d_method52(this.f_recovered2) || !this.f_recovered2.isFocusable())) {
         this.a(null, false);
      }

      if (this.l != null && !this.b.d_method52(this.l)) {
         this.l = null;
      }
   }

   /** Release the old screen's mouse capture before returning from another screen. */
   public void resetInteraction() {
      Element captured = this.l;
      this.l = null;
      if (captured != null) captured.a(this.a_method63(captured, this.bt, this.it), false);
      this.a(null, false);
      this.e = null;
      this.bt = this.it = -1000000.0F;
   }

   public @Nullable Element d() {
      return this.f_recovered2;
   }

   public float f() {
      return this.bt;
   }

   public boolean ag() {
      return this.et;
   }

   public void c(Canvas canvas2, float amount3, float amount4) {
      UiContext a_recovered12 = this.a_recovered1;
      a_recovered12.a = canvas2;
      a_recovered12.gr = amount3;
      a_recovered12.fe = amount4;
      a_recovered12.cl = this.bk;
      a_recovered12.c = this.f_recovered2;
      a_recovered12.o = this.e;
      a_recovered12.m = this.l;
      a_recovered12.bo = this.et;
      a_recovered12.ge = -Float.MAX_VALUE;
      a_recovered12.ha = -Float.MAX_VALUE;
      a_recovered12.pu = Float.MAX_VALUE;
      a_recovered12.ev = Float.MAX_VALUE;
      this.b.c(a_recovered12);
   }

   public boolean b(float amount5, float amount6, int value, int value2) {
      this.ji = value2;
      this.d_method61(amount5, amount6);
      Element element2 = this.d_method62(amount5, amount6);
      if (element2 == null) {
         this.a(null, false);
         return false;
      }

      Element element3 = element2;

      while (element3 != null && !element3.isFocusable()) {
         element3 = element3.d_recovered1;
      }

      this.a(element3, false);

      for (Element index = element2; index != null; index = index.d_recovered1) {
         if (!index.ff) {
            LayoutMetrics layoutMetrics = this.a_method63(index, amount5, amount6);
            layoutMetrics.ey = value;
            layoutMetrics.hz = value2;
            layoutMetrics.sr = 0.0F;
            layoutMetrics.eq = 0.0F;
            if (index.a_method57(layoutMetrics)) {
               this.l = index;
               break;
            }
         }
      }

      return true;
   }

   public boolean a(int value3, int value4) {
      for (Element index2 = this.f_recovered2; index2 != null; index2 = index2.d_recovered1) {
         if (!index2.ff && index2.e(value3, value4)) {
            this.et = true;
            return true;
         }
      }

      if (value3 == 258) {
         Element element4 = HitTest.a(this.b, this.f_recovered2, (value4 & 1) == 0);
         if (element4 != null) {
            this.a(element4, true);
         }

         return element4 != null;
      } else {
         int value5 = value3 == 262 ? 1 : (value3 == 263 ? -1 : 0);
         int value6 = value3 == 264 ? 1 : (value3 == 265 ? -1 : 0);
         if (value5 == 0 && value6 == 0) {
            return false;
         }

         Element element5 = HitTest.a(this.b, this.f_recovered2, value5, value6);
         if (element5 != null) {
            this.a(element5, true);
         }

         return element5 != null;
      }
   }

   public void a(@Nullable Element element6, boolean enabled) {
      if (element6 == this.f_recovered2) {
         if (enabled && element6 != null && !this.et) {
            this.et = true;
            element6.ex();
         }
      } else {
         Element f_recovered22 = this.f_recovered2;
         this.f_recovered2 = element6;
         this.et = enabled && element6 != null;
         if (f_recovered22 != null) {
            f_recovered22.m(false);
         }

         if (element6 != null) {
            element6.m(true);
            if (enabled) {
               element6.ex();
               String text2 = element6.ci();
               if (text2 != null && !text2.isEmpty()) {
                  this.f_recovered1.accept(text2);
               }
            }
         }
      }
   }

   public void av(String text3) {
      if (text3 != null && !text3.isEmpty()) {
         this.f_recovered1.accept(text3);
      }
   }

   public @Nullable Element e() {
      return this.l;
   }

   public boolean a(float amount7, float amount8) {
      if (amount7 != this.da || amount8 != this.ex) {
         this.da = amount7;
         this.ex = amount8;
         this.b.ch = true;
      }

      if (!this.b.ch) {
         return false;
      }

      this.b.e(amount7, amount8);
      this.b.c(0.0F, 0.0F, amount7, amount8);
      this.id();
      return true;
   }

   public @Nullable Element a() {
      return this.e;
   }

   public void q(int value7) {
      this.ji = value7;
   }

   public void d_method61(float amount9, float amount10) {
      float amount11 = amount9 - this.bt;
      float amount12 = amount10 - this.it;
      this.bt = amount9;
      this.it = amount10;
      if (this.l != null && (amount11 != 0.0F || amount12 != 0.0F)) {
         LayoutMetrics layoutMetrics2 = this.a_method63(this.l, amount9, amount10);
         layoutMetrics2.sr = amount11;
         layoutMetrics2.eq = amount12;
         layoutMetrics2.hz = this.ji;
         this.l.a_method58(layoutMetrics2);
      }

      this.id();
   }

   private LayoutMetrics a_method63(Element element7, float amount13, float amount14) {
      float amount15 = 0.0F;

      for (Element index3 = element7.d_recovered1; index3 != null; index3 = index3.d_recovered1) {
         amount15 += index3.cj();
      }

      this.a_recovered2.u = amount13;
      this.a_recovered2.qj = amount14;
      this.a_recovered2.bm = amount13;
      this.a_recovered2.po = amount14 + amount15;
      return this.a_recovered2;
   }

   public boolean h(int value8) {
      for (Element index4 = this.f_recovered2; index4 != null; index4 = index4.d_recovered1) {
         if (!index4.ff && index4.c(value8)) {
            return true;
         }
      }

      return false;
   }

   private static @Nullable Element a_method64(Element element8, float amount16, float amount17) {
      if (!element8.ge) {
         return null;
      }

      boolean enabled2 = element8.bounds.b(amount16, amount17);
      if (element8.q() && !enabled2) {
         return null;
      }

      Element element9 = enabled2 ? element8.hitTestSelf(amount16, amount17) : null;
      if (element9 != null) {
         return element9;
      }

      float amount18 = amount17 + element8.cj();

      for (int index5 = element8.a_recovered1.size() - 1; index5 >= 0; index5--) {
         Element element10 = a_method64((Element)element8.a_recovered1.get(index5), amount16, amount18);
         if (element10 != null) {
            return element10;
         }
      }

      return enabled2 ? element8 : null;
   }

   public boolean a(float amount19, float amount20, int value9, int value10) {
      this.d_method61(amount19, amount20);
      Element element11 = this.l;
      if (element11 == null) {
         return this.d_method62(amount19, amount20) != null;
      }

      this.l = null;
      Element element12 = this.d_method62(amount19, amount20);
      LayoutMetrics layoutMetrics3 = this.a_method63(element11, amount19, amount20);
      layoutMetrics3.ey = value9;
      layoutMetrics3.hz = value10;
      element11.a(layoutMetrics3, element12 != null && element11.d_method52(element12));
      this.id();
      return true;
   }

   private static @Nullable Element b(@Nullable Element element13) {
      while (element13 != null && !element13.isFocusable()) {
         element13 = element13.d_recovered1;
      }

      return element13;
   }

   public float ce() {
      return this.it;
   }

   public boolean a(float amount21, float amount22, float amount23) {
      this.d_method61(amount21, amount22);

      for (Element index6 = this.d_method62(amount21, amount22); index6 != null; index6 = index6.d_recovered1) {
         if (!index6.ff && index6.a(this.a_method63(index6, amount21, amount22), amount23)) {
            this.id();
            return true;
         }
      }

      return false;
   }

   private void id() {
      Element element14 = this.e;
      this.e = this.d_method62(this.bt, this.it);
      Element element15 = b(element14);
      Element element16 = b(this.e);
      if (element16 != null && element16 != element15) {
         UiFeedback.a(UiFeedback.State.HOVER, 0.9700001F + 0.059999995F * (element16.getClass().getSimpleName().length() % 3) / 2.0F);
      }
   }

   public @Nullable Element d_method62(float amount24, float amount25) {
      return a_method64(this.b, amount24, amount25);
   }
}
