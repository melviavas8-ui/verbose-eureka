package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.client.gui.hud.ChatHud.Backend;
import net.minecraft.client.gui.hud.ChatHud.LineConsumer;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.loader.ConnectionMessages;

@Mixin(ChatHud.class)
public abstract class ChatComponentMixin {
   @Shadow
   @Final
   private List<ChatHudLine> messages;
   @Shadow
   @Final
   private List<Visible> visibleMessages;
   @Shadow
   private int scrolledLines;

   @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIZZ)V", at = @At("HEAD"))
   private void morevisuals$before(
      DrawContext graphics, TextRenderer font, int tick, int mouseX, int mouseY, boolean focused, boolean insertions, CallbackInfo ci
   ) {
      MvHooks.Chat h = MvHooks.chat;
      if (h != null) {
         h.before(graphics, this.visibleMessages, this.scrolledLines, tick, focused);
      }
   }

   @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIZZ)V", at = @At("RETURN"))
   private void morevisuals$after(
      DrawContext graphics, TextRenderer font, int tick, int mouseX, int mouseY, boolean focused, boolean insertions, CallbackInfo ci
   ) {
      MvHooks.Chat h = MvHooks.chat;
      if (h != null) {
         h.after(graphics);
      }
   }

   @WrapOperation(
      method = "render(Lnet/minecraft/client/gui/hud/ChatHud$Backend;IIZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/ChatHud$Backend;updatePose(Ljava/util/function/Consumer;)V")
   )
   private void morevisuals$slide(Backend access, Consumer<Matrix3x2f> pose, Operation<Void> original) {
      MvHooks.Chat h = MvHooks.chat;
      if (h == null) {
         original.call(new Object[]{access, pose});
      } else {
         float dy = h.offset();
         original.call(new Object[]{access, pose.andThen(m -> m.translate(0.0F, dy))});
      }
   }

   @WrapOperation(
      method = "forEachVisibleLine",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/ChatHud$LineConsumer;accept(Lnet/minecraft/client/gui/hud/ChatHudLine$Visible;IF)V")
   )
   private void morevisuals$line(LineConsumer consumer, Visible line, int index, float alpha, Operation<Void> original) {
      MvHooks.Chat h = MvHooks.chat;
      original.call(new Object[]{consumer, line, index, h == null ? alpha : h.alpha(line, alpha)});
   }

   @ModifyConstant(
      method = {"addVisibleMessage", "addMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V"},
      constant = @Constant(intValue = 100),
      require = 0
   )
   private int morevisuals$history(int vanilla) {
      MvHooks.Chat h = MvHooks.chat;
      return h == null ? vanilla : Math.max(vanilla, h.history());
   }

   @Inject(
      method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void morevisuals$mute(Text message, MessageSignatureData signature, MessageIndicator tag, CallbackInfo ci) {
      if (ConnectionMessages.a(message)) {
         ci.cancel();
      }
   }

   @ModifyVariable(
      method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
      at = @At("HEAD"),
      argsOnly = true
   )
   private Text morevisuals$incoming(Text message) {
      MvHooks.Chat h = MvHooks.chat;
      return h == null ? message : h.incoming(message, this.messages, this.visibleMessages);
   }
}
