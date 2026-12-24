package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.loader.ItemPhysicsAccess;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
   @Unique
   private boolean qjangle$placed;

   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
      at = @At("RETURN")
   )
   private void qjangle$extract(ItemEntity item, ItemEntityRenderState state, float partial, CallbackInfo ci) {
      ((ItemPhysicsAccess)state).qjangle$set(item.onGround(), item.isInWater() || item.isInLava());
   }

   @WrapOperation(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V")
   )
   private void qjangle$lift(PoseStack pose, float x, float y, float z, Operation<Void> original, @Local(argsOnly = true) ItemEntityRenderState state) {
      QjangleHooks.ItemPhysics p = QjangleHooks.itemPhysics;
      ItemPhysicsAccess s = (ItemPhysicsAccess)state;
      this.qjangle$placed = p != null && p.place(pose, state, s.qjangle$onGround(), s.qjangle$inFluid());
      if (!this.qjangle$placed) {
         original.call(new Object[]{pose, x, y, z});
      }
   }

   @WrapOperation(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V")
   )
   private void qjangle$spin(PoseStack pose, Quaternionfc spin, Operation<Void> original) {
      if (this.qjangle$placed) {
         this.qjangle$placed = false;
      } else {
         original.call(new Object[]{pose, spin});
      }
   }
}
