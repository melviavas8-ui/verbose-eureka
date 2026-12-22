package ru.morevisuals.loader;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ZakoBridge {
   public static final String ct = "zakoopt.all";
   private static final Logger q = LoggerFactory.getLogger("morevisuals");
   private static boolean eq;

   private ZakoBridge() {
   }

   public static boolean present() {
      return FabricLoader.getInstance().isModLoaded("zakoopt");
   }

   static void fe() {
      if (!eq) {
         eq = true;
         if (present()) {
            try {
               Class class2 = Class.forName("zako.opt.ZakoOptConfig");
               class2.getField("welcomed").setBoolean(null, true);
               Object result = Class.forName("zako.opt.feature.Features").getField("UPDATE_CHECK").get(null);
               result.getClass().getField("value").setBoolean(result, false);
            } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
               q.warn("ZakoOpt changed: its welcome and update check are left as they are ({})", exception.toString());
            }
         }
      }
   }
}
