package uwukozhurok.daamky.visibility;

public final class VoxelRaycast {
   public static int r;

   private static double a(double amount, double amount2, int value) {
      return amount == 0.0 ? Double.POSITIVE_INFINITY : (amount > 0.0 ? value + 1 - amount2 : amount2 - value) / Math.abs(amount);
   }

   private VoxelRaycast() {
   }

   public static boolean a(double amount3, double amount4, double amount5, double amount6, double amount7, double amount8, VoxelRaycast.Handler handler, int value2) {
      double amount9 = amount6 - amount3;
      double amount10 = amount7 - amount4;
      double amount11 = amount8 - amount5;
      int value3 = a(amount3);
      int value4 = a(amount4);
      int value5 = a(amount5);
      int value6 = a(amount6);
      int value7 = a(amount7);
      int value8 = a(amount8);
      int value9 = amount9 > 0.0 ? 1 : -1;
      int value10 = amount10 > 0.0 ? 1 : -1;
      int value11 = amount11 > 0.0 ? 1 : -1;
      double amount12 = amount9 == 0.0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / amount9);
      double amount13 = amount10 == 0.0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / amount10);
      double amount14 = amount11 == 0.0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / amount11);
      double amount15 = a(amount9, amount3, value3);
      double amount16 = a(amount10, amount4, value4);
      double amount17 = a(amount11, amount5, value5);
      int value12 = 0;

      while (value3 != value6 || value4 != value7 || value5 != value8) {
         if (Math.min(amount15, Math.min(amount16, amount17)) > 1.0) {
            r = value12;
            return true;
         }

         if (++value12 > value2) {
            r = value12;
            return true;
         }

         if (amount15 < amount16 && amount15 < amount17) {
            value3 += value9;
            amount15 += amount12;
         } else if (amount16 < amount17) {
            value4 += value10;
            amount16 += amount13;
         } else {
            value5 += value11;
            amount17 += amount14;
         }

         if ((value3 != value6 || value4 != value7 || value5 != value8) && handler.a(value3, value4, value5)) {
            r = value12;
            return false;
         }
      }

      r = value12;
      return true;
   }

   static int a(double amount18) {
      int value13 = (int)amount18;
      return amount18 < value13 ? value13 - 1 : value13;
   }

   @FunctionalInterface
   public interface Handler {
      boolean a(int value14, int value15, int value16);
   }
}
