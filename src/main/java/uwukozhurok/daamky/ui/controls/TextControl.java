package uwukozhurok.daamky.ui.controls;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.TextMetrics;

public class TextControl extends Element {
   private final FontStyle h;
   private int xe;
   private final Supplier<String> l;
   private final int eu;
   private final float km;
   private final float bv;
   private String cachedText;
   private int cachedLimit;
   private final java.util.LinkedHashMap<Float, List<String>> wrapped = new java.util.LinkedHashMap<>();

   private List a(List<String> items, float amount) {
      int value = 0;

      for (String text : items) {
         if (!text.isEmpty()) {
            value++;
         }
      }

      if (value <= this.xe) {
         return items;
      }

      ArrayList items2 = new ArrayList();
      int value2 = 0;

      for (String text2 : items) {
         if (value2 == this.xe) {
            break;
         }

         if (text2.isEmpty()) {
            if (value2 > 0) {
               items2.add(text2);
            }
         } else {
            items2.add(text2);
            value2++;
         }
      }

      while (!items2.isEmpty() && ((String)items2.get(items2.size() - 1)).isEmpty()) {
         items2.remove(items2.size() - 1);
      }

      String text3 = ((String)items2.get(items2.size() - 1)).stripTrailing();

      while (text3.length() > 1 && TextMetrics.a(this.h, text3 + "…") > amount) {
         text3 = text3.substring(0, text3.length() - 1).stripTrailing();
      }

      while (text3.length() > 1 && ",;:—–-".indexOf(text3.charAt(text3.length() - 1)) >= 0) {
         text3 = text3.substring(0, text3.length() - 1).stripTrailing();
      }

      items2.set(items2.size() - 1, text3 + "…");
      return items2;
   }

   private List<String> a(float amount2) {
      String text = this.l.get();
      if (!java.util.Objects.equals(cachedText, text) || cachedLimit != this.xe) {
         cachedText = text;
         cachedLimit = this.xe;
         wrapped.clear();
      }
      List<String> cached = wrapped.get(amount2);
      if (cached != null) return cached;
      ArrayList<String> items3 = new ArrayList<>();
      String[] values = text.split("\n");

      for (int index = 0; index < values.length; index++) {
         if (index > 0) {
            items3.add("");
         }

         String text4 = "";

         for (String text5 : values[index].strip().split(" +")) {
            if (!text5.isEmpty()) {
               String text6 = text4.isEmpty() ? text5 : text4 + " " + text5;
               if (!text4.isEmpty() && TextMetrics.a(this.h, text6) > amount2) {
                  items3.add(text4);
                  text4 = text5;
               } else {
                  text4 = text6;
               }
            }
         }

         if (!text4.isEmpty()) {
            items3.add(text4);
         }
      }

      List<String> result = this.xe > 0 ? this.a(items3, amount2) : items3;
      if (wrapped.size() >= 3) wrapped.remove(wrapped.keySet().iterator().next());
      wrapped.put(amount2, result);
      return result;
   }

   @Override
   public String ci() {
      return (String)this.l.get();
   }

   public TextControl(Supplier<String> supplier, FontStyle fontStyle, int value3) {
      this.l = supplier;
      this.h = fontStyle;
      this.eu = value3;
      this.bv = fontStyle.size() * 1.4499999F;
      this.km = fontStyle.size() * 0.55F;
   }

   @Override
   protected void a(float amount3, float amount4, float[] values2) {
      float amount5 = Float.isInfinite(amount3) ? 520.0F : amount3;
      if (!TextMetrics.a_method38(this.h)) {
         values2[0] = amount5;
         values2[1] = this.bv * 3.0F;
      } else {
         List<String> items4 = this.a(amount5);
         float amount6 = 0.0F;

         for (String text7 : items4) {
            amount6 = Math.max(amount6, TextMetrics.a(this.h, text7));
         }

         values2[0] = Math.min(amount5, amount6);
         values2[1] = this.a(items4);
      }
   }

   public TextControl a(int value4) {
      this.xe = Math.max(0, value4);
      this.io();
      return this;
   }

   @Override
   protected void e(UiContext uiContext) {
      if (TextMetrics.a_method38(this.h)) {
         Canvas canvas2 = uiContext.a;
         float amount7 = uiContext.gr;
         float amount8 = this.bounds.nt;

         for (String text8 : this.a(this.bounds.qu + 0.5F)) {
            if (text8.isEmpty()) {
               amount8 += this.km;
            } else {
               canvas2.a(this.h, text8, this.bounds.tx * amount7, canvas2.a(this.h, (amount8 + this.bv * 0.5F) * amount7), this.eu);
               amount8 += this.bv;
            }
         }
      }
   }

   private float a(List<String> items5) {
      float amount9 = 0.0F;

      for (String text9 : items5) {
         amount9 += text9.isEmpty() ? this.km : this.bv;
      }

      return amount9;
   }
}
