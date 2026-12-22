package ru.morevisuals.loader.mixin;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(LivingEntity.class)
public abstract class LivingEntityPoofMixin {
   @Inject(method = "makePoofParticles", at = @At("HEAD"), cancellable = true, require = 0)
   private void morevisuals$noPoof(CallbackInfo ci) {
      Predicate<Entity> taken = MvHooks.bodies;
      if (taken != null && taken.test((Entity)(Object)this)) {
         ci.cancel();
      }
   }
}
