package daamky.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Plain textured-quad pipeline (same structure as Gfx.MSDF, own shader core/tex).
 * Used for the 3D character preview: quads are projected on the CPU, so no depth,
 * no entity renderer and no custom GL state are involved (safe on MobileGLues).
 */
public final class TexGfx {
    public static final RenderPipeline TEX = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("daamky", "pipeline/tex"))
            .withVertexShader(Identifier.fromNamespaceAndPath("daamky", "core/tex"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("daamky", "core/tex"))
            .withVertexFormat(Gfx.FORMAT, VertexFormat.Mode.QUADS)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build();

    private TexGfx() {}
}
