package uwukozhurok.daamky.island;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.text.Translations;

final class QuickPanelActions {
   static final String j = "@hide_hud";
   static final String af = "@cinematic";
   static final String cu = "@dnd";
   static final String cg = "world.brightness,system.streamer,@hide_hud,@cinematic,system.ui_sounds,@dnd,hud.coords,hud.keystrokes";
   private static final Set n = Set.of("hud.quick_panel", "ui.main_menu", "ui.loading", "ui.accounts", "system.configs", "system.theme");
   static final int qr = 8;
   private static final Map am = Map.ofEntries(
      Map.entry("world.brightness", Icon.SUN),
      Map.entry("world.time", Icon.MOON),
      Map.entry("system.streamer", Icon.BROADCAST),
      Map.entry("system.ui_sounds", Icon.NOTE),
      Map.entry("hud.coords", Icon.PIN),
      Map.entry("hud.keystrokes", Icon.KEYBOARD),
      Map.entry("hud.island", Icon.DROP),
      Map.entry("player.zoom", Icon.SEARCH),
      Map.entry("player.freelook", Icon.EYE),
      Map.entry("combat.crosshair", Icon.CROSSHAIR),
      Map.entry("combat.hitmarker", Icon.CROSSHAIR),
      Map.entry("world.nametags", Icon.USER),
      Map.entry("world.ambience", Icon.SPARK),
      Map.entry("world.particles", Icon.SPARK),
      Map.entry("system.budget", Icon.BARS),
      Map.entry("cosmetic.wings", Icon.SPARK),
      Map.entry("ui.chat", Icon.WINDOW),
      Map.entry("hud.watermark", Icon.DROP)
   );

   private QuickPanelActions() {
   }

   static QuickPanelActions.@Nullable Action a_method192(String text2) {
      Minecraft instance = Minecraft.getInstance();

      return switch (text2) {
         case "@hide_hud" -> new QuickPanelActions.Action(
            text2,
            () -> Translations.y("qjangle.shade.tile.hide_hud"),
            Icon.EYE_OFF,
            () -> instance.options.hideGui,
            result -> instance.options.hideGui = result,
            () -> true,
            () -> ""
         );
         case "@cinematic" -> new QuickPanelActions.Action(
            text2,
            () -> Translations.y("qjangle.shade.tile.cinematic"),
            Icon.FILM,
            () -> instance.options.smoothCamera,
            result2 -> instance.options.smoothCamera = result2,
            () -> true,
            () -> ""
         );
         case "@dnd" -> new QuickPanelActions.Action(text2, () -> Translations.y("qjangle.shade.tile.dnd"), Icon.MOON, IslandFeature::dr, IslandFeature::g, () -> true, () -> "");
         default -> {
            Feature feature2 = ClientRuntime.a_method249().b(text2);
            if (feature2 != null && !n.contains(text2)) {
               FeatureRegistry featureRegistry = ClientRuntime.a_method249();
               yield new QuickPanelActions.Action(text2, () -> f(text2), b(feature2), () -> featureRegistry.l(text2), result3 -> featureRegistry.g(text2, result3), () -> {
                  FeatureRegistry.Mode mode = featureRegistry.a_method255(text2);
                  return mode != FeatureRegistry.Mode.POLICY && mode != FeatureRegistry.Mode.UNAVAILABLE;
               }, () -> Translations.y(featureRegistry.a_method255(text2) == FeatureRegistry.Mode.POLICY ? "qjangle.shade.policy" : "qjangle.shade.unavailable"));
            } else {
               yield null;
            }
         }
      };
   }

   static String a_method196(List items) {
      return String.join(",", items);
   }

   static String f(String text3) {
      String text4 = "qjangle.shade.short." + text3;
      return Translations.e(text4) ? Translations.y(text4) : Translations.y("qjangle.feature." + text3);
   }

   static Icon b(Feature feature3) {
      Icon icon2 = (Icon)am.get(feature3.featureId());
      if (icon2 != null) {
         return icon2;
      }

      return switch (feature3.descriptor().c) {
         case COMBAT -> Icon.SWORD;
         case MOVEMENT -> Icon.BARS;
         case RENDER -> Icon.GLOBE;
         case PLAYER -> Icon.USER;
         case MISC -> Icon.WINDOW;
         case HVH -> Icon.CROSSHAIR;
         case COSMETICS -> Icon.HAT;
         case SETTINGS -> Icon.GEAR;
      };
   }

   static List a_method197(List items2) {
      ArrayList items3 = new ArrayList();

      for (String text5 : List.of("@hide_hud", "@cinematic", "@dnd")) {
         if (!items2.contains(text5)) {
            items3.add(text5);
         }
      }

      for (FeatureCategory featureCategory : FeatureCategory.values()) {
         for (Feature feature4 : ClientRuntime.a_method249().b()) {
            if (feature4.descriptor().c == featureCategory && !items2.contains(feature4.featureId()) && !n.contains(feature4.featureId())) {
               items3.add(feature4.featureId());
            }
         }
      }

      return items3;
   }

   static List a_method193(String text6) {
      ArrayList items4 = new ArrayList();

      for (String text7 : text6.split(",")) {
         String text8 = text7.strip();
         if (!text8.isEmpty() && !items4.contains(text8) && a_method192(text8) != null) {
            items4.add(text8);
            if (items4.size() == 8) {
               break;
            }
         }
      }

      return items4;
   }

   record Action(String id, Supplier name, Icon icon, BooleanSupplier on, Consumer<Boolean> set, BooleanSupplier allowed, Supplier why) {
      boolean cb() {
         return !this.id.startsWith("@");
      }
   }
}
