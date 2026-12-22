package ru.morevisuals.loader.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(Entity.class)
public abstract class EntityMixin {
   @Inject(method = "spawnSprintingParticles", at = @At("HEAD"), cancellable = true)
   private void morevisuals$snowDust(CallbackInfo ci) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null) {
         Entity self = (Entity)(Object)this;
         if (self.getEntityWorld().isClient() && w.coversFootDust(self.getX(), self.getY(), self.getZ())) {
            ci.cancel();
         }
      }
   }
}
