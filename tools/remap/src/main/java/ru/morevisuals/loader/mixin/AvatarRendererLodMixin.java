package ru.morevisuals.loader.mixin;

import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(PlayerEntityRenderer.class)
public abstract class AvatarRendererLodMixin {
   @Inject(
      method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
      at = @At("TAIL"),
      require = 0
   )
   private void morevisuals$plainSkin(PlayerLikeEntity avatar, PlayerEntityRenderState state, float partial, CallbackInfo ci) {
      MvHooks.Optimize o = MvHooks.optimize;
      if (o != null && o.plainSkin(state.squaredDistanceToCamera)) {
         state.hatVisible = false;
         state.jacketVisible = false;
         state.leftPantsLegVisible = false;
         state.rightPantsLegVisible = false;
         state.leftSleeveVisible = false;
         state.rightSleeveVisible = false;
         state.capeVisible = false;
      }
   }
}
