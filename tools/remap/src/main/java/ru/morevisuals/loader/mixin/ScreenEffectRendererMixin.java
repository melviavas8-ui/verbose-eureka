package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.morevisuals.loader.MvHooks;

@Mixin(InGameOverlayRenderer.class)
public abstract class ScreenEffectRendererMixin {
   @WrapOperation(
      method = "renderOverlays",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/InGameOverlayRenderer;renderFireOverlay(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/texture/Sprite;)V"
      )
   )
   private void morevisuals$fire(MatrixStack pose, VertexConsumerProvider buffers, Sprite sprite, Operation<Void> original) {
      MvHooks.NoRender n = MvHooks.noRender;
      if (n == null || !n.fire()) {
         original.call(new Object[]{pose, buffers, sprite});
      }
   }
}
