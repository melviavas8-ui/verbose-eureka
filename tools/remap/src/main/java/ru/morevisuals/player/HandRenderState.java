package ru.morevisuals.player;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndExtraction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.loader.MvHooks;

public final class HandRenderState {
   private static boolean ax;
   static boolean dp = true;
   public static final Matrix4f e = new Matrix4f();
   public static final Matrix4f d = new Matrix4f();
   public static Vec3d k = Vec3d.ZERO;
   private static Runnable b = () -> {};
   private static Runnable a = () -> {};
   private static Runnable h = () -> {};
   static float lo;
   public static long bq;

   public static void g(@Nullable Runnable runnable) {
      b = runnable == null ? () -> {} : runnable;
      ff();
   }

   private static Matrix4f a(Matrix4f matrix4f) {
      float amount = 1.0F;
      if (lo > 0.0F) {
         Window window = MinecraftClient.getInstance().getWindow();
         float amount2 = (float)window.getFramebufferWidth() / Math.max(1, window.getFramebufferHeight());
         amount = amount2 / lo;
         if (Math.abs(amount - 1.0F) > 0.001F) {
            matrix4f.m00(matrix4f.m00() * amount);
         } else {
            amount = 1.0F;
         }
      }

      MvHooks.stretchX = amount;
      MvHooks.handStretch = dp ? amount : 1.0F;
      e.set(matrix4f);
      return matrix4f;
   }

   static void b(@Nullable Runnable runnable2) {
      h = runnable2 == null ? () -> {} : runnable2;
      ff();
   }

   public static void ce() {
      if (!ax) {
         ax = true;
         MvHooks.projection = HandRenderState::a;
         WorldRenderEvents.END_EXTRACTION.register((EndExtraction)worldExtractionContext -> {
            d.set(worldExtractionContext.viewMatrix());
            k = worldExtractionContext.camera().getCameraPos();
            bq++;
         });
      }
   }

   private HandRenderState() {
   }

   private static void ff() {
      Runnable runnable3 = b;
      Runnable runnable4 = a;
      Runnable runnable5 = h;
      MvHooks.beforeHand = () -> {
         runnable3.run();
         runnable4.run();
         runnable5.run();
      };
   }

   public static void n(@Nullable Runnable runnable6) {
      a = runnable6 == null ? () -> {} : runnable6;
      ff();
   }
}
