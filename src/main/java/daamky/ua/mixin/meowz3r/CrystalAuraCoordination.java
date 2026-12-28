package daamky.ua.mixin.meowz3r;

import daamky.ua.api.module.impl.combat.AuraModule;
import daamky.ua.api.module.impl.combat.meowz3r.CrystalAuraModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AuraModule.class, remap = false)
public abstract class CrystalAuraCoordination {
   @Inject(method = "performAuraAttack", at = @At("HEAD"), cancellable = true, remap = false)
   private void meowz3r$deferAttack(CallbackInfo ci) {
      if (CrystalAuraModule.INSTANCE.method5745(AuraModule.target)) ci.cancel();
   }
}
