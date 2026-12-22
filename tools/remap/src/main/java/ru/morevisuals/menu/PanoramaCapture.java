package ru.morevisuals.menu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.CameraOverride;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.TaskExecutors;

public final class PanoramaCapture {
   private static boolean ah;
   private static @Nullable NativeImageBackedTexture e;
   private static final String ee = "panorama/last";
   private static final Logger m = LoggerFactory.getLogger("MoreVisuals");
   public static final int og = 512;
   private static @Nullable GpuTextureView k;
   private static @Nullable GpuTexture f;
   private static long x;
   static final int vo = 5;
   static final Identifier c = Identifier.of("morevisuals", "porog/last_frame");
   private static final int[] ap = new int[]{1, 3, 5, 4, 0, 2};
   private static PanoramaCapture.@Nullable Data2 a;

   public static void aq(MinecraftClient client2) {
      ClientPlayerEntity player2 = client2.player;
      if (client2.world != null && player2 != null && !player2.isDead() && client2.getCameraEntity() == player2) {
         long timestamp = System.nanoTime();
         PanoramaLocation.Data data = PanoramaLocation.a_method142(client2);
         PanoramaCapture.Data2 data2 = data == null
            ? null
            : new PanoramaCapture.Data2(data.kind().name().toLowerCase(Locale.ROOT), data.id(), data.name(), data.at());
         Window window = client2.getWindow();
         Framebuffer framebuffer = client2.getFramebuffer();
         GameRenderer gameRenderer2 = client2.gameRenderer;
         int framebufferWidth = window.getFramebufferWidth();
         int framebufferHeight = window.getFramebufferHeight();
         float pitch = player2.getPitch();
         float yaw = player2.getYaw();
         float lastPitch2 = player2.lastPitch;
         float lastYaw2 = player2.lastYaw;
         Perspective perspective = client2.options.getPerspective();
         boolean value = client2.options.getBobView().getValue();
         double value2 = client2.options.getDistortionEffectScale().getValue();
         double value3 = client2.options.getDamageTiltStrength().getValue();
         NativeImage[] values = new NativeImage[6];
         AtomicInteger atomicInteger = new AtomicInteger();

         try {
            client2.options.setPerspective(Perspective.FIRST_PERSON);
            client2.options.getBobView().setValue(false);
            client2.options.getDistortionEffectScale().setValue(0.0);
            client2.options.getDamageTiltStrength().setValue(0.0);
            gameRenderer2.setBlockOutlineEnabled(false);
            gameRenderer2.setCameraOverride(new CameraOverride(new Vector3f(gameRenderer2.getCamera().getHorizontalPlane())));
            window.setFramebufferWidth(512);
            window.setFramebufferHeight(512);
            framebuffer.resize(512, 512);

            for (int index = 0; index < 6; index++) {
               float amount = switch (index) {
                  case 1 -> (yaw + 90.0F) % 360.0F;
                  case 2 -> (yaw + 180.0F) % 360.0F;
                  case 3 -> (yaw - 90.0F) % 360.0F;
                  default -> yaw;
               };
               float amount2 = index == 4 ? -90.0F : (index == 5 ? 90.0F : 0.0F);
               player2.setYaw(amount);
               player2.setPitch(amount2);
               player2.lastYaw = amount;
               player2.lastPitch = amount2;
               gameRenderer2.updateCamera(RenderTickCounter.ONE);
               gameRenderer2.renderWorld(RenderTickCounter.ONE);
               int value4 = index;
               ScreenshotRecorder.takeScreenshot(framebuffer, 1, nativeImage -> {
                  values[value4] = nativeImage;
                  if (atomicInteger.incrementAndGet() == 6) {
                     a_method183(values, data2);
                  }
               });
            }
         } catch (RuntimeException exception) {
            m.warn("MoreVisuals: the last frame could not be captured: {}", exception.toString());
         } finally {
            player2.setPitch(pitch);
            player2.setYaw(yaw);
            player2.lastPitch = lastPitch2;
            player2.lastYaw = lastYaw2;
            client2.options.setPerspective(perspective);
            client2.options.getBobView().setValue(value);
            client2.options.getDistortionEffectScale().setValue(value2);
            client2.options.getDamageTiltStrength().setValue(value3);
            gameRenderer2.setBlockOutlineEnabled(true);
            window.setFramebufferWidth(framebufferWidth);
            window.setFramebufferHeight(framebufferHeight);
            framebuffer.resize(framebufferWidth, framebufferHeight);
            gameRenderer2.setCameraOverride(null);
         }

         m.info("MoreVisuals: last frame captured in {} ms", (System.nanoTime() - timestamp) / 1000000L);
      }
   }

   private static void a_method183(NativeImage[] values2, PanoramaCapture.@Nullable Data2 data22) {
      MinecraftClient instance = MinecraftClient.getInstance();
      Path path = ClientRuntime.a_method247().c().resolve("panorama/last");
      CompletableFuture.<PanoramaCapture.Data>supplyAsync(() -> a_method184(values2, data22), TaskExecutors.a_method243())
         .whenComplete((data3, exception2) -> TaskExecutors.a_method242().execute(() -> b(path, values2, data22)))
         .thenAcceptAsync(data4 -> {
            c(data4);
            x = System.currentTimeMillis();
         }, instance)
         .exceptionally(exception3 -> {
            m.warn("MoreVisuals: the last frame could not be shown: {}", exception3.toString());
            return null;
         });
   }

   private PanoramaCapture() {
   }

   private static PanoramaCapture.Data a_method184(NativeImage[] values3, PanoramaCapture.@Nullable Data2 data23) {
      int width = values3[0].getWidth();
      NativeImage[] values4 = new NativeImage[5];
      values4[0] = new NativeImage(width, width * 6, false);

      for (int index2 = 0; index2 < 6; index2++) {
         values3[ap[index2]].copyRect(values4[0], 0, 0, 0, index2 * width, width, width, false, true);
      }

      for (int index3 = 1; index3 < 5; index3++) {
         values4[index3] = a(values4[index3 - 1]);
      }

      NativeImage nativeImage2 = new NativeImage(width, width, false);
      nativeImage2.copyFrom(values3[0]);
      return new PanoramaCapture.Data(values4, nativeImage2, data23);
   }

   private static void bf(MinecraftClient client3) {
      ah = true;
      Path path2 = ClientRuntime.a_method247().c().resolve("panorama/last");
      CompletableFuture.<PanoramaCapture.Data>supplyAsync(
            () -> {
               NativeImage[] values5 = new NativeImage[6];

               try {
                  for (int index4 = 0; index4 < 6; index4++) {
                     Path path3 = path2.resolve("panorama_" + index4 + ".png");
                     if (!Files.isRegularFile(path3)) {
                        return null;
                     }

                     try (InputStream inputStream = Files.newInputStream(path3)) {
                        values5[index4] = NativeImage.read(inputStream);
                     }
                  }

                  PanoramaCapture.Data2 data24 = null;
                  Path path4 = path2.resolve("meta.json");
                  if (Files.isRegularFile(path4)) {
                     JsonObject asJsonObject = JsonParser.parseString(Files.readString(path4)).getAsJsonObject();
                     data24 = new PanoramaCapture.Data2(
                        asJsonObject.get("kind").getAsString(), asJsonObject.get("id").getAsString(), asJsonObject.get("name").getAsString(), asJsonObject.get("at").getAsLong()
                     );
                  }

                  return a_method184(values5, data24);
               } catch (Exception exception4) {
                  m.warn("MoreVisuals: the saved last frame could not be read: {}", exception4.toString());
                  return null;
               } finally {
                  NativeImage[] values6 = values5;
                  int length2 = values6.length;
                  int value5 = 0;

                  while (true) {
                     if (value5 >= length2) {
                        ;
                     } else {
                        NativeImage nativeImage3 = values6[value5];
                        if (nativeImage3 != null) {
                           nativeImage3.close();
                        }

                        value5++;
                     }
                  }
               }
            },
            TaskExecutors.a_method243()
         )
         .thenAcceptAsync(data5 -> {
            if (data5 != null) {
               if (k == null) {
                  c(data5);
               } else {
                  data5.cj();
               }
            }
         }, client3);
   }

   private static void b(Path path5, NativeImage[] values7, PanoramaCapture.@Nullable Data2 data25) {
      try {
         Files.createDirectories(path5);

         for (int index5 = 0; index5 < 6; index5++) {
            values7[index5].writeTo(path5.resolve("panorama_" + index5 + ".png"));
         }

         if (data25 != null) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("kind", data25.kind());
            jsonObject.addProperty("id", data25.id());
            jsonObject.addProperty("name", data25.name());
            jsonObject.addProperty("at", data25.at());
            Files.writeString(path5.resolve("meta.json"), jsonObject.toString());
         }
      } catch (IOException | RuntimeException exception5) {
         m.warn("MoreVisuals: could not save the last frame: {}", exception5.toString());
      } finally {
         NativeImage[] values8 = values7;
         int length3 = values8.length;
         int value6 = 0;

         while (true) {
            if (value6 >= length3) {
               ;
            } else {
               NativeImage nativeImage4 = values8[value6];
               if (nativeImage4 != null) {
                  nativeImage4.close();
               }

               value6++;
            }
         }
      }
   }

   public static PanoramaCapture.@Nullable Data2 b() {
      return a;
   }

   static @Nullable Identifier a_method185() {
      return e != null ? c : null;
   }

   static NativeImage a(NativeImage nativeImage5) {
      int value7 = nativeImage5.getWidth() / 2;
      int value8 = nativeImage5.getHeight() / 2;
      NativeImage nativeImage6 = new NativeImage(value7, value8, false);

      for (int index6 = 0; index6 < value8; index6++) {
         for (int index7 = 0; index7 < value7; index7++) {
            int colorArgb = nativeImage5.getColorArgb(2 * index7, 2 * index6);
            int colorArgb2 = nativeImage5.getColorArgb(2 * index7 + 1, 2 * index6);
            int colorArgb3 = nativeImage5.getColorArgb(2 * index7, 2 * index6 + 1);
            int colorArgb4 = nativeImage5.getColorArgb(2 * index7 + 1, 2 * index6 + 1);
            int value9 = 0;

            for (int index8 = 0; index8 < 32; index8 += 8) {
               int value10 = (colorArgb >>> index8 & 0xFF) + (colorArgb2 >>> index8 & 0xFF) + (colorArgb3 >>> index8 & 0xFF) + (colorArgb4 >>> index8 & 0xFF);
               value9 |= value10 + 2 >> 2 << index8;
            }

            nativeImage6.setColorArgb(index7, index6, value9);
         }
      }

      return nativeImage6;
   }

   private static void c(PanoramaCapture.Data data6) {
      GpuTexture gpuTexture;
      try {
         int width2 = data6.strips()[0].getWidth();
         GpuDevice device = RenderSystem.getDevice();
         gpuTexture = device.createTexture(() -> "MoreVisuals last frame", 21, TextureFormat.RGBA8, width2, width2, 6, 5);

         for (int index9 = 0; index9 < 5; index9++) {
            int value11 = width2 >> index9;

            for (int index10 = 0; index10 < 6; index10++) {
               device.createCommandEncoder().writeToTexture(gpuTexture, data6.strips()[index9], index9, index10, 0, 0, value11, value11, 0, index10 * value11);
            }
         }
      } catch (RuntimeException exception6) {
         data6.cj();
         throw exception6;
      }

      for (NativeImage nativeImage7 : data6.strips()) {
         nativeImage7.close();
      }

      if (k != null) {
         k.close();
      }

      if (f != null) {
         f.close();
      }

      f = gpuTexture;
      k = RenderSystem.getDevice().createTextureView(gpuTexture);
      NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(() -> "MoreVisuals last frame thumbnail", data6.front());
      MinecraftClient.getInstance().getTextureManager().registerTexture(c, nativeImageBackedTexture);
      e = nativeImageBackedTexture;
      a = data6.meta();
   }

   static @Nullable GpuTextureView a(MinecraftClient client4) {
      if (k == null && !ah) {
         bf(client4);
      }

      return k;
   }

   public static boolean bl() {
      return k != null;
   }

   static long a_method186() {
      return x == 0L ? -1L : System.currentTimeMillis() - x;
   }

   static PanoramaCapture.@Nullable Data2 a_method187() {
      return a;
   }

   private record Data(NativeImage[] strips, NativeImage front, PanoramaCapture.@Nullable Data2 meta) {
      void cj() {
         for (NativeImage nativeImage8 : this.strips) {
            if (nativeImage8 != null) {
               nativeImage8.close();
            }
         }

         this.front.close();
      }
   }

   public record Data2(String kind, String id, String name, long at) {
   }
}
