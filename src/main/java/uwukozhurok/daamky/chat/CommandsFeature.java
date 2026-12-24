package uwukozhurok.daamky.chat;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.AllowChat;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.DaamkyClient;
import uwukozhurok.daamky.menu.MainMenuFeature;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.KeyNames;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.system.ProfileManager;
import uwukozhurok.daamky.commands.KeyboardTransliteration;
import uwukozhurok.daamky.commands.CommandParser;
import uwukozhurok.daamky.ui.settings.ConfigProfilesPage;

public final class CommandsFeature extends Feature {
   public final List o = new ArrayList();
   public int sl;
   public static final String ay = "ui.commands";
   private static boolean ez;

   public void x(String text2) {
      this.sl++;
      String[] values = text2.trim().split("\\s+", 2);
      String text3 = values[0].toLowerCase(Locale.ROOT);
      String text4 = values.length > 1 ? values[1].trim() : "";
      switch (text3) {
         case "sc":
         case "secretcode":
            uwukozhurok.daamky.commands.SecretCodes.run(text4);
            break;
         case "help":
         case "помощь":
         case "h":
         case "?":
            this.dj();
            break;
         case "bind":
         case "бинд":
         case "b":
            this.ar(text4);
            break;
         case "toggle":
         case "t":
         case "тогл":
         case "переключить":
            this.az(text4);
            break;
         case "cfg":
         case "config":
         case "кфг":
         case "конфиг":
         case "профиль":
         case "profile":
            this.e_method271(text4);
            break;
         case "theme":
         case "тема":
            this.a_method270(text4);
            break;
         case "lang":
         case "язык":
         case "language":
            this.w(text4);
            break;
         default:
            this.b(Translations.a("qjangle.commands.unknown", "." + text3), true);
      }
   }

   private void ar(String text5) {
      if (!text5.isEmpty() && !text5.equalsIgnoreCase("list") && !text5.equalsIgnoreCase("список")) {
         int value = text5.lastIndexOf(32);
         if (value < 0) {
            this.b(Translations.y("qjangle.commands.bind.usage"), true);
         } else {
            String text6 = text5.substring(0, value).trim();
            String text7 = text5.substring(value + 1).trim();
            Feature feature2 = a_method269(text6);
            if (feature2 == null) {
               this.b(Translations.a("qjangle.commands.no_feature", text6), true);
            } else {
               SettingTypes.KeybindSetting keybindSetting = ClientRuntime.a_method249().a_method253(feature2.featureId());
               if (keybindSetting == null) {
                  this.b(Translations.a("qjangle.commands.bind.cannot", CommandParser.b(feature2)), true);
               } else {
                  int value2 = e_method272(text7);
                  if (value2 == Integer.MIN_VALUE) {
                     this.b(Translations.a("qjangle.commands.bind.bad_key", text7), true);
                  } else {
                     keybindSetting.a_method80(value2);
                     this.b(
                        value2 == -1
                           ? Translations.a("qjangle.commands.bind.cleared", CommandParser.b(feature2))
                           : Translations.a("qjangle.commands.bind.done", CommandParser.b(feature2), KeyNames.f(value2)),
                        false
                     );
                  }
               }
            }
         }
      } else {
         ArrayList items = new ArrayList();

         for (Feature feature3 : ClientRuntime.a_method249().b()) {
            SettingTypes.KeybindSetting keybindSetting2 = ClientRuntime.a_method249().a_method253(feature3.featureId());
            if (keybindSetting2 != null && (Integer)keybindSetting2.a() != -1) {
               items.add(CommandParser.b(feature3) + " — " + KeyNames.f((Integer)keybindSetting2.a()));
            }
         }

         this.b(items.isEmpty() ? Translations.y("qjangle.commands.bind.none") : Translations.a("qjangle.commands.bind.list", String.join(" · ", items)), false);
      }
   }

   public CommandsFeature() {
      super(
         FeatureDescriptor.b("ui.commands")
            .a(FeatureCategory.MISC)
            .a("grid")
            .a(0, 0)
            .b(false)
            .a(true)
            .c("commands", ".help", ".bind", ".cfg", "команды", "бинд", "кфг", "конфиг")
            .a()
      );
   }

   private static String ag(String text8) {
      return Translations.e("qjangle.configs.profile." + text8) ? Translations.y("qjangle.configs.profile." + text8) : text8;
   }

   private static @Nullable Feature a_method269(String text9) {
      if (text9.isBlank()) {
         return null;
      }

      for (CommandParser.Data2 data2 : CommandParser.b(text9).hits()) {
         if (data2.kind() == CommandParser.Mode.FEATURE && data2.feature() != null) {
            return data2.feature();
         }
      }

      return null;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      if (!ez) {
         ez = true;
         ClientSendMessageEvents.ALLOW_CHAT.register((AllowChat)text10 -> {
            if (uwukozhurok.daamky.commands.SecretCodes.tryHandle(text10)) return false;
            if (!(ClientRuntime.a_method249().b("ui.commands") instanceof CommandsFeature commandsFeature && ClientRuntime.a_method249().c("ui.commands"))) {
               return true;
            } else if (text10.length() >= 2 && text10.charAt(0) == '.' && Character.isLetter(text10.charAt(1))) {
               commandsFeature.x(text10.substring(1));
               return false;
            } else {
               return true;
            }
         });
      }
   }

   private void w(String text11) {
      String text12 = text11.toLowerCase(Locale.ROOT);
      Translations.Mode mode = !text12.startsWith("ru") && !text12.startsWith("ру")
         ? (!text12.startsWith("en") && !text12.startsWith("ан") ? null : Translations.Mode.EN)
         : Translations.Mode.RU;
      if (mode == null) {
         this.b(Translations.y("qjangle.commands.lang.usage"), true);
      } else {
         Translations.d(mode);
         MainMenuFeature.b(mode);
         this.b(Translations.y("qjangle.commands.lang.done"), false);
      }
   }

   private void a(Component text13, String text14) {
      this.o.add(text14);
      if (this.o.size() > 40) {
         this.o.remove(0);
      }

      Minecraft instance = Minecraft.getInstance();
      if (instance.gui != null) {
         instance.gui.getChat().addMessage(text13);
      }
   }

   private void dj() {
      this.b(Translations.y("qjangle.commands.help.title"), false);

      for (int index = 1; index <= 6; index++) {
         this.ae("  " + Translations.y("qjangle.commands.help." + index));
      }
   }

   private void e_method271(String text15) {
      Path path = ClientRuntime.a_method247().c();
      String[] values2 = text15.isEmpty() ? new String[]{"list"} : text15.split("\\s+", 2);
      String text16 = values2[0].toLowerCase(Locale.ROOT);
      String text17 = values2.length > 1 ? values2[1].trim() : "";
      switch (text16) {
         case "list":
         case "список":
         case "ls":
            ArrayList items2 = new ArrayList();

            for (String text18 : ProfileManager.a(path)) {
               String text19 = ag(text18);
               items2.add(text18.equals(DaamkyClient.cq()) ? text19 + " ✓" : text19);
            }

            this.b(Translations.a("qjangle.commands.cfg.list", String.join(" · ", items2)), false);
            break;
         case "load":
         case "загрузить":
         case "use":
            String text20 = b(path, text17);
            if (text20 == null) {
               this.b(Translations.a("qjangle.commands.cfg.no_profile", text17), true);
               return;
            }

            boolean enabled = Files.exists(path.resolve("profiles").resolve(text20 + ".json"));
            boolean enabled2 = ProfileManager.aj.contains(text20);
            DaamkyClient.a(text20, !enabled && enabled2 ? ProfileManager.a(text20, ClientRuntime.a_method244().d()) : null);
            this.b(Translations.a("qjangle.commands.cfg.loaded", ag(text20)), false);
            break;
         case "save":
         case "сохранить":
            String text21 = text17.isEmpty() ? ProfileManager.a(path, "my") : text17.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "-");
            if (!ProfileManager.a.matcher(text21).matches()) {
               text21 = ProfileManager.a(path, "my");
            }

            DaamkyClient.a(text21, ClientRuntime.a_method244().d());
            this.b(Translations.a("qjangle.commands.cfg.saved", text21), false);
            break;
         case "code":
         case "код":
         case "copy":
            Minecraft.getInstance().keyboardHandler.setClipboard(ProfileManager.c(ClientRuntime.a_method244().d()));
            this.b(Translations.y("qjangle.commands.cfg.copied"), false);
            break;
         case "paste":
         case "вставить":
            boolean enabled3 = ConfigProfilesPage.a(path, Minecraft.getInstance().keyboardHandler.getClipboard());
            this.b(Translations.y(enabled3 ? "qjangle.commands.cfg.pasted" : "qjangle.configs.bad_code"), !enabled3);
            break;
         default:
            this.b(Translations.y("qjangle.commands.cfg.usage"), true);
      }
   }

   private void a_method270(String text22) {
      String text23 = KeyboardTransliteration.d(text22);
      if (ClientRuntime.a_method244().b("system.theme.preset") instanceof SettingTypes.EnumSetting enumSetting && !text23.isEmpty()) {
         Enum result = null;
         int value3 = -1;

         for (Enum result2 : enumSetting.options()) {
            String text24 = Translations.y("qjangle.setting.system.theme.preset." + result2.name().toLowerCase(Locale.ROOT));
            int value4 = Math.max(KeyboardTransliteration.a(text23, KeyboardTransliteration.d(text24), null), KeyboardTransliteration.a(text23, result2.name().toLowerCase(Locale.ROOT), null));
            if (value4 > value3) {
               value3 = value4;
               result = result2;
            }
         }

         if (result != null && value3 >= 18 * text23.length()) {
            a(enumSetting, result);
            this.b(
               Translations.a("qjangle.commands.theme.done", Translations.y("qjangle.setting.system.theme.preset." + result.name().toLowerCase(Locale.ROOT))), false
            );
         } else {
            this.b(Translations.y("qjangle.commands.theme.usage"), true);
         }
      } else {
         this.b(Translations.y("qjangle.commands.theme.usage"), true);
      }
   }

   private void az(String text25) {
      Feature feature4 = a_method269(text25);
      if (feature4 == null) {
         this.b(Translations.a("qjangle.commands.no_feature", text25), true);
      } else {
         boolean enabled4 = !ClientRuntime.a_method249().l(feature4.featureId());
         ClientRuntime.a_method249().g(feature4.featureId(), enabled4);
         this.b(Translations.a(enabled4 ? "qjangle.commands.toggle.on" : "qjangle.commands.toggle.off", CommandParser.b(feature4)), false);
      }
   }

   private void b(String text26, boolean enabled5) {
      MutableComponent mutableText = Component.literal("Daamky ")
         .withStyle(style -> style.withColor(ThemeColors.nh & 16777215).withBold(true))
         .append(Component.literal("› ").withStyle(style2 -> style2.withColor(9081766).withBold(false)))
         .append(Component.literal(text26).withStyle(style3 -> style3.withColor(enabled5 ? 16743050 : 15265010).withBold(false)));
      this.a(mutableText, text26);
   }

   private static void a(SettingTypes.EnumSetting enumSetting2, Enum result3) {
      enumSetting2.a_method80(result3);
   }

   private static int e_method272(String text27) {
      String text28 = text27.toLowerCase(Locale.ROOT);
      if (!text28.equals("none") && !text28.equals("нет") && !text28.equals("-") && !text28.equals("off")) {
         if (text28.length() == 1 && !Character.isLetterOrDigit(text28.charAt(0)) || text28.length() == 1 && text28.charAt(0) > 127) {
            String text29 = KeyboardTransliteration.af(text28);
            if (text29 != null) {
               text28 = text29;
            }
         }

         String[][] values3 = new String[][]{
            {"lshift", "left.shift"},
            {"rshift", "right.shift"},
            {"lctrl", "left.control"},
            {"rctrl", "right.control"},
            {"lalt", "left.alt"},
            {"ralt", "right.alt"},
            {"caps", "caps.lock"},
            {"esc", "escape"},
            {"del", "delete"},
            {"ins", "insert"},
            {"pgup", "page.up"},
            {"pgdn", "page.down"}
         };

         for (String[] values4 : values3) {
            if (text28.equals(values4[0])) {
               text28 = values4[1];
            }
         }

         Key key2 = InputConstants.getKey("key.keyboard." + text28);
         int code2 = key2.getValue();
         return code2 >= 32 && code2 <= 348 ? code2 : Integer.MIN_VALUE;
      } else {
         return -1;
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
   }

   private static @Nullable String b(Path path2, String text30) {
      String text31 = KeyboardTransliteration.d(text30);
      if (text31.isEmpty()) {
         return null;
      }

      String text32 = null;
      int value5 = -1;

      for (String text33 : ProfileManager.a(path2)) {
         int value6 = Math.max(KeyboardTransliteration.a(text31, KeyboardTransliteration.d(ag(text33)), null), KeyboardTransliteration.a(text31, text33, null));
         if (value6 > value5) {
            value5 = value6;
            text32 = text33;
         }
      }

      return value5 >= 18 * text31.replace(" ", "").length() ? text32 : null;
   }

   private void ae(String text34) {
      this.a(Component.literal(text34).withStyle(style4 -> style4.withColor(13226204)), text34);
   }
}
