package ru.morevisuals.loader.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.render.state.WeatherRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(WeatherRendering.class)
public abstract class WeatherEffectRendererMixin {
   @Inject(method = "renderPrecipitation", at = @At("HEAD"), cancellable = true)
   private void morevisuals$render(VertexConsumerProvider buffers, Vec3d camera, WeatherRenderState state, CallbackInfo ci) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null && w.ownPrecipitation()) {
         ci.cancel();
      }
   }

   @Inject(method = "addParticlesAndSound", at = @At("HEAD"), cancellable = true)
   private void morevisuals$splashes(ClientWorld level, Camera camera, int ticks, ParticlesMode status, int radius, CallbackInfo ci) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null && w.ownPrecipitation()) {
         ci.cancel();
      }
   }
}
