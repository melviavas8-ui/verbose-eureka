package ru.morevisuals.loader.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.loader.CosmeticFeatureRenderer;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererSkinMixin {
   @Inject(
      method = "getRenderType(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/renderer/rendertype/RenderType;",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void morevisuals$solidSkin(
      LivingEntityRenderState state, boolean visible, boolean seeThrough, boolean glowing, CallbackInfoReturnable<RenderType> cir
   ) {
      MvHooks.Skin s = MvHooks.skin;
      if (s != null && visible && !seeThrough && !glowing && CosmeticFeatureRenderer.c(this) && s.takes(state)) {
         cir.setReturnValue(null);
      }
   }
}
