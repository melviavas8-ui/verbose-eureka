package uwukozhurok.daamky.menu;

import net.minecraft.client.gui.GuiGraphics;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.render.canvas.Canvas;

/** Original lightweight midnight atmosphere. No framebuffer, blur or full-screen shader pass. */
public final class DaamkyNightBackground {
   private static final int PARTICLES = 28;
   private static final float[] X = new float[PARTICLES], Y = new float[PARTICLES], SPEED = new float[PARTICLES];
   static {
      java.util.Random random = new java.util.Random(0xDAA4C1L);
      for (int i = 0; i < PARTICLES; i++) {
         X[i] = random.nextFloat();
         Y[i] = random.nextFloat();
         SPEED[i] = 0.008F + random.nextFloat() * 0.013F;
      }
   }

   private DaamkyNightBackground() {}

   public static void draw(GuiGraphics context, int width, int height, float time, float driftX, float driftY) {
      if (width <= 0 || height <= 0) return;
      if (ClientSettings.bc) time = driftX = driftY = 0F;
      Canvas canvas = new Canvas(context);
      // One opaque vertical gradient and two translucent atmospheric gradients.
      canvas.a(0, 0, width, height, 0F, 0xFF0A142A, 0xFF030711, 0, false);
      float horizon = height * (0.50F + driftY * 0.012F);
      float side = width * (0.33F + driftX * 0.012F);
      canvas.a(side, 0F, width - side, height, 0x001F4485, 0x80336AAA);
      canvas.a(0F, horizon, width, height - horizon, 0F, 0x002C589A, 0x65142745, 0, false);
      // A restrained horizon and sparse drifting stars: fixed-size arrays, no per-frame objects.
      context.fill(0, (int)(height * 0.82F), width, (int)(height * 0.82F) + 1, 0x183A70B8);
      for (int i = 0; i < PARTICLES; i++) {
         float v = Y[i] - time * SPEED[i];
         v -= (float)Math.floor(v);
         int x = Math.round(X[i] * width + driftX * 4F);
         int y = Math.round(v * height);
         int alpha = 32 + Math.round(44F * (0.5F + 0.5F * (float)Math.sin(time * 0.65F + i)));
         int size = i % 7 == 0 ? 2 : 1;
         context.fill(x, y, x + size, y + size, (alpha << 24) | 0xA8D9FF);
      }
   }
}
