package uwukozhurok.daamky.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.joml.Matrix3x2fc;

public record RoundedRectState(
   RenderPipeline pipeline,
   TextureSetup textureSetup,
   Matrix3x2fc pose,
   float x,
   float y,
   float w,
   float h,
   float radius,
   float k,
   int colorTop,
   int colorBottom,
   int flags,
   int rim,
   float margin,
   ScreenRectangle scissorArea,
   ScreenRectangle bounds
) implements GuiElementRenderState {
   public static final int oe = 12;
   public static final int xz = 1;
   public static final int te = 2;
   public static final int gm = 4;

   @Override
   public void buildVertices(VertexConsumer vertices) {
      float amount = this.w * 0.5F;
      float amount2 = this.h * 0.5F;
      float amount3 = this.x + amount;
      float amount4 = this.y + amount2;
      float margin2 = this.margin;
      int value = q(amount * this.k);
      int value2 = q(amount2 * this.k);
      int value3 = q(this.radius * this.k);
      int value4 = Math.max(0, Math.min(127, this.rim)) << 8 | this.flags & 0xFF;
      this.a(vertices, amount3 - amount - margin2, amount4 - amount2 - margin2, (-amount - margin2) * this.k, (-amount2 - margin2) * this.k, this.colorTop, value, value2, value3, value4);
      this.a(vertices, amount3 - amount - margin2, amount4 + amount2 + margin2, (-amount - margin2) * this.k, (amount2 + margin2) * this.k, this.colorBottom, value, value2, value3, value4);
      this.a(vertices, amount3 + amount + margin2, amount4 + amount2 + margin2, (amount + margin2) * this.k, (amount2 + margin2) * this.k, this.colorBottom, value, value2, value3, value4);
      this.a(vertices, amount3 + amount + margin2, amount4 - amount2 - margin2, (amount + margin2) * this.k, (-amount2 - margin2) * this.k, this.colorTop, value, value2, value3, value4);
   }

   private void a(VertexConsumer vertexConsumer, float amount5, float amount6, float amount7, float amount8, int value5, int value6, int value7, int value8, int value9) {
      vertexConsumer.addVertexWith2DPose(this.pose, amount5, amount6).setUv(amount7, amount8).setColor(value5).setUv1(value6, value7).setUv2(value8, value9);
   }

   private static int q(float amount9) {
      return Math.max(0, Math.min(32767, Math.round(amount9 * 8.0F)));
   }
}
