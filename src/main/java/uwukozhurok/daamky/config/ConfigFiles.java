package uwukozhurok.daamky.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;

public final class ConfigFiles {
   private final Path c;
   public static final int yb = 5;
   private static final Gson a;
   private final Consumer g;

   static Path a(Path path, int value) {
      return path.resolveSibling(path.getFileName() + ".bak" + value);
   }

   private JsonObject a_method85(Path path2) {
      for (int index = 1; index <= 5; index++) {
         Path path3 = a(path2, index);
         if (Files.exists(path3)) {
            JsonObject jsonObject = b_method88(path3);
            if (jsonObject != null) {
               return jsonObject;
            }
         }
      }

      return null;
   }

   public JsonObject c(String text) {
      Path path4 = this.c.resolve(text);
      if (!Files.exists(path4)) {
         JsonObject jsonObject2 = this.a_method85(path4);
         return jsonObject2 != null ? jsonObject2 : new JsonObject();
      }

      JsonObject jsonObject3 = b_method88(path4);
      if (jsonObject3 != null) {
         return jsonObject3;
      }

      this.b_method87(path4);
      JsonObject jsonObject4 = this.a_method85(path4);
      this.g.accept(jsonObject4 != null ? "Настройки «" + text + "» восстановлены из резервной копии" : "Настройки «" + text + "» повреждены и сброшены");
      return jsonObject4 != null ? jsonObject4 : new JsonObject();
   }

   private void b_method87(Path path5) {
      try {
         Path path6 = this.c.resolve("broken");
         Files.createDirectories(path6);
         String text2 = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
         Files.move(path5, path6.resolve(path5.getFileName() + "." + text2), StandardCopyOption.REPLACE_EXISTING);
      } catch (IOException exception) {
         this.g.accept("Не удалось убрать повреждённый файл " + path5.getFileName() + ": " + exception.getMessage());
      }
   }

   private void a_method86(Path path7) throws IOException {
      Path path8 = a(path7, 5);
      Files.deleteIfExists(path8);

      for (int index2 = 4; index2 >= 1; index2--) {
         Path path9 = a(path7, index2);
         if (Files.exists(path9)) {
            Files.move(path9, a(path7, index2 + 1), StandardCopyOption.REPLACE_EXISTING);
         }
      }

      Files.copy(path7, a(path7, 1), StandardCopyOption.REPLACE_EXISTING);
   }

   static {
      {
         a = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
      }
   }

   public ConfigFiles(Path path10, Consumer consumer) {
      this.c = path10;
      this.g = consumer;
   }

   public void a(String text3, JsonElement jsonElement) throws IOException {
      Path path11 = this.c.resolve(text3);
      Files.createDirectories(path11.getParent());
      if (Files.exists(path11)) {
         {
            this.a_method86(path11);
         }
      }

      Path path12;
      {
         path12 = path11.resolveSibling(path11.getFileName() + ".tmp");
         Files.writeString(path12, a.toJson(jsonElement), StandardCharsets.UTF_8);
      }

      try {
         Files.move(path12, path11, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
         Files.move(path12, path11, StandardCopyOption.REPLACE_EXISTING);
      }
   }

   private static JsonObject b_method88(Path path13) {
      try {
         JsonElement jsonElement2 = JsonParser.parseString(Files.readString(path13, StandardCharsets.UTF_8));
         return jsonElement2.isJsonObject() ? jsonElement2.getAsJsonObject() : null;
      } catch (Exception exception2) {
         return null;
      }
   }

   public Path c() {
      return this.c;
   }
}
