package uwukozhurok.daamky.render.geometry;

import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndExtraction;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.loader.QjangleHooks;

public final class WorldProjection {
   private static final Matrix4f b = new Matrix4f();
   private static boolean fh;
   private static boolean ac;
   private static Vec3 i = Vec3.ZERO;

   public static void ep() {
      if (!ac) {
         ac = true;
         WorldRenderEvents.END_EXTRACTION.register((EndExtraction)worldExtractionContext -> {
            b.set(worldExtractionContext.cullProjectionMatrix()).mul(worldExtractionContext.viewMatrix());
            i = worldExtractionContext.camera().position();
            fh = true;
         });
      }
   }

   private WorldProjection() {
   }

   public static float @Nullable [] a(Vec3 vec3d) {
      ep();
      if (!fh) {
         return null;
      } else {
         Minecraft instance = Minecraft.getInstance();
         Vector4f vector4f = new Vector4f((float)(vec3d.x - i.x), (float)(vec3d.y - i.y), (float)(vec3d.z - i.z), 1.0F);
         b.transform(vector4f);
         if (vector4f.w <= 0.05F) {
            return null;
         } else {
            float amount = vector4f.x / vector4f.w * QjangleHooks.stretchX;
            float amount2 = vector4f.y / vector4f.w;
            if (!(Math.abs(amount) > 1.3F) && !(Math.abs(amount2) > 1.3F)) {
               Window window = instance.getWindow();
               float amount3 = (amount + 1.0F) * 0.5F * window.getGuiScaledWidth();
               float amount4 = (1.0F - amount2) * 0.5F * window.getGuiScaledHeight();
               return new float[]{amount3, amount4, (float)vec3d.distanceTo(i)};
            } else {
               return null;
            }
         }
      }
   }
}
