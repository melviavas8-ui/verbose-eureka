package uwukozhurok.daamky.core;

public final class ClientSettings {
   public static volatile float db = 1.0F;
   public static volatile boolean bc;
   public static volatile boolean ca;
   public static volatile float tw = 1.0F;
   public static volatile boolean t;
   public static volatile ClientSettings.Mode a = ClientSettings.Mode.NORMAL;
   private static final long[] f = new long[3];
   private static int qe;
   public static volatile int lh;
   public static volatile boolean em;

   public static float r(float amount) {
      return em ? Math.min(amount * 0.25F, 0.18F) : amount;
   }

   private ClientSettings() {
   }

   public static void hb() {
      db = 1.0F;
      tw = 1.0F;
      t = false;
      bc = false;
      em = false;
      ca = false;
      a = ClientSettings.Mode.NORMAL;
   }

   public static synchronized boolean d() {
      if (!em) {
         return true;
      }

      long timestamp = System.nanoTime();
      long time = f[qe];
      if (time != 0L && timestamp - time < 1000000000L) {
         return false;
      }

      f[qe] = timestamp;
      qe = (qe + 1) % f.length;
      return true;
   }

   public enum Mode {
      NORMAL,
      PROTAN,
      DEUTAN,
      TRITAN;
   }
}
