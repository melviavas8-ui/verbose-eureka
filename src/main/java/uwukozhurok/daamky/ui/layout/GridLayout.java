package uwukozhurok.daamky.ui.layout;

public final class GridLayout implements Layout {
   public float to;
   public float si;
   public int tr;
   public boolean ea;
   private boolean stableColumns;

   /** Keep a card in its column throughout a height animation. */
   public GridLayout stableColumns() {
      this.stableColumns = true;
      return this;
   }
   public float v;

   public static GridLayout b(float amount, float amount2) {
      GridLayout gridLayout = new GridLayout(0, amount, amount2, amount2);
      gridLayout.ea = true;
      return gridLayout;
   }

   public int b(float amount3) {
      if (this.tr > 0) {
         return this.tr;
      } else {
         return Float.isFinite(amount3) && !(this.si <= 0.0F) ? Math.max(1, (int)Math.floor((amount3 + this.v) / (this.si + this.v))) : 1;
      }
   }

   private float a(Element element, float amount4, float amount5, float amount6, int value, boolean enabled) {
      float[] values = new float[value];
      boolean[] values2 = new boolean[value];
      int value2 = 0;
      int visibleIndex = 0;

      for (int index = element.a_recovered1.size(); value2 < index; value2++) {
         Element element2 = (Element)element.a_recovered1.get(value2);
         if (element2.ge) {
            element2.e(amount6, Float.POSITIVE_INFINITY);
            int value3 = stableColumns ? visibleIndex++ % value : 0;
            if (!stableColumns) {
               for (int index2 = 1; index2 < value; index2++) {
                  if (values[index2] < values[value3] - 0.5F) value3 = index2;
               }
            }

            float amount7 = values[value3] + (values2[value3] ? this.to : 0.0F);
            if (enabled) {
               element2.c(amount4 + value3 * (amount6 + this.v), amount5 + amount7, amount6, element2.iy);
            }

            values[value3] = amount7 + element2.iy;
            values2[value3] = true;
         }
      }

      float amount8 = 0.0F;

      for (float amount9 : values) {
         amount8 = Math.max(amount8, amount9);
      }

      return amount8;
   }

   public static GridLayout a(float amount10, float amount11) {
      return new GridLayout(0, amount10, amount11, amount11);
   }

   public static GridLayout a(int value4, float amount12) {
      return new GridLayout(Math.max(1, value4), 0.0F, amount12, amount12);
   }

   @Override
   public void a_method44(Element element3, float amount13, float amount14, float amount15, float amount16) {
      int value5 = this.b(amount15);
      float amount17 = this.c(amount15, value5);
      if (this.ea) {
         this.a(element3, amount13, amount14, amount17, value5, true);
      } else {
         int value6 = 0;
         float amount18 = amount14;
         int value7 = element3.a_recovered1.size();

         while (value6 < value7) {
            float amount19 = 0.0F;
            int value8 = value6;
            int value9 = 0;

            while (value8 < value7 && value9 < value5) {
               Element element4 = (Element)element3.a_recovered1.get(value8++);
               if (element4.ge) {
                  element4.e(amount17, Float.POSITIVE_INFINITY);
                  amount19 = Math.max(amount19, element4.iy);
                  value9++;
               }
            }

            int value10 = 0;

            for (int index3 = value6; index3 < value8; index3++) {
               Element element5 = (Element)element3.a_recovered1.get(index3);
               if (element5.ge) {
                  boolean enabled2 = element5.a_recovered2.a_recovered2.a != SizeSpec.Unit.FIXED;
                  element5.c(amount13 + value10 * (amount17 + this.v), amount18, amount17, enabled2 ? amount19 : element5.iy);
                  value10++;
               }
            }

            if (value9 == 0) {
               break;
            }

            amount18 += amount19 + this.to;
            value6 = value8;
         }
      }
   }

   private GridLayout(int value11, float amount20, float amount21, float amount22) {
      this.tr = value11;
      this.si = amount20;
      this.v = amount21;
      this.to = amount22;
   }

   @Override
   public void a(Element element6, float amount23, float amount24, float[] values3) {
      int value12 = this.b(amount23);
      if (this.ea) {
         float amount25 = this.c(amount23, value12);
         values3[0] = Float.isFinite(amount23) ? amount23 : value12 * amount25 + this.v * (value12 - 1);
         values3[1] = this.a(element6, 0.0F, 0.0F, amount25, value12, false);
      } else {
         float amount26 = this.c(amount23, value12);
         float amount27 = 0.0F;
         float amount28 = 0.0F;
         int value13 = 0;
         int value14 = 0;
         int value15 = 0;

         for (int index4 = element6.a_recovered1.size(); value15 < index4; value15++) {
            Element element7 = (Element)element6.a_recovered1.get(value15);
            if (element7.ge) {
               element7.e(amount26, Float.POSITIVE_INFINITY);
               amount28 = Math.max(amount28, element7.iy);
               if (++value13 % value12 == 0) {
                  amount27 += amount28;
                  amount28 = 0.0F;
                  value14++;
               }
            }
         }

         if (value13 % value12 != 0) {
            amount27 += amount28;
            value14++;
         }

         if (value14 > 1) {
            amount27 += this.to * (value14 - 1);
         }

         values3[0] = Float.isFinite(amount23) ? amount23 : value12 * amount26 + this.v * (value12 - 1);
         values3[1] = amount27;
      }
   }

   private float c(float amount29, int value16) {
      return !Float.isFinite(amount29) ? Math.max(this.si, 1.0F) : Math.max(0.0F, (amount29 - this.v * (value16 - 1)) / value16);
   }
}
