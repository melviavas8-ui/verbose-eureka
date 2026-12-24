package uwukozhurok.daamky.loading;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.util.Util;
import uwukozhurok.daamky.menu.SpaceBackground;
import uwukozhurok.daamky.menu.MainMenuScreen;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontManager;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;

public final class LoadingFeature extends Feature {
   public static final String bh = "ui.loading";
   private static long ar;
   private static volatile long ak = Long.MAX_VALUE;
   private static final long cp = 3000L;
   private static boolean be;

   static long g() {
      return ak;
   }

   @Override
   protected void ah() {
      QjangleHooks.loadingOverlay = (splashOverlay, context, value, value2, amount) -> false;
      QjangleHooks.loadingScreen = (screen2, context2, value3, value4, amount2) -> false;
   }

   public LoadingFeature() {
      super(
         FeatureDescriptor.b("ui.loading")
            .a(FeatureCategory.MISC)
            .a("drop")
            .a(0, 1)
            .b(false)
            .c("загрузка", "экран загрузки", "подключение", "loading", "loading screen", "connecting")
            .a(true)
            .a()
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      FontManager.a(FontFace.GOLOS_400, FontFace.GOLOS_500, FontFace.GOLOS_700, FontFace.UNBOUNDED_800, FontFace.MONO_700);
      ak = Util.getMillis();
      QjangleHooks.loadingOverlay = LoadingOverlayRenderer::d;
      QjangleHooks.loadingScreen = LoadingOverlayRenderer::a;
      if (!be) {
         be = true;
         ClientTickEvents.END_CLIENT_TICK.register((EndTick)client2 -> {
            long time = LoadingTips.c();
            if (time != 0L && time != ar && Util.getMillis() - time >= 3000L) {
               if (!(client2.screen instanceof MainMenuScreen) && client2.getOverlay() == null) {
                  ar = time;
                  SpaceBackground.ci();
               }
            }
         });
      }
   }
}
