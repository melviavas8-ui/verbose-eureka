package uwukozhurok.daamky.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;

public record TexturedRectState(
   RenderPipeline pipeline,
   TextureSetup textureSetup,
   Matrix3x2fc pose,
   float x,
   float y,
   float w,
   float h,
   float radius,
   float k,
   int accent,
   int flags,
   float margin,
   float opacity,
   float second,
   float third,
   float time,
   ScreenRectangle scissorArea,
   ScreenRectangle bounds
) implements GuiElementRenderState {
   @Override
   public void buildVertices(VertexConsumer vertices) {
      float amount = this.w * 0.5F;
      float amount2 = this.h * 0.5F;
      float amount3 = this.x + amount;
      float amount4 = this.y + amount2;
      float margin2 = this.margin;
      int value = n(amount * this.k);
      int value2 = n(amount2 * this.k);
      int value3 = n(this.radius * this.k);
      this.b(vertices, amount3 - amount - margin2, amount4 - amount2 - margin2, (-amount - margin2) * this.k, (-amount2 - margin2) * this.k, value, value2, value3);
      this.b(vertices, amount3 - amount - margin2, amount4 + amount2 + margin2, (-amount - margin2) * this.k, (amount2 + margin2) * this.k, value, value2, value3);
      this.b(vertices, amount3 + amount + margin2, amount4 + amount2 + margin2, (amount + margin2) * this.k, (amount2 + margin2) * this.k, value, value2, value3);
      this.b(vertices, amount3 + amount + margin2, amount4 - amount2 - margin2, (amount + margin2) * this.k, (-amount2 - margin2) * this.k, value, value2, value3);
   }

   private static float j(float amount5) {
      return Math.max(0.0F, Math.min(1.0F, amount5));
   }

   private void b(VertexConsumer vertexConsumer, float amount6, float amount7, float amount8, float amount9, int value4, int value5, int value6) {
      Vector2f vector2f = this.pose.transformPosition(amount6, amount7, new Vector2f());
      vertexConsumer.addVertex(vector2f.x, vector2f.y, this.time)
         .setUv(amount8, amount9)
         .setColor(this.accent)
         .setUv1(value4, value5)
         .setUv2(value6, this.flags & 0xFF)
         .setNormal(j(this.opacity), Math.max(-1.0F, Math.min(1.0F, this.second)), j(this.third));
   }

   private static int n(float amount10) {
      return Math.max(0, Math.min(32767, Math.round(amount10 * 8.0F)));
   }
}
