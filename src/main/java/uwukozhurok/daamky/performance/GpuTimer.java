package uwukozhurok.daamky.performance;

import com.mojang.blaze3d.systems.GpuQuery;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.OptionalLong;
import org.jspecify.annotations.Nullable;

public final class GpuTimer {
   static final GpuTimer.Handler b_recovered1 = new GpuTimer.Handler() {
      @Override
      public long a(Object result) {
         OptionalLong value = ((GpuQuery)result).getValue();
         return value.isPresent() ? value.getAsLong() : -1L;
      }

      @Override
      public void c(Object result2) {
         ((GpuQuery)result2).close();
      }

      @Override
      public @Nullable Object b() {
         try {
            return RenderSystem.getDevice().createCommandEncoder().timerQueryBegin();
         } catch (IllegalStateException illegalStateException) {
            return null;
         }
      }

      @Override
      public void b(Object result3) {
         RenderSystem.getDevice().createCommandEncoder().timerQueryEnd((GpuQuery)result3);
      }
   };
   public static final GpuTimer a_recovered1 = new GpuTimer(RenderBudget.c, b_recovered1);
   private static final int nf = 128;
   private static final long o = 600000000L;
   private static final long a_recovered2 = 3000000000L;
   private final FrameProfiler b_recovered2;
   private final GpuTimer.Handler a_recovered3;
   private final int ll;
   private final CpuTimer[] a_recovered4;
   private long cr_recovered1;
   private int cv;
   private long cb;
   private final double[] j;
   private @Nullable CpuTimer d_recovered1;
   private final boolean[] b_recovered3;
   private boolean eh;
   private int ze;
   private final Object[] a_recovered5;
   private long ba;
   private boolean ar;
   private int ob;
   private boolean cr_recovered2;
   private int uh = -1;
   private final ProfilingStage[] d_recovered2;
   private int bu;
   private long et;
   private @Nullable Object c;
   private final int[] bd;
   private int mb;
   private ProfilingStage b_recovered4;
   private final long[] a_recovered6;
   private int sa;

   boolean a_method168(CpuTimer cpuTimer) {
      return this.d_recovered1 == cpuTimer;
   }

   GpuTimer(FrameProfiler frameProfiler, GpuTimer.Handler handler) {
      this.a_recovered5 = new Object[128];
      this.a_recovered4 = new CpuTimer[128];
      this.bd = new int[128];
      this.d_recovered2 = new ProfilingStage[128];
      this.a_recovered6 = new long[128];
      this.j = new double[128];
      this.b_recovered3 = new boolean[128];
      this.b_recovered4 = ProfilingStage.GUI_RENDER;
      this.et = -1L;
      this.ob = 625341585;
      this.cr_recovered1 = -4611686018427387904L;
      this.b_recovered2 = frameProfiler;
      this.a_recovered3 = handler;
      this.ll = frameProfiler.a("system.budget", FrameProfiler.Mode.FEATURE);
   }

   void eu() {
      if (this.d_recovered1 == RenderBudget.g) {
         this.b(RenderBudget.g);
      }
   }

   void b(CpuTimer cpuTimer2) {
      if (this.c != null && this.d_recovered1 == cpuTimer2) {
         this.b_recovered2.b(this.ll, this.b_recovered4);
         this.a_recovered3.b(this.c);
         this.b_recovered2.hs();
         int value2 = (this.cv + this.sa) % 128;
         this.a_recovered5[value2] = this.c;
         this.a_recovered4[value2] = cpuTimer2;
         this.bd[value2] = this.bu;
         this.d_recovered2[value2] = this.b_recovered4;
         this.a_recovered6[value2] = this.et;
         this.j[value2] = 0.0;
         this.b_recovered3[value2] = false;
         this.sa++;
         this.mb++;
         this.c = null;
         this.d_recovered1 = null;
      }
   }

   private void m(int value3) {
      CpuTimer cpuTimer3 = this.a_recovered4[value3];
      double amount = this.j[value3];
      cpuTimer3.b(amount);
      int value4 = this.bd[value3];
      if (value4 == -3) {
         this.b_recovered2.a(this.a_recovered6[value3], this.d_recovered2[value3], amount);
      } else if (value4 >= 0) {
         this.b_recovered2.a(value4, this.d_recovered2[value3], amount);
      }
   }

   void a(long time, long time2) {
      if (this.c != null) {
         this.a_recovered3.b(this.c);
         this.a_recovered3.c(this.c);
         this.c = null;
         this.d_recovered1 = null;
         this.ar = true;
      }

      if (this.et >= 0L && this.eh) {
         if (this.ar) {
            for (int index = 0; index < this.mb; index++) {
               this.b_recovered3[(this.cv + this.sa - 1 - index) % 128] = true;
            }
         } else if (this.mb == 0) {
            this.ax();
         }
      }

      this.gi();
      this.et = time;
      this.ar = false;
      this.mb = 0;
      this.eh = this.cr_recovered2 && (this.uh >= 0 ? this.uh == 1 : this.a_method171(time2));
   }

   void a_method169(CpuTimer cpuTimer4) {
      if (this.eh && !this.ar && this.c == null) {
         if (this.sa >= 128) {
            this.ar = true;
         } else {
            int value5 = cpuTimer4.mf;
            if (value5 == -1) {
               value5 = this.b_recovered2.cb();
               if (value5 < 0) {
                  value5 = 0;
               }
            }

            ProfilingStage profilingStage = cpuTimer4.a;
            if (profilingStage == null) {
               profilingStage = this.b_recovered2.a() != null ? this.b_recovered2.a() : ProfilingStage.GUI_RENDER;
            }

            this.b_recovered2.b(this.ll, profilingStage);
            Object result4 = this.a_recovered3.b();
            this.b_recovered2.hs();
            if (result4 == null) {
               this.ar = true;
               this.cr_recovered1 = System.nanoTime();
            } else {
               this.c = result4;
               this.d_recovered1 = cpuTimer4;
               this.bu = value5;
               this.b_recovered4 = profilingStage;
            }
         }
      }
   }

   public void a_method170(long time3) {
      this.ba = time3 + 600000000L;
   }

   public boolean b(long time4) {
      return time4 - this.cr_recovered1 < 3000000000L;
   }

   void b(boolean enabled) {
      this.uh = enabled ? 1 : -1;
   }

   private void gi() {
      while (this.ze < this.sa) {
         int value6 = (this.cv + this.ze) % 128;
         long time5 = this.a_recovered3.a(this.a_recovered5[value6]);
         if (time5 >= 0L) {
            this.j[value6] = time5 / 1000000.0;
            if (this.j[value6] > 250.0) {
               this.b_recovered3[value6] = true;
            }

            this.a_recovered3.c(this.a_recovered5[value6]);
            this.a_recovered5[value6] = null;
            this.ze++;
            continue;
         }
         break;
      }

      while (this.sa > 0) {
         long time6 = this.a_recovered6[this.cv];
         int value7 = 0;

         while (value7 < this.sa && this.a_recovered6[(this.cv + value7) % 128] == time6) {
            value7++;
         }

         if (value7 > this.ze) {
            break;
         }

         boolean enabled2 = false;

         for (int index2 = 0; index2 < value7; index2++) {
            enabled2 |= this.b_recovered3[(this.cv + index2) % 128];
         }

         if (!enabled2) {
            for (int index3 = 0; index3 < value7; index3++) {
               this.m((this.cv + index3) % 128);
            }

            this.ax();
         }

         for (int index4 = 0; index4 < value7; index4++) {
            this.a_recovered4[(this.cv + index4) % 128] = null;
         }

         this.cv = (this.cv + value7) % 128;
         this.sa -= value7;
         this.ze -= value7;
      }
   }

   public long e() {
      return this.cb;
   }

   void j(boolean enabled3) {
      if (this.eh) {
         if (enabled3) {
            if (this.d_recovered1 != RenderBudget.g) {
               this.a_method169(RenderBudget.g);
            }
         } else if (this.d_recovered1 == RenderBudget.g) {
            this.b(RenderBudget.g);
         }
      }
   }

   void gq() {
      this.cr_recovered2 = false;
      this.eh = false;
      if (this.c != null) {
         this.a_recovered3.b(this.c);
         this.a_recovered3.c(this.c);
         this.c = null;
         this.d_recovered1 = null;
      }

      for (int index5 = 0; index5 < this.sa; index5++) {
         int value8 = (this.cv + index5) % 128;
         if (this.a_recovered5[value8] != null) {
            this.a_recovered3.c(this.a_recovered5[value8]);
         }

         this.a_recovered5[value8] = null;
         this.a_recovered4[value8] = null;
      }

      this.cv = this.sa = this.ze = 0;
      this.mb = 0;
      this.et = -1L;
   }

   private void ax() {
      this.b_recovered2.d_method179();
      this.cb++;
   }

   private boolean a_method171(long time7) {
      int value9 = this.ob;
      value9 ^= value9 << 13;
      value9 ^= value9 >>> 17;
      value9 ^= value9 << 5;
      this.ob = value9;
      int value10 = time7 < this.ba ? 1 : 7;
      return (value9 >>> 24 & value10) == 0;
   }

   void fb() {
      this.cr_recovered2 = true;
   }

   interface Handler {
      long a(Object result5);

      void b(Object result6);

      void c(Object result7);

      @Nullable Object b();
   }
}
