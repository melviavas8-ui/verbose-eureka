package uwukozhurok.daamky.island;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

public final class NotificationQueue {
   private static @Nullable IslandNotification b;
   static final long av = 900000000L;
   public static int kz;
   private static final List<IslandNotification> bh = new ArrayList();
   static int ba;
   static Consumer i = result -> {};
   private static final ArrayDeque d = new ArrayDeque();
   static final int fd = 8;
   static boolean dv;
   static final int so = 20;
   static final int ah = 70;
   private static final Comparator a = Comparator.<IslandNotification>comparingInt(islandNotification -> -islandNotification.rz).thenComparingLong(islandNotification2 -> islandNotification2.dw);

   static @Nullable IslandNotification a() {
      long timestamp = System.nanoTime();
      if (b != null) {
         long time = timestamp - b.an;
         boolean enabled = time >= Math.max(900000000L, (long)(b.kh * 1.0E9));
         IslandNotification islandNotification3 = bh.isEmpty() ? null : (IslandNotification)bh.getFirst();
         boolean enabled2 = islandNotification3 != null && islandNotification3.rz >= b.rz + 20 && time >= 900000000L;
         if (enabled2) {
            long time2 = (long)(b.kh * 1.0E9) - time;
            if (time2 >= 1000000000L) {
               bh.add(b);
               bh.sort(a);
            }

            b = null;
         } else if (enabled) {
            b = null;
         }
      }

      if (b == null && !bh.isEmpty()) {
         b = (IslandNotification)bh.removeFirst();
         b.an = timestamp;
      }

      return b;
   }

   private static void a(IslandNotification islandNotification4, boolean enabled3) {
      d.addFirst(new NotificationQueue.Data(System.currentTimeMillis(), islandNotification4.c, islandNotification4.ch, islandNotification4.a_recovered1, enabled3));

      while (d.size() > 20) {
         d.removeLast();
      }
   }

   static void em() {
      d.clear();
   }

   private NotificationQueue() {
   }

   static void hq() {
      bh.clear();
      b = null;
   }

   public static void a_method204(IslandNotification islandNotification5) {
      kz++;
      boolean enabled4 = dv && islandNotification5.rz < 70;
      a(islandNotification5, enabled4);
      if (enabled4) {
         ba++;
      } else {
         long timestamp2 = System.nanoTime();
         if (islandNotification5.bz != null) {
            IslandNotification islandNotification6 = b != null && islandNotification5.bz.equals(b.bz) ? b : null;
            if (islandNotification6 == null) {
               for (IslandNotification islandNotification7 : bh) {
                  if (islandNotification5.bz.equals(islandNotification7.bz)) {
                     islandNotification6 = islandNotification7;
                     break;
                  }
               }
            }

            if (islandNotification6 != null) {
               islandNotification6.nx++;
               islandNotification6.c = islandNotification5.c;
               islandNotification6.ch = islandNotification5.ch;
               islandNotification6.a_recovered1 = islandNotification5.a_recovered1;
               if (islandNotification6 == b) {
                  islandNotification6.an = timestamp2;
               }

               i.accept(islandNotification6);
               return;
            }
         }

         bh.add(islandNotification5);
         bh.sort(a);

         while (bh.size() > 8) {
            bh.removeLast();
         }
      }
   }

   public static int br() {
      return bh.size();
   }

   static List<NotificationQueue.Data> u() {
      return new ArrayList(d);
   }

   record Data(long at, String title, @Nullable String subtitle, IslandNotification.Mode glyph, boolean missed) {
   }
}
