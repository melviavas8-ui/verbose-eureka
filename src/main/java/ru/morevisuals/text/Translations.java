package ru.morevisuals.text;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Translations {
   private static final Map<Translations.Mode, Map<String, String>> ab = new EnumMap<>(Translations.Mode.class);
   private static final List<Runnable> f_recovered2 = new CopyOnWriteArrayList();
   private static volatile Translations.Mode a = Translations.Mode.EN;
   private static final String[] d = new String[]{"янв.", "февр.", "марта", "апр.", "мая", "июня", "июля", "авг.", "сент.", "окт.", "нояб.", "дек."};
   private static final String[] f_recovered1 = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

   public static List l() {
      Map<String, String> entries = b(Translations.Mode.RU);
      Map<String, String> entries2 = b(Translations.Mode.EN);
      ArrayList items = new ArrayList();

      for (String text2 : entries.keySet()) {
         if (!entries2.containsKey(text2)) {
            items.add("en_us: " + text2);
         }
      }

      for (String text3 : entries2.keySet()) {
         if (!entries.containsKey(text3)) {
            items.add("ru_ru: " + text3);
         }
      }

      Collections.sort(items);
      return items;
   }

   public static String f(long time2) {
      return a == Translations.Mode.RU ? NumberFormats.a(time2, "игрок", "игрока", "игроков") : b(time2) + (time2 == 1L ? " player" : " players");
   }

   public static String h(long time3) {
      return a == Translations.Mode.RU ? NumberFormats.a(time3, "день", "дня", "дней") + " назад" : time3 + (time3 == 1L ? " day ago" : " days ago");
   }

   public static boolean cl() {
      return a == Translations.Mode.RU;
   }

   public static String b(long time4) {
      return a == Translations.Mode.RU ? NumberFormats.c(time4) : String.format(Locale.ROOT, "%,d", time4);
   }

   static long a_method172(long time5, long time6) {
      ZoneId zoneId = ZoneId.systemDefault();
      LocalDate localDate = Instant.ofEpochMilli(time5).atZone(zoneId).toLocalDate();
      LocalDate localDate2 = Instant.ofEpochMilli(time6).atZone(zoneId).toLocalDate();
      return ChronoUnit.DAYS.between(localDate, localDate2);
   }

   private Translations() {
   }

   public static boolean e(String text4) {
      return b(a).containsKey(text4);
   }

   /** Daamky: names of modules and settings registered at runtime. */
   public static final java.util.Map<String, String> DAAMKY = new java.util.concurrent.ConcurrentHashMap<>();

   public static String y(String text5) {
      String runtime = DAAMKY.get(text5);
      if (runtime != null) {
         return runtime;
      }

      // Daamky: module names and descriptions stay English, only settings are translated.
      if (text5.startsWith("morevisuals.feature.")) {
         String english = (String)b(Translations.Mode.EN).get(text5);
         if (english != null) {
            return english;
         }
      }

      String text6 = (String)b(a).get(text5);
      if (text6 == null) {
         text6 = (String)b(a == Translations.Mode.RU ? Translations.Mode.EN : Translations.Mode.RU).get(text5);
      }

      return text6 != null ? text6 : text5;
   }

   public static String a(String text7, Object... values) {
      String text8 = y(text7);

      try {
         return String.format(Locale.ROOT, text8, values);
      } catch (RuntimeException exception) {
         return text8;
      }
   }

   public static Translations.Mode b(String text9) {
      return Translations.Mode.a(text9);
   }

   private static Map<String, String> b(Translations.Mode mode) {
      Map<String, String> entries3 = (Map)ab.get(mode);
      if (entries3 == null) {
         synchronized (ab) {
            entries3 = ab.computeIfAbsent(mode, Translations::a);
         }
      }

      return entries3;
   }

   public static void d(Translations.Mode mode2) {
      if (mode2 != null && mode2 != a) {
         a = mode2;

         for (Runnable runnable : f_recovered2) {
            runnable.run();
         }
      }
   }

   public static void e(Runnable runnable2) {
      if (!f_recovered2.contains(runnable2)) {
         f_recovered2.add(runnable2);
      }
   }

   public static void c(Runnable runnable3) {
      f_recovered2.remove(runnable3);
   }

   private static Map<String, String> a(Translations.Mode mode3) {
      String text10 = "/assets/morevisuals/lang/" + mode3.aw + ".json";

      try (InputStream resourceAsStream = Translations.class.getResourceAsStream(text10)) {
         if (resourceAsStream == null) {
            return Collections.emptyMap();
         }

         JsonObject asJsonObject = JsonParser.parseReader(new InputStreamReader(resourceAsStream, StandardCharsets.UTF_8)).getAsJsonObject();
         HashMap<String, String> entries4 = new HashMap(asJsonObject.size() * 2);

         for (Entry entry : asJsonObject.entrySet()) {
            if (((JsonElement)entry.getValue()).isJsonPrimitive()) {
               entries4.put((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsString());
            }
         }

         return Collections.unmodifiableMap(entries4);
      } catch (IOException | RuntimeException exception2) {
         return Collections.emptyMap();
      }
   }

   public static String b(long time7, long time8) {
      LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(time7), ZoneId.systemDefault());
      String text11 = String.format(Locale.ROOT, "%d:%02d", localDateTime.getHour(), localDateTime.getMinute());
      long time9 = a_method172(time7, time8);
      String text12;
      if (time9 <= 0L) {
         text12 = y("morevisuals.when.today");
      } else if (time9 == 1L) {
         text12 = y("morevisuals.when.yesterday");
      } else if (time9 < 7L) {
         text12 = h(time9);
      } else {
         text12 = a == Translations.Mode.RU
            ? localDateTime.getDayOfMonth() + " " + d[localDateTime.getMonthValue() - 1]
            : f_recovered1[localDateTime.getMonthValue() - 1] + " " + localDateTime.getDayOfMonth();
      }

      return text12 + ", " + text11;
   }

   public static Translations.Mode a() {
      return a;
   }

   public static String a_method173(long time10, long time11) {
      if (time10 <= 0L) {
         return "";
      } else if (time11 - time10 < 120000L) {
         return y("morevisuals.when.just_now");
      } else {
         long time12 = a_method172(time10, time11);
         if (time12 <= 0L) {
            return y("morevisuals.when.today");
         } else {
            return time12 == 1L ? y("morevisuals.when.yesterday") : h(time12);
         }
      }
   }

   public enum Mode {
      RU("ru_ru"),
      EN("en_us");

      public final String aw;

      public static Translations.Mode a(String text13) {
         return text13 != null && text13.toLowerCase(Locale.ROOT).startsWith("ru") ? RU : EN;
      }

      Mode(String text14) {
         this.aw = text14;
      }
   }
}
