package ru.morevisuals.loader.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;

public final class PictureRenderer extends PictureInPictureRenderer<MvPictureState> {
   public PictureRenderer(BufferSource immediate) {
      super(immediate);
   }

   @Override
   public Class getRenderStateClass() {
      return MvPictureState.class;
   }

   @Override
   protected void renderToTexture(MvPictureState mvPictureState, PoseStack matrices) {
      mvPictureState.painter().paint(matrices, this.bufferSource);
   }

   @Override
   protected String getTextureLabel() {
      return "MoreVisuals picture";
   }
}
