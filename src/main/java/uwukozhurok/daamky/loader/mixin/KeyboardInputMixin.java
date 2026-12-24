package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
   @Inject(method = "tick", at = @At("RETURN"))
   private void qjangle$sprint(CallbackInfo ci) {
      QjangleHooks.Sprint s = QjangleHooks.sprint;
      if (s != null) {
         Input k = this.keyPresses;
         boolean pushed = !k.forward() && s.forward();
         boolean forward = k.forward() || pushed;
         boolean run = forward && !k.backward() && s.hold();
         if (pushed || run) {
            this.keyPresses = new Input(forward, k.backward(), k.left(), k.right(), k.jump(), k.shift(), k.sprint() || run);
            if (pushed) {
               this.moveVector = new Vec2(this.moveVector.x, 1.0F).normalized();
            }
         }
      }
   }
}
