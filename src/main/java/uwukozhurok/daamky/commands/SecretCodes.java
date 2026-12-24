package uwukozhurok.daamky.commands;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.system.ThemeFeature;
import uwukozhurok.daamky.text.Translations;

/** Client-only command handling. Never calls a network/chat send method. */
public final class SecretCodes {
   private static final String[] CAT = {
      "⠀⠀⠀⡔⠉⠑⢤⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢀⣰⠋⠉⠉⠓⡆⠀⠀",
      "⠀⣸⠁⠀⠀⠀⠙⢦⡀⢸⡉⠓⠲⣄⡀⢀⡞⠀⠀⠀⠀⣀⣽⡤⠀",
      "⠀⡇⠀⠀⠀⠀⠀⠀⠙⣦⠷⠄⠀⠀⠙⠞⠀⠀⠀⠀⠀⠒⠚⡏⠁",
      "⠀⡇⠀⠀⠀⠀⣀⣀⡚⠓⠒⠒⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⡇⠀",
      "⠀⡇⠀⠀⠀⡎⠀⠀⠈⡆⠀⠀⠀⠀⠘⢄⣀⣀⡀⠀⠀⠀⣸⠁⠀",
      "⠀⠈⣇⠀⠐⡶⠖⣲⣶⡆⠀⠀⠀⠀⣶⣶⡒⠲⡒⠀⢀⡼⠁⠀⠀",
      "⠰⣖⠺⠧⢸⠁⠀⣿⣿⠇⠀⠀⠀⠀⣿⣿⠇⠀⡇⠀⠉⣩⠇⠀⠀",
      "⠀⠈⣳⠀⣨⢃⠀⠈⠉⠀⠒⠂⠀⠀⠈⠁⢀⠄⡡⠀⢼⡁⠀⠀⠀",
      "⠀⢰⣃⣈⣀⠁⠀⠀⠀⠦⠔⠓⠲⡲⠃⠀⠀⢈⣀⣀⣀⣹⡄⠀⠀",
      "⠀⠀⠀⠀⠀⠉⢳⠲⠤⢄⣀⣀⣀⣠⢶⠒⣏⠉⠀⠀⠀⠀⠀⠀⠀",
      "⠀⠀⠀⠀⠀⠀⠈⣳⠒⢲⠋⢱⠤⠧⠚⠋⠘⡆⠀⠀⠀⠀⠀⠀⠀",
      "⠀⠀⠀⠀⠀⠀⠘⠓⡆⠈⠒⠁⠀⠀⠀⠀⠀⢹⡀⠀⠀⠀⠀⠀⠀",
      "⠀⠀⠀⠀⠀⠀⠀⣼⣁⣀⣀⣀⣀⣀⣀⣀⣀⣀⡇⠀⠀⠀⠀⠀⠀"
   };

   private SecretCodes() {}

   // Null means normal chat. An empty string means a recognized command without a code.
   static String argument(String message) {
      if (message == null) return null;
      String[] parts = message.strip().split("\\s+", 2);
      String command = parts[0].toLowerCase(Locale.ROOT);
      if (!command.equals(".sc") && !command.equals(".secretcode")) return null;
      return parts.length == 2 ? parts[1].strip() : "";
   }

   public static boolean tryHandle(String message) {
      String code = argument(message);
      if (code == null) return false;
      run(code);
      return true;
   }

   public static void run(String code) {
      Minecraft mc = Minecraft.getInstance();
      mc.execute(() -> redeem(mc, code == null ? "" : code.strip()));
   }

   private static void redeem(Minecraft mc, String code) {
      if (mc.gui == null) return;
      boolean ru = ClientRuntime.u() && Translations.cl();
      if (code.isEmpty()) {
         message(mc, ru ? "Укажи секретный код." : "Enter a secret code.", 0xFF7777);
         return;
      }
      if (!code.equalsIgnoreCase("rainbow")) {
         message(mc, ru ? "Неизвестный секретный код." : "Unknown secret code.", 0xFF7777);
         return;
      }
      if (!ClientRuntime.u()) {
         message(mc, ru ? "Тема ещё не загружена." : "Theme is not ready.", 0xFF7777);
         return;
      }
      final boolean enabled;
      try {
         enabled = ThemeFeature.toggleRainbow();
      } catch (RuntimeException e) {
         message(mc, ru ? "Не удалось переключить секретный режим." : "Could not switch secret mode.", 0xFF7777);
         return;
      }

      // Each line is a separate local chat component, preserving the Braille layout.
      for (String line : CAT) {
         mc.gui.getChat().addMessage(Component.literal(line).withStyle(style -> style.withColor(0xE2E9FF).withBold(false)));
      }
      message(mc, enabled ? (ru ? "Rainbow включён!" : "Rainbow enabled!") :
         (ru ? "Rainbow выключен." : "Rainbow disabled."), enabled ? 0x91E8C1 : 0x9DB9FF);
   }

   private static void message(Minecraft mc, String text, int color) {
      mc.gui.getChat().addMessage(Component.literal("Daamky › ").withStyle(style -> style.withColor(0x6991FF))
         .append(Component.literal(text).withStyle(style -> style.withColor(color))));
   }
}
