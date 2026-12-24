package uwukozhurok.daamky.menu;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.performance.CpuTimer;

public final class PanoramaRenderer {
   private static final CpuTimer c = new CpuTimer("last_frame", -1, null);
   private static final CpuTimer k = new CpuTimer("vanilla_panorama", -2, null);

   public static int bw() {
      return k.g();
   }

   private PanoramaRenderer() {
   }

   public static int bz() {
      return c.g();
   }

   public static double d() {
      return k.c();
   }

   public static double g() {
      return c.c();
   }

   static void k(Runnable runnable) {
      k.hr();

      try {
         runnable.run();
      } finally {
         k.bi();
      }
   }

   static boolean a(Minecraft client2, float amount, float amount2, float amount3, float amount4, float amount5, float amount6, float amount7, float amount8) {
      GpuTextureView gpuTextureView = PanoramaCapture.a(client2);
      if (gpuTextureView == null) {
         return false;
      }

      RenderTarget framebuffer = client2.getMainRenderTarget();
      Matrix4f matrix4f = new Matrix4f().rotationX(3.1415925F).rotateX((float)Math.toRadians(amount2)).rotateY((float)Math.toRadians(amount)).invert();
      float amount9 = (float)Math.tan(Math.toRadians(amount3) / 2.0);
      float amount10 = (float)framebuffer.width / Math.max(1, framebuffer.height);
      GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
         .writeTransform(matrix4f, new Vector4f(amount5, amount6, amount7, amount8), new Vector3f(amount9 * amount10, amount9, amount4), new Matrix4f());
      CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
      c.hr();

      try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Daamky last frame", framebuffer.getColorTextureView(), OptionalInt.empty())) {
         renderPass.setPipeline(ModRenderPipelines.m);
         renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
         renderPass.bindTexture("Sampler0", gpuTextureView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR, true));
         renderPass.draw(0, 3);
      } finally {
         c.bi();
      }

      return true;
   }
}
