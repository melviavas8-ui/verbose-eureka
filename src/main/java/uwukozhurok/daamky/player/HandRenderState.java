package uwukozhurok.daamky.player;

import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndExtraction;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.loader.QjangleHooks;

public final class HandRenderState {
   private static boolean ax;
   static boolean dp = true;
   public static final Matrix4f e = new Matrix4f();
   public static final Matrix4f d = new Matrix4f();
   public static Vec3 k = Vec3.ZERO;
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
         Window window = Minecraft.getInstance().getWindow();
         float amount2 = (float)window.getWidth() / Math.max(1, window.getHeight());
         amount = amount2 / lo;
         if (Math.abs(amount - 1.0F) > 0.001F) {
            matrix4f.m00(matrix4f.m00() * amount);
         } else {
            amount = 1.0F;
         }
      }

      QjangleHooks.stretchX = amount;
      QjangleHooks.handStretch = dp ? amount : 1.0F;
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
         QjangleHooks.projection = HandRenderState::a;
         WorldRenderEvents.END_EXTRACTION.register((EndExtraction)worldExtractionContext -> {
            d.set(worldExtractionContext.viewMatrix());
            k = worldExtractionContext.camera().position();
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
      QjangleHooks.beforeHand = () -> {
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
