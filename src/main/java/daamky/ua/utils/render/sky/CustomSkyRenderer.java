package daamky.ua.utils.render.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import com.mojang.blaze3d.shaders.UniformType;
import net.minecraft.client.renderer.RenderPipelines;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public final class CustomSkyRenderer {
    private static final int UNIFORM_SIZE = 128;
    private static final int SKY_DATA_SIZE = 48;
    private static final int VERTEX_COUNT = 6;
    private static final int VERTEX_SIZE = 12;
    private static final float SKY_SIZE = 2.0f;
    private static final float SKY_PLANE_Z = -16.0f;
    // Large enough to fully cover the screen even with 110-degree FOV on
    // ultrawide monitors (half-width = 16 * tan(fov/2) * aspect).
    private static final float SKY_PLANE_HALF = 128.0f;
    private static final Identifier PIPELINE_ID = Identifier.fromNamespaceAndPath((String)"daamky", (String)"pipeline/world/ambience_sky");
    private static final Identifier VERTEX_SHADER = Identifier.fromNamespaceAndPath((String)"mre", (String)"core/ambience_sky");
    private static final Identifier FRAGMENT_SHADER = Identifier.fromNamespaceAndPath((String)"mre", (String)"core/ambience_sky");
    private static final Matrix4f projectionMatrix = new Matrix4f();
    private static final Matrix4f viewMatrix = new Matrix4f();
    private static final Matrix4f skyViewMatrix = new Matrix4f();
    private static final Matrix4f combinedMatrix = new Matrix4f();
    private static final Matrix4f identityMatrix = new Matrix4f();
    private static RenderPipeline pipeline;
    private static GpuBuffer uniformBuffer;
    private static GpuBuffer skyDataBuffer;
    private static GpuBuffer vertexBuffer;
    private static boolean disabledAfterError;

    private CustomSkyRenderer() {
    }

    public static boolean isDisabledAfterError() {
        return disabledAfterError;
    }

    public static void setMatrices(Matrix4f projection, Matrix4f view) {
        if (projection != null) {
            projectionMatrix.set((Matrix4fc)projection);
        }
        if (view != null) {
            viewMatrix.set((Matrix4fc)view);
        }
    }

    public static void renderCustomSky(RenderTarget renderTarget, int skyColor, float speed, float intensity, int mode) {
        CustomSkyRenderer.renderCustomSky(renderTarget, skyColor, speed, intensity, mode, 0.0f, 0.0f, 0.0f, 0.0f);
    }

    public static void renderCustomSky(RenderTarget renderTarget, int skyColor, float speed, float intensity, int mode,
                                       float weatherType, float weatherIntensity, float lightningFlash, float lightningSeed) {
        if (!disabledAfterError && renderTarget != null && renderTarget.getColorTextureView() != null && renderTarget.width > 0 && renderTarget.height > 0) {
            CustomSkyRenderer.init();
            if (pipeline != null && uniformBuffer != null && skyDataBuffer != null && vertexBuffer != null) {
                try {
                    CustomSkyRenderer.renderSky(renderTarget, skyColor, speed, intensity, mode,
                            weatherType, weatherIntensity, lightningFlash, lightningSeed);
                }
                catch (Throwable var6) {
                    disabledAfterError = true;
                    var6.printStackTrace();
                    CustomSkyRenderer.closeBuffers();
                }
            }
        }
    }

    private static void init() {
        if (!disabledAfterError) {
            try {
                if (pipeline == null) {
                    VertexFormat format = VertexFormat.builder().add("inPosition", VertexFormatElement.POSITION).build();
                    pipeline = RenderPipelines.register((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(PIPELINE_ID).withVertexShader(VERTEX_SHADER).withFragmentShader(FRAGMENT_SHADER).withVertexFormat(format, VertexFormat.Mode.TRIANGLES).withUniform("Uniforms", UniformType.UNIFORM_BUFFER).withUniform("SkyData", UniformType.UNIFORM_BUFFER).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build());
                }
                if (uniformBuffer == null || uniformBuffer.isClosed() || uniformBuffer.size() < 128L) {
                    CustomSkyRenderer.closeUniformBuffer();
                    uniformBuffer = RenderSystem.getDevice().createBuffer(() -> "daamky:ambience_sky_uniforms", 136, 128L);
                }
                if (skyDataBuffer == null || skyDataBuffer.isClosed() || skyDataBuffer.size() < 48L) {
                    CustomSkyRenderer.closeSkyDataBuffer();
                    skyDataBuffer = RenderSystem.getDevice().createBuffer(() -> "daamky:ambience_sky_data", 136, 48L);
                }
                if (vertexBuffer == null || vertexBuffer.isClosed() || vertexBuffer.size() != 72L) {
                    CustomSkyRenderer.closeVertexBuffer();
                    vertexBuffer = RenderSystem.getDevice().createBuffer(() -> "daamky:ambience_sky_vertices", 40, 72L);
                    CustomSkyRenderer.uploadSkyQuad();
                }
            }
            catch (Throwable var1) {
                disabledAfterError = true;
                var1.printStackTrace();
                pipeline = null;
                CustomSkyRenderer.closeBuffers();
            }
        }
    }

    private static void renderSky(RenderTarget target, int skyColor, float speed, float intensity, int mode,
                                  float weatherType, float weatherIntensity, float lightningFlash, float lightningSeed) {
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        CustomSkyRenderer.writeUniforms(encoder);
        CustomSkyRenderer.writeSkyData(encoder, skyColor, speed, intensity, mode,
                weatherType, weatherIntensity, lightningFlash, lightningSeed);
        try (RenderPass renderPass = encoder.createRenderPass(() -> "daamky:block_overlay", target.getColorTextureView(), OptionalInt.empty());){
            renderPass.setPipeline(pipeline);
            renderPass.setUniform("Uniforms", uniformBuffer);
            renderPass.setUniform("SkyData", skyDataBuffer);
            renderPass.setVertexBuffer(0, vertexBuffer);
            renderPass.draw(0, VERTEX_COUNT);
        }
    }

    private static void writeUniforms(CommandEncoder encoder) {
        skyViewMatrix.set((Matrix4fc)viewMatrix);
        skyViewMatrix.m30(0.0f);
        skyViewMatrix.m31(0.0f);
        skyViewMatrix.m32(0.0f);
        skyViewMatrix.m33(1.0f);
        skyViewMatrix.m23(0.0f);
        skyViewMatrix.m13(0.0f);
        skyViewMatrix.m03(0.0f);
        ByteBuffer uniformData = MemoryUtil.memAlloc((int)128);
        try {
            // First matrix: plain projection matrix. The quad lives at z = -16
            // in view space, so projecting it without the camera rotation keeps
            // it a stable full-screen rectangle that never tilts with pitch/yaw.
            CustomSkyRenderer.putMatrix(uniformData, projectionMatrix);
            // Second matrix: rotation-only view matrix (world -> view). The
            // shader transposes it to turn each view ray back into a world ray
            // so sky patterns stay anchored to the world.
            CustomSkyRenderer.putMatrix(uniformData, skyViewMatrix);
            uniformData.flip();
            encoder.writeToBuffer(uniformBuffer.slice(0L, 128L), uniformData);
        }
        finally {
            MemoryUtil.memFree((Buffer)uniformData);
        }
    }

    private static void writeSkyData(CommandEncoder encoder, int skyColor, float speed, float intensity, int mode,
                                     float weatherType, float weatherIntensity, float lightningFlash, float lightningSeed) {
        float red = (float)(skyColor >> 16 & 0xFF) / 255.0f;
        float green = (float)(skyColor >> 8 & 0xFF) / 255.0f;
        float blue = (float)(skyColor & 0xFF) / 255.0f;
        float alpha = (float)(skyColor >> 24 & 0xFF) / 255.0f;
        if (alpha < 0.01f) {
            alpha = 1.0f;
        }
        try (MemoryStack stack = MemoryStack.stackPush();){
            ByteBuffer data = stack.calloc(48);
            data.putFloat(0, red);
            data.putFloat(4, green);
            data.putFloat(8, blue);
            data.putFloat(12, alpha);
            data.putFloat(16, (float)(System.currentTimeMillis() & 0x3FFFFFL) / 1000.0f);
            data.putFloat(20, Math.clamp((long)mode, 0, 10));
            data.putFloat(24, Math.clamp(intensity, 0.0f, 2.5f));
            data.putFloat(28, Math.max(0.01f, speed));
            // WeatherData: x = weather type (0 none, 1 rain, 2 thunder, 3 snow),
            // y = precipitation intensity, z = lightning flash, w = lightning seed.
            data.putFloat(32, Math.clamp(weatherType, 0.0f, 3.0f));
            data.putFloat(36, Math.clamp(weatherIntensity, 0.0f, 1.0f));
            data.putFloat(40, Math.clamp(lightningFlash, 0.0f, 1.0f));
            data.putFloat(44, lightningSeed);
            data.position(0);
            encoder.writeToBuffer(skyDataBuffer.slice(0L, 48L), data);
        }
    }

    private static void uploadSkyQuad() {
        ByteBuffer vertexData = MemoryUtil.memAlloc((int)72);
        try {
            float z = SKY_PLANE_Z;
            float s = SKY_PLANE_HALF;
            // One camera-facing plane instead of six overlapping cube faces.
            // With depth testing disabled the old cube let every face overwrite
            // the previous one, which produced giant flat polygons and a sky
            // that could bleed over the crosshair. A single plane gives each
            // pixel exactly one direction.
            CustomSkyRenderer.quad(vertexData, -s, -s, z, -s, s, z, s, s, z, s, -s, z);
            vertexData.flip();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(vertexBuffer.slice(0L, 72L), vertexData);
        }
        finally {
            MemoryUtil.memFree((Buffer)vertexData);
        }
    }

    private static void quad(ByteBuffer buffer, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4) {
        CustomSkyRenderer.vertex(buffer, x1, y1, z1);
        CustomSkyRenderer.vertex(buffer, x2, y2, z2);
        CustomSkyRenderer.vertex(buffer, x3, y3, z3);
        CustomSkyRenderer.vertex(buffer, x1, y1, z1);
        CustomSkyRenderer.vertex(buffer, x3, y3, z3);
        CustomSkyRenderer.vertex(buffer, x4, y4, z4);
    }

    private static void vertex(ByteBuffer buffer, float x, float y, float z) {
        buffer.putFloat(x).putFloat(y).putFloat(z);
    }

    private static void putMatrix(ByteBuffer buffer, Matrix4f matrix) {
        buffer.putFloat(matrix.m00()).putFloat(matrix.m01()).putFloat(matrix.m02()).putFloat(matrix.m03());
        buffer.putFloat(matrix.m10()).putFloat(matrix.m11()).putFloat(matrix.m12()).putFloat(matrix.m13());
        buffer.putFloat(matrix.m20()).putFloat(matrix.m21()).putFloat(matrix.m22()).putFloat(matrix.m23());
        buffer.putFloat(matrix.m30()).putFloat(matrix.m31()).putFloat(matrix.m32()).putFloat(matrix.m33());
    }

    private static void closeBuffers() {
        CustomSkyRenderer.closeUniformBuffer();
        CustomSkyRenderer.closeSkyDataBuffer();
        CustomSkyRenderer.closeVertexBuffer();
    }

    private static void closeUniformBuffer() {
        if (uniformBuffer != null) {
            uniformBuffer.close();
            uniformBuffer = null;
        }
    }

    private static void closeSkyDataBuffer() {
        if (skyDataBuffer != null) {
            skyDataBuffer.close();
            skyDataBuffer = null;
        }
    }

    private static void closeVertexBuffer() {
        if (vertexBuffer != null) {
            vertexBuffer.close();
            vertexBuffer = null;
        }
    }
}

