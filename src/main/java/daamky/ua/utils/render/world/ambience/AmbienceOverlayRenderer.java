package daamky.ua.utils.render.world.ambience;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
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
import org.lwjgl.system.MemoryStack;

/**
 * Full-screen overlay pass (tint, haze, falling particles) drawn over the world.
 * One instance per caller so that every caller owns its uniform buffer.
 */
public final class AmbienceOverlayRenderer implements AutoCloseable {
    public static final int FLOATS = 20;
    private static final Identifier PIPELINE_ID = Identifier.fromNamespaceAndPath("daamky", "pipeline/ambience_overlay");
    private static final Identifier SHADER = Identifier.fromNamespaceAndPath("daamky", "core/ambience_overlay");
    private static RenderPipeline pipeline;
    private static boolean disabledAfterError;

    private final String name;
    private GpuBuffer buffer;

    public AmbienceOverlayRenderer(String name) {
        this.name = name;
    }

    public static boolean isDisabledAfterError() {
        return disabledAfterError;
    }

    /** data: tint(4), haze(4), params(4), particleColor(4), extra(4). */
    public void render(RenderTarget target, float[] data) {
        if (disabledAfterError || target == null || data == null || data.length < FLOATS
            || target.getColorTextureView() == null || target.width <= 0 || target.height <= 0) {
            return;
        }

        try {
            if (pipeline == null) {
                pipeline = RenderPipelines.register(RenderPipeline.builder(new Snippet[0])
                    .withLocation(PIPELINE_ID).withVertexShader(SHADER).withFragmentShader(SHADER)
                    .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
                    .withUniform("OverlayData", UniformType.UNIFORM_BUFFER)
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build());
            }

            if (this.buffer == null || this.buffer.isClosed()) {
                this.buffer = RenderSystem.getDevice().createBuffer(() -> "daamky:" + this.name, 136, 80L);
            }

            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            try (MemoryStack stack = MemoryStack.stackPush()) {
                ByteBuffer bytes = stack.calloc(80);
                for (int i = 0; i < FLOATS; i++) {
                    bytes.putFloat(i * 4, data[i]);
                }

                encoder.writeToBuffer(this.buffer.slice(0L, 80L), bytes);
            }

            try (RenderPass pass = encoder.createRenderPass(() -> "daamky:" + this.name, target.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(pipeline);
                pass.setUniform("OverlayData", this.buffer);
                pass.draw(0, 3);
            }
        } catch (Throwable error) {
            disabledAfterError = true;
            error.printStackTrace();
        }
    }

    @Override
    public void close() {
        if (this.buffer != null && !this.buffer.isClosed()) {
            this.buffer.close();
        }

        this.buffer = null;
    }
}
