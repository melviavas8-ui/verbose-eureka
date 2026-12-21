package daamky.mv;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import daamky.render.Gfx;
import daamky.render.TexGfx;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2f;

/**
 * Rotatable 3D player model made of textured boxes. Everything is projected on the CPU and
 * drawn as plain quads through the project's own GUI pipeline (TexGfx.TEX), the same way text
 * is drawn. No entity renderer, no world, no depth buffer: faces are sorted back to front.
 */
public final class CharacterView {
    private float yaw = -28f;
    private float velocity;
    private boolean dragging;
    private float time;
    private long lastNs;

    // last drawn bounds, used for hit testing
    private float bx, by, bw, bh;

    private static final float PITCH = 7f;
    private static final float CAM = 150f;

    // face ids
    private static final int FRONT = 0, BACK = 1, RSIDE = 2, LSIDE = 3, TOP = 4;
    private static final float[][] NORMAL = {{0, 0, 1}, {0, 0, -1}, {-1, 0, 0}, {1, 0, 0}, {0, 1, 0}};

    private record Quad(float[] sx, float[] sy, float[] u, float[] v, float z, int color) {
    }

    public boolean contains(float mx, float my) {
        return mx >= bx && mx <= bx + bw && my >= by && my <= by + bh;
    }

    public void beginDrag() {
        dragging = true;
        velocity = 0f;
    }

    public void drag(float dx) {
        yaw += dx * 0.9f;
        velocity = dx * 0.9f;
    }

    public void endDrag() {
        dragging = false;
    }

    public boolean isDragging() {
        return dragging;
    }

    /**
     * @param cx    horizontal centre in GUI pixels
     * @param feetY y of the feet in GUI pixels
     * @param h     on-screen height of the model (32 model units) in GUI pixels
     */
    public void render(GuiGraphics g, float cx, float feetY, float h, SkinStore.Skin skin, float alpha) {
        long now = System.nanoTime();
        float dt = lastNs == 0 ? 0.016f : Math.min(0.05f, (now - lastNs) / 1.0e9f);
        lastNs = now;
        time += dt;

        if (!dragging) {
            yaw += velocity;
            velocity *= (float) Math.exp(-dt * 5.0f);
            if (Math.abs(velocity) < 0.02f) velocity = 0f;
        }

        float scale = h / 32f;
        bx = cx - 15f * scale;
        by = feetY - 33f * scale;
        bw = 30f * scale;
        bh = 34f * scale;
        if (skin == null || alpha <= 0.01f) return;

        float bob = (float) Math.sin(time * 1.7f) * 0.25f;
        float swing = (float) Math.sin(time * 1.4f) * 0.07f;
        float aw = skin.slim ? 3f : 4f;
        boolean legacy = skin.legacy();

        List<Quad> quads = new ArrayList<>(64);
        float cy = feetY - (16f + bob) * scale;
        float rad = (float) Math.toRadians(yaw);
        float cosY = (float) Math.cos(rad), sinY = (float) Math.sin(rad);
        float radP = (float) Math.toRadians(PITCH);
        float cosP = (float) Math.cos(radP), sinP = (float) Math.sin(radP);
        int a8 = Math.max(0, Math.min(255, Math.round(alpha * 255f)));

        // part: cx,cy,cz, w,h,d, u,v, inflate, mirror, pivotY, swingAngle
        // base layer
        part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 0, 28, 0, 8, 8, 8, 0, 0, 0f, false, 0, 0);
        part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 0, 18, 0, 8, 12, 4, 16, 16, 0f, false, 0, 0);
        part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, -(4 + aw / 2), 18, 0, aw, 12, 4, 40, 16, 0f, false, 24, swing);
        if (legacy) {
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 4 + aw / 2, 18, 0, aw, 12, 4, 40, 16, 0f, true, 24, -swing);
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, -2, 6, 0, 4, 12, 4, 0, 16, 0f, false, 0, 0);
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 2, 6, 0, 4, 12, 4, 0, 16, 0f, true, 0, 0);
        } else {
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 4 + aw / 2, 18, 0, aw, 12, 4, 32, 48, 0f, false, 24, -swing);
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, -2, 6, 0, 4, 12, 4, 0, 16, 0f, false, 0, 0);
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 2, 6, 0, 4, 12, 4, 16, 48, 0f, false, 0, 0);
            // overlay layer
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 0, 18, 0, 8, 12, 4, 16, 32, 0.25f, false, 0, 0);
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, -(4 + aw / 2), 18, 0, aw, 12, 4, 40, 32, 0.25f, false, 24, swing);
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 4 + aw / 2, 18, 0, aw, 12, 4, 48, 48, 0.25f, false, 24, -swing);
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, -2, 6, 0, 4, 12, 4, 0, 32, 0.25f, false, 0, 0);
            part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 2, 6, 0, 4, 12, 4, 0, 48, 0.25f, false, 0, 0);
        }
        // hat layer exists on legacy skins too
        part(quads, skin, cx, cy, scale, cosY, sinY, cosP, sinP, a8, 0, 28, 0, 8, 8, 8, 32, 0, 0.5f, false, 0, 0);

        if (quads.isEmpty()) return;
        quads.sort((p, q) -> Float.compare(p.z, q.z));

        Gfx.ctx = g;
        Gfx.Batch b = new Gfx.Batch(new Matrix3x2f(g.pose()));
        for (Quad q : quads) {
            for (int i = 0; i < 4; i++) {
                b.v(q.sx[i], q.sy[i], 0f, q.color, q.u[i], q.v[i], 0, 0, 0, 0, 0f);
            }
        }
        b.submit(TexGfx.TEX, TextureSetup.singleTexture(skin.view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)));
    }

    /**
     * Adds the visible faces of one box. Model space: x to the right of the screen when the
     * character faces the camera, y up, z towards the camera; y = 0 is the floor.
     */
    private void part(List<Quad> out, SkinStore.Skin skin, float scx, float scy, float scale,
                      float cosY, float sinY, float cosP, float sinP, int a8,
                      float px, float py, float pz, float w, float h, float d,
                      float tu, float tv, float infl, boolean mirror, float pivotY, float swing) {
        float hx = w / 2f + infl, hy = h / 2f + infl, hz = d / 2f + infl;
        // Texture layout is a 64-unit grid (64x64, or 64x32 for legacy skins); HD skins keep the
        // same proportions, so normalised coordinates work for them as well.
        float unitU = 1f / 64f;
        float unitV = skin.legacy() ? 1f / 32f : 1f / 64f;

        for (int f = 0; f < 5; f++) {
            float[][] c = corners(f, hx, hy, hz); // TL, TR, BR, BL
            float[] sx = new float[4], sy = new float[4], sz = new float[4];
            for (int i = 0; i < 4; i++) {
                float x = px + c[i][0], y = py + c[i][1], z = pz + c[i][2];
                if (swing != 0f) {
                    float dx = x - px, dy = y - pivotY;
                    float cs = (float) Math.cos(swing), sn = (float) Math.sin(swing);
                    x = px + dx * cs - dy * sn;
                    y = pivotY + dx * sn + dy * cs;
                }
                y -= 16f;
                float x1 = x * cosY + z * sinY;
                float z1 = -x * sinY + z * cosY;
                float y2 = y * cosP - z1 * sinP;
                float z2 = y * sinP + z1 * cosP;
                float p = CAM / (CAM - z2);
                sx[i] = scx + x1 * scale * p;
                sy[i] = scy - y2 * scale * p;
                sz[i] = z2;
            }
            float cross = (sx[1] - sx[0]) * (sy[3] - sy[0]) - (sy[1] - sy[0]) * (sx[3] - sx[0]);
            if (cross <= 0f) continue;

            // texture region (in texture pixels), as seen from outside
            int region = f;
            boolean flip = false;
            if (mirror) {
                if (f == RSIDE) region = LSIDE;
                else if (f == LSIDE) region = RSIDE;
                flip = true;
            }
            float u0, u1, v0, v1;
            switch (region) {
                case FRONT -> { u0 = tu + d; u1 = tu + d + w; v0 = tv + d; v1 = tv + d + h; }
                case BACK -> { u0 = tu + 2 * d + w; u1 = tu + 2 * d + 2 * w; v0 = tv + d; v1 = tv + d + h; }
                case RSIDE -> { u0 = tu; u1 = tu + d; v0 = tv + d; v1 = tv + d + h; }
                case LSIDE -> { u0 = tu + d + w; u1 = tu + 2 * d + w; v0 = tv + d; v1 = tv + d + h; }
                default -> { u0 = tu + d; u1 = tu + d + w; v0 = tv; v1 = tv + d; }
            }
            if (flip) {
                float t = u0;
                u0 = u1;
                u1 = t;
            }
            float[] us = {u0 * unitU, u1 * unitU, u1 * unitU, u0 * unitU};
            float[] vs = {v0 * unitV, v0 * unitV, v1 * unitV, v1 * unitV};

            // shading from the rotated face normal
            float nx = NORMAL[f][0], ny = NORMAL[f][1], nz = NORMAL[f][2];
            float rx = nx * cosY + nz * sinY, rz = -nx * sinY + nz * cosY;
            float ry = ny * cosP - rz * sinP, rz2 = ny * sinP + rz * cosP;
            float light = rx * -0.35f + ry * 0.55f + rz2 * 0.75f;
            float br = 0.60f + 0.40f * Math.max(0f, light / 1.0f);
            br = Math.min(1f, br);
            int v = Math.round(br * 255f);
            int color = (a8 << 24) | (v << 16) | (v << 8) | v;

            float zAvg = (sz[0] + sz[1] + sz[2] + sz[3]) / 4f;
            out.add(new Quad(sx, sy, us, vs, zAvg, color));
        }
    }

    /** Corner order TL, TR, BR, BL as seen from outside of the face. */
    private static float[][] corners(int face, float hx, float hy, float hz) {
        return switch (face) {
            case FRONT -> new float[][]{{-hx, hy, hz}, {hx, hy, hz}, {hx, -hy, hz}, {-hx, -hy, hz}};
            case BACK -> new float[][]{{hx, hy, -hz}, {-hx, hy, -hz}, {-hx, -hy, -hz}, {hx, -hy, -hz}};
            case RSIDE -> new float[][]{{-hx, hy, -hz}, {-hx, hy, hz}, {-hx, -hy, hz}, {-hx, -hy, -hz}};
            case LSIDE -> new float[][]{{hx, hy, hz}, {hx, hy, -hz}, {hx, -hy, -hz}, {hx, -hy, hz}};
            default -> new float[][]{{-hx, hy, -hz}, {hx, hy, -hz}, {hx, hy, hz}, {-hx, hy, hz}};
        };
    }
}
