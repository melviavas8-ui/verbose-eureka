package uwukozhurok.daamky.icons;

import java.util.ArrayList;
import java.util.List;

public enum Icon {
      HOME,
      GLOBE,
      DROP,
      GEAR,
      GRID,
      DOTS,
      POWER,
      PLAY,
      CHEVRON_DOWN,
      CHEVRON_RIGHT,
      CLOSE,
      PLUS,
      CHECK,
      USER,
      LOGIN,
      EXTERNAL,
      PHONE,
      COPY,
      WARNING,
      SERVER,
      IMAGE,
      ARROW_RIGHT,
      BARS,
      SWORD,
      WINDOW,
      HAT,
      MONITOR,
      MOVE,
      SPARK,
      SEARCH,
      SUN,
      MOON,
      EYE,
      EYE_OFF,
      FILM,
      SPEAKER,
      BROADCAST,
      PIN,
      BELL,
      TIMER,
      PENCIL,
      MINUS,
      KEYBOARD,
      NOTE,
      CROSSHAIR,
      STOP,
      CAMERA;

   private static final float eb = 1.0F;

   private static boolean b(float amount, float amount2, float amount3) {
      float amount4 = ((amount3 - amount2) % 360.0F + 360.0F) % 360.0F;
      float amount5 = ((amount - amount2) % 360.0F + 360.0F) % 360.0F;
      return amount5 <= amount4;
   }

   private static void a(Icon.Entry entry, float amount6, float amount7, float amount8, float amount9, float amount10, float amount11) {
      float amount12 = amount9 - amount6;
      float amount13 = amount10 - amount7;
      float amount14 = (float)Math.sqrt(amount12 * amount12 + amount13 * amount13);
      float amount15 = (amount8 * amount8 - amount11 * amount11 + amount14 * amount14) / (2.0F * amount14);
      float amount16 = (float)Math.sqrt(Math.max(0.0F, amount8 * amount8 - amount15 * amount15));
      float amount17 = amount6 + amount12 * amount15 / amount14;
      float amount18 = amount7 + amount13 * amount15 / amount14;
      float amount19 = amount17 - amount13 * amount16 / amount14;
      float amount20 = amount18 + amount12 * amount16 / amount14;
      float amount21 = amount17 + amount13 * amount16 / amount14;
      float amount22 = amount18 - amount12 * amount16 / amount14;
      float amount23 = e(amount19 - amount6, amount20 - amount7);
      float amount24 = e(amount21 - amount6, amount22 - amount7);
      float amount25 = e(amount19 - amount9, amount20 - amount10);
      float amount26 = e(amount21 - amount9, amount22 - amount10);
      float amount27 = e(amount12, amount13);
      float amount28 = amount23;
      float amount29 = amount24;
      if (b(amount27, amount28, amount29)) {
         float amount30 = amount28;
         amount28 = amount29;
         amount29 = amount30;
      }

      while (amount29 < amount28) {
         amount29 += 360.0F;
      }

      entry.b_method42(amount6, amount7, amount8, amount28, amount29);
      float amount31 = e(amount6 - amount9, amount7 - amount10);
      float amount32 = amount25;
      float amount33 = amount26;
      if (!b(amount31, amount32, amount33)) {
         float amount34 = amount32;
         amount32 = amount33;
         amount33 = amount34;
      }

      while (amount33 < amount32) {
         amount33 += 360.0F;
      }

      entry.b_method42(amount9, amount10, amount11, amount32, amount33);
   }

   private static void a(List items, float amount35, float amount36) {
      double amount37 = Math.toRadians(amount36 - 90.0F);
      items.add(12.0F + amount35 * (float)Math.cos(amount37));
      items.add(12.0F + amount35 * (float)Math.sin(amount37));
   }

   static float a(float amount38, float amount39, float amount40, float amount41, float amount42, float amount43) {
      float amount44 = amount42 - amount40;
      float amount45 = amount43 - amount41;
      float amount46 = ((amount38 - amount40) * amount44 + (amount39 - amount41) * amount45) / Math.max(1.0E-6F, amount44 * amount44 + amount45 * amount45);
      amount46 = Math.max(0.0F, Math.min(1.0F, amount46));
      return j(amount38 - amount40 - amount46 * amount44, amount39 - amount41 - amount46 * amount45);
   }

   private static float e(float amount47, float amount48) {
      float amount49 = (float)Math.toDegrees(Math.atan2(amount48, amount47));
      return amount49 < 0.0F ? amount49 + 360.0F : amount49;
   }

   private static void a(Icon.Entry entry2) {
      entry2.a(false, 2.2F, 12.0F, 5.0F, 8.4F, 8.6F, 6.2000003F, 12.0F, 5.6F, 15.400001F, 6.2000003F, 19.0F, 8.4F, 21.799997F, 12.0F);
      entry2.a(false, 2.2F, 12.0F, 5.0F, 15.599999F, 8.6F, 17.800001F, 12.0F, 18.399998F, 15.400001F, 17.800001F, 19.0F, 15.599999F, 21.799997F, 12.0F);
   }

   static float j(float amount50, float amount51) {
      return (float)Math.sqrt(amount50 * amount50 + amount51 * amount51);
   }

   List a_method252() {
      Icon.Entry entry3 = new Icon.Entry();
      switch (this) {
         case HOME:
            entry3.a(false, 2.5F, 11.0F, 12.0F, 3.2F, 21.5F, 11.0F);
            entry3.a(false, 5.0F, 9.400001F, 5.0F, 20.5F, 19.0F, 20.5F, 19.0F, 9.400001F);
            entry3.a(false, 9.800001F, 20.5F, 9.800001F, 14.200001F, 14.200001F, 14.200001F, 14.200001F, 20.5F);
            break;
         case GLOBE:
            entry3.b(12.0F, 12.0F, 9.5F);
            entry3.a(2.5F, 12.0F, 21.5F, 12.0F);
            float amount52 = (float)Math.sqrt(105.75);
            float amount53 = (float)Math.toDegrees(Math.atan2(9.5, amount52));
            entry3.b_method42(12.0F + amount52, 12.0F, 14.0F, 180.0F - amount53, 180.0F + amount53);
            entry3.b_method42(12.0F - amount52, 12.0F, 14.0F, -amount53, amount53);
            break;
         case DROP:
            float amount54 = 12.0F;
            float amount55 = 14.800001F;
            float amount56 = 6.6F;
            float amount57 = 2.6F;
            float amount58 = amount55 - amount57;
            float amount59 = (float)Math.toDegrees(Math.asin(amount56 / amount58));
            float amount60 = -90.0F + (90.0F - amount59);
            float amount61 = -90.0F - (90.0F - amount59) + 360.0F;
            entry3.b_method42(amount54, amount55, amount56, amount60, amount61);
            float amount62 = amount54 + amount56 * (float)Math.cos(Math.toRadians(amount60));
            float amount63 = amount55 + amount56 * (float)Math.sin(Math.toRadians(amount60));
            float amount64 = amount54 + amount56 * (float)Math.cos(Math.toRadians(amount61));
            float amount65 = amount55 + amount56 * (float)Math.sin(Math.toRadians(amount61));
            entry3.a(amount54, amount57, amount62, amount63);
            entry3.a(amount54, amount57, amount64, amount65);
            break;
         case GEAR:
            ArrayList items2 = new ArrayList();

            for (int index = 0; index < 8; index++) {
               float amount66 = index * 45.0F;
               a(items2, 7.3999996F, amount66 - 15.0F);
               a(items2, 10.200001F, amount66 - 8.0F);
               a(items2, 10.200001F, amount66 + 8.0F);
               a(items2, 7.3999996F, amount66 + 15.0F);
            }

            float[] values = new float[items2.size()];

            for (int index2 = 0; index2 < values.length; index2++) {
               values[index2] = (Float)items2.get(index2);
            }

            entry3.a(true, values);
            entry3.b(12.0F, 12.0F, 3.2F);
            break;
         case GRID:
            entry3.a_method41(3.5F, 3.5F, 7.0F, 7.0F, 1.6F);
            entry3.a_method41(13.5F, 3.5F, 7.0F, 7.0F, 1.6F);
            entry3.a_method41(3.5F, 13.5F, 7.0F, 7.0F, 1.6F);
            entry3.a_method41(13.5F, 13.5F, 7.0F, 7.0F, 1.6F);
            break;
         case DOTS:
            entry3.c(5.0F, 12.0F, 1.8F);
            entry3.c(12.0F, 12.0F, 1.8F);
            entry3.c(19.0F, 12.0F, 1.8F);
            break;
         case POWER:
            entry3.b_method42(12.0F, 13.0F, 8.2F, -50.0F, 230.0F);
            entry3.a(12.0F, 2.6F, 12.0F, 11.200001F);
            break;
         case PLAY:
            entry3.a(8.0F, 5.0F, 19.0F, 12.0F, 8.0F, 19.0F);
            break;
         case CHEVRON_DOWN:
            entry3.a(false, 6.0F, 9.0F, 12.0F, 15.0F, 18.0F, 9.0F);
            break;
         case CHEVRON_RIGHT:
            entry3.a(false, 9.0F, 6.0F, 15.0F, 12.0F, 9.0F, 18.0F);
            break;
         case CLOSE:
            entry3.a(6.0F, 6.0F, 18.0F, 18.0F);
            entry3.a(18.0F, 6.0F, 6.0F, 18.0F);
            break;
         case PLUS:
            entry3.a(12.0F, 5.0F, 12.0F, 19.0F);
            entry3.a(5.0F, 12.0F, 19.0F, 12.0F);
            break;
         case CHECK:
            entry3.a(false, 4.8F, 12.600001F, 9.800001F, 17.599998F, 19.400002F, 7.0F);
            break;
         case USER:
            entry3.b(12.0F, 8.0F, 4.0F);
            entry3.b_method42(12.0F, 22.0F, 7.6F, 180.0F, 360.0F);
            break;
         case LOGIN:
            entry3.a(false, 14.0F, 3.5F, 19.5F, 3.5F, 19.5F, 20.5F, 14.0F, 20.5F);
            entry3.a(3.5F, 12.0F, 14.5F, 12.0F);
            entry3.a(false, 10.0F, 7.5F, 14.5F, 12.0F, 10.0F, 16.5F);
            break;
         case EXTERNAL:
            entry3.a(false, 14.5F, 3.5F, 20.5F, 3.5F, 20.5F, 9.5F);
            entry3.a(20.5F, 3.5F, 11.0F, 13.0F);
            entry3.a(false, 17.5F, 13.5F, 17.5F, 20.5F, 3.5F, 20.5F, 3.5F, 6.5F, 10.5F, 6.5F);
            break;
         case PHONE:
            entry3.a_method41(6.5F, 2.5F, 11.0F, 19.0F, 2.4F);
            entry3.c(12.0F, 17.599998F, 1.1F);
            break;
         case COPY:
            entry3.a_method41(8.5F, 8.5F, 12.0F, 12.0F, 2.0F);
            entry3.a(false, 5.5F, 15.5F, 3.5F, 15.5F, 3.5F, 3.5F, 15.5F, 3.5F, 15.5F, 5.5F);
            break;
         case WARNING:
            entry3.a(true, 12.0F, 3.2F, 21.599998F, 20.0F, 2.4F, 20.0F);
            entry3.a(12.0F, 9.199999F, 12.0F, 13.800001F);
            entry3.c(12.0F, 16.899998F, 1.2F);
            break;
         case SERVER:
            entry3.a_method41(3.5F, 3.5F, 17.0F, 7.0F, 2.0F);
            entry3.a_method41(3.5F, 13.5F, 17.0F, 7.0F, 2.0F);
            entry3.c(7.2F, 7.0F, 1.1F);
            entry3.c(7.2F, 17.0F, 1.1F);
            break;
         case IMAGE:
            entry3.a_method41(3.0F, 4.0F, 18.0F, 16.0F, 2.4F);
            entry3.a(false, 3.5F, 17.5F, 9.0F, 11.5F, 13.0F, 15.5F, 15.5F, 13.0F, 20.5F, 18.0F);
            entry3.b(15.799999F, 8.6F, 1.6F);
            break;
         case ARROW_RIGHT:
            entry3.a(4.0F, 12.0F, 20.0F, 12.0F);
            entry3.a(false, 13.5F, 5.5F, 20.0F, 12.0F, 13.5F, 18.5F);
            break;
         case BARS:
            float[][] values2 = new float[][]{{3.2F, 14.5F}, {8.2F, 10.5F}, {13.199999F, 6.5F}, {18.200003F, 2.8000002F}};

            for (float[] values3 : values2) {
               entry3.a(values3[0], values3[1], values3[0] + 3.2F, values3[1], values3[0] + 3.2F, 21.0F, values3[0], 21.0F);
            }
            break;
         case SWORD:
            entry3.a(19.800001F, 3.2F, 20.800001F, 4.2000003F, 9.599999F, 15.400001F, 8.6F, 14.399999F);
            entry3.a(5.2F, 13.0F, 11.0F, 18.800001F);
            entry3.a(7.6F, 16.400002F, 3.6F, 20.400002F);
            break;
         case WINDOW:
            entry3.a_method41(2.8000002F, 4.0F, 18.399998F, 16.0F, 2.6F);
            entry3.a(3.0F, 9.0F, 21.0F, 9.0F);
            entry3.c(6.2000003F, 6.5F, 0.9F);
            entry3.c(9.0F, 6.5F, 0.9F);
            break;
         case HAT:
            entry3.a(false, 7.5F, 16.5F, 7.5F, 5.5F, 16.5F, 5.5F, 16.5F, 16.5F);
            entry3.a(7.5F, 12.5F, 16.5F, 12.5F);
            entry3.a(3.0F, 17.5F, 21.0F, 17.5F);
            break;
         case MONITOR:
            entry3.a_method41(2.8000002F, 3.8F, 18.399998F, 12.799999F, 2.4F);
            entry3.a(12.0F, 16.799997F, 12.0F, 20.0F);
            entry3.a(8.0F, 20.200003F, 16.0F, 20.200003F);
            entry3.a(false, 6.5F, 12.5F, 9.5F, 9.5F, 12.0F, 11.5F, 15.5F, 7.5F);
            break;
         case MOVE:
            entry3.a(12.0F, 4.0F, 12.0F, 20.0F);
            entry3.a(4.0F, 12.0F, 20.0F, 12.0F);
            entry3.a(false, 9.0F, 6.5F, 12.0F, 3.5F, 15.0F, 6.5F);
            entry3.a(false, 9.0F, 17.5F, 12.0F, 20.5F, 15.0F, 17.5F);
            entry3.a(false, 6.5F, 9.0F, 3.5F, 12.0F, 6.5F, 15.0F);
            entry3.a(false, 17.5F, 9.0F, 20.5F, 12.0F, 17.5F, 15.0F);
            break;
         case SPARK:
            entry3.a(
               12.0F,
               2.0F,
               13.899999F,
               10.100001F,
               22.0F,
               12.0F,
               13.899999F,
               13.899999F,
               12.0F,
               22.0F,
               10.100001F,
               13.899999F,
               2.0F,
               12.0F,
               10.100001F,
               10.100001F
            );
            break;
         case SEARCH:
            entry3.b(10.5F, 10.5F, 6.5F);
            entry3.a(15.400001F, 15.400001F, 20.5F, 20.5F);
            break;
         case SUN:
            entry3.b(12.0F, 12.0F, 4.2000003F);

            for (int index3 = 0; index3 < 8; index3++) {
               double amount67 = Math.toRadians(index3 * 45.0F);
               float amount68 = (float)Math.cos(amount67);
               float amount69 = (float)Math.sin(amount67);
               entry3.a(12.0F + amount68 * 7.3999996F, 12.0F + amount69 * 7.3999996F, 12.0F + amount68 * 9.599999F, 12.0F + amount69 * 9.599999F);
            }
            break;
         case MOON:
            a(entry3, 12.0F, 12.0F, 8.6F, 16.600002F, 7.3999996F, 7.2F);
            break;
         case EYE:
            a(entry3);
            entry3.b(12.0F, 12.0F, 3.2F);
            break;
         case EYE_OFF:
            a(entry3);
            entry3.b(12.0F, 12.0F, 3.2F);
            entry3.a(4.0F, 20.0F, 20.0F, 4.0F);
            break;
         case FILM:
            entry3.a_method41(2.8000002F, 7.0F, 12.400001F, 10.0F, 2.2F);
            entry3.a(true, 15.200001F, 10.6F, 21.200003F, 7.3999996F, 21.200003F, 16.600002F, 15.200001F, 13.399999F);
            break;
         case SPEAKER:
            entry3.a(true, 3.0F, 9.400001F, 7.0F, 9.400001F, 12.0F, 5.0F, 12.0F, 19.0F, 7.0F, 14.599999F, 3.0F, 14.599999F);
            entry3.b_method42(12.0F, 12.0F, 4.6F, -45.0F, 45.0F);
            entry3.b_method42(12.0F, 12.0F, 8.2F, -45.0F, 45.0F);
            break;
         case BROADCAST:
            entry3.c(12.0F, 12.0F, 2.2F);
            entry3.b_method42(12.0F, 12.0F, 5.6F, -45.0F, 45.0F);
            entry3.b_method42(12.0F, 12.0F, 5.6F, 135.0F, 225.0F);
            entry3.b_method42(12.0F, 12.0F, 9.400001F, -45.0F, 45.0F);
            entry3.b_method42(12.0F, 12.0F, 9.400001F, 135.0F, 225.0F);
            break;
         case PIN:
            float amount70 = 9.400001F;
            float amount71 = 6.6F;
            entry3.b_method42(12.0F, amount70, amount71, 150.0F, 390.0F);
            entry3.a(12.0F + amount71 * (float)Math.cos(Math.toRadians(150.0)), amount70 + amount71 * (float)Math.sin(Math.toRadians(150.0)), 12.0F, 21.400002F);
            entry3.a(12.0F + amount71 * (float)Math.cos(Math.toRadians(30.0)), amount70 + amount71 * (float)Math.sin(Math.toRadians(30.0)), 12.0F, 21.400002F);
            entry3.b(12.0F, amount70, 2.3F);
            break;
         case BELL:
            entry3.b_method42(12.0F, 11.0F, 6.0F, 180.0F, 360.0F);
            entry3.a(6.0F, 11.0F, 6.0F, 15.599999F);
            entry3.a(18.0F, 11.0F, 18.0F, 15.599999F);
            entry3.a(3.8F, 16.799997F, 20.200003F, 16.799997F);
            entry3.b_method42(12.0F, 18.200003F, 2.3F, 0.0F, 180.0F);
            entry3.a(12.0F, 3.2F, 12.0F, 5.0F);
            break;
         case TIMER:
            entry3.b(12.0F, 13.599999F, 7.6F);
            entry3.a(12.0F, 13.599999F, 12.0F, 9.199999F);
            entry3.a(9.599999F, 3.2F, 14.399999F, 3.2F);
            entry3.a(12.0F, 3.2F, 12.0F, 6.0F);
            break;
         case PENCIL:
            entry3.a(true, 4.6F, 19.400002F, 5.4000006F, 15.200001F, 15.799999F, 4.8F, 19.200003F, 8.2F, 8.800001F, 18.599998F);
            entry3.a(13.599999F, 7.0F, 17.0F, 10.400001F);
            break;
         case MINUS:
            entry3.a(6.0F, 12.0F, 18.0F, 12.0F);
            break;
         case KEYBOARD:
            entry3.a_method41(2.4F, 6.0F, 19.200003F, 12.0F, 2.2F);

            for (int index4 = 0; index4 < 4; index4++) {
               entry3.c(6.2000003F + index4 * 3.8500001F, 9.800001F, 1.0F);
            }

            entry3.a(7.6F, 14.200001F, 16.400002F, 14.200001F);
            break;
         case NOTE:
            entry3.c(8.6F, 17.199999F, 3.0F);
            entry3.a(11.200001F, 17.199999F, 11.200001F, 4.0F);
            entry3.a(false, 11.200001F, 4.0F, 17.599998F, 6.6F, 17.599998F, 10.400001F);
            break;
         case CROSSHAIR:
            entry3.b(12.0F, 12.0F, 6.4000006F);
            entry3.a(12.0F, 2.6F, 12.0F, 6.6F);
            entry3.a(12.0F, 17.399998F, 12.0F, 21.400002F);
            entry3.a(2.6F, 12.0F, 6.6F, 12.0F);
            entry3.a(17.399998F, 12.0F, 21.400002F, 12.0F);
            break;
         case STOP:
            entry3.a(6.6F, 6.6F, 17.399998F, 6.6F, 17.399998F, 17.399998F, 6.6F, 17.399998F);
            break;
         case CAMERA:
            entry3.a_method41(2.6F, 7.0F, 18.800001F, 13.0F, 2.6F);
            entry3.a(false, 8.0F, 7.0F, 9.599999F, 4.2000003F, 14.399999F, 4.2000003F, 16.0F, 7.0F);
            entry3.b(12.0F, 13.399999F, 3.6F);
      }

      return entry3.am;
   }

   private static final class Entry {
      final List<Icon.Handler> am = new ArrayList();

      void b_method42(float amount72, float amount73, float amount74, float amount75, float amount76) {
         float amount77 = (float)Math.toRadians(amount75);
         float amount78 = (float)Math.toRadians(amount76);
         float amount79 = amount72 + amount74 * (float)Math.cos(amount77);
         float amount80 = amount73 + amount74 * (float)Math.sin(amount77);
         float amount81 = amount72 + amount74 * (float)Math.cos(amount78);
         float amount82 = amount73 + amount74 * (float)Math.sin(amount78);
         this.am
            .add(
               (amount83, amount84) -> {
                  double amount85 = Math.atan2(amount84 - amount73, amount83 - amount72);

                  while (amount85 < amount77) {
                     amount85 += 6.283185307179585;
                  }

                  return amount85 <= amount78
                     ? Math.abs(Icon.j(amount83 - amount72, amount84 - amount73) - amount74) - 1.0F
                     : Math.min(Icon.j(amount83 - amount79, amount84 - amount80), Icon.j(amount83 - amount81, amount84 - amount82)) - 1.0F;
               }
            );
      }

      void b(float amount86, float amount87, float amount88) {
         this.am.add((amount89, amount90) -> Math.abs(Icon.j(amount89 - amount86, amount90 - amount87) - amount88) - 1.0F);
      }

      void a(boolean enabled, float... values4) {
         for (int index5 = 0; index5 + 3 < values4.length; index5 += 2) {
            this.a(values4[index5], values4[index5 + 1], values4[index5 + 2], values4[index5 + 3]);
         }

         if (enabled) {
            this.a(values4[values4.length - 2], values4[values4.length - 1], values4[0], values4[1]);
         }
      }

      void c(float amount91, float amount92, float amount93) {
         this.am.add((amount94, amount95) -> Icon.j(amount94 - amount91, amount95 - amount92) - amount93);
      }

      void a(float amount96, float amount97, float amount98, float amount99) {
         this.am.add((amount100, amount101) -> Icon.a(amount100, amount101, amount96, amount97, amount98, amount99) - 1.0F);
      }

      void a_method41(float amount102, float amount103, float amount104, float amount105, float amount106) {
         float amount107 = amount102 + amount104 / 2.0F;
         float amount108 = amount103 + amount105 / 2.0F;
         float amount109 = amount104 / 2.0F;
         float amount110 = amount105 / 2.0F;
         this.am.add((amount111, amount112) -> {
            float amount113 = Math.abs(amount111 - amount107) - amount109 + amount106;
            float amount114 = Math.abs(amount112 - amount108) - amount110 + amount106;
            float amount115 = Icon.j(Math.max(amount113, 0.0F), Math.max(amount114, 0.0F)) + Math.min(Math.max(amount113, amount114), 0.0F) - amount106;
            return Math.abs(amount115) - 1.0F;
         });
      }

      void a(float... values5) {
         this.am.add((amount116, amount117) -> {
            float amount118 = Float.MAX_VALUE;
            boolean enabled2 = false;
            int value = values5.length / 2;
            int value2 = 0;

            for (int index6 = value - 1; value2 < value; index6 = value2++) {
               float amount119 = values5[2 * value2];
               float amount120 = values5[2 * value2 + 1];
               float amount121 = values5[2 * index6];
               float amount122 = values5[2 * index6 + 1];
               amount118 = Math.min(amount118, Icon.a(amount116, amount117, amount119, amount120, amount121, amount122));
               if (amount120 > amount117 != amount122 > amount117 && amount116 < (amount121 - amount119) * (amount117 - amount120) / (amount122 - amount120) + amount119) {
                  enabled2 = !enabled2;
               }
            }

            return (enabled2 ? -amount118 : amount118) - 0.6F;
         });
      }
   }

   interface Handler {
      float d(float amount123, float amount124);
   }
}
