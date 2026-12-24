package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void qjangle$clouds(int color, CloudStatus status, float height, Vec3 camera, long ticks, float partial, CallbackInfo ci) {
      QjangleHooks.Weather w = QjangleHooks.weather;
      if (w != null && w.ownClouds()) {
         ci.cancel();
      }
   }
}
