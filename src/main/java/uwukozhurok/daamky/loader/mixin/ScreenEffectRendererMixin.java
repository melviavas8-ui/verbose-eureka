package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
   @WrapOperation(
      method = "renderScreenEffect",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"
      )
   )
   private void qjangle$fire(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite, Operation<Void> original) {
      QjangleHooks.NoRender n = QjangleHooks.noRender;
      if (n == null || !n.fire()) {
         original.call(new Object[]{pose, buffers, sprite});
      }
   }
}
