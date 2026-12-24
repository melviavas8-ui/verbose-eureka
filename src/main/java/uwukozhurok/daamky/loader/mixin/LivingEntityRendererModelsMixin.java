package uwukozhurok.daamky.loader.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererModelsMixin<S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
   @Shadow
   protected M model;
   @Shadow
   @Final
   protected List<RenderLayer<S, M>> layers;

   @Shadow
   protected abstract void setupRotations(S result, PoseStack matrices, float amount, float amount2);

   @Shadow
   protected abstract void scale(S result2, PoseStack matrices2);

   @Inject(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void qjangle$replace(S state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera, CallbackInfo ci) {
      QjangleHooks.Models m = QjangleHooks.models;
      if (m != null && m.wants(state)) {
         pose.pushPose();

         try {
            if (state.hasPose(Pose.SLEEPING)) {
               Direction bed = state.bedOrientation;
               if (bed != null) {
                  float f = state.eyeHeight - 0.1F;
                  pose.translate(-bed.getStepX() * f, 0.0F, -bed.getStepZ() * f);
               }
            }

            float s = state.scale;
            pose.scale(s, s, s);
            this.setupRotations(state, pose, state.bodyRot, s);
            pose.scale(-1.0F, -1.0F, 1.0F);
            this.scale(state, pose);
            pose.translate(0.0F, -1.501F, 0.0F);
            this.model.setupAnim(state);
            m.draw(state, this.model, pose, nodes);

            for (RenderLayer<S, M> layer : this.layers) {
               if (m.keeps(layer)) {
                  layer.submit(pose, nodes, state.lightCoords, state, state.yRot, state.xRot);
               }
            }
         } finally {
            pose.popPose();
         }

         ci.cancel();
      }
   }
}
