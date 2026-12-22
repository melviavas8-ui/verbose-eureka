package ru.morevisuals.loader.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerSkinMixin {
   @Inject(method = "getSkin()Lnet/minecraft/entity/player/SkinTextures;", at = @At("RETURN"), cancellable = true, require = 0)
   private void morevisuals$nickSkin(CallbackInfoReturnable<SkinTextures> cir) {
      MvHooks.Skin s = MvHooks.skin;
      if (s != null && (Object)this instanceof ClientPlayerEntity) {
         SkinTextures game = (SkinTextures)cir.getReturnValue();
         if (game != null) {
            SkinTextures mine = s.skin(game);
            if (mine != game) {
               cir.setReturnValue(mine);
            }
         }
      }
   }
}
