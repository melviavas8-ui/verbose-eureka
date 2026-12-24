package uwukozhurok.daamky.ui.layout;

import uwukozhurok.daamky.font.FontAtlas;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.font.GlyphRasterizer;
import uwukozhurok.daamky.font.FontManager;

public final class TextMetrics {
   public static float a(FontStyle fontStyle, String text) {
      FontAtlas fontAtlas = FontManager.b(fontStyle.face());
      float amount = fontStyle.size();
      float amount2 = fontStyle.tracking() * amount;
      if (fontAtlas == null) {
         return text.length() * amount * 0.56000006F;
      }

      float amount3 = 0.0F;
      int value = -1;
      boolean enabled = false;
      int value2 = 0;

      while (value2 < text.length()) {
         int value3 = text.codePointAt(value2);
         value2 += Character.charCount(value3);
         enabled = true;
         GlyphRasterizer.Data2 data2 = fontAtlas.a(value3);
         if (data2 == null) {
            amount3 += (Character.isSpaceChar(value3) ? fontAtlas.nh : 0.6F) * amount + amount2;
            value = -1;
         } else {
            if (value >= 0) {
               amount3 += fontAtlas.a(value, data2.glyphId()) * amount;
            }

            float amount4 = fontStyle.tabular() && value3 >= 48 && value3 <= 57 ? fontAtlas.fp : data2.advance();
            amount3 += amount4 * amount + amount2;
            value = data2.glyphId();
         }
      }

      return amount3 - (enabled ? amount2 : 0.0F);
   }

   public static boolean a_method38(FontStyle fontStyle2) {
      return FontManager.a_method111(fontStyle2.face());
   }

   private TextMetrics() {
   }

   public static float a_method39(FontStyle fontStyle3) {
      FontAtlas fontAtlas2 = FontManager.b(fontStyle3.face());
      return (fontAtlas2 != null ? fontAtlas2.mz : 0.7F) * fontStyle3.size();
   }
}
