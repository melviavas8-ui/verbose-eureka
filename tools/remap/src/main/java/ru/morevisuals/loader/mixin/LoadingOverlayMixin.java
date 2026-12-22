package ru.morevisuals.loader.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(SplashOverlay.class)
public abstract class LoadingOverlayMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void morevisuals$render(DrawContext graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      if (!MvHooks.vanillaOverlay) {
         if (MvHooks.loadingOverlay.render((SplashOverlay)(Object)this, graphics, mouseX, mouseY, partial)) {
            ci.cancel();
         }
      }
   }
}
