package ru.morevisuals.loader.mixin;

import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {
   @Inject(method = "tick", at = @At("RETURN"))
   private void morevisuals$sprint(CallbackInfo ci) {
      MvHooks.Sprint s = MvHooks.sprint;
      if (s != null) {
         PlayerInput k = this.playerInput;
         boolean pushed = !k.forward() && s.forward();
         boolean forward = k.forward() || pushed;
         boolean run = forward && !k.backward() && s.hold();
         if (pushed || run) {
            this.playerInput = new PlayerInput(forward, k.backward(), k.left(), k.right(), k.jump(), k.sneak(), k.sprint() || run);
            if (pushed) {
               this.movementVector = new Vec2f(this.movementVector.x, 1.0F).normalize();
            }
         }
      }
   }
}
