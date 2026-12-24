package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.client.gui.components.ChatComponent.LineConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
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
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.loader.ConnectionMessages;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
   @Shadow
   @Final
   private List<GuiMessage> allMessages;
   @Shadow
   @Final
   private List<Line> trimmedMessages;
   @Shadow
   private int chatScrollbarPos;

   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("HEAD"))
   private void qjangle$before(
      GuiGraphics graphics, Font font, int tick, int mouseX, int mouseY, boolean focused, boolean insertions, CallbackInfo ci
   ) {
      QjangleHooks.Chat h = QjangleHooks.chat;
      if (h != null) {
         h.before(graphics, this.trimmedMessages, this.chatScrollbarPos, tick, focused);
      }
   }

   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("RETURN"))
   private void qjangle$after(
      GuiGraphics graphics, Font font, int tick, int mouseX, int mouseY, boolean focused, boolean insertions, CallbackInfo ci
   ) {
      QjangleHooks.Chat h = QjangleHooks.chat;
      if (h != null) {
         h.after(graphics);
      }
   }

   @WrapOperation(
      method = "render(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IIZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;updatePose(Ljava/util/function/Consumer;)V")
   )
   private void qjangle$slide(ChatGraphicsAccess access, Consumer<Matrix3x2f> pose, Operation<Void> original) {
      QjangleHooks.Chat h = QjangleHooks.chat;
      if (h == null) {
         original.call(new Object[]{access, pose});
      } else {
         float dy = h.offset();
         original.call(new Object[]{access, pose.andThen(m -> m.translate(0.0F, dy))});
      }
   }

   @WrapOperation(
      method = "forEachLine",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent$LineConsumer;accept(Lnet/minecraft/client/GuiMessage$Line;IF)V")
   )
   private void qjangle$line(LineConsumer consumer, Line line, int index, float alpha, Operation<Void> original) {
      QjangleHooks.Chat h = QjangleHooks.chat;
      original.call(new Object[]{consumer, line, index, h == null ? alpha : h.alpha(line, alpha)});
   }

   @ModifyConstant(
      method = {"addMessageToDisplayQueue", "addMessageToQueue(Lnet/minecraft/client/GuiMessage;)V"},
      constant = @Constant(intValue = 100),
      require = 0
   )
   private int qjangle$history(int vanilla) {
      QjangleHooks.Chat h = QjangleHooks.chat;
      return h == null ? vanilla : Math.max(vanilla, h.history());
   }

   @Inject(
      method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void qjangle$mute(Component message, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
      if (ConnectionMessages.a(message)) {
         ci.cancel();
      }
   }

   @ModifyVariable(
      method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
      at = @At("HEAD"),
      argsOnly = true
   )
   private Component qjangle$incoming(Component message) {
      QjangleHooks.Chat h = QjangleHooks.chat;
      return h == null ? message : h.incoming(message, this.allMessages, this.trimmedMessages);
   }
}
