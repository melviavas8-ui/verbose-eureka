package uwukozhurok.daamky.ui.layout;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class HitTest {
   public static @Nullable Element a_method46(Element element) {
      if (!element.ge) {
         return null;
      }

      if (element.isFocusable()) {
         return element;
      }

      int value = 0;

      for (int index = element.a_recovered1.size(); value < index; value++) {
         Element element2 = a_method46((Element)element.a_recovered1.get(value));
         if (element2 != null) {
            return element2;
         }
      }

      return null;
   }

   public static float[] a_method47(Element element3) {
      float amount = 0.0F;

      for (Element index2 = element3.d_recovered1; index2 != null; index2 = index2.d_recovered1) {
         amount += index2.cj();
      }

      return new float[]{element3.bounds.tx, element3.bounds.nt - amount, element3.bounds.qu, element3.bounds.mj};
   }

   public static @Nullable Element a(Element element4, @Nullable Element element5, boolean enabled) {
      List items = a_method48(element4);
      if (items.isEmpty()) {
         return null;
      } else {
         int value2 = element5 == null ? -1 : items.indexOf(element5);
         if (value2 < 0) {
            return enabled ? (Element)items.get(0) : (Element)items.get(items.size() - 1);
         } else {
            return (Element)items.get(Math.floorMod(value2 + (enabled ? 1 : -1), items.size()));
         }
      }
   }

   private static void a(Element element6, List items2) {
      if (element6.ge) {
         if (element6.isFocusable()) {
            items2.add(element6);
         }

         int value3 = 0;

         for (int index3 = element6.a_recovered1.size(); value3 < index3; value3++) {
            a((Element)element6.a_recovered1.get(value3), items2);
         }
      }
   }

   private HitTest() {
   }

   public static List a_method48(Element element7) {
      ArrayList items3 = new ArrayList();
      a(element7, items3);
      return items3;
   }

   public static @Nullable Element a(Element element8, @Nullable Element element9, int value4, int value5) {
      List<Element> items4 = a_method48(element8);
      if (items4.isEmpty()) {
         return null;
      }

      if (element9 != null && items4.contains(element9)) {
         float[] values = a_method47(element9);
         float amount2 = values[0] + values[2] * 0.5F;
         float amount3 = values[1] + values[3] * 0.5F;
         Element element10 = null;
         float amount4 = Float.MAX_VALUE;

         for (Element element11 : items4) {
            if (element11 != element9) {
               float[] values2 = a_method47(element11);
               float amount5 = values2[0] + values2[2] * 0.5F;
               float amount6 = values2[1] + values2[3] * 0.5F;
               float amount7 = (amount5 - amount2) * value4 + (amount6 - amount3) * value5;
               float amount8 = value4 > 0
                  ? values2[0] - (values[0] + values[2])
                  : (value4 < 0 ? values[0] - (values2[0] + values2[2]) : (value5 > 0 ? values2[1] - (values[1] + values[3]) : values[1] - (values2[1] + values2[3])));
               if (!(amount7 <= 0.5F) && !(amount8 < -Math.min(values[2], values[3]) * 0.5F)) {
                  float amount9 = Math.abs((amount5 - amount2) * value5) + Math.abs((amount6 - amount3) * value4);
                  float amount10 = amount7 + amount9 * 2.0F;
                  if (amount10 < amount4) {
                     amount4 = amount10;
                     element10 = element11;
                  }
               }
            }
         }

         return element10;
      } else {
         return (Element)items4.get(0);
      }
   }
}
