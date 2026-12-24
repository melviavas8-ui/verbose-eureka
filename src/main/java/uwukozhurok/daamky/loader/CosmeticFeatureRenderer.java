package uwukozhurok.daamky.loader;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

public final class CosmeticFeatureRenderer extends RenderLayer<AvatarRenderState, PlayerModel> {
   private static final Set h = Collections.newSetFromMap(new WeakHashMap());

   public CosmeticFeatureRenderer(RenderLayerParent<AvatarRenderState, PlayerModel> featureRendererContext) {
      super(featureRendererContext);
      h.add(featureRendererContext);
   }

   public static boolean c(Object result) {
      return h.contains(result);
   }

   @Override
   public void submit(PoseStack matrices, SubmitNodeCollector orderedRenderCommandQueue, int value, AvatarRenderState playerEntityRenderState, float amount, float amount2) {
      if (!playerEntityRenderState.isInvisible && !playerEntityRenderState.isSpectator) {
         QjangleHooks.Skin skin2 = QjangleHooks.skin;
         if (skin2 != null && skin2.takes(playerEntityRenderState)) {
            matrices.pushPose();

            try {
               skin2.draw((PlayerModel)this.getParentModel(), matrices, orderedRenderCommandQueue, value, playerEntityRenderState);
            } finally {
               matrices.popPose();
            }
         }

         QjangleHooks.Cosmetics cosmetics2 = QjangleHooks.cosmetics;
         if (cosmetics2 != null) {
            matrices.pushPose();

            try {
               cosmetics2.submit((PlayerModel)this.getParentModel(), matrices, orderedRenderCommandQueue, value, playerEntityRenderState);
            } finally {
               matrices.popPose();
            }
         }
      }
   }
}
