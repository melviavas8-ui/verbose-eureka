package daamky.ua.mixin;

import daamky.ua.utils.render.world.ambience.DimasikWeatherRenderer;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces Minecraft's flat precipitation with the Dimasik GPU weather pass. */
@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherEffectRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void daamky$replaceVanillaPrecipitation(CallbackInfo ci) {
        if (DimasikWeatherRenderer.shouldReplaceVanillaWeather()) {
            ci.cancel();
        }
    }
}
