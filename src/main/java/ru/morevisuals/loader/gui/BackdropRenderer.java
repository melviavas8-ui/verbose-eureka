package ru.morevisuals.loader.gui;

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

public final class BackdropRenderer extends PictureInPictureRenderer<MvBackdropState> {
   private GpuTextureView i;

   public BackdropRenderer(BufferSource immediate) {
      super(immediate);
   }

   @Override
   public Class getRenderStateClass() {
      return MvBackdropState.class;
   }

   @Override
   protected void renderToTexture(MvBackdropState mvBackdropState, PoseStack matrices) {
      this.i = RenderSystem.outputColorTextureOverride;
      mvBackdropState.painter().paint(matrices, this.bufferSource);
   }

   @Override
   protected void blitTexture(MvBackdropState mvBackdropState2, GuiRenderState guiRenderState) {
      if (this.i == null) {
         super.blitTexture(mvBackdropState2, guiRenderState);
      } else {
         guiRenderState.submitBlitToCurrentLayer(
            new BlitRenderState(
               RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
               TextureSetup.singleTexture(this.i, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
               mvBackdropState2.pose(),
               mvBackdropState2.x0(),
               mvBackdropState2.y0(),
               mvBackdropState2.x1(),
               mvBackdropState2.y1(),
               0.0F,
               1.0F,
               1.0F,
               0.0F,
               mvBackdropState2.color(),
               mvBackdropState2.scissorArea(),
               null
            )
         );
      }
   }

   @Override
   protected String getTextureLabel() {
      return "MoreVisuals backdrop";
   }
}
