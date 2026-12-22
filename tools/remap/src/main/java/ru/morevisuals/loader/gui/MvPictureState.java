package ru.morevisuals.loader.gui;

import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.special.SpecialGuiElementRenderState;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.math.MatrixStack;
import org.jspecify.annotations.Nullable;

public record MvPictureState(
   MvPictureState.Painter painter, int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRect scissorArea, @Nullable ScreenRect bounds
) implements SpecialGuiElementRenderState {
   public MvPictureState(MvPictureState.Painter painter2, int value, int value2, int value3, int value4, float amount, @Nullable ScreenRect screenRect) {
      this(painter2, value, value2, value3, value4, amount, screenRect, SpecialGuiElementRenderState.createBounds(value, value2, value3, value4, screenRect));
   }

   @Override
   public int x1() {
      return this.x0;
   }

   @Override
   public int y1() {
      return this.y0;
   }

   @Override
   public int x2() {
      return this.x1;
   }

   @Override
   public int y2() {
      return this.y1;
   }

   @FunctionalInterface
   public interface Painter {
      void paint(MatrixStack matrices, Immediate immediate);
   }
}
