package ru.morevisuals.hud;

import net.minecraft.client.DeltaTracker;
import ru.morevisuals.render.canvas.Canvas;

public interface HudRenderer {
   void a(Canvas canvas2, DeltaTracker tickCounter);
}
