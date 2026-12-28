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
public interface CrystalInputAccess {
   @Accessor("lastSentInput") net.minecraft.world.entity.player.Input meowz3r$lastInput();
}
