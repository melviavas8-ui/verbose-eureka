package uwukozhurok.daamky.cosmetics;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class CosmeticStateCache {
   public static volatile Function<java.util.UUID, CosmeticState> a = uUID -> null;
   private static final Map<java.util.UUID, CosmeticStateCache.Entry> z = new HashMap();
   private static long bs;
   public static volatile boolean at;

   private CosmeticStateCache() {
   }

   public static @Nullable CosmeticState a_method3(@Nullable Entity entity2) {
      if (entity2 == null) {
         return null;
      } else {
         Minecraft instance = Minecraft.getInstance();
         if (instance.player != null && entity2.getId() == instance.player.getId()) {
            return CosmeticState.b();
         } else {
            return entity2 instanceof Player || at && entity2 instanceof Avatar ? (CosmeticState)a.apply(entity2.getUUID()) : null;
         }
      }
   }

   public static int b() {
      return z.size();
   }

   public static @Nullable CosmeticState c(UUID uUID2) {
      return (CosmeticState)a.apply(uUID2);
   }

   static CosmeticStateCache.Entry a_method4(Entity entity3) {
      long timestamp = System.nanoTime();
      CosmeticStateCache.Entry entry = z.computeIfAbsent(entity3.getUUID(), uUID3 -> new CosmeticStateCache.Entry());
      entry.em = timestamp;
      if (timestamp - bs > 5000000000L) {
         bs = timestamp;
         Iterator iterator2 = z.values().iterator();

         while (iterator2.hasNext()) {
            if (timestamp - ((CosmeticStateCache.Entry)iterator2.next()).em > 30000000000L) {
               iterator2.remove();
            }
         }
      }

      return entry;
   }

   static void ai() {
      z.clear();
   }

   public static void ie() {
      CosmeticLayers.bd();
      PetsFeature.cu();
      SwordsFeature.df();
      EmotesFeature.bl();
      ModelsFeature.bf();
   }

   static final class Entry {
      long ck;
      float dw;
      final WingAnimation a = new WingAnimation();
      long em;
      float ni;
      float kv;
      long be;
      float oo;
      @Nullable Vec3 l;
      Vec3 m = Vec3.ZERO;
   }
}
