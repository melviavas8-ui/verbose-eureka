package uwukozhurok.daamky.ui.layout;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public class ScrollList extends ScrollContainer {
   private final Supplier e;
   private final float lt;
   private final ArrayDeque b_recovered1;
   private List al = List.of();
   private final ScrollList.Handler a;
   private int oy;
   private final float s;
   private final ArrayList<ScrollList.Entry2> b_recovered2 = new ArrayList();

   public List r_method49() {
      return this.b_recovered2;
   }

   private ScrollList.Entry2 a(int value) {
      for (ScrollList.Entry2 entry2 : this.b_recovered2) {
         if (entry2.oa == value) {
            return entry2;
         }
      }

      ScrollList.Entry2 entry22 = (ScrollList.Entry2)this.b_recovered1.poll();
      if (entry22 == null) {
         entry22 = new ScrollList.Entry2((Element)this.e.get());
         this.oy++;
      }

      entry22.oa = value;
      this.a.a(entry22.q, this.al.get(value), value);
      entry22.d_recovered1 = this.j;
      this.j.a_recovered1.add(entry22);
      this.b_recovered2.add(entry22);
      float amount = this.j.am();
      float amount2 = this.j.bc_method56();
      entry22.e(amount2, this.s);
      entry22.c(amount, this.j.aa() + value * this.bu(), amount2, this.s);
      return entry22;
   }

   public void d(List items) {
      this.al = items;

      for (ScrollList.Entry2 entry23 : this.b_recovered2) {
         entry23.oa = -1;
      }

      this.io();
   }

   @Override
   public boolean e(int value2, int value3) {
      UiInput uiInput = this.b();
      ScrollList.Entry2 entry24 = uiInput == null ? null : this.a(uiInput.d());
      int value4 = this.al.size();
      if (entry24 != null && value4 > 0) {
         int value5 = Math.max(1, (int)(this.bp() / this.bu()) - 1);

         int value6 = switch (value2) {
            case 264 -> entry24.oa + 1;
            case 265 -> entry24.oa - 1;
            case 266 -> entry24.oa - value5;
            case 267 -> entry24.oa + value5;
            case 268 -> 0;
            case 269 -> value4 - 1;
            default -> Integer.MIN_VALUE;
         };
         if (value6 != Integer.MIN_VALUE) {
            value6 = Math.max(0, Math.min(value4 - 1, value6));
            if (value6 != entry24.oa) {
               this.a(value6, false);
               this.ab(value6);
               Element element = HitTest.a_method46(this.a(value6));
               if (element != null) {
                  uiInput.a(element, true);
               }

               return true;
            }

            return value2 != 265 && value2 != 264;
         }
      }

      return super.e(value2, value3);
   }

   public List p() {
      return this.al;
   }

   @Override
   protected void r_method50() {
      this.ab(-1);
   }

   private float bu() {
      return this.s + this.lt;
   }

   public int y() {
      return this.oy;
   }

   public ScrollList(float amount3, float amount4, Supplier supplier, ScrollList.Handler handler) {
      super(new Element());
      this.b_recovered1 = new ArrayDeque();
      this.s = amount3;
      this.lt = amount4;
      this.e = supplier;
      this.a = handler;
      this.j.a_recovered3 = new ScrollList.Entry();
   }

   private ScrollList.@Nullable Entry2 a(@Nullable Element element2) {
      for (Element index = element2; index != null; index = index.d_recovered1) {
         if (index instanceof ScrollList.Entry2 entry25 && entry25.d_recovered1 == this.j) {
            return entry25;
         }
      }

      return null;
   }

   public void a(int value7, boolean enabled) {
      float amount5 = value7 * this.bu();
      float amount6 = this.bp();
      float amount7 = this.nn;
      if (amount5 < amount7) {
         amount7 = amount5;
      } else if (amount5 + this.s > amount7 + amount6) {
         amount7 = amount5 + this.s - amount6;
      }

      this.c(amount7, enabled);
   }

   @Override
   protected void bv_method60() {
      this.ab(-1);
   }

   private void ab(int value8) {
      int value9 = this.al.size();
      float amount8 = this.bp();
      int value10 = 0;
      int value11 = -1;
      if (value9 > 0 && amount8 > 0.0F) {
         value10 = Math.max(0, (int)Math.floor((Math.min(this.eu, this.nn) - this.s) / this.bu()));
         value11 = Math.min(value9 - 1, (int)Math.floor((Math.max(this.eu, this.nn) + amount8 + this.s) / this.bu()));
      }

      for (int index2 = this.b_recovered2.size() - 1; index2 >= 0; index2--) {
         ScrollList.Entry2 entry26 = (ScrollList.Entry2)this.b_recovered2.get(index2);
         if (entry26.oa < 0 || entry26.oa >= value9 || (entry26.oa < value10 || entry26.oa > value11) && entry26.oa != value8) {
            this.b_recovered2.remove(index2);
            this.j.a_recovered1.remove(entry26);
            entry26.d_recovered1 = null;
            this.b_recovered1.push(entry26);
         }
      }

      for (int index3 = value10; index3 <= value11; index3++) {
         this.a(index3);
      }

      if (value8 >= 0 && value8 < value9) {
         this.a(value8);
      }
   }

   private final class Entry implements Layout {
      @Override
      public void a(Element element3, float amount9, float amount10, float[] values) {
         int value12 = ScrollList.this.al.size();
         values[0] = Float.isFinite(amount9) ? amount9 : 0.0F;
         values[1] = value12 == 0 ? 0.0F : value12 * ScrollList.this.s + (value12 - 1) * ScrollList.this.lt;
      }

      @Override
      public void a_method44(Element element4, float amount11, float amount12, float amount13, float amount14) {
         for (ScrollList.Entry2 entry27 : ScrollList.this.b_recovered2) {
            if (entry27.oa >= 0) {
               entry27.e(amount13, ScrollList.this.s);
               entry27.c(amount11, amount12 + entry27.oa * ScrollList.this.bu(), amount13, ScrollList.this.s);
            }
         }
      }
   }

   @FunctionalInterface
   public interface Handler {
      void a(Element element5, Object result, int value13);
   }

   public static final class Entry2 extends Element {
      int oa = -1;
      public final Element q;

      Entry2(Element element6) {
         this.q = this.c(element6);
         this.a_recovered3 = new AnchorLayout();
      }

      public int a() {
         return this.oa;
      }
   }
}
