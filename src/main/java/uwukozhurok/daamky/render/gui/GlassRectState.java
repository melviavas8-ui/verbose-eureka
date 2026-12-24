package uwukozhurok.daamky.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.joml.Matrix3x2fc;

public record GlassRectState(
   RenderPipeline pipeline,
   TextureSetup textureSetup,
   Matrix3x2fc pose,
   float x,
   float y,
   float w,
   float h,
   float radius,
   int color,
   float u0,
   float v0,
   float u1,
   float v1,
   int fade,
   ScreenRectangle scissorArea,
   ScreenRectangle bounds
) implements GuiElementRenderState {
   @Override
   public void buildVertices(VertexConsumer vertices) {
      int value = m(this.w * 0.5F);
      int value2 = m(this.h * 0.5F);
      int value3 = m(this.radius);
      this.a(vertices, this.x, this.y, this.u0, this.v0, value, value2, value3, 0.0F, 0.0F);
      this.a(vertices, this.x, this.y + this.h, this.u0, this.v1, value, value2, value3, 0.0F, 1.0F);
      this.a(vertices, this.x + this.w, this.y + this.h, this.u1, this.v1, value, value2, value3, 1.0F, 1.0F);
      this.a(vertices, this.x + this.w, this.y, this.u1, this.v0, value, value2, value3, 1.0F, 0.0F);
   }

   private static int m(float amount) {
      return Math.max(0, Math.min(32767, Math.round(amount * 8.0F)));
   }

   private void a(VertexConsumer vertexConsumer, float amount2, float amount3, float amount4, float amount5, int value4, int value5, int value6, float amount6, float amount7) {
      vertexConsumer.addVertexWith2DPose(this.pose, amount2, amount3)
         .setUv(amount4, amount5)
         .setColor(this.color)
         .setUv1(value4, value5)
         .setUv2(value6, (int)amount6 | (int)amount7 << 1 | Math.max(0, Math.min(1000, this.fade)) << 2);
   }
}
