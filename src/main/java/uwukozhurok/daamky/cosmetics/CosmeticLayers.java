package uwukozhurok.daamky.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.slf4j.LoggerFactory;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.render.world.EffectRenderLayers;
import uwukozhurok.daamky.render.world.EffectGeometry;
import uwukozhurok.daamky.render.model.WorldModelRenderer;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public final class CosmeticLayers {
   static final float bb = 0.21375002F;
   static final float dg = -0.10625001F;
   static final float lb = 1.0666666F;
   static float bn = 1.0F;
   static final float ep = 0.46875F;
   public static int xf;
   private static boolean fl;
   private static final Set w = new HashSet();
   static CosmeticRenderer.Entry2 a;
   public static int jv;

   private CosmeticLayers() {
   }

   private static void a(PlayerModel playerEntityModel, PoseStack matrices, SubmitNodeCollector orderedRenderCommandQueue, int value, AvatarRenderState playerEntityRenderState) {
      Minecraft instance = Minecraft.getInstance();
      LocalPlayer player2 = instance.player;
      if (player2 != null && instance.level != null) {
         boolean enabled = playerEntityRenderState.id == player2.getId();
         Entity entity2 = enabled ? player2 : instance.level.getEntity(playerEntityRenderState.id);
         CosmeticState cosmeticState = CosmeticStateCache.a_method3(entity2);
         if (entity2 != null && cosmeticState != null && cosmeticState.bx()) {
            FeatureRegistry featureRegistry = ClientRuntime.a_method249();
            HatFeature hatFeature = cosmeticState.hat() != null && featureRegistry.b("cosmetic.hat") instanceof HatFeature hatFeature2 ? hatFeature2 : null;
            AccessoriesFeature accessoriesFeature;
            AccessoriesFeature accessoriesFeature2 = accessoriesFeature = cosmeticState.bf() && featureRegistry.b("cosmetic.accessories") instanceof AccessoriesFeature accessoriesFeature3 ? accessoriesFeature3 : null;
            WingsFeature wingsFeature;
            WingsFeature wingsFeature2 = wingsFeature = cosmeticState.wings() != null && featureRegistry.b("cosmetic.wings") instanceof WingsFeature wingsFeature3 ? wingsFeature3 : null;
            if (hatFeature != null || accessoriesFeature != null || wingsFeature != null) {
               CosmeticStateCache.Entry entry = CosmeticStateCache.a_method4(entity2);
               WingAnimation wingAnimation = enabled ? WingAnimation.a(player2, playerEntityRenderState.bodyRot) : entry.a;
               if (!enabled) {
                  entry.a.a(entity2, playerEntityRenderState.bodyRot);
               }

               float amount = HatFeature.s();
               EffectGeometry effectGeometry = new EffectGeometry();
               WorldModelRenderer worldModelRenderer = WorldModelRenderer.a(matrices, k(value));
               worldModelRenderer.b(amount);
               CosmeticRenderer.Entry2 entry2 = CosmeticRenderer.Entry2.a();
               a = entry2;
               bn = k(value);

               try {
                  if (hatFeature != null) {
                     a(hatFeature.featureId(), enabled, () -> hatFeature.a(playerEntityModel, worldModelRenderer, effectGeometry, playerEntityRenderState, wingAnimation, amount, cosmeticState));
                  }

                  if (accessoriesFeature != null) {
                     a(accessoriesFeature.featureId(), enabled, () -> accessoriesFeature.b(playerEntityModel, worldModelRenderer, effectGeometry, playerEntityRenderState, wingAnimation, amount, cosmeticState));
                  }

                  if (wingsFeature != null) {
                     a(wingsFeature.featureId(), enabled, () -> wingsFeature.a(playerEntityModel, worldModelRenderer, effectGeometry, playerEntityRenderState, wingAnimation, cosmeticState, entity2, entry));
                  }
               } finally {
                  a = null;
               }

               if (!worldModelRenderer.e()) {
                  orderedRenderCommandQueue.submitCustomGeometry(new PoseStack(), WorldModelRenderer.b_recovered2, (entry3, vertexConsumer) -> worldModelRenderer.a(vertexConsumer));
               }

               if (!entry2.dk()) {
                  orderedRenderCommandQueue.submitCustomGeometry(new PoseStack(), CosmeticRenderer.d_recovered2, (entry4, vertexConsumer2) -> entry2.b(vertexConsumer2));
               }

               if (!effectGeometry.az()) {
                  orderedRenderCommandQueue.submitCustomGeometry(new PoseStack(), EffectRenderLayers.a, (entry5, vertexConsumer3) -> effectGeometry.c(vertexConsumer3));
               }

               xf++;
               if (!enabled) {
                  jv++;
               }
            }
         }
      }
   }

   static float[][] a(float amount2, float amount3, float amount4, int value2) {
      amount4 = Math.min(amount4, Math.min(amount2, amount3));
      float amount5 = amount2 - amount4;
      float amount6 = amount3 - amount4;
      float amount7 = 2.0F * amount5;
      float amount8 = 2.0F * amount6;
      float amount9 = 1.5707963F * amount4;
      float amount10 = 2.0F * amount7 + 2.0F * amount8 + 4.0F * amount9;
      float[] values = new float[]{amount7, amount9, amount8, amount9, amount7, amount9, amount8, amount9};
      float[][] values2 = new float[value2][];

      for (int index = 0; index < value2; index++) {
         float amount11 = (amount10 * index / value2 + amount7 * 0.5F) % amount10;

         int value3;
         for (value3 = 0; value3 < 7 && amount11 >= values[value3]; value3++) {
            amount11 -= values[value3];
         }

         float amount12 = amount4 > 1.0E-6F ? amount11 / amount4 : 0.0F;
         float amount13;
         float amount14;
         switch (value3) {
            case 0:
               amount13 = -amount5 + amount11;
               amount14 = -amount3;
               break;
            case 1:
               amount13 = amount5 + amount4 * Mth.sin(amount12);
               amount14 = -amount6 - amount4 * Mth.cos(amount12);
               break;
            case 2:
               amount13 = amount2;
               amount14 = -amount6 + amount11;
               break;
            case 3:
               amount13 = amount5 + amount4 * Mth.cos(amount12);
               amount14 = amount6 + amount4 * Mth.sin(amount12);
               break;
            case 4:
               amount13 = amount5 - amount11;
               amount14 = amount3;
               break;
            case 5:
               amount13 = -amount5 - amount4 * Mth.sin(amount12);
               amount14 = amount6 + amount4 * Mth.cos(amount12);
               break;
            case 6:
               amount13 = -amount2;
               amount14 = amount6 - amount11;
               break;
            default:
               amount13 = -amount5 - amount4 * Mth.cos(amount12);
               amount14 = -amount6 - amount4 * Mth.sin(amount12);
         }

         values2[index] = new float[]{amount13, amount14};
      }

      return values2;
   }

   static void b(PlayerModel playerEntityModel2, PoseStack matrices2) {
      playerEntityModel2.root().translateAndRotate(matrices2);
      playerEntityModel2.head.translateAndRotate(matrices2);
      matrices2.mulPose(Axis.XP.rotationDegrees(180.0F));
      matrices2.scale(1.0666666F, 1.0666666F, 1.0666666F);
   }

   static float[][] a(float amount15, float amount16, int value4) {
      return a(amount15, amount15, amount16, value4);
   }

   static void a(PlayerModel playerEntityModel3, PoseStack matrices3) {
      playerEntityModel3.root().translateAndRotate(matrices3);
      playerEntityModel3.body.translateAndRotate(matrices3);
      matrices3.mulPose(Axis.XP.rotationDegrees(180.0F));
      matrices3.scale(1.0666666F, 1.0666666F, 1.0666666F);
   }

   private static void a(String text, boolean enabled2, Runnable runnable) {
      if (enabled2 || !w.contains(text)) {
         RenderBudget.a(RenderBudget.b(text), ProfilingStage.WORLD);

         try {
            runnable.run();
         } catch (RuntimeException exception) {
            if (enabled2) {
               ClientRuntime.a_method249().a(text, exception);
            } else if (w.add(text)) {
               LoggerFactory.getLogger("Daamky").warn("Daamky: {} of another player failed to draw", text, exception);
            }
         } finally {
            RenderBudget.ht();
         }
      }
   }

   static void bd() {
      if (!fl) {
         fl = true;
         QjangleHooks.cosmetics = CosmeticLayers::a;
      }
   }

   static float k(int value5) {
      Minecraft instance2 = Minecraft.getInstance();
      int value6 = instance2.level == null ? 0 : instance2.level.getSkyDarken();
      int value7 = Math.max(0, LightTexture.sky(value5) - value6);
      return Math.max(LightTexture.block(value5), value7) / 15.0F;
   }
}
