package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.loader.ItemPhysicsAccess;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
   @Unique
   private boolean morevisuals$placed;

   @Inject(
      method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V",
      at = @At("RETURN")
   )
   private void morevisuals$extract(ItemEntity item, ItemEntityRenderState state, float partial, CallbackInfo ci) {
      ((ItemPhysicsAccess)state).morevisuals$set(item.isOnGround(), item.isTouchingWater() || item.isInLava());
   }

   @WrapOperation(
      method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V")
   )
   private void morevisuals$lift(MatrixStack pose, float x, float y, float z, Operation<Void> original, @Local(argsOnly = true) ItemEntityRenderState state) {
      MvHooks.ItemPhysics p = MvHooks.itemPhysics;
      ItemPhysicsAccess s = (ItemPhysicsAccess)state;
      this.morevisuals$placed = p != null && p.place(pose, state, s.morevisuals$onGround(), s.morevisuals$inFluid());
      if (!this.morevisuals$placed) {
         original.call(new Object[]{pose, x, y, z});
      }
   }

   @WrapOperation(
      method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionfc;)V")
   )
   private void morevisuals$spin(MatrixStack pose, Quaternionfc spin, Operation<Void> original) {
      if (this.morevisuals$placed) {
         this.morevisuals$placed = false;
      } else {
         original.call(new Object[]{pose, spin});
      }
   }
}
