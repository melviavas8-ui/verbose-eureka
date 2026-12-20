package daamky.ua.newmenu.render.snow;

import daamky.ua.newmenu.render.Render2D;
import daamky.ua.newmenu.render.util.GlStateGuard;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/**
 * Batched soft-snow renderer for GUI overlays. Every flake is an oriented
 * quad with a procedural radial falloff (soft bokeh halo + crisp crystal
 * core), so all snow on screen is drawn in a single GL draw call instead of
 * hundreds of hard rectangles.
 */
public final class SnowBatchRenderer {
    public static final int FLOATS_PER_VERTEX = 13;
    public static final int FLOATS_PER_FLAKE = FLOATS_PER_VERTEX * 6;
    private static final int STRIDE_BYTES = FLOATS_PER_VERTEX * 4;

    private static final String VERTEX_SOURCE = """
            #version 150
            in vec3 Position;
            in vec2 UV0;
            in vec4 Color;
            in vec4 Color2;
            uniform mat4 ProjMat;
            uniform mat4 ModelViewMat;
            out vec2 vLocal;
            out vec4 vFlake;
            out vec4 vColor;
            void main() {
                gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
                vLocal = UV0;
                vFlake = Color;
                vColor = Color2;
            }
            """;

    private static final String FRAGMENT_SOURCE = """
            #version 150
            in vec2 vLocal;
            in vec4 vFlake;
            in vec4 vColor;
            out vec4 fragColor;
            void main() {
                float r = length(vLocal);
                if (r >= 1.0) discard;
                float soft = clamp(vFlake.x, 0.0, 1.0);
                float coreR = clamp(vFlake.y, 0.04, 0.92);
                float crystal = vFlake.z;
                float alpha = vFlake.w;
                float edge = 1.0 - smoothstep(0.76, 1.0, r);
                // Gaussian-like halo: tight for crisp distant flakes, wide for out-of-focus near ones.
                float halo = exp(-r * r * mix(6.0, 2.9, soft)) * edge;
                float core = 1.0 - smoothstep(coreR * 0.45, coreR + 0.09, r);
                float detail = 0.0;
                if (crystal > 0.001) {
                    float ang = atan(vLocal.y, vLocal.x);
                    float arms = 0.5 + 0.5 * cos(ang * 6.0);
                    float spokes = pow(arms, 9.0) * (1.0 - smoothstep(0.18, 0.98, r));
                    float ring = (1.0 - smoothstep(0.0, 0.085, abs(r - coreR * 1.32))) * pow(arms, 2.0) * 0.55;
                    float tip = (1.0 - smoothstep(0.0, 0.07, abs(r - coreR * 0.74))) * 0.32;
                    detail = (spokes + ring + tip) * crystal;
                }
                float a = halo * (0.26 + 0.44 * soft) + core * (0.96 - 0.56 * soft) + detail * 0.55;
                a = clamp(a, 0.0, 1.0) * alpha;
                if (a <= 0.004) discard;
                float lum = vColor.w * (0.80 + 0.30 * core + 0.22 * detail);
                fragColor = vec4(clamp(vColor.rgb * lum, 0.0, 1.0), a);
            }
            """;

    private static int program;
    private static int vao;
    private static int vbo;
    private static int projLocation = -1;
    private static int modelViewLocation = -1;
    private static final float[] MATRIX_SCRATCH = new float[16];
    private static boolean failed;

    private SnowBatchRenderer() {
    }

    private static void ensure() {
        if (program != 0 && GL20.glIsProgram(program) && vao != 0 && GL30.glIsVertexArray(vao)) {
            return;
        }
        int vert = compile(VERTEX_SOURCE, GL20.GL_VERTEX_SHADER);
        int frag = compile(FRAGMENT_SOURCE, GL20.GL_FRAGMENT_SHADER);
        int p = GL20.glCreateProgram();
        GL20.glAttachShader(p, vert);
        GL20.glAttachShader(p, frag);
        GL20.glBindAttribLocation(p, 0, "Position");
        GL20.glBindAttribLocation(p, 1, "UV0");
        GL20.glBindAttribLocation(p, 2, "Color");
        GL20.glBindAttribLocation(p, 3, "Color2");
        GL20.glLinkProgram(p);
        GL20.glDeleteShader(vert);
        GL20.glDeleteShader(frag);
        if (GL20.glGetProgrami(p, GL20.GL_LINK_STATUS) == 0) {
            String log = GL20.glGetProgramInfoLog(p);
            GL20.glDeleteProgram(p);
            throw new IllegalStateException("Snow shader link failed: " + log);
        }
        program = p;
        projLocation = GL20.glGetUniformLocation(p, "ProjMat");
        modelViewLocation = GL20.glGetUniformLocation(p, "ModelViewMat");

        vao = GL30.glGenVertexArrays();
        vbo = GL15.glGenBuffers();
        int previousVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int previousVbo = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        GL20.glEnableVertexAttribArray(0);
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, STRIDE_BYTES, 0L);
        GL20.glEnableVertexAttribArray(1);
        GL20.glVertexAttribPointer(1, 2, GL11.GL_FLOAT, false, STRIDE_BYTES, 12L);
        GL20.glEnableVertexAttribArray(2);
        GL20.glVertexAttribPointer(2, 4, GL11.GL_FLOAT, false, STRIDE_BYTES, 20L);
        GL20.glEnableVertexAttribArray(3);
        GL20.glVertexAttribPointer(3, 4, GL11.GL_FLOAT, false, STRIDE_BYTES, 36L);
        GL30.glBindVertexArray(previousVao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, previousVbo);
    }

    private static int compile(String source, int type) {
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == 0) {
            String log = GL20.glGetShaderInfoLog(shader);
            GL20.glDeleteShader(shader);
            throw new IllegalStateException("Snow shader compile failed: " + log);
        }
        return shader;
    }

    /**
     * Draws the packed vertex data ({@code floats} floats) in one batch.
     */
    public static void render(GuiGraphics context, float[] data, int floats) {
        if (failed || context == null || floats <= 0) {
            return;
        }
        int vertexCount = floats / FLOATS_PER_VERTEX;
        if (vertexCount <= 0) {
            return;
        }
        try {
            Render2D.withMainFramebuffer(() -> {
                GlStateGuard guard = GlStateGuard.captureAndForceGuiState();
                try {
                    ensure();
                    Matrix4f projection = Render2D.getProjectionMatrix();
                    Matrix4f modelView = Render2D.extractModelView(context);
                    GL20.glUseProgram(program);
                    projection.get(MATRIX_SCRATCH);
                    GL20.glUniformMatrix4fv(projLocation, false, MATRIX_SCRATCH);
                    modelView.get(MATRIX_SCRATCH);
                    GL20.glUniformMatrix4fv(modelViewLocation, false, MATRIX_SCRATCH);
                    GL30.glBindVertexArray(vao);
                    GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
                    GL15.glBufferData(GL15.GL_ARRAY_BUFFER, data, GL15.GL_DYNAMIC_DRAW);
                    GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, vertexCount);
                }
                finally {
                    guard.restore();
                }
            });
        }
        catch (Throwable throwable) {
            failed = true;
            throwable.printStackTrace();
        }
    }

    /**
     * Reusable growable vertex buffer with flake-quad helpers.
     */
    public static final class Batch {
        public float[] data;
        public int floats;

        public Batch(int initialFloats) {
            this.data = new float[Math.max(initialFloats, FLOATS_PER_FLAKE)];
        }

        public void reset() {
            this.floats = 0;
        }

        private void ensureCapacity(int extra) {
            int needed = this.floats + extra;
            if (needed > this.data.length) {
                int grown = Math.max(needed, this.data.length + (this.data.length >> 1));
                this.data = java.util.Arrays.copyOf(this.data, grown);
            }
        }

        /**
         * Adds a quad centred at (cx, cy) with half-extents (rx, ry) and
         * rotation in radians.
         *
         * @param softness 0 = crisp snow crystal, 1 = blurry near bokeh
         * @param coreR    relative radius of the bright core (0..1)
         * @param crystal  strength of the six-armed crystal detail
         * @param alpha    overall opacity
         * @param lum      brightness multiplier
         */
        public void flake(float cx, float cy, float rx, float ry, float rotation,
                          float softness, float coreR, float crystal, float alpha,
                          float red, float green, float blue, float lum) {
            this.ensureCapacity(FLOATS_PER_FLAKE);
            float cos = (float) Math.cos(rotation);
            float sin = (float) Math.sin(rotation);
            float[] out = this.data;
            int i = this.floats;
            i = this.vertex(out, i, cx, cy, rx, ry, cos, sin, -1.0f, -1.0f, softness, coreR, crystal, alpha, red, green, blue, lum);
            i = this.vertex(out, i, cx, cy, rx, ry, cos, sin, 1.0f, -1.0f, softness, coreR, crystal, alpha, red, green, blue, lum);
            i = this.vertex(out, i, cx, cy, rx, ry, cos, sin, 1.0f, 1.0f, softness, coreR, crystal, alpha, red, green, blue, lum);
            i = this.vertex(out, i, cx, cy, rx, ry, cos, sin, -1.0f, -1.0f, softness, coreR, crystal, alpha, red, green, blue, lum);
            i = this.vertex(out, i, cx, cy, rx, ry, cos, sin, 1.0f, 1.0f, softness, coreR, crystal, alpha, red, green, blue, lum);
            i = this.vertex(out, i, cx, cy, rx, ry, cos, sin, -1.0f, 1.0f, softness, coreR, crystal, alpha, red, green, blue, lum);
            this.floats = i;
        }

        private int vertex(float[] out, int i, float cx, float cy, float rx, float ry,
                           float cos, float sin, float lx, float ly, float softness, float coreR,
                           float crystal, float alpha, float red, float green, float blue, float lum) {
            float dx = lx * rx;
            float dy = ly * ry;
            out[i++] = cx + dx * cos - dy * sin;
            out[i++] = cy + dx * sin + dy * cos;
            out[i++] = 0.0f;
            out[i++] = lx;
            out[i++] = ly;
            out[i++] = softness;
            out[i++] = coreR;
            out[i++] = crystal;
            out[i++] = alpha;
            out[i++] = red;
            out[i++] = green;
            out[i++] = blue;
            out[i++] = lum;
            return i;
        }
    }
}
