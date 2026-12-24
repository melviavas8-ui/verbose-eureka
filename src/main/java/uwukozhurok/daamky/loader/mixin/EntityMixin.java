package uwukozhurok.daamky.loader.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(Entity.class)
public abstract class EntityMixin {
   @Inject(method = "spawnSprintParticle", at = @At("HEAD"), cancellable = true)
   private void qjangle$snowDust(CallbackInfo ci) {
      QjangleHooks.Weather w = QjangleHooks.weather;
      if (w != null) {
         Entity self = (Entity)(Object)this;
         if (self.level().isClientSide() && w.coversFootDust(self.getX(), self.getY(), self.getZ())) {
            ci.cancel();
         }
      }
   }
}
