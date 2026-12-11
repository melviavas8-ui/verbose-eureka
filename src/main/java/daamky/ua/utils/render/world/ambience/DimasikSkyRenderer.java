package daamky.ua.utils.render.world.ambience;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;

/** Dimasik's original Nightix Aurora and Shine Sky shader passes. */
public final class DimasikSkyRenderer {
    private static final long START_MILLIS = System.currentTimeMillis();
    private static final Identifier AURORA_PIPELINE_ID = id("pipeline/nightix_aurora");
    private static final Identifier AURORA_SHADER = id("core/nightix_aurora");
    private static final Identifier SHINE_PIPELINE_ID = id("pipeline/shine_sky");
    private static final Identifier FULLSCREEN_VERTEX = id("core/hands_fullscreen");
    private static final Identifier SHINE_FRAGMENT = id("core/shine_sky");
    private static RenderPipeline auroraPipeline;
    private static RenderPipeline shinePipeline;
    private static GpuBuffer auroraSettings;
    private static GpuBuffer auroraView;
    private static GpuBuffer shineSettings;
    private static Matrix4f projection = new Matrix4f();
    private static Matrix4f view = new Matrix4f();
    private static boolean disabledAfterError;

    private DimasikSkyRenderer() { }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("dimasik", path);
    }

    public static void setMatrices(Matrix4fc projectionMatrix, Matrix4fc viewMatrix) {
        if (projectionMatrix != null && viewMatrix != null) {
            projection.set(projectionMatrix);
            view.set(viewMatrix);
        }
    }

    public static void renderAurora(RenderTarget target, float strength, float speed, float scale, float stars,
                                    int primaryArgb, int secondaryArgb, boolean vanillaSky) {
        if (disabledAfterError || !valid(target)) return;
        try {
            initAurora();
            Matrix4f invProjection = new Matrix4f(projection).invert();
            Matrix4f invView = new Matrix4f(view).invert();
            if (!invProjection.isFinite() || !invView.isFinite()) return;
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            try (MemoryStack stack = MemoryStack.stackPush()) {
                ByteBuffer settings = stack.calloc(96);
                float opacity = vanillaSky ? 0.78F : 1.0F;
                settings.putFloat(0, target.width).putFloat(4, target.height)
                    .putFloat(8, (System.currentTimeMillis() - START_MILLIS) / 1000.0F)
                    .putFloat(12, opacity);
                putColor(settings, 16, primaryArgb, opacity);
                putColor(settings, 32, secondaryArgb, opacity);
                settings.putFloat(48, 1.0F).putFloat(52, 1.0F).putFloat(56, 1.0F).putFloat(60, opacity);
                settings.putFloat(64, 0.0F).putFloat(68, clamp(speed, 0.0F, 5.0F))
                    .putFloat(72, clamp(scale, 0.01F, 8.0F)).putFloat(76, clamp(strength, 0.0F, 4.0F));
                settings.putFloat(80, clamp(stars, 0.0F, 1.0F)).putFloat(84, vanillaSky ? 1.0F : 0.0F)
                    .putFloat(88, 0.0F).putFloat(92, 0.0F);
                settings.position(0);
                encoder.writeToBuffer(auroraSettings.slice(0L, 96L), settings);

                ByteBuffer matrices = stack.calloc(128);
                invProjection.get(0, matrices);
                invView.get(64, matrices);
                matrices.position(0);
                encoder.writeToBuffer(auroraView.slice(0L, 128L), matrices);
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "dimasik:nightix_aurora", target.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(auroraPipeline);
                pass.setUniform("ShaderSkyData", auroraSettings);
                pass.setUniform("AuroraView", auroraView);
                pass.draw(0, 3);
            }
        } catch (Throwable error) {
            disable(error);
        }
    }

    public static void renderShine(RenderTarget target, float time, float strength, float softness, float coverage,
                                   int primaryArgb, int secondaryArgb) {
        if (disabledAfterError || !valid(target)) return;
        try {
            initShine();
            Matrix4f inverseViewProjection = new Matrix4f(projection).mul(view).invert();
            if (!inverseViewProjection.isFinite()) return;
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            try (MemoryStack stack = MemoryStack.stackPush()) {
                ByteBuffer data = stack.calloc(112);
                inverseViewProjection.get(0, data);
                putColor(data, 64, primaryArgb, 1.0F);
                putColor(data, 80, secondaryArgb, 1.0F);
                data.putFloat(96, Float.isFinite(time) ? time : 0.0F)
                    .putFloat(100, clamp(strength, 0.0F, 4.0F))
                    .putFloat(104, clamp(softness, 0.0F, 1.0F))
                    .putFloat(108, clamp(coverage, 0.0F, 1.0F));
                data.position(0);
                encoder.writeToBuffer(shineSettings.slice(0L, 112L), data);
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "dimasik:shine_sky", target.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(shinePipeline);
                pass.setUniform("ShineSky", shineSettings);
                pass.draw(0, 3);
            }
        } catch (Throwable error) {
            disable(error);
        }
    }

    private static boolean valid(RenderTarget target) {
        return target != null && target.width > 0 && target.height > 0 && target.getColorTextureView() != null;
    }

    private static void initAurora() {
        if (auroraPipeline == null) {
            auroraPipeline = RenderPipelines.register(RenderPipeline.builder(new Snippet[0])
                .withLocation(AURORA_PIPELINE_ID).withVertexShader(AURORA_SHADER).withFragmentShader(AURORA_SHADER)
                .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
                .withUniform("ShaderSkyData", UniformType.UNIFORM_BUFFER).withUniform("AuroraView", UniformType.UNIFORM_BUFFER)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build());
        }
        if (auroraSettings == null || auroraSettings.isClosed())
            auroraSettings = RenderSystem.getDevice().createBuffer(() -> "dimasik:nightix_aurora_settings", 136, 96L);
        if (auroraView == null || auroraView.isClosed())
            auroraView = RenderSystem.getDevice().createBuffer(() -> "dimasik:nightix_aurora_view", 136, 128L);
    }

    private static void initShine() {
        if (shinePipeline == null) {
            shinePipeline = RenderPipelines.register(RenderPipeline.builder(new Snippet[0])
                .withLocation(SHINE_PIPELINE_ID).withVertexShader(FULLSCREEN_VERTEX).withFragmentShader(SHINE_FRAGMENT)
                .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
                .withUniform("ShineSky", UniformType.UNIFORM_BUFFER)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build());
        }
        if (shineSettings == null || shineSettings.isClosed())
            shineSettings = RenderSystem.getDevice().createBuffer(() -> "dimasik:shine_sky_uniforms", 136, 112L);
    }

    private static void putColor(ByteBuffer buffer, int offset, int argb, float alpha) {
        buffer.putFloat(offset, ((argb >>> 16) & 255) / 255.0F);
        buffer.putFloat(offset + 4, ((argb >>> 8) & 255) / 255.0F);
        buffer.putFloat(offset + 8, (argb & 255) / 255.0F);
        float sourceAlpha = ((argb >>> 24) & 255) / 255.0F;
        buffer.putFloat(offset + 12, sourceAlpha * alpha);
    }

    private static float clamp(float value, float min, float max) {
        return Float.isFinite(value) ? Math.clamp(value, min, max) : min;
    }

    public static boolean isDisabledAfterError() {
        return disabledAfterError;
    }

    public static void close() {
        closeBuffer(auroraSettings);
        closeBuffer(auroraView);
        closeBuffer(shineSettings);
        auroraSettings = null;
        auroraView = null;
        shineSettings = null;
        auroraPipeline = null;
        shinePipeline = null;
        projection.identity();
        view.identity();
        disabledAfterError = false;
    }

    private static void closeBuffer(GpuBuffer buffer) {
        if (buffer != null && !buffer.isClosed()) buffer.close();
    }

    private static void disable(Throwable error) {
        disabledAfterError = true;
        error.printStackTrace();
        closeBuffer(auroraSettings); closeBuffer(auroraView); closeBuffer(shineSettings);
        auroraSettings = null; auroraView = null; shineSettings = null;
        auroraPipeline = null; shinePipeline = null;
    }
}
