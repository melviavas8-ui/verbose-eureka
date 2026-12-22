package ru.morevisuals.cosmetics;

import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.feature.ShoulderParrotFeatureRenderer;
import net.minecraft.client.render.entity.feature.TridentRiptideFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.RotationAxis;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.render.world.EffectRenderLayers;
import ru.morevisuals.render.world.EffectGeometry;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.geometry.EffectColor;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public final class ModelsFeature extends Feature implements MvHooks.Models {
   SettingTypes.EnumSetting l;
   public static final String bl = "cosmetic.models";
   public static int q;
   SettingTypes.ColorChoiceSetting e;
   public int gb;
   public int ai;
   private SettingTypes.BooleanSetting cg;

   public ModelsFeature() {
      super(
         FeatureDescriptor.b("cosmetic.models")
            .a(FeatureCategory.COSMETICS)
            .a("user")
            .a(0, 0)
            .c("models", "model", "morph", "character", "модели", "модель", "облик", "персонаж", "превращение")
            .a()
      );
   }

   @Override
   public boolean armsTaken() {
      MinecraftClient instance = MinecraftClient.getInstance();
      return instance.player != null && !instance.player.isSpectator() && (Boolean)this.cg.a() && this.bo() && a((ModelsFeature.Mode)this.l.a(), "arm") != null;
   }

   public ModelsFeature.Mode a() {
      return (ModelsFeature.Mode)this.l.a();
   }

   @Override
   public void draw(LivingEntityRenderState livingEntityRenderState, EntityModel entityModel, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue) {
      if (entityModel instanceof PlayerEntityModel playerEntityModel) {
         RenderBudget.a(RenderBudget.b("cosmetic.models"), ProfilingStage.WORLD);

         try {
            CosmeticState cosmeticState = livingEntityRenderState instanceof PlayerEntityRenderState playerEntityRenderState ? a_method13(playerEntityRenderState) : null;
            ModelsFeature.Mode mode = cosmeticState != null ? cosmeticState.model() : (ModelsFeature.Mode)this.l.a();
            if (mode != null) {
               CosmeticRenderer.Data data = cosmeticState != null ? a_method14((PlayerEntityRenderState)livingEntityRenderState) : a(livingEntityRenderState.light, livingEntityRenderState.bodyYaw);
               CosmeticRenderer.Entry2 entry2 = CosmeticRenderer.Entry2.a();
               EffectGeometry effectGeometry = new EffectGeometry();
               int value = (cosmeticState != null ? cosmeticState.modelTint().by() : this.e.f()) & 16777215;
               if (cosmeticState != null) {
                  q++;
               }

               a(playerEntityModel, playerEntityModel.body, a(mode, "body"), matrices, entry2, value, data, effectGeometry, 1);
               a(playerEntityModel, playerEntityModel.head, a(mode, "head"), matrices, entry2, value, data, effectGeometry, 1);
               CosmeticRenderer cosmeticRenderer = a(mode, "arm");
               CosmeticRenderer cosmeticRenderer2 = a(mode, "leg");
               a(playerEntityModel, playerEntityModel.leftArm, cosmeticRenderer, matrices, entry2, value, data, effectGeometry, 1);
               a(playerEntityModel, playerEntityModel.rightArm, cosmeticRenderer, matrices, entry2, value, data, effectGeometry, -1);
               a(playerEntityModel, playerEntityModel.leftLeg, cosmeticRenderer2, matrices, entry2, value, data, effectGeometry, 1);
               a(playerEntityModel, playerEntityModel.rightLeg, cosmeticRenderer2, matrices, entry2, value, data, effectGeometry, -1);
               if (livingEntityRenderState.hurt && livingEntityRenderState.deathTime <= 0.0F) {
                  matrices.push();
                  playerEntityModel.getRootPart().applyTransform(matrices);
                  playerEntityModel.body.applyTransform(matrices);
                  matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
                  matrices.scale(1.0666666F, 1.0666666F, 1.0666666F);
                  effectGeometry.a(matrices.peek(), 0.0F, -0.29999998F, 0.0F, 0.95F, EffectRenderLayers.c(16722474, 0.42F), 0, 0.0F);
                  matrices.pop();
               }

               if (!entry2.dk()) {
                  orderedRenderCommandQueue.submitCustom(new MatrixStack(), CosmeticRenderer.d_recovered2, (entry, vertexConsumer) -> entry2.b(vertexConsumer));
               }

               if (!effectGeometry.az()) {
                  orderedRenderCommandQueue.submitCustom(new MatrixStack(), EffectRenderLayers.a, (entry3, vertexConsumer2) -> effectGeometry.c(vertexConsumer2));
               }

               this.gb++;
               return;
            }
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("cosmetic.models", exception);
            return;
         } finally {
            RenderBudget.ht();
         }
      }
   }

   private static void a(
      PlayerEntityModel playerEntityModel2,
      ModelPart modelPart,
      @Nullable CosmeticRenderer cosmeticRenderer3,
      MatrixStack matrices2,
      CosmeticRenderer.Handler handler,
      int value2,
      CosmeticRenderer.Data data2,
      EffectGeometry effectGeometry2,
      int value3
   ) {
      if (cosmeticRenderer3 != null && modelPart.visible) {
         matrices2.push();
         playerEntityModel2.getRootPart().applyTransform(matrices2);
         modelPart.applyTransform(matrices2);
         matrices2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
         matrices2.scale(1.0666666F, 1.0666666F, 1.0666666F);
         if (value3 < 0) {
            matrices2.scale(-1.0F, 1.0F, 1.0F);
         }

         cosmeticRenderer3.a(matrices2, handler, value2, data2, effectGeometry2);
         matrices2.pop();
      }
   }

   private static @Nullable CosmeticState a_method13(PlayerEntityRenderState playerEntityRenderState2) {
      MinecraftClient instance2 = MinecraftClient.getInstance();
      if (instance2.world != null && instance2.player != null && playerEntityRenderState2.id != instance2.player.getId()) {
         CosmeticState cosmeticState2 = CosmeticStateCache.a_method3(instance2.world.getEntityById(playerEntityRenderState2.id));
         return cosmeticState2 != null && cosmeticState2.model() != null && a(cosmeticState2.model(), "body") != null ? cosmeticState2 : null;
      } else {
         return null;
      }
   }

   @Override
   public boolean keeps(FeatureRenderer featureRenderer) {
      return featureRenderer instanceof HeldItemFeatureRenderer
         || featureRenderer instanceof ElytraFeatureRenderer
         || featureRenderer instanceof ShoulderParrotFeatureRenderer
         || featureRenderer instanceof TridentRiptideFeatureRenderer;
   }

   private boolean bo() {
      return ClientRuntime.a_method249().c("cosmetic.models") && a((ModelsFeature.Mode)this.l.a(), "body") != null;
   }

   @Override
   public boolean arm(ModelPart modelPart2, MatrixStack matrices3, OrderedRenderCommandQueue orderedRenderCommandQueue2, int value4, boolean enabled) {
      if (!this.armsTaken()) {
         return false;
      }

      CosmeticRenderer cosmeticRenderer4 = a((ModelsFeature.Mode)this.l.a(), "arm");
      if (cosmeticRenderer4 == null) {
         return false;
      }

      RenderBudget.a(RenderBudget.b("cosmetic.models"), ProfilingStage.WORLD);

      try {
         ClientPlayerEntity player2 = MinecraftClient.getInstance().player;
         CosmeticRenderer.Data data3 = a(value4, player2 == null ? 0.0F : player2.bodyYaw);
         CosmeticRenderer.Entry2 entry22 = CosmeticRenderer.Entry2.a();
         EffectGeometry effectGeometry3 = new EffectGeometry();
         matrices3.push();
         modelPart2.applyTransform(matrices3);
         matrices3.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
         matrices3.scale(1.0666666F, 1.0666666F, 1.0666666F);
         if (enabled) {
            matrices3.scale(-1.0F, 1.0F, 1.0F);
         }

         cosmeticRenderer4.a(matrices3, entry22, this.e.f() & 16777215, data3, effectGeometry3);
         matrices3.pop();
         if (!entry22.dk()) {
            orderedRenderCommandQueue2.submitCustom(new MatrixStack(), CosmeticRenderer.d_recovered2, (entry4, vertexConsumer3) -> entry22.b(vertexConsumer3));
         }

         if (!effectGeometry3.az()) {
            orderedRenderCommandQueue2.submitCustom(new MatrixStack(), EffectRenderLayers.a, (entry5, vertexConsumer4) -> effectGeometry3.c(vertexConsumer4));
         }

         this.ai++;
         return true;
      } catch (RuntimeException exception2) {
         ClientRuntime.a_method249().a("cosmetic.models", exception2);
         return false;
      } finally {
         RenderBudget.ht();
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      bf();
      CosmeticRenderer.iq();
      subscriptions.a(ClientTickChannel.a, client2 -> CosmeticRenderer.iq());
   }

   public static void a(ModelsFeature.Mode mode2, MatrixStack matrices4, CosmeticRenderer.Handler handler2, int value5, CosmeticRenderer.Data data4, EffectGeometry effectGeometry4) {
      float amount = 0.05859375F;
      matrices4.push();
      matrices4.translate(0.0F, 24.0F * amount, 0.0F);
      a(a(mode2, "body"), matrices4, handler2, value5, data4, effectGeometry4, 0.0F, 0.0F, 1, 0.0F);
      a(a(mode2, "head"), matrices4, handler2, value5, data4, effectGeometry4, 0.0F, 0.0F, 1, 0.0F);

      for (int index = -1; index <= 1; index += 2) {
         a(a(mode2, "arm"), matrices4, handler2, value5, data4, effectGeometry4, index * 5.0F * amount, -2.0F * amount, index, 0.0F);
         a(a(mode2, "leg"), matrices4, handler2, value5, data4, effectGeometry4, index * 1.9F * amount, -12.0F * amount, index, 0.0F);
      }

      matrices4.pop();
   }

   public static @Nullable CosmeticRenderer a(ModelsFeature.Mode mode3, String text) {
      return CosmeticRenderer.a_method27("models/" + mode3.name().toLowerCase(Locale.ROOT) + "_" + text);
   }

   private static CosmeticRenderer.Data a_method14(PlayerEntityRenderState playerEntityRenderState3) {
      MinecraftClient instance3 = MinecraftClient.getInstance();
      Entity entity2 = instance3.world == null ? null : instance3.world.getEntityById(playerEntityRenderState3.id);
      WingAnimation wingAnimation = HatFeature.a();
      if (entity2 != null) {
         CosmeticStateCache.Entry entry6 = CosmeticStateCache.a_method4(entity2);
         entry6.a.a(entity2, playerEntityRenderState3.bodyYaw);
         wingAnimation = entry6.a;
      }

      return new CosmeticRenderer.Data(wingAnimation, HatFeature.s(), 0.0F, 0.0F, CosmeticLayers.k(playerEntityRenderState3.light));
   }

   private static CosmeticRenderer.Data a(int value6, float amount2) {
      ClientPlayerEntity player3 = MinecraftClient.getInstance().player;
      float amount3 = HatFeature.s();
      WingAnimation wingAnimation2 = player3 != null ? WingAnimation.a(player3, amount2) : HatFeature.a();
      return new CosmeticRenderer.Data(wingAnimation2, amount3, 0.0F, 0.0F, CosmeticLayers.k(value6));
   }

   @Override
   public boolean wants(LivingEntityRenderState livingEntityRenderState2) {
      if (livingEntityRenderState2 instanceof PlayerEntityRenderState playerEntityRenderState4 && !playerEntityRenderState4.spectator && !playerEntityRenderState4.invisible) {
         ClientPlayerEntity player4 = MinecraftClient.getInstance().player;
         if (player4 == null) {
            return false;
         } else {
            return playerEntityRenderState4.id == player4.getId() ? this.bo() : a_method13(playerEntityRenderState4) != null;
         }
      } else {
         return false;
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.l = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".form", ModelsFeature.Mode.class, ModelsFeature.Mode.ROBOT));
      this.e = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.cg = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hand", true));
   }

   public static float @Nullable [] g() {
      if (ClientRuntime.a_method249().b("cosmetic.models") instanceof ModelsFeature modelsFeature && modelsFeature.armsTaken()) {
         return switch ((ModelsFeature.Mode)modelsFeature.l.a()) {
            case ROBOT -> new float[]{0.0F, 9.949999F};
            case ALIEN -> new float[]{0.0F, 10.200001F};
            default -> null;
         };
      } else {
         return null;
      }
   }

   private static void a(
      @Nullable CosmeticRenderer cosmeticRenderer5,
      MatrixStack matrices5,
      CosmeticRenderer.Handler handler3,
      int value7,
      CosmeticRenderer.Data data5,
      EffectGeometry effectGeometry5,
      float amount4,
      float amount5,
      int value8,
      float amount6
   ) {
      if (cosmeticRenderer5 != null) {
         matrices5.push();
         matrices5.translate(amount4, amount5, 0.0F);
         if (amount6 != 0.0F) {
            matrices5.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(amount6));
         }

         if (value8 < 0) {
            matrices5.scale(-1.0F, 1.0F, 1.0F);
         }

         cosmeticRenderer5.a(matrices5, handler3, value7, data5, effectGeometry5);
         matrices5.pop();
      }
   }

   public static void bf() {
      if (ClientRuntime.a_method249().b("cosmetic.models") instanceof ModelsFeature modelsFeature2 && MvHooks.models != modelsFeature2) {
         MvHooks.models = modelsFeature2;
      }
   }

   public enum Mode {
      ROBOT,
      BEAR,
      FOX,
      ALIEN,
      IFRIT;
   }
}
