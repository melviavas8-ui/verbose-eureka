package ru.morevisuals.menu;


import java.util.ArrayList;
import java.util.List;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.icons.Icon;
import ru.morevisuals.text.Translations;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.render.canvas.GlassStyle;
import ru.morevisuals.ui.layout.ThemeColors;

final class MenuDrawing {


   static String a_method149(Canvas canvas3, FontStyle fontStyle, String text3, float amount8) {
      if (canvas3.b(fontStyle, text3) <= amount8) {
         return text3;
      }

      String text4 = "…";
      int value2 = text3.length();

      while (value2 > 1 && canvas3.b(fontStyle, text3.substring(0, value2) + text4) > amount8) {
         value2--;
      }

      return text3.substring(0, value2) + text4;
   }

   static void a(Canvas canvas4, ServerListModel serverListModel, String text5, float amount9, float amount10, float amount11, boolean enabled2, String text6, float amount12, float amount13, Runnable runnable) {
      float amount14 = 18.0F * amount11;
      float amount15 = 28.0F * amount11;
      float amount16 = Math.min(amount12 - amount14 - 10.0F * amount11, canvas4.b(MenuTypography.be, text6));
      serverListModel.a(text5, amount9, amount10, amount14 + 10.0F * amount11 + amount16, amount15, runnable);
      float amount17 = amount10 + amount15 / 2.0F;
      float amount18 = serverListModel.a_method146(text5);
      if (enabled2) {
         canvas4.a(amount9, amount17 - amount14 / 2.0F, amount14, amount14, 5.0F * amount11, Canvas.a(ThemeColors.nh, amount13), Canvas.a(-10694673, amount13), 30, false);
      } else {
         canvas4.a(
            amount9, amount17 - amount14 / 2.0F, amount14, amount14, 5.0F * amount11, Canvas.a(620756991 + ((int)(amount18 * 20.0F) << 24), amount13), Canvas.a(419430399, amount13), 40, false
         );
      }

      if (enabled2) {
         canvas4.a(Icon.CHECK, amount9 + 2.0F * amount11, amount17 - amount14 / 2.0F + 2.0F * amount11, amount14 - 4.0F * amount11, Canvas.a(ThemeColors.uy, amount13));
      }

      canvas4.a(MenuTypography.be, text6, amount9 + amount14 + 10.0F * amount11, canvas4.a(MenuTypography.be, amount17), Canvas.a(-790830100, amount13));
   }

   static int f(int value3, int value4) {
      return value4 << 24 | value3 & 16777215;
   }

   static void a(Canvas canvas5, float amount19, float amount20, float amount21, float amount22, int value5, float amount23) {
      for (int index = 0; index < 8; index++) {
         double amount24 = index * 3.1415926535897936 / 4.0;
         float amount25 = (float)((index / 8.0 + amount22 * 1.25) % 1.0);
         canvas5.a(
            amount19 + amount21 * (float)Math.cos(amount24),
            amount20 + amount21 * (float)Math.sin(amount24),
            amount21 * 0.21999998F,
            Canvas.a(value5, amount23 * (0.25F + 0.75F * amount25)),
            Canvas.a(value5, amount23 * (0.25F + 0.75F * amount25)),
            0
         );
      }
   }

   static int d(int value6, int value7, float amount26) {
      amount26 = Math.max(0.0F, Math.min(1.0F, amount26));
      int value8 = value6 >>> 24;
      int value9 = value6 >> 16 & 0xFF;
      int value10 = value6 >> 8 & 0xFF;
      int value11 = value6 & 0xFF;
      int value12 = value7 >>> 24;
      int value13 = value7 >> 16 & 0xFF;
      int value14 = value7 >> 8 & 0xFF;
      int value15 = value7 & 0xFF;
      return Math.round(value8 + (value12 - value8) * amount26) << 24
         | Math.round(value9 + (value13 - value9) * amount26) << 16
         | Math.round(value10 + (value14 - value10) * amount26) << 8
         | Math.round(value11 + (value15 - value11) * amount26);
   }

   private MenuDrawing() {
   }

   static void a(
      Canvas canvas6,
      ServerListModel serverListModel2,
      String text7,
      float amount27,
      float amount28,
      float amount29,
      float amount30,
      float amount31,
      String text8,
      FontStyle fontStyle2,
      boolean enabled3,
      int value16,
      float amount32,
      Runnable runnable2
   ) {
      if (enabled3) {
         serverListModel2.a(text7, amount27, amount28, amount29, amount30, runnable2);
      }

      float amount33 = enabled3 ? serverListModel2.a_method146(text7) : 0.0F;
      float amount34 = enabled3 ? serverListModel2.b_method147(text7) : 0.0F;
      float amount35 = 1.0F - 0.03F * amount34;
      int value17 = enabled3 ? b(value16, 0.12F * amount33) : 872415231;
      int value18 = enabled3 ? b(value16, -0.059999995F + 0.12F * amount33) : 654311423;
      canvas6.a_method108().getMatrices().pushMatrix();

      try {
         canvas6.a_method108().getMatrices().translate(amount27 + amount29 / 2.0F, amount28 + amount30 / 2.0F);
         canvas6.a_method108().getMatrices().scale(amount35, amount35);
         canvas6.a(-amount29 / 2.0F, -amount30 / 2.0F, amount29, amount30, amount31, Canvas.a(value17, amount32), Canvas.a(value18, amount32), enabled3 ? Math.round(40.0F * amount32) : 0, false);
         float amount36 = canvas6.b(fontStyle2, text8);
         canvas6.a(fontStyle2, text8, -amount36 / 2.0F, canvas6.a(fontStyle2, 0.0F), Canvas.a(enabled3 ? ThemeColors.uy : -1716010546, amount32));
      } finally {
         canvas6.a_method108().getMatrices().popMatrix();
      }
   }

   static void a(Canvas canvas7, ServerListModel serverListModel3, String text9, float amount37, float amount38, float amount39, Icon icon, float amount40, float amount41, Runnable runnable3) {
      serverListModel3.a(text9, amount37, amount38, amount39, amount39, runnable3);
      float amount42 = serverListModel3.a_method146(text9);
      if (amount42 > 0.01F) {
         canvas7.a(amount37, amount38, amount39, amount39, amount39 / 2.0F, Canvas.a(536870911, amount42 * amount41), Canvas.a(352321535, amount42 * amount41), 0, false);
      }

      canvas7.a(icon, amount37 + (amount39 - amount40) / 2.0F, amount38 + (amount39 - amount40) / 2.0F, amount40, Canvas.a(d(-1716010546, -788999, amount42), amount41));
   }

   static void b(Canvas canvas8, ServerListModel serverListModel4, String text10, float amount43, float amount44, float amount45, Icon icon2, float amount46, float amount47, Runnable runnable4) {
      a(canvas8, serverListModel4, text10, amount43, amount44, amount45, amount45, amount45 / 2.0F, amount47, runnable4);
      float amount48 = serverListModel4.a_method146(text10);
      canvas8.a(icon2, amount43 + (amount45 - amount46) / 2.0F, amount44 + (amount45 - amount46) / 2.0F, amount46, Canvas.a(d(-790830100, -788999, amount48), amount47));
   }

   static void a(Canvas canvas9, ServerListModel serverListModel5, String text11, float amount49, float amount50, float amount51, float amount52, float amount53, float amount54, Runnable runnable5) {
      serverListModel5.a(text11, amount49, amount50, amount51, amount52, runnable5);
      float amount55 = serverListModel5.a_method146(text11);
      float amount56 = serverListModel5.b_method147(text11);
      float amount57 = 1.0F - 0.03F * amount56;
      canvas9.a_method108().getMatrices().pushMatrix();

      try {
         canvas9.a_method108().getMatrices().translate(amount49 + amount51 / 2.0F, amount50 + amount52 / 2.0F);
         canvas9.a_method108().getMatrices().scale(amount57, amount57);
         canvas9.a(-amount51 / 2.0F, -amount52 / 2.0F, amount51, amount52, amount53, GlassStyle.b, amount54);
         if (amount55 > 0.01F) {
            canvas9.a(-amount51 / 2.0F, -amount52 / 2.0F, amount51, amount52, amount53, Canvas.a(520093695, amount55 * amount54), Canvas.a(184549375, amount55 * amount54), 0, false);
         }
      } finally {
         canvas9.a_method108().getMatrices().popMatrix();
      }
   }

   static List<String> a_method150(Canvas canvas10, FontStyle fontStyle3, String text12, float amount58) {
      ArrayList items = new ArrayList();
      StringBuilder stringBuilder = new StringBuilder();

      for (String text13 : text12.split(" ")) {
         String text14 = stringBuilder.length() == 0 ? text13 : stringBuilder + " " + text13;
         if (stringBuilder.length() > 0 && canvas10.b(fontStyle3, text14) > amount58) {
            items.add(stringBuilder.toString());
            stringBuilder.setLength(0);
            stringBuilder.append(text13);
         } else {
            stringBuilder.setLength(0);
            stringBuilder.append(text14);
         }
      }

      if (stringBuilder.length() > 0) {
         items.add(stringBuilder.toString());
      }

      return items;
   }

   private static int r(int value19) {
      return Math.max(0, Math.min(255, value19));
   }

   static float a(Canvas canvas11, FontStyle fontStyle4, String text15, float amount59, float amount60, float amount61, float amount62, int value20) {
      float amount63 = amount60;

      for (String text16 : a_method150(canvas11, fontStyle4, text15, amount61)) {
         canvas11.a(fontStyle4, text16, amount59, canvas11.a(fontStyle4, amount63 + amount62 / 2.0F), value20);
         amount63 += amount62;
      }

      return amount63;
   }



   static void a(
      Canvas canvas13,
      ServerListModel serverListModel6,
      String text18,
      float amount65,
      float amount66,
      float amount67,
      float amount68,
      float amount69,
      String text19,
      FontStyle fontStyle5,
      int value21,
      float amount70,
      Runnable runnable6
   ) {
      a(canvas13, serverListModel6, text18, amount65, amount66, amount67, amount68, amount69, amount70, runnable6);
      float amount71 = canvas13.b(fontStyle5, text19);
      canvas13.a(fontStyle5, text19, amount65 + (amount67 - amount71) / 2.0F, canvas13.a(fontStyle5, amount66 + amount68 / 2.0F), Canvas.a(value21, amount70));
   }

   static int b(int value22, float amount72) {
      int value23 = value22 >>> 24;
      int value24 = value22 >> 16 & 0xFF;
      int value25 = value22 >> 8 & 0xFF;
      int value26 = value22 & 0xFF;
      if (amount72 >= 0.0F) {
         value24 += Math.round((255 - value24) * amount72);
         value25 += Math.round((255 - value25) * amount72);
         value26 += Math.round((255 - value26) * amount72);
      } else {
         value24 = Math.round(value24 * (1.0F + amount72));
         value25 = Math.round(value25 * (1.0F + amount72));
         value26 = Math.round(value26 * (1.0F + amount72));
      }

      return value23 << 24 | r(value24) << 16 | r(value25) << 8 | r(value26);
   }
}
