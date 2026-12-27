package daamky.ua.mixin.training;

import daamky.training.Training;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "carpet.helpers.EntityPlayerActionPack", remap = false)
public abstract class TrainingEatingMixin {
    @Inject(method = "onUpdate()V", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void daamky$allowCompleteFoodUse(CallbackInfo ci) {
        if (Training.isEating(this)) ci.cancel();
    }
}
