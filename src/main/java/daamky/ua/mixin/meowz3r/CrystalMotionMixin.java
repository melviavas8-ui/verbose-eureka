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

@Mixin(LocalPlayer.class)
public abstract class CrystalMotionMixin {
   @Inject(method="sendPosition", at=@At("RETURN"))
   private void meowz3r$motion(CallbackInfo ci) {
      CrystalAuraModule.INSTANCE.method5752();
   }
}
