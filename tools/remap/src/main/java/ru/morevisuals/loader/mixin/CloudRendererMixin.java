package ru.morevisuals.loader.mixin;

import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.CloudRenderer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {
   @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
   private void morevisuals$clouds(int color, CloudRenderMode status, float height, Vec3d camera, long ticks, float partial, CallbackInfo ci) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null && w.ownClouds()) {
         ci.cancel();
      }
   }
}
