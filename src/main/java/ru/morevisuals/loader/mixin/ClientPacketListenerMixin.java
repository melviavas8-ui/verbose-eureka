package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
   @Shadow
   private ClientLevel level;

   @Inject(method = "handleEntityEvent", at = @At("TAIL"))
   private void morevisuals$totem(ClientboundEntityEventPacket packet, CallbackInfo ci) {
      MvHooks.Totem t = MvHooks.totem;
      if (t != null && packet.getEventId() == 35) {
         Entity e = packet.getEntity(this.level);
         if (e != null) {
            t.used(e);
         }
      }
   }

   @WrapOperation(
      method = "handleEntityEvent",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/particle/ParticleEngine;createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V"
      )
   )
   private void morevisuals$totemParticles(ParticleEngine engine, Entity entity, ParticleOptions options, int lifetime, Operation<Void> original) {
      MvHooks.Totem t = MvHooks.totem;
      if (t == null || !t.replacesParticles()) {
         original.call(new Object[]{engine, entity, options, lifetime});
      }
   }
}
