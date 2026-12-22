package ru.morevisuals.loader.gui;

import net.minecraft.client.gui.render.SpecialGuiElementRenderer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.math.MatrixStack;

public final class PictureRenderer extends SpecialGuiElementRenderer<MvPictureState> {
   public PictureRenderer(Immediate immediate) {
      super(immediate);
   }

   @Override
   public Class getElementClass() {
      return MvPictureState.class;
   }

   protected void render(MvPictureState mvPictureState, MatrixStack matrices) {
      mvPictureState.painter().paint(matrices, this.vertexConsumers);
   }

   @Override
   protected String getName() {
      return "MoreVisuals picture";
   }
}
