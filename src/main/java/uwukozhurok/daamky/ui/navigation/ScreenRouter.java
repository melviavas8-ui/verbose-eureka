package uwukozhurok.daamky.ui.navigation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.cosmetics.wardrobe.WardrobeScreen;
import uwukozhurok.daamky.ui.settings.SettingsScreen;

public final class ScreenRouter {
   private static @Nullable FeatureCategory d;

   public static Screen a(@Nullable Screen screen2) {
      return b(screen2);
   }

   private static boolean bt() {
      Minecraft instance = Minecraft.getInstance();
      return instance.level != null && instance.player != null;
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
