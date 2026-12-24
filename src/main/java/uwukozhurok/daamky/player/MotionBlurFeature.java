package uwukozhurok.daamky.player;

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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.CpuTimer;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.island.IslandNotification;
import uwukozhurok.daamky.island.NotificationQueue;

public final class MotionBlurFeature extends Feature {
   private SettingTypes.FloatSetting au;
   private int nt;
   private int az;
   private static final float sb = 0.025000002F;
   private boolean fi;
   private Vec3 e;
   private boolean y;
   private final Matrix4f c = new Matrix4f();
   public static final String ev = "player.motion_blur";
   private SettingTypes.FloatSetting ac_recovered1;
   private long ac_recovered2;
   private GpuTexture o;
   private boolean ag;
   public static float fa;
   private SettingTypes.EnumSetting g;
   private GpuTextureView a;
   private CpuTimer f;
   public static int vg;
   private SettingTypes.EnumSetting bg;
   private GpuTextureView p;
   private static final Logger l = LoggerFactory.getLogger("Daamky");
   private GpuTexture i;

   @Override
   protected void a(ConfigManager configManager) {
      this.g = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".mode", MotionBlurFeature.Mode.class, MotionBlurFeature.Mode.CAMERA));
      this.au = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".shutter", 45.0F, 360.0F, 180.0F, 15.0F).a(result -> Math.round(result) + "°"));
      this.au.a(() -> this.g.a() == MotionBlurFeature.Mode.CAMERA);
      this.bg = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".quality", MotionBlurFeature.Mode2.class, MotionBlurFeature.Mode2.BALANCED));
      this.bg.a(() -> this.g.a() == MotionBlurFeature.Mode.CAMERA);
      this.ac_recovered1 = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".trail", 0.3F, 0.8F, 0.5F, 0.05F).a(result2 -> Math.round(result2 * 100.0F) + " %")
      );
      this.ac_recovered1.a(() -> this.g.a() == MotionBlurFeature.Mode.TRAIL);
   }

   private void fd() {
      if (this.a != null) {
         this.a.close();
      }

      if (this.p != null) {
         this.p.close();
      }

      if (this.o != null) {
         this.o.close();
      }

      if (this.i != null) {
         this.i.close();
      }

      this.a = this.p = null;
      this.o = this.i = null;
      this.ag = this.fi = false;
   }

   @Override
   protected void ah() {
      HandRenderState.b(null);
      this.fd();
   }

   private void d(int value, int value2) {
      if (this.o == null || value != this.nt || value2 != this.az) {
         this.fd();
         GpuDevice device = RenderSystem.getDevice();
         byte value3 = 5;
         this.o = device.createTexture(() -> "Daamky motion blur copy", value3, TextureFormat.RGBA8, value, value2, 1, 1);
         this.i = device.createTexture(() -> "Daamky motion blur last frame", value3, TextureFormat.RGBA8, value, value2, 1, 1);
         this.a = device.createTextureView(this.o);
         this.p = device.createTextureView(this.i);
         this.nt = value;
         this.az = value2;
         this.ag = false;
      }
   }

   public MotionBlurFeature() {
      super(
         FeatureDescriptor.b("player.motion_blur")
            .a(FeatureCategory.PLAYER)
            .a("spark")
            .a(0, 2)
            .c("motion blur", "blur", "размытие", "размытие движения", "моушн блюр", "блюр", "след")
            .a()
      );
      this.e = Vec3.ZERO;
      this.ac_recovered2 = -1L;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      HandRenderState.ce();
      this.fi = this.ag = false;
      HandRenderState.b(this::bn);
      if (Minecraft.getInstance().level != null) {
         NotificationQueue.a_method204(
            IslandNotification.a(
               "mercury.motion_blur",
               55,
               4.0F,
               IslandNotification.Preset.REGULAR,
               null,
               Translations.y("qjangle.motion_blur.warn_title"),
               Translations.y("qjangle.motion_blur.warn"),
               IslandNotification.Mode.INFO
            )
         );
      }
   }

   private void e(Minecraft client2) {
      Matrix4f matrix4f = new Matrix4f(HandRenderState.e).mul(HandRenderState.d);
      Vec3 vec3d = HandRenderState.k;
      boolean enabled = this.g.a() == MotionBlurFeature.Mode.TRAIL;
      RenderTarget framebuffer = client2.getMainRenderTarget();
      this.d(framebuffer.width, framebuffer.height);
      CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
      int textureWidth2 = framebuffer.width;
      int textureHeight2 = framebuffer.height;
      if (enabled && !this.ag) {
         commandEncoder.copyTextureToTexture(framebuffer.getColorTexture(), this.i, 0, 0, 0, 0, 0, textureWidth2, textureHeight2);
         this.ag = true;
         this.a(matrix4f, vec3d);
      } else if (!enabled && !this.fi && fa == 0.0F) {
         this.a(matrix4f, vec3d);
      } else {
         Vector3f vector3f = new Vector3f((float)(vec3d.x - this.e.x), (float)(vec3d.y - this.e.y), (float)(vec3d.z - this.e.z));
         Matrix4f matrix4f2 = this.c;
         if (fa != 0.0F) {
            matrix4f2 = new Matrix4f(HandRenderState.e).mul(new Matrix4f(HandRenderState.d).rotateY((float)Math.toRadians(fa)));
            vector3f.zero();
         }

         if (!enabled && vector3f.lengthSquared() > 16.0F) {
            this.a(matrix4f, vec3d);
         } else {
            if (this.f == null) {
               this.f = new CpuTimer("motion blur", RenderBudget.b("player.motion_blur"), ProfilingStage.POST_WORLD);
            }

            this.f.hr();

            try {
               commandEncoder.copyTextureToTexture(framebuffer.getColorTexture(), this.o, 0, 0, 0, 0, 0, textureWidth2, textureHeight2);
               Vector4f vector4f = enabled
                  ? new Vector4f((Float)this.ac_recovered1.a(), 0.0F, 0.0F, 1.0F)
                  : new Vector4f((Float)this.au.a() / 360.0F, ((MotionBlurFeature.Mode2)this.bg.a()).qn, 0.025000002F, 0.0F);
               GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(matrix4f).invert(), vector4f, vector3f, matrix4f2);
               GpuSampler gpuSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
               GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);

               try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Daamky motion blur", framebuffer.getColorTextureView(), OptionalInt.empty())) {
                  renderPass.setPipeline(ModRenderPipelines.z);
                  renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                  renderPass.bindTexture("InSampler", this.a, gpuSampler);
                  renderPass.bindTexture("DepthSampler", framebuffer.getDepthTextureView(), gpuSampler2);
                  renderPass.bindTexture("PrevSampler", enabled ? this.p : this.a, gpuSampler);
                  renderPass.draw(0, 3);
               }

               if (enabled) {
                  commandEncoder.copyTextureToTexture(framebuffer.getColorTexture(), this.i, 0, 0, 0, 0, 0, textureWidth2, textureHeight2);
               }
            } finally {
               this.f.bi();
            }

            vg++;
            this.a(matrix4f, vec3d);
         }
      }
   }

   private void a(Matrix4f matrix4f3, Vec3 vec3d2) {
      this.c.set(matrix4f3);
      this.e = vec3d2;
      this.fi = true;
   }

   private void bn() {
      if (!this.y) {
         Minecraft instance = Minecraft.getInstance();
         if (instance.level != null && HandRenderState.bq != this.ac_recovered2) {
            this.ac_recovered2 = HandRenderState.bq;

            try {
               this.e(instance);
            } catch (RuntimeException exception) {
               l.error("Daamky: motion blur failed, it stays off", exception);
               this.y = true;
               this.fd();
            }
         }
      }
   }

   public enum Mode {
      CAMERA,
      TRAIL;
   }

   public enum Mode2 {
      FAST(8),
      BALANCED(12),
      FINE(16);

      final int qn;

      Mode2(int value4) {
         this.qn = value4;
      }
   }
}
