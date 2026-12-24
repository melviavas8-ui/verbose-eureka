package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void qjangle$render(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      if (!QjangleHooks.vanillaOverlay) {
         if (QjangleHooks.loadingOverlay.render((LoadingOverlay)(Object)this, graphics, mouseX, mouseY, partial)) {
            ci.cancel();
         }
      }
   }
}
