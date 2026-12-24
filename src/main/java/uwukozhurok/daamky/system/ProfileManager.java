package uwukozhurok.daamky.system;


import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;

public final class ProfileManager {
   public static final String i_recovered1 = "MV1:profile:";
   public static final Pattern a = Pattern.compile("[a-z0-9_-]{1,32}");
   private static final Pattern i_recovered2 = Pattern.compile("[a-z0-9_.-]{1,96}");
   private static final int os = 65536;
   public static final List<String> aj = List.of("standard", "pvp", "beauty", "light");

   public static List<String> a(Path path) {
      ArrayList items = new ArrayList(aj);
      Path path2 = path.resolve("profiles");
      if (!Files.isDirectory(path2)) {
         return items;
      }

      try (Stream<Path> stream2 = Files.list(path2)) {
         stream2.<String>map(path3 -> path3.getFileName().toString())
            .filter(text -> text.endsWith(".json"))
            .map(
               text2 -> (text2.substring(0, text2.length() - 5))
            )
            .filter(text3 -> a.matcher(text3).matches() && !aj.contains(text3))
            .sorted()
            .forEach(items::add);
      } catch (Exception exception) {
      }

      return items;
   }

   public static JsonObject b(String text4) {
      String text5 = text4 == null ? "" : text4.strip();
      if (!text5.startsWith("MV1:profile:")) {
         throw new IllegalArgumentException("not a profile code");
      }

      String text6 = text5.substring("MV1:profile:".length());
      int value = text6.lastIndexOf(58);
      if (value <= 0) {
         throw new IllegalArgumentException("no checksum");
      }

      byte[] values;
      try {
         values = Base64.getUrlDecoder().decode(text6.substring(0, value));
      } catch (IllegalArgumentException illegalArgumentException) {
         throw new IllegalArgumentException("damaged");
      }

      byte[] values2 = b(values);
      CRC32 cRC32 = new CRC32();
      cRC32.update(values2);
      if (!Long.toString(cRC32.getValue(), 36).equals(text6.substring(value + 1))) {
         throw new IllegalArgumentException("checksum");
      }

      JsonElement jsonElement;
      try {
         jsonElement = JsonParser.parseString(new String(values2, StandardCharsets.UTF_8));
      } catch (Exception exception2) {
         throw new IllegalArgumentException("damaged");
      }

      if (!jsonElement.isJsonObject()) {
         throw new IllegalArgumentException("damaged");
      }

      JsonObject jsonObject = new JsonObject();

      for (Entry entry : jsonElement.getAsJsonObject().entrySet()) {
         if (i_recovered2.matcher((CharSequence)entry.getKey()).matches() && ((JsonElement)entry.getValue()).isJsonPrimitive()) {
            jsonObject.add((String)entry.getKey(), (JsonElement)entry.getValue());
         }
      }

      return jsonObject;
   }

   private ProfileManager() {
   }

   public static String a(Path path4, String text7) {
      List items2 = a(path4);
      int value2 = 1;

      while (items2.contains(text7 + "-" + value2)) {
         value2++;
      }

      return text7 + "-" + value2;
   }

   public static JsonObject a(String param0) {
      JsonObject jsonObject2 = new JsonObject();
      switch (param0) {
         case "pvp":
            a(
               jsonObject2,
               true,
               "hud.target",
               "hud.armor",
               "hud.effects",
               "combat.target_mark",
               "combat.hit_particles",
               "combat.crosshair",
               "combat.hit_color",
               "player.zoom"
            );
            a(
               jsonObject2,
               false,
               "world.particles",
               "player.trail",
               "player.jump_circles",
               "cosmetic.hat",
               "cosmetic.wings",
               "cosmetic.pets",
               "combat.kill_effect",
               "world.time"
            );
            break;
         case "beauty":
            a(
               jsonObject2,
               true,
               "world.ambience",
               "world.particles",
               "world.block_outline",
               "player.trail",
               "player.jump_circles",
               "combat.kill_effect",
               "combat.target_mark",
               "combat.hit_particles",
               "cosmetic.hat",
               "cosmetic.wings",
               "cosmetic.pets",
               "hud.target",
               "hud.armor",
               "hud.effects"
            );
            break;
         case "light":
            a(
               jsonObject2,
               false,
               "world.ambience",
               "world.particles",
               "player.trail",
               "player.jump_circles",
               "combat.kill_effect",
               "combat.hit_particles",
               "cosmetic.hat",
               "cosmetic.wings",
               "cosmetic.pets",
               "hud.effects",
               "hud.binds"
            );
      }

      return jsonObject2;
   }

   public static JsonObject a(String text8, JsonObject jsonObject3) {
      JsonObject jsonObject4 = new JsonObject();

      for (Entry entry2 : jsonObject3.entrySet()) {
         String text9 = (String)entry2.getKey();
         if (text9.startsWith("system.theme.") || text9.startsWith("system.ui_sounds.")) {
            {
               jsonObject4.add(text9, (JsonElement)entry2.getValue());
            }
         }
      }

      for (Entry entry3 : a(text8).entrySet()) {
         jsonObject4.add((String)entry3.getKey(), (JsonElement)entry3.getValue());
      }

      return jsonObject4;
   }

   private static void a(JsonObject jsonObject5, boolean enabled2, String... values3) {
      String[] values4 = values3;
      int length2 = values4.length;
      int value3 = 0;

      while (value3 < length2) {
         {
            String text10 = values4[value3];
            jsonObject5.addProperty(text10 + ".enabled", enabled2);
            value3++;
         }
      }
   }

   public static String c(JsonObject jsonObject6) {
      byte[] values5;
      Deflater deflater;
      ByteArrayOutputStream byteArrayOutputStream;
      byte[] values6;
      {
         values5 = jsonObject6.toString().getBytes(StandardCharsets.UTF_8);
         deflater = new Deflater(9);
         deflater.setInput(values5);
         deflater.finish();
         byteArrayOutputStream = new ByteArrayOutputStream();
         values6 = new byte[1024];
      }

      while (!deflater.finished()) {
         byteArrayOutputStream.write(values6, 0, deflater.deflate(values6));
      }

      {
         deflater.end();
         CRC32 cRC322 = new CRC32();
         cRC322.update(values5);
         return "MV1:profile:" + Base64.getUrlEncoder().withoutPadding().encodeToString(byteArrayOutputStream.toByteArray()) + ":" + Long.toString(cRC322.getValue(), 36);
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static byte[] b(byte[] values7) {
      Inflater inflater = new Inflater();
      inflater.setInput(values7);
      ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
      byte[] values8 = new byte[1024];

      try {
         while (!inflater.finished()) {
            int value4 = inflater.inflate(values8);
            if (value4 == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
               throw new IllegalArgumentException("damaged");
            }

            byteArrayOutputStream2.write(values8, 0, value4);
            if (byteArrayOutputStream2.size() > 65536) {
               throw new IllegalArgumentException("too large");
            }
         }
      } catch (DataFormatException dataFormatException) {
         throw new IllegalArgumentException("damaged");
      } finally {
         inflater.end();
      }

      return byteArrayOutputStream2.toByteArray();
   }
}
