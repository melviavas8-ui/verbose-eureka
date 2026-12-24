package uwukozhurok.daamky.blur;

import com.mojang.blaze3d.pipeline.RenderPipeline;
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
import net.minecraft.client.gui.render.TextureSetup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.performance.CpuTimer;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public final class BlurPyramid {
   private int v;
   private GpuTexture a_recovered1;
   private int st;
   public static final BlurPyramid a_recovered3 = new BlurPyramid();
   private TextureSetup a_recovered2;
   private GpuTextureView o;
   private boolean an;
   private boolean co;
   private GpuTexture b;
   private GpuTextureView d;
   private static final Logger n = LoggerFactory.getLogger("Daamky");
   private static final int lq = 6;
   private static final CpuTimer l = new CpuTimer("pyramid", RenderBudget.np, ProfilingStage.POST_WORLD);
   private final GpuTexture[] a_recovered4 = new GpuTexture[6];
   private final GpuTextureView[] a_recovered5 = new GpuTextureView[6];

   private void dw() {
      GpuDevice device = RenderSystem.getDevice();
      CommandEncoder commandEncoder = device.createCommandEncoder();
      GpuSampler gpuSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
      GpuTextureView colorAttachmentView = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
      l.hr();

      try {
         for (int index = 0; index < 6; index++) {
            a(commandEncoder, ModRenderPipelines.w, colorAttachmentView, this.a_recovered5[index], gpuSampler);
            colorAttachmentView = this.a_recovered5[index];
         }

         a(commandEncoder, ModRenderPipelines.d, this.a_recovered5[3], this.o, gpuSampler);
         a(commandEncoder, ModRenderPipelines.d, this.o, this.d, gpuSampler);
      } finally {
         l.bi();
      }
   }

   private static GpuTexture a(GpuDevice gpuDevice, String text, int value, int value2) {
      return gpuDevice.createTexture(() -> "Daamky " + text, 12, TextureFormat.RGBA8, value, value2, 1, 1);
   }

   private void c(int value3, int value4) {
      if (this.a_recovered2 == null || value3 != this.st || value4 != this.v) {
         this.w();
         GpuDevice device2 = RenderSystem.getDevice();
         int[] values = new int[6];
         int[] values2 = new int[6];

         for (int index2 = 0; index2 < 6; index2++) {
            int value5 = 2 << index2;
            values[index2] = Math.max(1, (value3 + value5 - 1) / value5);
            values2[index2] = Math.max(1, (value4 + value5 - 1) / value5);
            this.a_recovered4[index2] = a(device2, "blur 1/" + value5, values[index2], values2[index2]);
            this.a_recovered5[index2] = device2.createTextureView(this.a_recovered4[index2]);
         }

         this.a_recovered1 = a(device2, "blur up 1/8", values[2], values2[2]);
         this.b = a(device2, "blur up 1/4", values[1], values2[1]);
         this.o = device2.createTextureView(this.a_recovered1);
         this.d = device2.createTextureView(this.b);
         GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
         this.a_recovered2 = TextureSetup.doubleTexture(this.d, gpuSampler2, this.a_recovered5[5], gpuSampler2);
         this.st = value3;
         this.v = value4;
      }
   }

   private void b(RuntimeException exception) {
      if (!this.co) {
         n.error("Daamky: blur pyramid failed, glass falls back to solid panels", exception);
      }

      this.co = true;
      this.an = false;
      this.w();
   }

   private void w() {
      for (int index3 = 0; index3 < 6; index3++) {
         if (this.a_recovered5[index3] != null) {
            this.a_recovered5[index3].close();
         }

         if (this.a_recovered4[index3] != null) {
            this.a_recovered4[index3].close();
         }

         this.a_recovered5[index3] = null;
         this.a_recovered4[index3] = null;
      }

      if (this.o != null) {
         this.o.close();
      }

      if (this.d != null) {
         this.d.close();
      }

      if (this.a_recovered1 != null) {
         this.a_recovered1.close();
      }

      if (this.b != null) {
         this.b.close();
      }

      this.o = this.d = null;
      this.a_recovered1 = this.b = null;
      this.a_recovered2 = null;
   }

   /** Daamky: the blurred backdrop is very expensive on phones, so it is off by default. */
   public static volatile boolean daamkyBlur;

   public TextureSetup c() {
      if (!daamkyBlur || this.co) {
         return null;
      }

      RenderTarget framebuffer = Minecraft.getInstance().getMainRenderTarget();

      try {
         this.c(framebuffer.width, framebuffer.height);
      } catch (RuntimeException exception2) {
         this.b(exception2);
         return null;
      }

      this.an = true;
      return this.a_recovered2;
   }

   private static void a(CommandEncoder commandEncoder2, RenderPipeline renderPipeline, GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, GpuSampler gpuSampler3) {
      try (RenderPass renderPass = commandEncoder2.createRenderPass(() -> "Daamky blur pyramid", gpuTextureView2, OptionalInt.empty())) {
         renderPass.setPipeline(renderPipeline);
         renderPass.bindTexture("InSampler", gpuTextureView, gpuSampler3);
         renderPass.draw(0, 3);
      }
   }

   public void ei() {
      if (daamkyBlur && this.an && !this.co) {
         RenderBudget.a(RenderBudget.np, ProfilingStage.POST_WORLD);

         try {
            this.an = false;
            this.dw();
         } catch (RuntimeException exception3) {
            this.b(exception3);
         } finally {
            RenderBudget.ht();
         }
      }
   }

   private BlurPyramid() {
   }

   public double i() {
      return l.c();
   }
}
