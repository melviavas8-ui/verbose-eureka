package uwukozhurok.daamky.menu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.render.canvas.Canvas;

/** User-supplied winter forest with lightweight snow and aspect-preserving cover. */
public final class DaamkyNightBackground {
   private static final Identifier FOREST = Identifier.fromNamespaceAndPath("daamky", "textures/gui/winter_forest.png");
   private static final float ASPECT = 1536F / 864F;
   private static final int PARTICLES = 44;
   private static final float[] X = new float[PARTICLES], Y = new float[PARTICLES], SPEED = new float[PARTICLES], PHASE = new float[PARTICLES];
   static {
      java.util.Random random = new java.util.Random(0xDAA4C1L);
      for (int i = 0; i < PARTICLES; i++) {
         X[i] = random.nextFloat();
         Y[i] = random.nextFloat();
         SPEED[i] = 0.015F + random.nextFloat() * 0.036F;
         PHASE[i] = random.nextFloat() * 6.283185F;
      }
   }

   private DaamkyNightBackground() {}

   public static void draw(GuiGraphics context, int width, int height, float time, float driftX, float driftY) {
      if (width <= 0 || height <= 0) return;
      if (ClientSettings.bc) time = driftX = driftY = 0F;
      float viewAspect = (float)width / height;
      float spanU = Math.min(1F, viewAspect / ASPECT) / 1.035F;
      float spanV = Math.min(1F, ASPECT / viewAspect) / 1.035F;
      float u = (1F - spanU) * (0.5F + Math.max(-1F, Math.min(1F, driftX)) * 0.18F);
      float v = (1F - spanV) * (0.5F + Math.max(-1F, Math.min(1F, driftY)) * 0.18F);
      Canvas canvas = new Canvas(context);
      // One texture draw; use UV cropping instead of stretching or resizing every frame.
      canvas.a(MenuTextures.a(FOREST, false), 0F, 0F, width, height, 0F, 0xFFFFFFFF, u, v, u + spanU, v + spanV);
      context.nextStratum();
      // A restrained tint keeps pale type readable against the supplied forest.
      context.fill(0, 0, width, height, 0x10102036);

      // Static seeded particles, no framebuffer/blur and no per-frame particle objects.
      for (int i = 0; i < PARTICLES; i++) {
         float vertical = Y[i] + time * SPEED[i];
         vertical -= (float)Math.floor(vertical);
         float horizontal = X[i] + time * (0.0025F + (i % 3) * 0.0007F);
         horizontal -= (float)Math.floor(horizontal);
         float sway = (float)Math.sin(time * 0.52F + PHASE[i]) * (3F + i % 6);
         int x = Math.round(horizontal * width + sway + driftX * 3F);
         int y = Math.round(vertical * height);
         int size = i % 9 == 0 ? 2 : 1;
         int alpha = 45 + (i % 5) * 23;
         float edge = Math.min(1F, Math.min(vertical, 1F - vertical) * 18F);
         alpha = Math.round(alpha * edge);
         context.fill(x, y, x + size, y + size, (alpha << 24) | 0xE3F2FF);
      }
   }
}
