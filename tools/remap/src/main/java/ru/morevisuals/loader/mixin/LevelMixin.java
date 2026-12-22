package ru.morevisuals.loader.mixin;

import java.util.function.LongUnaryOperator;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;

@Mixin(World.class)
public abstract class LevelMixin {
   @Inject(method = "getRainGradient", at = @At("RETURN"), cancellable = true)
   private void morevisuals$rain(float partial, CallbackInfoReturnable<Float> cir) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null && (Object)this instanceof ClientWorld) {
         cir.setReturnValue(w.rain(cir.getReturnValueF()));
      }
   }

   @Inject(method = "getThunderGradient", at = @At("RETURN"), cancellable = true)
   private void morevisuals$thunder(float partial, CallbackInfoReturnable<Float> cir) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null && (Object)this instanceof ClientWorld) {
         cir.setReturnValue(w.thunder(cir.getReturnValueF()));
      }
   }

   @Inject(method = "getTimeOfDay", at = @At("RETURN"), cancellable = true)
   private void morevisuals$dayTime(CallbackInfoReturnable<Long> cir) {
      LongUnaryOperator t = MvHooks.dayTime;
      if (t != null && (Object)this instanceof ClientWorld) {
         cir.setReturnValue(t.applyAsLong(cir.getReturnValueJ()));
      }
   }
}
