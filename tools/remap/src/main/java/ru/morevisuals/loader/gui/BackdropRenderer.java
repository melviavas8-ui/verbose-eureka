package ru.morevisuals.loader.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.render.SpecialGuiElementRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.TexturedQuadGuiElementRenderState;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.util.math.MatrixStack;

public final class BackdropRenderer extends SpecialGuiElementRenderer<MvBackdropState> {
   private GpuTextureView i;

   public BackdropRenderer(Immediate immediate) {
      super(immediate);
   }

   @Override
   public Class getElementClass() {
      return MvBackdropState.class;
   }

   protected void render(MvBackdropState mvBackdropState, MatrixStack matrices) {
      this.i = RenderSystem.outputColorTextureOverride;
      mvBackdropState.painter().paint(matrices, this.vertexConsumers);
   }

   protected void a(MvBackdropState mvBackdropState2, GuiRenderState guiRenderState) {
      if (this.i == null) {
         super.renderElement(mvBackdropState2, guiRenderState);
      } else {
         guiRenderState.addSimpleElementToCurrentLayer(
            new TexturedQuadGuiElementRenderState(
               RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
               TextureSetup.of(this.i, RenderSystem.getSamplerCache().getRepeated(FilterMode.NEAREST)),
               mvBackdropState2.pose(),
               mvBackdropState2.x1(),
               mvBackdropState2.y1(),
               mvBackdropState2.x2(),
               mvBackdropState2.y2(),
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
   protected String getName() {
      return "MoreVisuals backdrop";
   }
}
