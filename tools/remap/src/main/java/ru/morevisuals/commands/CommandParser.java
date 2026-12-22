package ru.morevisuals.commands;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.Feature;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.Setting;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.system.ThemeFeature;
import ru.morevisuals.system.ProfileManager;

public final class CommandParser {
   private static final int qf = 6;
   private static final int tt = 5;
   private static final int oh = 12;
   private static final ArrayDeque<String> a = new ArrayDeque();
   private static final int yz = 3;
   private static final Pattern d = Pattern.compile("^(\\d{1,3}):(\\d{1,2})(?:\\s+(.*))?$");
   private static final Pattern b = Pattern.compile(
      "^(\\d+(?:[.,]\\d+)?)\\s*(часов|часа|час|ч|h|минуты|минуту|минут|мин|м|min|m|секунд|сек|с|sec|s)?(?:\\s+(.*))?$"
   );
   private static final int si = 6;

   private static CommandParser.Data a(List<String> items, @Nullable String text2, String text3) {
      String text4 = KeyboardTransliteration.d(text3);
      int value = -1;
      boolean enabled2 = false;
      boolean[] values2 = new boolean[text4.length()];
      boolean[] values3 = new boolean[text4.length()];

      for (String text5 : items) {
         int value2 = KeyboardTransliteration.a(text5, text4, values3);
         if (value2 > value) {
            value = value2;
            enabled2 = text5.equals(text2);
            System.arraycopy(values3, 0, values2, 0, values3.length);
         }
      }

      return new CommandParser.Data(value, enabled2, values2);
   }

   public static CommandParser.Data3 b(String text6) {
      String text7 = KeyboardTransliteration.d(text6);
      ArrayList<CommandParser.Data2> items2 = new ArrayList();
      if (text7.isEmpty()) {
         return new CommandParser.Data3(items2, null);
      }

      a(text7, items2);
      ArrayList<String> items3 = new ArrayList();
      items3.add(text7);
      String text8 = KeyboardTransliteration.x(text7);
      String text9 = KeyboardTransliteration.af(text7);
      if (text8 != null) {
         items3.add(text8);
      }

      if (text9 != null) {
         items3.add(text9);
      }

      boolean enabled3 = false;
      ArrayList items4 = new ArrayList();

      for (Feature feature2 : ClientRuntime.a_method249().b()) {
         String text10 = b(feature2);
         CommandParser.Data data = a(items3, text9, text10);
         int value3 = data.score();
         boolean[] values4 = data.marks();
         boolean enabled4 = data.viaLayout();

         for (String text11 : feature2.descriptor().ad) {
            CommandParser.Data data2 = a(items3, text9, text11);
            if (data2.score() * 9 / 10 > value3) {
               value3 = data2.score() * 9 / 10;
               values4 = new boolean[KeyboardTransliteration.d(text10).length()];
               enabled4 = data2.viaLayout();
            }
         }

         if (text7.length() >= 3) {
            String text12 = KeyboardTransliteration.d(Translations.y("morevisuals.feature." + feature2.featureId() + ".desc"));

            for (String text13 : items3) {
               if (text12.contains(text13) && 40 + text13.length() * 12 > value3) {
                  value3 = 40 + text13.length() * 12;
                  values4 = new boolean[KeyboardTransliteration.d(text10).length()];
               }
            }
         }

         if (b(value3, text7)) {
            enabled3 |= enabled4;
            items4.add(new CommandParser.Data2(CommandParser.Mode.FEATURE, feature2, null, text10, values4, value3, null, null));
         }
      }

      items4.sort(Comparator.comparingInt(CommandParser.Data2::score).reversed());
      items2.addAll(items4.subList(0, Math.min(12, items4.size())));
      ArrayList items5 = new ArrayList();

      for (Setting setting2 : ClientRuntime.a_method244().a()) {
         if (!setting2.ce.endsWith(".enabled") && !(setting2 instanceof SettingTypes.KeybindSetting) && !(setting2 instanceof SettingTypes.StringSetting)) {
            Feature feature3 = a(setting2);
            if (feature3 != null) {
               String text14 = b(setting2);
               CommandParser.Data data3 = a(items3, text9, text14);
               if (data3.score() >= 22 * Math.max(1, text7.replace(" ", "").length())) {
                  enabled3 |= data3.viaLayout();
                  items5.add(new CommandParser.Data2(CommandParser.Mode.SETTING, feature3, setting2, text14, data3.marks(), data3.score(), null, null));
               }
            }
         }
      }

      items5.sort(Comparator.comparingInt(CommandParser.Data2::score).reversed());
      items2.addAll(items5.subList(0, Math.min(6, items5.size())));
      boolean enabled5 = CommandActions.b(text7);
      ArrayList items6 = new ArrayList();

      for (CommandActions.Region region : CommandActions.ae) {
         String text15 = region.s();
         CommandParser.Data data4 = a(items3, text9, text15);
         int value4 = data4.score();
         boolean[] values5 = data4.marks();

         for (String text16 : region.words()) {
            CommandParser.Data data5 = a(items3, text9, text16);
            if (data5.score() * 9 / 10 > value4) {
               value4 = data5.score() * 9 / 10;
               values5 = new boolean[KeyboardTransliteration.d(text15).length()];
            }
         }

         if (enabled5) {
            value4 = Math.max(value4, 1);
            values5 = new boolean[KeyboardTransliteration.d(text15).length()];
         } else if (!b(value4, text7)) {
            continue;
         }

         items6.add(new CommandParser.Data2(CommandParser.Mode.HELP, null, null, text15, values5, value4, "help", region.id()));
      }

      if (!enabled5) {
         items6.sort(Comparator.comparingInt(CommandParser.Data2::score).reversed());
      }

      items2.addAll(items6.subList(0, Math.min(enabled5 ? items6.size() : 3, items6.size())));
      return new CommandParser.Data3(items2, enabled3 && text9 != null ? text9 : null);
   }

   private CommandParser() {
   }

   public static String b(Feature feature4) {
      return Translations.y("morevisuals.feature." + feature4.featureId());
   }

   public static void ad(String text17) {
      a.remove(text17);
      a.addFirst(text17);

      while (a.size() > 5) {
         a.removeLast();
      }
   }

   public static String b(Setting setting3) {
      return setting3 instanceof SettingTypes.KeybindSetting ? Translations.y("morevisuals.setting.key") : Translations.y("morevisuals.setting." + setting3.ce);
   }

   public static CommandParser.Data3 a() {
      ArrayList<CommandParser.Data2> items7 = new ArrayList();

      for (String text18 : a) {
         Feature feature5 = ClientRuntime.a_method249().b(text18);
         if (feature5 != null) {
            String text19 = b(feature5);
            items7.add(new CommandParser.Data2(CommandParser.Mode.FEATURE, feature5, null, text19, new boolean[text19.length()], 0, null, null));
         }
      }

      int value5 = (int)(System.currentTimeMillis() / 86400000L % 6L);
      String text20 = Translations.y("morevisuals.search.tip." + value5);
      items7.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text20, new boolean[text20.length()], 0, "tip", null));
      return new CommandParser.Data3(items7, null);
   }

   private static boolean b(int value6, String text21) {
      return value6 >= 18 * Math.max(1, text21.replace(" ", "").length());
   }

   private static void a(String text22, List items8) {
      String[][] values6 = new String[][]{{"вкл ", "on"}, {"включить ", "on"}, {"on ", "on"}, {"выкл ", "off"}, {"выключить ", "off"}, {"off ", "off"}};

      for (String[] values7 : values6) {
         if (text22.startsWith(values7[0]) && text22.length() > values7[0].length()) {
            String text23 = text22.substring(values7[0].length()).trim();
            Feature feature6 = null;
            int value7 = -1;

            for (Feature feature7 : ClientRuntime.a_method249().b()) {
               int value8 = KeyboardTransliteration.a(text23, KeyboardTransliteration.d(b(feature7)), null);

               for (String text24 : feature7.descriptor().ad) {
                  value8 = Math.max(value8, KeyboardTransliteration.a(text23, KeyboardTransliteration.d(text24), null) * 9 / 10);
               }

               if (value8 > value7) {
                  value7 = value8;
                  feature6 = feature7;
               }
            }

            if (feature6 != null && b(value7, text23)) {
               String text25 = Translations.a("morevisuals.search." + values7[1], b(feature6));
               items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, feature6, null, text25, new boolean[text25.length()], 10000, values7[1], feature6.featureId()));
            }

            return;
         }
      }

      for (String text26 : new String[]{"тема ", "theme "}) {
         if (text22.startsWith(text26) && text22.length() > text26.length()) {
            String text27 = text22.substring(text26.length()).trim();
            String text28 = null;
            int value9 = -1;

            for (ThemeFeature.Mode3 mode3 : ThemeFeature.Mode3.values()) {
               String text29 = mode3.name().toLowerCase(Locale.ROOT);
               int value10 = KeyboardTransliteration.a(text27, KeyboardTransliteration.d(Translations.y("morevisuals.setting.system.theme.preset." + text29)), null);
               value10 = Math.max(value10, KeyboardTransliteration.a(text27, text29, null));
               if (value10 > value9) {
                  value9 = value10;
                  text28 = mode3.name();
               }
            }

            if (text28 != null && b(value9, text27)) {
               String text30 = Translations.a("morevisuals.search.theme", Translations.y("morevisuals.setting.system.theme.preset." + text28.toLowerCase(Locale.ROOT)));
               items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text30, new boolean[text30.length()], 10000, "theme", text28));
            }

            return;
         }
      }

      for (String text31 : new String[]{"таймер ", "timer "}) {
         if (text22.startsWith(text31) && text22.length() > text31.length()) {
            String text32 = text22.substring(text31.length()).trim();
            if (!text32.startsWith("стоп") && !text32.startsWith("stop") && !text32.startsWith("отмен") && !text32.startsWith("cancel")) {
               long[] values8 = new long[1];
               String text33 = a(text32, values8);
               if (text33 != null && values8[0] > 0L) {
                  String text34 = text33.isEmpty() ? "" : " «" + text33 + "»";
                  String text35 = Translations.a("morevisuals.search.timer", e(values8[0]), text34);
                  items8.add(
                     new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text35, new boolean[text35.length()], 10000, "timer", values8[0] * 1000L + "|" + text33)
                  );
                  return;
               }

               return;
            }

            String text36 = Translations.y("morevisuals.search.timer_stop");
            items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text36, new boolean[text36.length()], 10000, "timer_stop", null));
            return;
         }
      }

      for (String text37 : new String[]{"сбросить ", "сброс ", "reset "}) {
         if (text22.startsWith(text37) && text22.length() > text37.length()) {
            String text38 = text22.substring(text37.length()).trim();
            if (text38.equals("hud") || text38.equals("худ") || text38.equals("рфв")) {
               String text39 = Translations.y("morevisuals.search.reset_hud");
               items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text39, new boolean[text39.length()], 10000, "reset_hud", null));
            } else if (!text38.startsWith("вс") && !text38.equals("all") && !text38.equals("everything")) {
               Feature feature8 = null;
               int value11 = -1;

               for (Feature feature9 : ClientRuntime.a_method249().b()) {
                  int value12 = KeyboardTransliteration.a(text38, KeyboardTransliteration.d(b(feature9)), null);
                  if (value12 > value11) {
                     value11 = value12;
                     feature8 = feature9;
                  }
               }

               if (feature8 != null && b(value11, text38)) {
                  String text40 = Translations.a("morevisuals.search.reset", b(feature8));
                  items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, feature8, null, text40, new boolean[text40.length()], 10000, "reset", feature8.featureId()));
               }
            } else {
               String text41 = Translations.y("morevisuals.search.reset_all");
               items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text41, new boolean[text41.length()], 10000, "reset_all", null));
            }

            return;
         }
      }

      if (!text22.equals("код") && !text22.equals("code") && !text22.startsWith("вставить код") && !text22.startsWith("paste code")) {
         for (String text42 : new String[]{"профиль ", "profile "}) {
            if (text22.startsWith(text42) && text22.length() > text42.length()) {
               String text43 = text22.substring(text42.length()).trim();
               String text44 = null;
               int value13 = -1;

               for (String text45 : ProfileManager.a(ClientRuntime.a_method247().c())) {
                  String text46 = Translations.e("morevisuals.configs.profile." + text45) ? Translations.y("morevisuals.configs.profile." + text45) : text45;
                  int value14 = Math.max(KeyboardTransliteration.a(text43, KeyboardTransliteration.d(text46), null), KeyboardTransliteration.a(text43, text45, null));
                  if (value14 > value13) {
                     value13 = value14;
                     text44 = text45;
                  }
               }

               if (text44 != null && b(value13, text43)) {
                  String text47 = Translations.e("morevisuals.configs.profile." + text44) ? Translations.y("morevisuals.configs.profile." + text44) : text44;
                  String text48 = Translations.a("morevisuals.search.profile", text47);
                  items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text48, new boolean[text48.length()], 10000, "profile", text44));
               }

               return;
            }
         }

         for (String text49 : new String[]{"акцент ", "accent ", "цвет "}) {
            if (text22.startsWith(text49)) {
               String text50 = text22.substring(text49.length()).trim().replace("#", "");
               if (!text50.matches("[0-9a-f]{6}")) {
                  return;
               }

               String text51 = Translations.a("morevisuals.search.accent", "#" + text50.toUpperCase(Locale.ROOT));
               items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text51, new boolean[text51.length()], 10000, "accent", text50));
               return;
            }
         }

         if (text22.startsWith("легк") || text22.startsWith("лёгк") || text22.startsWith("potato") || text22.startsWith("light mode")) {
            String text52 = Translations.y("morevisuals.search.light");
            items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text52, new boolean[text52.length()], 10000, "light", null));
         }

         if (text22.startsWith("что тормоз") || text22.startsWith("what lag") || text22.startsWith("лаг") || text22.startsWith("тормоз")) {
            String text53 = Translations.y("morevisuals.search.lags");
            items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text53, new boolean[text53.length()], 10000, "lags", null));
         }
      } else {
         String text54 = Translations.y("morevisuals.search.code");
         items8.add(new CommandParser.Data2(CommandParser.Mode.ACTION, null, null, text54, new boolean[text54.length()], 10000, "code", null));
      }
   }

   static @Nullable String a(String text55, long[] values9) {
      Matcher matcher2 = d.matcher(text55);
      String text56;
      if (matcher2.matches()) {
         values9[0] = Long.parseLong(matcher2.group(1)) * 60L + Long.parseLong(matcher2.group(2));
         text56 = matcher2.group(3);
      } else {
         matcher2 = b.matcher(text55);
         if (!matcher2.matches()) {
            return null;
         }

         double amount = Double.parseDouble(matcher2.group(1).replace(',', '.'));
         String text57 = matcher2.group(2) == null ? "м" : matcher2.group(2);
         double amount2 = text57.startsWith("ч") || text57.equals("h") ? 3600.0 : (!text57.startsWith("с") && !text57.startsWith("s") ? 60.0 : 1.0);
         values9[0] = Math.round(amount * amount2);
         text56 = matcher2.group(3);
      }

      if (values9[0] > 86400L) {
         return null;
      }

      text56 = text56 == null ? "" : text56.trim();
      return text56.isEmpty() ? "" : Character.toUpperCase(text56.charAt(0)) + text56.substring(1);
   }

   static String e(long time) {
      long time2 = time / 3600L;
      long time3 = time / 60L % 60L;
      long time4 = time % 60L;
      String text58 = Translations.y("morevisuals.search.unit.h");
      String text59 = Translations.y("morevisuals.search.unit.min");
      String text60 = Translations.y("morevisuals.search.unit.s");
      StringBuilder stringBuilder = new StringBuilder();
      if (time2 > 0L) {
         stringBuilder.append(time2).append(' ').append(text58);
      }

      if (time3 > 0L) {
         stringBuilder.append(stringBuilder.length() > 0 ? " " : "").append(time3).append(' ').append(text59);
      }

      if (time4 > 0L || stringBuilder.length() == 0) {
         stringBuilder.append(stringBuilder.length() > 0 ? " " : "").append(time4).append(' ').append(text60);
      }

      return stringBuilder.toString();
   }

   private static @Nullable Feature a(Setting setting4) {
      Feature feature10 = null;

      for (Feature feature11 : ClientRuntime.a_method249().b()) {
         if (setting4.ce.startsWith(feature11.featureId() + ".") && (feature10 == null || feature11.featureId().length() > feature10.featureId().length())) {
            feature10 = feature11;
         }
      }

      return feature10;
   }

   public enum Mode {
      ACTION,
      FEATURE,
      SETTING,
      HELP;
   }

   private record Data(int score, boolean viaLayout, boolean[] marks) {
   }

   public record Data2(
      CommandParser.Mode kind,
      @Nullable Feature feature,
      @Nullable Setting setting,
      String text,
      boolean[] marks,
      int score,
      @Nullable String action,
      @Nullable String argument
   ) {
   }

   public record Data3(List<CommandParser.Data2> hits, @Nullable String corrected) {
   }
}
