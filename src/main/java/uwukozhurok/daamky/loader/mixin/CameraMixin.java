package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(Camera.class)
public abstract class CameraMixin {
   @Shadow
   private float xRot;
   @Shadow
   private float yRot;

   @Shadow
   protected abstract void setRotation(float amount, float amount2);

   @Inject(method = "setup", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;move(FFF)V", ordinal = 0))
   private void qjangle$orbit(Level level, Entity entity, boolean detached, boolean mirror, float partial, CallbackInfo ci) {
      QjangleHooks.Orbit o = QjangleHooks.orbit;
      if (o != null) {
         float[] r = o.at(this.yRot, this.xRot);
         if (r != null) {
            this.setRotation(r[0], r[1]);
         }
      }
   }
}
