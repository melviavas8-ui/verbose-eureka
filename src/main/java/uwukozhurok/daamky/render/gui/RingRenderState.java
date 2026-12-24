package uwukozhurok.daamky.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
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
   ScreenRectangle scissorArea,
   ScreenRectangle bounds
) implements GuiElementRenderState {
   public static final int is = 8;

   @Override
   public void buildVertices(VertexConsumer vertices) {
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
      vertexConsumer.addVertexWith2DPose(this.pose, amount3, amount4).setUv(amount5, amount6).setColor(this.color).setUv1(value4, value5).setUv2(value6, 8);
   }
}
