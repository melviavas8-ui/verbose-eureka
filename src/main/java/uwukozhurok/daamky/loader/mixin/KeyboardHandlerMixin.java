package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
   @Inject(method = "keyPress", at = @At("HEAD"))
   private void qjangle$key(long window, int action, KeyEvent event, CallbackInfo ci) {
      if (window == Minecraft.getInstance().getWindow().handle()) {
         QjangleHooks.rawKey.key(event.key(), action, event.modifiers());
      }
   }
}
