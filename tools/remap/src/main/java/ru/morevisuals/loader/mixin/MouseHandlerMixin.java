package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(Mouse.class)
public abstract class MouseHandlerMixin {
   @Inject(method = "onMouseButton", at = @At("HEAD"))
   private void morevisuals$button(long window, MouseInput info, int action, CallbackInfo ci) {
      MvHooks.MouseButton m = MvHooks.mouseButton;
      if (m != null) {
         m.button(info.button(), action);
      }
   }

   @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
   private void morevisuals$scroll(long window, double dx, double dy, CallbackInfo ci) {
      if (MinecraftClient.getInstance().currentScreen == null && MvHooks.scroll.consume(dy)) {
         ci.cancel();
      }
   }

   @WrapOperation(method = "updateMouse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"))
   private void morevisuals$look(ClientPlayerEntity player, double dx, double dy, Operation<Void> original) {
      if (!MvHooks.look.turn(dx, dy)) {
         original.call(new Object[]{player, dx, dy});
      }
   }

   @ModifyArg(
      method = "updateMouse",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"),
      index = 0
   )
   private double morevisuals$turnX(double v) {
      return v * MvHooks.turnScale;
   }

   @ModifyArg(
      method = "updateMouse",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"),
      index = 1
   )
   private double morevisuals$turnY(double v) {
      return v * MvHooks.turnScale;
   }
}
