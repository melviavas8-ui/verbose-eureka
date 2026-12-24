package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerSkinMixin {
   @Inject(method = "getSkin()Lnet/minecraft/world/entity/player/PlayerSkin;", at = @At("RETURN"), cancellable = true, require = 0)
   private void qjangle$nickSkin(CallbackInfoReturnable<PlayerSkin> cir) {
      QjangleHooks.Skin s = QjangleHooks.skin;
      if (s != null && (Object)this instanceof LocalPlayer) {
         PlayerSkin game = (PlayerSkin)cir.getReturnValue();
         if (game != null) {
            PlayerSkin mine = s.skin(game);
            if (mine != game) {
               cir.setReturnValue(mine);
            }
         }
      }
   }
}
