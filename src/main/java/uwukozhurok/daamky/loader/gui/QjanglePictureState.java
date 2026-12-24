package uwukozhurok.daamky.loader.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import org.jspecify.annotations.Nullable;

public record QjanglePictureState(
   QjanglePictureState.Painter painter, int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds
) implements PictureInPictureRenderState {
   public QjanglePictureState(QjanglePictureState.Painter painter2, int value, int value2, int value3, int value4, float amount, @Nullable ScreenRectangle screenRect) {
      this(painter2, value, value2, value3, value4, amount, screenRect, PictureInPictureRenderState.getBounds(value, value2, value3, value4, screenRect));
   }

   @Override
   public int x0() {
      return this.x0;
   }

   @Override
   public int y0() {
      return this.y0;
   }

   @Override
   public int x1() {
      return this.x1;
   }

   @Override
   public int y1() {
      return this.y1;
   }

   @FunctionalInterface
   public interface Painter {
      void paint(PoseStack matrices, BufferSource immediate);
   }
}
