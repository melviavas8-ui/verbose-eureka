package ru.morevisuals.island;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.texture.NativeImage.Format;
import net.minecraft.util.Identifier;
import org.jspecify.annotations.Nullable;

final class AlbumCover {
   private static final Identifier e = Identifier.of("morevisuals", "island/cover");
   private static @Nullable NativeImageBackedTexture c;
   private static final AtomicReference<AlbumCover.Data> a_recovered1 = new AtomicReference();
   private static int @Nullable [] n;
   static volatile int a_recovered2;
   private static String ca = "";
   static volatile int vm;

   private static float a(float[] values, float[] values2) {
      float amount = 0.3F * values[0] + 0.5899999F * values[1] + 0.10999999F * values[2];
      float amount2 = 0.3F * values2[0] + 0.5899999F * values2[1] + 0.10999999F * values2[2];
      float amount3 = values[0] - amount - (values2[0] - amount2);
      float amount4 = values[1] - amount - (values2[1] - amount2);
      float amount5 = values[2] - amount - (values2[2] - amount2);
      return amount3 * amount3 + amount4 * amount4 + amount5 * amount5 + 0.35F * (amount - amount2) * (amount - amount2);
   }

   private AlbumCover() {
   }

   static @Nullable TextureSetup a_method198(String text) {
      AlbumCover.Data data = (AlbumCover.Data)a_recovered1.getAndSet(null);
      if (data != null) {
         ft();
         ca = data.key();
         n = data.colours();
         if (data.image() != null) {
            NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(() -> "MoreVisuals island cover", data.image());
            MinecraftClient.getInstance().getTextureManager().registerTexture(e, nativeImageBackedTexture);
            c = nativeImageBackedTexture;
            a_recovered2++;
         }
      }

      NativeImageBackedTexture nativeImageBackedTexture2 = c;
      return nativeImageBackedTexture2 != null && ca.equals(text) ? TextureSetup.of(nativeImageBackedTexture2.getGlTextureView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR)) : null;
   }

   static void a(String text2, NativeImage nativeImage) {
      AlbumCover.Data andSet = a_recovered1.getAndSet(new AlbumCover.Data(text2, nativeImage, a(nativeImage)));
      if (andSet != null && andSet.image() != null) {
         andSet.image().close();
      }

      vm++;
   }

   static int[] a(NativeImage nativeImage2) {
      int width = nativeImage2.getWidth();
      int height = nativeImage2.getHeight();
      byte value = 20;
      float[][] values3 = new float[value * value][];
      int value2 = 0;

      for (int index = 0; index < value; index++) {
         for (int index2 = 0; index2 < value; index2++) {
            int colorArgb = nativeImage2.getColorArgb(Math.min(width - 1, (index2 * 2 + 1) * width / (2 * value)), Math.min(height - 1, (index * 2 + 1) * height / (2 * value)));
            if (colorArgb >>> 24 >= 128) {
               values3[value2++] = new float[]{(colorArgb >> 16 & 0xFF) / 255.0F, (colorArgb >> 8 & 0xFF) / 255.0F, (colorArgb & 0xFF) / 255.0F};
            }
         }
      }

      if (value2 == 0) {
         return new int[]{-8395777, -8395777, -8395777};
      }

      float[][] values4 = new float[][]{(float[])values3[0].clone(), (float[])values3[value2 / 3].clone(), (float[])values3[2 * value2 / 3].clone()};
      int[] values5 = new int[value2];

      for (int index3 = 0; index3 < 10; index3++) {
         for (int index4 = 0; index4 < value2; index4++) {
            float amount6 = Float.MAX_VALUE;

            for (int index5 = 0; index5 < 3; index5++) {
               float amount7 = a(values3[index4], values4[index5]);
               if (amount7 < amount6) {
                  amount6 = amount7;
                  values5[index4] = index5;
               }
            }
         }

         float[][] values6 = new float[3][3];
         int[] values7 = new int[3];

         for (int index6 = 0; index6 < value2; index6++) {
            values7[values5[index6]]++;

            for (int index7 = 0; index7 < 3; index7++) {
               values6[values5[index6]][index7] = values6[values5[index6]][index7] + values3[index6][index7];
            }
         }

         for (int index8 = 0; index8 < 3; index8++) {
            if (values7[index8] > 0) {
               for (int index9 = 0; index9 < 3; index9++) {
                  values4[index8][index9] = values6[index8][index9] / values7[index8];
               }
            }
         }
      }

      Integer[] values8 = new Integer[]{0, 1, 2};
      Arrays.sort(values8, (result, result2) -> Float.compare(a_method201(values4[result2]), a_method201(values4[result])));
      int[] values9 = new int[3];

      for (int index10 = 0; index10 < 3; index10++) {
         values9[index10] = a_method200(values4[values8[index10]]);
      }

      return values9;
   }

   static void b(String text3, String text4) {
      NativeImage nativeImage3 = null;
      int[] values10 = null;
      if (!text4.isEmpty()) {
         try {
            byte[] values11 = Base64.getDecoder().decode(text4);
            nativeImage3 = NativeImage.read(Format.RGBA, new ByteArrayInputStream(values11));
            values10 = a(nativeImage3);
         } catch (Exception exception) {
            if (nativeImage3 != null) {
               nativeImage3.close();
            }

            nativeImage3 = null;
            values10 = null;
         }
      }

      AlbumCover.Data andSet2 = a_recovered1.getAndSet(new AlbumCover.Data(text3, nativeImage3, values10));
      if (andSet2 != null && andSet2.image() != null) {
         andSet2.image().close();
      }

      vm++;
   }

   static void ft() {
      if (c != null) {
         MinecraftClient.getInstance().getTextureManager().destroyTexture(e);
      }

      c = null;
      n = null;
      ca = "";
   }

   private static int a_method200(float[] values12) {
      float amount8 = Math.max(values12[0], Math.max(values12[1], values12[2]));
      float amount9 = amount8 < 0.75F ? 0.75F / Math.max(0.05F, amount8) : 1.0F;
      int value3 = Math.min(255, Math.round(values12[0] * amount9 * 255.0F));
      int value4 = Math.min(255, Math.round(values12[1] * amount9 * 255.0F));
      int value5 = Math.min(255, Math.round(values12[2] * amount9 * 255.0F));
      return 0xFF000000 | value3 << 16 | value4 << 8 | value5;
   }

   static int @Nullable [] a_method199(String text5) {
      return ca.equals(text5) ? n : null;
   }

   private static float a_method201(float[] values13) {
      float amount10 = Math.max(values13[0], Math.max(values13[1], values13[2]));
      float amount11 = Math.min(values13[0], Math.min(values13[1], values13[2]));
      return (amount10 - amount11) * (0.4F + 0.6F * amount10);
   }

   private record Data(String key, @Nullable NativeImage image, int @Nullable [] colours) {
   }
}
