package uwukozhurok.daamky.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.joml.Matrix3x2fc;

public record QuadBatchState(
   RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2fc pose, float[] quads, int count, int color, ScreenRectangle scissorArea, ScreenRectangle bounds
) implements GuiElementRenderState {
   @Override
   public void buildVertices(VertexConsumer vertices) {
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
         vertices.addVertexWith2DPose(this.pose, amount, amount2).setUv(amount5, amount6).setColor(this.color);
         vertices.addVertexWith2DPose(this.pose, amount, amount4).setUv(amount5, amount8).setColor(this.color);
         vertices.addVertexWith2DPose(this.pose, amount3, amount4).setUv(amount7, amount8).setColor(this.color);
         vertices.addVertexWith2DPose(this.pose, amount3, amount2).setUv(amount7, amount6).setColor(this.color);
         value++;
      }
   }
}
