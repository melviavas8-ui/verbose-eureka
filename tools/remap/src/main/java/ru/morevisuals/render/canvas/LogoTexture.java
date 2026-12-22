package ru.morevisuals.render.canvas;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.InputStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.texture.NativeImage.Format;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import org.slf4j.LoggerFactory;

public final class LogoTexture {
   public static final int av = -5870593;
   private static final int[] ai = new int[]{32, 64, 128, 256, 512};
   private static final @Nullable NativeImageBackedTexture[] a = new NativeImageBackedTexture[ai.length];
   private static final boolean[] e = new boolean[ai.length];
   public static int in;

   public static void h(Canvas canvas2, float amount, float amount2, float amount3, float amount4) {
      if (!(amount4 <= 0.004F) && !(amount3 <= 0.0F)) {
         int value = Math.round(102.0F * amount4 * (0.6F + 0.4F * cf()));
         canvas2.b(amount, amount2, amount3, amount3, amount3 * 0.5F, value << 24 | 10906623, Math.max(2.0F, amount3 * 0.3F));
         g(canvas2, amount, amount2, amount3, amount4);
      }
   }

   private static @Nullable TextureSetup a(float amount5) {
      int value2 = 0;

      while (value2 < ai.length - 1 && ai[value2] < amount5 * 0.95F) {
         value2++;
      }

      for (int index = 0; index < ai.length; index++) {
         int value3 = index % 2 == 0 ? value2 + index / 2 : value2 - (index + 1) / 2;
         if (value3 >= 0 && value3 < ai.length) {
            NativeImageBackedTexture nativeImageBackedTexture = a(value3);
            if (nativeImageBackedTexture != null) {
               return TextureSetup.of(nativeImageBackedTexture.getGlTextureView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            }
         }
      }

      return null;
   }

   public static float cf() {
      double amount6 = System.nanoTime() / 1.0E9 % 8.0;
      if (amount6 > 1.1) {
         return 0.0F;
      }

      float amount7 = (float)Math.sin(amount6 / 1.1 * 3.1415926535897936);
      return amount7 * amount7;
   }

   private static float a(Canvas canvas3, float amount8) {
      Matrix3x2fStack matrices = canvas3.a_method108().getMatrices();
      float amount9 = (float)Math.sqrt(Math.abs(matrices.determinant()));
      return amount8 * amount9 * MinecraftClient.getInstance().getWindow().getScaleFactor();
   }

   public static void g(Canvas canvas4, float amount10, float amount11, float amount12, float amount13) {
      TextureSetup textureSetup = a(a(canvas4, amount12));
      if (textureSetup != null) {
         canvas4.a(textureSetup, amount10, amount11, amount12, amount12, 0.0F, Canvas.a(-1, amount13));
         in++;
      }
   }

   public static void f(Canvas canvas5, float amount14, float amount15, float amount16, float amount17) {
      float amount18 = 0.55F + 0.45F * cf();
      int value4 = Math.round(140.0F * amount17 * amount18);
      if (value4 > 2) {
         canvas5.b(amount14, amount15, amount16, amount16, amount16 * 0.5F, value4 << 24 | 10906623, Math.max(6.0F, amount16 * 0.55F));
      }
   }

   private static @Nullable NativeImageBackedTexture a(int value5) {
      if (a[value5] == null && !e[value5]) {
         String text = "/assets/morevisuals/textures/logo/logo_" + ai[value5] + ".png";

         try (InputStream resourceAsStream = LogoTexture.class.getResourceAsStream(text)) {
            if (resourceAsStream == null) {
               throw new IllegalStateException("missing " + text);
            }

            NativeImage nativeImage = NativeImage.read(Format.RGBA, resourceAsStream);
            NativeImageBackedTexture nativeImageBackedTexture2 = new NativeImageBackedTexture(() -> "MoreVisuals logo " + ai[value5], nativeImage);
            MinecraftClient.getInstance().getTextureManager().registerTexture(Identifier.of("morevisuals", "logo/" + ai[value5]), nativeImageBackedTexture2);
            a[value5] = nativeImageBackedTexture2;
            return nativeImageBackedTexture2;
         } catch (Exception exception) {
            e[value5] = true;
            LoggerFactory.getLogger("MoreVisuals").warn("MoreVisuals: the logo {} did not load: {}", ai[value5], exception.toString());
            return null;
         }
      } else {
         return a[value5];
      }
   }

   public static void e(Canvas canvas6, float amount19, float amount20, float amount21, float amount22) {
      if (!(amount22 <= 0.004F) && !(amount21 <= 0.0F)) {
         f(canvas6, amount19, amount20, amount21, amount22);
         g(canvas6, amount19, amount20, amount21, amount22);
      }
   }

   private LogoTexture() {
   }
}
