package ru.morevisuals.loader.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(Screen.class)
public abstract class ScreenMixin {
   @Inject(method = "renderTransparentBackground", at = @At("HEAD"), cancellable = true)
   private void morevisuals$background(GuiGraphics graphics, CallbackInfo ci) {
      MvHooks.Inventory inv = MvHooks.inventory;
      Screen self = (Screen)(Object)this;
      if (inv != null && self instanceof AbstractContainerScreen && inv.background(graphics, self)) {
         ci.cancel();
      }
   }
}
