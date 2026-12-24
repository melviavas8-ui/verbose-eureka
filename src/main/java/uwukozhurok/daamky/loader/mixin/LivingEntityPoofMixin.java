package uwukozhurok.daamky.loader.mixin;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(LivingEntity.class)
public abstract class LivingEntityPoofMixin {
   @Inject(method = "makePoofParticles", at = @At("HEAD"), cancellable = true, require = 0)
   private void qjangle$noPoof(CallbackInfo ci) {
      Predicate<Entity> taken = QjangleHooks.bodies;
      if (taken != null && taken.test((Entity)(Object)this)) {
         ci.cancel();
      }
   }
}
