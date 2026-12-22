package ru.morevisuals.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2fc;

public record ColoredQuadBatch(
   RenderPipeline pipeline,
   TextureSetup textureSetup,
   Matrix3x2fc pose,
   float[] quads,
   int count,
   int color,
   float bx,
   float by,
   float bw,
   float bh,
   float sweep,
   float glow,
   ScreenRect scissorArea,
   ScreenRect bounds
) implements SimpleGuiElementRenderState {
   private static int m(int value) {
      return Math.max(-32000, Math.min(32000, value));
   }

   private void a(VertexConsumer vertexConsumer, float amount, float amount2, float amount3, float amount4, int value2, int value3) {
      int value4 = Math.round((amount - this.bx) / Math.max(this.bw, 0.001F) * 4096.0F);
      int value5 = Math.round((amount2 - this.by) / Math.max(this.bh, 0.001F) * 4096.0F);
      vertexConsumer.vertex(this.pose, amount, amount2).texture(amount3, amount4).color(this.color).overlay(m(value4), m(value5)).light(value2, value3);
   }

   @Override
   public void setupVertices(VertexConsumer vertices) {
      int value6 = this.sweep < 0.0F ? -4096 : Math.round(this.sweep * 4096.0F);
      int value7 = Math.max(0, Math.min(255, Math.round(this.glow * 255.0F)));
      int value8 = 0;

      for (int index = 0; value8 < this.count; index += 8) {
         float amount5 = this.quads[index];
         float amount6 = this.quads[index + 1];
         float amount7 = this.quads[index + 2];
         float amount8 = this.quads[index + 3];
         float amount9 = this.quads[index + 4];
         float amount10 = this.quads[index + 5];
         float amount11 = this.quads[index + 6];
         float amount12 = this.quads[index + 7];
         this.a(vertices, amount5, amount6, amount9, amount10, value6, value7);
         this.a(vertices, amount5, amount8, amount9, amount12, value6, value7);
         this.a(vertices, amount7, amount8, amount11, amount12, value6, value7);
         this.a(vertices, amount7, amount6, amount11, amount10, value6, value7);
         value8++;
      }
   }
}
