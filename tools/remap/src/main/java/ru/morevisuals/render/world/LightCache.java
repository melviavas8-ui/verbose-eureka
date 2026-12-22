package ru.morevisuals.render.world;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public final class LightCache {
   public static final int xa = 1;
   public static final int lo = 16;
   private static final int ka = 4096;
   private static final double[] b = new double[4096];
   public static final int gv = 8;
   private static final double[] h_recovered1 = new double[4096];
   private static int rh;
   private static final double[] m = new double[4096];
   private static final float[] bv = new float[4096];
   private static boolean fc;
   private static final float[] cb = new float[4096];
   private static final float[] ad = new float[4096];
   private static final float[] bz = new float[4096];
   public static final int ee = 4;
   private static final float[] bo = new float[4096];
   private static final float[] ch = new float[4096];
   private static long h_recovered3;
   private static final float[] q = new float[4096];
   private static final float[] be = new float[4096];
   private static final float[] e = new float[4096];
   public static final int ja = 2;
   private static final int[] az = new int[4096];
   private static final byte[] h_recovered2 = new byte[4096];
   private static final byte[] c = new byte[4096];
   public static long aw;

   private static void t(WorldRenderContext worldRenderContext) {
      long timestamp = System.nanoTime();
      float amount = h_recovered3 == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - h_recovered3) / 1.0E9F);
      h_recovered3 = timestamp;
      if (rh != 0) {
         RenderBudget.a(RenderBudget.km, ProfilingStage.WORLD);

         try {
            MinecraftClient instance = MinecraftClient.getInstance();
            if (instance.isPaused()) {
               amount = 0.0F;
            }

            a(amount, instance.world);
            if (!EffectRenderContext.bu) {
               a(worldRenderContext);
            }
         } finally {
            RenderBudget.ht();
         }
      }
   }

   private static void a(Entry entry, VertexConsumer vertexConsumer, int value, Vec3d vec3d, Vector3f vector3f, Vector3f vector3f2) {
      float amount2 = ch[value] / bo[value];
      float amount3 = (c[value] & 16) != 0 ? Math.min(1.0F, amount2 / 0.15F) : Math.min(1.0F, amount2 / 0.03F);
      float amount4 = amount2 < 0.6F ? 1.0F : 1.0F - (amount2 - 0.6F) / 0.4F;
      float amount5 = amount3 * amount4 * amount4;
      if ((c[value] & 2) != 0) {
         amount5 *= 0.5F + 0.5F * (float)Math.sin(ch[value] * 7.0F + e[value] * 40.0F);
      }

      if (!(amount5 <= 0.01F)) {
         float amount6 = bz[value] * ((c[value] & 8) != 0 ? 1.0F - 0.6499999F * amount2 : 1.0F);
         float amount7 = (float)(b[value] - vec3d.x);
         float amount8 = (float)(h_recovered1[value] - vec3d.y);
         float amount9 = (float)(m[value] - vec3d.z);
         int value2 = EffectRenderLayers.c(az[value], amount5);
         if (h_recovered2[value] == 1) {
            float amount10 = (float)Math.sqrt(bv[value] * bv[value] + cb[value] * cb[value] + ad[value] * ad[value]);
            if (amount10 < 0.001F) {
               return;
            }

            Vector3f vector3f3 = new Vector3f(bv[value] / amount10, cb[value] / amount10, ad[value] / amount10);
            EffectRenderLayers.a(entry, vertexConsumer, amount7, amount8, amount9, vector3f3, amount6 * (1.0F + Math.min(3.0F, amount10 * 0.25F)), amount6 * 0.27999997F, value2, e[value]);
         } else {
            EffectRenderLayers.a(entry, vertexConsumer, amount7, amount8, amount9, vector3f, vector3f2, amount6, value2, h_recovered2[value], e[value] + ch[value] * 0.15F, amount2, 0.0F, 0.0F);
         }
      }
   }

   private static void a(float amount11, ClientWorld world2) {
      Mutable mutable = new Mutable();
      int value3 = 0;

      while (value3 < rh) {
         ch[value3] = ch[value3] + amount11;
         if (ch[value3] >= bo[value3]) {
            n(value3);
         } else {
            cb[value3] = cb[value3] - q[value3] * amount11;
            float amount12 = (float)Math.pow(Math.max(1.0E-4F, be[value3]), amount11);
            bv[value3] = bv[value3] * amount12;
            cb[value3] = cb[value3] * amount12;
            ad[value3] = ad[value3] * amount12;
            if ((c[value3] & 4) != 0) {
               float amount13 = ch[value3] * 2.3F + e[value3] * 31.0F;
               bv[value3] = bv[value3] + (float)Math.sin(amount13) * 0.55F * amount11;
               ad[value3] = ad[value3] + (float)Math.cos(amount13 * 0.8F) * 0.55F * amount11;
            }

            double amount14 = b[value3] + bv[value3] * amount11;
            double amount15 = h_recovered1[value3] + cb[value3] * amount11;
            double amount16 = m[value3] + ad[value3] * amount11;
            if ((c[value3] & 1) != 0 && world2 != null) {
               mutable.set(Math.floor(amount14), Math.floor(amount15), Math.floor(amount16));
               if (!world2.getBlockState(mutable).getCollisionShape(world2, mutable).isEmpty()) {
                  cb[value3] = Math.abs(cb[value3]) * 0.32000002F;
                  bv[value3] = bv[value3] * 0.55F;
                  ad[value3] = ad[value3] * 0.55F;
                  amount15 = h_recovered1[value3];
               }
            }

            b[value3] = amount14;
            h_recovered1[value3] = amount15;
            m[value3] = amount16;
            value3++;
         }
      }
   }

   public static void a(
      int value4,
      double amount17,
      double amount18,
      double amount19,
      double amount20,
      double amount21,
      double amount22,
      float amount23,
      float amount24,
      int value5,
      float amount25,
      float amount26,
      int value6
   ) {
      gj();
      if (rh < 4096) {
         int value7 = rh++;
         b[value7] = amount17;
         h_recovered1[value7] = amount18;
         m[value7] = amount19;
         bv[value7] = (float)amount20;
         cb[value7] = (float)amount21;
         ad[value7] = (float)amount22;
         bz[value7] = amount23;
         bo[value7] = Math.max(0.05F, amount24);
         ch[value7] = 0.0F;
         q[value7] = amount25;
         be[value7] = amount26;
         e[value7] = ThreadLocalRandom.current().nextFloat();
         az[value7] = value5 & 16777215;
         h_recovered2[value7] = (byte)value4;
         c[value7] = (byte)value6;
         aw++;
      }
   }

   private static void n(int value8) {
      int value9 = --rh;
      if (value8 != value9) {
         b[value8] = b[value9];
         h_recovered1[value8] = h_recovered1[value9];
         m[value8] = m[value9];
         bv[value8] = bv[value9];
         cb[value8] = cb[value9];
         ad[value8] = ad[value9];
         bz[value8] = bz[value9];
         bo[value8] = bo[value9];
         ch[value8] = ch[value9];
         q[value8] = q[value9];
         be[value8] = be[value9];
         e[value8] = e[value9];
         az[value8] = az[value9];
         h_recovered2[value8] = h_recovered2[value9];
         c[value8] = c[value9];
      }
   }

   public static void ea() {
      rh = 0;
   }

   public static int aq() {
      return rh;
   }

   private static void a(WorldRenderContext worldRenderContext2) {
      a(worldRenderContext2.matrices().peek(), worldRenderContext2.consumers(), worldRenderContext2.worldState().cameraRenderState.pos, worldRenderContext2.worldState().cameraRenderState.orientation);
   }

   public static void gj() {
      if (!fc) {
         fc = true;
         WorldRenderEvents.AFTER_ENTITIES.register(LightCache::t);
      }
   }

   public static void a(Entry entry2, VertexConsumerProvider vertexConsumerProvider, Vec3d vec3d2, Quaternionf quaternionf) {
      if (rh != 0) {
         Vector3f vector3f4 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(quaternionf);
         Vector3f vector3f5 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(quaternionf);

         for (int index = 0; index < 2; index++) {
            VertexConsumer vertexConsumer2 = null;

            for (int index2 = 0; index2 < rh; index2++) {
               if (EffectRenderLayers.i(h_recovered2[index2]) == (index == 1)) {
                  if (vertexConsumer2 == null) {
                     vertexConsumer2 = vertexConsumerProvider.getBuffer(index == 0 ? EffectRenderLayers.a : EffectRenderLayers.c);
                  }

                  a(entry2, vertexConsumer2, index2, vec3d2, vector3f4, vector3f5);
               }
            }
         }
      }
   }

   private LightCache() {
   }
}
