package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
   @Inject(method = "onButton", at = @At("HEAD"))
   private void qjangle$button(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
      QjangleHooks.MouseButton m = QjangleHooks.mouseButton;
      if (m != null) {
         m.button(info.button(), action);
      }
   }

   @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
   private void qjangle$scroll(long window, double dx, double dy, CallbackInfo ci) {
      if (Minecraft.getInstance().screen == null && QjangleHooks.scroll.consume(dy)) {
         ci.cancel();
      }
   }

   @WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
   private void qjangle$look(LocalPlayer player, double dx, double dy, Operation<Void> original) {
      if (!QjangleHooks.look.turn(dx, dy)) {
         original.call(new Object[]{player, dx, dy});
      }
   }

   @ModifyArg(
      method = "turnPlayer",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"),
      index = 0
   )
   private double qjangle$turnX(double v) {
      return v * QjangleHooks.turnScale;
   }

   @ModifyArg(
      method = "turnPlayer",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"),
      index = 1
   )
   private double qjangle$turnY(double v) {
      return v * QjangleHooks.turnScale;
   }
}
