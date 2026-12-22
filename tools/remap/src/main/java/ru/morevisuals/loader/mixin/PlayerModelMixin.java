package ru.morevisuals.loader.mixin;

import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerModelMixin {
   @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V", at = @At("RETURN"))
   private void morevisuals$pose(PlayerEntityRenderState state, CallbackInfo ci) {
      MvHooks.Pose p = MvHooks.pose;
      if (p != null) {
         p.apply((PlayerEntityModel)(Object)this, state);
      }

      MvHooks.Pose a = MvHooks.attackPose;
      if (a != null) {
         a.apply((PlayerEntityModel)(Object)this, state);
      }
   }
}
