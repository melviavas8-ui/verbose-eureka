package uwukozhurok.daamky.loader.gui;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import org.jspecify.annotations.Nullable;

public record QjangleBackdropState(
   QjanglePictureState.Painter painter, int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds, int color
) implements PictureInPictureRenderState {
   public static QjangleBackdropState fullScreen(QjanglePictureState.Painter painter2, int value, int value2, float amount) {
      int value3 = Math.round(Math.max(0.0F, Math.min(1.0F, amount)) * 255.0F);
      int value4 = value + 1;
      int value5 = value2 + 1;
      return new QjangleBackdropState(
         painter2, 0, 0, value4, value5, 1.0F, null, PictureInPictureRenderState.getBounds(0, 0, value4, value5, null), value3 << 24 | value3 << 16 | value3 << 8 | value3
      );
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
}
