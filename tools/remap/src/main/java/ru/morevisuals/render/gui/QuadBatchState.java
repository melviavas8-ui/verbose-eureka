package ru.morevisuals.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2fc;

public record QuadBatchState(
   RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2fc pose, float[] quads, int count, int color, ScreenRect scissorArea, ScreenRect bounds
) implements SimpleGuiElementRenderState {
   @Override
   public void setupVertices(VertexConsumer vertices) {
      int value = 0;

      for (int index = 0; value < this.count; index += 8) {
         float amount = this.quads[index];
         float amount2 = this.quads[index + 1];
         float amount3 = this.quads[index + 2];
         float amount4 = this.quads[index + 3];
         float amount5 = this.quads[index + 4];
         float amount6 = this.quads[index + 5];
         float amount7 = this.quads[index + 6];
         float amount8 = this.quads[index + 7];
         vertices.vertex(this.pose, amount, amount2).texture(amount5, amount6).color(this.color);
         vertices.vertex(this.pose, amount, amount4).texture(amount5, amount8).color(this.color);
         vertices.vertex(this.pose, amount3, amount4).texture(amount7, amount8).color(this.color);
         vertices.vertex(this.pose, amount3, amount2).texture(amount7, amount6).color(this.color);
         value++;
      }
   }
}
