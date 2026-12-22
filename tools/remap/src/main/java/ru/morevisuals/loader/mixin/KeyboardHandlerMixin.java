package ru.morevisuals.loader.mixin;

import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(Keyboard.class)
public abstract class KeyboardHandlerMixin {
   @Inject(method = "onKey", at = @At("HEAD"))
   private void morevisuals$key(long window, int action, KeyInput event, CallbackInfo ci) {
      if (window == MinecraftClient.getInstance().getWindow().getHandle()) {
         MvHooks.rawKey.key(event.key(), action, event.modifiers());
      }
   }
}
