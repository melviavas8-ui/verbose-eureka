package daamky.ua.mixin.training;

import daamky.training.Training;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "carpet.patches.EntityPlayerMPFake", remap = false)
public abstract class TrainingRespawnMixin {
    @Inject(method = "respawn()V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void daamky$endDuel(CallbackInfo ci) {
        if (Training.preventRespawn(this)) ci.cancel();
    }
}
