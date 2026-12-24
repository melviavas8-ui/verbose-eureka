package uwukozhurok.daamky.performance;

import org.jspecify.annotations.Nullable;

public final class CpuTimer {
   private double o = -1.0;
   public static final int el = -3;
   public static final int ma = -2;
   public final String bq;
   final int mf;
   public static final int gk = -1;
   final @Nullable ProfilingStage a;
   private int dm;

   void b(double amount) {
      this.o = this.o < 0.0 ? amount : this.o * 0.6999999999999998 + amount * 0.30000000000000004;
      this.dm++;
   }

   public double c() {
      return this.o;
   }

   public CpuTimer(String text, int value, @Nullable ProfilingStage profilingStage) {
      this.bq = text;
      this.mf = value;
      this.a = profilingStage;
   }

   public int g() {
      return this.dm;
   }

   public void bi() {
      GpuTimer.a_recovered1.b(this);
   }

   public void hr() {
      GpuTimer.a_recovered1.a_method169(this);
   }

   public boolean ce() {
      return GpuTimer.a_recovered1.a_method168(this);
   }
}
