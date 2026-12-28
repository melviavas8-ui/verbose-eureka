package daamky.ua.mixin.training;

import daamky.training.Training;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldOpenFlows.class)
public abstract class TrainingWorldOpenMixin {
    @Inject(method = "openWorld(Ljava/lang/String;Ljava/lang/Runnable;)V", at = @At("HEAD"), cancellable = true)
    private void daamky$restartTraining(String id, Runnable failed, CallbackInfo ci) {
        if (Training.redirectOldArena(Minecraft.getInstance(), id, failed)) ci.cancel();
    }
}
