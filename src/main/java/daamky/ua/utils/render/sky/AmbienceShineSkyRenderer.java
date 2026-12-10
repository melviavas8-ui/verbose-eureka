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

/** Shine Sky shader adapted from Dimasik to Daamky's 1.21.11 render API. */
public final class AmbienceShineSkyRenderer {
   private static final long START_NANOS = System.nanoTime();
   private static final Identifier PIPELINE_ID = Identifier.fromNamespaceAndPath("daamky", "pipeline/world/ambience_shine_sky");
   private static final Identifier SHADER_ID = Identifier.fromNamespaceAndPath("daamky", "core/ambience_shine_sky");
   private static RenderPipeline pipeline;
   private static GpuBuffer uniformBuffer;
   private static GpuBuffer dummyVertexBuffer;
   private static boolean disabledAfterError;

   private AmbienceShineSkyRenderer() {
   }

   public static void render(
      RenderTarget target,
      Matrix4fc projection,
      Matrix4fc view,
      float strength,
      float softness,
      float coverage,
      int primaryArgb,
      int secondaryArgb
   ) {
      if (disabledAfterError || target == null || target.getColorTextureView() == null || projection == null || view == null
         || target.width <= 0 || target.height <= 0) {
         return;
      }

      try {
         init();
         if (pipeline == null || uniformBuffer == null) {
            return;
         }

         Matrix4f inverseViewProjection = new Matrix4f(projection).mul(view).invert();
         if (!inverseViewProjection.isFinite()) {
            return;
         }

         CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
         try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer data = stack.calloc(112);
            inverseViewProjection.get(0, data);
            putColor(data, 64, primaryArgb);
            putColor(data, 80, secondaryArgb);
            data.putFloat(96, (float)(System.nanoTime() - START_NANOS) / 1.0E9F);
            data.putFloat(100, clamp(strength, 0.0F, 4.0F));
            data.putFloat(104, clamp(softness, 0.0F, 1.0F));
            data.putFloat(108, clamp(coverage, 0.0F, 1.0F));
            data.position(0);
            encoder.writeToBuffer(uniformBuffer.slice(0L, 112L), data);
         }

         try (RenderPass pass = encoder.createRenderPass(() -> "daamky:ambience_shine_sky", target.getColorTextureView(), OptionalInt.empty())) {
            pass.setPipeline(pipeline);
            pass.setUniform("ShineSky", uniformBuffer);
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
               .withUniform("ShineSky", UniformType.UNIFORM_BUFFER)
               .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
               .withDepthWrite(false)
               .withCull(false)
               .build()
         );
      }
      if (uniformBuffer == null || uniformBuffer.isClosed() || uniformBuffer.size() < 112L) {
         if (uniformBuffer != null) {
            uniformBuffer.close();
         }
         uniformBuffer = RenderSystem.getDevice().createBuffer(() -> "daamky:ambience_shine_uniforms", 136, 112L);
      }
      if (dummyVertexBuffer == null || dummyVertexBuffer.isClosed()) {
         ByteBuffer dummyData = MemoryUtil.memAlloc(4);
         try {
            dummyData.putInt(0);
            dummyData.flip();
            dummyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "daamky:ambience_shine_dummy_vertex", 40, dummyData);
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
      if (uniformBuffer != null) {
         uniformBuffer.close();
         uniformBuffer = null;
      }
      if (dummyVertexBuffer != null) {
         dummyVertexBuffer.close();
         dummyVertexBuffer = null;
      }
   }
}
