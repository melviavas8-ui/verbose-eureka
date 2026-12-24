package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(targets = "net/minecraft/client/gui/components/ChatComponent$DrawingBackgroundGraphicsAccess")
public abstract class ChatBackgroundGraphicsMixin {
   @Shadow
   @Final
   private GuiGraphics graphics;

   @Inject(method = "fill", at = @At("HEAD"), cancellable = true)
   private void qjangle$fill(int x0, int y0, int x1, int y1, int argb, CallbackInfo ci) {
      QjangleHooks.Chat h = QjangleHooks.chat;
      if (h != null && h.fill(this.graphics, x0, y0, x1, y1, argb)) {
         ci.cancel();
      }
   }

   @WrapOperation(method = "handleTag", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
   private void qjangle$tag(GuiGraphics g, int x0, int y0, int x1, int y1, int argb, Operation<Void> original) {
      QjangleHooks.Chat h = QjangleHooks.chat;
      if (h == null || !h.tag(g, x0, y0, x1, y1, argb)) {
         original.call(new Object[]{g, x0, y0, x1, y1, argb});
      }
   }
}
