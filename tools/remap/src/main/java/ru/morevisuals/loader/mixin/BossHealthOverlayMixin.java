package ru.morevisuals.loader.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(BossBarHud.class)
public abstract class BossHealthOverlayMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void morevisuals$down(DrawContext graphics, CallbackInfo ci) {
      MvHooks.Bosses b = MvHooks.bossbar;
      if (b != null && b.render(graphics)) {
         ci.cancel();
      } else {
         MvHooks.a(graphics, "game.bossbar");
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void morevisuals$back(DrawContext graphics, CallbackInfo ci) {
      graphics.getMatrices().popMatrix();
   }
}
