package ru.morevisuals.loader.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
   @Inject(method = "renderArmWithItem", at = @At("HEAD"))
   private void morevisuals$handIn(
      AbstractClientPlayer player,
      float partial,
      float pitch,
      InteractionHand hand,
      float swing,
      ItemStack stack,
      float equip,
      PoseStack pose,
      SubmitNodeCollector nodes,
      int light,
      CallbackInfo ci
   ) {
      pose.pushPose();
      MvHooks.Hands h = MvHooks.hands;
      if (h != null) {
         boolean main = hand == InteractionHand.MAIN_HAND;
         HumanoidArm arm = main ? player.getMainArm() : player.getMainArm().getOpposite();
         h.apply(pose, arm == HumanoidArm.RIGHT, main);
      }

      MvHooks.handBase.set(pose.last().pose());
      MvHooks.handBaseNormal.set(pose.last().normal());
      MvHooks.handSwing = swing;
      MvHooks.handEquip = equip;
   }

   @Inject(method = "renderArmWithItem", at = @At("RETURN"))
   private void morevisuals$handOut(
      AbstractClientPlayer player,
      float partial,
      float pitch,
      InteractionHand hand,
      float swing,
      ItemStack stack,
      float equip,
      PoseStack pose,
      SubmitNodeCollector nodes,
      int light,
      CallbackInfo ci
   ) {
      pose.popPose();
   }

   @Inject(
      method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void morevisuals$item(
      LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack pose, SubmitNodeCollector nodes, int light, CallbackInfo ci
   ) {
      MvHooks.HeldItem h = MvHooks.heldItem;
      MvHooks.heldEntity = entity.getId();
      if (h != null && h.render(stack, context, pose, nodes, light)) {
         ci.cancel();
      }
   }

   @Inject(method = "swingArm", at = @At("HEAD"), cancellable = true)
   private void morevisuals$swing(float f, PoseStack pose, int side, HumanoidArm arm, CallbackInfo ci) {
      MvHooks.Swing s = MvHooks.swing;
      if (s != null && s.swing(pose, f, arm == HumanoidArm.RIGHT)) {
         ci.cancel();
      }
   }
}
