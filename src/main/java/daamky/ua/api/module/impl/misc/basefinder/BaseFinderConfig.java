package daamky.ua.api.module.impl.misc.basefinder;

/** Values of the BaseFinder module settings, read by the engine. Filled from the module every tick. */
public final class BaseFinderConfig {
   public static boolean emerald = false;
   public static int durabilityPercent = 5;
   public static int eatSaturation = 5;
   public static Boolean drinkSpeed = Boolean.TRUE;
   public static Boolean drinkInvis = Boolean.TRUE;
   public static int leaveHp = 10;
   /** null = dig at the height where the bot was started. */
   public static Integer digHeight = null;
   public static String intersectPhrase = "";
   public static boolean chat = true;
   public static boolean notifyFinds = true;
   /** Bit mask over BaseFinderScan.Kind ordinals. */
   public static int findMask = 0x3F;

   private BaseFinderConfig() {
   }
}
