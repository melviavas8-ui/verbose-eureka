package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(targets = "net/minecraft/client/gui/hud/ChatHud$Interactable")
public abstract class ChatFocusedGraphicsMixin {
   @Shadow
   @Final
   private DrawContext context;

   @Inject(method = "fill", at = @At("HEAD"), cancellable = true)
   private void morevisuals$fill(int x0, int y0, int x1, int y1, int argb, CallbackInfo ci) {
      MvHooks.Chat h = MvHooks.chat;
      if (h != null && h.fill(this.context, x0, y0, x1, y1, argb)) {
         ci.cancel();
      }
   }

   @WrapOperation(method = "indicator", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"))
   private void morevisuals$tag(DrawContext g, int x0, int y0, int x1, int y1, int argb, Operation<Void> original) {
      MvHooks.Chat h = MvHooks.chat;
      if (h == null || !h.tag(g, x0, y0, x1, y1, argb)) {
         original.call(new Object[]{g, x0, y0, x1, y1, argb});
      }
   }
}
