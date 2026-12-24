package uwukozhurok.daamky.ui.layout;

public final class AnchorLayout implements Layout {
   public ElementStyle.Alignment a;

   private static float a(ElementStyle.Alignment alignment, float amount) {
      return switch (alignment) {
         case CENTER -> amount * 0.5F;
         case END -> amount;
         default -> 0.0F;
      };
   }

   public AnchorLayout() {
      this(ElementStyle.Alignment.STRETCH);
   }

   @Override
   public void a_method44(Element element, float amount2, float amount3, float amount4, float amount5) {
      int value = 0;

      for (int index = element.a_recovered1.size(); value < index; value++) {
         Element element2 = (Element)element.a_recovered1.get(value);
         if (element2.ge) {
            element2.e(amount4, amount5);
            ElementStyle.Alignment alignment2 = element2.a_recovered2.c_recovered1 != ElementStyle.Alignment.AUTO ? element2.a_recovered2.c_recovered1 : this.a;
            boolean enabled = element2.a_recovered2.c_recovered2.a == SizeSpec.Unit.FILL
               || alignment2 == ElementStyle.Alignment.STRETCH && element2.a_recovered2.c_recovered2.a == SizeSpec.Unit.AUTO;
            boolean enabled2 = element2.a_recovered2.a_recovered2.a == SizeSpec.Unit.FILL
               || alignment2 == ElementStyle.Alignment.STRETCH && element2.a_recovered2.a_recovered2.a == SizeSpec.Unit.AUTO;
            float amount6 = element2.a_recovered2.i(enabled ? amount4 : Math.min(element2.jm, amount4));
            float amount7 = element2.a_recovered2.z(enabled2 ? amount5 : Math.min(element2.iy, amount5));
            float amount8 = amount2 + a(alignment2, amount4 - amount6);
            float amount9 = amount3 + a(alignment2, amount5 - amount7);
            element2.c(amount8, amount9, amount6, amount7);
         }
      }
   }

   @Override
   public void a(Element element3, float amount10, float amount11, float[] values) {
      float amount12 = 0.0F;
      float amount13 = 0.0F;
      int value2 = 0;

      for (int index2 = element3.a_recovered1.size(); value2 < index2; value2++) {
         Element element4 = (Element)element3.a_recovered1.get(value2);
         if (element4.ge) {
            element4.e(amount10, amount11);
            amount12 = Math.max(amount12, element4.a_recovered2.c_recovered2.a == SizeSpec.Unit.FILL ? element4.cz : element4.jm);
            amount13 = Math.max(amount13, element4.a_recovered2.a_recovered2.a == SizeSpec.Unit.FILL ? element4.me : element4.iy);
         }
      }

      values[0] = amount12;
      values[1] = amount13;
   }

   public AnchorLayout(ElementStyle.Alignment alignment3) {
      this.a = alignment3;
   }
}
