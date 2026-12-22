package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {
   @Shadow
   protected EditBox input;

   protected ChatScreenMixin(Component title) {
      super(title);
   }

   @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 0), require = 0)
   private void morevisuals$input(GuiGraphics graphics, int x0, int y0, int x1, int y1, int argb, Operation<Void> original) {
      MvHooks.Chat h = MvHooks.chat;
      if (h == null || !h.input(graphics, x0, y0, x1, y1)) {
         original.call(new Object[]{graphics, x0, y0, x1, y1, argb});
      }
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void morevisuals$inset(CallbackInfo ci) {
      MvHooks.Chat h = MvHooks.chat;
      int inset = h == null ? 0 : h.inputInset();
      if (inset > 0 && this.input != null) {
         this.input.setX(this.input.getX() + inset);
         this.input.setWidth(this.input.getWidth() - inset - 2);
      }
   }

   @Inject(method = "render", at = @At("TAIL"))
   private void morevisuals$overlay(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      MvHooks.ChatMouse m = MvHooks.chatMouse;
      if (m != null) {
         m.render(graphics, mouseX, mouseY);
      }
   }

   @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
   private void morevisuals$press(MouseButtonEvent e, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
      MvHooks.ChatMouse m = MvHooks.chatMouse;
      if (m != null && m.mouse(0, e.x(), e.y(), e.button(), e.modifiers())) {
         cir.setReturnValue(true);
      }
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
      MvHooks.ChatMouse m = MvHooks.chatMouse;
      return m != null && m.mouse(1, click.x(), click.y(), click.button(), click.modifiers()) ? true : super.mouseDragged(click, offsetX, offsetY);
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent click) {
      MvHooks.ChatMouse m = MvHooks.chatMouse;
      return m != null && m.mouse(2, click.x(), click.y(), click.button(), click.modifiers()) ? true : super.mouseReleased(click);
   }
}
