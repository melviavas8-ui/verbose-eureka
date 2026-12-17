package daamky.gui;

import daamky.ua.utils.render.ui.Render2D;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * Real glass for the Darklayer ClickGUI and HUD: backdrop blur, refraction of the blurred scene
 * and a light rim, all through the client's own Render2D blur + glass pipeline.
 *
 * Render2D works in "design" units (GUI scale 2), while the System GUI and the System HUD draw in
 * the real GUI-scaled units, so every value is converted with {@link Render2D#guiToFixed(float)}
 * first. Without that the glass lands in the wrong place and size on any GUI scale other than 2.
 */
public final class SysGlass {
    private static final int SLATE = 0x2A3048;
    private static final int RIM = 0xD6E2FF;

    private SysGlass() {
    }

    /** The whole ClickGUI window. Coordinates are GUI-scaled (screen) units. */
    public static void window(GuiGraphics g, float x, float y, float w, float h, float r, float open) {
        draw(g, x, y, w, h, r, open, false);
    }

    /** One HUD panel. Coordinates are GUI-scaled (screen) units. */
    public static void panel(GuiGraphics g, float x, float y, float w, float h, float r, float alpha) {
        draw(g, x, y, w, h, r, alpha, true);
    }

    private static void draw(GuiGraphics g, float x, float y, float w, float h, float r, float k, boolean small) {
        float a = Mth.clamp(k, 0.0F, 1.0F);
        if (g == null || a <= 0.01F || w <= 0.0F || h <= 0.0F) {
            return;
        }

        float blur = GuiStyle.glassBlur() * (small ? 0.6F : 1.0F);
        float frost = GuiStyle.glassFrost();
        float refraction = GuiStyle.glassRefraction();
        if (small) {
            // refraction scales with the panel, otherwise small HUD panels get warped too much
            refraction *= Mth.clamp(Math.min(w, h) / 90.0F, 0.25F, 1.0F);
        }

        int tint = Math.round((26.0F + 120.0F * frost) * a) << 24 | SLATE;
        float fx = Render2D.guiToFixed(x);
        float fy = Render2D.guiToFixed(y);
        float fw = Render2D.guiToFixed(w);
        float fh = Render2D.guiToFixed(h);
        float fr = Render2D.guiToFixed(r);

        Render2D.beginFrame(g);
        // 1) frosted backdrop: the scene behind the window, blurred and slightly tinted
        Render2D.blur(fx, fy, fw, fh, fr, blur, 1.0F, tint);
        // 2) glass body: refraction of the blurred scene + light rim on the edges
        Render2D.glass(
            fx, fy, fw, fh, fr,
            Math.round(255.0F * a) << 24 | 0xFFFFFF,
            a,
            50.0F,
            Math.round(205.0F * a) << 24 | RIM,
            0.85F,
            true,
            0.28F,
            refraction,
            2.0F,
            0.0F
        );
        Render2D.flush();
    }
}
