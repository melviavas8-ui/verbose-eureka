package ru.morevisuals.loader.mixin;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererLodMixin {
   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
      at = @At("TAIL"),
      require = 0
   )
   private void morevisuals$plainSkin(Avatar avatar, AvatarRenderState state, float partial, CallbackInfo ci) {
      MvHooks.Optimize o = MvHooks.optimize;
      if (o != null && o.plainSkin(state.distanceToCameraSq)) {
         state.showHat = false;
         state.showJacket = false;
         state.showLeftPants = false;
         state.showRightPants = false;
         state.showLeftSleeve = false;
         state.showRightSleeve = false;
         state.showCape = false;
      }
   }
}
