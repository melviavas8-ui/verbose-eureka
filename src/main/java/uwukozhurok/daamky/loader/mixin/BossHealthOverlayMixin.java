package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void qjangle$down(GuiGraphics graphics, CallbackInfo ci) {
      QjangleHooks.Bosses b = QjangleHooks.bossbar;
      if (b != null && b.render(graphics)) {
         ci.cancel();
      } else {
         QjangleHooks.a(graphics, "game.bossbar");
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void qjangle$back(GuiGraphics graphics, CallbackInfo ci) {
      graphics.pose().popMatrix();
   }
}
