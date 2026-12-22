package ru.morevisuals.loader.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(Screen.class)
public abstract class ScreenMixin {
   @Inject(method = "renderInGameBackground", at = @At("HEAD"), cancellable = true)
   private void morevisuals$background(DrawContext graphics, CallbackInfo ci) {
      MvHooks.Inventory inv = MvHooks.inventory;
      Screen self = (Screen)(Object)this;
      if (inv != null && self instanceof HandledScreen && inv.background(graphics, self)) {
         ci.cancel();
      }
   }
}
