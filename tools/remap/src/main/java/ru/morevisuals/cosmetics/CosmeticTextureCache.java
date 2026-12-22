package ru.morevisuals.cosmetics;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.Entity;
import org.jspecify.annotations.Nullable;

public final class CosmeticTextureCache {
   private static final float kl = 60.0F;
   private static final Map<java.util.UUID, CosmeticTextureCache.Data> bf = new ConcurrentHashMap();
   public static volatile int cy;
   private static final Map<java.util.UUID, double[]> b = new ConcurrentHashMap();
   public static volatile int dh;
   private static final float hc = 0.25F;

   public static void bo() {
      bf.clear();
      b.clear();
   }

   public static void a(UUID uUID, String text) {
      AnimationPose animationPose = AnimationPose.a(text);
      if (animationPose != null) {
         bf.put(uUID, new CosmeticTextureCache.Data(animationPose, System.nanoTime(), 0L));
         b.remove(uUID);
         dh++;
      }
   }

   static void a(PlayerEntityModel playerEntityModel, Entity entity2) {
      UUID uuid = entity2.getUuid();
      CosmeticTextureCache.Data data = (CosmeticTextureCache.Data)bf.get(uuid);
      if (data != null) {
         long timestamp = System.nanoTime();
         float amount = (float)(timestamp - data.startedAt) / 1.0E9F;
         if (data.endingAt == 0L) {
            boolean enabled = data.emote.gb > 0.0F ? amount >= data.emote.gb - 0.25F : amount >= 60.0F;
            boolean enabled2 = false;
            if (!data.emote.fz) {
               double[] values = b.computeIfAbsent(uuid, uUID2 -> new double[]{entity2.getX(), entity2.getZ()});
               double amount2 = entity2.getX() - values[0];
               double amount3 = entity2.getZ() - values[1];
               enabled2 = amount2 * amount2 + amount3 * amount3 > 0.09;
            }

            if (enabled || enabled2) {
               a_method7(uuid);
               data = (CosmeticTextureCache.Data)bf.get(uuid);
               if (data == null) {
                  return;
               }
            }
         }

         float amount4 = a(data, timestamp);
         if (data.endingAt != 0L && amount4 <= 0.0F) {
            bf.remove(uuid, data);
            b.remove(uuid);
         } else {
            data.emote.a(playerEntityModel, amount, amount4);
            AnimationPose.a(playerEntityModel);
            cy++;
         }
      }
   }

   private CosmeticTextureCache() {
   }

   public static @Nullable AnimationPose a_method5(UUID uUID3) {
      CosmeticTextureCache.Data data2 = (CosmeticTextureCache.Data)bf.get(uUID3);
      return data2 == null ? null : data2.emote;
   }

   private static float a(CosmeticTextureCache.Data data3, long time) {
      float amount5 = Math.min(1.0F, (float)(time - data3.startedAt) / 1.0E9F / 0.25F);
      float amount6 = data3.endingAt == 0L ? 1.0F : Math.max(0.0F, 1.0F - (float)(time - data3.endingAt) / 1.0E9F / 0.25F);
      float amount7 = Math.min(amount5, amount6);
      return amount7 * amount7 * (3.0F - 2.0F * amount7);
   }

   static float @Nullable [] a_method6(UUID uUID4) {
      CosmeticTextureCache.Data data4 = (CosmeticTextureCache.Data)bf.get(uUID4);
      if (data4 == null) {
         return null;
      }

      long timestamp2 = System.nanoTime();
      return new float[]{(float)(timestamp2 - data4.startedAt) / 1.0E9F, a(data4, timestamp2)};
   }

   public static void a_method7(UUID uUID5) {
      bf.computeIfPresent(
         uUID5, (uUID6, data5) -> (CosmeticTextureCache.Data)(data5.endingAt != 0L ? data5 : new CosmeticTextureCache.Data(data5.emote, data5.startedAt, System.nanoTime()))
      );
   }

   private record Data(AnimationPose emote, long startedAt, long endingAt) {
   }
}
