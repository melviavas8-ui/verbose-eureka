package uwukozhurok.daamky.ui.settings;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.ui.controls.SpacerControl;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.system.ModCompatibility;

public final class CompatibilityPage {
   private static final FontStyle di = FontStyle.a(FontFace.GOLOS_500, 13.5F);

   private CompatibilityPage() {
   }

   public static void c(Element element) {
      Set items = FabricLoader.getInstance().getAllMods().stream().map(modContainer -> modContainer.getMetadata().getId()).collect(Collectors.toSet());
      List<ModCompatibility.Data> items2 = ModCompatibility.a(items);
      if (items2.isEmpty()) {
         element.c(new SpacerControl(() -> Translations.y("qjangle.compat.clear"), di, ThemeColors.ju));
      } else {
         for (ModCompatibility.Data data : items2) {
            int value = switch (data.severity()) {
               case CONFLICT -> ThemeColors.kn;
               case CAUTION -> ThemeColors.jk;
               case NOTE -> ThemeColors.ua;
            };
            element.c(new SpacerControl(() -> Translations.a("qjangle.compat." + data.messageKey(), m(data.modId())), di, value));
         }
      }
   }

   private static String m(String text2) {
      return FabricLoader.getInstance().getModContainer(text2).map(modContainer2 -> modContainer2.getMetadata().getName()).orElse(text2);
   }
}
