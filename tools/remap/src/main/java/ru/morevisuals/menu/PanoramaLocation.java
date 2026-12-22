package ru.morevisuals.menu;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.storage.LevelStorage;
import net.minecraft.world.level.storage.LevelSummary;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.TaskExecutors;
import ru.morevisuals.config.ConfigFiles;

public final class PanoramaLocation {
   private static final String fc = "porog_last.json";
   private static final Logger p = LoggerFactory.getLogger("MoreVisuals");

   private static PanoramaLocation.@Nullable Data a() {
      try {
         JsonObject jsonObject = ClientRuntime.a_method247().c("porog_last.json");
         if (jsonObject != null && jsonObject.has("id")) {
            PanoramaLocation.Mode mode2 = "server".equals(jsonObject.get("kind").getAsString())
               ? PanoramaLocation.Mode.SERVER
               : PanoramaLocation.Mode.WORLD;
            return new PanoramaLocation.Data(
               mode2,
               jsonObject.get("id").getAsString(),
               jsonObject.has("name") ? jsonObject.get("name").getAsString() : jsonObject.get("id").getAsString(),
               jsonObject.has("mode") ? jsonObject.get("mode").getAsString() : "",
               jsonObject.has("hardcore") && jsonObject.get("hardcore").getAsBoolean(),
               jsonObject.has("at") ? jsonObject.get("at").getAsLong() : 0L
            );
         } else {
            return null;
         }
      } catch (RuntimeException exception) {
         return null;
      }
   }

   private PanoramaLocation() {
   }

   static CompletableFuture<PanoramaLocation.Data> a_method141(MinecraftClient client2) {
      PanoramaLocation.Data data = a();
      LevelStorage levelStorage = client2.getLevelStorage();
      if (data == null || data.kind() != PanoramaLocation.Mode.SERVER && !levelStorage.levelExists(data.id())) {
         try {
            return levelStorage.loadSummaries(levelStorage.getLevelList()).thenApply(PanoramaLocation::a).exceptionally(exception2 -> null);
         } catch (Exception exception3) {
            return CompletableFuture.completedFuture(null);
         }
      } else {
         return CompletableFuture.completedFuture(data);
      }
   }

   private static PanoramaLocation.@Nullable Data a(List<LevelSummary> items) {
      return items.stream()
         .filter(levelSummary -> !levelSummary.isUnavailable())
         .max(Comparator.comparingLong(LevelSummary::getLastPlayed))
         .map(
            levelSummary2 -> new PanoramaLocation.Data(
               PanoramaLocation.Mode.WORLD,
               levelSummary2.getName(),
               levelSummary2.getDisplayName(),
               levelSummary2.getGameMode().getId(),
               levelSummary2.isHardcore(),
               levelSummary2.getLastPlayed()
            )
         )
         .orElse(null);
   }

   static PanoramaLocation.@Nullable Data a_method142(MinecraftClient client3) {
      long timestamp = System.currentTimeMillis();
      IntegratedServer server2 = client3.getServer();
      if (server2 != null) {
         Path path = server2.getSavePath(WorldSavePath.ROOT).toAbsolutePath().normalize();
         Path fileName = path.getFileName();
         if (fileName == null) {
            return null;
         }

         GameMode gameMode = server2.getSaveProperties().getGameMode();
         return new PanoramaLocation.Data(
            PanoramaLocation.Mode.WORLD,
            fileName.toString(),
            server2.getSaveProperties().getLevelName(),
            gameMode.getId(),
            server2.getSaveProperties().isHardcore(),
            timestamp
         );
      } else {
         ServerInfo currentServerEntry = client3.getCurrentServerEntry();
         return currentServerEntry != null && !currentServerEntry.isLocal() && !currentServerEntry.isRealm()
            ? new PanoramaLocation.Data(PanoramaLocation.Mode.SERVER, currentServerEntry.address, currentServerEntry.name, "", false, timestamp)
            : null;
      }
   }

   public static void af(MinecraftClient client4) {
      PanoramaLocation.Data data2 = a_method142(client4);
      if (data2 != null) {
         JsonObject jsonObject2 = new JsonObject();
         jsonObject2.addProperty("kind", data2.kind().name().toLowerCase(Locale.ROOT));
         jsonObject2.addProperty("id", data2.id());
         jsonObject2.addProperty("name", data2.name());
         jsonObject2.addProperty("mode", data2.mode());
         jsonObject2.addProperty("hardcore", data2.hardcore());
         jsonObject2.addProperty("at", data2.at());
         ConfigFiles configFiles = ClientRuntime.a_method247();
         TaskExecutors.a_method242().execute(() -> {
            try {
               configFiles.a("porog_last.json", jsonObject2);
            } catch (IOException exception4) {
               p.warn("MoreVisuals: could not remember the last place: {}", exception4.toString());
            }
         });
      }
   }

   public record Data(PanoramaLocation.Mode kind, String id, String name, String mode, boolean hardcore, long at) {
   }

   public enum Mode {
      WORLD,
      SERVER;
   }
}
