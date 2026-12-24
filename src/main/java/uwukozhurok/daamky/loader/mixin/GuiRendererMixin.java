package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {
   @Inject(method = "render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", at = @At("HEAD"))
   private void qjangle$beforeGui(GpuBufferSlice fog, CallbackInfo ci) {
      QjangleHooks.beforeGui.run();
   }

   @ModifyExpressionValue(
      method = "executeDraw(Lnet/minecraft/client/gui/render/GuiRenderer$Draw;Lcom/mojang/blaze3d/systems/RenderPass;Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer$Draw;pipeline()Lcom/mojang/blaze3d/pipeline/RenderPipeline;")
   )
   private RenderPipeline qjangle$draw(RenderPipeline pipeline) {
      QjangleHooks.guiDraw.draw(pipeline);
      return pipeline;
   }

   @Inject(
      method = "executeDrawRange(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/pipeline/RenderTarget;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;II)V",
      at = @At("RETURN")
   )
   private void qjangle$passEnd(CallbackInfo ci) {
      QjangleHooks.guiDraw.passEnd();
   }
}
