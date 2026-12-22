package ru.morevisuals.loader.mixin;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.loader.CosmeticFeatureRenderer;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererSkinMixin {
   @Inject(
      method = "getRenderLayer(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/render/RenderLayer;",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void morevisuals$solidSkin(
      LivingEntityRenderState state, boolean visible, boolean seeThrough, boolean glowing, CallbackInfoReturnable<RenderLayer> cir
   ) {
      MvHooks.Skin s = MvHooks.skin;
      if (s != null && visible && !seeThrough && !glowing && CosmeticFeatureRenderer.c(this) && s.takes(state)) {
         cir.setReturnValue(null);
      }
   }
}
