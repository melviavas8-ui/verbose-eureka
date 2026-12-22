package ru.morevisuals.loader.mixin;

import java.util.List;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererModelsMixin<S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
   @Shadow
   protected M model;
   @Shadow
   @Final
   protected List<FeatureRenderer<S, M>> features;

   @Shadow
   protected abstract void setupTransforms(S result, MatrixStack matrices, float amount, float amount2);

   @Shadow
   protected abstract void scale(S result2, MatrixStack matrices2);

   @Inject(
      method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void morevisuals$replace(S state, MatrixStack pose, OrderedRenderCommandQueue nodes, CameraRenderState camera, CallbackInfo ci) {
      MvHooks.Models m = MvHooks.models;
      if (m != null && m.wants(state)) {
         pose.push();

         try {
            if (state.isInPose(EntityPose.SLEEPING)) {
               Direction bed = state.sleepingDirection;
               if (bed != null) {
                  float f = state.standingEyeHeight - 0.1F;
                  pose.translate(-bed.getOffsetX() * f, 0.0F, -bed.getOffsetZ() * f);
               }
            }

            float s = state.baseScale;
            pose.scale(s, s, s);
            this.setupTransforms(state, pose, state.bodyYaw, s);
            pose.scale(-1.0F, -1.0F, 1.0F);
            this.scale(state, pose);
            pose.translate(0.0F, -1.501F, 0.0F);
            this.model.setAngles(state);
            m.draw(state, this.model, pose, nodes);

            for (FeatureRenderer<S, M> layer : this.features) {
               if (m.keeps(layer)) {
                  layer.render(pose, nodes, state.light, state, state.relativeHeadYaw, state.pitch);
               }
            }
         } finally {
            pose.pop();
         }

         ci.cancel();
      }
   }
}
