package ru.morevisuals.loader.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(HeldItemRenderer.class)
public abstract class ItemInHandRendererMixin {
   @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
   private void morevisuals$handIn(
      AbstractClientPlayerEntity player,
      float partial,
      float pitch,
      Hand hand,
      float swing,
      ItemStack stack,
      float equip,
      MatrixStack pose,
      OrderedRenderCommandQueue nodes,
      int light,
      CallbackInfo ci
   ) {
      pose.push();
      MvHooks.Hands h = MvHooks.hands;
      if (h != null) {
         boolean main = hand == Hand.MAIN_HAND;
         Arm arm = main ? player.getMainArm() : player.getMainArm().getOpposite();
         h.apply(pose, arm == Arm.RIGHT, main);
      }

      MvHooks.handBase.set(pose.peek().getPositionMatrix());
      MvHooks.handBaseNormal.set(pose.peek().getNormalMatrix());
      MvHooks.handSwing = swing;
      MvHooks.handEquip = equip;
   }

   @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
   private void morevisuals$handOut(
      AbstractClientPlayerEntity player,
      float partial,
      float pitch,
      Hand hand,
      float swing,
      ItemStack stack,
      float equip,
      MatrixStack pose,
      OrderedRenderCommandQueue nodes,
      int light,
      CallbackInfo ci
   ) {
      pose.pop();
   }

   @Inject(
      method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void morevisuals$item(
      LivingEntity entity, ItemStack stack, ItemDisplayContext context, MatrixStack pose, OrderedRenderCommandQueue nodes, int light, CallbackInfo ci
   ) {
      MvHooks.HeldItem h = MvHooks.heldItem;
      MvHooks.heldEntity = entity.getId();
      if (h != null && h.render(stack, context, pose, nodes, light)) {
         ci.cancel();
      }
   }

   @Inject(method = "swingArm", at = @At("HEAD"), cancellable = true)
   private void morevisuals$swing(float f, MatrixStack pose, int side, Arm arm, CallbackInfo ci) {
      MvHooks.Swing s = MvHooks.swing;
      if (s != null && s.swing(pose, f, arm == Arm.RIGHT)) {
         ci.cancel();
      }
   }
}
