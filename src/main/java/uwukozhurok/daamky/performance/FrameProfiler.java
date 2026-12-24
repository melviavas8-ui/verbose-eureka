package uwukozhurok.daamky.performance;

import java.util.Arrays;
import java.util.function.LongSupplier;

public final class FrameProfiler {
   public static final int fi = 64;
   public static final int hf = 0;
   public static final int fr = 250;
   public static final int wb = 8;
   public static final int hj = 40;
   public static final int wh = 240;
   private static final int jy = 8;
   private static final int cs = 16;
   private static final long de = 250000000L;
   private final LongSupplier a_recovered1;
   private final String[] a_recovered2 = new String[64];
   private final FrameProfiler.Mode[] b_recovered1 = new FrameProfiler.Mode[64];
   private int sk;
   private final int[] ak_recovered1 = new int[16];
   private final ProfilingStage[] c_recovered1 = new ProfilingStage[16];
   private int vc;
   private long bw;
   private final long[] l = new long[64];
   private final long[] c_recovered2 = new long[ProfilingStage.md];
   private final long[] g = new long[64];
   private long bl;
   private long ej;
   private boolean r;
   private final long[] d_recovered1 = new long[8];
   private final float[][] b_recovered2 = new float[8][64];
   private final float[] bu = new float[8];
   private static final int ak_recovered2 = 9;
   private final long[][] c_recovered3 = new long[9][64];
   private final long[][] a_recovered3 = new long[9][ProfilingStage.md];
   private final double[][] c_recovered4 = new double[9][64];
   private final double[][] a_recovered4 = new double[9][ProfilingStage.md];
   private final long[][] d_recovered2 = new long[9][64];
   private final int[] au;
   private int yk;
   private final long[] j;
   private final float[] an;
   private final float[] af;
   private int hw;
   private int ra;
   private final long[] h_recovered1;
   private final float[] bn;
   private int il;
   private int yf;
   private final float[] x;
   private final long[] i;
   private final int[] ao = new int[9];
   private int gp;
   private int ch;
   private final float[] w;
   private final float[] bd_recovered1;
   private float bd_recovered2;
   private int pk;
   private final float[][] d_recovered3;
   private int lr;
   private final float[] bf;
   private final float[][] h_recovered2;

   public FrameProfiler(LongSupplier longSupplier) {
      this.au = new int[9];
      this.h_recovered1 = new long[9];
      this.j = new long[9];
      this.w = new float[64];
      this.x = new float[64];
      this.an = new float[ProfilingStage.md];
      this.bf = new float[ProfilingStage.md];
      this.i = new long[64];
      this.h_recovered2 = new float[64][40];
      this.d_recovered3 = new float[64][40];
      this.bn = new float[240];
      this.bd_recovered1 = new float[240];
      this.af = new float[240];
      this.a_recovered1 = longSupplier;
      this.a("core", FrameProfiler.Mode.SYSTEM);
      Arrays.fill(this.d_recovered1, -1L);
   }

   public int a(String text, FrameProfiler.Mode mode) {
      int value = this.c(text);
      if (value >= 0) {
         return value;
      }

      if (this.sk >= 64) {
         return 0;
      }

      this.a_recovered2[this.sk] = text;
      this.b_recovered1[this.sk] = mode;
      return this.sk++;
   }

   public int c(String text2) {
      for (int index = 0; index < this.sk; index++) {
         if (this.a_recovered2[index].equals(text2)) {
            return index;
         }
      }

      return -1;
   }

   public int ca() {
      return this.sk;
   }

   public String e(int value2) {
      return this.a_recovered2[value2];
   }

   public FrameProfiler.Mode a_method176(int value3) {
      return this.b_recovered1[value3];
   }

   public void b(int value4, ProfilingStage profilingStage) {
      long asLong = this.a_recovered1.getAsLong();
      if (this.vc > 0) {
         this.a(this.bv(), this.c_recovered1[this.bn()], asLong - this.bw);
      }

      if (this.vc < 16) {
         this.ak_recovered1[this.vc] = value4 >= 0 && value4 < this.sk ? value4 : 0;
         this.c_recovered1[this.vc] = profilingStage;
      }

      this.vc++;
      this.bw = asLong;
   }

   public void hs() {
      if (this.vc != 0) {
         long asLong2 = this.a_recovered1.getAsLong();
         this.a(this.bv(), this.c_recovered1[this.bn()], asLong2 - this.bw);
         this.vc--;
         this.bw = asLong2;
      }
   }

   public void bj() {
      while (this.vc > 0) {
         this.hs();
      }
   }

   public int cb() {
      return this.vc == 0 ? -1 : this.bv();
   }

   public ProfilingStage a() {
      return this.vc == 0 ? null : this.c_recovered1[this.bn()];
   }

   public int av() {
      return this.vc;
   }

   private int bn() {
      return Math.min(this.vc, 16) - 1;
   }

   private int bv() {
      return this.ak_recovered1[this.bn()];
   }

   private void a(int value5, ProfilingStage profilingStage2, long time) {
      if (time > 0L) {
         this.l[value5] = this.l[value5] + time;
         this.c_recovered2[profilingStage2.ordinal()] += time;
      }
   }

   public int ai() {
      return this.pk;
   }

   public float u(float amount) {
      if (this.yf == 0) {
         return 0.0F;
      }

      for (int index2 = 0; index2 < this.yf; index2++) {
         this.af[index2] = this.bn[index2];
      }

      Arrays.sort(this.af, 0, this.yf);
      int value6 = Math.max(0, Math.min(this.yf - 1, (int)Math.ceil(amount * this.yf) - 1));
      return this.af[value6];
   }

   public float b(int value7) {
      return this.w[value7];
   }

   public float b(ProfilingStage profilingStage3) {
      return this.an[profilingStage3.ordinal()];
   }

   public float g(int value8) {
      return this.pk > 0 ? this.x[value8] : -1.0F;
   }

   public void d(float amount2) {
      if (amount2 > 0.0F) {
         int value9 = this.cb();
         int value10 = (int)(this.bl % 8L);
         this.b_recovered2[value10][value9 < 0 ? 0 : value9] = this.b_recovered2[value10][value9 < 0 ? 0 : value9] + amount2;
         this.bu[value10] = this.bu[value10] + amount2;
      }
   }

   public long d_method178() {
      return this.bl;
   }

   public void o(int value11) {
      int value12 = this.cb();
      if (value11 >= 0 && value11 < this.sk) {
         this.g[value11] = this.g[value11] | 1L << (value12 < 0 ? 0 : value12);
      }
   }

   public long a_method177(int value13) {
      return this.i[value13];
   }

   public void a(long time2, ProfilingStage profilingStage4, double amount3) {
      if (amount3 >= 0.0) {
         int value14 = (int)(time2 % 8L);
         if (time2 >= 0L && this.d_recovered1[value14] == time2 && !(this.bu[value14] <= 0.0F)) {
            float[] values = this.b_recovered2[value14];
            float amount4 = this.bu[value14];

            for (int index3 = 0; index3 < this.sk; index3++) {
               if (values[index3] > 0.0F) {
                  this.a(index3, profilingStage4, amount3 * (values[index3] / amount4));
               }
            }
         } else {
            this.a(0, profilingStage4, amount3);
         }
      }
   }

   public void gg() {
      long asLong3 = this.a_recovered1.getAsLong();
      if (this.r) {
         long time3 = 0L;

         for (int index4 = 0; index4 < this.sk; index4++) {
            long time4 = this.l[index4];
            if (time4 != 0L) {
               this.c_recovered3[this.yk][index4] = this.c_recovered3[this.yk][index4] + time4;
               time3 += time4;
               this.l[index4] = 0L;
            }

            if (this.g[index4] != 0L) {
               this.d_recovered2[this.yk][index4] = this.d_recovered2[this.yk][index4] | this.g[index4];
               this.g[index4] = 0L;
            }
         }

         for (int index5 = 0; index5 < ProfilingStage.md; index5++) {
            this.a_recovered3[this.yk][index5] = this.a_recovered3[this.yk][index5] + this.c_recovered2[index5];
            this.c_recovered2[index5] = 0L;
         }

         this.ao[this.yk]++;
         this.bn[this.hw] = (float)(asLong3 - this.ej) / 1000000.0F;
         this.bd_recovered1[this.hw] = (float)time3 / 1000000.0F;
         this.hw = (this.hw + 1) % 240;
         if (this.yf < 240) {
            this.yf++;
         }

         if (asLong3 - this.h_recovered1[this.yk] >= 250000000L) {
            this.d(asLong3);
         }
      } else {
         this.h_recovered1[this.yk] = asLong3;
         this.r = true;
      }

      this.ej = asLong3;
      this.bl++;
      int value15 = (int)(this.bl % 8L);
      this.d_recovered1[value15] = this.bl;
      Arrays.fill(this.b_recovered2[value15], 0, this.sk, 0.0F);
      this.bu[value15] = 0.0F;
   }

   public void a(int value16, ProfilingStage profilingStage5, double amount5) {
      if (amount5 >= 0.0 && value16 >= 0 && value16 < this.sk) {
         this.c_recovered4[this.yk][value16] = this.c_recovered4[this.yk][value16] + amount5;
         this.a_recovered4[this.yk][profilingStage5.ordinal()] += amount5;
      }
   }

   public void d_method179() {
      this.au[this.yk]++;
   }

   public int a(int value17, float[] values2) {
      int value18 = Math.min(this.il, values2.length);

      for (int index6 = 0; index6 < value18; index6++) {
         int value19 = (this.ra - value18 + index6 + 40) % 40;
         values2[index6] = this.h_recovered2[value17][value19] + Math.max(0.0F, this.d_recovered3[value17][value19]);
      }

      return value18;
   }

   public int l() {
      return this.lr;
   }

   public void ih() {
      this.vc = 0;
      Arrays.fill(this.l, 0L);
      Arrays.fill(this.c_recovered2, 0L);
      Arrays.fill(this.g, 0L);

      for (int index7 = 0; index7 < 9; index7++) {
         Arrays.fill(this.c_recovered3[index7], 0L);
         Arrays.fill(this.a_recovered3[index7], 0L);
         Arrays.fill(this.c_recovered4[index7], 0.0);
         Arrays.fill(this.a_recovered4[index7], 0.0);
         Arrays.fill(this.d_recovered2[index7], 0L);
         this.ao[index7] = 0;
         this.au[index7] = 0;
         this.h_recovered1[index7] = 0L;
         this.j[index7] = 0L;
      }

      this.ch = 0;
      this.yk = 0;
      this.ra = 0;
      this.il = 0;
      this.hw = 0;
      this.yf = 0;
      this.ej = 0L;
      this.r = false;
      Arrays.fill(this.d_recovered1, -1L);
      this.bk();
   }

   private void bk() {
      int value20 = 0;
      int value21 = 0;
      long time5 = 0L;
      Arrays.fill(this.i, 0L);
      Arrays.fill(this.w, 0.0F);
      Arrays.fill(this.x, 0.0F);
      Arrays.fill(this.an, 0.0F);
      Arrays.fill(this.bf, 0.0F);

      for (int index8 = 1; index8 <= this.ch; index8++) {
         int value22 = (this.yk - index8 + 9) % 9;
         value20 += this.ao[value22];
         value21 += this.au[value22];
         time5 += this.j[value22] - this.h_recovered1[value22];

         for (int index9 = 0; index9 < this.sk; index9++) {
            this.w[index9] = this.w[index9] + (float)this.c_recovered3[value22][index9] / 1000000.0F;
            this.x[index9] = this.x[index9] + (float)this.c_recovered4[value22][index9];
            this.i[index9] = this.i[index9] | this.d_recovered2[value22][index9];
         }

         for (int index10 = 0; index10 < ProfilingStage.md; index10++) {
            this.an[index10] = this.an[index10] + (float)this.a_recovered3[value22][index10] / 1000000.0F;
            this.bf[index10] = this.bf[index10] + (float)this.a_recovered4[value22][index10];
         }
      }

      for (int index11 = 0; index11 < this.sk; index11++) {
         this.w[index11] = value20 > 0 ? this.w[index11] / value20 : 0.0F;
         this.x[index11] = value21 > 0 ? this.x[index11] / value21 : -1.0F;
      }

      for (int index12 = 0; index12 < ProfilingStage.md; index12++) {
         this.an[index12] = value20 > 0 ? this.an[index12] / value20 : 0.0F;
         this.bf[index12] = value21 > 0 ? this.bf[index12] / value21 : -1.0F;
      }

      this.gp = value20;
      this.pk = value21;
      this.bd_recovered2 = (float)time5 / 1.0E9F;
   }

   public float a(ProfilingStage profilingStage6) {
      return this.pk > 0 ? this.bf[profilingStage6.ordinal()] : -1.0F;
   }

   public int bt() {
      return this.gp;
   }

   public float aw() {
      return this.bd_recovered2 > 0.0F ? this.gp / this.bd_recovered2 : 0.0F;
   }

   private void d(long time6) {
      int value23 = this.yk;
      this.j[value23] = time6;
      int value24 = this.ao[value23];
      int value25 = this.au[value23];

      for (int index13 = 0; index13 < this.sk; index13++) {
         this.h_recovered2[index13][this.ra] = value24 > 0 ? (float)this.c_recovered3[value23][index13] / 1000000.0F / value24 : 0.0F;
         this.d_recovered3[index13][this.ra] = value25 > 0 ? (float)(this.c_recovered4[value23][index13] / value25) : -1.0F;
      }

      this.ra = (this.ra + 1) % 40;
      if (this.il < 40) {
         this.il++;
      }

      if (this.ch < 8) {
         this.ch++;
      }

      this.lr++;
      this.yk = (this.yk + 1) % 9;
      Arrays.fill(this.c_recovered3[this.yk], 0L);
      Arrays.fill(this.a_recovered3[this.yk], 0L);
      Arrays.fill(this.c_recovered4[this.yk], 0.0);
      Arrays.fill(this.a_recovered4[this.yk], 0.0);
      Arrays.fill(this.d_recovered2[this.yk], 0L);
      this.ao[this.yk] = 0;
      this.au[this.yk] = 0;
      this.h_recovered1[this.yk] = time6;
      this.j[this.yk] = 0L;
      this.bk();
   }

   public boolean dg() {
      return this.ch > 0;
   }

   public int a(float[] values3, float[] values4) {
      int value26 = Math.min(this.yf, values3.length);

      for (int index14 = 0; index14 < value26; index14++) {
         int value27 = (this.hw - value26 + index14 + 240) % 240;
         values3[index14] = this.bn[value27];
         if (values4 != null && index14 < values4.length) {
            values4[index14] = this.bd_recovered1[value27];
         }
      }

      return value26;
   }

   public enum Mode {
      FEATURE,
      SYSTEM,
      SHARED;
   }
}
