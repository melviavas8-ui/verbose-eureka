package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererLodMixin {
   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
      at = @At("TAIL"),
      require = 0
   )
   private void qjangle$plainSkin(Avatar avatar, AvatarRenderState state, float partial, CallbackInfo ci) {
      QjangleHooks.Optimize o = QjangleHooks.optimize;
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
