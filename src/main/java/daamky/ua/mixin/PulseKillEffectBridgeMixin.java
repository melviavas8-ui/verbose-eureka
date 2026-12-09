package daamky.ua.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import daamky.ua.api.module.impl.visual.NewKillEffect;

@Mixin(targets = "local.killeffect.KillEffectClient", remap = false)
public abstract class PulseKillEffectBridgeMixin {
    @Inject(method = "onInitializeClient", at = @At("TAIL"), remap = false)
    private void daamky$syncPulseSettings(CallbackInfo ci) {
        NewKillEffect.onPulseInitialized();
    }

    @Redirect(
            method = "tick",
            at = @At(value = "INVOKE", target = "Llocal/killeffect/GameCompat;consumeToggleKey()Z"),
            remap = false
    )
    private boolean daamky$disableStandalonePulseKeybind() {
        return false;
    }
}
