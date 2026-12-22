package ru.morevisuals.loader.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
   @Inject(method = "keyPress", at = @At("HEAD"))
   private void morevisuals$key(long window, int action, KeyEvent event, CallbackInfo ci) {
      if (window == Minecraft.getInstance().getWindow().handle()) {
         MvHooks.rawKey.key(event.key(), action, event.modifiers());
      }
   }
}
