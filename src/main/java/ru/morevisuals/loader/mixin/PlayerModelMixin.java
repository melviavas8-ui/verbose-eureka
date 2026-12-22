package ru.morevisuals.loader.mixin;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
   @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
   private void morevisuals$pose(AvatarRenderState state, CallbackInfo ci) {
      MvHooks.Pose p = MvHooks.pose;
      if (p != null) {
         p.apply((PlayerModel)(Object)this, state);
      }

      MvHooks.Pose a = MvHooks.attackPose;
      if (a != null) {
         a.apply((PlayerModel)(Object)this, state);
      }
   }
}
