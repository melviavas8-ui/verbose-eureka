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

@Mixin(ClientPacketListener.class)
public abstract class CrystalPacketMixin {

   @Inject(method="handleBlockUpdate", at=@At("HEAD"))
   private void meowz3r_BlockUpdate(ClientboundBlockUpdatePacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleChunkBlocksUpdate", at=@At("HEAD"))
   private void meowz3r_SectionBlocksUpdate(ClientboundSectionBlocksUpdatePacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleEntityEvent", at=@At("HEAD"))
   private void meowz3r_EntityEvent(ClientboundEntityEventPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleExplosion", at=@At("HEAD"))
   private void meowz3r_Explode(ClientboundExplodePacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleBlockDestruction", at=@At("HEAD"))
   private void meowz3r_BlockDestruction(ClientboundBlockDestructionPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleAnimate", at=@At("HEAD"))
   private void meowz3r_Animate(ClientboundAnimatePacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleDamageEvent", at=@At("HEAD"))
   private void meowz3r_DamageEvent(ClientboundDamageEventPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handlePlayerCombatKill", at=@At("HEAD"))
   private void meowz3r_PlayerCombatKill(ClientboundPlayerCombatKillPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleMovePlayer", at=@At("HEAD"))
   private void meowz3r_PlayerPosition(ClientboundPlayerPositionPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleSetEquipment", at=@At("HEAD"))
   private void meowz3r_SetEquipment(ClientboundSetEquipmentPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleSetHealth", at=@At("HEAD"))
   private void meowz3r_SetHealth(ClientboundSetHealthPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleContainerSetSlot", at=@At("HEAD"))
   private void meowz3r_ContainerSetSlot(ClientboundContainerSetSlotPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleSetPlayerInventory", at=@At("HEAD"))
   private void meowz3r_SetPlayerInventory(ClientboundSetPlayerInventoryPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

   @Inject(method="handleContainerContent", at=@At("HEAD"))
   private void meowz3r_ContainerSetContent(ClientboundContainerSetContentPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().isSameThread()) CrystalAuraModule.INSTANCE.receive(packet);
   }

}
