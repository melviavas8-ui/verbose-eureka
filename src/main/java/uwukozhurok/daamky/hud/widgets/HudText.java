package uwukozhurok.daamky.hud.widgets;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.animation.ExponentialAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;

final class HudText {
   static final FontStyle dq = FontStyle.a(FontFace.GOLOS_700, 14.0F);
   static final int hn = -1714037788;
   static final int rq = 738197503;
   static final FontStyle ai = FontStyle.a(FontFace.GOLOS_500, 12.5F);
   static final FontStyle w = FontStyle.a(FontFace.GOLOS_500, 11.0F);
   static final FontStyle d = new FontStyle(FontFace.MONO_500, 12.5F, -0.020000001F, true);
   static final int he = -521934609;
   static final int gi = -10133;
   static final FontStyle cd = new FontStyle(FontFace.MONO_500, 11.0F, -0.020000001F, true);
   static final FontStyle am = new FontStyle(FontFace.MONO_700, 11.0F, 0.0F, false);
   static final int pp = -657414;
   static final FontFace[] a = new FontFace[]{FontFace.GOLOS_500, FontFace.GOLOS_700, FontFace.MONO_500, FontFace.MONO_700};
   static final int af = -3550757;

   private HudText() {
   }

   static int g(float amount) {
      amount = Math.max(0.0F, Math.min(1.0F, amount));
      return amount > 0.5F ? ThemeColors.a(bx(), cc(), (amount - 0.5F) * 2.0F) : ThemeColors.a(ba(), bx(), amount * 2.0F);
   }

   static String b(int value) {
      int value2 = (Math.max(0, value) + 19) / 20;
      int value3 = value2 / 3600;
      int value4 = value2 / 60 % 60;
      int value5 = value2 % 60;
      return value3 > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", value3, value4, value5) : String.format(Locale.ROOT, "%d:%02d", value4, value5);
   }

   static String a(int value6) {
      String[] values = new String[]{"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
      return value6 >= 1 && value6 <= 10 ? values[value6 - 1] : Integer.toString(value6);
   }

   static void a(SpringAnimation springAnimation, float amount2) {
      int value7 = Math.max(1, (int)Math.ceil(amount2 * 120.0F));
      float amount3 = amount2 / value7;

      for (int index = 0; index < value7; index++) {
         springAnimation.s(amount3);
      }
   }

   static int bx() {
      return ThemeColors.rn_recovered2;
   }

   static int ba() {
      return ThemeColors.ek;
   }

   static int cc() {
      return ThemeColors.ju;
   }

   static String e(float amount4) {
      float amount5 = Math.round(amount4 * 10.0F) / 10.0F;
      String text2 = amount5 == Math.rint(amount5) ? Integer.toString(Math.round(amount5)) : String.format(Locale.ROOT, "%.1f", amount5);
      return Translations.a() == Translations.Mode.RU ? text2.replace('.', ',') : text2;
   }

   static final class Entry {
      float ec;
      private final List<SpringAnimation> aa;
      private final ExponentialAnimation g = new ExponentialAnimation(120, 0.1F);
      private long u;

      float bg() {
         long timestamp = System.nanoTime();
         float amount6 = this.u == 0L ? 0.0F : Math.min(0.25F, (float)(timestamp - this.u) / 1.0E9F);
         this.u = timestamp;
         this.ec += amount6;

         for (int index2 = this.g.j(amount6); index2 > 0; index2--) {
            float amount7 = this.g.bo();

            for (SpringAnimation springAnimation2 : this.aa) {
               springAnimation2.s(amount7);
            }
         }

         return amount6;
      }

      Entry() {
         this.aa = new ArrayList();
      }

      SpringAnimation a(float amount8, SpringPreset springPreset) {
         SpringAnimation springAnimation3 = SpringAnimation.b(amount8, springPreset);
         this.aa.add(springAnimation3);
         return springAnimation3;
      }

      void br() {
         this.u = 0L;
      }
   }
}
