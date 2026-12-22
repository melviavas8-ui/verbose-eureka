package ru.morevisuals.cosmetics;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.zip.InflaterInputStream;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndExtraction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.morevisuals.render.ModRenderPipelines;
import ru.morevisuals.render.world.EffectRenderLayers;
import ru.morevisuals.render.world.EffectGeometry;

public final class CosmeticRenderer {
   public static final VertexFormat d_recovered1 = VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL;
   public static final RenderPipeline x = RenderPipeline.builder()
      .withLocation(ModRenderPipelines.a("pipeline/world_cosmetic"))
      .withVertexShader(ModRenderPipelines.a("core/world_cosmetic"))
      .withFragmentShader(ModRenderPipelines.a("core/world_cosmetic"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withSampler("Sampler0")
      .withCull(false)
      .withVertexFormat(d_recovered1, DrawMode.QUADS)
      .build();
   static final Identifier a_recovered1 = Identifier.of("morevisuals", "cosmetics/atlas");
   public static final RenderLayer d_recovered2 = RenderLayer.of(
      "morevisuals_cosmetic", RenderSetup.builder(x).texture("Sampler0", a_recovered1, () -> RenderSystem.getSamplerCache().get(FilterMode.LINEAR)).build()
   );
   static final float om = 0.05859375F;
   static final float mf = 0.0625F;
   private static final String[] e = new String[]{"fixed", "swing", "spin", "bob", "flutter", "wobble", "wing", "walk", "hop"};
   private static final int ph = 0;
   private static final int ta = 1;
   private static final int qt = 2;
   private static final int eo = 3;
   private static final int ie = 4;
   private static final int yq = 5;
   private static final int uf = 6;
   private static final int lb = 7;
   private static final int ev = 8;
   private static final Logger r = LoggerFactory.getLogger("MoreVisuals/cosmetics");
   private static final Map<String, Optional<CosmeticRenderer>> ao = new HashMap();
   private static boolean cu;
   private static long bn;
   public final String du;
   public final CosmeticRenderer.Mode a_recovered2;
   private final int[] a_recovered3;
   public final int nm;
   private static final Matrix4f a_recovered6 = new Matrix4f();
   private final CosmeticRenderer.Entry[] a_recovered5;
   private static final Matrix3f a_recovered4 = new Matrix3f();
   private final int[] af;
   private float[] ay;
   private int ku;
   private final int[] bf;
   private final float[] bs;
   public final float sl;
   private final float[] ar;
   private float[] aq = new float[0];
   private int ts;
   private long bu;
   private final float[] by;
   private final int[] bj;
   private final float[] b;
   private int @Nullable [] an;
   private final float[] cf;
   private final int[] o;
   public final float ey;
   private final float[] cg;
   public final int pu;
   private final int[] as;

   private static String a(DataInputStream dataInputStream) throws IOException {
      int value = dataInputStream.readUnsignedByte();
      byte[] values2 = new byte[value];
      dataInputStream.readFully(values2);
      return new String(values2, StandardCharsets.UTF_8);
   }

   private CosmeticRenderer(
      String text,
      CosmeticRenderer.Mode mode,
      int[] values3,
      int[] values4,
      int[] values5,
      float[] values6,
      float[] values7,
      CosmeticRenderer.Entry[] values8,
      int[] values9,
      float[] values10,
      float[] values11,
      int[] values12,
      float[] values13,
      int[] values14,
      float[] values15
   ) {
      this.ay = new float[0];
      this.du = text;
      this.a_recovered2 = mode;
      this.a_recovered3 = values3;
      this.bf = values4;
      this.bj = values5;
      this.bs = values6;
      this.b = values7;
      this.a_recovered5 = values8;
      this.as = values9;
      this.by = values10;
      this.cf = values11;
      this.af = values12;
      this.ar = values13;
      this.o = values14;
      this.cg = values15;
      int value2 = 0;
      int value3 = 0;
      float amount = Float.MAX_VALUE;
      float amount2 = -Float.MAX_VALUE;

      for (CosmeticRenderer.Entry entry : values8) {
         value2 += entry.y.length / 3;
         value3 += entry.k.length;

         for (int index = 1; index < entry.y.length; index += 3) {
            amount = Math.min(amount, entry.eo + entry.y[index]);
            amount2 = Math.max(amount2, entry.eo + entry.y[index]);
         }
      }

      this.nm = value2;
      this.pu = value3;
      this.sl = amount == Float.MAX_VALUE ? 0.0F : amount;
      this.ey = amount2 == -Float.MAX_VALUE ? 0.0F : amount2;
   }

   private static RotationAxis a(float amount3) {
      return amount3 == 0.0F ? RotationAxis.POSITIVE_X : (amount3 == 2.0F ? RotationAxis.POSITIVE_Z : RotationAxis.POSITIVE_Y);
   }

   public static CosmeticRenderer.Handler a(final VertexConsumer vertexConsumer) {
      return new CosmeticRenderer.Handler() {
         @Override
         public void a(float amount4, float amount5, float amount6, float amount7, float amount8, float amount9, float amount10, float amount11, int value4, int value5, int value6) {
            vertexConsumer.vertex(amount4, amount5, amount6, value4, amount10, amount11, value5, value6, amount7, amount8, amount9);
         }

         @Override
         public void z(int value7) {
         }
      };
   }

   private static Optional<CosmeticRenderer> a_method26(String text2) {
      try (InputStream resourceAsStream = CosmeticRenderer.class.getResourceAsStream("/assets/morevisuals/cosmetics/" + text2 + ".mvm")) {
         if (resourceAsStream == null) {
            return Optional.empty();
         }

         DataInputStream dataInputStream2 = new DataInputStream(new BufferedInputStream(new InflaterInputStream(resourceAsStream)));
         byte[] values16 = new byte[4];
         dataInputStream2.readFully(values16);
         if (values16[0] != 77 || values16[1] != 86 || values16[2] != 77 || values16[3] != 50 && values16[3] != 51) {
            throw new IOException("not an MVM2/MVM3 model");
         }

         boolean enabled = values16[3] == 51;
         CosmeticRenderer.Mode mode2 = CosmeticRenderer.Mode.values()[Math.min(CosmeticRenderer.Mode.values().length - 1, dataInputStream2.readUnsignedByte())];
         int value8 = dataInputStream2.readUnsignedShort();
         int[] values17 = new int[value8];
         int[] values18 = new int[value8];
         int[] values19 = new int[value8];
         float[] values20 = new float[value8];
         float[] values21 = new float[value8];

         for (int index2 = 0; index2 < value8; index2++) {
            values17[index2] = dataInputStream2.readUnsignedByte() & 15;
            values18[index2] = dataInputStream2.readUnsignedByte() << 16 | dataInputStream2.readUnsignedByte() << 8 | dataInputStream2.readUnsignedByte();
            values20[index2] = dataInputStream2.readFloat();
            values21[index2] = dataInputStream2.readFloat();
            values19[index2] = dataInputStream2.readUnsignedByte() & 15;
            dataInputStream2.readFloat();
         }

         int value9 = dataInputStream2.readUnsignedShort();
         CosmeticRenderer.Entry[] values22 = new CosmeticRenderer.Entry[value9];

         for (int index3 = 0; index3 < value9; index3++) {
            CosmeticRenderer.Entry entry2 = new CosmeticRenderer.Entry();
            entry2.ex = a(dataInputStream2);
            entry2.wl = dataInputStream2.readShort();
            entry2.ln = dataInputStream2.readFloat();
            entry2.eo = dataInputStream2.readFloat();
            entry2.aq = dataInputStream2.readFloat();
            String text3 = a(dataInputStream2);
            entry2.ty = 0;

            for (int index4 = 0; index4 < e.length; index4++) {
               if (e[index4].equals(text3)) {
                  entry2.ty = index4;
               }
            }

            int value10 = dataInputStream2.readUnsignedByte();

            for (int index5 = 0; index5 < value10; index5++) {
               String text4 = a(dataInputStream2);
               float amount12 = dataInputStream2.readFloat();
               switch (text4) {
                  case "k":
                     entry2.fy = amount12;
                     break;
                  case "axis":
                     entry2.jk = amount12;
                     break;
                  case "speed":
                     entry2.gw = amount12;
                     break;
                  case "boost":
                     entry2.ts = amount12;
                     break;
                  case "amp":
                     entry2.ol = amount12;
                     break;
                  case "freq":
                     entry2.lr = amount12;
                     break;
                  case "phase":
                     entry2.df = amount12;
                     break;
                  case "side":
                     entry2.ez = amount12;
                     break;
                  case "seed":
                     entry2.tv = amount12;
                     break;
                  case "hang":
                     entry2.ev = amount12 > 0.5F;
                     break;
                  case "pmin":
                     entry2.cm = amount12;
                     break;
                  case "pmax":
                     entry2.qn = amount12;
                     break;
                  case "rmin":
                     entry2.fd = amount12;
                     break;
                  case "rmax":
                     entry2.id = amount12;
               }
            }

            float[] values23 = new float[]{dataInputStream2.readFloat(), dataInputStream2.readFloat(), dataInputStream2.readFloat()};
            float[] values24 = new float[]{dataInputStream2.readFloat(), dataInputStream2.readFloat(), dataInputStream2.readFloat()};
            int value11 = dataInputStream2.readUnsignedShort();
            entry2.y = new float[value11 * 3];
            entry2.bm = new float[value11 * 3];
            entry2.as = new float[value11 * 2];
            entry2.f_recovered1 = new float[value11];
            entry2.m = new int[value11];
            entry2.bl = enabled ? new int[value11] : null;

            for (int index6 = 0; index6 < value11; index6++) {
               for (int index7 = 0; index7 < 3; index7++) {
                  entry2.y[index6 * 3 + index7] = values23[index7] + dataInputStream2.readUnsignedShort() / 65535.0F * (values24[index7] - values23[index7]);
               }

               float amount13 = dataInputStream2.readByte() / 127.0F;
               float amount14 = dataInputStream2.readByte() / 127.0F;
               float amount15 = dataInputStream2.readByte() / 127.0F;
               float amount16 = (float)Math.sqrt(amount13 * amount13 + amount14 * amount14 + amount15 * amount15);
               if (amount16 < 1.0E-4F) {
                  amount14 = 1.0F;
                  amount16 = 1.0F;
               }

               entry2.bm[index6 * 3] = amount13 / amount16;
               entry2.bm[index6 * 3 + 1] = amount14 / amount16;
               entry2.bm[index6 * 3 + 2] = amount15 / amount16;
               entry2.as[index6 * 2] = dataInputStream2.readShort() / 256.0F;
               entry2.as[index6 * 2 + 1] = dataInputStream2.readShort() / 256.0F;
               int value12 = dataInputStream2.readUnsignedByte();
               entry2.f_recovered1[index6] = value12 / 255.0F;
               entry2.m[index6] = value12 << 24;
               if (enabled) {
                  entry2.bl[index6] = dataInputStream2.readUnsignedByte() << 16 | dataInputStream2.readUnsignedByte() << 8 | dataInputStream2.readUnsignedByte();
               }
            }

            int value13 = dataInputStream2.readInt();
            entry2.k = new int[value13];
            entry2.f_recovered2 = new int[value13 * 4];

            for (int index8 = 0; index8 < value13; index8++) {
               entry2.k[index8] = Math.min(value8 - 1, dataInputStream2.readUnsignedByte());

               for (int index9 = 0; index9 < 4; index9++) {
                  entry2.f_recovered2[index8 * 4 + index9] = Math.min(value11 - 1, dataInputStream2.readUnsignedShort());
               }
            }

            values22[index3] = entry2;
         }

         if ((mode2 == CosmeticRenderer.Mode.ARM || mode2 == CosmeticRenderer.Mode.LEG) && (text2.startsWith("hands/") || text2.startsWith("feet/"))) {
            float amount17 = mode2 == CosmeticRenderer.Mode.ARM ? -0.9599999F : -1.9500002F;
            float amount18 = mode2 == CosmeticRenderer.Mode.ARM ? -1.2799999F : -2.2800002F;

            for (CosmeticRenderer.Entry entry3 : values22) {
               for (int index10 = 0; index10 < entry3.y.length / 3; index10++) {
                  if (Math.abs(entry3.y[index10 * 3] + entry3.ln - amount17) < 0.03F) {
                     entry3.y[index10 * 3] = amount18 - entry3.ln;
                  }
               }
            }
         }

         for (int index11 = 0; index11 < value9; index11++) {
            int value14 = 0;

            for (CosmeticRenderer.Entry entry4 : values22) {
               if (entry4.wl == index11) {
                  value14++;
               }
            }

            int[] values25 = new int[value14];
            int value15 = 0;

            for (int index12 = 0; index12 < value9; index12++) {
               if (values22[index12].wl == index11 && index12 != index11) {
                  values25[value15++] = index12;
               }
            }

            values22[index11].x = Arrays.copyOf(values25, value15);
         }

         int value16 = dataInputStream2.readUnsignedShort();
         int[] values26 = new int[value16];
         int[] values27 = new int[value16];
         int[] values28 = new int[value16];
         float[] values29 = new float[value16 * 3];
         float[] values30 = new float[value16];
         float[] values31 = new float[value16];
         float[] values32 = new float[value16];

         for (int index13 = 0; index13 < value16; index13++) {
            values26[index13] = Math.min(value9 - 1, dataInputStream2.readUnsignedShort());
            values29[index13 * 3] = dataInputStream2.readFloat();
            values29[index13 * 3 + 1] = dataInputStream2.readFloat();
            values29[index13 * 3 + 2] = dataInputStream2.readFloat();
            values30[index13] = dataInputStream2.readFloat();
            values27[index13] = dataInputStream2.readUnsignedByte() << 16 | dataInputStream2.readUnsignedByte() << 8 | dataInputStream2.readUnsignedByte();
            values31[index13] = dataInputStream2.readFloat();
            values28[index13] = dataInputStream2.readUnsignedByte();
            values32[index13] = dataInputStream2.readFloat();
         }

         return Optional.of(new CosmeticRenderer(text2, mode2, values17, values18, values19, values20, values21, values22, values26, values29, values30, values27, values31, values28, values32));
      } catch (IOException | RuntimeException exception) {
         r.warn("cosmetic model {} unreadable ({})", text2, exception.toString());
         return Optional.empty();
      }
   }

   public static boolean x() {
      return cu;
   }

   private void a(
      int value17,
      float amount19,
      float amount20,
      float amount21,
      MatrixStack matrices,
      CosmeticRenderer.Handler handler,
      int[] values33,
      CosmeticRenderer.Data data,
      float amount22,
      int value18,
      int value19,
      @Nullable EffectGeometry effectGeometry
   ) {
      CosmeticRenderer.Entry entry5 = this.a_recovered5[value17];
      matrices.push();
      matrices.translate(entry5.ln - amount19, entry5.eo - amount20, entry5.aq - amount21);
      this.a(entry5, matrices, data, amount22);
      a_recovered6.set(matrices.peek().getPositionMatrix());
      a_recovered4.set(matrices.peek().getNormalMatrix());
      int value20 = entry5.y.length / 3;
      if (this.aq.length < value20 * 3) {
         this.aq = new float[value20 * 3];
         this.ay = new float[value20 * 3];
      }

      float[] values34 = entry5.y;
      float[] values35 = entry5.bm;
      float amount23 = a_recovered6.m00();
      float amount24 = a_recovered6.m01();
      float amount25 = a_recovered6.m02();
      float amount26 = a_recovered6.m10();
      float amount27 = a_recovered6.m11();
      float amount28 = a_recovered6.m12();
      float amount29 = a_recovered6.m20();
      float amount30 = a_recovered6.m21();
      float amount31 = a_recovered6.m22();
      float amount32 = a_recovered6.m30();
      float amount33 = a_recovered6.m31();
      float amount34 = a_recovered6.m32();
      float amount35 = a_recovered4.m00();
      float amount36 = a_recovered4.m01();
      float amount37 = a_recovered4.m02();
      float amount38 = a_recovered4.m10();
      float amount39 = a_recovered4.m11();
      float amount40 = a_recovered4.m12();
      float amount41 = a_recovered4.m20();
      float amount42 = a_recovered4.m21();
      float amount43 = a_recovered4.m22();
      float amount44 = amount35 * amount35 + amount36 * amount36 + amount37 * amount37;
      float amount45 = amount38 * amount38 + amount39 * amount39 + amount40 * amount40;
      float amount46 = amount41 * amount41 + amount42 * amount42 + amount43 * amount43;
      boolean enabled2 = Math.abs(amount44 - 1.0F) < 0.002F && Math.abs(amount45 - 1.0F) < 0.002F && Math.abs(amount46 - 1.0F) < 0.002F;
      float[] values36 = this.aq;
      float[] values37 = this.ay;
      int value21 = 0;

      for (int index14 = 0; value21 < value20; index14 += 3) {
         float amount47 = values34[index14];
         float amount48 = values34[index14 + 1];
         float amount49 = values34[index14 + 2];
         values36[index14] = amount23 * amount47 + amount26 * amount48 + amount29 * amount49 + amount32;
         values36[index14 + 1] = amount24 * amount47 + amount27 * amount48 + amount30 * amount49 + amount33;
         values36[index14 + 2] = amount25 * amount47 + amount28 * amount48 + amount31 * amount49 + amount34;
         float amount50 = values35[index14];
         float amount51 = values35[index14 + 1];
         float amount52 = values35[index14 + 2];
         float amount53 = amount35 * amount50 + amount38 * amount51 + amount41 * amount52;
         float amount54 = amount36 * amount50 + amount39 * amount51 + amount42 * amount52;
         float amount55 = amount37 * amount50 + amount40 * amount51 + amount43 * amount52;
         if (!enabled2) {
            float amount56 = (float)Math.sqrt(amount53 * amount53 + amount54 * amount54 + amount55 * amount55);
            if (amount56 > 1.0E-6F) {
               amount53 /= amount56;
               amount54 /= amount56;
               amount55 /= amount56;
            }
         }

         values37[index14] = amount53;
         values37[index14 + 1] = amount54;
         values37[index14 + 2] = amount55;
         value21++;
      }

      value21 = entry5.k.length;
      int[] values38 = entry5.k;
      int[] f_recovered22 = entry5.f_recovered2;
      int[] values39 = entry5.m;
      int[] values40 = entry5.bl;
      float[] values41 = entry5.as;
      handler.z(value21 * 4);
      int value22 = 0;
      int value23 = 0;

      while (value22 < value21) {
         int value24 = values38[value22];
         int value25 = values33[value24];
         int value26 = (this.a_recovered3[value24] | value18 << 4) & 65535 | this.bj[value24] << 16;

         for (int index15 = 0; index15 < 4; value23++) {
            int value27 = f_recovered22[value23];
            int value28 = value27 * 3;
            int value29 = values40 == null ? values39[value27] | value25 : values39[value27] | h(value25, values40[value27]);
            handler.a(
               values36[value28],
               values36[value28 + 1],
               values36[value28 + 2],
               values37[value28],
               values37[value28 + 1],
               values37[value28 + 2],
               values41[value27 * 2],
               values41[value27 * 2 + 1],
               value29,
               value26,
               value19
            );
            index15++;
         }

         value22++;
      }

      if (effectGeometry != null) {
         for (int index16 = 0; index16 < this.as.length; index16++) {
            if (this.as[index16] == value17) {
               float amount57 = this.cg[index16] > 0.0F ? HatFeature.h(data.time() * this.cg[index16], index16) : 1.0F;
               float amount58 = this.ar[index16] * (this.cg[index16] > 0.0F ? 0.35F + 0.6499999F * amount57 : 1.0F);
               effectGeometry.a(
                  matrices.peek(),
                  this.by[index16 * 3],
                  this.by[index16 * 3 + 1],
                  this.by[index16 * 3 + 2],
                  this.cf[index16],
                  EffectRenderLayers.c(this.af[index16] == 0 ? this.ku : this.af[index16], amount58),
                  this.o[index16] == 1 ? 3 : 0,
                  0.0F
               );
            }
         }
      }

      for (int value30 : entry5.x) {
         this.a(value30, entry5.ln, entry5.eo, entry5.aq, matrices, handler, values33, data, amount22, value18, value19, effectGeometry);
      }

      matrices.pop();
   }

   public static @Nullable CosmeticRenderer a_method27(String text5) {
      return ao.computeIfAbsent(text5, CosmeticRenderer::a_method26).orElse(null);
   }

   public float bq() {
      return this.a_recovered2 == CosmeticRenderer.Mode.FREE ? 0.0625F : 0.05859375F;
   }

   public static void iq() {
      if (!cu) {
         long timestamp = System.nanoTime();
         if (bn == 0L || timestamp - bn >= 2000000000L) {
            bn = timestamp;

            try (InputStream resourceAsStream2 = CosmeticRenderer.class.getResourceAsStream("/assets/morevisuals/cosmetics/atlas.png")) {
               if (resourceAsStream2 != null) {
                  NativeImage nativeImage = NativeImage.read(resourceAsStream2);
                  MinecraftClient.getInstance()
                     .getTextureManager()
                     .registerTexture(a_recovered1, new NativeImageBackedTexture(() -> "MoreVisuals cosmetics atlas", nativeImage));
                  cu = true;
               } else {
                  r.warn("the atlas of cosmetics is missing from the module");
                  cu = true;
               }
            } catch (IOException | RuntimeException exception2) {
               r.warn("no atlas of cosmetics yet ({}), trying again", exception2.toString());
            }
         }
      }
   }

   public void a(MatrixStack matrices2, CosmeticRenderer.Handler handler2, int value31, CosmeticRenderer.Data data2, @Nullable EffectGeometry effectGeometry2) {
      long timestamp2 = System.nanoTime();
      float amount59 = this.bu == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp2 - this.bu) / 1.0E9F);
      this.bu = timestamp2;
      int[] values42 = this.b(value31);
      this.ku = value31 & 16777215;
      int value32 = Math.round((data2.time() / 32.0F - (float)Math.floor(data2.time() / 32.0F)) * 2048.0F) & 2047;
      int value33 = Math.round(Math.max(0.0F, Math.min(1.0F, data2.light())) * 32767.0F);
      matrices2.push();
      float amount60 = this.bq();
      matrices2.scale(amount60, amount60, amount60);

      for (int index17 = 0; index17 < this.a_recovered5.length; index17++) {
         if (this.a_recovered5[index17].wl < 0) {
            this.a(index17, 0.0F, 0.0F, 0.0F, matrices2, handler2, values42, data2, amount59, value32, value33, effectGeometry2);
         }
      }

      matrices2.pop();
   }

   private void a(CosmeticRenderer.Entry entry6, MatrixStack matrices3, CosmeticRenderer.Data data3, float amount61) {
      WingAnimation wingAnimation = data3.sway();
      switch (entry6.ty) {
         case 1:
            float[] values43 = wingAnimation.b(entry6.fy);
            float amount62 = entry6.ev ? -values43[0] : values43[0];
            float amount63 = entry6.ev ? -values43[1] : values43[1];
            amount62 = Math.max(entry6.cm, Math.min(entry6.qn, amount62));
            amount63 = Math.max(entry6.fd, Math.min(entry6.id, amount63));
            if (entry6.jk != 2.0F) {
               matrices3.multiply(RotationAxis.POSITIVE_X.rotation(amount62));
            }

            if (entry6.jk != 0.0F) {
               matrices3.multiply(RotationAxis.POSITIVE_Z.rotation(amount63));
            }
            break;
         case 2:
            entry6.qw = entry6.qw + amount61 * (entry6.gw + entry6.ts * Math.min(6.0F, wingAnimation.ju + wingAnimation.ke * 2.0F));
            if (entry6.qw > 1000.0F) {
               entry6.qw -= 999.02655F;
            }

            matrices3.multiply(a(entry6.jk < 0.0F ? 1.0F : entry6.jk).rotation(entry6.qw));
            break;
         case 3:
            matrices3.translate(0.0F, entry6.ol * (float)Math.sin(data3.time() * entry6.lr + entry6.df), 0.0F);
            break;
         case 4:
            matrices3.multiply(a(entry6.jk < 0.0F ? 0.0F : entry6.jk).rotation(entry6.ol * wingAnimation.n(entry6.tv)));
            break;
         case 5:
            matrices3.multiply(a(entry6.jk < 0.0F ? 2.0F : entry6.jk).rotation(entry6.ol * (float)Math.sin(data3.time() * entry6.lr + entry6.df)));
            break;
         case 6:
            float amount64 = data3.open();
            float amount65 = data3.beat();
            float amount66 = entry6.ez;
            matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(amount66 * (-14.0F + 22.0F * amount64 + 18.0F * amount65 * amount64)));
            matrices3.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(amount66 * (6.0F * amount65 * amount64)));
            break;
         case 7:
            matrices3.multiply(a(entry6.jk < 0.0F ? 0.0F : entry6.jk).rotation(entry6.ol * data3.open() * (float)Math.sin(data3.gait() + entry6.df)));
            break;
         case 8:
            matrices3.translate(0.0F, entry6.ol * data3.open() * Math.abs((float)Math.sin(data3.gait() * 0.5F + entry6.df)), 0.0F);
      }
   }

   private int[] b(int value34) {
      if (this.an != null && this.ts == value34) {
         return this.an;
      }

      int[] values44 = new int[this.bf.length];
      float amount67 = value34 >> 16 & 0xFF;
      float amount68 = value34 >> 8 & 0xFF;
      float amount69 = value34 & 0xFF;

      for (int index18 = 0; index18 < values44.length; index18++) {
         float amount70 = this.bs[index18];
         float amount71 = this.b[index18];
         int value35 = this.bf[index18];
         float amount72 = (value35 >> 16 & 0xFF) * (1.0F - amount70) + Math.min(255.0F, amount67 * amount71) * amount70;
         float amount73 = (value35 >> 8 & 0xFF) * (1.0F - amount70) + Math.min(255.0F, amount68 * amount71) * amount70;
         float amount74 = (value35 & 0xFF) * (1.0F - amount70) + Math.min(255.0F, amount69 * amount71) * amount70;
         values44[index18] = Math.round(Math.min(255.0F, amount72)) << 16 | Math.round(Math.min(255.0F, amount73)) << 8 | Math.round(Math.min(255.0F, amount74));
      }

      this.an = values44;
      this.ts = value34;
      return values44;
   }

   private static int h(int value36, int value37) {
      int value38 = ((value36 >> 16 & 0xFF) * (value37 >> 16 & 0xFF) + 127) / 255;
      int value39 = ((value36 >> 8 & 0xFF) * (value37 >> 8 & 0xFF) + 127) / 255;
      int value40 = ((value36 & 0xFF) * (value37 & 0xFF) + 127) / 255;
      return value38 << 16 | value39 << 8 | value40;
   }

   private static final class Entry {
      String ex = "";
      int wl = -1;
      float ln;
      float eo;
      float aq;
      int ty;
      float jk;
      float[] f_recovered1;
      float ts;
      float ol;
      float fy = 1.0F;
      int[] m;
      float df;
      float id;
      int[] k;
      float ez;
      float cm;
      float qn;
      float[] as;
      int @Nullable [] bl;
      float[] bm;
      boolean ev;
      float gw;
      float qw;
      int[] f_recovered2;
      float tv;
      float[] y;
      float fd;
      int[] x;
      float lr;

      private Entry() {
         this.jk = -1.0F;
         this.gw = 1.0F;
         this.ol = 1.0F;
         this.lr = 1.0F;
         this.ez = 1.0F;
         this.cm = -9.0F;
         this.qn = 9.0F;
         this.fd = -9.0F;
         this.id = 9.0F;
         this.y = new float[0];
         this.bm = new float[0];
         this.as = new float[0];
         this.f_recovered1 = new float[0];
         this.m = new int[0];
         this.k = new int[0];
         this.f_recovered2 = new int[0];
         this.x = new int[0];
      }
   }

   public enum Mode {
      HEAD,
      BODY,
      ARM,
      LEG,
      FREE;
   }

   public record Data(WingAnimation sway, float time, float open, float beat, float light, float gait) {
      public Data(WingAnimation wingAnimation2, float amount75, float amount76, float amount77, float amount78) {
         this(wingAnimation2, amount75, amount76, amount77, amount78, 0.0F);
      }
   }

   public interface Handler {
      void z(int value41);

      void a(float amount79, float amount80, float amount81, float amount82, float amount83, float amount84, float amount85, float amount86, int value42, int value43, int value44);
   }

   public static final class Entry2 implements CosmeticRenderer.Handler {
      private int gs;
      private static boolean fr;
      private static final ArrayDeque c_recovered2 = new ArrayDeque();
      private int[] bc;
      private float[] h = new float[0];
      private static final ArrayList<CosmeticRenderer.Entry2> c_recovered1 = new ArrayList();

      public void b(VertexConsumer vertexConsumer2) {
         float[] values45 = this.h;
         int[] values46 = this.bc;
         int value45 = 0;
         int value46 = 0;

         for (int index19 = 0; value45 < this.gs; index19 += 3) {
            vertexConsumer2.vertex(
               values45[value46],
               values45[value46 + 1],
               values45[value46 + 2],
               values46[index19],
               values45[value46 + 6],
               values45[value46 + 7],
               values46[index19 + 1],
               values46[index19 + 2],
               values45[value46 + 3],
               values45[value46 + 4],
               values45[value46 + 5]
            );
            value45++;
            value46 += 8;
         }
      }

      @Override
      public void z(int value47) {
         if ((this.gs + value47) * 8 > this.h.length) {
            int value48 = Math.max(1024, Math.max((this.gs + value47) * 2, this.h.length / 8 * 2));
            this.h = Arrays.copyOf(this.h, value48 * 8);
            this.bc = Arrays.copyOf(this.bc, value48 * 3);
         }
      }

      public static CosmeticRenderer.Entry2 a() {
         if (!fr) {
            fr = true;
            WorldRenderEvents.END_EXTRACTION.register((EndExtraction)worldExtractionContext -> hp());
         }

         CosmeticRenderer.Entry2 entry22 = (CosmeticRenderer.Entry2)c_recovered2.pollFirst();
         if (entry22 == null) {
            entry22 = new CosmeticRenderer.Entry2();
         }

         if (c_recovered1.size() > 2048) {
            c_recovered1.clear();
         }

         c_recovered1.add(entry22);
         return entry22;
      }

      @Override
      public void a(float amount87, float amount88, float amount89, float amount90, float amount91, float amount92, float amount93, float amount94, int value49, int value50, int value51) {
         this.z(1);
         int value52 = this.gs * 8;
         int value53 = this.gs * 3;
         this.h[value52] = amount87;
         this.h[value52 + 1] = amount88;
         this.h[value52 + 2] = amount89;
         this.h[value52 + 3] = amount90;
         this.h[value52 + 4] = amount91;
         this.h[value52 + 5] = amount92;
         this.h[value52 + 6] = amount93;
         this.h[value52 + 7] = amount94;
         this.bc[value53] = value49;
         this.bc[value53 + 1] = value50;
         this.bc[value53 + 2] = value51;
         this.gs++;
      }

      public float @Nullable [] e() {
         if (this.gs == 0) {
            return null;
         }

         float[] values47 = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

         for (int index20 = 0; index20 < this.gs; index20++) {
            for (int index21 = 0; index21 < 3; index21++) {
               float amount95 = this.h[index20 * 8 + index21];
               if (amount95 < values47[index21]) {
                  values47[index21] = amount95;
               }

               if (amount95 > values47[index21 + 3]) {
                  values47[index21 + 3] = amount95;
               }
            }
         }

         return values47;
      }

      public Entry2() {
         this.bc = new int[0];
      }

      static void hp() {
         for (CosmeticRenderer.Entry2 entry23 : c_recovered1) {
            entry23.gs = 0;
            if (c_recovered2.size() < 64) {
               c_recovered2.addFirst(entry23);
            }
         }

         c_recovered1.clear();
      }

      public void au() {
         this.gs = 0;
      }

      public boolean dk() {
         return this.gs == 0;
      }
   }
}
