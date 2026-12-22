package ru.morevisuals.ui.settings;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.ui.controls.SpacerControl;
import ru.morevisuals.text.Translations;
import ru.morevisuals.ui.layout.Element;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.system.ModCompatibility;

public final class CompatibilityPage {
   private static final FontStyle di = FontStyle.a(FontFace.GOLOS_500, 13.5F);

   private CompatibilityPage() {
   }

   public static void c(Element element) {
      Set items = FabricLoader.getInstance().getAllMods().stream().map(modContainer -> modContainer.getMetadata().getId()).collect(Collectors.toSet());
      List<ModCompatibility.Data> items2 = ModCompatibility.a(items);
      if (items2.isEmpty()) {
         element.c(new SpacerControl(() -> Translations.y("morevisuals.compat.clear"), di, ThemeColors.ju));
      } else {
         for (ModCompatibility.Data data : items2) {
            int value = switch (data.severity()) {
               case CONFLICT -> ThemeColors.kn;
               case CAUTION -> ThemeColors.jk;
               case NOTE -> ThemeColors.ua;
            };
            element.c(new SpacerControl(() -> Translations.a("morevisuals.compat." + data.messageKey(), m(data.modId())), di, value));
         }
      }
   }

   private static String m(String text2) {
      return FabricLoader.getInstance().getModContainer(text2).map(modContainer2 -> modContainer2.getMetadata().getName()).orElse(text2);
   }
}
