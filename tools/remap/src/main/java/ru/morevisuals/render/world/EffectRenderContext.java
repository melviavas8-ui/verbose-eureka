package ru.morevisuals.render.world;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class EffectRenderContext {
   public static volatile boolean bu;
   private static @Nullable Immediate a_recovered1;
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
            a_recovered1 = VertexConsumerProvider.immediate(new BufferAllocator(1048576));
         }

         GpuBufferSlice projectionMatrixBuffer = RenderSystem.getProjectionMatrixBuffer();
         ProjectionType projectionType = RenderSystem.getProjectionType();
         RenderSystem.setProjectionMatrix(gpuBufferSlice, a_recovered3);

         try {
            MatrixStack matrices = new MatrixStack();
            matrices.peek().getPositionMatrix().set(matrix4f);
            matrices.peek().getNormalMatrix().set(new Matrix3f(matrix4f));
            consumer.accept(new EffectRenderContext.Data(matrices.peek(), a_recovered1));
            a_recovered1.draw();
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

   public record Data(Entry pose, VertexConsumerProvider buffers) {
   }
}
