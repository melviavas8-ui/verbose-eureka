package uwukozhurok.daamky.cosmetics;

import java.util.Arrays;

final class CosmeticMesh {
   static final int xm = 5;
   static final int ir = 1;
   static final int en = 2;
   final int[] y;
   int[] ar;
   static final int s = 3;
   static final int jp = 4;
   static final int ds = 0;
   static final int iv = 0;
   final float[][] a_recovered1 = new float[6][];
   float[] c;
   final int[] d;
   float[] bx;
   static final int xk = 8;
   int pz;
   static final int sj = 6;
   static final int sh = 1;
   final int[][] a_recovered2 = new int[6][];

   static float a(float amount, float amount2, float amount3, float amount4, float amount5, float amount6, float amount7, float amount8, float amount9) {
      float amount10 = (amount - amount4) / amount7;
      float amount11 = (amount2 - amount5) / amount8;
      float amount12 = (amount3 - amount6) / amount9;
      float amount13 = (float)Math.sqrt(amount10 * amount10 + amount11 * amount11 + amount12 * amount12);
      float amount14 = amount10 / amount7;
      float amount15 = amount11 / amount8;
      float amount16 = amount12 / amount9;
      float amount17 = (float)Math.sqrt(amount14 * amount14 + amount15 * amount15 + amount16 * amount16);
      return amount17 < 1.0E-6F ? -Math.min(amount7, Math.min(amount8, amount9)) : amount13 * (amount13 - 1.0F) / amount17;
   }

   static float a(int value, boolean enabled, float amount18, float amount19, float amount20) {
      switch (value) {
         case 0:
            float amount21 = a(amount18, amount19, amount20, 0.0F, -4.3500004F, 0.05F, 3.9799998F, 3.6999998F, 3.95F, 2.1F);
            float amount22 = a(amount18, amount19, amount20, 0.0F, -2.2000003F, -0.45000002F, 3.2F, 2.0F, 3.4F, 1.7F);
            return n(amount21, amount22, 1.1F);
         case 1:
            float amount23 = a(amount18, amount19, amount20, 0.0F, 4.1499996F, -0.050000004F, 3.9599998F, 3.4499998F, 2.0500002F, 1.4F);
            float amount24 = Math.abs(amount18) - 1.5F;
            float amount25 = 0.7F + 0.17000002F * (amount24 + (float)Math.sqrt(amount24 * amount24 + 0.36000004F));
            amount23 = -n(-amount23, -(amount25 - amount19) * 0.95F, 0.6F);
            float amount26 = a(amount18, amount19, amount20, 0.0F, 7.7000003F, 0.12F, 3.3499997F, 2.2F, 1.8200002F, 1.5F);
            float amount27 = a(amount18, amount19, amount20, 0.0F, 10.450001F, 0.0F, 3.8500001F, 2.0500002F, 2.0F, 1.6F);
            return n(n(amount23, amount26, 1.3F), amount27, 1.3F);
         case 2:
         case 3:
            float amount28 = enabled ? 0.76000005F : 1.0F;
            float amount29 = (value == 2 ? amount18 : -amount18) + a_method18(enabled);
            float amount30 = amount29 / amount28;
            float amount31 = a(amount30, amount19, amount20, 0.3F, 1.3500001F, 0.05F, 2.0500002F, 1.8499999F, 1.9F);
            float amount32 = a(amount30, amount19, amount20, 0.0F, 1.3500001F, 0.0F, 1.8799999F, 0.0F, 4.2000003F, 0.05F, 1.5800002F);
            float amount33 = Math.min(
               a(amount30, amount19, amount20, 0.0F, 4.2000003F, 0.05F, 1.5800002F, 0.0F, 5.4000006F, 0.12F, 1.7599999F),
               a(amount30, amount19, amount20, 0.0F, 5.4000006F, 0.12F, 1.7599999F, 0.0F, 7.7000003F, 0.0F, 1.3599999F)
            );
            float amount34 = a(amount30, amount19, amount20, 0.0F, 8.850001F, -0.10000001F, 1.3400002F, 1.2F, 1.6199999F, 0.95F);
            return n(Math.min(n(amount31, amount32, 0.9F), amount33), amount34, 0.6F) * amount28;
         default:
            float amount35 = (float)Math.sqrt(amount18 * amount18 + amount19 * amount19 + amount20 * amount20) - 2.0F;
            float amount36 = a(amount18, amount19, amount20, 0.0F, 0.3F, 0.0F, 2.0F, 0.0F, 5.4000006F, -0.050000004F, 1.6199999F);
            float amount37 = Math.min(
               a(amount18, amount19, amount20, 0.0F, 5.4000006F, -0.050000004F, 1.6199999F, 0.0F, 7.0F, 0.21999998F, 1.7800001F),
               a(amount18, amount19, amount20, 0.0F, 7.0F, 0.21999998F, 1.7800001F, 0.0F, 9.800001F, 0.1F, 1.3400002F)
            );
            float amount38 = a(amount18, amount19, amount20, 0.0F, 11.050001F, -0.5F, 1.6199999F, 0.95F, 2.1200001F, 0.8F);
            return n(Math.min(n(amount35, amount36, 0.8F), amount37), amount38, 0.7F);
      }
   }

   static void a(float amount39, float amount40, float amount41, float amount42, float amount43, float amount44, float amount45, CosmeticMesh.Data data, float[] values) {
      float amount46 = o(amount39, amount42 - amount45);
      float amount47 = o(amount40, amount43 - amount45);
      float amount48 = o(amount41, amount44 - amount45);
      float amount49 = amount39 - amount46;
      float amount50 = amount40 - amount47;
      float amount51 = amount41 - amount48;
      float amount52 = (float)Math.sqrt(amount49 * amount49 + amount50 * amount50 + amount51 * amount51);
      float amount53;
      float amount54;
      float amount55;
      if (amount52 > 1.0E-5F) {
         amount53 = amount49 / amount52;
         amount54 = amount50 / amount52;
         amount55 = amount51 / amount52;
      } else {
         amount53 = data.nx;
         amount54 = data.ny;
         amount55 = data.nz;
      }

      values[0] = amount46 + amount53 * amount45;
      values[1] = amount47 + amount54 * amount45;
      values[2] = amount48 + amount55 * amount45;
      values[3] = amount53;
      values[4] = amount54;
      values[5] = amount55;
   }

   static void a(int value2, boolean enabled2, float[] values2, float amount56, float amount57, float amount58, float amount59, float amount60, float amount61, float amount62, float[] values3) {
      float amount63 = values2[0] + o(amount57 - values2[0], values2[3]);
      float amount64 = values2[1] + o(amount58 - values2[1], values2[4]);
      float amount65 = values2[2] + o(amount59 - values2[2], values2[5]);
      float amount66 = amount57 - amount63;
      float amount67 = amount58 - amount64;
      float amount68 = amount59 - amount65;
      float amount69 = (float)Math.sqrt(amount66 * amount66 + amount67 * amount67 + amount68 * amount68);
      if (amount69 < 1.0E-4F) {
         amount66 = amount60;
         amount67 = amount61;
         amount68 = amount62;
      } else {
         amount66 /= amount69;
         amount67 /= amount69;
         amount68 /= amount69;
      }

      float amount70 = 0.0F;
      float amount71 = 0.0F;
      float amount72 = amount69 * 2.0F + 8.0F;

      while (amount71 < amount72) {
         float amount73 = a(value2, enabled2, amount63 + amount66 * amount71, amount64 + amount67 * amount71, amount65 + amount68 * amount71) - amount56;
         if (amount73 >= 0.0F) {
            break;
         }

         amount70 = amount71;
         amount71 += Math.max(0.02F, -amount73 * 0.8F);
      }

      float amount74 = Math.min(amount71, amount72);

      for (int index = 0; index < 14; index++) {
         float amount75 = (amount70 + amount74) * 0.5F;
         if (a(value2, enabled2, amount63 + amount66 * amount75, amount64 + amount67 * amount75, amount65 + amount68 * amount75) - amount56 < 0.0F) {
            amount70 = amount75;
         } else {
            amount74 = amount75;
         }
      }

      float amount76 = (amount70 + amount74) * 0.5F;
      float amount77 = amount63 + amount66 * amount76;
      float amount78 = amount64 + amount67 * amount76;
      float amount79 = amount65 + amount68 * amount76;
      float amount80 = 0.02F;
      float amount81 = a(value2, enabled2, amount77 + 0.02F, amount78, amount79) - a(value2, enabled2, amount77 - 0.02F, amount78, amount79);
      float amount82 = a(value2, enabled2, amount77, amount78 + 0.02F, amount79) - a(value2, enabled2, amount77, amount78 - 0.02F, amount79);
      float amount83 = a(value2, enabled2, amount77, amount78, amount79 + 0.02F) - a(value2, enabled2, amount77, amount78, amount79 - 0.02F);
      float amount84 = (float)Math.sqrt(amount81 * amount81 + amount82 * amount82 + amount83 * amount83);
      if (amount84 < 1.0E-6F) {
         amount81 = amount66;
         amount82 = amount67;
         amount83 = amount68;
         amount84 = 1.0F;
      }

      values3[0] = amount77;
      values3[1] = amount78;
      values3[2] = amount79;
      values3[3] = amount81 / amount84;
      values3[4] = amount82 / amount84;
      values3[5] = amount83 / amount84;
   }

   static CosmeticMesh a(boolean enabled3, float amount85, int value3) {
      CosmeticMesh cosmeticMesh = new CosmeticMesh();

      for (int index2 = 0; index2 < 6; index2++) {
         CosmeticMesh.Entry entry = new CosmeticMesh.Entry();
         CosmeticMesh.Data2 data2 = a_method16(index2, enabled3);

         for (int index3 = 0; index3 < 2; index3++) {
            boolean enabled4 = index3 == 1;
            if (enabled4) {
               cosmeticMesh.d[index2] = entry.kr;
            }

            float amount86 = enabled4 ? data2.lift : 0.0F;
            CosmeticMesh.Data[] values4 = a(data2, amount86, enabled4);
            float amount87 = data2.w / 2.0F + amount86;
            float amount88 = data2.h / 2.0F + amount86;
            float amount89 = data2.d / 2.0F + amount86;
            float amount90 = data2.x0 + data2.w / 2.0F;
            float amount91 = data2.y0 + data2.h / 2.0F;
            float amount92 = data2.z0 + data2.d / 2.0F;
            float amount93 = Math.max(0.05F, Math.min(amount85 + amount86, Math.min(amount87, Math.min(amount88, amount89)) - 0.05F));

            for (int index4 = 0; index4 < 6; index4++) {
               if (!enabled4 || !d(index2, index4)) {
                  a(entry, values4[index4], enabled4, amount90, amount91, amount92, amount87, amount88, amount89, amount93, value3);
               }
            }
         }

         cosmeticMesh.a_recovered1[index2] = Arrays.copyOf(entry.av, entry.kr * 4 * 8);
         cosmeticMesh.a_recovered2[index2] = Arrays.copyOf(entry.c, entry.kr);
         cosmeticMesh.y[index2] = entry.kr;
      }

      return cosmeticMesh;
   }

   static float[] a_method15(int value4, boolean enabled5) {
      return switch (value4) {
         case 0 -> new float[]{0.0F, -4.1000004F, 0.0F, 1.4F, 1.4F, 1.4F};
         case 1 -> new float[]{0.0F, 6.2000003F, 0.0F, 2.0F, 4.0F, 0.0F};
         case 2 -> new float[]{-a_method18(enabled5), 4.4500003F, 0.0F, 0.0F, 4.25F, 0.0F};
         case 3 -> new float[]{a_method18(enabled5), 4.4500003F, 0.0F, 0.0F, 4.25F, 0.0F};
         default -> new float[]{0.0F, 5.6F, -0.120000005F, 0.0F, 4.8F, 0.0F};
      };
   }

   CosmeticMesh() {
      this.y = new int[6];
      this.d = new int[6];
      this.bx = new float[0];
      this.c = new float[0];
      this.ar = new int[0];
   }

   static CosmeticMesh a(boolean enabled6, float amount94) {
      return a(enabled6, amount94, 2);
   }

   static float n(float amount95, float amount96, float amount97) {
      float amount98 = Math.max(amount97 - Math.abs(amount95 - amount96), 0.0F) / amount97;
      return Math.min(amount95, amount96) - amount98 * amount98 * amount97 * 0.25F;
   }

   static int a(int value5, int value6, int value7, int value8, boolean enabled7) {
      return value5 | value6 << 7 | (value7 | value8 << 7 | (enabled7 ? 16384 : 0)) << 16;
   }

   private static float o(float amount99, float amount100) {
      return Math.max(-amount100, Math.min(amount100, amount99));
   }

   static float a(float amount101, float amount102, float amount103, float amount104, float amount105, float amount106, float amount107, float amount108, float amount109, float amount110) {
      float amount111 = Math.abs(amount101 - amount104) - amount107 + amount110;
      float amount112 = Math.abs(amount102 - amount105) - amount108 + amount110;
      float amount113 = Math.abs(amount103 - amount106) - amount109 + amount110;
      float amount114 = Math.max(amount111, 0.0F);
      float amount115 = Math.max(amount112, 0.0F);
      float amount116 = Math.max(amount113, 0.0F);
      return (float)Math.sqrt(amount114 * amount114 + amount115 * amount115 + amount116 * amount116) + Math.min(Math.max(amount111, Math.max(amount112, amount113)), 0.0F) - amount110;
   }

   static boolean d(int value9, int value10) {
      return value9 == 0 && value10 == 1 || value9 == 1 && value10 == 1 || (value9 == 4 || value9 == 5) && value10 == 0;
   }

   private static void a(CosmeticMesh.Entry entry2) {
      byte value11 = 16;
      float[] values5 = new float[]{-2.0F, -1.3000001F, -0.6999999F, -0.20000002F, 0.3F, 0.8F, 1.6F};
      float amount117 = 1.8499999F;
      float amount118 = 1.6500001F;
      float amount119 = 0.2F;
      int value12 = a(8, 8, 8, 8, false);

      for (int index5 = 0; index5 + 1 < values5.length; index5++) {
         for (int index6 = 0; index6 < 16; index6++) {
            entry2.u(value12);

            for (int index7 = 0; index7 < 4; index7++) {
               int value13 = index7 != 1 && index7 != 2 ? index6 : index6 + 1;
               float amount120 = index7 >= 2 ? values5[index5 + 1] : values5[index5];
               double amount121 = 6.283185307179585 * value13 / 16.0;
               float amount122 = (float)Math.cos(amount121);
               float amount123 = (float)Math.sin(amount121);
               float amount124 = amount122 / 1.8499999F;
               float amount125 = amount123 / 1.6500001F;
               float amount126 = (float)Math.sqrt(amount124 * amount124 + amount125 * amount125);
               float amount127 = 11.099999F + 1.8F * (1.0F - Math.abs(1.0F - value13 * 2.0F / 16.0F));
               float amount128 = 15.150001F + 0.7F * (amount120 - values5[0]) / (values5[values5.length - 1] - values5[0]);
               entry2.a(index7, amount122 * 1.8499999F, amount120, 0.2F + amount123 * 1.6500001F, amount124 / amount126, 0.0F, amount125 / amount126, amount127, amount128);
            }

            entry2.kr++;
         }
      }
   }

   static float a(float amount129, float amount130, float amount131, float amount132, float amount133, float amount134, float amount135, float amount136, float amount137, float amount138, float amount139) {
      float amount140 = amount136 - amount132;
      float amount141 = amount137 - amount133;
      float amount142 = amount138 - amount134;
      float amount143 = ((amount129 - amount132) * amount140 + (amount130 - amount133) * amount141 + (amount131 - amount134) * amount142) / (amount140 * amount140 + amount141 * amount141 + amount142 * amount142);
      amount143 = Math.max(0.0F, Math.min(1.0F, amount143));
      float amount144 = amount129 - amount132 - amount140 * amount143;
      float amount145 = amount130 - amount133 - amount141 * amount143;
      float amount146 = amount131 - amount134 - amount142 * amount143;
      return (float)Math.sqrt(amount144 * amount144 + amount145 * amount145 + amount146 * amount146) - (amount135 + (amount139 - amount135) * amount143);
   }

   private static int a(int value14, int value15, boolean enabled8) {
      float amount147 = value14 != 0 && value14 != 1 ? (enabled8 ? 1.1F : 1.5F) : 1.25F;
      return Math.max(2, Math.round(value15 * amount147));
   }

   private static void a(CosmeticMesh.Entry entry3, CosmeticMesh.Data data3, boolean enabled9, int value16, boolean enabled10, float amount148) {
      boolean enabled11 = value16 != 0 && value16 != 1;
      boolean enabled12 = Math.abs(data3.ny) < 0.5F;
      int value17 = a(value16, data3.tw, false);
      int value18 = a(value16, data3.th, enabled11 && enabled12);
      int value19 = a(data3.tu, data3.tv, data3.tw, data3.th, enabled9);
      float[] values6 = a_method15(value16, enabled10);
      float[][] values7 = new float[(value17 + 1) * (value18 + 1)][];

      for (int index8 = 0; index8 <= value18; index8++) {
         for (int index9 = 0; index9 <= value17; index9++) {
            float amount149 = (float)data3.tw * index9 / value17;
            float amount150 = (float)data3.th * index8 / value18;
            float amount151 = data3.ox + amount149 * data3.ux + amount150 * data3.vx;
            float amount152 = data3.oy + amount149 * data3.uy + amount150 * data3.vy;
            float amount153 = data3.oz + amount149 * data3.uz + amount150 * data3.vz;
            float[] values8 = new float[8];
            a(value16, enabled10, values6, amount148, amount151, amount152, amount153, data3.nx, data3.ny, data3.nz, values8);
            values8[6] = data3.tu + amount149;
            values8[7] = data3.tv + amount150;
            values7[index8 * (value17 + 1) + index9] = values8;
         }
      }

      for (int index10 = 0; index10 < value18; index10++) {
         for (int index11 = 0; index11 < value17; index11++) {
            entry3.u(value19);

            for (int index12 = 0; index12 < 4; index12++) {
               int value20 = (index12 != 1 && index12 != 2 ? index11 : index11 + 1) + (index12 >= 2 ? index10 + 1 : index10) * (value17 + 1);
               float[] values9 = values7[value20];
               entry3.a(index12, values9[0], values9[1], values9[2], values9[3], values9[4], values9[5], values9[6], values9[7]);
            }

            entry3.kr++;
         }
      }
   }

   private static CosmeticMesh.Data[] a(CosmeticMesh.Data2 data22, float amount154, boolean enabled13) {
      float amount155 = (data22.w + 2.0F * amount154) / data22.w;
      float amount156 = (data22.h + 2.0F * amount154) / data22.h;
      float amount157 = (data22.d + 2.0F * amount154) / data22.d;
      float amount158 = data22.x0 - amount154;
      float amount159 = data22.y0 - amount154;
      float amount160 = data22.z0 - amount154;
      float amount161 = data22.x0 + data22.w + amount154;
      float amount162 = data22.y0 + data22.h + amount154;
      float amount163 = data22.z0 + data22.d + amount154;
      int value21 = enabled13 ? data22.lu : data22.u0;
      int value22 = enabled13 ? data22.lv : data22.v0;
      int value23 = data22.w;
      int value24 = data22.h;
      int value25 = data22.d;
      return new CosmeticMesh.Data[]{
         new CosmeticMesh.Data(amount158, amount159, amount163, amount155, 0.0F, 0.0F, 0.0F, 0.0F, -amount157, 0.0F, -1.0F, 0.0F, value21 + value25, value22, value23, value25),
         new CosmeticMesh.Data(amount158, amount162, amount163, amount155, 0.0F, 0.0F, 0.0F, 0.0F, -amount157, 0.0F, 1.0F, 0.0F, value21 + value25 + value23, value22, value23, value25),
         new CosmeticMesh.Data(amount158, amount159, amount163, 0.0F, 0.0F, -amount157, 0.0F, amount156, 0.0F, -1.0F, 0.0F, 0.0F, value21, value22 + value25, value25, value24),
         new CosmeticMesh.Data(amount158, amount159, amount160, amount155, 0.0F, 0.0F, 0.0F, amount156, 0.0F, 0.0F, 0.0F, -1.0F, value21 + value25, value22 + value25, value23, value24),
         new CosmeticMesh.Data(amount161, amount159, amount160, 0.0F, 0.0F, amount157, 0.0F, amount156, 0.0F, 1.0F, 0.0F, 0.0F, value21 + value25 + value23, value22 + value25, value25, value24),
         new CosmeticMesh.Data(amount161, amount159, amount163, -amount155, 0.0F, 0.0F, 0.0F, amount156, 0.0F, 0.0F, 0.0F, 1.0F, value21 + 2 * value25 + value23, value22 + value25, value23, value24)
      };
   }

   static float[] a(int value26, float amount164, int value27) {
      amount164 = Math.min(amount164, value26 * 0.5F - 0.001F);
      float[] values10 = new float[2 * value27 + 2];

      for (int index13 = 0; index13 <= value27; index13++) {
         values10[index13] = amount164 * index13 / value27;
         values10[values10.length - 1 - index13] = value26 - amount164 * index13 / value27;
      }

      return values10;
   }

   static CosmeticMesh a_method17(boolean enabled14) {
      CosmeticMesh cosmeticMesh2 = new CosmeticMesh();

      for (int index14 = 0; index14 < 6; index14++) {
         CosmeticMesh.Entry entry4 = new CosmeticMesh.Entry();
         CosmeticMesh.Data2 data23 = a_method16(index14, enabled14);

         for (int index15 = 0; index15 < 2; index15++) {
            boolean enabled15 = index15 == 1;
            if (enabled15) {
               cosmeticMesh2.d[index14] = entry4.kr;
            }

            float amount165 = enabled15 ? data23.lift : 0.0F;
            CosmeticMesh.Data[] values11 = a(data23, amount165, enabled15);

            for (int index16 = 0; index16 < 6; index16++) {
               if (!enabled15 || !d(index14, index16)) {
                  a(entry4, values11[index16], enabled15, index14, enabled14, amount165);
               }
            }
         }

         cosmeticMesh2.a_recovered1[index14] = Arrays.copyOf(entry4.av, entry4.kr * 4 * 8);
         cosmeticMesh2.a_recovered2[index14] = Arrays.copyOf(entry4.c, entry4.kr);
         cosmeticMesh2.y[index14] = entry4.kr;
      }

      CosmeticMesh.Entry entry5 = new CosmeticMesh.Entry();
      a(entry5);
      cosmeticMesh2.bx = Arrays.copyOf(entry5.av, entry5.kr * 4 * 8);
      cosmeticMesh2.ar = Arrays.copyOf(entry5.c, entry5.kr);
      cosmeticMesh2.pz = entry5.kr;
      cosmeticMesh2.c = new float[entry5.kr * 4];

      for (int index17 = 0; index17 < entry5.kr * 4; index17++) {
         cosmeticMesh2.c[index17] = m(cosmeticMesh2.bx[index17 * 8 + 1]);
      }

      return cosmeticMesh2;
   }

   private static CosmeticMesh.Data2 a_method16(int value28, boolean enabled16) {
      return switch (value28) {
         case 0 -> new CosmeticMesh.Data2(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0, 0, 32, 0, 0.5F);
         case 1 -> new CosmeticMesh.Data2(-4.0F, 0.0F, -2.0F, 8, 12, 4, 16, 16, 16, 32, 0.25F);
         case 2 -> enabled16
            ? new CosmeticMesh.Data2(-2.0F, -2.0F, -2.0F, 3, 12, 4, 40, 16, 40, 32, 0.25F)
            : new CosmeticMesh.Data2(-3.0F, -2.0F, -2.0F, 4, 12, 4, 40, 16, 40, 32, 0.25F);
         case 3 -> new CosmeticMesh.Data2(-1.0F, -2.0F, -2.0F, enabled16 ? 3 : 4, 12, 4, 32, 48, 48, 48, 0.25F);
         case 4 -> new CosmeticMesh.Data2(-2.0F, 0.0F, -2.0F, 4, 12, 4, 0, 16, 0, 32, 0.25F);
         default -> new CosmeticMesh.Data2(-2.0F, 0.0F, -2.0F, 4, 12, 4, 16, 48, 0, 48, 0.25F);
      };
   }

   private static float a_method18(boolean enabled17) {
      return enabled17 ? 0.5F : 1.0F;
   }

   static float m(float amount166) {
      float amount167 = Math.max(0.0F, Math.min(1.0F, (0.9F - amount166) / 1.8F));
      return amount167 * amount167 * (3.0F - 2.0F * amount167);
   }

   private static void a(
      CosmeticMesh.Entry entry6, CosmeticMesh.Data data4, boolean enabled18, float amount168, float amount169, float amount170, float amount171, float amount172, float amount173, float amount174, int value29
   ) {
      float amount175 = (float)Math.sqrt(data4.ux * data4.ux + data4.uy * data4.uy + data4.uz * data4.uz);
      float amount176 = (float)Math.sqrt(data4.vx * data4.vx + data4.vy * data4.vy + data4.vz * data4.vz);
      float[] values12 = a(data4.tw, amount174 / amount175, value29);
      float[] values13 = a(data4.th, amount174 / amount176, value29);
      int value30 = a(data4.tu, data4.tv, data4.tw, data4.th, enabled18);
      float[] values14 = new float[6];

      for (int index18 = 0; index18 + 1 < values13.length; index18++) {
         for (int index19 = 0; index19 + 1 < values12.length; index19++) {
            entry6.u(value30);

            for (int index20 = 0; index20 < 4; index20++) {
               float amount177 = index20 != 1 && index20 != 2 ? values12[index19] : values12[index19 + 1];
               float amount178 = index20 >= 2 ? values13[index18 + 1] : values13[index18];
               float amount179 = data4.ox + amount177 * data4.ux + amount178 * data4.vx;
               float amount180 = data4.oy + amount177 * data4.uy + amount178 * data4.vy;
               float amount181 = data4.oz + amount177 * data4.uz + amount178 * data4.vz;
               a(amount179 - amount168, amount180 - amount169, amount181 - amount170, amount171, amount172, amount173, amount174, data4, values14);
               entry6.a(index20, amount168 + values14[0], amount169 + values14[1], amount170 + values14[2], values14[3], values14[4], values14[5], data4.tu + amount177, data4.tv + amount178);
            }

            entry6.kr++;
         }
      }
   }

   private record Data(
      float ox, float oy, float oz, float ux, float uy, float uz, float vx, float vy, float vz, float nx, float ny, float nz, int tu, int tv, int tw, int th
   ) {
   }

   private record Data2(float x0, float y0, float z0, int w, int h, int d, int u0, int v0, int lu, int lv, float lift) {
   }

   private static final class Entry {
      int kr;
      int[] c;
      float[] av = new float[4096];

      void a(int value31, float amount182, float amount183, float amount184, float amount185, float amount186, float amount187, float amount188, float amount189) {
         int value32 = (this.kr * 4 + value31) * 8;
         this.av[value32] = amount182;
         this.av[value32 + 1] = amount183;
         this.av[value32 + 2] = amount184;
         this.av[value32 + 3] = amount185;
         this.av[value32 + 4] = amount186;
         this.av[value32 + 5] = amount187;
         this.av[value32 + 6] = amount188;
         this.av[value32 + 7] = amount189;
      }

      private Entry() {
         this.c = new int[128];
      }

      void u(int value33) {
         if (this.kr + 1 > this.c.length) {
            this.av = Arrays.copyOf(this.av, this.av.length * 2);
            this.c = Arrays.copyOf(this.c, this.c.length * 2);
         }

         this.c[this.kr] = value33;
      }
   }
}
