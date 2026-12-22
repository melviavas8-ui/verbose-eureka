package ru.morevisuals.commands;

import java.util.List;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.text.Translations;

public final class CommandActions {
   public static final List<CommandActions.Region> ae = List.of(
      new CommandActions.Region("hud_move", "hudedit", "передвинуть", "перетащить", "двигать", "переместить", "расставить", "виджет", "hud", "move", "drag"),
      new CommandActions.Region("share_config", "configs", "поделиться", "конфиг", "код", "скинуть", "другу", "share", "config", "cfg"),
      new CommandActions.Region("bind", null, "клавиша", "бинд", "забиндить", "назначить", "кнопка", "bind", "key", "hotkey"),
      new CommandActions.Region("colour", null, "цвет", "свой цвет", "палитра", "радуга", "colour", "color", "palette"),
      new CommandActions.Region("search", null, "поиск", "команды поиска", "что умеет", "search", "commands"),
      new CommandActions.Region("wardrobe", "wardrobe", "гардероб", "примерить", "косметика", "шляпа", "крылья", "питомец", "wardrobe", "try on"),
      new CommandActions.Region("freelook", "open:player.freelook", "посмотреть на себя", "со стороны", "обзор", "камера", "freelook", "f5"),
      new CommandActions.Region("timer", null, "таймер", "напомнить", "напоминание", "timer"),
      new CommandActions.Region("lags", "budget", "лагает", "тормозит", "лаги", "фпс", "fps", "lag", "slow", "оптимизация"),
      new CommandActions.Region("chat", null, "чат", "команды чата", "точка", "chat", ".help"),
      new CommandActions.Region("music", "open:hud.island", "музыка", "плеер", "трек", "обложка", "spotify", "яндекс музыка", "music", "player")
   );

   private CommandActions() {
   }

   public static CommandActions.@Nullable Region a(@Nullable String text2) {
      for (CommandActions.Region region : ae) {
         if (region.id().equals(text2)) {
            return region;
         }
      }

      return null;
   }

   static boolean b(String text3) {
      String text4 = text3.strip();
      return text4.equals("?") || text4.startsWith("справк") || text4.startsWith("помощ") || text4.startsWith("help") || text4.startsWith("faq");
   }

   public record Region(String id, @Nullable String action, String... words) {
      public String s() {
         return Translations.y("morevisuals.help." + this.id);
      }

      public String dg() {
         return Translations.y("morevisuals.help." + this.id + ".body");
      }

      public String bx() {
         return Translations.y("morevisuals.help." + this.id + ".action");
      }
   }
}
