package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.WeatherRenderState;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherEffectRendererMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void qjangle$render(MultiBufferSource buffers, Vec3 camera, WeatherRenderState state, CallbackInfo ci) {
      QjangleHooks.Weather w = QjangleHooks.weather;
      if (w != null && w.ownPrecipitation()) {
         ci.cancel();
      }
   }

   @Inject(method = "tickRainParticles", at = @At("HEAD"), cancellable = true)
   private void qjangle$splashes(ClientLevel level, Camera camera, int ticks, ParticleStatus status, int radius, CallbackInfo ci) {
      QjangleHooks.Weather w = QjangleHooks.weather;
      if (w != null && w.ownPrecipitation()) {
         ci.cancel();
      }
   }
}
