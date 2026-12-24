package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
      at = @At("RETURN")
   )
   private void qjangle$nametag(Avatar avatar, AvatarRenderState state, float partial, CallbackInfo ci) {
      QjangleHooks.Nametag n = QjangleHooks.nametag;
      if (n != null && state.nameTag != null) {
         if (n.take(avatar, state.nameTag, state.scoreText, state.isDiscrete)) {
            state.nameTag = null;
            state.scoreText = null;
         }
      }
   }

   @Inject(method = "renderHand", at = @At("RETURN"))
   private void qjangle$glove(
      PoseStack pose, SubmitNodeCollector nodes, int light, Identifier skin, ModelPart part, boolean sleeve, CallbackInfo ci
   ) {
      QjangleHooks.HandWear h = QjangleHooks.handWear;
      if (h != null) {
         QjangleHooks.Models mo = QjangleHooks.models;
         if (mo == null || !mo.armsTaken()) {
            boolean right = part == ((PlayerModel)((AvatarRenderer)(Object)this).getModel()).rightArm;
            h.arm(part, pose, nodes, light, right);
         }
      }
   }

   @WrapOperation(
      method = "renderHand",
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"
      )
   )
   private void qjangle$hand(
      SubmitNodeCollector nodes,
      ModelPart part,
      PoseStack pose,
      RenderType type,
      int light,
      int overlay,
      TextureAtlasSprite sprite,
      Operation<Void> original,
      @Local(argsOnly = true) Identifier skin
   ) {
      QjangleHooks.Models mo = QjangleHooks.models;
      if (mo == null || !mo.arm(part, pose, nodes, light, part == ((PlayerModel)((AvatarRenderer)(Object)this).getModel()).rightArm)) {
         QjangleHooks.HandSkin h = QjangleHooks.handSkin;
         RenderType mine = h == null ? null : h.type(skin);
         if (mine != null) {
            nodes.submitModelPart(part, pose, mine, light, overlay, sprite, false, false, h.tint(), null, 0);
         } else {
            QjangleHooks.Skin s = QjangleHooks.skin;
            if (s != null) {
               PlayerModel model = ((PlayerModel)((AvatarRenderer)(Object)this).getModel());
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
