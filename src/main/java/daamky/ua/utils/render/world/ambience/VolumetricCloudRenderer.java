package daamky.ua.utils.render.world.ambience;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;
import daamky.ua.utils.render.RenderSampler;

/** Dimasik's original two-pass, ray-marched volumetric cumulus renderer. */
public final class VolumetricCloudRenderer implements AutoCloseable {
    private static final Identifier VOLUME_PIPELINE_ID = id("pipeline/volumetric_clouds");
    private static final Identifier VOLUME_VERTEX = id("core/hands_fullscreen");
    private static final Identifier VOLUME_FRAGMENT = id("core/volumetric_clouds");
    private static final Identifier COMPOSITE_PIPELINE_ID = id("pipeline/volumetric_clouds_composite");
    private static final Identifier COMPOSITE_FRAGMENT = id("core/volumetric_clouds_composite");
    private static final BlendFunction PREMULTIPLIED = new BlendFunction(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE);
    private final Matrix4f inverseProjection = new Matrix4f();
    private final Matrix4f inverseView = new Matrix4f();
    private final CloudNoiseTexture noiseTexture = new CloudNoiseTexture();
    private RenderPipeline volumePipeline;
    private RenderPipeline compositePipeline;
    private TextureTarget volumeTarget;
    private GpuBuffer uniformBuffer;
    private long previousFrameNanos;
    private double windOffsetX;
    private double windOffsetZ;
    private double noisePhase;
    private boolean disabledAfterError;

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("dimasik", path); }

    public void render(RenderTarget target, Matrix4fc projection, Matrix4fc view, Vec3 cameraPosition,
                       float coverage, float speed, int quality, float sunAngle, float rainStrength, boolean paused) {
        if (disabledAfterError || target == null || cameraPosition == null || projection == null || view == null
            || target.width <= 0 || target.height <= 0 || target.getColorTextureView() == null
            || target.getDepthTextureView() == null || Math.abs(projection.determinant()) < 1.0E-8F
            || Math.abs(view.determinant()) < 1.0E-8F) return;
        try {
            initPipelines();
            int qualityIndex = Math.clamp(quality, 0, 2);
            int width = Math.max(1, (target.width + 1) / 2);
            int height = Math.max(1, (target.height + 1) / 2);
            if (volumeTarget == null) volumeTarget = new TextureTarget("dimasik_volumetric_clouds", width, height, false);
            else if (volumeTarget.width != width || volumeTarget.height != height) volumeTarget.resize(width, height);
            if (uniformBuffer == null || uniformBuffer.isClosed())
                uniformBuffer = RenderSystem.getDevice().createBuffer(() -> "dimasik:volumetric_cloud_uniforms", 136, 240L);

            long now = System.nanoTime();
            double elapsed = previousFrameNanos != 0L && !paused ? Math.clamp((now - previousFrameNanos) * 1.0E-9, 0.0, 0.1) : 0.0;
            previousFrameNanos = now;
            double delta = elapsed * Math.clamp(speed, 0.0F, 5.0F);
            windOffsetX += delta * 2.8;
            windOffsetZ += delta * 0.65;
            noisePhase = (noisePhase + delta * 0.009) % (Math.PI * 2.0);

            float sunX = (float)-Math.sin(sunAngle);
            float sunY = (float)Math.cos(sunAngle);
            float daylight = smoothstep(-0.12F, 0.22F, sunY);
            float twilight = (1.0F - smoothstep(0.05F, 0.45F, Math.abs(sunY))) * daylight;
            float rain = Math.clamp(rainStrength, 0.0F, 1.0F);
            float direct = (0.07F + 0.88F * daylight) * (1.0F - rain * 0.4F);
            float ambientRain = 1.0F - rain * 0.22F;
            float lightX = sunY >= 0.0F ? sunX : -sunX;
            float lightY = Math.max(0.08F, Math.abs(sunY));
            inverseProjection.set(projection).invert();
            inverseView.set(view).invert();

            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            noiseTexture.ensureUploaded(encoder);
            try (MemoryStack stack = MemoryStack.stackPush()) {
                ByteBuffer data = stack.calloc(240);
                inverseProjection.get(0, data);
                inverseView.get(64, data);
                put4(data, 128, wrap(cameraPosition.x * (1.0 / 360.0)), (float)(cameraPosition.y - 192.0), wrap(cameraPosition.z * (1.0 / 360.0)), 0.0F);
                put4(data, 144, 1.0F / 360.0F, 176.0F, Math.clamp(coverage, 0.1F, 1.0F), 0.035F);
                put4(data, 160, wrap(-windOffsetX / 360.0), wrap(-windOffsetZ / 360.0), (float)noisePhase, qualityIndex);
                put4(data, 176, lightX, lightY, 0.12F, daylight);
                put4(data, 192, direct, direct * (1.0F - 0.32F * twilight), direct * (1.0F - 0.58F * twilight), rain);
                put4(data, 208, (0.045F + 0.585F * daylight) * ambientRain, (0.065F + 0.595F * daylight) * ambientRain, (0.11F + 0.59F * daylight) * ambientRain, 0.0F);
                put4(data, 224, width, height, 4096.0F, qualityIndex == 0 ? 64.0F : qualityIndex == 1 ? 80.0F : 96.0F);
                data.position(0);
                encoder.writeToBuffer(uniformBuffer.slice(0L, 240L), data);
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "dimasik:volumetric_cloud_raymarch", volumeTarget.getColorTextureView(), OptionalInt.of(0))) {
                pass.setPipeline(volumePipeline);
                pass.setUniform("VolumetricClouds", uniformBuffer);
                pass.bindTexture("DepthSampler", target.getDepthTextureView(), RenderSampler.nearest());
                noiseTexture.bind(pass);
                pass.draw(0, 3);
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "dimasik:volumetric_cloud_composite", target.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(compositePipeline);
                pass.setUniform("VolumetricClouds", uniformBuffer);
                pass.bindTexture("DepthSampler", target.getDepthTextureView(), RenderSampler.nearest());
                GpuTextureView cloudView = volumeTarget.getColorTextureView();
                pass.bindTexture("CloudSampler", cloudView, RenderSampler.linear());
                pass.draw(0, 3);
            }
        } catch (Throwable error) {
            disabledAfterError = true;
            error.printStackTrace();
            close();
        }
    }

    private void initPipelines() {
        if (volumePipeline == null) {
            volumePipeline = RenderPipelines.register(RenderPipeline.builder(new Snippet[0])
                .withLocation(VOLUME_PIPELINE_ID).withVertexShader(VOLUME_VERTEX).withFragmentShader(VOLUME_FRAGMENT)
                .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
                .withUniform("VolumetricClouds", UniformType.UNIFORM_BUFFER)
                .withSampler("DepthSampler").withSampler("CloudNoiseSampler")
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build());
        }
        if (compositePipeline == null) {
            compositePipeline = RenderPipelines.register(RenderPipeline.builder(new Snippet[0])
                .withLocation(COMPOSITE_PIPELINE_ID).withVertexShader(VOLUME_VERTEX).withFragmentShader(COMPOSITE_FRAGMENT)
                .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
                .withUniform("VolumetricClouds", UniformType.UNIFORM_BUFFER)
                .withSampler("DepthSampler").withSampler("CloudSampler")
                .withBlend(PREMULTIPLIED)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build());
        }
    }

    private static void put4(ByteBuffer buffer, int offset, float x, float y, float z, float w) {
        buffer.putFloat(offset, x).putFloat(offset + 4, y).putFloat(offset + 8, z).putFloat(offset + 12, w);
    }
    private static float wrap(double value) { return (float)(value - Math.floor(value / 512.0) * 512.0); }
    private static float smoothstep(float a, float b, float v) {
        float t = Math.clamp((v - a) / (b - a), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    public void reset() {
        close();
        windOffsetX = windOffsetZ = noisePhase = 0.0;
        disabledAfterError = false;
    }

    @Override public void close() {
        noiseTexture.close();
        if (volumeTarget != null) volumeTarget.destroyBuffers();
        volumeTarget = null;
        if (uniformBuffer != null && !uniformBuffer.isClosed()) uniformBuffer.close();
        uniformBuffer = null;
        volumePipeline = null;
        compositePipeline = null;
        previousFrameNanos = 0L;
    }
}
