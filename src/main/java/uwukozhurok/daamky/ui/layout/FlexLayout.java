package uwukozhurok.daamky.ui.layout;

public final class FlexLayout implements Layout {
   public FlexLayout.Alignment a_recovered1 = FlexLayout.Alignment.START;
   public final FlexLayout.Direction a_recovered2;
   public float f;
   public ElementStyle.Alignment b = ElementStyle.Alignment.STRETCH;

   public static FlexLayout a(float amount) {
      return new FlexLayout(FlexLayout.Direction.COLUMN, amount);
   }

   private static float c(Element element, boolean enabled) {
      if (element.a_recovered2.ok > 0.0F) {
         return element.a_recovered2.ok;
      }

      SizeSpec sizeSpec = enabled ? element.a_recovered2.c_recovered2 : element.a_recovered2.a_recovered2;
      return sizeSpec.a == SizeSpec.Unit.FILL ? 1.0F : 0.0F;
   }

   @Override
   public void a(Element element2, float amount2, float amount3, float[] values) {
      boolean enabled2 = this.a_recovered2 == FlexLayout.Direction.ROW;
      float amount4 = 0.0F;
      float amount5 = 0.0F;
      int value = 0;
      int value2 = 0;

      for (int index = element2.a_recovered1.size(); value2 < index; value2++) {
         Element element3 = (Element)element2.a_recovered1.get(value2);
         if (element3.ge) {
            element3.e(amount2, amount3);
            amount4 += b(element3, enabled2);
            amount5 = Math.max(amount5, a(element3, enabled2));
            value++;
         }
      }

      if (value > 1) {
         amount4 += this.f * (value - 1);
      }

      if (enabled2 && value > 0 && !Float.isInfinite(amount2)) {
         amount5 = this.a_method45(element2, amount2, amount3, amount4, amount5);
      }

      values[0] = enabled2 ? amount4 : amount5;
      values[1] = enabled2 ? amount5 : amount4;
   }

   @Override
   public void a_method44(Element element4, float amount6, float amount7, float amount8, float amount9) {
      boolean enabled3 = this.a_recovered2 == FlexLayout.Direction.ROW;
      float amount10 = enabled3 ? amount8 : amount9;
      float amount11 = enabled3 ? amount9 : amount8;
      int value3 = 0;
      float amount12 = 0.0F;
      float amount13 = 0.0F;
      float amount14 = 0.0F;
      int value4 = 0;

      for (int index2 = element4.a_recovered1.size(); value4 < index2; value4++) {
         Element element5 = (Element)element4.a_recovered1.get(value4);
         if (element5.ge) {
            element5.e(amount8, amount9);
            float amount15 = b(element5, enabled3);
            amount12 += amount15;
            amount13 += c(element5, enabled3);
            amount14 += element5.a_recovered2.dc * amount15;
            value3++;
         }
      }

      if (value3 != 0) {
         float amount16 = amount10 - amount12 - this.f * (value3 - 1);
         float amount17 = enabled3 ? amount6 : amount7;
         float amount18 = this.f;
         if (amount16 > 0.0F && amount13 <= 0.0F) {
            switch (this.a_recovered1) {
               case CENTER:
                  amount17 += amount16 * 0.5F;
                  break;
               case END:
                  amount17 += amount16;
                  break;
               case SPACE_BETWEEN:
                  amount18 += value3 > 1 ? amount16 / (value3 - 1) : 0.0F;
            }
         }

         int value5 = 0;

         for (int index3 = element4.a_recovered1.size(); value5 < index3; value5++) {
            Element element6 = (Element)element4.a_recovered1.get(value5);
            if (element6.ge) {
               float amount19 = b(element6, enabled3);
               if (amount16 > 0.0F && amount13 > 0.0F) {
                  amount19 += amount16 * c(element6, enabled3) / amount13;
               } else if (amount16 < 0.0F && amount14 > 0.0F) {
                  amount19 += amount16 * element6.a_recovered2.dc * b(element6, enabled3) / amount14;
               }

               amount19 = enabled3 ? element6.a_recovered2.i(amount19) : element6.a_recovered2.z(amount19);
               if (enabled3 && b(element6) && Math.abs(amount19 - b(element6, true)) > 0.5F) {
                  element6.e(amount19, amount9);
               }

               ElementStyle.Alignment alignment = element6.a_recovered2.c_recovered1 != ElementStyle.Alignment.AUTO ? element6.a_recovered2.c_recovered1 : this.b;
               SizeSpec sizeSpec2 = enabled3 ? element6.a_recovered2.a_recovered2 : element6.a_recovered2.c_recovered2;
               boolean enabled4 = alignment == ElementStyle.Alignment.STRETCH && sizeSpec2.a == SizeSpec.Unit.AUTO || sizeSpec2.a == SizeSpec.Unit.FILL;
               float amount20 = enabled4 ? amount11 : Math.min(a(element6, enabled3), amount11);
               amount20 = enabled3 ? element6.a_recovered2.z(amount20) : element6.a_recovered2.i(amount20);

               float amount21 = (enabled3 ? amount7 : amount6) + switch (alignment) {
                  case CENTER -> (amount11 - amount20) * 0.5F;
                  case END -> amount11 - amount20;
                  default -> 0.0F;
               };
               if (enabled3) {
                  element6.c(amount17, amount21, amount19, amount20);
               } else {
                  element6.c(amount21, amount17, amount20, amount19);
               }

               amount17 += amount19 + amount18;
            }
         }
      }
   }

   private static float b(Element element7, boolean enabled5) {
      SizeSpec sizeSpec3 = enabled5 ? element7.a_recovered2.c_recovered2 : element7.a_recovered2.a_recovered2;
      if (sizeSpec3.a == SizeSpec.Unit.FILL) {
         return enabled5 ? element7.cz : element7.me;
      } else {
         return enabled5 ? element7.jm : element7.iy;
      }
   }

   public static FlexLayout b(float amount22) {
      return new FlexLayout(FlexLayout.Direction.ROW, amount22);
   }

   private static float a(Element element8, float amount23, float amount24, float amount25) {
      float amount26 = b(element8, true);
      if (amount23 > 0.0F && amount24 > 0.0F) {
         amount26 += amount23 * c(element8, true) / amount24;
      } else if (amount23 < 0.0F && amount25 > 0.0F) {
         amount26 += amount23 * element8.a_recovered2.dc * b(element8, true) / amount25;
      }

      return element8.a_recovered2.i(amount26);
   }

   private float a_method45(Element element9, float amount27, float amount28, float amount29, float amount30) {
      float amount31 = amount27 - amount29;
      float amount32 = 0.0F;
      float amount33 = 0.0F;
      int value6 = 0;

      for (int index4 = element9.a_recovered1.size(); value6 < index4; value6++) {
         Element element10 = (Element)element9.a_recovered1.get(value6);
         if (element10.ge) {
            amount32 += c(element10, true);
            amount33 += element10.a_recovered2.dc * b(element10, true);
         }
      }

      if (amount31 > 0.0F && amount32 > 0.0F || amount31 < 0.0F && amount33 > 0.0F) {
         float amount34 = 0.0F;
         int value7 = 0;

         for (int index5 = element9.a_recovered1.size(); value7 < index5; value7++) {
            Element element11 = (Element)element9.a_recovered1.get(value7);
            if (element11.ge) {
               float amount35 = a(element11, amount31, amount32, amount33);
               if (b(element11) && Math.abs(amount35 - b(element11, true)) > 0.5F) {
                  element11.e(amount35, amount28);
               }

               amount34 = Math.max(amount34, a(element11, true));
            }
         }

         return amount34;
      } else {
         return amount30;
      }
   }

   public FlexLayout(FlexLayout.Direction direction, float amount36) {
      this.a_recovered2 = direction;
      this.f = amount36;
   }

   private static boolean b(Element element12) {
      return element12.a_recovered2.c_recovered2.a == SizeSpec.Unit.AUTO || element12.a_recovered2.c_recovered2.a == SizeSpec.Unit.FILL;
   }

   private static float a(Element element13, boolean enabled6) {
      SizeSpec sizeSpec4 = enabled6 ? element13.a_recovered2.a_recovered2 : element13.a_recovered2.c_recovered2;
      if (sizeSpec4.a == SizeSpec.Unit.FILL) {
         return enabled6 ? element13.me : element13.cz;
      } else {
         return enabled6 ? element13.iy : element13.jm;
      }
   }

   public FlexLayout a(ElementStyle.Alignment alignment2) {
      this.b = alignment2;
      return this;
   }

   public FlexLayout a(FlexLayout.Alignment alignment3) {
      this.a_recovered1 = alignment3;
      return this;
   }

   public enum Direction {
      ROW,
      COLUMN;
   }

   public enum Alignment {
      START,
      CENTER,
      END,
      SPACE_BETWEEN;
   }
}
