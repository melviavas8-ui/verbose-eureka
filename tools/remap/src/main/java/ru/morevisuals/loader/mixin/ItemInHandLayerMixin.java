package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.state.ArmedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.morevisuals.loader.MvHooks;

@Mixin(HeldItemFeatureRenderer.class)
public abstract class ItemInHandLayerMixin {
   @WrapOperation(
      method = "renderItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/ItemRenderState;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;III)V"
      )
   )
   private void morevisuals$item(
      ItemRenderState state,
      MatrixStack pose,
      OrderedRenderCommandQueue nodes,
      int light,
      int overlay,
      int outline,
      Operation<Void> original,
      @Local(argsOnly = true) ItemStack stack,
      @Local(argsOnly = true) Arm arm,
      @Local(argsOnly = true) ArmedEntityRenderState holder
   ) {
      MvHooks.HeldItem h = MvHooks.heldItem;
      MvHooks.heldEntity = holder instanceof PlayerEntityRenderState a ? a.id : -1;
      ItemDisplayContext context = arm == Arm.LEFT ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
      if (h == null || !h.render(stack, context, pose, nodes, light)) {
         original.call(new Object[]{state, pose, nodes, light, overlay, outline});
      }
   }
}
