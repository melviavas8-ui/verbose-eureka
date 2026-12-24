package uwukozhurok.daamky.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class StartupTracker {
   public static final int ib = 2;
   private boolean ec;
   public static final long ee = 120000L;
   private final Path b;
   private final boolean eg;

   public static StartupTracker a(Path path) {
      Path path2 = path.resolve(".starts");
      int value = 0;

      try {
         if (Files.exists(path2)) {
            value = Integer.parseInt(Files.readString(path2, StandardCharsets.UTF_8).trim());
         }
      } catch (IOException | NumberFormatException exception) {
         value = 0;
      }

      a(path2, value + 1);
      return new StartupTracker(path2, value >= 2);
   }

   public boolean ea() {
      return this.eg;
   }

   private static void a(Path path3, int value2) {
      try {
         Files.createDirectories(path3.getParent());
         Files.writeString(path3, Integer.toString(value2), StandardCharsets.UTF_8);
      } catch (IOException exception2) {
      }
   }

   private StartupTracker(Path path4, boolean enabled) {
      this.b = path4;
      this.eg = enabled;
   }

   public void bz() {
      if (!this.ec) {
         this.ec = true;
         a(this.b, 0);
      }
   }
}
