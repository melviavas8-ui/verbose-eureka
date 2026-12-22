package ru.morevisuals.render.model;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.Arrays;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.render.ModRenderPipelines;

public final class WorldModelRenderer {
   public static final int sn = 0;
   public static final int yd = 1;
   public static final int lw = 2;
   public static final int nd_recovered1 = 3;
   public static final int se = 4;
   public static final int zd = 5;
   private int ym;
   private final int ly;
   public static final float nd_recovered2 = 32.0F;
   private final Vector3f e;
   public static final int xc = 13;
   private int ni;
   private int[] q;
   public static final VertexFormat a_recovered1 = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("Color", VertexFormatElement.COLOR)
      .add("Normal", VertexFormatElement.NORMAL)
      .padding(1)
      .add("UV1", VertexFormatElement.UV1)
      .build();
   public static final int yv = 11;
   public static final int od = 10;
   private int b_recovered1;
   public static final int xb = 8;
   public static final int tj = 12;
   private int bs = 0;
   private int oo = -1;
   public static final RenderPipeline n = RenderPipeline.builder()
      .withLocation(ModRenderPipelines.a("pipeline/world_model"))
      .withVertexShader(ModRenderPipelines.a("core/world_model"))
      .withFragmentShader(ModRenderPipelines.a("core/world_model"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withCull(false)
      .withVertexFormat(WorldModelRenderer.a_recovered1, DrawMode.QUADS)
      .build();
   public static final RenderLayer b_recovered2 = RenderLayer.of("morevisuals_model", RenderSetup.builder(n).build());
   public static final int y = 7;
   private final MatrixStack a_recovered2;
   private final @Nullable VertexConsumer a_recovered3;
   private final Vector3f d;
   public static final int nl = 6;
   private float[] bj;
   public static final int sc = 9;

   public WorldModelRenderer(MatrixStack matrices, VertexConsumer vertexConsumer, float amount) {
      this.ym = 255;
      this.bj = new float[0];
      this.q = new int[0];
      this.e = new Vector3f();
      this.d = new Vector3f();
      this.a_recovered2 = matrices;
      this.a_recovered3 = vertexConsumer;
      this.ly = Math.round(Math.max(0.0F, Math.min(1.0F, amount)) * 32767.0F);
   }

   private WorldModelRenderer(MatrixStack matrices2, float amount2) {
      this.ym = 255;
      this.bj = new float[0];
      this.q = new int[0];
      this.e = new Vector3f();
      this.d = new Vector3f();
      this.a_recovered2 = matrices2;
      this.a_recovered3 = null;
      this.ly = Math.round(Math.max(0.0F, Math.min(1.0F, amount2)) * 32767.0F);
   }

   public static WorldModelRenderer a(MatrixStack matrices3, float amount3) {
      return new WorldModelRenderer(matrices3, amount3);
   }

   public boolean e() {
      return this.ni == 0;
   }

   public float @Nullable [] a_method285() {
      if (this.ni == 0) {
         return null;
      }

      float[] values = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

      for (int index = 0; index < this.ni; index++) {
         int value = index * 6;

         for (int index2 = 0; index2 < 3; index2++) {
            float amount4 = this.bj[value + index2];
            if (amount4 < values[index2]) {
               values[index2] = amount4;
            }

            if (amount4 > values[index2 + 3]) {
               values[index2 + 3] = amount4;
            }
         }
      }

      return values;
   }

   public void a(VertexConsumer vertexConsumer2) {
      for (int index3 = 0; index3 < this.ni; index3++) {
         int value2 = index3 * 6;
         int value3 = index3 * 2;
         int value4 = this.q[value3 + 1];
         vertexConsumer2.vertex(this.bj[value2], this.bj[value2 + 1], this.bj[value2 + 2])
            .color(this.q[value3])
            .normal(this.bj[value2 + 3], this.bj[value2 + 4], this.bj[value2 + 5])
            .overlay(value4 & 65535, value4 >>> 16);
      }
   }

   public WorldModelRenderer a(float amount5) {
      this.ym = Math.round(Math.max(0.0F, Math.min(1.0F, amount5)) * 255.0F);
      return this;
   }

   public static float a(ClientWorld world2, Vec3d vec3d) {
      int lightmapCoordinates = WorldRenderer.getLightmapCoordinates(world2, BlockPos.ofFloored(vec3d));
      int value5 = Math.max(0, LightmapTextureManager.getSkyLightCoordinates(lightmapCoordinates) - world2.getAmbientDarkness());
      return Math.max(LightmapTextureManager.getBlockLightCoordinates(lightmapCoordinates), value5) / 15.0F;
   }

   public MatrixStack a_method286() {
      return this.a_recovered2;
   }

   public WorldModelRenderer a(int value6, int value7) {
      this.bs = value6;
      this.oo = 0xFF000000 | value7;
      this.ym = 255;
      return this;
   }

   public WorldModelRenderer b(float amount6) {
      float amount7 = amount6 / 32.0F;
      amount7 -= (float)Math.floor(amount7);
      this.b_recovered1 = Math.round(amount7 * 2048.0F) & 2047;
      return this;
   }

   private void b(float amount8, float amount9, float amount10, float amount11, float amount12, float amount13) {
      this.b(amount8, amount9, amount10, amount11, amount12, amount13, this.oo);
   }

   private void b(float amount14, float amount15, float amount16, float amount17, float amount18, float amount19, int value8) {
      Entry entry = this.a_recovered2.peek();
      value8 = value8 & 16777215 | this.ym << 24;
      if (this.a_recovered3 != null) {
         this.a_recovered3.vertex(entry, amount14, amount15, amount16).color(value8).normal(entry, amount17, amount18, amount19).overlay(this.bs | this.b_recovered1 << 4, this.ly);
      } else {
         if ((this.ni + 1) * 6 > this.bj.length) {
            int value9 = Math.max(1024, this.bj.length / 6 * 2);
            this.bj = Arrays.copyOf(this.bj, value9 * 6);
            this.q = Arrays.copyOf(this.q, value9 * 2);
         }

         entry.getPositionMatrix().transformPosition(amount14, amount15, amount16, this.e);
         entry.getNormalMatrix().transform(amount17, amount18, amount19, this.d);
         if (this.d.lengthSquared() > 1.0E-12F) {
            this.d.normalize();
         }

         int value10 = this.ni * 6;
         int value11 = this.ni * 2;
         this.bj[value10] = this.e.x;
         this.bj[value10 + 1] = this.e.y;
         this.bj[value10 + 2] = this.e.z;
         this.bj[value10 + 3] = this.d.x;
         this.bj[value10 + 4] = this.d.y;
         this.bj[value10 + 5] = this.d.z;
         this.q[value11] = value8;
         this.q[value11 + 1] = (this.bs | this.b_recovered1 << 4) & 65535 | this.ly << 16;
         this.ni++;
      }
   }

   public void a(
      float amount20, float amount21, float amount22, float amount23, float amount24, float amount25, float amount26, float amount27, float amount28, float amount29, float amount30, float amount31
   ) {
      Vector3f vector3f = new Vector3f(amount23 - amount20, amount24 - amount21, amount25 - amount22).cross(new Vector3f(amount29 - amount20, amount30 - amount21, amount31 - amount22));
      if (vector3f.lengthSquared() < 1.0E-12F) {
         vector3f.set(0.0F, 1.0F, 0.0F);
      }

      vector3f.normalize();
      this.b(amount20, amount21, amount22, vector3f.x, vector3f.y, vector3f.z);
      this.b(amount23, amount24, amount25, vector3f.x, vector3f.y, vector3f.z);
      this.b(amount26, amount27, amount28, vector3f.x, vector3f.y, vector3f.z);
      this.b(amount29, amount30, amount31, vector3f.x, vector3f.y, vector3f.z);
   }

   public void a(float amount32, float amount33, float amount34, float amount35, float amount36, float amount37) {
      this.a(amount32, amount36, amount34, amount32, amount36, amount37, amount35, amount36, amount37, amount35, amount36, amount34);
      this.a(amount32, amount33, amount34, amount35, amount33, amount34, amount35, amount33, amount37, amount32, amount33, amount37);
      this.a(amount32, amount33, amount34, amount32, amount36, amount34, amount35, amount36, amount34, amount35, amount33, amount34);
      this.a(amount32, amount33, amount37, amount35, amount33, amount37, amount35, amount36, amount37, amount32, amount36, amount37);
      this.a(amount32, amount33, amount34, amount32, amount33, amount37, amount32, amount36, amount37, amount32, amount36, amount34);
      this.a(amount35, amount33, amount34, amount35, amount36, amount34, amount35, amount36, amount37, amount35, amount33, amount37);
   }

   public void a(float amount38, float amount39, float amount40, float amount41, int value12, boolean enabled, boolean enabled2) {
      float amount42 = (amount40 - amount41) / Math.max(1.0E-4F, amount39 - amount38);

      for (int index4 = 0; index4 < value12; index4++) {
         double amount43 = 6.283185307179585 * index4 / value12;
         double amount44 = 6.283185307179585 * (index4 + 1) / value12;
         float amount45 = (float)Math.cos(amount43);
         float amount46 = (float)Math.sin(amount43);
         float amount47 = (float)Math.cos(amount44);
         float amount48 = (float)Math.sin(amount44);
         float amount49 = amount42;
         float amount50 = 1.0F / (float)Math.sqrt(1.0F + amount49 * amount49);
         this.b(amount45 * amount40, amount38, amount46 * amount40, amount45 * amount50, amount49 * amount50, amount46 * amount50);
         this.b(amount45 * amount41, amount39, amount46 * amount41, amount45 * amount50, amount49 * amount50, amount46 * amount50);
         this.b(amount47 * amount41, amount39, amount48 * amount41, amount47 * amount50, amount49 * amount50, amount48 * amount50);
         this.b(amount47 * amount40, amount38, amount48 * amount40, amount47 * amount50, amount49 * amount50, amount48 * amount50);
         if (enabled2 && amount41 > 0.0F) {
            this.b(0.0F, amount39, 0.0F, 0.0F, 1.0F, 0.0F);
            this.b(0.0F, amount39, 0.0F, 0.0F, 1.0F, 0.0F);
            this.b(amount47 * amount41, amount39, amount48 * amount41, 0.0F, 1.0F, 0.0F);
            this.b(amount45 * amount41, amount39, amount46 * amount41, 0.0F, 1.0F, 0.0F);
         }

         if (enabled && amount40 > 0.0F) {
            this.b(0.0F, amount38, 0.0F, 0.0F, -1.0F, 0.0F);
            this.b(amount45 * amount40, amount38, amount46 * amount40, 0.0F, -1.0F, 0.0F);
            this.b(amount47 * amount40, amount38, amount48 * amount40, 0.0F, -1.0F, 0.0F);
            this.b(0.0F, amount38, 0.0F, 0.0F, -1.0F, 0.0F);
         }
      }
   }

   public void a(float amount51, float amount52, float amount53, float amount54, float amount55, int value13, int value14) {
      for (int index5 = 0; index5 < value13; index5++) {
         double amount56 = 3.1415926535897936 * index5 / value13 - 1.5707963267948968;
         double amount57 = 3.1415926535897936 * (index5 + 1) / value13 - 1.5707963267948968;

         for (int index6 = 0; index6 < value14; index6++) {
            double amount58 = 6.283185307179585 * index6 / value14;
            double amount59 = 6.283185307179585 * (index6 + 1) / value14;
            this.a(amount51, amount52, amount53, amount54, amount55, amount56, amount58);
            this.a(amount51, amount52, amount53, amount54, amount55, amount56, amount59);
            this.a(amount51, amount52, amount53, amount54, amount55, amount57, amount59);
            this.a(amount51, amount52, amount53, amount54, amount55, amount57, amount58);
         }
      }
   }

   private void a(float amount60, float amount61, float amount62, float amount63, float amount64, double amount65, double amount66) {
      float amount67 = (float)(Math.cos(amount65) * Math.cos(amount66));
      float amount68 = (float)Math.sin(amount65);
      float amount69 = (float)(Math.cos(amount65) * Math.sin(amount66));
      Vector3f vector3f2 = new Vector3f(amount67, amount68 / Math.max(0.2F, amount64), amount69).normalize();
      this.b(amount60 + amount67 * amount63, amount61 + amount68 * amount63 * amount64, amount62 + amount69 * amount63, vector3f2.x, vector3f2.y, vector3f2.z);
   }

   public void a(float amount70, float amount71, float amount72, float amount73, int value15, int value16, double amount74, double amount75) {
      for (int index7 = 0; index7 < value15; index7++) {
         double amount76 = 1.5707963267948968 * index7 / value15;
         double amount77 = 1.5707963267948968 * (index7 + 1) / value15;

         for (int index8 = 0; index8 < value16; index8++) {
            double amount78 = amount74 + (amount75 - amount74) * index8 / value16;
            double amount79 = amount74 + (amount75 - amount74) * (index8 + 1) / value16;
            this.a(amount70, amount71, amount72, amount73, amount76, amount78);
            this.a(amount70, amount71, amount72, amount73, amount77, amount78);
            this.a(amount70, amount71, amount72, amount73, amount77, amount79);
            this.a(amount70, amount71, amount72, amount73, amount76, amount79);
         }
      }
   }

   private void a(float amount80, float amount81, float amount82, float amount83, double amount84, double amount85) {
      double amount86 = 2.0 / amount83;
      double amount87 = Math.cos(amount84);
      double amount88 = Math.sin(amount84);
      double amount89 = Math.cos(amount85);
      double amount90 = Math.sin(amount85);
      float amount91 = (float)(amount80 * Math.signum(amount89) * Math.pow(Math.abs(amount87), amount86) * Math.pow(Math.abs(amount89), amount86));
      float amount92 = (float)(amount81 * Math.pow(Math.abs(amount88), amount86));
      float amount93 = (float)(amount82 * Math.signum(amount90) * Math.pow(Math.abs(amount87), amount86) * Math.pow(Math.abs(amount90), amount86));
      float amount94 = (float)(Math.signum(amount91) * Math.pow(Math.abs(amount91 / amount80), amount83 - 1.0F) / amount80);
      float amount95 = (float)(Math.pow(Math.abs(amount92 / amount81), amount83 - 1.0F) / amount81);
      float amount96 = (float)(Math.signum(amount93) * Math.pow(Math.abs(amount93 / amount82), amount83 - 1.0F) / amount82);
      float amount97 = (float)Math.sqrt(amount94 * amount94 + amount95 * amount95 + amount96 * amount96);
      if (amount97 < 1.0E-6F) {
         amount94 = 0.0F;
         amount95 = 1.0F;
         amount96 = 0.0F;
      } else {
         amount94 /= amount97;
         amount95 /= amount97;
         amount96 /= amount97;
      }

      this.b(amount91, amount92, amount93, amount94, amount95, amount96);
   }

   public static float[] a(float amount98, float amount99, float amount100, double amount101) {
      double amount102 = 2.0 / amount100;
      double amount103 = Math.cos(amount101);
      double amount104 = Math.sin(amount101);
      return new float[]{
         (float)(amount98 * Math.signum(amount103) * Math.pow(Math.abs(amount103), amount102)), (float)(amount99 * Math.signum(amount104) * Math.pow(Math.abs(amount104), amount102))
      };
   }

   public void a(float amount105, float amount106, int value17, int value18) {
      for (int index9 = 0; index9 < value17; index9++) {
         double amount107 = 6.283185307179585 * index9 / value17;
         double amount108 = 6.283185307179585 * (index9 + 1) / value17;

         for (int index10 = 0; index10 < value18; index10++) {
            double amount109 = 6.283185307179585 * index10 / value18;
            double amount110 = 6.283185307179585 * (index10 + 1) / value18;
            this.a(amount105, amount106, amount107, amount109);
            this.a(amount105, amount106, amount108, amount109);
            this.a(amount105, amount106, amount108, amount110);
            this.a(amount105, amount106, amount107, amount110);
         }
      }
   }

   public void a(float amount111, float amount112, float amount113, float amount114, float amount115, int value19, int value20, int value21) {
      for (int index11 = 0; index11 < value19; index11++) {
         double amount116 = 3.1415926535897936 * index11 / value19 - 1.5707963267948968;
         double amount117 = 3.1415926535897936 * (index11 + 1) / value19 - 1.5707963267948968;

         for (int index12 = 0; index12 < value20; index12++) {
            double amount118 = 6.283185307179585 * index12 / value20;
            double amount119 = 6.283185307179585 * (index12 + 1) / value20;
            this.a(amount111, amount112, amount113, amount114, amount114, amount114, amount116, amount118, amount115, value21);
            this.a(amount111, amount112, amount113, amount114, amount114, amount114, amount116, amount119, amount115, value21);
            this.a(amount111, amount112, amount113, amount114, amount114, amount114, amount117, amount119, amount115, value21);
            this.a(amount111, amount112, amount113, amount114, amount114, amount114, amount117, amount118, amount115, value21);
         }
      }
   }

   public void a(float amount120, float amount121, int value22) {
      for (int index13 = 0; index13 < value22; index13++) {
         float amount122 = (float)index13 / value22;
         float amount123 = (float)(index13 + 1) / value22;
         float amount124 = amount121 * t(amount122) / 2.0F;
         float amount125 = amount121 * t(amount123) / 2.0F;
         this.a(-amount124, amount122 * amount120, 0.0F, amount124, amount122 * amount120, 0.0F, amount125, amount123 * amount120, 0.0F, -amount125, amount123 * amount120, 0.0F);
      }
   }

   public void a(float amount126, float amount127, float amount128, int value23) {
      this.a(0.0F, amount127, amount126, amount126 * 0.56000006F, value23, false, true);
      this.a(-amount128, 0.0F, 0.0F, amount126, value23, false, false);
   }

   private static float n(float amount129, float amount130) {
      return amount129 < amount130 ? (float)Math.sqrt(amount129 / amount130) : 1.0F - (amount129 - amount130) / (1.0F - amount130) * 0.92F;
   }

   public void a(float[][][] values2, int @Nullable [] values3) {
      int length2 = values2.length;
      int length3 = values2[0].length;
      float[][][] values4 = new float[length2][length3][];

      for (int index14 = 0; index14 < length2; index14++) {
         for (int index15 = 0; index15 < length3; index15++) {
            float[] values5 = values2[Math.max(0, index14 - 1)][index15];
            float[] values6 = values2[Math.min(length2 - 1, index14 + 1)][index15];
            float[] values7 = values2[index14][Math.max(0, index15 - 1)];
            float[] values8 = values2[index14][Math.min(length3 - 1, index15 + 1)];
            Vector3f vector3f3 = new Vector3f(values6[0] - values5[0], values6[1] - values5[1], values6[2] - values5[2]);
            Vector3f vector3f4 = new Vector3f(values8[0] - values7[0], values8[1] - values7[1], values8[2] - values7[2]);
            Vector3f vector3f5 = vector3f3.cross(vector3f4);
            if (vector3f5.lengthSquared() < 1.0E-14F) {
               vector3f5.set(0.0F, 0.0F, 1.0F);
            }

            vector3f5.normalize();
            values4[index14][index15] = new float[]{vector3f5.x, vector3f5.y, vector3f5.z};
         }
      }

      for (int index16 = 0; index16 + 1 < length2; index16++) {
         int value24 = values3 == null ? this.oo : values3[index16];
         int value25 = values3 == null ? this.oo : values3[index16 + 1];

         for (int index17 = 0; index17 + 1 < length3; index17++) {
            this.a(values2[index16][index17], values4[index16][index17], value24);
            this.a(values2[index16 + 1][index17], values4[index16 + 1][index17], value25);
            this.a(values2[index16 + 1][index17 + 1], values4[index16 + 1][index17 + 1], value25);
            this.a(values2[index16][index17 + 1], values4[index16][index17 + 1], value24);
         }
      }
   }

   public void a(float amount131, float amount132, int value26, float amount133, int value27, int value28, int value29, int value30, float amount134) {
      float amount135 = 0.21999998F;

      for (int index18 = 0; index18 < value26; index18++) {
         if (!((float)(index18 + 1) / value26 <= amount134)) {
            float amount136 = (float)index18 / value26;
            float amount137 = (float)(index18 + 1) / value26;
            float amount138 = amount132 * t(amount136) / 2.0F;
            float amount139 = amount132 * t(amount137) / 2.0F;
            float amount140 = amount136 * amount131;
            float amount141 = amount137 * amount131;
            float amount142 = -amount133 * amount136 * amount136;
            float amount143 = -amount133 * amount137 * amount137;
            int value31 = f(value27, value28, amount136 * amount136);
            int value32 = f(value27, value28, amount137 * amount137);
            int value33 = f(value31, value29, 0.35F);
            int value34 = f(value32, value29, 0.35F);
            int value35 = f(value31, value30, 0.45F);
            int value36 = f(value32, value30, 0.45F);
            float amount144 = 2.0F * amount133 * amount136 / Math.max(1.0E-4F, amount131);
            float amount145 = 2.0F * amount133 * amount137 / Math.max(1.0E-4F, amount131);

            for (int index19 = -1; index19 <= 1; index19 += 2) {
               float amount146 = index19 * amount135;
               float amount147 = (float)Math.sqrt(amount146 * amount146 + amount144 * amount144 + 1.0F);
               float amount148 = (float)Math.sqrt(amount146 * amount146 + amount145 * amount145 + 1.0F);
               this.b(0.0F, amount140, amount142, amount146 / amount147, amount144 / amount147, 1.0F / amount147, value33);
               this.b(index19 * amount138, amount140, amount142 - amount135 * amount138, amount146 / amount147, amount144 / amount147, 1.0F / amount147, value35);
               this.b(index19 * amount139, amount141, amount143 - amount135 * amount139, amount146 / amount148, amount145 / amount148, 1.0F / amount148, value36);
               this.b(0.0F, amount141, amount143, amount146 / amount148, amount145 / amount148, 1.0F / amount148, value34);
            }
         }
      }
   }

   public void a(float[][] values9, int value37) {
      this.a(values9, value37, 0.0, 6.283185307179585);
   }

   public void a(float amount149, float amount150, float amount151, int value38, float amount152) {
      for (int index20 = 0; index20 < value38; index20++) {
         float amount153 = (float)index20 / value38;
         float amount154 = (float)(index20 + 1) / value38;
         float amount155 = amount150 * n(amount153, amount151) / 2.0F;
         float amount156 = amount150 * n(amount154, amount151) / 2.0F;
         float amount157 = amount153 * amount149;
         float amount158 = amount154 * amount149;

         for (int index21 = -1; index21 <= 1; index21 += 2) {
            float amount159 = amount155 * amount152;
            float amount160 = amount156 * amount152;
            this.a(0.0F, amount157, 0.0F, index21 * amount155, amount157, amount159, index21 * amount156, amount158, amount160, 0.0F, amount158, 0.0F);
         }
      }
   }

   public void c(float amount161, int value39) {
      for (int index22 = 0; index22 < value39; index22++) {
         double amount162 = 6.283185307179585 * index22 / value39;
         double amount163 = 6.283185307179585 * (index22 + 1) / value39;
         this.b(0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F);
         this.b((float)Math.cos(amount162) * amount161, 0.0F, (float)Math.sin(amount162) * amount161, 0.0F, 1.0F, 0.0F);
         this.b((float)Math.cos(amount163) * amount161, 0.0F, (float)Math.sin(amount163) * amount161, 0.0F, 1.0F, 0.0F);
         this.b(0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F);
      }
   }

   private static float t(float amount164) {
      if (amount164 < 0.2F) {
         return (float)Math.sqrt(amount164 / 0.2F) * 0.9700001F;
      }

      if (amount164 < 0.75F) {
         return 1.0F - 0.12F * (amount164 - 0.2F) / 0.55F;
      }

      float amount165 = (amount164 - 0.75F) / 0.25F;
      return 0.88000005F * (float)Math.sqrt(Math.max(0.0F, 1.0F - amount165 * amount165));
   }

   public void a(float[][] values10, float[] values11, int @Nullable [] values12, int value40, boolean enabled3) {
      int length4 = values10.length;
      if (length4 >= 2) {
         Vector3f[] values13 = new Vector3f[length4];
         Vector3f[] values14 = new Vector3f[length4];
         Vector3f[] values15 = new Vector3f[length4];
         Vector3f vector3f6 = null;

         for (int index23 = 0; index23 < length4; index23++) {
            float[] values16 = values10[Math.max(0, index23 - 1)];
            float[] values17 = values10[Math.min(length4 - 1, index23 + 1)];
            Vector3f vector3f7 = new Vector3f(values17[0] - values16[0], values17[1] - values16[1], values17[2] - values16[2]);
            if (vector3f7.lengthSquared() < 1.0E-12F) {
               vector3f7.set(0.0F, 1.0F, 0.0F);
            }

            vector3f7.normalize();
            Vector3f vector3f8;
            if (vector3f6 == null) {
               Vector3f vector3f9 = Math.abs(vector3f7.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
               vector3f8 = vector3f9.sub(new Vector3f(vector3f7).mul(vector3f7.dot(vector3f9)));
            } else {
               vector3f8 = new Vector3f(vector3f6).sub(new Vector3f(vector3f7).mul(vector3f7.dot(vector3f6)));
            }

            if (vector3f8.lengthSquared() < 1.0E-12F) {
               vector3f8.set(1.0F, 0.0F, 0.0F);
            }

            vector3f8.normalize();
            values13[index23] = vector3f8;
            values14[index23] = new Vector3f(vector3f7).cross(vector3f8).normalize();
            values15[index23] = vector3f7;
            vector3f6 = vector3f8;
         }

         int value41 = this.ym;
         int value42 = this.oo;

         for (int index24 = 0; index24 + 1 < length4; index24++) {
            float amount166 = values11[index24 + 1] - values11[index24];
            float[] values18 = values10[index24];
            float[] values19 = values10[index24 + 1];
            float amount167 = (float)Math.sqrt(
               (values19[0] - values18[0]) * (values19[0] - values18[0]) + (values19[1] - values18[1]) * (values19[1] - values18[1]) + (values19[2] - values18[2]) * (values19[2] - values18[2])
            );
            float amount168 = amount167 < 1.0E-6F ? 0.0F : -amount166 / amount167;
            int value43 = value42 & 16777215 | value41 << 24;
            int value44 = values12 == null ? value43 : values12[index24];
            int value45 = values12 == null ? value43 : values12[index24 + 1];

            for (int index25 = 0; index25 < value40; index25++) {
               double amount169 = 6.283185307179585 * index25 / value40;
               double amount170 = 6.283185307179585 * (index25 + 1) / value40;
               this.a(values10[index24], values13[index24], values14[index24], values15[index24], values11[index24], amount168, amount169, value44);
               this.a(values10[index24 + 1], values13[index24 + 1], values14[index24 + 1], values15[index24 + 1], values11[index24 + 1], amount168, amount169, value45);
               this.a(values10[index24 + 1], values13[index24 + 1], values14[index24 + 1], values15[index24 + 1], values11[index24 + 1], amount168, amount170, value45);
               this.a(values10[index24], values13[index24], values14[index24], values15[index24], values11[index24], amount168, amount170, value44);
            }
         }

         this.ym = value41;
         if (enabled3 && values11[length4 - 1] > 1.0E-4F) {
            float[] values20 = values10[length4 - 1];
            Vector3f vector3f10 = values15[length4 - 1];
            float amount171 = values11[length4 - 1];
            int value46 = values12 == null ? value42 & 16777215 | value41 << 24 : values12[length4 - 1];

            for (int index26 = 0; index26 < value40; index26++) {
               double amount172 = 6.283185307179585 * index26 / value40;
               double amount173 = 6.283185307179585 * (index26 + 1) / value40;
               this.a(values20, values13[length4 - 1], values14[length4 - 1], vector3f10, amount171, 0.0F, amount172, value46);
               this.a(values20, values13[length4 - 1], values14[length4 - 1], vector3f10, amount171, 0.0F, amount173, value46);
               this.b(values20[0] + vector3f10.x * amount171 * 0.9F, values20[1] + vector3f10.y * amount171 * 0.9F, values20[2] + vector3f10.z * amount171 * 0.9F, vector3f10.x, vector3f10.y, vector3f10.z, value46);
               this.b(values20[0] + vector3f10.x * amount171 * 0.9F, values20[1] + vector3f10.y * amount171 * 0.9F, values20[2] + vector3f10.z * amount171 * 0.9F, vector3f10.x, vector3f10.y, vector3f10.z, value46);
            }
         }
      }
   }

   public void a(float[][] values21, int value47, double amount174, double amount175) {
      int length5 = values21.length;
      float[][] values22 = new float[length5][];

      for (int index27 = 0; index27 < length5; index27++) {
         float amount176 = 0.0F;
         float amount177 = 0.0F;

         for (int index28 = Math.max(0, index27 - 1); index28 < Math.min(length5 - 1, index27 + 1); index28++) {
            float amount178 = values21[index28 + 1][0] - values21[index28][0];
            float amount179 = values21[index28 + 1][1] - values21[index28][1];
            float amount180 = (float)Math.sqrt(amount178 * amount178 + amount179 * amount179);
            if (!(amount180 < 1.0E-6F)) {
               amount176 += -amount179 / amount180;
               amount177 += amount178 / amount180;
            }
         }

         float amount181 = (float)Math.sqrt(amount176 * amount176 + amount177 * amount177);
         values22[index27] = amount181 < 1.0E-6F ? new float[]{0.0F, 1.0F} : new float[]{amount176 / amount181, amount177 / amount181};
      }

      for (int index29 = 0; index29 < value47; index29++) {
         double amount182 = amount174 + (amount175 - amount174) * index29 / value47;
         double amount183 = amount174 + (amount175 - amount174) * (index29 + 1) / value47;
         float amount184 = (float)Math.cos(amount182);
         float amount185 = (float)Math.sin(amount182);
         float amount186 = (float)Math.cos(amount183);
         float amount187 = (float)Math.sin(amount183);

         for (int index30 = 0; index30 < length5 - 1; index30++) {
            float[] values23 = values21[index30];
            float[] values24 = values21[index30 + 1];
            float[] values25 = values22[index30];
            float[] values26 = values22[index30 + 1];
            this.b(amount184 * values23[0], values23[1], amount185 * values23[0], amount184 * values25[0], values25[1], amount185 * values25[0]);
            this.b(amount184 * values24[0], values24[1], amount185 * values24[0], amount184 * values26[0], values26[1], amount185 * values26[0]);
            this.b(amount186 * values24[0], values24[1], amount187 * values24[0], amount186 * values26[0], values26[1], amount187 * values26[0]);
            this.b(amount186 * values23[0], values23[1], amount187 * values23[0], amount186 * values25[0], values25[1], amount187 * values25[0]);
         }
      }
   }

   public void a(float amount188, float amount189, int value48, float amount190, int value49, int value50, int value51, int value52) {
      this.a(amount188, amount189, value48, amount190, value49, value50, value51, value52, 0.0F);
   }

   private void a(float amount191, float amount192, float amount193, float amount194, float amount195, float amount196, double amount197, double amount198, float amount199, int value53) {
      float amount200 = (float)(Math.cos(amount197) * Math.cos(amount198));
      float amount201 = (float)Math.sin(amount197);
      float amount202 = (float)(Math.cos(amount197) * Math.sin(amount198));
      float amount203 = 1.0F;
      if (amount199 > 0.0F) {
         double amount204 = Math.sin(amount200 * 7.299999999999999 + value53)
               * Math.sin(amount201 * 6.099999999999999 + value53 * 1.6999999999999997)
               * Math.sin(amount202 * 8.699999999999998 + value53 * 0.30000000000000004)
            + 0.5 * Math.sin(amount200 * 13.100000000000001 - amount201 * 11.299999999999999 + amount202 * 9.699999999999998 + value53);
         amount203 = 1.0F + amount199 * (float)amount204;
      }

      Vector3f vector3f11 = new Vector3f(amount200 / amount194, amount201 / amount195, amount202 / amount196).normalize();
      this.b(amount191 + amount200 * amount194 * amount203, amount192 + amount201 * amount195 * amount203, amount193 + amount202 * amount196 * amount203, vector3f11.x, vector3f11.y, vector3f11.z);
   }

   public void c(float amount205, float amount206, float amount207, int value54) {
      for (int index31 = 0; index31 < value54; index31++) {
         float amount208 = (float)index31 / value54;
         float amount209 = (float)(index31 + 1) / value54;
         float amount210 = amount206 * n(amount208, amount207) / 2.0F;
         float amount211 = amount206 * n(amount209, amount207) / 2.0F;
         this.a(-amount210, amount208 * amount205, 0.0F, amount210, amount208 * amount205, 0.0F, amount211, amount209 * amount205, 0.0F, -amount211, amount209 * amount205, 0.0F);
      }
   }

   public static int f(int value55, int value56, float amount212) {
      amount212 = Math.max(0.0F, Math.min(1.0F, amount212));
      int value57 = Math.round((value55 >> 16 & 0xFF) + ((value56 >> 16 & 0xFF) - (value55 >> 16 & 0xFF)) * amount212);
      int value58 = Math.round((value55 >> 8 & 0xFF) + ((value56 >> 8 & 0xFF) - (value55 >> 8 & 0xFF)) * amount212);
      int value59 = Math.round((value55 & 0xFF) + ((value56 & 0xFF) - (value55 & 0xFF)) * amount212);
      return 0xFF000000 | value57 << 16 | value58 << 8 | value59;
   }

   private void a(float[] values27, float[] values28, int value60) {
      this.b(values27[0], values27[1], values27[2], values28[0], values28[1], values28[2], 0xFF000000 | value60);
   }

   private void a(float amount213, float amount214, double amount215, double amount216) {
      float amount217 = (float)Math.cos(amount215);
      float amount218 = (float)Math.sin(amount215);
      float amount219 = (float)Math.cos(amount216);
      float amount220 = (float)Math.sin(amount216);
      this.b(amount217 * (amount213 + amount214 * amount219), amount214 * amount220, amount218 * (amount213 + amount214 * amount219), amount217 * amount219, amount220, amount218 * amount219);
   }

   public void a(float[][] values29, float amount221, float[] values30) {
      int length6 = values29.length;
      if (length6 >= 2) {
         float[][][] values31 = new float[length6][2][];

         for (int index32 = 0; index32 < length6; index32++) {
            float[] values32 = values29[Math.max(0, index32 - 1)];
            float[] values33 = values29[Math.min(length6 - 1, index32 + 1)];
            Vector3f vector3f12 = new Vector3f(values33[0] - values32[0], values33[1] - values32[1], values33[2] - values32[2]).normalize();
            Vector3f vector3f13 = new Vector3f(values30[0], values30[1], values30[2]);
            vector3f13.sub(new Vector3f(vector3f12).mul(vector3f12.dot(vector3f13)));
            if (vector3f13.lengthSquared() < 1.0E-12F) {
               vector3f13.set(1.0F, 0.0F, 0.0F);
            }

            vector3f13.normalize().mul(amount221);
            values31[index32][0] = new float[]{values29[index32][0] - vector3f13.x, values29[index32][1] - vector3f13.y, values29[index32][2] - vector3f13.z};
            values31[index32][1] = new float[]{values29[index32][0] + vector3f13.x, values29[index32][1] + vector3f13.y, values29[index32][2] + vector3f13.z};
         }

         this.a(values31, null);
      }
   }

   private void a(float[] values34, Vector3f vector3f14, Vector3f vector3f15, Vector3f vector3f16, float amount222, float amount223, double amount224, int value61) {
      float amount225 = (float)Math.cos(amount224);
      float amount226 = (float)Math.sin(amount224);
      float amount227 = vector3f14.x * amount225 + vector3f15.x * amount226;
      float amount228 = vector3f14.y * amount225 + vector3f15.y * amount226;
      float amount229 = vector3f14.z * amount225 + vector3f15.z * amount226;
      float amount230 = 1.0F / (float)Math.sqrt(1.0F + amount223 * amount223);
      int value62 = this.ym;
      this.ym = value61 >>> 24;
      this.b(
         values34[0] + amount227 * amount222,
         values34[1] + amount228 * amount222,
         values34[2] + amount229 * amount222,
         (amount227 + vector3f16.x * amount223) * amount230,
         (amount228 + vector3f16.y * amount223) * amount230,
         (amount229 + vector3f16.z * amount223) * amount230,
         value61
      );
      this.ym = value62;
   }

   public void a(float[][] values35, float amount231, int value63) {
      int length7 = values35.length;
      if (length7 >= 2) {
         Vector3f[] values36 = new Vector3f[length7];
         Vector3f[] values37 = new Vector3f[length7];
         Vector3f vector3f17 = null;

         for (int index33 = 0; index33 < length7; index33++) {
            float[] values38 = values35[Math.max(0, index33 - 1)];
            float[] values39 = values35[Math.min(length7 - 1, index33 + 1)];
            Vector3f vector3f18 = new Vector3f(values39[0] - values38[0], values39[1] - values38[1], values39[2] - values38[2]);
            if (vector3f18.lengthSquared() < 1.0E-12F) {
               vector3f18.set(0.0F, 1.0F, 0.0F);
            }

            vector3f18.normalize();
            Vector3f vector3f19;
            if (vector3f17 == null) {
               Vector3f vector3f20 = Math.abs(vector3f18.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F);
               vector3f19 = vector3f20.sub(new Vector3f(vector3f18).mul(vector3f18.dot(vector3f20)));
            } else {
               vector3f19 = new Vector3f(vector3f17).sub(new Vector3f(vector3f18).mul(vector3f18.dot(vector3f17)));
            }

            if (vector3f19.lengthSquared() < 1.0E-12F) {
               vector3f19.set(1.0F, 0.0F, 0.0F);
            }

            vector3f19.normalize();
            values36[index33] = vector3f19;
            values37[index33] = new Vector3f(vector3f18).cross(vector3f19).normalize();
            vector3f17 = vector3f19;
         }

         for (int index34 = 0; index34 + 1 < length7; index34++) {
            for (int index35 = 0; index35 < value63; index35++) {
               double amount232 = 6.283185307179585 * index35 / value63;
               double amount233 = 6.283185307179585 * (index35 + 1) / value63;
               this.a(values35[index34], values36[index34], values37[index34], amount231, amount232);
               this.a(values35[index34 + 1], values36[index34 + 1], values37[index34 + 1], amount231, amount232);
               this.a(values35[index34 + 1], values36[index34 + 1], values37[index34 + 1], amount231, amount233);
               this.a(values35[index34], values36[index34], values37[index34], amount231, amount233);
            }
         }
      }
   }

   public void a(float amount234, float amount235, float amount236, float amount237, float amount238, float amount239, int value64, int value65) {
      for (int index36 = 0; index36 < value64; index36++) {
         double amount240 = 3.1415926535897936 * index36 / value64 - 1.5707963267948968;
         double amount241 = 3.1415926535897936 * (index36 + 1) / value64 - 1.5707963267948968;

         for (int index37 = 0; index37 < value65; index37++) {
            double amount242 = 6.283185307179585 * index37 / value65;
            double amount243 = 6.283185307179585 * (index37 + 1) / value65;
            this.a(amount234, amount235, amount236, amount237, amount238, amount239, amount240, amount242, 0.0F, 0);
            this.a(amount234, amount235, amount236, amount237, amount238, amount239, amount240, amount243, 0.0F, 0);
            this.a(amount234, amount235, amount236, amount237, amount238, amount239, amount241, amount243, 0.0F, 0);
            this.a(amount234, amount235, amount236, amount237, amount238, amount239, amount241, amount242, 0.0F, 0);
         }
      }
   }

   private void a(float[] values40, Vector3f vector3f21, Vector3f vector3f22, float amount244, double amount245) {
      float amount246 = (float)Math.cos(amount245);
      float amount247 = (float)Math.sin(amount245);
      float amount248 = vector3f21.x * amount246 + vector3f22.x * amount247;
      float amount249 = vector3f21.y * amount246 + vector3f22.y * amount247;
      float amount250 = vector3f21.z * amount246 + vector3f22.z * amount247;
      this.b(values40[0] + amount248 * amount244, values40[1] + amount249 * amount244, values40[2] + amount250 * amount244, amount248, amount249, amount250);
   }
}
