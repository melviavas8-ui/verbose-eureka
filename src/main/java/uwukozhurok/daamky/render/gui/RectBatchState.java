package uwukozhurok.daamky.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

public record RectBatchState(
   RenderPipeline pipeline,
   TextureSetup textureSetup,
   Matrix3x2fc pose,
   float[] rects,
   int[] colors,
   int count,
   float k,
   float radius,
   float margin,
   @Nullable ScreenRectangle scissorArea,
   ScreenRectangle bounds
) implements GuiElementRenderState {
   private static int d(float amount) {
      return Math.max(0, Math.min(32767, Math.round(amount * 8.0F)));
   }

   @Override
   public void buildVertices(VertexConsumer vertices) {
      float margin2 = this.margin;

      for (int index = 0; index < this.count; index++) {
         int value = index * 4;
         float amount2 = this.rects[value + 2];
         float amount3 = this.rects[value + 3];
         if (!(amount2 <= 0.0F) && !(amount3 <= 0.0F)) {
            float amount4 = amount2 * 0.5F;
            float amount5 = amount3 * 0.5F;
            float amount6 = this.rects[value] + amount4;
            float amount7 = this.rects[value + 1] + amount5;
            int value2 = d(amount4 * this.k);
            int value3 = d(amount5 * this.k);
            int value4 = d(Math.min(this.radius, Math.min(amount4, amount5)) * this.k);
            int value5 = this.colors[index];
            this.a(vertices, amount6 - amount4 - margin2, amount7 - amount5 - margin2, (-amount4 - margin2) * this.k, (-amount5 - margin2) * this.k, value5, value2, value3, value4);
            this.a(vertices, amount6 - amount4 - margin2, amount7 + amount5 + margin2, (-amount4 - margin2) * this.k, (amount5 + margin2) * this.k, value5, value2, value3, value4);
            this.a(vertices, amount6 + amount4 + margin2, amount7 + amount5 + margin2, (amount4 + margin2) * this.k, (amount5 + margin2) * this.k, value5, value2, value3, value4);
            this.a(vertices, amount6 + amount4 + margin2, amount7 - amount5 - margin2, (amount4 + margin2) * this.k, (-amount5 - margin2) * this.k, value5, value2, value3, value4);
         }
      }
   }

   private void a(VertexConsumer vertexConsumer, float amount8, float amount9, float amount10, float amount11, int value6, int value7, int value8, int value9) {
      vertexConsumer.addVertexWith2DPose(this.pose, amount8, amount9).setUv(amount10, amount11).setColor(value6).setUv1(value7, value8).setUv2(value9, 0);
   }
}
