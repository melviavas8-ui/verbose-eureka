package uwukozhurok.daamky.system;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public final class ModCompatibility {
   static final Set<String> c = Set.of("zakoopt", "immediatelyfast");

   private ModCompatibility() {
   }

   private static void a(List items, Set items2, String text, ModCompatibility.Mode mode, String text2) {
      if (items2.contains(text)) {
         items.add(new ModCompatibility.Data(text, mode, text2));
      }
   }

   public static List a(Set items3) {
      ArrayList<ModCompatibility.Data> items4 = new ArrayList();
      a(items4, items3, "optifabric", ModCompatibility.Mode.CONFLICT, "optifabric");
      a(items4, items3, "canvas", ModCompatibility.Mode.CAUTION, "canvas");

      for (String text3 : c) {
         a(items4, items3, text3, ModCompatibility.Mode.CAUTION, "bundled");
      }

      a(items4, items3, "sodium", ModCompatibility.Mode.NOTE, "sodium");
      a(items4, items3, "iris", ModCompatibility.Mode.NOTE, "iris");
      items4.sort(Comparator.comparingInt(data -> data.severity().ordinal()));
      return items4;
   }

   public record Data(String modId, ModCompatibility.Mode severity, String messageKey) {
   }

   public enum Mode {
      CONFLICT,
      CAUTION,
      NOTE;
   }
}
