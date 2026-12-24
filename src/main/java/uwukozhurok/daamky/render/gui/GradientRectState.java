package uwukozhurok.daamky.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;

public record GradientRectState(
   RenderPipeline pipeline,
   TextureSetup textureSetup,
   Matrix3x2fc pose,
   float x,
   float y,
   float w,
   float h,
   float radius,
   float k,
   int tint,
   int flags,
   int rim,
   float margin,
   float opacity,
   float shadow,
   float refraction,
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
      int value = r(amount * this.k);
      int value2 = r(amount2 * this.k);
      int value3 = r(this.radius * this.k);
      int value4 = Math.max(0, Math.min(127, this.rim)) << 8 | this.flags & 0xFF;
      this.b(vertices, amount3 - amount - margin2, amount4 - amount2 - margin2, (-amount - margin2) * this.k, (-amount2 - margin2) * this.k, value, value2, value3, value4);
      this.b(vertices, amount3 - amount - margin2, amount4 + amount2 + margin2, (-amount - margin2) * this.k, (amount2 + margin2) * this.k, value, value2, value3, value4);
      this.b(vertices, amount3 + amount + margin2, amount4 + amount2 + margin2, (amount + margin2) * this.k, (amount2 + margin2) * this.k, value, value2, value3, value4);
      this.b(vertices, amount3 + amount + margin2, amount4 - amount2 - margin2, (amount + margin2) * this.k, (-amount2 - margin2) * this.k, value, value2, value3, value4);
   }

   private void b(VertexConsumer vertexConsumer, float amount5, float amount6, float amount7, float amount8, int value5, int value6, int value7, int value8) {
      Vector2f vector2f = this.pose.transformPosition(amount5, amount6, new Vector2f());
      vertexConsumer.addVertex(vector2f.x, vector2f.y, this.time)
         .setUv(amount7, amount8)
         .setColor(this.tint)
         .setUv1(value5, value6)
         .setUv2(value7, value8)
         .setNormal(h(this.opacity), h(this.shadow), h(this.refraction));
   }

   private static float h(float amount9) {
      return Math.max(0.0F, Math.min(1.0F, amount9));
   }

   private static int r(float amount10) {
      return Math.max(0, Math.min(32767, Math.round(amount10 * 8.0F)));
   }
}
