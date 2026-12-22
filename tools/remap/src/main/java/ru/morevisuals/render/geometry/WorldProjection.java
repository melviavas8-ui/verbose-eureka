package ru.morevisuals.render.geometry;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndExtraction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.loader.MvHooks;

public final class WorldProjection {
   private static final Matrix4f b = new Matrix4f();
   private static boolean fh;
   private static boolean ac;
   private static Vec3d i = Vec3d.ZERO;

   public static void ep() {
      if (!ac) {
         ac = true;
         WorldRenderEvents.END_EXTRACTION.register((EndExtraction)worldExtractionContext -> {
            b.set(worldExtractionContext.cullProjectionMatrix()).mul(worldExtractionContext.viewMatrix());
            i = worldExtractionContext.camera().getCameraPos();
            fh = true;
         });
      }
   }

   private WorldProjection() {
   }

   public static float @Nullable [] a(Vec3d vec3d) {
      ep();
      if (!fh) {
         return null;
      } else {
         MinecraftClient instance = MinecraftClient.getInstance();
         Vector4f vector4f = new Vector4f((float)(vec3d.x - i.x), (float)(vec3d.y - i.y), (float)(vec3d.z - i.z), 1.0F);
         b.transform(vector4f);
         if (vector4f.w <= 0.05F) {
            return null;
         } else {
            float amount = vector4f.x / vector4f.w * MvHooks.stretchX;
            float amount2 = vector4f.y / vector4f.w;
            if (!(Math.abs(amount) > 1.3F) && !(Math.abs(amount2) > 1.3F)) {
               Window window = instance.getWindow();
               float amount3 = (amount + 1.0F) * 0.5F * window.getScaledWidth();
               float amount4 = (1.0F - amount2) * 0.5F * window.getScaledHeight();
               return new float[]{amount3, amount4, (float)vec3d.distanceTo(i)};
            } else {
               return null;
            }
         }
      }
   }
}
