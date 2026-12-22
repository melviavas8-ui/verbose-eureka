package ru.morevisuals.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.resources.Identifier;

public final class ModRenderPipelines {
   private static RenderPipeline c_recovered1;
   public static final VertexFormat b = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("UV0", VertexFormatElement.UV0)
      .add("Color", VertexFormatElement.COLOR)
      .add("UV1", VertexFormatElement.UV1)
      .add("UV2", VertexFormatElement.UV2)
      .add("Normal", VertexFormatElement.NORMAL)
      .padding(1)
      .build();
   public static final RenderPipeline z = RenderPipeline.builder()
      .withLocation(a("pipeline/fx_motion_blur"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("fx/motion_blur"))
      .withSampler("InSampler")
      .withSampler("DepthSampler")
      .withSampler("PrevSampler")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   public static final RenderPipeline j = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_text"))
      .withVertexShader(a("core/ui_text_sdf"))
      .withFragmentShader(a("core/ui_text_sdf"))
      .withSampler("Sampler0")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, Mode.QUADS)
      .build();
   public static final RenderPipeline o = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_space_nebula"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("core/ui_space_nebula"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   public static final RenderPipeline y = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_glass"))
      .withVertexShader(a("core/ui_glass"))
      .withFragmentShader(a("core/ui_glass"))
      .withSampler("Sampler0")
      .withSampler("Sampler1")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(b, Mode.QUADS)
      .build();
   public static final RenderPipeline k = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_aurora"))
      .withVertexShader(a("core/ui_aurora"))
      .withFragmentShader(a("core/ui_aurora"))
      .withSampler("Sampler0")
      .withSampler("Sampler1")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(b, Mode.QUADS)
      .build();
   public static final RenderPipeline s = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_space_stars"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("core/ui_space_stars"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   public static final RenderPipeline t = RenderPipeline.builder()
      .withLocation(a("pipeline/fx_weather"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("fx/weather"))
      .withSampler("InSampler")
      .withSampler("DepthSampler")
      .withSampler("TrailSampler")
      .withSampler("SurfaceSampler")
      .withSampler("BlurSampler")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("WeatherParams", UniformType.UNIFORM_BUFFER)
      .withUniform("WeatherMore", UniformType.UNIFORM_BUFFER)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   public static final VertexFormat c_recovered2 = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("UV0", VertexFormatElement.UV0)
      .add("Color", VertexFormatElement.COLOR)
      .add("UV1", VertexFormatElement.UV1)
      .add("UV2", VertexFormatElement.UV2)
      .build();
   public static final RenderPipeline i = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_text_fx"))
      .withVertexShader(a("core/ui_text_fx"))
      .withFragmentShader(a("core/ui_text_fx"))
      .withSampler("Sampler0")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(c_recovered2, Mode.QUADS)
      .build();
   public static final RenderPipeline r = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_space"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("core/ui_space"))
      .withSampler("Sampler0")
      .withSampler("Sampler1")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   private static boolean al;
   public static final RenderPipeline u = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_character"))
      .withVertexShader(a("core/ui_character"))
      .withFragmentShader(a("core/ui_character"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withSampler("Sampler0")
      .withSampler("Sampler1")
      .withSampler("Sampler2")
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, Mode.QUADS)
      .build();
   public static final RenderPipeline w = a("fx_kawase_down", "fx/kawase_down");
   public static final RenderPipeline e = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_mercury"))
      .withVertexShader(a("core/ui_mercury"))
      .withFragmentShader(a("core/ui_mercury"))
      .withSampler("Sampler0")
      .withSampler("Sampler1")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   public static final RenderPipeline g = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_halo_blur"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("core/ui_halo_blur"))
      .withSampler("InSampler")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   public static final RenderPipeline d = a("fx_kawase_up", "fx/kawase_up");
   public static final RenderPipeline h = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_image"))
      .withVertexShader(a("core/ui_image"))
      .withFragmentShader(a("core/ui_image"))
      .withSampler("Sampler0")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(c_recovered2, Mode.QUADS)
      .build();
   public static final RenderPipeline p = RenderPipeline.builder()
      .withLocation(a("pipeline/fx_fog"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("fx/fog"))
      .withSampler("InSampler")
      .withSampler("DepthSampler")
      .withSampler("RevealSampler")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   public static final RenderPipeline a = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_character_stage"))
      .withVertexShader(a("core/ui_character"))
      .withFragmentShader(a("core/ui_character"))
      .withShaderDefine("MV_STAGE")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withSampler("Sampler0")
      .withSampler("Sampler1")
      .withSampler("Sampler2")
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, Mode.QUADS)
      .build();
   public static final RenderPipeline m = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_panorama"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("core/ui_panorama"))
      .withSampler("Sampler0")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   public static final RenderPipeline v = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_shape"))
      .withVertexShader(a("core/ui_shape"))
      .withFragmentShader(a("core/ui_shape"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(c_recovered2, Mode.QUADS)
      .build();
   public static final RenderPipeline aa = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_halo"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("core/ui_halo"))
      .withSampler("InSampler")
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withBlend(new BlendFunction(SourceFactor.ONE_MINUS_DST_ALPHA, DestFactor.ONE))
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();
   public static final RenderPipeline f = RenderPipeline.builder()
      .withLocation(a("pipeline/ui_ring"))
      .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
      .withFragmentShader(a("core/ui_ring"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
      .build();

   private ModRenderPipelines() {
   }

   public static Identifier a(String text) {
      return Identifier.fromNamespaceAndPath("morevisuals", text);
   }

   public static boolean a(RenderPipeline renderPipeline) {
      if (renderPipeline == c_recovered1) {
         return al;
      }

      c_recovered1 = renderPipeline;
      al = "morevisuals".equals(renderPipeline.getLocation().getNamespace());
      return al;
   }

   private static RenderPipeline a(String text2, String text3) {
      return RenderPipeline.builder()
         .withLocation(a("pipeline/" + text2))
         .withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
         .withFragmentShader(a(text3))
         .withSampler("InSampler")
         .withDepthWrite(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withCull(false)
         .withVertexFormat(DefaultVertexFormat.EMPTY, Mode.TRIANGLES)
         .build();
   }
}
