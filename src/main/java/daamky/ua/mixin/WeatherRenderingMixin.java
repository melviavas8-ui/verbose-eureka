package daamky.ua.mixin;

import daamky.ua.api.module.impl.visual.Ambience;
import net.minecraft.client.renderer.state.WeatherRenderState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses vanilla rain/snow quads while the daamky Ambience weather overlay
 * is active. The module's own post-process shader draws the precipitation, so
 * the vanilla slab-like streaks would only double up and look wrong.
 */
@Mixin(value={WeatherEffectRenderer.class})
public abstract class WeatherRenderingMixin {
    @Inject(method={"render"}, at={@At(value="HEAD")}, cancellable=true)
    private void daamky$hideVanillaWeather(MultiBufferSource consumers, Vec3 cameraPos, WeatherRenderState state, CallbackInfo ci) {
        Ambience ambience = Ambience.getInstance();
        if (ambience != null && ambience.hasWeatherSkyOverlay()) {
            ci.cancel();
        }
    }
}
