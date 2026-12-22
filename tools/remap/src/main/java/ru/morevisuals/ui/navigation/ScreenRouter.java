package ru.morevisuals.ui.navigation;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.cosmetics.wardrobe.WardrobeScreen;
import ru.morevisuals.ui.settings.SettingsScreen;

public final class ScreenRouter {
   private static @Nullable FeatureCategory d;

   public static Screen a(@Nullable Screen screen2) {
      return b(screen2);
   }

   private static boolean bt() {
      MinecraftClient instance = MinecraftClient.getInstance();
      return instance.world != null && instance.player != null;
   }

   public static void d(FeatureCategory featureCategory) {
      d = featureCategory;
   }

   private ScreenRouter() {
   }

   public static Screen a(@Nullable Screen screen3, String text) {
      return SettingsScreen.a(screen3, text);
   }

   public static Screen a(@Nullable Screen screen4, FeatureCategory featureCategory2) {
      return featureCategory2 == FeatureCategory.COSMETICS && bt() ? new WardrobeScreen(screen4) : new SettingsScreen(screen4, featureCategory2);
   }

   public static Screen b(@Nullable Screen screen5) {
      FeatureCategory featureCategory3 = d;
      return featureCategory3 != null && (featureCategory3 != FeatureCategory.COSMETICS || !bt()) ? new SettingsScreen(screen5, featureCategory3) : new SettingsScreen(screen5);
   }
}
