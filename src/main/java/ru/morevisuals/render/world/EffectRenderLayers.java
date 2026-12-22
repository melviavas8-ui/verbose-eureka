package ru.morevisuals.render.world;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Vector3f;
import ru.morevisuals.render.ModRenderPipelines;

public final class EffectRenderLayers {
   public static final int eh = 0;
   public static final int ad = 1;
   public static final int tc = 2;
   public static final int mv = 3;
   public static final int fh = 4;
   public static final int yc = 5;
   public static final int uk = 6;
   public static final int mq = 7;
   public static final int wd = 8;
   public static final int fw = 9;
   public static final int nz = 10;
   public static final int dv = 11;
   public static final int xq = 18;
   public static final int an = 27;
   public static final int p = 17;
   public static final int rs = 13;
   public static final int sz = 14;
   public static final RenderPipeline b = a("world_fx_glow", new BlendFunction(SourceFactor.ONE, DestFactor.ONE));
   public static final int xy = 16;
   public static final int cu = 22;
   public static final int yx = 28;
   public static final int hb = 23;
   public static final int ks = 26;
   public static final int bo = 21;
   public static final int t = 25;
   public static final RenderPipeline q = a("world_fx_metal", BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA);
   public static final int rj = 20;
   public static final RenderType a = RenderType.create("morevisuals_fx_glow", RenderSetup.builder(EffectRenderLayers.b).createRenderSetup());
   public static final int n = 24;
   public static final int tx = 31;
   public static final RenderType c = RenderType.create("morevisuals_fx_metal", RenderSetup.builder(EffectRenderLayers.q).sortOnUpload().createRenderSetup());
   public static final int fa = 15;
   public static final int bz = 19;
   public static final int vq = 12;
   public static final int gt = 29;
   public static final int gj = 30;

   public static void b(
      Pose entry,
      VertexConsumer vertexConsumer,
      float amount,
      float amount2,
      float amount3,
      float amount4,
      float amount5,
      int value,
      int value2,
      float amount6,
      float amount7,
      float amount8,
      float amount9
   ) {
      float amount10 = (float)Math.sqrt(amount * amount + amount3 * amount3);
      float amount11 = amount10 < 1.0E-4F ? amount4 : -amount3 / amount10 * amount4;
      float amount12 = amount10 < 1.0E-4F ? 0.0F : amount / amount10 * amount4;
      int value3 = f(value2, amount6);
      int value4 = f(amount7);
      int value5 = f(amount8);
      int value6 = f(amount9);
      a(vertexConsumer, entry, amount - amount11, amount2, amount3 - amount12, -1.0F, -1.0F, value, value3, value4, value5, value6);
      a(vertexConsumer, entry, amount + amount11, amount2, amount3 + amount12, 1.0F, -1.0F, value, value3, value4, value5, value6);
      a(vertexConsumer, entry, amount + amount11, amount2 + amount5, amount3 + amount12, 1.0F, 1.0F, value, value3, value4, value5, value6);
      a(vertexConsumer, entry, amount - amount11, amount2 + amount5, amount3 - amount12, -1.0F, 1.0F, value, value3, value4, value5, value6);
   }

   static void a(
      VertexConsumer vertexConsumer2, Pose entry2, float amount13, float amount14, float amount15, float amount16, float amount17, int value7, int value8, int value9, int value10, int value11
   ) {
      vertexConsumer2.addVertex(entry2, amount13, amount14, amount15).setUv(amount16, amount17).setColor(value7).setUv1(value8, value9).setUv2(value10, value11);
   }

   public static int c(int value12, float amount18) {
      return Math.round(Math.max(0.0F, Math.min(1.0F, amount18)) * 255.0F) << 24 | value12 & 16777215;
   }

   public static void a(
      Pose entry3,
      VertexConsumer vertexConsumer3,
      float amount19,
      float amount20,
      float amount21,
      float amount22,
      float amount23,
      float amount24,
      float amount25,
      float amount26,
      float amount27,
      float amount28,
      int value13,
      float amount29,
      float amount30,
      float amount31
   ) {
      Vector3f vector3f = new Vector3f(amount22 - amount19, amount23 - amount20, amount24 - amount21);
      if (!(vector3f.lengthSquared() < 1.0E-8F)) {
         vector3f.normalize();
         Vector3f vector3f2 = new Vector3f(-(amount19 + amount22) / 2.0F, -(amount20 + amount23) / 2.0F, -(amount21 + amount24) / 2.0F);
         Vector3f vector3f3 = new Vector3f(vector3f).cross(vector3f2);
         if (vector3f3.lengthSquared() < 1.0E-8F) {
            vector3f3.set(0.0F, 1.0F, 0.0F);
         }

         vector3f3.normalize();
         int value14 = f(6, amount31);
         int value15 = c(value13, amount29);
         int value16 = c(value13, amount30);
         float amount32 = vector3f3.x * amount25 / 2.0F;
         float amount33 = vector3f3.y * amount25 / 2.0F;
         float amount34 = vector3f3.z * amount25 / 2.0F;
         float amount35 = vector3f3.x * amount26 / 2.0F;
         float amount36 = vector3f3.y * amount26 / 2.0F;
         float amount37 = vector3f3.z * amount26 / 2.0F;
         a(vertexConsumer3, entry3, amount19 - amount32, amount20 - amount33, amount21 - amount34, amount27, -1.0F, value15, value14, 0, 0, 0);
         a(vertexConsumer3, entry3, amount22 - amount35, amount23 - amount36, amount24 - amount37, amount28, -1.0F, value16, value14, 0, 0, 0);
         a(vertexConsumer3, entry3, amount22 + amount35, amount23 + amount36, amount24 + amount37, amount28, 1.0F, value16, value14, 0, 0, 0);
         a(vertexConsumer3, entry3, amount19 + amount32, amount20 + amount33, amount21 + amount34, amount27, 1.0F, value15, value14, 0, 0, 0);
      }
   }

   public static void a(Pose entry4, VertexConsumer vertexConsumer4, float amount38, float amount39, int value17, int value18, float amount40) {
      int value19 = f(value18, amount40);
      a(vertexConsumer4, entry4, -amount38, 0.0F, 0.0F, -1.0F, 0.0F, value17, value19, 0, 0, 0);
      a(vertexConsumer4, entry4, amount38, 0.0F, 0.0F, 1.0F, 0.0F, value17, value19, 0, 0, 0);
      a(vertexConsumer4, entry4, amount38, amount39, 0.0F, 1.0F, 1.0F, value17, value19, 0, 0, 0);
      a(vertexConsumer4, entry4, -amount38, amount39, 0.0F, -1.0F, 1.0F, value17, value19, 0, 0, 0);
   }

   static int f(int value20, float amount41) {
      float amount42 = amount41 - (float)Math.floor(amount41);
      return value20 & 31 | Math.round(amount42 * 1023.0F) << 5;
   }

   public static void a(Pose entry5, VertexConsumer vertexConsumer5, float amount43, float amount44, float amount45, float amount46, float amount47, float amount48, float amount49, int value21) {
      float amount50 = amount46 * (1.0F + Math.max(0.0F, amount48)) + amount47 * 2.2F;
      int value22 = f(5, amount49);
      int value23 = f(amount46 / amount50);
      int value24 = f(amount47 / amount50);
      int value25 = f(amount48);
      a(vertexConsumer5, entry5, amount43 - amount50, amount44, amount45 - amount50, -1.0F, -1.0F, value21, value22, value23, value24, value25);
      a(vertexConsumer5, entry5, amount43 + amount50, amount44, amount45 - amount50, 1.0F, -1.0F, value21, value22, value23, value24, value25);
      a(vertexConsumer5, entry5, amount43 + amount50, amount44, amount45 + amount50, 1.0F, 1.0F, value21, value22, value23, value24, value25);
      a(vertexConsumer5, entry5, amount43 - amount50, amount44, amount45 + amount50, -1.0F, 1.0F, value21, value22, value23, value24, value25);
   }

   private static RenderPipeline a(String text, BlendFunction blendFunction) {
      return RenderPipeline.builder()
         .withLocation(ModRenderPipelines.a("pipeline/" + text))
         .withVertexShader(ModRenderPipelines.a("core/world_fx"))
         .withFragmentShader(ModRenderPipelines.a("core/world_fx"))
         .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
         .withUniform("Projection", UniformType.UNIFORM_BUFFER)
         .withBlend(blendFunction)
         .withDepthWrite(false)
         .withCull(false)
         .withVertexFormat(ModRenderPipelines.c_recovered2, Mode.QUADS)
         .build();
   }

   public static void a(
      Pose entry6,
      VertexConsumer vertexConsumer6,
      float amount51,
      float amount52,
      float amount53,
      float amount54,
      float amount55,
      float amount56,
      float amount57,
      float amount58,
      float amount59,
      float amount60,
      float amount61,
      float amount62,
      float amount63,
      float amount64,
      int value26,
      float amount65,
      float amount66,
      float amount67,
      int value27
   ) {
      int value28 = f(value27, amount67);
      int value29 = c(value26, amount65);
      int value30 = c(value26, amount66);
      a(vertexConsumer6, entry6, amount51 - amount54, amount52 - amount55, amount53 - amount56, amount63, -1.0F, value29, value28, 0, 0, 0);
      a(vertexConsumer6, entry6, amount57 - amount60, amount58 - amount61, amount59 - amount62, amount64, -1.0F, value30, value28, 0, 0, 0);
      a(vertexConsumer6, entry6, amount57 + amount60, amount58 + amount61, amount59 + amount62, amount64, 1.0F, value30, value28, 0, 0, 0);
      a(vertexConsumer6, entry6, amount51 + amount54, amount52 + amount55, amount53 + amount56, amount63, 1.0F, value29, value28, 0, 0, 0);
   }

   static int f(float amount68) {
      return Math.round(Math.max(0.0F, Math.min(1.0F, amount68)) * 32767.0F);
   }

   private EffectRenderLayers() {
   }

   public static boolean i(int value31) {
      return switch (value31) {
         case 4, 5, 6, 12, 13, 14, 18, 19, 21, 24, 26, 27, 28, 29 -> true;
         default -> false;
      };
   }

   public static void a(
      Pose entry7,
      VertexConsumer vertexConsumer7,
      float amount69,
      float amount70,
      float amount71,
      Vector3f vector3f4,
      Vector3f vector3f5,
      float amount72,
      int value32,
      int value33,
      float amount73,
      float amount74,
      float amount75,
      float amount76
   ) {
      int value34 = f(value33, amount73);
      int value35 = f(amount74);
      int value36 = f(amount75);
      int value37 = f(amount76);
      float amount77 = vector3f4.x * amount72;
      float amount78 = vector3f4.y * amount72;
      float amount79 = vector3f4.z * amount72;
      float amount80 = vector3f5.x * amount72;
      float amount81 = vector3f5.y * amount72;
      float amount82 = vector3f5.z * amount72;
      a(vertexConsumer7, entry7, amount69 - amount77 - amount80, amount70 - amount78 - amount81, amount71 - amount79 - amount82, -1.0F, -1.0F, value32, value34, value35, value36, value37);
      a(vertexConsumer7, entry7, amount69 + amount77 - amount80, amount70 + amount78 - amount81, amount71 + amount79 - amount82, 1.0F, -1.0F, value32, value34, value35, value36, value37);
      a(vertexConsumer7, entry7, amount69 + amount77 + amount80, amount70 + amount78 + amount81, amount71 + amount79 + amount82, 1.0F, 1.0F, value32, value34, value35, value36, value37);
      a(vertexConsumer7, entry7, amount69 - amount77 + amount80, amount70 - amount78 + amount81, amount71 - amount79 + amount82, -1.0F, 1.0F, value32, value34, value35, value36, value37);
   }

   public static void a(
      Pose entry8,
      VertexConsumer vertexConsumer8,
      float amount83,
      float amount84,
      float amount85,
      float amount86,
      float amount87,
      float amount88,
      float amount89,
      float amount90,
      float amount91,
      int value38,
      int value39,
      float amount92,
      float amount93,
      float amount94,
      float amount95
   ) {
      int value40 = f(value39, amount92);
      int value41 = f(amount93);
      int value42 = f(amount94);
      int value43 = f(amount95);
      a(vertexConsumer8, entry8, amount83, amount84, amount85, -1.0F, -1.0F, value38, value40, value41, value42, value43);
      a(vertexConsumer8, entry8, amount83 + amount86, amount84 + amount87, amount85 + amount88, 1.0F, -1.0F, value38, value40, value41, value42, value43);
      a(vertexConsumer8, entry8, amount83 + amount86 + amount89, amount84 + amount87 + amount90, amount85 + amount88 + amount91, 1.0F, 1.0F, value38, value40, value41, value42, value43);
      a(vertexConsumer8, entry8, amount83 + amount89, amount84 + amount90, amount85 + amount91, -1.0F, 1.0F, value38, value40, value41, value42, value43);
   }

   public static void a(
      Pose entry9, VertexConsumer vertexConsumer9, float amount96, float amount97, float amount98, Vector3f vector3f6, float amount99, float amount100, int value44, float amount101, int value45
   ) {
      Vector3f vector3f7 = new Vector3f(-amount96, -amount97, -amount98);
      if (!(vector3f7.lengthSquared() < 1.0E-6F)) {
         Vector3f vector3f8 = new Vector3f(vector3f6).cross(vector3f7.normalize());
         if (!(vector3f8.lengthSquared() < 1.0E-6F)) {
            vector3f8.normalize().mul(amount100);
            float amount102 = vector3f6.x * amount99;
            float amount103 = vector3f6.y * amount99;
            float amount104 = vector3f6.z * amount99;
            int value46 = f(value45, amount101);
            a(vertexConsumer9, entry9, amount96 - amount102 - vector3f8.x, amount97 - amount103 - vector3f8.y, amount98 - amount104 - vector3f8.z, -1.0F, -1.0F, value44, value46, 0, 0, 0);
            a(vertexConsumer9, entry9, amount96 + amount102 - vector3f8.x, amount97 + amount103 - vector3f8.y, amount98 + amount104 - vector3f8.z, 1.0F, -1.0F, value44, value46, 0, 0, 0);
            a(vertexConsumer9, entry9, amount96 + amount102 + vector3f8.x, amount97 + amount103 + vector3f8.y, amount98 + amount104 + vector3f8.z, 1.0F, 1.0F, value44, value46, 0, 0, 0);
            a(vertexConsumer9, entry9, amount96 - amount102 + vector3f8.x, amount97 - amount103 + vector3f8.y, amount98 - amount104 + vector3f8.z, -1.0F, 1.0F, value44, value46, 0, 0, 0);
         }
      }
   }

   public static void a(Pose entry10, VertexConsumer vertexConsumer10, float amount105, float amount106, float amount107, Vector3f vector3f9, float amount108, float amount109, int value47, float amount110) {
      a(entry10, vertexConsumer10, amount105, amount106, amount107, vector3f9, amount108, amount109, value47, amount110, 1);
   }

   public static void a(Pose entry11, VertexConsumer vertexConsumer11, float amount111, float amount112, float amount113, float amount114, float amount115, int value48, float amount116) {
      int value49 = f(7, amount116);

      for (int index = 0; index < 2; index++) {
         float amount117 = index == 0 ? amount115 : 0.0F;
         float amount118 = index == 0 ? 0.0F : amount115;
         a(vertexConsumer11, entry11, amount111 - amount117, amount112, amount113 - amount118, -1.0F, 0.0F, value48, value49, 0, 0, 0);
         a(vertexConsumer11, entry11, amount111 + amount117, amount112, amount113 + amount118, 1.0F, 0.0F, value48, value49, 0, 0, 0);
         a(vertexConsumer11, entry11, amount111 + amount117, amount112 + amount114, amount113 + amount118, 1.0F, 1.0F, value48, value49, 0, 0, 0);
         a(vertexConsumer11, entry11, amount111 - amount117, amount112 + amount114, amount113 - amount118, -1.0F, 1.0F, value48, value49, 0, 0, 0);
      }
   }

   public static void a(
      Pose entry12,
      VertexConsumer vertexConsumer12,
      float amount119,
      float amount120,
      float amount121,
      float amount122,
      float amount123,
      int value50,
      int value51,
      float amount124,
      float amount125,
      float amount126,
      float amount127
   ) {
      int value52 = f(value51, amount124);
      int value53 = f(amount125);
      int value54 = f(amount126);
      int value55 = f(amount127);
      float amount128 = (float)Math.cos(amount123) * amount122;
      float amount129 = (float)Math.sin(amount123) * amount122;
      a(vertexConsumer12, entry12, amount119 - amount128 + amount129, amount120, amount121 - amount129 - amount128, -1.0F, -1.0F, value50, value52, value53, value54, value55);
      a(vertexConsumer12, entry12, amount119 + amount128 + amount129, amount120, amount121 + amount129 - amount128, 1.0F, -1.0F, value50, value52, value53, value54, value55);
      a(vertexConsumer12, entry12, amount119 + amount128 - amount129, amount120, amount121 + amount129 + amount128, 1.0F, 1.0F, value50, value52, value53, value54, value55);
      a(vertexConsumer12, entry12, amount119 - amount128 - amount129, amount120, amount121 - amount129 + amount128, -1.0F, 1.0F, value50, value52, value53, value54, value55);
   }
}
