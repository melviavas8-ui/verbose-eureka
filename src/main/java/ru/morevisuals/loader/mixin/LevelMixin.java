package ru.morevisuals.loader.mixin;

import java.util.function.LongUnaryOperator;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;

@Mixin(Level.class)
public abstract class LevelMixin {
   @Inject(method = "getRainLevel", at = @At("RETURN"), cancellable = true)
   private void morevisuals$rain(float partial, CallbackInfoReturnable<Float> cir) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null && (Object)this instanceof ClientLevel) {
         cir.setReturnValue(w.rain(cir.getReturnValueF()));
      }
   }

   @Inject(method = "getThunderLevel", at = @At("RETURN"), cancellable = true)
   private void morevisuals$thunder(float partial, CallbackInfoReturnable<Float> cir) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null && (Object)this instanceof ClientLevel) {
         cir.setReturnValue(w.thunder(cir.getReturnValueF()));
      }
   }

   @Inject(method = "getDayTime", at = @At("RETURN"), cancellable = true)
   private void morevisuals$dayTime(CallbackInfoReturnable<Long> cir) {
      LongUnaryOperator t = MvHooks.dayTime;
      if (t != null && (Object)this instanceof ClientLevel) {
         cir.setReturnValue(t.applyAsLong(cir.getReturnValueJ()));
      }
   }
}
