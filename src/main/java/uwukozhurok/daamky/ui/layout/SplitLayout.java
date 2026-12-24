package uwukozhurok.daamky.ui.layout;

import org.jspecify.annotations.Nullable;

public final class SplitLayout implements Layout {
   private final float hn;
   private final float hg;

   private static void a(Element element, Element element2, float amount, float amount2) {
      element.e(Float.POSITIVE_INFINITY, amount2);
      element2.e(amount, amount2);
   }

   public SplitLayout(float amount3, float amount4) {
      this.hn = amount3;
      this.hg = amount4;
   }

   @Override
   public void a_method44(Element element3, float amount5, float amount6, float amount7, float amount8) {
      Element element4 = a(element3, 0);
      Element element5 = a(element3, 1);
      if (element4 != null && element5 != null) {
         a(element4, element5, amount7, amount8);
         if (this.a(element4, element5, amount7)) {
            float amount9 = element5.jm;
            float amount10 = Math.min(amount8, element5.iy);
            element4.c(amount5, amount6 + (amount8 - element4.iy) * 0.5F, Math.max(0.0F, amount7 - this.hn - amount9), element4.iy);
            element5.c(amount5 + amount7 - amount9, amount6 + (amount8 - amount10) * 0.5F, amount9, amount10);
         } else {
            element4.c(amount5, amount6, amount7, element4.iy);
            float amount11 = element5.a_recovered2.c_recovered1 == ElementStyle.Alignment.STRETCH ? amount7 : Math.min(amount7, element5.jm);
            element5.c(amount5, amount6 + element4.iy + this.hg, amount11, element5.iy);
         }
      } else {
         Element element6 = element4 != null ? element4 : element5;
         if (element6 != null) {
            element6.e(amount7, amount8);
            element6.c(amount5, amount6 + Math.max(0.0F, amount8 - element6.iy) * 0.5F, amount7, Math.min(amount8, element6.iy));
         }
      }
   }

   public static boolean e(Element element7) {
      Element element8 = a(element7, 0);
      Element element9 = a(element7, 1);
      return element8 != null && element9 != null && element9.bounds.nt >= element8.bounds.q() - 0.5F;
   }

   @Override
   public void a(Element element10, float amount12, float amount13, float[] values) {
      Element element11 = a(element10, 0);
      Element element12 = a(element10, 1);
      if (element11 != null && element12 != null) {
         a(element11, element12, amount12, amount13);
         if (this.a(element11, element12, amount12)) {
            values[0] = element11.jm + this.hn + element12.jm;
            values[1] = Math.max(element11.iy, element12.iy);
         } else {
            values[0] = Math.min(amount12, Math.max(element11.jm, element12.jm));
            values[1] = element11.iy + this.hg + element12.iy;
         }
      } else {
         Element element13 = element11 != null ? element11 : element12;
         if (element13 != null) {
            element13.e(amount12, amount13);
            values[0] = element13.jm;
            values[1] = element13.iy;
         }
      }
   }

   private static @Nullable Element a(Element element14, int value) {
      int value2 = 0;
      int value3 = 0;

      for (int index = element14.a_recovered1.size(); value3 < index; value3++) {
         Element element15 = (Element)element14.a_recovered1.get(value3);
         if (element15.ge && value2++ == value) {
            return element15;
         }
      }

      return null;
   }

   private boolean a(Element element16, Element element17, float amount14) {
      return element16.jm + this.hn + element17.jm <= amount14 + 0.5F;
   }
}
