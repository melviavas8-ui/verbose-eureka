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

@Mixin(ClientLevel.class)
public abstract class CrystalLevelMixin {
   @Inject(method="addEntity(Lnet/minecraft/world/entity/Entity;)V", at=@At("RETURN"))
   private void meowz3r$entity(net.minecraft.world.entity.Entity entity, CallbackInfo ci) {
      if (entity instanceof net.minecraft.world.entity.boss.enderdragon.EndCrystal)
         CrystalAuraModule.INSTANCE.method5754(entity);
   }
}
