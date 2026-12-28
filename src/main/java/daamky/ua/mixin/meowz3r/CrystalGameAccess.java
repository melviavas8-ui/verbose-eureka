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

@Mixin(MultiPlayerGameMode.class)
public interface CrystalGameAccess {
   @Accessor("destroyProgress") float meowz3r$progress();
   @Accessor("destroyProgress") void meowz3r$progress(float value);
   @Accessor("isDestroying") void meowz3r$destroying(boolean value);
   @Invoker("ensureHasSentCarriedItem") void meowz3r$sync();
   @Invoker("startPrediction") void meowz3r$predict(ClientLevel level, net.minecraft.client.multiplayer.prediction.PredictiveAction action);
}
