package daamky.ua.newyear.ui;

import daamky.ua.newmenu.render.Render2D;
import daamky.ua.newyear.NewYearCalendar;
import java.time.Duration;
import net.minecraft.client.gui.GuiGraphics;

public final class NewYearUi {
    public static final int GOLD = -12694;
    public static final int GOLD_SOFT = -7258;
    public static final int TEXT = -722945;
    public static final int DIM = -6641217;
    public static final int ACCENT = -8600321;

    private NewYearUi() {
    }

    public static long[] countdownParts() {
        Duration d = NewYearCalendar.untilNewYear();
        long total = Math.max(0L, d.getSeconds());
        long days = total / 86400L;
        long hours = (total % 86400L) / 3600L;
        long minutes = (total % 3600L) / 60L;
        long seconds = total % 60L;
        return new long[]{days, hours, minutes, seconds};
    }

    public static String countdownText() {
        long[] p = NewYearUi.countdownParts();
        return String.format("%02dд %02dч %02dм %02dс", p[0], p[1], p[2], p[3]);
    }

    public static void card(GuiGraphics ctx, float x, float y, float w, float h, float r) {
        Render2D.drawGradientRound(ctx, x, y, w, h, r, -234023128, -234023128, -234419178, -234419178);
        Render2D.drawRoundOutline(ctx, x, y, w, h, r, 1.0f, 1722403058);
    }

    public static void coin(GuiGraphics ctx, float cx, float cy, float radius) {
        Render2D.drawRound(ctx, cx - radius, cy - radius, radius * 2.0f, radius * 2.0f, radius, -4752859);
        Render2D.drawRound(ctx, cx - radius + 1.5f, cy - radius + 1.5f, radius * 2.0f - 3.0f, radius * 2.0f - 3.0f, radius, -603815);
        Render2D.drawRound(ctx, cx - radius * 0.55f, cy - radius * 0.62f, radius * 0.75f, radius * 0.55f, radius * 0.35f, 0x66FFFFFF);
    }

    public static void snowflake(GuiGraphics ctx, float cx, float cy, float size, int color) {
        Render2D.drawRound(ctx, cx - size * 0.5f, cy - 0.6f, size, 1.2f, 0.6f, color);
        Render2D.drawRound(ctx, cx - 0.6f, cy - size * 0.5f, 1.2f, size, 0.6f, color);
        Render2D.drawRound(ctx, cx - size * 0.32f, cy - size * 0.32f, size * 0.64f, 1.0f, 0.5f, color);
        Render2D.drawRound(ctx, cx - size * 0.32f, cy - size * 0.32f, size * 0.64f, 1.0f, 0.5f, color);
    }

    public static String coins(int amount) {
        return amount + " \u043c\u043e\u043d\u0435\u0442";
    }

    public static void ambientSnow(GuiGraphics ctx, int width, int height, float time, int count) {
        // Soft, blurred distant snow rendered through the batched snow shader.
        GlobalSnowOverlay.renderAmbient(ctx, width, height, time, count);
    }
}

