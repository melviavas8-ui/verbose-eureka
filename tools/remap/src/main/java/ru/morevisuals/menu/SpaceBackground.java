package ru.morevisuals.menu;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.util.Window;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ru.morevisuals.render.ModRenderPipelines;
import ru.morevisuals.performance.CpuTimer;

public final class SpaceBackground {
   private static GpuTextureView h;
   private static final CpuTimer j = new CpuTimer("space.soft", -1, null);
   private static int jr;
   private static GpuTexture d;
   private static final CpuTimer e_recovered1 = new CpuTimer("space.sharp", -1, null);
   private static GpuTextureView m;
   private static GpuTexture e_recovered2;
   private static int dj;
   private static final float sf = 0.05F;
   private static final long cz = System.nanoTime();
   private static int bp;
   private static int vx;

   public static double e() {
      return j.c();
   }

   private static void b(int value, int value2) {
      if (e_recovered2 == null || value != vx || value2 != dj) {
         if (m != null) {
            m.close();
         }

         if (e_recovered2 != null) {
            e_recovered2.close();
         }

         GpuDevice device = RenderSystem.getDevice();
         e_recovered2 = device.createTexture(() -> "MoreVisuals space nebulae", 12, TextureFormat.RGBA8, value, value2, 1, 1);
         m = device.createTextureView(e_recovered2);
         vx = value;
         dj = value2;
      }
   }

   public static void ci() {
      if (m != null) {
         m.close();
      }

      if (e_recovered2 != null) {
         e_recovered2.close();
      }

      if (h != null) {
         h.close();
      }

      if (d != null) {
         d.close();
      }

      d = null;
      e_recovered2 = null;
      h = null;
      m = null;
      jr = 0;
      bp = 0;
      dj = 0;
      vx = 0;
   }

   public static float ch() {
      return (float)((System.nanoTime() - cz) / 1.0E9 % 100000.0);
   }

   private SpaceBackground() {
   }

   public static int t() {
      return Math.min(j.g(), e_recovered1.g());
   }

   public static void a(
      GpuTextureView gpuTextureView,
      int value3,
      int value4,
      float amount,
      float amount2,
      float amount3,
      float amount4,
      float amount5,
      float amount6,
      float amount7,
      float amount8,
      float amount9,
      float amount10,
      float amount11
   ) {
      Window window = MinecraftClient.getInstance().getWindow();
      int value5 = Math.max(1, window.getFramebufferWidth());
      int value6 = Math.max(1, window.getFramebufferHeight());
      b(Math.max(1, (value5 + 5) / 6), Math.max(1, (value6 + 5) / 6));
      float amount12 = (float)value3 / Math.max(1, value4);
      CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
      j.hr();
      a(commandEncoder, value5, value6, (float)value5 / value6);
      float amount13 = 1.0F + 0.040000003F * (float)Math.sin(amount * 0.9F);
      Matrix4f matrix4f = new Matrix4f().m00(amount6).m01(amount7).m02(amount8).m03(1.0F).m10(amount13).m11(amount9).m12(amount10).m13(amount11);
      GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
         .write(matrix4f, new Vector4f(amount, amount2, amount3, amount4), new Vector3f(amount12, amount5, 0.05F), new Matrix4f());

      try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "MoreVisuals space nebulae", m, OptionalInt.empty())) {
         renderPass.setPipeline(ModRenderPipelines.o);
         renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
         renderPass.draw(0, 3);
      }

      j.bi();
      e_recovered1.hr();

      try (RenderPass renderPass2 = commandEncoder.createRenderPass(() -> "MoreVisuals space", gpuTextureView, OptionalInt.empty())) {
         renderPass2.setPipeline(ModRenderPipelines.r);
         renderPass2.setUniform("DynamicTransforms", gpuBufferSlice);
         renderPass2.bindTexture("Sampler0", m, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
         renderPass2.bindTexture("Sampler1", h, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
         renderPass2.draw(0, 3);
      }

      e_recovered1.bi();
   }

   private static void a(CommandEncoder commandEncoder2, int value7, int value8, float amount14) {
      int value9 = Math.round(value7 * (1.0F + 0.1F / amount14));
      int value10 = Math.round(value8 * 1.1F);
      if (d == null || value9 != bp || value10 != jr) {
         if (h != null) {
            h.close();
         }

         if (d != null) {
            d.close();
         }

         GpuDevice device2 = RenderSystem.getDevice();
         d = device2.createTexture(() -> "MoreVisuals space stars", 12, TextureFormat.RGBA8, value9, value10, 1, 1);
         h = device2.createTextureView(d);
         bp = value9;
         jr = value10;
         GpuBufferSlice gpuBufferSlice2 = RenderSystem.getDynamicUniforms().write(new Matrix4f(), new Vector4f(), new Vector3f(amount14, 0.05F, value8), new Matrix4f());

         try (RenderPass renderPass3 = commandEncoder2.createRenderPass(() -> "MoreVisuals space star bake", h, OptionalInt.empty())) {
            renderPass3.setPipeline(ModRenderPipelines.s);
            renderPass3.setUniform("DynamicTransforms", gpuBufferSlice2);
            renderPass3.draw(0, 3);
         }
      }
   }

   public static double h() {
      return !(j.c() < 0.0) && !(e_recovered1.c() < 0.0) ? j.c() + e_recovered1.c() : -1.0;
   }

   static void a(MinecraftClient client2, float amount15, float amount16, float amount17, float amount18, float amount19, float amount20, float amount21, float amount22) {
      Framebuffer framebuffer = client2.getFramebuffer();
      a(framebuffer.getColorAttachmentView(), framebuffer.textureWidth, framebuffer.textureHeight, amount15, amount16, amount17, amount18, amount19, amount20, amount21, amount22, 1.0F, 0.0F, 0.0F);
   }
}
