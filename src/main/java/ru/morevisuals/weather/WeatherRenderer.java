package ru.morevisuals.weather;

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
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ru.morevisuals.render.ModRenderPipelines;
import ru.morevisuals.performance.CpuTimer;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;
import ru.morevisuals.player.HandRenderState;

final class WeatherRenderer {
   private GpuTextureView f;
   private GpuTexture l;
   private final String em;
   private int po;
   private GpuTexture k;
   private CpuTimer i;
   private GpuTextureView q;
   private GpuTextureView b;
   int dz;
   private int oq;
   private GpuTexture g_recovered1;
   private GpuTextureView g_recovered2;
   private GpuTexture h;

   WeatherRenderer(String text) {
      this.em = text;
   }

   private void a(WeatherTextures weatherTextures, WeatherRenderer.Entry entry, WeatherSurface weatherSurface, RenderTarget framebuffer, CommandEncoder commandEncoder) {
      commandEncoder.copyTextureToTexture(framebuffer.getColorTexture(), this.l, 0, 0, 0, 0, 0, framebuffer.width, framebuffer.height);
      GpuSampler gpuSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
      float[] values = weatherTextures.br;
      boolean enabled = entry.fs > 0.001F || values[42] > 0.001F || values[54] > 0.001F;
      if (enabled) {
         a(commandEncoder, this.f, this.b, gpuSampler);
         a(commandEncoder, this.b, this.q, gpuSampler);
      }

      Vec3 vec3d = HandRenderState.k;
      Matrix4f matrix4f = new Matrix4f(HandRenderState.e).mul(HandRenderState.d).invert();
      Vector3f vector3f = new Vector3f((float)(vec3d.x % 2048.0), (float)vec3d.y, (float)(vec3d.z % 2048.0));
      Matrix4f matrix4f2 = new Matrix4f(
         values[0], values[1], values[2], values[3], values[4], values[5], values[6], values[7], values[8], values[9], values[10], values[11], values[12], values[13], entry.fc, entry.gs
      );
      GpuTextureView gpuTextureView = weatherSurface.a();
      Matrix4f matrix4f3 = new Matrix4f(
         values[16], values[17], values[18], values[19], values[20], values[21], values[22], values[23], 0.0F, 0.0F, 1.0F, 0.0F, values[24], values[25], values[26], values[27]
      );
      Matrix4f matrix4f4 = new Matrix4f(
         weatherSurface.e(vec3d),
         weatherSurface.g(vec3d),
         128.0F,
         gpuTextureView != null ? 1.0F : 0.0F,
         entry.ip,
         entry.pl,
         entry.oq,
         entry.ri,
         entry.or,
         entry.hk,
         entry.ct,
         entry.bs,
         entry.fq,
         entry.qm,
         entry.es,
         values[36]
      );
      Matrix4f matrix4f5 = new Matrix4f(
         values[37],
         values[38],
         values[39],
         values[40],
         values[41],
         values[42],
         entry.fs,
         entry.uk,
         values[43],
         values[44],
         values[45],
         values[58],
         values[48],
         values[49],
         values[50],
         values[51]
      );
      Matrix4f matrix4f6 = new Matrix4f(values[60], entry.ob, values[47], 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
      DynamicUniforms dynamicUniforms = RenderSystem.getDynamicUniforms();
      GpuBufferSlice gpuBufferSlice = dynamicUniforms.writeTransform(matrix4f, new Vector4f(entry.re, entry.rb, entry.ko, entry.js), vector3f, matrix4f2);
      GpuBufferSlice gpuBufferSlice2 = dynamicUniforms.writeTransform(matrix4f3, new Vector4f(values[28], values[29], values[30], values[31]), new Vector3f(entry.ie, entry.mo, entry.pv), matrix4f4);
      GpuBufferSlice gpuBufferSlice3 = dynamicUniforms.writeTransform(matrix4f5, new Vector4f(values[52], values[53], values[54], values[55]), new Vector3f(values[56], values[57], values[59]), matrix4f6);
      GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
      GpuSampler gpuSampler3 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);

      try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "MoreVisuals weather", framebuffer.getColorTextureView(), OptionalInt.empty())) {
         renderPass.setPipeline(ModRenderPipelines.t);
         renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
         renderPass.setUniform("WeatherParams", gpuBufferSlice2);
         renderPass.setUniform("WeatherMore", gpuBufferSlice3);
         renderPass.bindTexture("InSampler", this.f, gpuSampler2);
         renderPass.bindTexture("DepthSampler", framebuffer.getDepthTextureView(), gpuSampler3);
         renderPass.bindTexture("TrailSampler", this.g_recovered2, gpuSampler2);
         renderPass.bindTexture("SurfaceSampler", gpuTextureView != null ? gpuTextureView : this.g_recovered2, gpuSampler3);
         renderPass.bindTexture("BlurSampler", enabled ? this.q : this.f, gpuSampler2);
         renderPass.draw(0, 3);
      }
   }

   private void i(int value, int value2) {
      if (this.l == null || value != this.oq || value2 != this.po) {
         if (this.f != null) {
            this.f.close();
         }

         if (this.l != null) {
            this.l.close();
         }

         GpuDevice device = RenderSystem.getDevice();
         this.l = device.createTexture(() -> "MoreVisuals weather copy", 5, TextureFormat.RGBA8, value, value2, 1, 1);
         this.f = device.createTextureView(this.l);
         if (this.b != null) {
            this.b.close();
         }

         if (this.k != null) {
            this.k.close();
         }

         if (this.q != null) {
            this.q.close();
         }

         if (this.g_recovered1 != null) {
            this.g_recovered1.close();
         }

         byte value3 = 12;
         this.k = device.createTexture(() -> "MoreVisuals weather 1/2", value3, TextureFormat.RGBA8, Math.max(1, value / 2), Math.max(1, value2 / 2), 1, 1);
         this.g_recovered1 = device.createTexture(() -> "MoreVisuals weather 1/4", value3, TextureFormat.RGBA8, Math.max(1, value / 4), Math.max(1, value2 / 4), 1, 1);
         this.b = device.createTextureView(this.k);
         this.q = device.createTextureView(this.g_recovered1);
         if (this.h == null) {
            this.h = device.createTexture(() -> "MoreVisuals weather blank", 5, TextureFormat.RGBA8, 1, 1, 1, 1);
            this.g_recovered2 = device.createTextureView(this.h);
         }

         this.oq = value;
         this.po = value2;
      }
   }

   private static void a(CommandEncoder commandEncoder2, GpuTextureView gpuTextureView2, GpuTextureView gpuTextureView3, GpuSampler gpuSampler4) {
      try (RenderPass renderPass2 = commandEncoder2.createRenderPass(() -> "MoreVisuals weather blur", gpuTextureView3, OptionalInt.empty())) {
         renderPass2.setPipeline(ModRenderPipelines.w);
         renderPass2.bindTexture("InSampler", gpuTextureView2, gpuSampler4);
         renderPass2.draw(0, 3);
      }
   }

   void a(WeatherTextures weatherTextures2, WeatherRenderer.Entry entry2, WeatherSurface weatherSurface2) {
      Minecraft instance = Minecraft.getInstance();
      RenderTarget framebuffer2 = instance.getMainRenderTarget();
      this.i(framebuffer2.width, framebuffer2.height);
      CommandEncoder commandEncoder3 = RenderSystem.getDevice().createCommandEncoder();
      if (this.i == null) {
         this.i = new CpuTimer(this.em.equals("world.weather") ? "weather" : "sky", RenderBudget.b(this.em), ProfilingStage.POST_WORLD);
      }

      this.i.hr();

      try {
         this.a(weatherTextures2, entry2, weatherSurface2, framebuffer2, commandEncoder3);
      } finally {
         this.i.bi();
      }

      this.dz++;
   }

   void ec() {
      if (this.b != null) {
         this.b.close();
      }

      if (this.k != null) {
         this.k.close();
      }

      if (this.q != null) {
         this.q.close();
      }

      if (this.g_recovered1 != null) {
         this.g_recovered1.close();
      }

      this.b = this.q = null;
      this.k = this.g_recovered1 = null;
      if (this.f != null) {
         this.f.close();
      }

      if (this.l != null) {
         this.l.close();
      }

      if (this.g_recovered2 != null) {
         this.g_recovered2.close();
      }

      if (this.h != null) {
         this.h.close();
      }

      this.f = this.g_recovered2 = null;
      this.l = this.h = null;
   }

   static final class Entry {
      float fs;
      float bs;
      float js;
      float gs;
      float hk;
      float oq;
      int ri;
      float re;
      float fq;
      float ko;
      float or;
      float qm;
      float ie;
      float rb;
      float fc;
      float pv;
      float es;
      float mo;
      float ip;
      float ob;
      float pl = 1.0F;
      float ct;
      float uk;

      Entry() {
         this.or = 1.0F;
         this.fq = 0.7F;
         this.qm = 0.8F;
         this.es = 0.95F;
         this.ob = 1.0F;
      }
   }
}
