package ru.morevisuals.ui.common;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.jspecify.annotations.Nullable;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import ru.morevisuals.core.TaskExecutors;
import ru.morevisuals.core.Feature;
import ru.morevisuals.config.Setting;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.geometry.ColorProvider;

public final class TextureCache {
   private static final Map f = new HashMap();

   private static NativeImage a(byte[] values) {
      ByteBuffer byteBuffer = MemoryUtil.memAlloc(values.length);

      NativeImage nativeImage;
      try {
         MemoryStack memoryStack = MemoryStack.stackPush();

         try {
            byteBuffer.put(values).flip();
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            ByteBuffer byteBuffer2 = STBImage.stbi_load_from_memory(byteBuffer, intBuffer, intBuffer2, intBuffer3, 4);
            if (byteBuffer2 == null) {
               throw new IllegalStateException("stb: " + STBImage.stbi_failure_reason());
            }

            try {
               int value = intBuffer.get(0);
               int value2 = intBuffer2.get(0);
               NativeImage nativeImage2 = new NativeImage(value, value2, false);

               for (int index = 0; index < value2; index++) {
                  for (int index2 = 0; index2 < value; index2++) {
                     int value3 = (index * value + index2) * 4;
                     int value4 = byteBuffer2.get(value3) & 255;
                     int value5 = byteBuffer2.get(value3 + 1) & 255;
                     int value6 = byteBuffer2.get(value3 + 2) & 255;
                     int value7 = byteBuffer2.get(value3 + 3) & 255;
                     nativeImage2.setColorArgb(index2, index, value7 << 24 | value4 << 16 | value5 << 8 | value6);
                  }
               }

               nativeImage = nativeImage2;
            } finally {
               STBImage.stbi_image_free(byteBuffer2);
            }
         } catch (Throwable exception) {
            if (memoryStack != null) {
               try {
                  memoryStack.close();
               } catch (Throwable exception2) {
                  exception.addSuppressed(exception2);
               }
            }

            throw exception;
         }

         if (memoryStack != null) {
            memoryStack.close();
         }
      } finally {
         MemoryUtil.memFree(byteBuffer);
      }

      return nativeImage;
   }

   public static @Nullable TextureSetup b_method233(Feature feature) {
      Setting setting = a_method237(feature);
      if (setting instanceof SettingTypes.EnumSetting enumSetting && enumSetting.a() instanceof Enum result && a_method235(setting, result)) {
         TextureSetup textureSetup = a_method236(setting, result);
         return textureSetup != null ? textureSetup : a_method238(feature);
      } else {
         return a_method238(feature);
      }
   }

   public static boolean a_method235(Setting setting2, Enum result2) {
      return a(b(setting2, result2)).br;
   }

   public static @Nullable TextureSetup a_method236(Setting setting3, Enum result3) {
      return b(b(setting3, result3));
   }

   public static @Nullable Setting a_method237(Feature feature2) {
      for (Setting setting4 : UiActions.a_method277(feature2)) {
         if (setting4 instanceof SettingTypes.EnumSetting enumSetting2 && enumSetting2.options().length >= 2 && !(enumSetting2.options()[0] instanceof ColorProvider) && a(setting4) * 2 >= enumSetting2.options().length) {
            return setting4;
         }
      }

      return null;
   }

   public static @Nullable TextureSetup a_method238(Feature feature3) {
      return b(d(feature3));
   }

   public static void gw() {
      f.clear();
   }

   private static TextureCache.Entry a(String text) {
      TextureCache.Entry entry = (TextureCache.Entry)f.get(text);
      if (entry != null) {
         return entry;
      }

      Identifier identifier = Identifier.of("morevisuals", text);
      entry = new TextureCache.Entry(identifier, MinecraftClient.getInstance().getResourceManager().getResource(identifier).isPresent());
      f.put(text, entry);
      return entry;
   }

   public static int a(Setting setting5) {
      if (setting5 instanceof SettingTypes.EnumSetting enumSetting3) {
         int value8 = 0;

         for (Enum result4 : enumSetting3.options()) {
            if (result4 instanceof Enum result5 && a_method235(setting5, result5)) {
               value8++;
            }
         }

         return value8;
      } else {
         return 0;
      }
   }

   private static @Nullable TextureSetup b(String text2) {
      TextureCache.Entry entry2 = a(text2);
      if (!entry2.br || entry2.bt) {
         return null;
      }

      if (entry2.b != null) {
         return entry2.b;
      }

      NativeImage nativeImage3 = entry2.a;
      if (nativeImage3 != null) {
         entry2.a = null;
         NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(() -> "MoreVisuals preview " + text2, nativeImage3);
         MinecraftClient.getInstance().getTextureManager().registerTexture(entry2.f, nativeImageBackedTexture);
         entry2.b = TextureSetup.of(nativeImageBackedTexture.getGlTextureView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
         return entry2.b;
      }

      if (!entry2.cw) {
         entry2.cw = true;
         Optional resource2 = MinecraftClient.getInstance().getResourceManager().getResource(entry2.f);
         if (resource2.isEmpty()) {
            entry2.bt = true;
            return null;
         }

         Resource resource3 = (Resource)resource2.get();
         TaskExecutors.a_method243().execute(() -> {
            try (InputStream inputStream = resource3.getInputStream()) {
               entry2.a = a(inputStream.readAllBytes());
            } catch (Exception exception3) {
               entry2.bt = true;
            }
         });
      }

      return null;
   }

   private static String d(Feature feature4) {
      return "textures/gui/preview/" + feature4.featureId() + ".jpg";
   }

   public static boolean b_method234(Feature feature5) {
      return a(d(feature5)).br || a_method237(feature5) != null;
   }

   private TextureCache() {
   }

   private static String b(Setting setting6, Enum result6) {
      return "textures/gui/preview/" + setting6.ce + "/" + result6.name().toLowerCase(Locale.ROOT) + ".jpg";
   }

   private static final class Entry {
      final boolean br;
      volatile @Nullable NativeImage a;
      boolean cw;
      volatile boolean bt;
      final Identifier f;
      @Nullable TextureSetup b;

      Entry(Identifier identifier2, boolean enabled) {
         this.f = identifier2;
         this.br = enabled;
      }
   }
}
