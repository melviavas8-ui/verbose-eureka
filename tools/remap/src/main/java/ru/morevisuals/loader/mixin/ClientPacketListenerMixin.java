package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPacketListenerMixin {
   @Shadow
   private ClientWorld world;

   @Inject(method = "onEntityStatus", at = @At("TAIL"))
   private void morevisuals$totem(EntityStatusS2CPacket packet, CallbackInfo ci) {
      MvHooks.Totem t = MvHooks.totem;
      if (t != null && packet.getStatus() == 35) {
         Entity e = packet.getEntity(this.world);
         if (e != null) {
            t.used(e);
         }
      }
   }

   @WrapOperation(
      method = "onEntityStatus",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/particle/ParticleManager;addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V"
      )
   )
   private void morevisuals$totemParticles(ParticleManager engine, Entity entity, ParticleEffect options, int lifetime, Operation<Void> original) {
      MvHooks.Totem t = MvHooks.totem;
      if (t == null || !t.replacesParticles()) {
         original.call(new Object[]{engine, entity, options, lifetime});
      }
   }
}
