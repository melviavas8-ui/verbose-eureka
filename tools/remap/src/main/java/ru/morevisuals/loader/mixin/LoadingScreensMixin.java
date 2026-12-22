package ru.morevisuals.loader.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin({ConnectScreen.class, LevelLoadingScreen.class, ProgressScreen.class})
public abstract class LoadingScreensMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void morevisuals$render(DrawContext graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      if (MvHooks.loadingScreen.render((Screen)(Object)this, graphics, mouseX, mouseY, partial)) {
         ci.cancel();
      }
   }
}
