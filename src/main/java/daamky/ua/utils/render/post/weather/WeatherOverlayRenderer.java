package daamky.ua.utils.render.post.weather;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import daamky.ua.utils.render.RenderSampler;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import com.mojang.blaze3d.shaders.UniformType;
import net.minecraft.client.renderer.RenderPipelines;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;

/**
 * World-space precipitation overlay. Runs as a full-screen post pass on the main
 * framebuffer after translucent geometry: camera-lens rain droplets (wiped by
 * sprinting, swinging and breaking blocks), dense soft snow and thunderstorm
 * lightning bolts / ambient flashes are all rendered procedurally by one
 * shader, layered on top of the vanilla weather pass.
 */
public final class WeatherOverlayRenderer {
    private static final int UNIFORM_SIZE = 64;
    private static final long START_NANOS = System.nanoTime();
    private static final Identifier PIPELINE_ID = Identifier.fromNamespaceAndPath("daamky", "pipeline/post/weather_overlay");
    private static final Identifier VERTEX_SHADER = Identifier.fromNamespaceAndPath("daamky", "post/weather_overlay/weather_overlay");
    private static final Identifier FRAGMENT_SHADER = Identifier.fromNamespaceAndPath("daamky", "post/weather_overlay/weather_overlay");
    private static RenderPipeline pipeline;
    private static GpuBuffer uniformBuffer;
    private static GpuTexture sceneCopyTexture;
    private static GpuTextureView sceneCopyTextureView;
    private static GpuTexture depthCopyTexture;
    private static GpuTextureView depthCopyTextureView;
    private static int textureWidth = -1;
    private static int textureHeight = -1;
    private static boolean disabledAfterError;

    private WeatherOverlayRenderer() {
    }

    public static boolean isDisabledAfterError() {
        return disabledAfterError;
    }

    public static void clear() {
        WeatherOverlayRenderer.closeTextures();
    }

    /**
     * @param weatherType 1 = rain, 2 = thunder, 3 = snow
     * @param intensity   precipitation intensity 0..1
     * @param flash       current lightning flash 0..1 (thunder only)
     * @param boltSeed    random seed (0..1) of the active lightning bolt
     * @param snowCover   ground snow cover 0..1 (denser snowfall when covered)
     * @param wind        signed horizontal wind slant
     * @param wetness     camera lens wetness 0..1 (gates droplet density)
     * @param wipeProgress 0..1 sweep progress of the active lens wipe (1 = idle)
     * @param wipeStartX  wipe start position (in aspect-corrected UV space, x)
     * @param wipeStartY  wipe start position (y)
     * @param wipeDirX    normalized wipe direction (x)
     * @param wipeDirY    normalized wipe direction (y)
     * @param wipeStrength 0..1 strength of the active wipe
     * @param rainSlider  user rain intensity slider factor 0..2
     */
    public static void apply(RenderTarget target, float weatherType, float intensity, float flash, float boltSeed,
                             float snowCover, float wind, float wetness, float wipeProgress,
                             float wipeStartX, float wipeStartY, float wipeDirX, float wipeDirY,
                             float wipeStrength, float rainSlider) {
        if (disabledAfterError || target == null || weatherType < 0.5f || intensity <= 0.001f) {
            return;
        }
        if (target.getColorTexture() == null || target.getDepthTexture() == null || target.getColorTextureView() == null
                || target.width <= 0 || target.height <= 0) {
            return;
        }
        WeatherOverlayRenderer.init();
        if (pipeline == null || uniformBuffer == null || !WeatherOverlayRenderer.ensureTextures(target.width, target.height)) {
            return;
        }
        try {
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.copyTextureToTexture(target.getColorTexture(), sceneCopyTexture, 0, 0, 0, 0, 0,
                    target.width, target.height);
            encoder.copyTextureToTexture(target.getDepthTexture(), depthCopyTexture, 0, 0, 0, 0, 0,
                    target.width, target.height);
            float aspect = (float) target.width / (float) Math.max(1, target.height);
            WeatherOverlayRenderer.writeUniforms(encoder, weatherType, intensity, flash, boltSeed, snowCover, wind, aspect,
                    wetness, wipeProgress, wipeStartX, wipeStartY, wipeDirX, wipeDirY, wipeStrength, rainSlider);
            try (RenderPass renderPass = encoder.createRenderPass(() -> "daamky:weather_overlay", target.getColorTextureView(), OptionalInt.empty())) {
                renderPass.setPipeline(pipeline);
                renderPass.setUniform("WeatherData", uniformBuffer);
                renderPass.bindTexture("SceneSampler", sceneCopyTextureView, RenderSampler.linear());
                renderPass.bindTexture("DepthSampler", depthCopyTextureView, RenderSampler.nearest());
                renderPass.draw(0, 6);
            }
        }
        catch (Throwable throwable) {
            disabledAfterError = true;
            throwable.printStackTrace();
            WeatherOverlayRenderer.closeTextures();
            WeatherOverlayRenderer.closeUniformBuffer();
        }
    }

    private static void init() {
        if (disabledAfterError) {
            return;
        }
        try {
            if (pipeline == null) {
                pipeline = RenderPipelines.register(RenderPipeline.builder(new RenderPipeline.Snippet[0])
                        .withLocation(PIPELINE_ID)
                        .withVertexShader(VERTEX_SHADER)
                        .withFragmentShader(FRAGMENT_SHADER)
                        .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                        .withUniform("WeatherData", UniformType.UNIFORM_BUFFER)
                        .withSampler("SceneSampler")
                        .withSampler("DepthSampler")
                        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                        .withDepthWrite(false)
                        .withCull(false)
                        .build());
            }
            if (uniformBuffer == null || uniformBuffer.isClosed() || uniformBuffer.size() < (long) UNIFORM_SIZE) {
                WeatherOverlayRenderer.closeUniformBuffer();
                uniformBuffer = RenderSystem.getDevice().createBuffer(() -> "daamky:weather_overlay_uniforms", 136, (long) UNIFORM_SIZE);
            }
        }
        catch (Throwable throwable) {
            disabledAfterError = true;
            throwable.printStackTrace();
            pipeline = null;
            WeatherOverlayRenderer.closeUniformBuffer();
        }
    }

    private static boolean ensureTextures(int width, int height) {
        GpuDevice device = RenderSystem.tryGetDevice();
        if (device == null) {
            return false;
        }
        if (sceneCopyTexture != null && sceneCopyTextureView != null && depthCopyTexture != null
                && depthCopyTextureView != null && textureWidth == width && textureHeight == height) {
            return true;
        }
        WeatherOverlayRenderer.closeTextures();
        sceneCopyTexture = device.createTexture(() -> "daamky:weather_overlay_scene", 5, TextureFormat.RGBA8, width, height, 1, 1);
        sceneCopyTextureView = device.createTextureView(sceneCopyTexture);
        depthCopyTexture = device.createTexture(() -> "daamky:weather_overlay_depth", 5, TextureFormat.DEPTH32, width, height, 1, 1);
        depthCopyTextureView = device.createTextureView(depthCopyTexture);
        textureWidth = width;
        textureHeight = height;
        return true;
    }

    private static void writeUniforms(CommandEncoder encoder, float weatherType, float intensity, float flash,
                                      float boltSeed, float snowCover, float wind, float aspect,
                                      float wetness, float wipeProgress, float wipeStartX, float wipeStartY,
                                      float wipeDirX, float wipeDirY, float wipeStrength, float rainSlider) {
        float time = (float) ((System.nanoTime() - START_NANOS) / 1.0E9) % 2048.0f;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer data = stack.calloc(UNIFORM_SIZE);
            // WeatherParams: x = type, y = intensity, z = time, w = lightning flash
            data.putFloat(0, weatherType);
            data.putFloat(4, Math.clamp(intensity, 0.0f, 1.0f));
            data.putFloat(8, time);
            data.putFloat(12, Math.clamp(flash, 0.0f, 1.0f));
            // WeatherExtra: x = aspect, y = snow cover, z = wind slant, w = bolt seed
            data.putFloat(16, Math.max(0.1f, aspect));
            data.putFloat(20, Math.clamp(snowCover, 0.0f, 1.0f));
            data.putFloat(24, Math.clamp(wind, -2.0f, 2.0f));
            data.putFloat(28, boltSeed);
            // LensData: x = wetness, y = wipe progress, z = wipe start x, w = wipe start y
            data.putFloat(32, Math.clamp(wetness, 0.0f, 1.0f));
            data.putFloat(36, Math.clamp(wipeProgress, 0.0f, 1.0f));
            data.putFloat(40, wipeStartX);
            data.putFloat(44, wipeStartY);
            // WipeData: x = dir x, y = dir y, z = wipe strength, w = rain slider factor
            data.putFloat(48, wipeDirX);
            data.putFloat(52, wipeDirY);
            data.putFloat(56, Math.clamp(wipeStrength, 0.0f, 1.0f));
            data.putFloat(60, Math.clamp(rainSlider, 0.0f, 2.0f));
            data.position(0);
            encoder.writeToBuffer(uniformBuffer.slice(0L, (long) UNIFORM_SIZE), data);
        }
    }

    private static void closeTextures() {
        if (sceneCopyTextureView != null) {
            sceneCopyTextureView.close();
            sceneCopyTextureView = null;
        }
        if (sceneCopyTexture != null) {
            sceneCopyTexture.close();
            sceneCopyTexture = null;
        }
        if (depthCopyTextureView != null) {
            depthCopyTextureView.close();
            depthCopyTextureView = null;
        }
        if (depthCopyTexture != null) {
            depthCopyTexture.close();
            depthCopyTexture = null;
        }
        textureWidth = -1;
        textureHeight = -1;
    }

    private static void closeUniformBuffer() {
        if (uniformBuffer != null) {
            uniformBuffer.close();
            uniformBuffer = null;
        }
    }
}
