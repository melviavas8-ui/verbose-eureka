package daamky.ua.utils.render.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/** Nightix Aurora sky shader adapted from Dimasik to Daamky's 1.21.11 render API. */
public final class AmbienceNightixAuroraRenderer {
   private static final long START_MILLIS = System.currentTimeMillis();
   private static final Identifier PIPELINE_ID = Identifier.fromNamespaceAndPath("daamky", "pipeline/world/ambience_nightix_aurora");
   private static final Identifier SHADER_ID = Identifier.fromNamespaceAndPath("daamky", "core/ambience_nightix_aurora");
   private static RenderPipeline pipeline;
   private static GpuBuffer settingsBuffer;
   private static GpuBuffer viewBuffer;
   private static GpuBuffer dummyVertexBuffer;
   private static boolean disabledAfterError;

   private AmbienceNightixAuroraRenderer() {
   }

   public static void render(
      RenderTarget target,
      Matrix4fc projection,
      Matrix4fc view,
      float strength,
      float speed,
      float scale,
      float stars,
      int primaryArgb,
      int secondaryArgb
   ) {
      if (disabledAfterError || target == null || target.getColorTextureView() == null || projection == null || view == null
         || target.width <= 0 || target.height <= 0) {
         return;
      }

      try {
         init();
         if (pipeline == null || settingsBuffer == null || viewBuffer == null) {
            return;
         }

         Matrix4f inverseProjection = new Matrix4f(projection).invert();
         Matrix4f inverseView = new Matrix4f(view).invert();
         if (!inverseProjection.isFinite() || !inverseView.isFinite()) {
            return;
         }

         CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
         try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer settings = stack.calloc(96);
            float time = (float)(System.currentTimeMillis() - START_MILLIS) / 1000.0F;
            settings.putFloat(0, target.width);
            settings.putFloat(4, target.height);
            settings.putFloat(8, time);
            settings.putFloat(12, 1.0F);
            putColor(settings, 16, primaryArgb);
            putColor(settings, 32, secondaryArgb);
            settings.putFloat(48, 1.0F);
            settings.putFloat(52, 1.0F);
            settings.putFloat(56, 1.0F);
            settings.putFloat(60, 1.0F);
            settings.putFloat(64, 0.0F);
            settings.putFloat(68, clamp(speed, 0.0F, 5.0F));
            settings.putFloat(72, clamp(scale, 0.01F, 8.0F));
            settings.putFloat(76, clamp(strength, 0.0F, 4.0F));
            settings.putFloat(80, clamp(stars, 0.0F, 1.0F));
            settings.putFloat(84, 0.0F);
            settings.putFloat(88, 0.0F);
            settings.putFloat(92, 0.0F);
            settings.position(0);
            encoder.writeToBuffer(settingsBuffer.slice(0L, 96L), settings);

            ByteBuffer matrices = stack.calloc(128);
            inverseProjection.get(0, matrices);
            inverseView.get(64, matrices);
            matrices.position(0);
            encoder.writeToBuffer(viewBuffer.slice(0L, 128L), matrices);
         }

         try (RenderPass pass = encoder.createRenderPass(() -> "daamky:ambience_nightix_aurora", target.getColorTextureView(), OptionalInt.empty())) {
            pass.setPipeline(pipeline);
            pass.setUniform("ShaderSkyData", settingsBuffer);
            pass.setUniform("AuroraView", viewBuffer);
            pass.setVertexBuffer(0, dummyVertexBuffer);
            pass.draw(0, 3);
         }
      } catch (Throwable error) {
         disabledAfterError = true;
         error.printStackTrace();
         close();
      }
   }

   public static boolean isDisabledAfterError() {
      return disabledAfterError;
   }

   public static void clear() {
      close();
   }

   private static void init() {
      if (pipeline == null) {
         pipeline = RenderPipelines.register(
            RenderPipeline.builder(new Snippet[0])
               .withLocation(PIPELINE_ID)
               .withVertexShader(SHADER_ID)
               .withFragmentShader(SHADER_ID)
               .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
               .withUniform("ShaderSkyData", UniformType.UNIFORM_BUFFER)
               .withUniform("AuroraView", UniformType.UNIFORM_BUFFER)
               .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
               .withDepthWrite(false)
               .withCull(false)
               .build()
         );
      }
      if (settingsBuffer == null || settingsBuffer.isClosed() || settingsBuffer.size() < 96L) {
         closeSettingsBuffer();
         settingsBuffer = RenderSystem.getDevice().createBuffer(() -> "daamky:ambience_nightix_settings", 136, 96L);
      }
      if (viewBuffer == null || viewBuffer.isClosed() || viewBuffer.size() < 128L) {
         closeViewBuffer();
         viewBuffer = RenderSystem.getDevice().createBuffer(() -> "daamky:ambience_nightix_view", 136, 128L);
      }
      if (dummyVertexBuffer == null || dummyVertexBuffer.isClosed()) {
         ByteBuffer dummyData = MemoryUtil.memAlloc(4);
         try {
            dummyData.putInt(0);
            dummyData.flip();
            dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "daamky:ambience_nightix_dummy_vertex", 40, dummyData);
         } finally {
            MemoryUtil.memFree(dummyData);
         }
      }
   }

   private static void putColor(ByteBuffer buffer, int offset, int argb) {
      buffer.putFloat(offset, ((argb >> 16) & 255) / 255.0F);
      buffer.putFloat(offset + 4, ((argb >> 8) & 255) / 255.0F);
      buffer.putFloat(offset + 8, (argb & 255) / 255.0F);
      buffer.putFloat(offset + 12, 1.0F);
   }

   private static float clamp(float value, float min, float max) {
      return Float.isFinite(value) ? Math.clamp(value, min, max) : min;
   }

   private static void close() {
      closeSettingsBuffer();
      closeViewBuffer();
      if (dummyVertexBuffer != null) {
         dummyVertexBuffer.close();
         dummyVertexBuffer = null;
      }
   }

   private static void closeSettingsBuffer() {
      if (settingsBuffer != null) {
         settingsBuffer.close();
         settingsBuffer = null;
      }
   }

   private static void closeViewBuffer() {
      if (viewBuffer != null) {
         viewBuffer.close();
         viewBuffer = null;
      }
   }
}
