package uwukozhurok.daamky.ui.layout;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class Element {
   @Nullable Element d_recovered1;
   float me;
   @Nullable UiInput b;
   String fp;
   final ArrayList<Element> a_recovered1 = new ArrayList(4);
   boolean ff;
   public final Bounds bounds;
   private final float[] bh;
   float iy;
   boolean ge;
   public final ElementStyle a_recovered2 = new ElementStyle();
   boolean ch;
   float jm;
   boolean m;
   float cz;
   public @Nullable Layout a_recovered3;

   public Element() {
      this.bounds = new Bounds();
      this.bh = new float[2];
      this.ch = true;
      this.ge = true;
      this.fp = "";
   }

   public Element c(Element element) {
      if (element.d_recovered1 != null) {
         element.d_recovered1.d_method51(element);
      }

      element.d_recovered1 = this;
      this.a_recovered1.add(element);
      this.io();
      return element;
   }

   public void d_method51(Element element2) {
      if (this.a_recovered1.remove(element2)) {
         element2.d_recovered1 = null;
         this.io();
      }
   }

   public void cl() {
      for (Element element3 : this.a_recovered1) {
         element3.d_recovered1 = null;
      }

      this.a_recovered1.clear();
      this.io();
   }

   public final List<Element> children() {
      return this.a_recovered1;
   }

   public final @Nullable Element k() {
      return this.d_recovered1;
   }

   public final boolean d_method52(@Nullable Element element4) {
      for (Element index = element4; index != null; index = index.d_recovered1) {
         if (index == this) {
            return true;
         }
      }

      return false;
   }

   public final @Nullable UiInput b() {
      Element element5 = this;

      while (element5.d_recovered1 != null) {
         element5 = element5.d_recovered1;
      }

      return element5.b;
   }

   public Element a(@Nullable Layout layout2) {
      this.a_recovered3 = layout2;
      this.io();
      return this;
   }

   public Element b(SizeSpec sizeSpec) {
      this.a_recovered2.c_recovered2 = sizeSpec;
      this.io();
      return this;
   }

   public Element a(SizeSpec sizeSpec2) {
      this.a_recovered2.a_recovered2 = sizeSpec2;
      this.io();
      return this;
   }

   public Element setSize(float amount, float amount2) {
      this.a_recovered2.c_recovered2 = SizeSpec.a(amount);
      this.a_recovered2.a_recovered2 = SizeSpec.a(amount2);
      this.io();
      return this;
   }

   public Element setPadding(float amount3) {
      this.a_recovered2.a_recovered1.a(amount3);
      this.io();
      return this;
   }

   public Element setPadding(float amount4, float amount5) {
      this.a_recovered2.a_recovered1.a(amount4, amount5);
      this.io();
      return this;
   }

   public Element b(float amount6) {
      this.a_recovered2.ok = amount6;
      this.io();
      return this;
   }

   public Element a(ElementStyle.Alignment alignment) {
      this.a_recovered2.c_recovered1 = alignment;
      this.io();
      return this;
   }

   public Element a(String text) {
      this.fp = text;
      return this;
   }

   public String m_method53() {
      return this.fp;
   }

   public String ci() {
      return this.fp;
   }

   public Element a(boolean enabled) {
      if (this.ge != enabled) {
         this.ge = enabled;
         this.io();
      }

      return this;
   }

   public final boolean isVisible() {
      return this.ge;
   }

   public Element c(boolean enabled2) {
      this.m = enabled2;
      return this;
   }

   public Element b(boolean enabled3) {
      this.ff = enabled3;
      return this;
   }

   public final boolean co() {
      return this.ff;
   }

   public boolean isFocusable() {
      if (this.m && !this.ff) {
         for (Element index2 = this; index2 != null; index2 = index2.d_recovered1) {
            if (!index2.ge) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public final boolean bc_method55() {
      UiInput uiInput = this.b();
      return uiInput != null && this.d_method52(uiInput.a());
   }

   public final boolean j() {
      UiInput uiInput2 = this.b();
      return uiInput2 != null && uiInput2.e() == this;
   }

   public final boolean m_method54() {
      UiInput uiInput3 = this.b();
      return uiInput3 != null && uiInput3.d() == this;
   }

   public final boolean ei() {
      UiInput uiInput4 = this.b();
      return uiInput4 != null && uiInput4.d() == this && uiInput4.ag();
   }

   public final float ai() {
      UiInput uiInput5 = this.b();
      return uiInput5 == null ? Float.NaN : uiInput5.f();
   }

   public final float ab() {
      UiInput uiInput6 = this.b();
      if (uiInput6 == null) {
         return Float.NaN;
      }

      float amount7 = 0.0F;

      for (Element index3 = this.d_recovered1; index3 != null; index3 = index3.d_recovered1) {
         amount7 += index3.cj();
      }

      return uiInput6.ce() + amount7;
   }

   public final void io() {
      for (Element index4 = this; index4 != null; index4 = index4.d_recovered1) {
         index4.ch = true;
      }
   }

   public final boolean z() {
      return this.ch;
   }

   public final float getMeasuredWidth() {
      return this.jm;
   }

   public final float ae() {
      return this.iy;
   }

   public final float aa() {
      return this.bounds.nt + this.a_recovered2.a_recovered1.lx;
   }

   public void c(float amount8, float amount9, float amount10, float amount11) {
      this.bounds.a_method36(amount8, amount9, amount10, amount11);
      Insets a_recovered12 = this.a_recovered2.a_recovered1;
      if (this.a_recovered3 != null) {
         this.a_recovered3.a_method44(this, amount8 + a_recovered12.jg, amount9 + a_recovered12.lx, Math.max(0.0F, amount10 - a_recovered12.bt()), Math.max(0.0F, amount11 - a_recovered12.bm()));
      }

      this.ch = false;
      this.r_method50();
   }

   public void p_method191(float amount12) {
      int value = 0;

      for (int index5 = this.a_recovered1.size(); value < index5; value++) {
         Element child = this.a_recovered1.get(value);
         if (child.ge) child.p_method191(amount12);
      }
   }

   protected void r_method50() {
   }

   public boolean a(LayoutMetrics layoutMetrics, float amount13) {
      return false;
   }

   protected void a(float amount14, float amount15, float[] values) {
   }

   public final float bc_method56() {
      return Math.max(0.0F, this.bounds.qu - this.a_recovered2.a_recovered1.bt());
   }

   public void a(LayoutMetrics layoutMetrics2, boolean enabled4) {
   }

   protected void a(UiContext uiContext) {
   }

   protected @Nullable Element hitTestSelf(float amount16, float amount17) {
      return null;
   }

   public void c(UiContext uiContext2) {
      if (this.ge) {
         this.e(uiContext2);
         this.b(uiContext2);
         this.a(uiContext2);
      }
   }

   public final float bp() {
      return Math.max(0.0F, this.bounds.mj - this.a_recovered2.a_recovered1.bm());
   }

   public void m(boolean enabled5) {
   }

   public float cj() {
      return 0.0F;
   }

   protected void b(UiContext uiContext3) {
      int value2 = 0;

      for (int index6 = this.a_recovered1.size(); value2 < index6; value2++) {
         Element element6 = (Element)this.a_recovered1.get(value2);
         if (element6.ge && uiContext3.a(element6.bounds)) {
            element6.c(uiContext3);
         }
      }
   }

   public final float am() {
      return this.bounds.tx + this.a_recovered2.a_recovered1.jg;
   }

   public boolean a_method57(LayoutMetrics layoutMetrics3) {
      return false;
   }

   public final void ex() {
      float amount18 = this.bounds.nt;
      float amount19 = this.bounds.mj;

      for (Element index7 = this.d_recovered1; index7 != null; index7 = index7.d_recovered1) {
         if (index7 instanceof ScrollContainer scrollContainer) {
            scrollContainer.c(amount18, amount19);
            amount18 -= scrollContainer.nn;
         }
      }
   }

   public void e(float amount20, float amount21) {
      Insets a_recovered13 = this.a_recovered2.a_recovered1;
      float amount22 = a_recovered13.bt();
      float amount23 = a_recovered13.bm();
      float amount24 = Math.min(
         this.a_recovered2.c_recovered2.a == SizeSpec.Unit.AUTO ? amount20 : this.a_recovered2.c_recovered2.b(amount20, amount20), this.a_recovered2.rw
      );
      float amount25 = Math.min(
         this.a_recovered2.a_recovered2.a == SizeSpec.Unit.AUTO ? amount21 : this.a_recovered2.a_recovered2.b(amount21, amount21), this.a_recovered2.kx
      );
      this.bh[0] = 0.0F;
      this.bh[1] = 0.0F;
      if (this.a_recovered3 != null) {
         this.a_recovered3.a(this, Math.max(0.0F, amount24 - amount22), Math.max(0.0F, amount25 - amount23), this.bh);
      } else {
         this.a(Math.max(0.0F, amount24 - amount22), Math.max(0.0F, amount25 - amount23), this.bh);
      }

      this.cz = this.a_recovered2.i(this.bh[0] + amount22);
      this.me = this.a_recovered2.z(this.bh[1] + amount23);
      this.jm = this.a_recovered2.i(this.a_recovered2.c_recovered2.b(amount20, this.bh[0] + amount22));
      this.iy = this.a_recovered2.z(this.a_recovered2.a_recovered2.b(amount21, this.bh[1] + amount23));
   }

   public boolean q() {
      return false;
   }

   public void a_method58(LayoutMetrics layoutMetrics4) {
   }

   protected void e(UiContext uiContext4) {
   }

   public boolean c(int value3) {
      return false;
   }

   public boolean e(int value4, int value5) {
      return false;
   }
}
