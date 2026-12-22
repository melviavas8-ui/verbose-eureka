package ru.morevisuals.loader;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

public final class CosmeticFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
   private static final Set h = Collections.newSetFromMap(new WeakHashMap());

   public CosmeticFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> featureRendererContext) {
      super(featureRendererContext);
      h.add(featureRendererContext);
   }

   public static boolean c(Object result) {
      return h.contains(result);
   }

   public void render(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int value, PlayerEntityRenderState playerEntityRenderState, float amount, float amount2) {
      if (!playerEntityRenderState.invisible && !playerEntityRenderState.spectator) {
         MvHooks.Skin skin2 = MvHooks.skin;
         if (skin2 != null && skin2.takes(playerEntityRenderState)) {
            matrices.push();

            try {
               skin2.draw((PlayerEntityModel)this.getContextModel(), matrices, orderedRenderCommandQueue, value, playerEntityRenderState);
            } finally {
               matrices.pop();
            }
         }

         MvHooks.Cosmetics cosmetics2 = MvHooks.cosmetics;
         if (cosmetics2 != null) {
            matrices.push();

            try {
               cosmetics2.submit((PlayerEntityModel)this.getContextModel(), matrices, orderedRenderCommandQueue, value, playerEntityRenderState);
            } finally {
               matrices.pop();
            }
         }
      }
   }
}
