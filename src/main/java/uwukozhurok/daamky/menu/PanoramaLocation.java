package uwukozhurok.daamky.menu;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.TaskExecutors;
import uwukozhurok.daamky.config.ConfigFiles;

public final class PanoramaLocation {
   private static final String fc = "porog_last.json";
   private static final Logger p = LoggerFactory.getLogger("Daamky");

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

   static CompletableFuture<PanoramaLocation.Data> a_method141(Minecraft client2) {
      PanoramaLocation.Data data = a();
      LevelStorageSource levelStorage = client2.getLevelSource();
      if (data == null || data.kind() != PanoramaLocation.Mode.SERVER && (daamky.training.Training.isArenaId(data.id()) || !levelStorage.levelExists(data.id()))) {
         try {
            return levelStorage.loadLevelSummaries(levelStorage.findLevelCandidates()).thenApply(PanoramaLocation::a).exceptionally(exception2 -> null);
         } catch (Exception exception3) {
            return CompletableFuture.completedFuture(null);
         }
      } else {
         return CompletableFuture.completedFuture(data);
      }
   }

   private static PanoramaLocation.@Nullable Data a(List<LevelSummary> items) {
      return items.stream()
         .filter(levelSummary -> !levelSummary.isDisabled() && !daamky.training.Training.isArenaId(levelSummary.getLevelId()))
         .max(Comparator.comparingLong(LevelSummary::getLastPlayed))
         .map(
            levelSummary2 -> new PanoramaLocation.Data(
               PanoramaLocation.Mode.WORLD,
               levelSummary2.getLevelId(),
               levelSummary2.getLevelName(),
               levelSummary2.getGameMode().getName(),
               levelSummary2.isHardcore(),
               levelSummary2.getLastPlayed()
            )
         )
         .orElse(null);
   }

   static PanoramaLocation.@Nullable Data a_method142(Minecraft client3) {
      long timestamp = System.currentTimeMillis();
      IntegratedServer server2 = client3.getSingleplayerServer();
      if (server2 != null) {
         Path path = server2.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
         Path fileName = path.getFileName();
         if (fileName == null || daamky.training.Training.isArenaId(fileName.toString())) {
            return null;
         }

         GameType gameMode = server2.getWorldData().getGameType();
         return new PanoramaLocation.Data(
            PanoramaLocation.Mode.WORLD,
            fileName.toString(),
            server2.getWorldData().getLevelName(),
            gameMode.getName(),
            server2.getWorldData().isHardcore(),
            timestamp
         );
      } else {
         ServerData currentServerEntry = client3.getCurrentServer();
         return currentServerEntry != null && !currentServerEntry.isLan() && !currentServerEntry.isRealm()
            ? new PanoramaLocation.Data(PanoramaLocation.Mode.SERVER, currentServerEntry.ip, currentServerEntry.name, "", false, timestamp)
            : null;
      }
   }

   public static void af(Minecraft client4) {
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
               p.warn("Daamky: could not remember the last place: {}", exception4.toString());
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
