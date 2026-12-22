package ru.morevisuals.audio;

import java.util.SplittableRandom;
import ru.morevisuals.ui.layout.UiFeedback;
import ru.morevisuals.loader.internal.LoaderConstantBootstrap;

public final class SoundSynthesizer {
   public static final int dq = 44100;

   static float[] b(float amount, float amount2, float amount3, float amount4) {
      int value = h(amount);
      float[] values = new float[value];
      double amount5 = 0.0;
      int value2 = 0;

      while ((value2 < value)) {
         {
            float amount6 = value2 / 44100.0F;
            float amount7 = 1.0F - (float)Math.exp(-amount6 / 0.0060000005F);
            float amount8 = amount2 * (0.62F + 0.38000003F * amount7) * (1.0F + 0.040000003F * (float)Math.exp(-amount6 / 0.05F));
            amount5 += 6.283185307179585 * amount8 / 44100.0;
            float amount9 = a_method211(amount6, 0.001F, amount3, amount);
            values[value2] = amount4 * amount9 * (float)(Math.sin(amount5) + 0.12 * Math.sin(amount5 * 2.0));
            value2++;
         }
      }

      return values;
   }

   static float[] b(float amount10, float amount11, float amount12, float amount13, float amount14, float amount15, float amount16) {
      int value3;
      float[] values2;
      double amount17;
      int value4;
      {
         value3 = h(amount10);
         values2 = new float[value3];
         amount17 = 0.0;
         value4 = 0;
      }

      while (value4 < value3) {
         {
            float amount18 = value4 / 44100.0F;
            float amount19 = amount18 / amount10;
            float amount20 = amount11 + (amount12 - amount11) * amount19;
            amount17 += 6.283185307179585 * amount20 / 44100.0;
            float amount21 = a_method211(amount18, amount16, amount13, amount10);
            values2[value4] = amount14 * amount21 * (float)(Math.sin(amount17) + amount15 * 0.35000000000000003 * Math.sin(amount17 * 2.0100000000000002));
            value4++;
         }
      }

      return values2;
   }

   static float[] g(float amount22, float amount23, float amount24) {
      int value5 = h(0.06999999F);
      float[] values3 = new float[value5];
      SplittableRandom splittableRandom = new SplittableRandom(7L);
      double amount25 = 0.0;
      double amount26 = 0.0;

      for (int index = 0; index < value5; index++) {
         float amount27 = index / 44100.0F;
         float amount28 = 1500.0F * amount22 * (1.0F - 0.12F * Math.min(1.0F, amount27 / 0.03F));
         amount25 += 6.283185307179585 * amount28 / 44100.0;
         amount26 += 6.283185307179585 * amount28 * 2.0700000000000003 / 44100.0;
         float amount29 = a_method211(amount27, 7.999999E-4F, 0.011999999F * amount23, 0.06999999F);
         float amount30 = amount27 < 0.0015F ? (float)(splittableRandom.nextDouble() * 2.0 - 1.0) * (1.0F - amount27 / 0.0015F) * 0.35F : 0.0F;
         values3[index] = 0.21999998F * (amount29 * (float)(Math.sin(amount25) + (0.25F + amount24 * 0.3F) * Math.sin(amount26)) + amount30);
      }

      return values3;
   }

   static float[] a(float[] values4, float[] values5, float amount31) {
      int value6;
      float[] values6;
      int value7;
      {
         value6 = h(amount31);
         int value8 = Math.max(values4.length, value6 + values5.length);
         values6 = new float[value8];
         System.arraycopy(values4, 0, values6, 0, values4.length);
         value7 = 0;
      }

      while (value7 < values5.length) {
         values6[value6 + value7] = values6[value6 + value7] + values5[value7];
         value7++;
      }

      return values6;
   }

   static float[] a(float amount32, float amount33, float amount34, float amount35, float amount36) {
      int value9 = h(amount32);
      float[] values7 = new float[value9];
      float[] values8 = new float[]{1.0F, 2.7599998F, 5.4000006F};
      float[] values9 = new float[]{1.0F, 0.38000003F + amount36 * 0.3F, 0.12F + amount36 * 0.2F};

      for (int index2 = 0; (index2 < value9); index2++) {
         float amount37;
         double amount38;
         int value10;
         {
            amount37 = index2 / 44100.0F;
            amount38 = 0.0;
            value10 = 0;
         }

         while (value10 < values8.length) {
            float amount39 = a_method211(amount37, 0.0015F, amount34 / (1.0F + value10 * 0.9F), amount32);
            amount38 += values9[value10] * amount39 * Math.sin(6.283185307179585 * amount33 * values8[value10] * amount37);
            value10++;
         }

         values7[index2] = amount35 * (float)amount38;
      }

      return values7;
   }

   static int h(float amount40) {
      return (Math.max(1, Math.round(amount40 * 44100.0F)));
   }

   static short[] a(float[] values10) {
      short[] values11 = new short[values10.length];

      for (int index3 = 0; (index3 < values10.length); index3++) {
         float amount41 = values10[index3];
         amount41 = Float.isFinite(amount41) ? (float)Math.tanh(amount41 * 1.1F) : 0.0F;
         values11[index3] = (short)Math.round(Math.max(-1.0F, Math.min(1.0F, amount41)) * 32767.0F);
      }

      return values11;
   }

   static float[] a_method210(float amount42, float amount43, float amount44, float amount45) {
      int value11;
      float[] values12;
      SplittableRandom splittableRandom2;
      double amount46;
      double amount47;
      double amount48;
      int value12;
      {
         value11 = h(amount42);
         values12 = new float[value11];
         splittableRandom2 = new SplittableRandom(11L);
         amount46 = 0.0;
         amount47 = 0.0;
         amount48 = 0.35000000000000003;
         value12 = 0;
      }

      while ((value12 < value11)) {
         float amount49 = (float)value12 / value11;
         float amount50 = amount43 * (float)Math.pow(amount44 / amount43, amount49);
         double amount51 = 2.0 * Math.sin(3.1415926535897936 * Math.min(amount50, 7350.0F) / 44100.0);
         double amount52 = splittableRandom2.nextDouble() * 2.0 - 1.0;
         amount46 += amount51 * amount47;
         double amount53 = amount52 - amount46 - amount48 * amount47;
         amount47 += amount51 * amount53;
         float amount54 = (float)Math.sin(3.1415926535897936 * Math.pow(amount49, 0.6999999999999998));
         values12[value12] = amount45 * amount54 * amount54 * (float)amount47 * 2.2F;
         value12++;
      }

      return values12;
   }

   static float[] a(float amount55) {
      int value13 = h(0.12F);
      float[] values13 = new float[value13];
      SplittableRandom splittableRandom3 = new SplittableRandom(5L);
      double amount56 = 0.0;
      int value14 = 0;

      while (value14 < value13) {
         {
            float amount57 = value14 / 44100.0F;
            double amount58 = 2200.0 * amount55 * Math.exp(-amount57 / 0.029999999999999995) + 260.0 * amount55;
            amount56 += 6.283185307179585 * amount58 * (1.0 + 0.30000000000000004 * Math.sin(439.8229715025711 * amount57)) / 44100.0;
            float amount59 = a_method211(amount57, 0.001F, 0.034999996F, 0.12F);
            values13[value14] = 0.25999996F
               * amount59
               * (float)(
                  Math.signum(Math.sin(amount56)) * 0.35000000000000003
                     + Math.sin(amount56) * 0.6499999999999999
                     + (splittableRandom3.nextDouble() * 2.0 - 1.0) * 0.14999999999999997
               );
            value14++;
         }
      }

      return values13;
   }

   static float[] c(float amount60) {
      int value15 = h(0.089999996F);
      float[] values14 = new float[value15];
      SplittableRandom splittableRandom4 = new SplittableRandom(3L);
      double amount61 = 0.0;

      for (int index4 = 0; (index4 < value15); index4++) {
         float amount62 = index4 / 44100.0F;
         float amount63 = 190.0F * amount60 * (1.0F - 0.3F * Math.min(1.0F, amount62 / 0.05F));
         amount61 += 6.283185307179585 * amount63 / 44100.0;
         float amount64 = a_method211(amount62, 0.001F, 0.025000002F, 0.089999996F) * (float)Math.sin(amount61) * 0.27999997F;
         float amount65 = amount62 < 0.001F ? 1.0F - amount62 / 0.001F : 0.0F;
         float amount66 = amount62 - 0.017999997F;
         float amount67 = amount66 >= 0.0F && amount66 < 0.001F ? 1.0F - amount66 / 0.001F : 0.0F;
         values14[index4] = amount64 + (amount65 + 0.7F * amount67) * (float)(splittableRandom4.nextDouble() * 2.0 - 1.0) * 0.3F;
      }

      return values14;
   }

   static float a_method211(float amount68, float amount69, float amount70, float amount71) {
      float amount72 = amount69 <= 0.0F ? 1.0F : Math.min(1.0F, amount68 / amount69);
      float amount73 = (float)Math.exp(-Math.max(0.0F, amount68 - amount69) / Math.max(1.0E-4F, amount70));
      float amount74 = Math.min(1.0F, (amount71 - amount68) / 0.004F);
      return amount72 * amount73 * Math.max(0.0F, amount74);
   }

   public static short[] a(UiFeedback.State state, SoundSynthesizer.Mode mode) {
      float amount75 = switch (mode) {
         case GLASS -> 1.0F;
         case SOFT -> 0.7799999F;
         case CRYSTAL -> 1.3199999F;
         default -> {
            {
               throw new MatchException(null, null);
            }
         }
      };

      float amount76 = switch (mode) {
         case GLASS -> 1.0F;
         case SOFT -> 0.8F;
         case CRYSTAL -> 1.7F;
         default -> {
            {
               throw new MatchException(null, null);
            }
         }
      };

      float amount77 = switch (mode) {
         case GLASS -> 0.35F;
         case SOFT -> 0.08F;
         case CRYSTAL -> 0.6F;
         default -> {
            {
               throw new MatchException(null, null);
            }
         }
      };

      float[] values15 = switch (state) {
         case HOVER -> b(0.017999997F, 3400.0F * amount75, 3400.0F * amount75, 0.004F * amount76, 0.05F, amount77, 5.0E-4F);
         case PRESS -> g(amount75, amount76, amount77);
         case TOGGLE_ON -> a(0.15999998F, 520.0F * amount75, 1150.0F * amount75, 0.06999999F, 0.044999998F * amount76, 0.21999998F, amount77);
         case TOGGLE_OFF -> a(0.15F, 1050.0F * amount75, 480.0F * amount75, 0.06999999F, 0.040000003F * amount76, 0.2F, amount77 * 0.6F);
         case SLIDER_TICK -> b(0.011999999F, 2600.0F * amount75, 2600.0F * amount75, 0.0024999997F, 0.08F, amount77, 5.0E-4F);
         case EXPAND -> a_method210(0.15999998F, 700.0F * amount75, 3200.0F * amount75, 0.12F);
         case COLLAPSE -> a_method210(0.14F, 3000.0F * amount75, 700.0F * amount75, 0.10999999F);
         case OPEN -> a(a_method210(0.2F, 500.0F * amount75, 2600.0F * amount75, 0.1F), a(0.36999997F, 1568.0F * amount75, 0.12999998F * amount76, 0.14F, amount77), 0.08F);
         case CLOSE -> a_method210(0.3F, 2400.0F * amount75, 420.0F * amount75, 0.10999999F);
         case SNAP -> c(amount75);
         case SUCCESS -> a(
            a(0.3F, 1318.4999F * amount75, 0.12F * amount76, 0.15999998F, amount77), a(0.3F, 1975.4999F * amount75, 0.12999998F * amount76, 0.15F, amount77), 0.06999999F
         );
         case ERROR -> a(0.2F, 175.0F * amount75, 118.0F * amount75, 0.12F, 0.06999999F, 0.3F, 0.15F);
         case DROP -> a(b(0.23999998F, 760.0F * amount75, 0.059999995F * amount76, 0.23999998F), b(0.2F, 1240.0F * amount75, 0.05F * amount76, 0.12F), 0.089999996F);
         case HIT_GLASS -> a(g(1.7F * amount75, 0.7F, 0.6F), a(0.15999998F, 2350.0F * amount75, 0.034999996F * amount76, 0.2F, amount77 + 0.2F), 0.0F);
         case HIT_PUNCH -> a(
            a(0.12999998F, 150.0F * amount75, 62.0F * amount75, 0.040000003F, 0.044999998F, 0.5F, 0.05F), a_method210(0.059999995F, 900.0F, 300.0F, 0.2F), 0.0F
         );
         case HIT_DROP -> b(0.17000002F, 1050.0F * amount75, 0.034999996F * amount76, 0.32000002F);
         case HIT_ZAP -> a(amount75);
         case HIT_CRIT -> a(
            a(0.27999997F, 2637.0F * amount75, 0.089999996F * amount76, 0.15F, 0.6F), a(0.23999998F, 3951.0F * amount75, 0.059999995F * amount76, 0.089999996F, 0.6F), 0.03F
         );
         default -> {
            {
               throw new MatchException(null, null);
            }


         }
      };
      return a(values15);
   }

   static float[] a(float amount78, float amount79, float amount80, float amount81, float amount82, float amount83, float amount84) {
      int value16 = h(amount78);
      float[] values16 = new float[value16];
      double amount85 = 0.0;

      for (int index5 = 0; index5 < value16; index5++) {
         float amount86 = index5 / 44100.0F;
         float amount87 = 1.0F - (float)Math.exp(-amount86 / (amount81 / 3.0F));
         float amount88 = amount79 + (amount80 - amount79) * amount87;
         amount85 += 6.283185307179585 * amount88 / 44100.0;
         float amount89 = a_method211(amount86, 0.002F, amount82, amount78);
         values16[index5] = amount83 * amount89 * (float)(Math.sin(amount85) + amount84 * 0.30000000000000004 * Math.sin(amount85 * 2.0) + 0.05999999999999999 * Math.sin(amount85 * 3.0));
      }

      return values16;
   }

   private SoundSynthesizer() {
   }

   public enum Mode {
      GLASS,
      SOFT,
      CRYSTAL;
   }
}
