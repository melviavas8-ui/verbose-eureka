package uwukozhurok.daamky.commands;

import java.util.Arrays;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

public final class KeyboardTransliteration {
   private static final int kj = 12;
   private static final int fo = 16;
   private static final String bn = "qwertyuiop[]asdfghjkl;'zxcvbnm,.`";
   private static final int kw = 1;
   private static final int ox = 22;
   private static final int nu = 16;
   private static final int mh = 2;
   private static final String ai = "йцукенгшщзхъфывапролджэячсмитьбюё";
   private static final String[][] a = new String[][]{
      {"shch", "щ"},
      {"sch", "щ"},
      {"zh", "ж"},
      {"kh", "х"},
      {"ts", "ц"},
      {"ch", "ч"},
      {"sh", "ш"},
      {"yo", "е"},
      {"jo", "е"},
      {"yu", "ю"},
      {"ju", "ю"},
      {"ya", "я"},
      {"ja", "я"},
      {"ye", "е"},
      {"je", "е"},
      {"a", "а"},
      {"b", "б"},
      {"v", "в"},
      {"w", "в"},
      {"g", "г"},
      {"d", "д"},
      {"e", "е"},
      {"z", "з"},
      {"i", "и"},
      {"j", "й"},
      {"k", "к"},
      {"l", "л"},
      {"m", "м"},
      {"n", "н"},
      {"o", "о"},
      {"p", "п"},
      {"r", "р"},
      {"s", "с"},
      {"t", "т"},
      {"u", "у"},
      {"f", "ф"},
      {"h", "х"},
      {"c", "ц"},
      {"y", "ы"},
      {"x", "кс"},
      {"q", "к"},
      {"'", "ь"}
   };
   private static final int lz = 24;

   private static boolean b(String text, int value) {
      return value == 0 || !Character.isLetterOrDigit(text.charAt(value - 1));
   }

   public static @Nullable String x(String text2) {
      String text3 = text2.toLowerCase(Locale.ROOT);
      boolean enabled = false;

      for (int index = 0; index < text3.length(); index++) {
         if (text3.charAt(index) >= 'a' && text3.charAt(index) <= 'z') {
            enabled = true;
         }
      }

      if (!enabled) {
         return null;
      }

      StringBuilder stringBuilder = new StringBuilder(text3.length());
      int value2 = 0;

      label53:
      while (value2 < text3.length()) {
         for (String[] values : a) {
            if (text3.startsWith(values[0], value2)) {
               if (values[0].equals("y") && (value2 + 1 >= text3.length() || !Character.isLetter(text3.charAt(value2 + 1))) && value2 > 0) {
                  stringBuilder.append('й');
               } else {
                  stringBuilder.append(values[1]);
               }

               value2 += values[0].length();
               continue label53;
            }
         }

         stringBuilder.append(text3.charAt(value2++));
      }

      return stringBuilder.toString();
   }

   public static @Nullable String af(String text4) {
      String text5 = text4.toLowerCase(Locale.ROOT);
      StringBuilder stringBuilder2 = new StringBuilder(text5.length());
      boolean enabled2 = false;

      for (int index2 = 0; index2 < text5.length(); index2++) {
         char result = text5.charAt(index2);
         int value3 = "qwertyuiop[]asdfghjkl;'zxcvbnm,.`".indexOf(result);
         int value4 = "йцукенгшщзхъфывапролджэячсмитьбюё".indexOf(result);
         char result2 = value3 >= 0 ? "йцукенгшщзхъфывапролджэячсмитьбюё".charAt(value3) : (value4 >= 0 ? "qwertyuiop[]asdfghjkl;'zxcvbnm,.`".charAt(value4) : result);
         if (result2 != result) {
            enabled2 = true;
         }

         stringBuilder2.append(result2);
      }

      return enabled2 ? stringBuilder2.toString() : null;
   }

   public static String d(String text6) {
      StringBuilder stringBuilder3 = new StringBuilder(text6.length());
      boolean enabled3 = false;

      for (int index3 = 0; index3 < text6.length(); index3++) {
         char result3 = Character.toLowerCase(text6.charAt(index3));
         if (result3 == 1105) {
            result3 = 1077;
         }

         if (Character.isWhitespace(result3)) {
            if (!enabled3 && stringBuilder3.length() > 0) {
               stringBuilder3.append(' ');
            }

            enabled3 = true;
         } else {
            enabled3 = false;
            stringBuilder3.append(result3);
         }
      }

      int value5 = stringBuilder3.length();
      if (value5 > 0 && stringBuilder3.charAt(value5 - 1) == ' ') {
         stringBuilder3.setLength(value5 - 1);
      }

      return stringBuilder3.toString();
   }

   private KeyboardTransliteration() {
   }

   public static int a(String text7, String text8, boolean @Nullable [] values2) {
      String text9 = text7.replace(" ", "");
      int value6 = text9.length();
      int value7 = text8.length();
      if (value6 == 0) {
         return 0;
      }

      if (value6 > value7) {
         return -1;
      }

      int[][] values3 = new int[value6][value7];
      int[][] values4 = new int[value6][value7];
      int value8 = -536870912;

      for (int index4 = 0; index4 < value7; index4++) {
         if (text8.charAt(index4) != text9.charAt(0)) {
            values3[0][index4] = -536870912;
         } else {
            int value9 = 16 - Math.min(12, index4 * 1);
            if (b(text8, index4)) {
               value9 += 24;
            }

            if (index4 == 0) {
               value9 += 16;
            }

            values3[0][index4] = value9;
            values4[0][index4] = -1;
         }
      }

      for (int index5 = 1; index5 < value6; index5++) {
         int value10 = -536870912;
         int value11 = -1;
         char result4 = text9.charAt(index5);

         for (int index6 = 0; index6 < value7; index6++) {
            if (index6 >= 2) {
               int value12 = index6 - 2;
               int value13 = values3[index5 - 1][value12] == -536870912 ? -536870912 : values3[index5 - 1][value12] - 2;
               value10 = value10 == -536870912 ? value13 : Math.max(value10 - 2, value13);
               if (value10 == value13 && value13 != -536870912) {
                  value11 = value12;
               }
            }

            if (text8.charAt(index6) != result4) {
               values3[index5][index6] = -536870912;
            } else {
               int value14 = 16 + (b(text8, index6) ? 24 : 0);
               int value15 = index6 >= 1 && values3[index5 - 1][index6 - 1] != -536870912 ? values3[index5 - 1][index6 - 1] + 22 : -536870912;
               if (value15 == -536870912 || value10 != -536870912 && value15 < value10) {
                  if (value10 != -536870912) {
                     values3[index5][index6] = value10 + value14;
                     values4[index5][index6] = value11;
                  } else {
                     values3[index5][index6] = -536870912;
                  }
               } else {
                  values3[index5][index6] = value15 + value14;
                  values4[index5][index6] = index6 - 1;
               }
            }
         }
      }

      int value16 = -536870912;
      int value17 = -1;

      for (int index7 = 0; index7 < value7; index7++) {
         if (values3[value6 - 1][index7] > value16) {
            value16 = values3[value6 - 1][index7];
            value17 = index7;
         }
      }

      if (value17 >= 0 && value16 != -536870912) {
         if (values2 != null) {
            Arrays.fill(values2, false);
            int value18 = value6 - 1;

            for (int index8 = value17; value18 >= 0 && index8 >= 0; value18--) {
               if (index8 < values2.length) {
                  values2[index8] = true;
               }

               index8 = values4[value18][index8];
            }
         }

         return Math.max(1, value16);
      } else {
         return -1;
      }
   }
}
