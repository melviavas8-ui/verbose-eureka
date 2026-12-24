package uwukozhurok.daamky.loading;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.OptionalInt;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.performance.CpuTimer;

final class LoadingRingRenderer {
   private static final CpuTimer h = new CpuTimer("loading_ring", -1, null);

   private LoadingRingRenderer() {
   }

   private static int c(int value, int value2) {
      return Math.max(0, Math.min(value2, value));
   }

   static void a(
      GpuTextureView gpuTextureView, int value3, int value4, float amount, float amount2, float amount3, float amount4, float amount5, float amount6, float amount7, float amount8, float amount9
   ) {
      if (!(amount8 <= 0.003F)) {
         float amount10 = value4 - amount2;
         Matrix4f matrix4f = new Matrix4f()
            .m00(amount)
            .m01(amount10)
            .m02(amount3)
            .m03(amount4)
            .m10(amount5)
            .m11(amount6)
            .m12(amount7)
            .m13(amount8)
            .m20(amount9)
            .m21(0.0F)
            .m22(0.0F)
            .m23(0.0F);
         GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().writeTransform(matrix4f, new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f());
         float amount11 = amount3 * 2.0F + amount4 * 8.0F;
         int value5 = c((int)Math.floor(amount - amount11), value3);
         int value6 = c((int)Math.ceil(amount + amount11), value3);
         int value7 = c((int)Math.floor(amount10 - amount11), value4);
         int value8 = c((int)Math.ceil(amount10 + amount11), value4);
         if (value6 > value5 && value8 > value7) {
            h.hr();

            try (RenderPass renderPass = RenderSystem.getDevice()
                  .createCommandEncoder()
                  .createRenderPass(() -> "Daamky loading ring", gpuTextureView, OptionalInt.empty())) {
               renderPass.setPipeline(ModRenderPipelines.f);
               renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
               renderPass.enableScissor(value5, value7, value6 - value5, value8 - value7);
               renderPass.draw(0, 3);
            } finally {
               h.bi();
            }
         }
      }
   }
}
