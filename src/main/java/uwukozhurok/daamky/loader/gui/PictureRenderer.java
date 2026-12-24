package uwukozhurok.daamky.loader.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;

public final class PictureRenderer extends PictureInPictureRenderer<QjanglePictureState> {
   public PictureRenderer(BufferSource immediate) {
      super(immediate);
   }

   @Override
   public Class getRenderStateClass() {
      return QjanglePictureState.class;
   }

   @Override
   protected void renderToTexture(QjanglePictureState qjanglePictureState, PoseStack matrices) {
      qjanglePictureState.painter().paint(matrices, this.bufferSource);
   }

   @Override
   protected String getTextureLabel() {
      return "Daamky picture";
   }
}
