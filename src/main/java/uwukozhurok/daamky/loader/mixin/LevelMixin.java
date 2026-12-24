package uwukozhurok.daamky.loader.mixin;

import java.util.function.LongUnaryOperator;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(Level.class)
public abstract class LevelMixin {
   @Inject(method = "getRainLevel", at = @At("RETURN"), cancellable = true)
   private void qjangle$rain(float partial, CallbackInfoReturnable<Float> cir) {
      QjangleHooks.Weather w = QjangleHooks.weather;
      if (w != null && (Object)this instanceof ClientLevel) {
         cir.setReturnValue(w.rain(cir.getReturnValueF()));
      }
   }

   @Inject(method = "getThunderLevel", at = @At("RETURN"), cancellable = true)
   private void qjangle$thunder(float partial, CallbackInfoReturnable<Float> cir) {
      QjangleHooks.Weather w = QjangleHooks.weather;
      if (w != null && (Object)this instanceof ClientLevel) {
         cir.setReturnValue(w.thunder(cir.getReturnValueF()));
      }
   }

   @Inject(method = "getDayTime", at = @At("RETURN"), cancellable = true)
   private void qjangle$dayTime(CallbackInfoReturnable<Long> cir) {
      LongUnaryOperator t = QjangleHooks.dayTime;
      if (t != null && (Object)this instanceof ClientLevel) {
         cir.setReturnValue(t.applyAsLong(cir.getReturnValueJ()));
      }
   }
}
