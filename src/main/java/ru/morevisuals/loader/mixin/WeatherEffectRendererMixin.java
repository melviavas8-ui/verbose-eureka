package ru.morevisuals.loader.mixin;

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
import ru.morevisuals.loader.MvHooks;

@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherEffectRendererMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void morevisuals$render(MultiBufferSource buffers, Vec3 camera, WeatherRenderState state, CallbackInfo ci) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null && w.ownPrecipitation()) {
         ci.cancel();
      }
   }

   @Inject(method = "tickRainParticles", at = @At("HEAD"), cancellable = true)
   private void morevisuals$splashes(ClientLevel level, Camera camera, int ticks, ParticleStatus status, int radius, CallbackInfo ci) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null && w.ownPrecipitation()) {
         ci.cancel();
      }
   }
}
