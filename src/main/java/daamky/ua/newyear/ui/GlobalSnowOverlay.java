package daamky.ua.newyear.ui;

import daamky.ua.api.module.impl.visual.Ambience;
import daamky.ua.newmenu.render.snow.SnowBatchRenderer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;

/**
 * Screen-wide realistic snowfall. Flakes are drawn through a single batched
 * procedural shader ({@link SnowBatchRenderer}) as soft translucent blobs with
 * crisp crystal cores for distant snow and wide out-of-focus bokeh for flakes
 * close to the camera. Flakes collide with the top edge of visible widgets,
 * settle there as soft snow caps, and are blown away when the cursor touches
 * the widget they rest on. Screens can additionally register custom button
 * rectangles through {@link #addZone(float, float, float, float)}.
 */
public final class GlobalSnowOverlay {
    private static final Random RANDOM = new Random();
    private static final float TAU = 6.2831855f;
    private static final float WIND_BASE = 11.0f;
    private static final List<Flake> FLAKES = new ArrayList<Flake>();
    private static final List<Particle> PARTICLES = new ArrayList<Particle>();
    private static final List<Zone> CUSTOM_ZONES = new ArrayList<Zone>();
    private static final SnowBatchRenderer.Batch BATCH = new SnowBatchRenderer.Batch(16384);
    private static final SnowBatchRenderer.Batch AMBIENT_BATCH = new SnowBatchRenderer.Batch(8192);
    private static Object screenRef;
    private static long lastFrameNanos;
    private static int lastWidth;
    private static int lastHeight;
    private static float lastDensityMul = 1.0f;
    private static float currentSpeedMul = 1.0f;
    private static float elapsed;
    private static boolean failed;

    private GlobalSnowOverlay() {
    }

    public static void addZone(float x, float y, float width, float height) {
        if (width > 4.0f && height > 4.0f) {
            CUSTOM_ZONES.add(new Zone(x, y, width, height));
        }
    }

    public static void render(GuiGraphics graphics, Screen screen, int mouseX, int mouseY) {
        if (graphics == null || screen == null) {
            return;
        }
        if (screen instanceof net.minecraft.client.gui.screens.ChatScreen || screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen) {
            CUSTOM_ZONES.clear();
            return;
        }
        int width = screen.width;
        int height = screen.height;
        if (width <= 0 || height <= 0) {
            CUSTOM_ZONES.clear();
            return;
        }
        if (failed) {
            CUSTOM_ZONES.clear();
            return;
        }
        try {
            renderInternal(graphics, screen, mouseX, mouseY, width, height);
        }
        catch (Throwable throwable) {
            failed = true;
            throwable.printStackTrace();
        }
        finally {
            CUSTOM_ZONES.clear();
        }
    }

    private static void renderInternal(GuiGraphics graphics, Screen screen, int mouseX, int mouseY,
                                       int width, int height) {
        String name = screen.getClass().getName();
        float density = name.endsWith("CustomMainMenuScreen") ? 0.80f
                : name.contains("CosmeticsScreen") ? 0.95f
                : (name.contains("AdventCalendarScreen") || name.contains("DailyRewardScreen")) ? 0.72f : 0.62f;

        float densityMul = 1.0f;
        float windMul = 1.0f;
        float speedMul = 1.0f;
        Ambience ambience = Ambience.getInstance();
        if (ambience != null && ambience.isSnowWeather()) {
            densityMul = ambience.getUiSnowDensity();
            windMul = ambience.getUiSnowWind();
            speedMul = ambience.getUiSnowSpeed();
        }
        currentSpeedMul = speedMul;

        if (screenRef != screen || lastWidth != width || lastHeight != height || FLAKES.isEmpty()
                || Math.abs(lastDensityMul - densityMul) > 0.01f) {
            reset(screen, width, height, density, densityMul);
        }
        long now = System.nanoTime();
        float dt = lastFrameNanos == 0L ? 0.016f : Math.min(0.05f, (float) (now - lastFrameNanos) / 1.0E9f);
        lastFrameNanos = now;
        elapsed += dt;

        ArrayList<Zone> zones = new ArrayList<Zone>();
        for (GuiEventListener drawable : screen.children()) {
            if (!(drawable instanceof AbstractWidget)) {
                continue;
            }
            AbstractWidget widget = (AbstractWidget) drawable;
            if (!widget.isHoveredOrFocused() || !widget.active) {
                continue;
            }
            int x = widget.getX();
            int y = widget.getY();
            int w = widget.getWidth();
            int h = widget.getHeight();
            if (w < 16 || h < 9 || h > 62 || y < 0 || y >= height) {
                continue;
            }
            zones.add(new Zone((float) x, (float) y, (float) w, (float) h));
        }
        zones.addAll(CUSTOM_ZONES);

        float gust = (float) (Math.sin(elapsed * 0.37f) * 8.5f + Math.sin(elapsed * 0.83f + 1.7f) * 4.5f);
        float wind = (WIND_BASE + gust) * windMul;

        for (Flake flake : FLAKES) {
            updateFlake(flake, zones, mouseX, mouseY, width, height, dt, wind, speedMul);
        }
        updateParticles(dt);
        buildBatch();

        SnowBatchRenderer.render(graphics, BATCH.data, BATCH.floats);
    }

    private static void reset(Screen screen, int width, int height, float density, float densityMul) {
        screenRef = screen;
        lastWidth = width;
        lastHeight = height;
        lastDensityMul = densityMul;
        lastFrameNanos = 0L;
        FLAKES.clear();
        PARTICLES.clear();
        int count = Math.round((float) width * (float) height / 1050.0f * density * densityMul);
        count = Math.max(28, Math.min(170, count));
        for (int i = 0; i < count; ++i) {
            Flake flake = new Flake();
            initFlake(flake);
            flake.x = RANDOM.nextFloat() * (float) width;
            flake.y = RANDOM.nextFloat() * (float) height;
            flake.vy = flake.speed * (0.65f + RANDOM.nextFloat() * 0.35f);
            FLAKES.add(flake);
        }
    }

    private static void initFlake(Flake flake) {
        float depth = (float) Math.pow(RANDOM.nextFloat(), 1.35f);
        flake.depth = depth;
        flake.radius = (0.85f + 6.8f * depth * depth) * (0.82f + RANDOM.nextFloat() * 0.36f);
        flake.speed = (15.0f + 62.0f * (float) Math.pow(depth, 1.15f)) * (0.82f + RANDOM.nextFloat() * 0.36f);
        flake.softness = clamp(0.06f + 0.90f * (float) Math.pow(depth, 1.7f) + (RANDOM.nextFloat() - 0.5f) * 0.15f, 0.02f, 0.98f);
        flake.coreR = (0.60f - 0.22f * depth) * (0.85f + RANDOM.nextFloat() * 0.30f);
        flake.crystal = depth < 0.5f ? (0.35f + 0.55f * RANDOM.nextFloat()) * (flake.radius > 1.15f ? 1.0f : 0.5f) : 0.0f;
        float near = smoothstep(0.15f, 0.95f, depth);
        flake.alpha = clamp(lerp(0.88f, 0.25f, near) * (0.82f + RANDOM.nextFloat() * 0.28f), 0.16f, 0.96f);
        flake.lum = 0.90f + RANDOM.nextFloat() * 0.14f;
        float cool = RANDOM.nextFloat() * 0.22f;
        flake.red = 0.95f - cool * 0.32f;
        flake.green = 0.975f - cool * 0.12f;
        flake.blue = 1.0f;
        flake.swayAmp = (2.5f + RANDOM.nextFloat() * 5.5f) * (1.15f - 0.45f * depth);
        flake.swaySpeed = 0.7f + RANDOM.nextFloat() * 1.1f;
        flake.phase = RANDOM.nextFloat() * TAU;
        flake.spin = RANDOM.nextFloat() * TAU;
        flake.spinSpeed = (RANDOM.nextFloat() - 0.5f) * 0.9f;
        flake.vx = 0.0f;
        flake.vy = flake.speed;
        flake.burst = 0.0f;
        flake.resting = false;
        flake.zone = null;
        flake.restTimer = 0.0f;
        flake.restMax = 1.0f;
    }

    private static void updateFlake(Flake flake, List<Zone> zones, int mouseX, int mouseY,
                                    int width, int height, float dt, float wind, float speedMul) {
        if (flake.resting) {
            flake.restTimer -= dt;
            flake.phase += dt * 1.8f;
            Zone zone = flake.zone;
            boolean zoneAlive = false;
            if (zone != null) {
                for (Zone candidate : zones) {
                    if (candidate.matches(zone)) {
                        zoneAlive = true;
                        break;
                    }
                }
            }
            if (zone == null || !zoneAlive) {
                flake.resting = false;
                flake.zone = null;
                flake.vy = 10.0f + RANDOM.nextFloat() * 8.0f;
                return;
            }
            if (zone.contains(mouseX, mouseY)) {
                scatterFlake(flake, mouseX, mouseY, 3 + RANDOM.nextInt(3));
                return;
            }
            if (flake.restTimer <= 0.0f) {
                flake.resting = false;
                flake.zone = null;
                flake.vy = 8.0f + RANDOM.nextFloat() * 8.0f;
                flake.vx = wind * 0.25f;
                flake.y += 0.8f;
            }
            return;
        }

        float oldY = flake.y;
        float oldX = flake.x;
        if (flake.burst > 0.0f) {
            flake.burst -= dt;
            flake.vy += 300.0f * dt;
            flake.vx *= Math.max(0.0f, 1.0f - 2.5f * dt);
            flake.x += flake.vx * dt;
            flake.y += flake.vy * dt;
        } else {
            float targetVy = flake.speed * speedMul;
            flake.vy += (targetVy - flake.vy) * Math.min(1.0f, dt * 3.0f);
            flake.x += (wind * (0.40f + 0.70f * flake.depth) + (float) Math.sin(flake.phase) * flake.swayAmp + flake.vx) * dt;
            flake.y += flake.vy * dt;
            flake.phase += dt * flake.swaySpeed * 2.2f;
            flake.spin += dt * flake.spinSpeed;
        }

        if (flake.vy > 0.0f) {
            for (Zone zone : zones) {
                if (oldY > zone.y + 0.5f || flake.y < zone.y) {
                    continue;
                }
                if (flake.x < zone.x - 0.5f || flake.x > zone.x + zone.width + 0.5f) {
                    continue;
                }
                if (zone.contains(mouseX, mouseY)) {
                    flake.burst = 0.5f;
                    flake.vx = (RANDOM.nextFloat() - 0.5f) * 170.0f;
                    flake.vy = -45.0f - RANDOM.nextFloat() * 85.0f;
                    spawnBurst(flake.x, zone.y, 2 + RANDOM.nextInt(2));
                    return;
                }
                flake.y = zone.y - flake.radius * 0.18f;
                flake.resting = true;
                flake.zone = zone;
                flake.restTimer = 2.8f + RANDOM.nextFloat() * 4.5f;
                flake.restMax = flake.restTimer;
                flake.vx = 0.0f;
                flake.vy = 0.0f;
                return;
            }
        }

        float margin = flake.radius * 2.0f + 12.0f;
        if (flake.y > (float) height + margin || flake.x < -margin || flake.x > (float) width + margin) {
            flake.x = -flake.radius * 2.0f + RANDOM.nextFloat() * ((float) width + flake.radius * 2.0f);
            if (wind < 0.0f) {
                flake.x = flake.radius * 2.0f + RANDOM.nextFloat() * ((float) width + flake.radius * 2.0f);
            }
            flake.y = -flake.radius - RANDOM.nextFloat() * 45.0f;
            flake.vx = 0.0f;
            flake.vy = flake.speed * 0.65f;
            flake.burst = 0.0f;
        } else if (oldX >= -margin && oldX <= (float) width + margin) {
            // keep the accumulated position coherent; nothing else to do
        }
    }

    private static void scatterFlake(Flake flake, int mouseX, int mouseY, int burstCount) {
        flake.resting = false;
        flake.zone = null;
        float dx = flake.x - (float) mouseX;
        float dy = flake.y - (float) mouseY;
        float len = Math.max(1.0f, (float) Math.sqrt(dx * dx + dy * dy));
        flake.vx = dx / len * (70.0f + RANDOM.nextFloat() * 120.0f);
        flake.vy = -45.0f - RANDOM.nextFloat() * 95.0f + Math.min(0.0f, dy / len * 30.0f);
        flake.burst = 0.75f;
        spawnBurst(mouseX, mouseY, burstCount);
    }

    private static void spawnBurst(float x, float y, int count) {
        if (PARTICLES.size() > 160) {
            return;
        }
        for (int i = 0; i < count; ++i) {
            Particle particle = new Particle();
            particle.x = x + (RANDOM.nextFloat() - 0.5f) * 22.0f;
            particle.y = y - 1.0f - RANDOM.nextFloat() * 3.0f;
            particle.vx = (RANDOM.nextFloat() - 0.5f) * 150.0f;
            particle.vy = -30.0f - RANDOM.nextFloat() * 110.0f;
            particle.maxLife = 0.35f + RANDOM.nextFloat() * 0.5f;
            particle.life = particle.maxLife;
            particle.size = 0.9f + RANDOM.nextFloat() * 1.8f;
            particle.softness = 0.55f + RANDOM.nextFloat() * 0.3f;
            PARTICLES.add(particle);
        }
    }

    private static void updateParticles(float dt) {
        for (int i = PARTICLES.size() - 1; i >= 0; --i) {
            Particle particle = PARTICLES.get(i);
            particle.life -= dt;
            if (particle.life <= 0.0f) {
                PARTICLES.remove(i);
                continue;
            }
            particle.vy += 160.0f * dt;
            particle.vx *= Math.max(0.0f, 1.0f - 1.2f * dt);
            particle.x += particle.vx * dt;
            particle.y += particle.vy * dt;
        }
    }

    private static void buildBatch() {
        SnowBatchRenderer.Batch batch = BATCH;
        batch.reset();
        for (Flake flake : FLAKES) {
            if (flake.resting) {
                float fade = Math.min(1.0f, flake.restTimer / 0.7f);
                float appear = Math.min(1.0f, (flake.restMax - flake.restTimer) * 5.0f + 0.35f);
                float alpha = flake.alpha * 0.80f * fade * appear;
                batch.flake(flake.x, flake.y, flake.radius * 1.45f, flake.radius * 0.62f, 0.0f,
                        Math.max(flake.softness, 0.35f), flake.coreR, flake.crystal * 0.35f, alpha,
                        flake.red, flake.green, flake.blue, flake.lum);
            } else {
                batch.flake(flake.x, flake.y, flake.radius, flake.radius, flake.spin,
                        flake.softness, flake.coreR, flake.crystal, flake.alpha,
                        flake.red, flake.green, flake.blue, flake.lum);
            }
        }
        for (Particle particle : PARTICLES) {
            float life = clamp(particle.life / particle.maxLife, 0.0f, 1.0f);
            float alpha = life * life * (3.0f - 2.0f * life) * 0.85f;
            batch.flake(particle.x, particle.y, particle.size, particle.size, 0.0f,
                    particle.softness, 0.25f, 0.0f, alpha, 0.94f, 0.97f, 1.0f, 1.02f);
        }
    }

    /**
     * Lightweight deterministic distant snow used behind screens that draw
     * their own decorative backdrop. Drawn with the same soft batch shader.
     */
    public static void renderAmbient(GuiGraphics ctx, int width, int height, float time, int count) {
        if (failed || ctx == null || width <= 0 || height <= 0 || count <= 0) {
            return;
        }
        try {
            SnowBatchRenderer.Batch batch = AMBIENT_BATCH;
            batch.reset();
            float heightF = (float) height;
            float widthF = (float) width;
            for (int i = 0; i < count; ++i) {
                float h1 = hash(i, 1.0f);
                float h2 = hash(i, 2.0f);
                float h3 = hash(i, 3.0f);
                float h4 = hash(i, 4.0f);
                float h5 = hash(i, 5.0f);
                float h6 = hash(i, 6.0f);
                float speed = 7.0f + h3 * 11.0f;
                float radius = 0.75f + h4 * h4 * 2.6f;
                float sway = 2.0f + h5 * 5.0f;
                float x = wrap(h1 * widthF + (float) Math.sin(time * 0.42f + h6 * TAU) * sway, widthF);
                float y = wrap(h2 * heightF + time * speed, heightF + 14.0f) - 7.0f;
                float near = (radius - 0.75f) / 2.6f;
                float alpha = (0.30f + h4 * 0.42f) * (1.0f - 0.35f * near);
                batch.flake(x, y, radius, radius, h6 * TAU, 0.55f + h4 * 0.4f, 0.45f,
                        0.0f, alpha, 0.92f, 0.96f, 1.0f, 0.98f);
            }
            SnowBatchRenderer.render(ctx, batch.data, batch.floats);
        }
        catch (Throwable throwable) {
            failed = true;
            throwable.printStackTrace();
        }
    }

    private static float hash(int i, float salt) {
        float value = (float) Math.sin((float) i * 127.1f + salt * 311.7f) * 43758.5453f;
        return value - (float) Math.floor(value);
    }

    private static float wrap(float value, float modulus) {
        float result = value % modulus;
        return result < 0.0f ? result + modulus : result;
    }

    private static float clamp(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = clamp((x - edge0) / (edge1 - edge0), 0.0f, 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    private static final class Flake {
        float x;
        float y;
        float vx;
        float vy;
        float speed;
        float radius;
        float depth;
        float softness;
        float coreR;
        float crystal;
        float alpha;
        float lum;
        float red;
        float green;
        float blue;
        float swayAmp;
        float swaySpeed;
        float phase;
        float spin;
        float spinSpeed;
        float burst;
        boolean resting;
        float restTimer;
        float restMax;
        Zone zone;
    }

    private static final class Particle {
        float x;
        float y;
        float vx;
        float vy;
        float life;
        float maxLife;
        float size;
        float softness;
    }

    private static final class Zone {
        final float x;
        final float y;
        final float width;
        final float height;

        Zone(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        boolean contains(double mouseX, double mouseY) {
            return mouseX >= (double) this.x && mouseX <= (double) (this.x + this.width)
                    && mouseY >= (double) this.y && mouseY <= (double) (this.y + this.height);
        }

        boolean matches(Zone other) {
            return Math.abs(this.x - other.x) < 0.75f && Math.abs(this.y - other.y) < 0.75f
                    && Math.abs(this.width - other.width) < 0.75f && Math.abs(this.height - other.height) < 0.75f;
        }
    }
}
