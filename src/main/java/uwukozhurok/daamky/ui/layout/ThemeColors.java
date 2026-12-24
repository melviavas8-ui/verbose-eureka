package uwukozhurok.daamky.ui.layout;

import uwukozhurok.daamky.core.ClientSettings;

public final class ThemeColors {
   public static final int sx = -16316405;
   public static int ru = -1206247896;
   public static int pg = -619901164;
   public static int et = 352321535;
   public static final int pm = -788999;
   public static int ua = -1460406791;
   public static int na = 1811150329;
   public static final int gc = 1123284473;
   public static final int ko = 0xFF6991FF;
   public static int uy = -16379366;
   public static int nh = 0xFF6991FF;
   public static int ws = 0xFF96B2FF;
   public static int jh = 0xFF4979EB;
   public static int cf = 0x736991FF;
   public static int z = 0xFF385CB8;
   public static final int rt = -3550237;
   public static int ei = -11870592;
   public static int jk = -14249;
   public static int kn = -41876;
   public static int ju = -10754917;
   public static final float cs = 4.0F;
   public static int yp;
   public static final float rn_recovered1 = 14.0F;
   private static final float os = 0.35F;
   public static int rn_recovered2 = -14249;
   private static boolean fa;
   private static long eo;
   public static final float kc = 10.0F;
   public static int ek = -38022;
   public static final float t = 6.0F;
   public static int db = 0;
   public static final float ug = 24.0F;
   private static int us = 0xFF6991FF;
   private static int xt = 0xFF6991FF;
   public static final float ir = 28.0F;
   public static int yh = -4944641;
   public static final float mr = 20.0F;
   public static float qx = 6.0F;
   public static float mb = 1.0F;
   public static int ye = -1944972003;
   private static int wm = -1944972003;
   private static int ur = 0xFF6991FF;

   public static int w(int value) {
      return value << 24 | nh & 16777215;
   }

   public static void i(int value2) {
      wm = value2;
      ye = fa ? value2 & 16777215 | -201326592 : value2;
   }

   public static int a(int value3, int value4, float amount) {
      amount = Math.max(0.0F, Math.min(1.0F, amount));
      int value5 = value3 >>> 24;
      int value6 = value3 >> 16 & 0xFF;
      int value7 = value3 >> 8 & 0xFF;
      int value8 = value3 & 0xFF;
      int value9 = value4 >>> 24;
      int value10 = value4 >> 16 & 0xFF;
      int value11 = value4 >> 8 & 0xFF;
      int value12 = value4 & 0xFF;
      return Math.round(value5 + (value9 - value5) * amount) << 24
         | Math.round(value6 + (value10 - value6) * amount) << 16
         | Math.round(value7 + (value11 - value7) * amount) << 8
         | Math.round(value8 + (value12 - value8) * amount);
   }

   private static void g(int value13) {
      nh = value13;
      ws = a(value13, -1, 0.3F);
      float[] values = a(value13);
      jh = a(values[0], Math.min(1.0F, values[1] + 0.12999998F), Math.max(0.0F, values[2] - 0.08F));
      cf = Math.round(Math.min(255.0F, 115.0F * mb)) << 24 | value13 & 16777215;
      z = a((values[0] + 0.059999995F) % 1.0F, Math.min(1.0F, values[1] + 0.18F), Math.max(0.0F, values[2] - 0.12F));
      float amount2 = Math.max(0.0F, Math.min(1.0F, (f(value13) - 0.38000003F) / 0.25999996F));
      amount2 = amount2 * amount2 * (3.0F - 2.0F * amount2);
      uy = a(-1, a(-16447734, value13, 0.08F), amount2);
   }

   public static int a(float amount3, float amount4, float amount5) {
      amount3 = (amount3 % 1.0F + 1.0F) % 1.0F * 6.0F;
      int value14 = (int)Math.floor(amount3);
      float amount6 = amount3 - value14;
      float amount7 = amount5 * (1.0F - amount4);
      float amount8 = amount5 * (1.0F - amount4 * amount6);
      float amount9 = amount5 * (1.0F - amount4 * (1.0F - amount6));
      float amount10;
      float amount11;
      float amount12;
      switch (value14 % 6) {
         case 0:
            amount10 = amount5;
            amount11 = amount9;
            amount12 = amount7;
            break;
         case 1:
            amount10 = amount8;
            amount11 = amount5;
            amount12 = amount7;
            break;
         case 2:
            amount10 = amount7;
            amount11 = amount5;
            amount12 = amount9;
            break;
         case 3:
            amount10 = amount7;
            amount11 = amount8;
            amount12 = amount5;
            break;
         case 4:
            amount10 = amount9;
            amount11 = amount7;
            amount12 = amount5;
            break;
         default:
            amount10 = amount5;
            amount11 = amount7;
            amount12 = amount8;
      }

      return 0xFF000000 | Math.round(amount10 * 255.0F) << 16 | Math.round(amount11 * 255.0F) << 8 | Math.round(amount12 * 255.0F);
   }

   public static int c(int value15) {
      return value15 << 24 | jh & 16777215;
   }

   public static void b(int value16, boolean enabled) {
      int value17 = 0xFF000000 | value16;
      if (value17 != xt || enabled) {
         us = enabled ? value17 : nh;
         xt = value17;
         eo = System.nanoTime();
         if (enabled) {
            ur = value17;
            g(value17);
         }
      }
   }

   public static int j(int value18) {
      return value18 << 24 | ws & 16777215;
   }

   private ThemeColors() {
   }

   private static float h(int value19) {
      float amount13 = value19 / 255.0F;
      return amount13 <= 0.04045F ? amount13 / 12.920001F : (float)Math.pow((amount13 + 0.054999996F) / 1.0549998F, 2.400000095367432);
   }

   public static void z() {
      float amount14 = (float)(System.nanoTime() - eo) / 1.0E9F / 0.35F;
      if (amount14 >= 1.0F) {
         ur = xt;
      } else {
         float amount15 = amount14 * amount14 * (3.0F - 2.0F * amount14);
         ur = a(us, xt, amount15);
      }

      int value20 = ur;
      if (yp != 0) {
         double amount16 = System.nanoTime() / 1.0E9 / Math.max(0.5F, qx) % 1.0;
         if (yp == 1) {
            value20 = a(ur, yh, 0.5F - 0.5F * (float)Math.cos(amount16 * 3.1415926535897936 * 2.0));
         } else {
            float[] values2 = a(ur);
            value20 = a((float)((values2[0] + amount16) % 1.0), Math.max(0.45F, values2[1]), Math.max(0.85F, values2[2]));
         }
      }

      if (value20 != nh) {
         g(value20);
      }
   }

   public static float f(int value21) {
      return 0.21260001F * h(value21 >> 16 & 0xFF) + 0.71520007F * h(value21 >> 8 & 0xFF) + 0.07220001F * h(value21 & 0xFF);
   }

   public static void a(boolean enabled2, ClientSettings.Mode mode) {
      fa = enabled2;
      ru = enabled2 ? -182837720 : -1206247896;
      pg = enabled2 ? -99807468 : -619901164;
      et = enabled2 ? -1929379841 : 352321535;
      ua = enabled2 ? -336333319 : -1460406791;
      na = enabled2 ? -940313095 : 1811150329;

      int[] values3 = switch (mode) {
         case NORMAL -> new int[]{-11870592, -14249, -41876};
         case PROTAN -> new int[]{-11556609, -7573, -26066};
         case DEUTAN -> new int[]{-11556609, -7573, -38339};
         case TRITAN -> new int[]{-12590896, -24629, -46518};
      };
      ei = values3[0];
      jk = values3[1];
      kn = values3[2];

      int[] values4 = switch (mode) {
         case NORMAL -> new int[]{-10754917, -14249, -38022};
         case PROTAN -> new int[]{-10833665, -6528, -24512};
         case DEUTAN -> new int[]{-10833665, -6528, -35771};
         case TRITAN -> new int[]{-11869228, -22320, -44462};
      };
      ju = values4[0];
      rn_recovered2 = values4[1];
      ek = values4[2];
      db = enabled2 ? -420219399 : 0;
      i(wm);
   }

   public static float[] a(int value22) {
      float amount17 = (value22 >> 16 & 0xFF) / 255.0F;
      float amount18 = (value22 >> 8 & 0xFF) / 255.0F;
      float amount19 = (value22 & 0xFF) / 255.0F;
      float amount20 = Math.max(amount17, Math.max(amount18, amount19));
      float amount21 = Math.min(amount17, Math.min(amount18, amount19));
      float amount22 = amount20 - amount21;
      float amount23 = 0.0F;
      if (amount22 > 1.0E-6F) {
         if (amount20 == amount17) {
            amount23 = (amount18 - amount19) / amount22 % 6.0F;
         } else if (amount20 == amount18) {
            amount23 = (amount19 - amount17) / amount22 + 2.0F;
         } else {
            amount23 = (amount17 - amount18) / amount22 + 4.0F;
         }

         amount23 /= 6.0F;
         if (amount23 < 0.0F) {
            amount23++;
         }
      }

      return new float[]{amount23, amount20 <= 0.0F ? 0.0F : amount22 / amount20, amount20};
   }
}
