package uwukozhurok.daamky.loader.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.BlitRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.RenderPipelines;

public final class BackdropRenderer extends PictureInPictureRenderer<QjangleBackdropState> {
   private GpuTextureView i;

   public BackdropRenderer(BufferSource immediate) {
      super(immediate);
   }

   @Override
   public Class getRenderStateClass() {
      return QjangleBackdropState.class;
   }

   @Override
   protected void renderToTexture(QjangleBackdropState qjangleBackdropState, PoseStack matrices) {
      this.i = RenderSystem.outputColorTextureOverride;
      qjangleBackdropState.painter().paint(matrices, this.bufferSource);
   }

   @Override
   protected void blitTexture(QjangleBackdropState qjangleBackdropState2, GuiRenderState guiRenderState) {
      if (this.i == null) {
         super.blitTexture(qjangleBackdropState2, guiRenderState);
      } else {
         guiRenderState.submitBlitToCurrentLayer(
            new BlitRenderState(
               RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
               TextureSetup.singleTexture(this.i, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
               qjangleBackdropState2.pose(),
               qjangleBackdropState2.x0(),
               qjangleBackdropState2.y0(),
               qjangleBackdropState2.x1(),
               qjangleBackdropState2.y1(),
               0.0F,
               1.0F,
               1.0F,
               0.0F,
               qjangleBackdropState2.color(),
               qjangleBackdropState2.scissorArea(),
               null
            )
         );
      }
   }

   @Override
   protected String getTextureLabel() {
      return "Daamky backdrop";
   }
}
