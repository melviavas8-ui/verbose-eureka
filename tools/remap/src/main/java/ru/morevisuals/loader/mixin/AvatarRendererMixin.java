package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(PlayerEntityRenderer.class)
public abstract class AvatarRendererMixin {
   @Inject(
      method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
      at = @At("RETURN")
   )
   private void morevisuals$nametag(PlayerLikeEntity avatar, PlayerEntityRenderState state, float partial, CallbackInfo ci) {
      MvHooks.Nametag n = MvHooks.nametag;
      if (n != null && state.displayName != null) {
         if (n.take(avatar, state.displayName, state.playerName, state.sneaking)) {
            state.displayName = null;
            state.playerName = null;
         }
      }
   }

   @Inject(method = "renderArm", at = @At("RETURN"))
   private void morevisuals$glove(
      MatrixStack pose, OrderedRenderCommandQueue nodes, int light, Identifier skin, ModelPart part, boolean sleeve, CallbackInfo ci
   ) {
      MvHooks.HandWear h = MvHooks.handWear;
      if (h != null) {
         MvHooks.Models mo = MvHooks.models;
         if (mo == null || !mo.armsTaken()) {
            boolean right = part == ((PlayerEntityModel)((PlayerEntityRenderer)(Object)this).getModel()).rightArm;
            h.arm(part, pose, nodes, light, right);
         }
      }
   }

   @WrapOperation(
      method = "renderArm",
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModelPart(Lnet/minecraft/client/model/ModelPart;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IILnet/minecraft/client/texture/Sprite;)V"
      )
   )
   private void morevisuals$hand(
      OrderedRenderCommandQueue nodes,
      ModelPart part,
      MatrixStack pose,
      RenderLayer type,
      int light,
      int overlay,
      Sprite sprite,
      Operation<Void> original,
      @Local(argsOnly = true) Identifier skin
   ) {
      MvHooks.Models mo = MvHooks.models;
      if (mo == null || !mo.arm(part, pose, nodes, light, part == ((PlayerEntityModel)((PlayerEntityRenderer)(Object)this).getModel()).rightArm)) {
         MvHooks.HandSkin h = MvHooks.handSkin;
         RenderLayer mine = h == null ? null : h.type(skin);
         if (mine != null) {
            nodes.submitModelPart(part, pose, mine, light, overlay, sprite, false, false, h.tint(), null, 0);
         } else {
            MvHooks.Skin s = MvHooks.skin;
            if (s != null) {
               PlayerEntityModel model = ((PlayerEntityModel)((PlayerEntityRenderer)(Object)this).getModel());
               boolean right = part == model.rightArm;
               if (s.arm(part, pose, nodes, light, right, (right ? model.rightSleeve : model.leftSleeve).visible, skin)) {
                  return;
               }
            }

            original.call(new Object[]{nodes, part, pose, type, light, overlay, sprite});
         }
      }
   }
}
