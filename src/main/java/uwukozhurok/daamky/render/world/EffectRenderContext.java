package uwukozhurok.daamky.render.world;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class EffectRenderContext {
   public static volatile boolean bu;
   private static @Nullable BufferSource a_recovered1;
   private static boolean dq;
   public static int bt;
   private static @Nullable GpuBufferSlice a_recovered2;
   private static ProjectionType a_recovered3 = ProjectionType.PERSPECTIVE;

   public static void cc() {
      if (!dq) {
         dq = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext -> {
            a_recovered2 = RenderSystem.getProjectionMatrixBuffer();
            a_recovered3 = RenderSystem.getProjectionType();
         });
      }
   }

   public static void a(Matrix4f matrix4f, Consumer<EffectRenderContext.Data> consumer) {
      GpuBufferSlice gpuBufferSlice = a_recovered2;
      if (gpuBufferSlice != null) {
         if (a_recovered1 == null) {
            a_recovered1 = MultiBufferSource.immediate(new ByteBufferBuilder(1048576));
         }

         GpuBufferSlice projectionMatrixBuffer = RenderSystem.getProjectionMatrixBuffer();
         ProjectionType projectionType = RenderSystem.getProjectionType();
         RenderSystem.setProjectionMatrix(gpuBufferSlice, a_recovered3);

         try {
            PoseStack matrices = new PoseStack();
            matrices.last().pose().set(matrix4f);
            matrices.last().normal().set(new Matrix3f(matrix4f));
            consumer.accept(new EffectRenderContext.Data(matrices.last(), a_recovered1));
            a_recovered1.endBatch();
            bt++;
         } finally {
            if (projectionMatrixBuffer != null) {
               RenderSystem.setProjectionMatrix(projectionMatrixBuffer, projectionType);
            }
         }
      }
   }

   private EffectRenderContext() {
   }

   public record Data(Pose pose, MultiBufferSource buffers) {
   }
}
