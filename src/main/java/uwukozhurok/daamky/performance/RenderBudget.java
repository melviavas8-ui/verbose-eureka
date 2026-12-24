package uwukozhurok.daamky.performance;

public final class RenderBudget {
   public static final FrameProfiler c = new FrameProfiler(System::nanoTime);
   public static final int xw = 0;
   public static final int np = RenderBudget.c.a("glass", FrameProfiler.Mode.SHARED);
   public static final int km = RenderBudget.c.a("particles", FrameProfiler.Mode.SHARED);
   public static final int fz = RenderBudget.c.a("atelier", FrameProfiler.Mode.SYSTEM);
   private static boolean cg;
   public static final int vt = RenderBudget.c.a("system.budget", FrameProfiler.Mode.FEATURE);
   public static final CpuTimer g = new CpuTimer("gui", -3, ProfilingStage.GUI_RENDER);

   public static boolean cq() {
      return cg;
   }

   static void c() {
      if (cg) {
         long timestamp = System.nanoTime();
         c.bj();
         c.b(vt, ProfilingStage.FRAME_BEGIN);

         try {
            c.gg();
            GpuTimer.a_recovered1.a(c.d_method178(), timestamp);
         } finally {
            c.hs();
         }
      }
   }

   public static int b(String text) {
      return c.a(text, FrameProfiler.Mode.FEATURE);
   }

   public static void ht() {
      if (cg) {
         c.hs();
      }
   }

   static void is() {
      if (!cg) {
         c.ih();
         GpuTimer.a_recovered1.fb();
         cg = true;
      }
   }

   private RenderBudget() {
   }

   public static void l(float amount) {
      if (cg) {
         c.d(amount);
      }
   }

   static void fy() {
      if (cg) {
         cg = false;
         GpuTimer.a_recovered1.gq();
         c.ih();
      }
   }

   public static void a(int value, ProfilingStage profilingStage) {
      if (cg) {
         c.b(value, profilingStage);
      }
   }

   public static int bs() {
      int value2 = cg ? c.cb() : -1;
      return value2 < 0 ? 0 : value2;
   }

   public static void j(int value3) {
      if (cg) {
         c.o(value3);
      }
   }
}
