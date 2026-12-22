package ru.morevisuals.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2fc;

public record RingRenderState(
   RenderPipeline pipeline,
   TextureSetup textureSetup,
   Matrix3x2fc pose,
   float cx,
   float cy,
   float radius,
   float thickness,
   float frac,
   float k,
   int color,
   float margin,
   ScreenRect scissorArea,
   ScreenRect bounds
) implements SimpleGuiElementRenderState {
   public static final int is = 8;

   @Override
   public void setupVertices(VertexConsumer vertices) {
      float amount = this.radius + this.margin;
      int value = a(this.radius * this.k);
      int value2 = a(this.thickness * this.k);
      int value3 = Math.round(Math.max(0.0F, Math.min(1.0F, this.frac)) * 32767.0F);
      this.a(vertices, this.cx - amount, this.cy - amount, -amount * this.k, -amount * this.k, value, value3, value2);
      this.a(vertices, this.cx - amount, this.cy + amount, -amount * this.k, amount * this.k, value, value3, value2);
      this.a(vertices, this.cx + amount, this.cy + amount, amount * this.k, amount * this.k, value, value3, value2);
      this.a(vertices, this.cx + amount, this.cy - amount, amount * this.k, -amount * this.k, value, value3, value2);
   }

   private static int a(float amount2) {
      return Math.max(0, Math.min(32767, Math.round(amount2 * 8.0F)));
   }

   private void a(VertexConsumer vertexConsumer, float amount3, float amount4, float amount5, float amount6, int value4, int value5, int value6) {
      vertexConsumer.vertex(this.pose, amount3, amount4).texture(amount5, amount6).color(this.color).overlay(value4, value5).light(value6, 8);
   }
}
