package ru.morevisuals.menu;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.OptionalInt;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ru.morevisuals.render.ModRenderPipelines;
import ru.morevisuals.performance.CpuTimer;

public final class CharacterHalo {
   private static int rc;
   private static GpuTexture m_recovered1;
   private static int eb;
   private static final int vj = 200;
   private static GpuTexture n_recovered1;
   private static final CpuTimer m_recovered2 = new CpuTimer("halo", -1, null);
   private static GpuTextureView c;
   private static GpuTextureView n_recovered2;

   public static int x() {
      return m_recovered2.g();
   }

   static void a(float amount, float amount2, float amount3) {
      b(amount, amount2, amount3, 0);
   }

   private CharacterHalo() {
   }

   static void ib() {
      if (c != null) {
         c.close();
      }

      if (m_recovered1 != null) {
         m_recovered1.close();
      }

      if (n_recovered2 != null) {
         n_recovered2.close();
      }

      if (n_recovered1 != null) {
         n_recovered1.close();
      }

      n_recovered1 = null;
      m_recovered1 = null;
      n_recovered2 = null;
      c = null;
      rc = 0;
      eb = 0;
   }

   private static void a(CommandEncoder commandEncoder, GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuSampler gpuSampler, Vector4f vector4f, Vector3f vector3f) {
      GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(), vector4f, vector3f, new Matrix4f());

      try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "MoreVisuals character halo blur", gpuTextureView2, OptionalInt.empty())) {
         renderPass.setPipeline(ModRenderPipelines.g);
         renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
         renderPass.bindTexture("InSampler", gpuTextureView, gpuSampler);
         renderPass.draw(0, 3);
      }
   }

   public static double f() {
      return m_recovered2.c();
   }

   static void b(float amount4, float amount5, float amount6, int value) {
      GpuTextureView outputColorTextureOverride2 = RenderSystem.outputColorTextureOverride;
      if (outputColorTextureOverride2 != null && !(amount6 <= 0.01F)) {
         int width = outputColorTextureOverride2.getWidth(0);
         int height = outputColorTextureOverride2.getHeight(0);
         int value2 = Math.max(2, (height + 200 - 1) / 200);
         int value3 = Math.max(1, (width + value2 - 1) / value2);
         int value4 = Math.max(1, (height + value2 - 1) / value2);
         g(value3, value4);
         float amount7 = Math.max(1.0F, value4 * 0.0045000003F);
         float amount8 = value4 * 0.022000002F;
         CommandEncoder commandEncoder2 = RenderSystem.getDevice().createCommandEncoder();
         GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
         m_recovered2.hr();
         a(commandEncoder2, outputColorTextureOverride2, c, gpuSampler2, new Vector4f(1.0F / value3, 0.0F, 0.0F, 0.0F), new Vector3f(amount7, amount8, 1.0F));
         a(commandEncoder2, c, n_recovered2, gpuSampler2, new Vector4f(0.0F, 1.0F / value4, 0.0F, 0.0F), new Vector3f(amount7, amount8, 0.0F));
         GpuBufferSlice gpuBufferSlice2 = RenderSystem.getDynamicUniforms()
            .writeTransform(
               new Matrix4f(),
               new Vector4f(amount6, (value >> 16 & 0xFF) / 255.0F, (value >> 8 & 0xFF) / 255.0F, (value & 0xFF) / 255.0F),
               new Vector3f(amount4, amount5, (float)width / Math.max(1, height)),
               new Matrix4f()
            );

         try (RenderPass renderPass2 = commandEncoder2.createRenderPass(() -> "MoreVisuals character halo", outputColorTextureOverride2, OptionalInt.empty())) {
            renderPass2.setPipeline(ModRenderPipelines.aa);
            renderPass2.setUniform("DynamicTransforms", gpuBufferSlice2);
            renderPass2.bindTexture("InSampler", n_recovered2, gpuSampler2);
            renderPass2.draw(0, 3);
         }

         m_recovered2.bi();
      }
   }

   private static void g(int value5, int value6) {
      if (m_recovered1 == null || value5 != eb || value6 != rc) {
         ib();
         GpuDevice device = RenderSystem.getDevice();
         m_recovered1 = device.createTexture(() -> "MoreVisuals character halo across", 12, TextureFormat.RGBA8, value5, value6, 1, 1);
         n_recovered1 = device.createTexture(() -> "MoreVisuals character halo down", 12, TextureFormat.RGBA8, value5, value6, 1, 1);
         c = device.createTextureView(m_recovered1);
         n_recovered2 = device.createTextureView(n_recovered1);
         eb = value5;
         rc = value6;
      }
   }
}
