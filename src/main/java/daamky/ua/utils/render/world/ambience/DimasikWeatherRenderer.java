package daamky.ua.utils.render.world.ambience;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import daamky.ua.api.module.impl.visual.Ambience;
import daamky.ua.utils.render.RenderSampler;

/**
 * Dimasik's GPU precipitation pass: 64x64x2 deterministic particle field,
 * screen-space surface impacts, and the 128x128 roof heightmap.
 */
public final class DimasikWeatherRenderer {
    private static final Identifier SNOW_PARTICLE_ID = id("pipeline/weather_particles");
    private static final Identifier SNOW_PARTICLE_VS = id("core/weather_particles");
    private static final Identifier SNOW_PARTICLE_FS = id("core/weather_particles");
    private static final Identifier RAIN_PARTICLE_ID = id("pipeline/weather_rain");
    private static final Identifier RAIN_PARTICLE_VS = id("core/weather_particles_rain");
    private static final Identifier RAIN_PARTICLE_FS = id("core/weather_particles_rain");
    private static final Identifier SNOW_GROUND_ID = id("pipeline/weather_ground");
    private static final Identifier SNOW_GROUND_VS = id("core/weather_ground");
    private static final Identifier SNOW_GROUND_FS = id("core/weather_ground");
    private static final Identifier RAIN_GROUND_ID = id("pipeline/weather_rain_ground");
    private static final Identifier RAIN_GROUND_VS = id("core/weather_ground_rain");
    private static final Identifier RAIN_GROUND_FS = id("core/weather_ground_rain");
    private static final Identifier GROUND_COMPOSITE_ID = id("pipeline/weather_ground_composite");
    private static final Identifier GROUND_COMPOSITE_FS = id("core/weather_ground_composite");
    private static final int WEATHER_BYTES = 400;
    private static final int MAX_PARTICLES = 8192;

    private static RenderPipeline snowParticlePipeline;
    private static RenderPipeline rainParticlePipeline;
    private static RenderPipeline snowGroundPipeline;
    private static RenderPipeline rainGroundPipeline;
    private static RenderPipeline groundCompositePipeline;
    private static GpuBuffer weatherUniform;
    private static GpuBuffer quadVertices;
    private static TextureTarget groundTarget;
    private static final RainRoofHeightmap roofHeightmap = new RainRoofHeightmap();
    private static long previousFrameNanos;
    private static double elapsedWeather;
    private static double driftX;
    private static double driftZ;
    private static double fallPhase;
    private static boolean disabledAfterError;

    private DimasikWeatherRenderer() { }
    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("dimasik", path); }

    public static boolean shouldReplaceVanillaWeather() {
        Ambience ambience = Ambience.getInstance();
        return ambience != null && ambience.isEnabled() && ambience.getDimasikWeatherType() != 0
            && ambience.getDimasikWeatherIntensity() > 0.001F && !disabledAfterError;
    }

    public static void render(Minecraft minecraft, Matrix4fc projection, Matrix4fc view, GpuBufferSlice fog,
                              Vec3 cameraPosition, boolean paused) {
        if (disabledAfterError || minecraft == null || minecraft.level == null || cameraPosition == null
            || projection == null || view == null || !shouldReplaceVanillaWeather()) return;
        if (fog == null) return;
        RenderTarget target = minecraft.getMainRenderTarget();
        if (target == null || target.getColorTextureView() == null || target.getDepthTextureView() == null
            || target.width <= 0 || target.height <= 0) return;
        Ambience ambience = Ambience.getInstance();
        if (ambience == null) return;
        try {
            initPipelines();
            int type = ambience.getDimasikWeatherType();
            boolean rain = type == 1;
            int color = rain ? ambience.getDimasikRainColor() : ambience.getDimasikSnowColor();
            float intensity = Math.clamp(ambience.getDimasikWeatherIntensity(), 0.0F, 1.0F);
            float distance = ambience.getDimasikWeatherDistance();
            float fallSpeed = ambience.getDimasikFallSpeed();
            float particleSize = ambience.getDimasikParticleSize();
            float windSpeed = ambience.getDimasikWindSpeed();
            float windRadians = (float)Math.toRadians(ambience.getDimasikWindDirection());
            float windX = (float)Math.sin(windRadians) * windSpeed;
            float windZ = (float)Math.cos(windRadians) * windSpeed;
            if (type == 3) {
                windSpeed = Math.max(windSpeed, 4.0F) + 3.5F + (float)Math.sin(elapsedWeather * 0.7) * 2.2F
                    + (float)Math.sin(elapsedWeather * 0.23 + 1.7) * 3.0F;
                windRadians += (float)Math.sin(elapsedWeather * 0.11) * (float)Math.toRadians(14.0);
                windX = (float)Math.sin(windRadians) * windSpeed;
                windZ = (float)Math.cos(windRadians) * windSpeed;
            } else if (rain) {
                float sway = 0.85F + 0.15F * (float)Math.sin(elapsedWeather * 0.47);
                windX *= sway;
                windZ *= sway;
            }
            windSpeed = (float)Math.sqrt(windX * windX + windZ * windZ);
            float dropY = (rain ? -10.0F : -4.5F) * Math.max(fallSpeed, 0.01F);
            float motionX = windX * (rain ? 0.5F : 1.0F);
            float motionZ = windZ * (rain ? 0.5F : 1.0F);
            float motionLength = (float)Math.sqrt(motionX * motionX + dropY * dropY + motionZ * motionZ);
            float dirX = motionX / Math.max(motionLength, 1.0E-4F);
            float dirY = dropY / Math.max(motionLength, 1.0E-4F);
            float dirZ = motionZ / Math.max(motionLength, 1.0E-4F);

            long now = System.nanoTime();
            float delta = previousFrameNanos == 0L ? 0.0F : (float)Math.clamp((now - previousFrameNanos) / 1.0E9, 0.0, 0.05);
            previousFrameNanos = now;
            if (!paused && !minecraft.level.tickRateManager().isFrozen()) elapsedWeather += delta;
            float time = (float)elapsedWeather;
            fallPhase += (rain ? 10.0 : type == 3 ? 4.5 : 1.8) * fallSpeed * delta;
            driftX += motionX * delta;
            driftZ += motionZ * delta;

            float span = Math.clamp(distance * 1.1F, 20.0F, 48.0F);
            float cellSize = distance * 2.0F / 64.0F;
            float cameraTopPhase = wrap(cameraPosition.y + span * 0.5, span);
            double gridX = Math.floor((cameraPosition.x - driftX) / cellSize) - 32.0;
            double gridZ = Math.floor((cameraPosition.z - driftZ) / cellSize) - 32.0;
            float offsetX = (float)(gridX * cellSize + driftX - cameraPosition.x);
            float offsetZ = (float)(gridZ * cellSize + driftZ - cameraPosition.z);
            float wrappedGridX = wrap(gridX, 4096.0);
            float wrappedGridZ = wrap(gridZ, 4096.0);
            float groundSize = rain ? Math.max(0.85F, ambience.getDimasikGroundEffectSize() * 2.6F) : 1.25F;
            float colorAlpha = ((color >>> 24) & 255) / 255.0F;
            float alphaFactor = (0.38F + 0.4F * intensity) * colorAlpha;
            int instances = Math.clamp(Math.round(MAX_PARTICLES * (0.12F + 0.88F * intensity)), 1, MAX_PARTICLES);

            Matrix4f inverseProjection = new Matrix4f(projection).invert();
            Matrix4f inverseView = new Matrix4f(view).invert();
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            if (rain) roofHeightmap.update((ClientLevel)minecraft.level, cameraPosition, encoder);
            else roofHeightmap.close();
            writeWeatherUniform(encoder, projection, view, inverseProjection, inverseView, cameraPosition,
                target.width, target.height, type, intensity, fallSpeed, particleSize, distance, windX, windZ, groundSize,
                ambience.getDimasikGroundEffectLifetime(), color, time, fallPhase, driftX, driftZ,
                offsetX, offsetZ, wrappedGridX, wrappedGridZ, dirX, dirY, dirZ, windSpeed, span,
                cellSize, cameraTopPhase, alphaFactor);

            if (ambience.hasDimasikGroundEffects()) {
                renderGround(target, fog, rain, encoder);
            }
            renderParticles(target, fog, rain, instances, encoder);
        } catch (Throwable error) {
            error.printStackTrace();
            close();
            disabledAfterError = true;
        }
    }

    private static void writeWeatherUniform(CommandEncoder encoder, Matrix4fc projection, Matrix4fc view,
                                           Matrix4fc inverseProjection, Matrix4fc inverseView, Vec3 camera,
                                           int width, int height, int type, float intensity, float fallSpeed,
                                           float particleSize, float distance, float windX, float windZ, float groundSize,
                                           float groundLifetime, int argb, float time,
                                           double fall, double driftWorldX, double driftWorldZ,
                                           float offsetX, float offsetZ, float gridX, float gridZ,
                                           float dirX, float dirY, float dirZ, float windSpeed,
                                           float span, float cellSize, float cameraTopPhase, float alphaFactor) {
        float r = ((argb >>> 16) & 255) / 255.0F;
        float g = ((argb >>> 8) & 255) / 255.0F;
        float b = (argb & 255) / 255.0F;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer data = stack.calloc(WEATHER_BYTES);
            projection.get(0, data);
            view.get(64, data);
            inverseProjection.get(128, data);
            inverseView.get(192, data);
            double worldPatternPeriod = Math.max(0.01F, groundSize) * 4096.0;
            put4(data, 256, wrap(camera.x, worldPatternPeriod), (float)camera.y, wrap(camera.z, worldPatternPeriod), time);
            put4(data, 272, width, height, type, intensity);
            put4(data, 288, fallSpeed, particleSize, distance, 0.0F);
            put4(data, 304, windX, windZ, groundLifetime, groundSize);
            put4(data, 320, r, g, b, 1.0F);
            put4(data, 336, wrap(fall, span), wrap(driftWorldX, 4096.0), wrap(driftWorldZ, 4096.0), wrap(time, 4096.0));
            put4(data, 352, offsetX, offsetZ, gridX, gridZ);
            put4(data, 368, dirX, dirY, dirZ, windSpeed);
            put4(data, 384, span, cellSize, cameraTopPhase, alphaFactor);
            data.position(0);
            encoder.writeToBuffer(weatherUniform.slice(0L, WEATHER_BYTES), data);
        }
    }

    private static void renderGround(RenderTarget target, com.mojang.blaze3d.buffers.GpuBufferSlice fog,
                                     boolean rain, CommandEncoder encoder) {
        int width = Math.max(1, (target.width + 1) / 2);
        int height = Math.max(1, (target.height + 1) / 2);
        if (groundTarget == null) groundTarget = new TextureTarget("dimasik_weather_ground", width, height, false);
        else if (groundTarget.width != width || groundTarget.height != height) groundTarget.resize(width, height);
        try (RenderPass pass = encoder.createRenderPass(() -> "dimasik:weather_ground_effects", groundTarget.getColorTextureView(), OptionalInt.of(0))) {
            pass.setPipeline(rain ? rainGroundPipeline : snowGroundPipeline);
            pass.setUniform("Weather", weatherUniform);
            pass.setUniform("Fog", fog);
            pass.bindTexture("DepthSampler", target.getDepthTextureView(), RenderSampler.nearest());
            if (rain) roofHeightmap.bind(pass);
            drawQuad(pass, 1);
        }
        try (RenderPass pass = encoder.createRenderPass(() -> "dimasik:weather_ground_composite", target.getColorTextureView(), OptionalInt.empty())) {
            pass.setPipeline(groundCompositePipeline);
            pass.bindTexture("Sampler0", groundTarget.getColorTextureView(), RenderSampler.linear());
            drawQuad(pass, 1);
        }
    }

    private static void renderParticles(RenderTarget target, com.mojang.blaze3d.buffers.GpuBufferSlice fog,
                                        boolean rain, int instances, CommandEncoder encoder) {
        try (RenderPass pass = encoder.createRenderPass(() -> "dimasik:weather_particles", target.getColorTextureView(),
            OptionalInt.empty(), target.getDepthTextureView(), java.util.OptionalDouble.empty())) {
            pass.setPipeline(rain ? rainParticlePipeline : snowParticlePipeline);
            pass.setUniform("Weather", weatherUniform);
            pass.setUniform("Fog", fog);
            if (rain) roofHeightmap.bind(pass);
            drawQuad(pass, instances);
        }
    }

    private static void drawQuad(RenderPass pass, int instances) {
        var sequential = RenderSystem.getSequentialBuffer(Mode.QUADS);
        pass.setVertexBuffer(0, quadVertices);
        pass.setIndexBuffer(sequential.getBuffer(6), sequential.type());
        pass.drawIndexed(0, 0, 6, instances);
    }

    private static void initPipelines() {
        if (snowParticlePipeline != null && rainParticlePipeline != null && snowGroundPipeline != null
            && rainGroundPipeline != null && groundCompositePipeline != null && weatherUniform != null
            && quadVertices != null) return;
        if (snowParticlePipeline == null) {
            snowParticlePipeline = pipeline("pipeline/weather_particles", "core/weather_particles", "core/weather_particles",
                true, BlendFunction.LIGHTNING, false, false);
        }
        if (rainParticlePipeline == null) {
            rainParticlePipeline = pipeline("pipeline/weather_rain", "core/weather_particles_rain", "core/weather_particles_rain",
                true, BlendFunction.TRANSLUCENT, true, false);
        }
        if (snowGroundPipeline == null) {
            snowGroundPipeline = pipeline("pipeline/weather_ground", "core/weather_ground", "core/weather_ground",
                false, null, false, true);
        }
        if (rainGroundPipeline == null) {
            rainGroundPipeline = pipeline("pipeline/weather_rain_ground", "core/weather_ground_rain", "core/weather_ground_rain",
                false, null, true, true);
        }
        if (groundCompositePipeline == null) {
            groundCompositePipeline = RenderPipelines.register(RenderPipeline.builder(new Snippet[0])
                .withLocation(GROUND_COMPOSITE_ID).withVertexShader(SNOW_GROUND_VS).withFragmentShader(GROUND_COMPOSITE_FS)
                .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS).withSampler("Sampler0")
                .withBlend(BlendFunction.TRANSLUCENT).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false).withCull(false).build());
        }
        if (weatherUniform == null || weatherUniform.isClosed())
            weatherUniform = RenderSystem.getDevice().createBuffer(() -> "dimasik:weather_uniforms", 136, WEATHER_BYTES);
        if (quadVertices == null || quadVertices.isClosed()) {
            ByteBuffer vertices = MemoryUtil.memAlloc(48);
            try {
                vertices.putFloat(-1).putFloat(-1).putFloat(0);
                vertices.putFloat(1).putFloat(-1).putFloat(0);
                vertices.putFloat(1).putFloat(1).putFloat(0);
                vertices.putFloat(-1).putFloat(1).putFloat(0);
                vertices.flip();
                quadVertices = RenderSystem.getDevice().createBuffer(() -> "dimasik:weather_quad", 40, vertices);
            } finally { MemoryUtil.memFree(vertices); }
        }
    }

    private static RenderPipeline pipeline(String name, String vertex, String fragment,
                                           boolean depthTest, BlendFunction blend,
                                           boolean rainRoof, boolean depthSampler) {
        var builder = RenderPipeline.builder(new Snippet[0])
            .withLocation(id(name)).withVertexShader(id(vertex)).withFragmentShader(id(fragment))
            .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
            .withUniform("Weather", UniformType.UNIFORM_BUFFER)
            .withUniform("Fog", UniformType.UNIFORM_BUFFER);
        if (rainRoof) {
            builder.withUniform("RainRoof", UniformType.UNIFORM_BUFFER).withSampler("RoofSampler");
        }
        if (depthSampler) builder.withSampler("DepthSampler");
        builder.withDepthTestFunction(depthTest ? DepthTestFunction.GREATER_DEPTH_TEST : DepthTestFunction.NO_DEPTH_TEST);
        if (blend != null) builder.withBlend(blend);
        builder.withDepthWrite(false).withCull(false);
        return RenderPipelines.register(builder.build());
    }

    private static void put4(ByteBuffer buffer, int offset, float x, float y, float z, float w) {
        buffer.putFloat(offset, x).putFloat(offset + 4, y).putFloat(offset + 8, z).putFloat(offset + 12, w);
    }
    private static float wrap(double value, double period) { return (float)(value - Math.floor(value / period) * period); }

    public static void close() {
        roofHeightmap.close();
        if (groundTarget != null) groundTarget.destroyBuffers();
        groundTarget = null;
        if (weatherUniform != null && !weatherUniform.isClosed()) weatherUniform.close();
        if (quadVertices != null && !quadVertices.isClosed()) quadVertices.close();
        weatherUniform = null;
        quadVertices = null;
        snowParticlePipeline = rainParticlePipeline = snowGroundPipeline = rainGroundPipeline = groundCompositePipeline = null;
        previousFrameNanos = 0L;
        elapsedWeather = driftX = driftZ = fallPhase = 0.0;
        disabledAfterError = false;
    }
}
