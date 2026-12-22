package ru.morevisuals.loader.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void morevisuals$down(GuiGraphics graphics, CallbackInfo ci) {
      MvHooks.Bosses b = MvHooks.bossbar;
      if (b != null && b.render(graphics)) {
         ci.cancel();
      } else {
         MvHooks.a(graphics, "game.bossbar");
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void morevisuals$back(GuiGraphics graphics, CallbackInfo ci) {
      graphics.pose().popMatrix();
   }
}
