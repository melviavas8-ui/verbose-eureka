package daamky.ua.mixin.meowz3r;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import daamky.ua.api.module.impl.combat.meowz3r.CrystalAuraModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.*;

@Mixin(Minecraft.class)
public abstract class CrystalTickMixin {
   @Inject(method={"handleKeybinds","startUseItem"}, at=@At("HEAD"))
   private void meowz3r$input(CallbackInfo ci) {
      CrystalAuraModule.INSTANCE.method5750();
   }
   @Inject(method="tick", at=@At(value="FIELD", target="Lnet/minecraft/client/Minecraft;overlay:Lnet/minecraft/client/gui/screens/Overlay;", opcode=180, ordinal=2), require=0)
   private void meowz3r$tick(CallbackInfo ci) {
      CrystalAuraModule.INSTANCE.method5750();
   }
   @Redirect(method="continueAttack", at=@At(value="INVOKE", target="Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;stopDestroyBlock()V"))
   private void meowz3r$keepDig(MultiPlayerGameMode mode) {
      if (!CrystalAuraModule.INSTANCE.method5743()) mode.stopDestroyBlock();
   }
}
