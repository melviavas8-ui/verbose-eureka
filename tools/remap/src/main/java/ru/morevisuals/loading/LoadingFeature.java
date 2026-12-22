package ru.morevisuals.loading;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.util.Util;
import ru.morevisuals.menu.SpaceBackground;
import ru.morevisuals.menu.MainMenuScreen;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontManager;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;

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
      MvHooks.loadingOverlay = (splashOverlay, context, value, value2, amount) -> false;
      MvHooks.loadingScreen = (screen2, context2, value3, value4, amount2) -> false;
   }

   public LoadingFeature() {
      super(
         FeatureDescriptor.b("ui.loading")
            .a(FeatureCategory.INTERFACE)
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
      ak = Util.getMeasuringTimeMs();
      MvHooks.loadingOverlay = LoadingOverlayRenderer::d;
      MvHooks.loadingScreen = LoadingOverlayRenderer::a;
      if (!be) {
         be = true;
         ClientTickEvents.END_CLIENT_TICK.register((EndTick)client2 -> {
            long time = LoadingTips.c();
            if (time != 0L && time != ar && Util.getMeasuringTimeMs() - time >= 3000L) {
               if (!(client2.currentScreen instanceof MainMenuScreen) && client2.getOverlay() == null) {
                  ar = time;
                  SpaceBackground.ci();
               }
            }
         });
      }
   }
}
