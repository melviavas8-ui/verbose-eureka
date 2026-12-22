package ru.morevisuals.loader.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin({ConnectScreen.class, LevelLoadingScreen.class, ProgressScreen.class})
public abstract class LoadingScreensMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void morevisuals$render(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      if (MvHooks.loadingScreen.render((Screen)(Object)this, graphics, mouseX, mouseY, partial)) {
         ci.cancel();
      }
   }
}
