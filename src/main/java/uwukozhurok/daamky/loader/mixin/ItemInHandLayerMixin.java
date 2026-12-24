package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {
   @WrapOperation(
      method = "submitArmWithItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
      )
   )
   private void qjangle$item(
      ItemStackRenderState state,
      PoseStack pose,
      SubmitNodeCollector nodes,
      int light,
      int overlay,
      int outline,
      Operation<Void> original,
      @Local(argsOnly = true) ItemStack stack,
      @Local(argsOnly = true) HumanoidArm arm,
      @Local(argsOnly = true) ArmedEntityRenderState holder
   ) {
      QjangleHooks.HeldItem h = QjangleHooks.heldItem;
      QjangleHooks.heldEntity = holder instanceof AvatarRenderState a ? a.id : -1;
      ItemDisplayContext context = arm == HumanoidArm.LEFT ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
      if (h == null || !h.render(stack, context, pose, nodes, light)) {
         original.call(new Object[]{state, pose, nodes, light, overlay, outline});
      }
   }
}
