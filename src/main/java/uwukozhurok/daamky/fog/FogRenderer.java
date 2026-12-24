package uwukozhurok.daamky.fog;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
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
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.performance.CpuTimer;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.player.HandRenderState;

final class FogRenderer {
   private GpuTextureView e;
   private int sv;
   int qm;
   private CpuTimer b;
   private int qz;
   private GpuTexture c;

   void a(FogRenderer.Entry entry, GpuTextureView gpuTextureView) {
      Minecraft instance = Minecraft.getInstance();
      RenderTarget framebuffer = instance.getMainRenderTarget();
      this.e(framebuffer.width, framebuffer.height);
      CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
      if (this.b == null) {
         this.b = new CpuTimer("fog", RenderBudget.b("world.fog"), ProfilingStage.POST_WORLD);
      }

      this.b.hr();

      try {
         commandEncoder.copyTextureToTexture(framebuffer.getColorTexture(), this.c, 0, 0, 0, 0, 0, framebuffer.width, framebuffer.height);
         Vec3 vec3d = HandRenderState.k;
         Matrix4f matrix4f = new Matrix4f(HandRenderState.e).mul(HandRenderState.d).invert();
         Vector3f vector3f = new Vector3f((float)(vec3d.x % 4096.0), (float)vec3d.y, (float)(vec3d.z % 4096.0));
         Matrix4f matrix4f2 = new Matrix4f(
            entry.sz, entry.fg, entry.qp, entry.gx, entry.sk, entry.ub, entry.n, entry.sq, entry.tf, entry.bi, entry.cf, 0.0F, entry.ax, entry.tg, entry.ib, entry.jr
         );
         GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().writeTransform(matrix4f, new Vector4f(entry.kj, entry.eh, entry.gf, entry.fs ? 1.0F : 0.0F), vector3f, matrix4f2);
         GpuSampler gpuSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
         GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);

         try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Daamky fog", framebuffer.getColorTextureView(), OptionalInt.empty())) {
            renderPass.setPipeline(ModRenderPipelines.p);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.bindTexture("InSampler", this.e, gpuSampler);
            renderPass.bindTexture("DepthSampler", framebuffer.getDepthTextureView(), gpuSampler2);
            renderPass.bindTexture("RevealSampler", gpuTextureView, gpuSampler2);
            renderPass.draw(0, 3);
         }
      } finally {
         this.b.bi();
      }

      this.qm++;
   }

   private void e(int value, int value2) {
      if (this.c == null || value != this.sv || value2 != this.qz) {
         this.ak();
         GpuDevice device = RenderSystem.getDevice();
         this.c = device.createTexture(() -> "Daamky fog copy", 5, TextureFormat.RGBA8, value, value2, 1, 1);
         this.e = device.createTextureView(this.c);
         this.sv = value;
         this.qz = value2;
      }
   }

   void ak() {
      if (this.e != null) {
         this.e.close();
      }

      if (this.c != null) {
         this.c.close();
      }

      this.e = null;
      this.c = null;
   }

   static final class Entry {
      float sq;
      float bi;
      float gf;
      boolean fs;
      float tg;
      float tf;
      float eh = 1.0F;
      float ub;
      float qp;
      float jr;
      float ax;
      float kj;
      float gx;
      float sk;
      float fg;
      float sz;
      float n;
      float cf;
      float ib;

      Entry() {
         this.gf = 0.62F;
         this.fs = true;
         this.sz = 0.75F;
         this.fg = 0.85F;
         this.qp = 1.0F;
         this.gx = 192.0F;
         this.ub = 1.0F;
         this.sq = 1.0F;
         this.ax = 1.0F;
         this.tg = 0.96000004F;
         this.ib = 0.88000005F;
         this.jr = -6.0F;
      }
   }
}
