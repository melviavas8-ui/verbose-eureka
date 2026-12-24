package uwukozhurok.daamky.text;

import java.util.Locale;

public final class NumberFormats {
   public static final char b = ' ';
   public static final char a = ' ';

   public static String a(double amount, int value) {
      String text2 = String.format(Locale.ROOT, "%." + value + "f", Math.abs(amount)).replace('.', ',');
      boolean enabled = amount < 0.0 && Double.parseDouble(text2.replace(',', '.')) != 0.0;
      return (enabled ? "−" : "") + text2;
   }

   public static String a(double amount2, int value2, String text3) {
      return a(amount2, value2) + " " + text3;
   }

   private NumberFormats() {
   }

   public static String b(long time, String text4, String text5, String text6) {
      long time2 = Math.abs(time);
      long time3 = time2 % 10L;
      long time4 = time2 % 100L;
      if (time3 == 1L && time4 != 11L) {
         return text4;
      } else {
         return time3 < 2L || time3 > 4L || time4 >= 12L && time4 <= 14L ? text6 : text5;
      }
   }

   public static String a(long time5, String text7, String text8, String text9) {
      return c(time5) + " " + b(time5, text7, text8, text9);
   }

   public static String c(long time6) {
      String text10 = Long.toString(Math.abs(time6));
      if (text10.length() <= 3) {
         return (time6 < 0L ? "−" : "") + text10;
      }

      StringBuilder stringBuilder = new StringBuilder();
      int value3 = text10.length() % 3;
      if (value3 > 0) {
         stringBuilder.append(text10, 0, value3);
      }

      for (int index = value3; index < text10.length(); index += 3) {
         if (stringBuilder.length() > 0) {
            stringBuilder.append(' ');
         }

         stringBuilder.append(text10, index, index + 3);
      }

      return (time6 < 0L ? "−" : "") + stringBuilder;
   }
}
