package ru.morevisuals.cosmetics;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.render.world.EffectRenderLayers;
import ru.morevisuals.render.world.LightCache;
import ru.morevisuals.render.world.EffectGeometry;
import ru.morevisuals.render.model.WorldModelRenderer;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.geometry.EffectColor;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;
import ru.morevisuals.player.HandRenderState;

public final class AccessoriesFeature extends Feature {
   public static final String fb = "cosmetic.accessories";
   private static final int sg = -722689;
   public int o;
   static final float kk = 0.70299995F;
   SettingTypes.EnumSetting e;
   private long ec;
   private static final int kq = -2052530;
   SettingTypes.BooleanSetting cp;
   public int hg;
   private static final float dv = 0.3F;
   private static final float tl = -0.029999997F;
   private static final int jj = -15986922;
   private static final float je = 0.30199996F;
   private static final float hf = 0.05F;
   SettingTypes.EnumSetting ar;
   public int qv;
   static final float pd = 0.5860001F;
   SettingTypes.EnumSetting j;
   SettingTypes.BooleanSetting bf;
   static final float pa = 0.08799999F;
   public int bb;
   public int pr;
   static final float rp = 0.117000006F;
   SettingTypes.ColorChoiceSetting b;
   private static final float tq = 0.25500003F;
   SettingTypes.EnumSetting ai;

   public AccessoriesFeature() {
      super(
         FeatureDescriptor.b("cosmetic.accessories")
            .a(FeatureCategory.COSMETICS)
            .a("hat")
            .a(0, 0)
            .c(
               "accessories",
               "glasses",
               "mask",
               "backpack",
               "gloves",
               "boots",
               "аксессуары",
               "очки",
               "маска",
               "визор",
               "рюкзак",
               "ножны",
               "кицунэ",
               "монокль",
               "бандана",
               "колчан",
               "ранец",
               "хвост",
               "шарф",
               "перчатки",
               "наручи",
               "сапоги",
               "кроссовки",
               "обувь"
            )
            .a()
      );
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.e = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".face", AccessoriesFeature.Mode3.class, AccessoriesFeature.Mode3.VISOR));
      this.j = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".back", AccessoriesFeature.Mode2.class, AccessoriesFeature.Mode2.PACK));
      this.ai = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".hands", AccessoriesFeature.Mode.class, AccessoriesFeature.Mode.NONE));
      this.ar = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".feet", AccessoriesFeature.Mode4.class, AccessoriesFeature.Mode4.NONE));
      this.b = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.bf = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".helmet", true));
      this.cp = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hd", true));
   }

   public static @Nullable CosmeticRenderer a(String text, Enum result) {
      if (result.name().equals("NONE")) {
         return null;
      } else {
         return a(result) && ClientRuntime.a_method249().b("cosmetic.accessories") instanceof AccessoriesFeature accessoriesFeature && accessoriesFeature.cp != null && !accessoriesFeature.cp.a()
            ? null
            : CosmeticRenderer.a_method27(text + "/" + result.name().toLowerCase(Locale.ROOT));
      }
   }

   static boolean a(Enum result2) {
      return switch (result2) {
         case AccessoriesFeature.Mode3 mode3 -> mode3.ordinal() <= AccessoriesFeature.Mode3.GOGGLES.ordinal();
         case AccessoriesFeature.Mode2 mode2 -> mode2.ordinal() <= AccessoriesFeature.Mode2.SCARF.ordinal();
         case AccessoriesFeature.Mode mode -> mode.ordinal() <= AccessoriesFeature.Mode.CIRCUIT.ordinal();
         case AccessoriesFeature.Mode4 mode4 -> mode4.ordinal() <= AccessoriesFeature.Mode4.BLAZE.ordinal();
         default -> false;
      };
   }

   static void a(MatrixStack matrices, int value, boolean enabled) {
      if (value < 0) {
         matrices.scale(-1.0F, 1.0F, 1.0F);
      }

      if (enabled) {
         matrices.translate(-0.0146484375F, 0.0F, 0.0F);
         matrices.scale(0.75F, 1.0F, 1.0F);
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      CosmeticLayers.bd();
      MvHooks.handWear = this::a;
      subscriptions.a(ClientTickChannel.a, client2 -> CosmeticRenderer.iq());
   }

   @Override
   protected void ah() {
      MvHooks.handWear = null;
   }

   void b(PlayerEntityModel playerEntityModel, WorldModelRenderer worldModelRenderer, EffectGeometry effectGeometry, PlayerEntityRenderState playerEntityRenderState, WingAnimation wingAnimation, float amount, CosmeticState cosmeticState) {
      MatrixStack matrices2 = worldModelRenderer.a_method286();
      int value2 = 0xFF000000 | cosmeticState.accTint().by();
      AccessoriesFeature.Mode3 mode32 = cosmeticState.face();
      boolean enabled2 = (!playerEntityRenderState.equippedHeadStack.isEmpty() || playerEntityRenderState.wearingSkullType != null) && cosmeticState.accHelmet();
      CosmeticRenderer.Data data = new CosmeticRenderer.Data(wingAnimation, amount, 0.0F, 0.0F, CosmeticLayers.bn);
      if (mode32 != AccessoriesFeature.Mode3.NONE && !enabled2) {
         matrices2.push();
         CosmeticLayers.b(playerEntityModel, matrices2);
         CosmeticRenderer cosmeticRenderer = a("face", mode32);
         if (cosmeticRenderer != null && CosmeticLayers.a != null) {
            cosmeticRenderer.a(matrices2, CosmeticLayers.a, value2 & 16777215, data, effectGeometry);
         } else {
            matrices2.translate(0.0F, 0.21375002F, 0.0F);
            a(mode32, worldModelRenderer, effectGeometry, value2, amount, wingAnimation);
         }

         matrices2.pop();
         this.qv++;
      }

      AccessoriesFeature.Mode2 mode22 = cosmeticState.back();
      boolean enabled3 = playerEntityRenderState.equippedChestStack.isOf(Items.ELYTRA) || cosmeticState.wings() != null;
      if (mode22 != AccessoriesFeature.Mode2.NONE
         && (
            !enabled3
               || mode22 == AccessoriesFeature.Mode2.TAIL
               || mode22 == AccessoriesFeature.Mode2.SCARF
               || mode22 == AccessoriesFeature.Mode2.BALLOON
               || mode22 == AccessoriesFeature.Mode2.SPIRIT
               || mode22 == AccessoriesFeature.Mode2.AURA
         )) {
         matrices2.push();
         CosmeticLayers.a(playerEntityModel, matrices2);
         CosmeticRenderer cosmeticRenderer2 = a("back", mode22);
         if (cosmeticRenderer2 != null && CosmeticLayers.a != null) {
            cosmeticRenderer2.a(matrices2, CosmeticLayers.a, value2 & 16777215, data, effectGeometry);
         }

         matrices2.translate(0.0F, -0.10625001F, -0.15999998F);
         if (cosmeticRenderer2 == null || CosmeticLayers.a == null) {
            a(mode22, worldModelRenderer, effectGeometry, value2, amount, wingAnimation);
         }

         if (mode22 == AccessoriesFeature.Mode2.JETPACK && a(wingAnimation) > 0.55F) {
            for (int index = -1; index <= 1; index += 2) {
               this.a(matrices2, index * 0.10999999F, -0.45999998F, -0.07000001F, 16756816, 1);
            }
         }

         matrices2.pop();
         this.o++;
      }

      boolean enabled4 = playerEntityRenderState.skinTextures.model() == PlayerSkinType.SLIM;
      AccessoriesFeature.Mode mode5 = cosmeticState.hands();
      if (mode5 != AccessoriesFeature.Mode.NONE) {
         for (int index2 = -1; index2 <= 1; index2 += 2) {
            matrices2.push();
            playerEntityModel.getRootPart().applyTransform(matrices2);
            (index2 < 0 ? playerEntityModel.rightArm : playerEntityModel.leftArm).applyTransform(matrices2);
            matrices2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
            matrices2.scale(1.0666666F, 1.0666666F, 1.0666666F);
            CosmeticRenderer cosmeticRenderer3 = a("hands", mode5);
            if (cosmeticRenderer3 != null && CosmeticLayers.a != null) {
               a(matrices2, index2, enabled4);
               cosmeticRenderer3.a(matrices2, CosmeticLayers.a, value2 & 16777215, data, effectGeometry);
            } else {
               a(mode5, worldModelRenderer, effectGeometry, value2, amount, wingAnimation, index2, enabled4);
            }

            matrices2.pop();
         }

         this.bb++;
      }

      AccessoriesFeature.Mode4 mode42 = cosmeticState.feet();
      if (mode42 != AccessoriesFeature.Mode4.NONE) {
         for (int index3 = -1; index3 <= 1; index3 += 2) {
            matrices2.push();
            playerEntityModel.getRootPart().applyTransform(matrices2);
            (index3 < 0 ? playerEntityModel.rightLeg : playerEntityModel.leftLeg).applyTransform(matrices2);
            matrices2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
            matrices2.scale(1.0666666F, 1.0666666F, 1.0666666F);
            CosmeticRenderer cosmeticRenderer4 = a("feet", mode42);
            if (cosmeticRenderer4 != null && CosmeticLayers.a != null) {
               matrices2.push();
               a(matrices2, index3, false);
               cosmeticRenderer4.a(matrices2, CosmeticLayers.a, value2 & 16777215, data, effectGeometry);
               matrices2.pop();
            } else {
               a(mode42, worldModelRenderer, effectGeometry, value2, amount, wingAnimation, index3);
            }

            if (mode42 == AccessoriesFeature.Mode4.BLAZE && wingAnimation.ju > 2.5F) {
               this.a(matrices2, 0.0F, -0.6830001F, 0.05F, 16747066, 1);
            }

            matrices2.pop();
         }

         this.hg++;
      }
   }

   private void a(ModelPart modelPart, MatrixStack matrices3, OrderedRenderCommandQueue orderedRenderCommandQueue, int value3, boolean enabled5) {
      AccessoriesFeature.Mode mode6 = (AccessoriesFeature.Mode)this.ai.a();
      MinecraftClient instance = MinecraftClient.getInstance();
      if (mode6 != AccessoriesFeature.Mode.NONE && instance.player != null) {
         RenderBudget.a(RenderBudget.b("cosmetic.accessories"), ProfilingStage.WORLD);

         try {
            float amount2 = HatFeature.s();
            matrices3.push();
            modelPart.applyTransform(matrices3);
            matrices3.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
            matrices3.scale(1.0666666F, 1.0666666F, 1.0666666F);
            EffectGeometry effectGeometry2 = new EffectGeometry();
            WorldModelRenderer worldModelRenderer2 = WorldModelRenderer.a(matrices3, CosmeticLayers.k(value3));
            worldModelRenderer2.b(amount2);
            WingAnimation wingAnimation2 = WingAnimation.a(instance.player, instance.player.bodyYaw);
            boolean enabled6 = instance.player.getSkin().model() == PlayerSkinType.SLIM;
            CosmeticRenderer cosmeticRenderer5 = a("hands", mode6);
            CosmeticRenderer.Entry2 entry2 = CosmeticRenderer.Entry2.a();
            if (cosmeticRenderer5 != null) {
               a(matrices3, enabled5 ? -1 : 1, enabled6);
               cosmeticRenderer5.a(matrices3, entry2, this.b.f() & 16777215, new CosmeticRenderer.Data(wingAnimation2, amount2, 0.0F, 0.0F, CosmeticLayers.k(value3)), effectGeometry2);
            } else {
               a(mode6, worldModelRenderer2, effectGeometry2, 0xFF000000 | this.b.f(), amount2, wingAnimation2, enabled5 ? -1 : 1, enabled6);
            }

            matrices3.pop();
            if (!entry2.dk()) {
               orderedRenderCommandQueue.submitCustom(new MatrixStack(), CosmeticRenderer.d_recovered2, (entry, vertexConsumer) -> entry2.b(vertexConsumer));
            }

            if (!worldModelRenderer2.e()) {
               orderedRenderCommandQueue.submitCustom(new MatrixStack(), WorldModelRenderer.b_recovered2, (entry3, vertexConsumer2) -> worldModelRenderer2.a(vertexConsumer2));
            }

            if (!effectGeometry2.az()) {
               orderedRenderCommandQueue.submitCustom(new MatrixStack(), EffectRenderLayers.a, (entry4, vertexConsumer3) -> effectGeometry2.c(vertexConsumer3));
            }

            this.pr++;
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("cosmetic.accessories", exception);
         } finally {
            RenderBudget.ht();
         }
      }
   }

   private void a(MatrixStack matrices4, float amount3, float amount4, float amount5, int value4, int value5) {
      if (RenderSystem.getProjectionType() != ProjectionType.ORTHOGRAPHIC) {
         long timestamp = System.nanoTime();
         if (timestamp - this.ec >= 45000000L) {
            this.ec = timestamp;
            Vector3f vector3f = matrices4.peek().getPositionMatrix().transformPosition(amount3, amount4, amount5, new Vector3f());
            Vec3d vec3d = HandRenderState.k;
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();

            for (int index4 = 0; index4 < value5; index4++) {
               LightCache.a(
                  15,
                  vec3d.x + vector3f.x + (threadLocalRandom.nextDouble() - 0.5) * 0.14999999999999997,
                  vec3d.y + vector3f.y + 0.05000000000000001,
                  vec3d.z + vector3f.z + (threadLocalRandom.nextDouble() - 0.5) * 0.14999999999999997,
                  (threadLocalRandom.nextDouble() - 0.5) * 0.4000000000000001,
                  0.6000000000000001 + threadLocalRandom.nextDouble() * 0.6000000000000001,
                  (threadLocalRandom.nextDouble() - 0.5) * 0.4000000000000001,
                  0.025000002F + threadLocalRandom.nextFloat() * 0.02F,
                  0.5F + threadLocalRandom.nextFloat() * 0.4F,
                  value4,
                  -0.59999996F,
                  0.4F,
                  8
               );
            }
         }
      }
   }

   public static void a(AccessoriesFeature.Mode3 mode33, WorldModelRenderer worldModelRenderer3, EffectGeometry effectGeometry3, int value6, float amount6, WingAnimation wingAnimation3) {
      switch (mode33) {
         case VISOR:
            n(worldModelRenderer3, effectGeometry3, value6, amount6);
            break;
         case ROUND:
            i(worldModelRenderer3, effectGeometry3, value6, amount6);
            break;
         case MASK:
            f(worldModelRenderer3, effectGeometry3, value6, amount6);
            break;
         case NEON:
            q(worldModelRenderer3, effectGeometry3, value6, amount6);
            break;
         case KITSUNE:
            k(worldModelRenderer3, effectGeometry3, value6, amount6, wingAnimation3);
            break;
         case MASQUERADE:
            l(worldModelRenderer3, effectGeometry3, value6, amount6, wingAnimation3);
            break;
         case MONOCLE:
            i(worldModelRenderer3, effectGeometry3, value6, amount6, wingAnimation3);
            break;
         case BANDANA:
            g(worldModelRenderer3, effectGeometry3, value6, amount6, wingAnimation3);
            break;
         case HEARTS:
            d(worldModelRenderer3, effectGeometry3, value6, amount6);
            break;
         case GOGGLES:
            p(worldModelRenderer3, effectGeometry3, value6, amount6);
      }
   }

   public static void a(AccessoriesFeature.Mode2 mode23, WorldModelRenderer worldModelRenderer4, EffectGeometry effectGeometry4, int value7, float amount7, WingAnimation wingAnimation4) {
      float[] values = wingAnimation4.b(1.0F);
      float amount8 = values[1] * 0.8F + values[0] * 0.3F;
      switch (mode23) {
         case PACK:
            c(worldModelRenderer4, effectGeometry4, value7, amount7, amount8);
            break;
         case SHEATH:
            a(worldModelRenderer4, effectGeometry4, value7, amount7, amount8);
            break;
         case CORE:
            a(worldModelRenderer4, effectGeometry4, value7, amount7);
            break;
         case QUIVER:
            a(worldModelRenderer4, effectGeometry4, value7, amount7, wingAnimation4);
            break;
         case JETPACK:
            c(worldModelRenderer4, effectGeometry4, value7, amount7, wingAnimation4);
            break;
         case TAIL:
            n(worldModelRenderer4, effectGeometry4, value7, amount7, wingAnimation4);
            break;
         case SCARF:
            e(worldModelRenderer4, effectGeometry4, value7, amount7, wingAnimation4);
      }
   }

   public static void a(AccessoriesFeature.Mode mode7, WorldModelRenderer worldModelRenderer5, EffectGeometry effectGeometry5, int value8, float amount9, WingAnimation wingAnimation5, int value9, boolean enabled7) {
      float amount10 = value9 * (enabled7 ? 0.029299999F : 0.058599997F);
      float amount11 = enabled7 ? 0.08799999F : 0.117000006F;
      switch (mode7) {
         case GLOVES:
            b(worldModelRenderer5, effectGeometry5, value8, amount9, value9, amount10, amount11);
            break;
         case GAUNTLETS:
            a(worldModelRenderer5, effectGeometry5, value8, amount9, value9, amount10, amount11);
            break;
         case BRACERS:
            b(worldModelRenderer5, effectGeometry5, value8, amount9, wingAnimation5, value9, amount10, amount11);
            break;
         case WRAPS:
            a(worldModelRenderer5, effectGeometry5, value8, amount9, wingAnimation5, value9, amount10, amount11);
            break;
         case CIRCUIT:
            c(worldModelRenderer5, effectGeometry5, value8, amount9, value9, amount10, amount11);
      }
   }

   public static void a(AccessoriesFeature.Mode4 mode43, WorldModelRenderer worldModelRenderer6, EffectGeometry effectGeometry6, int value10, float amount12, WingAnimation wingAnimation6, int value11) {
      switch (mode43) {
         case BOOTS:
            c(worldModelRenderer6, effectGeometry6, value10, amount12, value11);
            break;
         case SNEAKERS:
            b(worldModelRenderer6, effectGeometry6, value10, amount12, value11);
            break;
         case SABATONS:
            a(worldModelRenderer6, effectGeometry6, value10, amount12, value11);
            break;
         case WINGED:
            a(worldModelRenderer6, effectGeometry6, value10, amount12, wingAnimation6, value11);
            break;
         case BLAZE:
            b(worldModelRenderer6, effectGeometry6, value10, amount12, wingAnimation6, value11);
      }
   }

   private static float k(float amount13, float amount14) {
      return HatFeature.h(amount13, amount14);
   }

   static void a(WorldModelRenderer worldModelRenderer7, float amount15, float amount16, float amount17, float amount18, float amount19, float amount20, float amount21, int value12) {
      float[][] values2 = CosmeticLayers.a(amount18, amount19, amount20, value12);
      float[][] values3 = CosmeticLayers.a(amount18 + amount21, amount19 + amount21, amount20 + amount21, value12);

      for (int index5 = 0; index5 < value12; index5++) {
         float[] values4 = values3[index5];
         float[] values5 = values3[(index5 + 1) % value12];
         float[] values6 = values2[(index5 + 1) % value12];
         float[] values7 = values2[index5];
         worldModelRenderer7.a(amount15 + values4[0], amount16, values4[1], amount15 + values5[0], amount16, values5[1], amount15 + values6[0], amount17, values6[1], amount15 + values7[0], amount17, values7[1]);
      }
   }

   static void a(WorldModelRenderer worldModelRenderer8, float amount22, float amount23, float amount24, float amount25, float amount26, float amount27, float amount28) {
      MatrixStack matrices5 = worldModelRenderer8.a_method286();
      matrices5.push();
      matrices5.translate(amount22, amount23, amount24);
      worldModelRenderer8.a(amount25, amount26, amount27, amount28, 6, 28, 0.0, 6.283185307179585);
      matrices5.scale(1.0F, -1.0F, 1.0F);
      worldModelRenderer8.a(amount25, amount26, amount27, amount28, 6, 28, 0.0, 6.283185307179585);
      matrices5.pop();
   }

   static void a(WorldModelRenderer worldModelRenderer9, float[][] values8, float amount29, float[] values9, int @Nullable [] values10) {
      int length2 = values8.length;
      float[][][] values11 = new float[length2][2][];

      for (int index6 = 0; index6 < length2; index6++) {
         float[] values12 = values8[index6];
         values11[index6][0] = new float[]{values12[0] - values9[0] * amount29, values12[1] - values9[1] * amount29, values12[2] - values9[2] * amount29};
         values11[index6][1] = new float[]{values12[0] + values9[0] * amount29, values12[1] + values9[1] * amount29, values12[2] + values9[2] * amount29};
      }

      worldModelRenderer9.a(values11, values10);
   }

   static float[][] a(float[] values13, float[] values14, float amount30, int value13, WingAnimation wingAnimation7, float amount31, float amount32) {
      float[] values15 = wingAnimation7.b(1.0F);
      float[][] values16 = new float[value13][];
      float amount33 = values13[0];
      float amount34 = values13[1];
      float amount35 = values13[2];
      float amount36 = values14[0];
      float amount37 = values14[1];
      float amount38 = values14[2];
      float amount39 = amount30 / (value13 - 1);

      for (int index7 = 0; index7 < value13; index7++) {
         values16[index7] = new float[]{amount33, amount34, amount35};
         float amount40 = (float)index7 / (value13 - 1);
         float amount41 = values15[0] * amount32 * amount40;
         float amount42 = values15[1] * amount32 * amount40 * 0.7F;
         float amount43 = wingAnimation7.n(amount31 + amount40 * 3.0F) * 0.35F * amount40;
         float amount44 = amount36 + amount42;
         float amount45 = amount37;
         float amount46 = amount38 + amount41 + amount43 * 0.5F;
         float amount47 = (float)Math.sqrt(amount44 * amount44 + amount45 * amount45 + amount46 * amount46);
         amount33 += amount44 / amount47 * amount39;
         amount34 += amount45 / amount47 * amount39;
         amount35 += amount46 / amount47 * amount39;
         amount33 += amount43 * 0.02F;
      }

      return values16;
   }

   private static float l(float amount48, float amount49) {
      float amount50 = amount48 / 0.23199998F;
      float amount51 = (amount49 + 0.2F) / 0.36000004F;
      return 0.27099997F + 0.03F * (1.0F - amount50 * amount50) * (1.0F - 0.5F * (2.0F * amount51 - 1.0F) * (2.0F * amount51 - 1.0F)) - 0.02F * amount50 * amount50 * amount50 * amount50;
   }

   private static void k(WorldModelRenderer worldModelRenderer10, EffectGeometry effectGeometry7, int value14, float amount52, WingAnimation wingAnimation8) {
      MatrixStack matrices6 = worldModelRenderer10.a_method286();
      int value15 = -527121;
      int value16 = WorldModelRenderer.f(-2939846, value14, 0.35F);
      int value17 = -15331044;
      byte value18 = 16;
      byte value19 = 12;
      float[][][] values17 = new float[value18 + 1][value19 + 1][];

      for (int index8 = 0; index8 <= value18; index8++) {
         float amount53 = ((float)index8 / value18 * 2.0F - 1.0F) * 0.23199998F;

         for (int index9 = 0; index9 <= value19; index9++) {
            float amount54 = -0.20000002F + 0.36000004F * index9 / value19;
            values17[index8][index9] = new float[]{amount53, amount54, l(amount53, amount54)};
         }
      }

      worldModelRenderer10.a(13, value15);
      worldModelRenderer10.a(values17, null);
      matrices6.push();
      matrices6.translate(0.0F, -0.07999999F, l(0.0F, -0.07999999F) - 0.01F);
      matrices6.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      matrices6.scale(1.0F, 1.0F, 0.7200001F);
      worldModelRenderer10.a(13, value15);
      worldModelRenderer10.a(new float[][]{{0.089999996F, 0.0F}, {0.08F, 0.034999996F}, {0.056000005F, 0.07500001F}, {0.025999999F, 0.10400001F}, {0.0F, 0.11400001F}}, 22);
      worldModelRenderer10.a(11, value17);
      worldModelRenderer10.a(0.0F, 0.10800001F, 0.0F, 0.016999999F, 1.0F, 5, 10);
      matrices6.pop();

      for (int index10 = -1; index10 <= 1; index10 += 2) {
         matrices6.push();
         matrices6.translate(index10 * 0.15F, 0.14F, l(index10 * 0.15F, 0.14F) - 0.0060000005F);
         matrices6.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index10 * 14.0F));
         worldModelRenderer10.a(13, value15);
         worldModelRenderer10.a(0.10999999F, 0.095000006F, 0.27999997F, 4, 0.21999998F);
         matrices6.translate(0.0F, 0.0139999995F, 0.0060000005F);
         matrices6.scale(0.5799999F, 0.67999995F, 1.0F);
         worldModelRenderer10.a(11, value16);
         worldModelRenderer10.a(0.10999999F, 0.095000006F, 0.27999997F, 4, 0.21999998F);
         matrices6.pop();
         matrices6.push();
         matrices6.translate(index10 * 0.08799999F, -0.0039999997F, l(index10 * 0.08799999F, 0.0F) + 0.002F);
         matrices6.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(index10 * 16.0F));
         worldModelRenderer10.a(11, value17);
         worldModelRenderer10.a(0.0F, 0.0F, 0.0F, 0.045999996F, 0.011999999F, 0.0069999998F, 4, 14);
         matrices6.pop();
         worldModelRenderer10.a(11, value16);
         float[][] values18 = new float[7][];

         for (int index11 = 0; index11 < 7; index11++) {
            float amount55 = index11 / 6.0F;
            float amount56 = index10 * (0.040000003F + 0.12999998F * amount55);
            float amount57 = 0.040000003F + 0.034999996F * MathHelper.sin(amount55 * 3.1415925F) - 0.02F * amount55;
            values18[index11] = new float[]{amount56, amount57, l(amount56, amount57) + 0.002F};
         }

         worldModelRenderer10.a(values18, 0.0045000003F, 4);

         for (int index12 = 0; index12 < 2; index12++) {
            float amount58 = -0.10000001F - 0.027999999F * index12;
            float[][] values19 = new float[][]{
               {index10 * 0.1F, amount58, l(index10 * 0.1F, amount58) + 0.002F}, {index10 * 0.17000002F, amount58 + 0.011999999F, l(index10 * 0.17000002F, amount58) + 0.002F}
            };
            worldModelRenderer10.a(values19, 0.004F, 4);
         }

         float[] values20 = new float[]{index10 * 0.23799999F, 0.02F, 0.22499998F};
         worldModelRenderer10.a(7, value16);
         worldModelRenderer10.a(values20[0], values20[1], values20[2], 0.0139999995F, 1.0F, 5, 10);
         float[][] values21 = a(values20, new float[]{index10 * 0.15F, -1.0F, -0.10000001F}, 0.12F, 6, wingAnimation8, index10 * 2.0F, 1.2F);
         worldModelRenderer10.a(values21, 0.004F, 4);
         float[] values22 = values21[values21.length - 1];
         float[][] values23 = a(values22, new float[]{index10 * 0.1F, -1.0F, -0.07999999F}, 0.06999999F, 5, wingAnimation8, index10 * 3.0F, 1.4F);
         worldModelRenderer10.a(values23, new float[]{0.0060000005F, 0.015999999F, 0.017999997F, 0.016999999F, 0.011999999F}, null, 8, true);
      }

      worldModelRenderer10.a(11, value16);
      worldModelRenderer10.a(0.0F, 0.1F, l(0.0F, 0.1F) + 0.002F, 0.011999999F, 0.025999999F, 0.005F, 4, 10);
      effectGeometry7.a(matrices6.peek(), -0.059999995F, 0.08F, l(-0.059999995F, 0.08F) + 0.01F, 0.03F * k(amount52, 9.0F), EffectRenderLayers.c(-1, 0.7F), 3, 0.0F);
   }

   private static float[][] a(float amount59, float amount60, float amount61, float amount62, float amount63, int value20, float amount64) {
      float[][] values24 = new float[value20 + 1][];

      for (int index13 = 0; index13 <= value20; index13++) {
         float amount65 = 6.283186F * index13 / value20;
         float amount66 = MathHelper.cos(amount65);
         float amount67 = MathHelper.sin(amount65);
         float amount68 = Math.max(0.0F, amount66 * Math.signum(amount59)) * Math.max(0.0F, amount67) * amount64;
         values24[index13] = new float[]{amount59 + amount66 * amount62 * (1.0F + amount68), amount60 + amount67 * amount63 * (1.0F + amount68 * 1.4F), amount61};
      }

      return values24;
   }

   private static void l(WorldModelRenderer worldModelRenderer11, EffectGeometry effectGeometry8, int value21, float amount69, WingAnimation wingAnimation9) {
      MatrixStack matrices7 = worldModelRenderer11.a_method286();
      float amount70 = 0.28300002F;
      float amount71 = -0.024000002F;
      int value22 = WorldModelRenderer.f(value21, -16119278, 0.45F);
      int value23 = WorldModelRenderer.f(-2052530, value21, 0.12F);

      for (int index14 = -1; index14 <= 1; index14 += 2) {
         float amount72 = index14 * 0.09799999F;

         for (int index15 = 0; index15 < 3; index15++) {
            worldModelRenderer11.a(11, WorldModelRenderer.f(value22, -1, 0.05F * index15));
            worldModelRenderer11.a(a(amount72, amount71, amount70 + 0.002F * index15, 0.061999995F + 0.011999999F * index15, 0.036000002F + 0.01F * index15, 32, 0.55F), 0.0074999994F, 5);
         }

         worldModelRenderer11.a(1, value23);
         worldModelRenderer11.a(a(amount72, amount71, amount70 + 0.004F, 0.1F, 0.06800001F, 36, 0.55F), 0.004F, 4);
         worldModelRenderer11.a(a(amount72, amount71, amount70 + 0.004F, 0.056000005F, 0.031000001F, 28, 0.4F), 0.003F, 4);
         worldModelRenderer11.a(7, value22);
         worldModelRenderer11.a(
            new float[][]{
               {index14 * 0.19000001F, amount71, amount70 - 0.004F},
               {index14 * 0.30400005F, amount71, 0.17000002F},
               {index14 * 0.30400005F, amount71 - 0.004F, 0.0F},
               {index14 * 0.29F, amount71 - 0.01F, -0.17999999F}
            },
            0.008999999F,
            new float[]{0.0F, 1.0F, 0.0F}
         );
      }

      worldModelRenderer11.a(1, value23);
      worldModelRenderer11.a(
         new float[][]{
            {-0.040000003F, amount71 + 0.011999999F, amount70 + 0.004F}, {0.0F, amount71 + 0.02F, amount70 + 0.008000001F}, {0.040000003F, amount71 + 0.011999999F, amount70 + 0.004F}
         },
         0.0060000005F,
         5
      );
      matrices7.push();
      matrices7.translate(0.0F, amount71 + 0.02F, amount70 + 0.0139999995F);
      matrices7.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      worldModelRenderer11.a(6, value21);
      worldModelRenderer11.a(0.0139999995F, 0.0069999998F, 0.01F, 8);
      matrices7.pop();
      effectGeometry8.a(matrices7.peek(), 0.0F, amount71 + 0.022000002F, amount70 + 0.03F, 0.025000002F + 0.040000003F * k(amount69, 2.0F), EffectRenderLayers.c(-1, 0.85F), 3, 0.0F);
      float[] values25 = wingAnimation9.b(0.7F);

      for (int index16 = 0; index16 < 3; index16++) {
         matrices7.push();
         matrices7.translate(0.2F, amount71 + 0.05F, amount70 - 0.01F);
         matrices7.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-18.0F - 14.0F * index16 + (float)Math.toDegrees(values25[1]) + 6.0F * wingAnimation9.n(index16)));
         matrices7.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-10.0F + (float)Math.toDegrees(values25[0]) * 0.8F + 4.0F * wingAnimation9.n(index16 + 4.0F)));
         int value24 = WorldModelRenderer.f(value21, -1, 0.35F + 0.15F * index16);
         worldModelRenderer11.a(0, value22);
         worldModelRenderer11.a(0.2F - 0.03F * index16, 0.06999999F, 9, 0.03F, WorldModelRenderer.f(value22, value21, 0.4F), value24, -1, value24);
         matrices7.pop();
      }
   }

   private static void i(WorldModelRenderer worldModelRenderer12, EffectGeometry effectGeometry9, int value25, float amount73, WingAnimation wingAnimation10) {
      MatrixStack matrices8 = worldModelRenderer12.a_method286();
      float amount74 = -0.10000001F;
      float amount75 = -0.034F;
      float amount76 = 0.27899995F;
      int value26 = WorldModelRenderer.f(-2052530, value25, 0.12F);
      matrices8.push();
      matrices8.translate(amount74, amount75, amount76);
      matrices8.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      worldModelRenderer12.a(2, WorldModelRenderer.f(-1378561, value25, 0.18F));
      worldModelRenderer12.a(-0.0019999999F, 0.002F, 0.052000005F, 0.052000005F, 32, true, true);
      worldModelRenderer12.a(1, value26);
      worldModelRenderer12.a(0.054999996F, 0.0065000006F, 36, 7);
      matrices8.pop();
      float[] values26 = new float[]{amount74 - 0.03F, amount75 - 0.046999995F, amount76};
      float[][] values27 = a(values26, new float[]{-0.34999996F, -1.0F, -0.45000002F}, 0.2F, 15, wingAnimation10, 5.0F, 1.3F);
      worldModelRenderer12.a(1, value26);

      for (int index17 = 0; index17 + 1 < values27.length; index17++) {
         float[] values28 = values27[index17];
         float[] values29 = values27[index17 + 1];
         matrices8.push();
         matrices8.translate((values28[0] + values29[0]) * 0.5F, (values28[1] + values29[1]) * 0.5F, (values28[2] + values29[2]) * 0.5F);
         matrices8.multiply(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, values29[0] - values28[0], values29[1] - values28[1], values29[2] - values28[2]));
         if (index17 % 2 == 1) {
            matrices8.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
         }

         matrices8.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
         matrices8.scale(1.0F, 1.0F, 1.6F);
         worldModelRenderer12.a(0.0065000006F, 0.0017000001F, 10, 4);
         matrices8.pop();
      }

      effectGeometry9.a(matrices8.peek(), amount74 + 0.02F, amount75 + 0.02F, amount76 + 0.01F, 0.03F + 0.03F * k(amount73, 3.0F), EffectRenderLayers.c(-1, 0.85F), 3, 0.0F);
   }

   private static void g(WorldModelRenderer worldModelRenderer13, EffectGeometry effectGeometry10, int value27, float amount77, WingAnimation wingAnimation11) {
      int value28 = WorldModelRenderer.f(value27, -15460834, 0.25F);
      int value29 = WorldModelRenderer.f(value28, -16777216, 0.3F);
      int value30 = WorldModelRenderer.f(value28, -1, 0.18F);
      byte value31 = 10;
      byte value32 = 16;
      float[][][] values30 = new float[value31 + 1][value32 + 1][];
      int[] values31 = new int[value31 + 1];

      for (int index18 = 0; index18 <= value31; index18++) {
         float amount78 = (float)index18 / value31;
         values31[index18] = index18 % 4 == 1 ? value30 : (index18 % 4 == 3 ? value29 : value28);

         for (int index19 = 0; index19 <= value32; index19++) {
            float amount79 = (float)index19 / value32 * 2.0F - 1.0F;
            float amount80 = amount79 * 0.24499999F;
            float amount81 = -0.034999996F - 0.20999998F * amount78 - 0.10999999F * Math.max(0.0F, amount78 - 0.7F) / 0.3F * (1.0F - Math.abs(amount79));
            float amount82 = 0.27700004F
               + 0.0139999995F * (1.0F - amount79 * amount79)
               + 0.0060000005F * MathHelper.sin(amount79 * 9.0F + amount78 * 4.0F) * amount78
               - 0.03F * Math.max(0.0F, Math.abs(amount79) - 0.85F);
            values30[index18][index19] = new float[]{amount80, amount81, amount82};
         }
      }

      worldModelRenderer13.a(0, value28);
      worldModelRenderer13.a(values30, values31);
      float[][] values32 = CosmeticLayers.a(0.29600003F, 0.05F, 40);
      ArrayList<float[]> items = new ArrayList();
      items.add(new float[]{0.23999998F, -0.07000001F, 0.27500004F});

      for (int index20 = 15; index20 >= 0; index20--) {
         float[] values33 = values32[index20];
         if (values33[1] < 0.235F) {
            items.add(new float[]{values33[0], -0.07000001F, values33[1]});
         }
      }

      for (int index21 = 39; index21 >= 25; index21--) {
         float[] values34 = values32[index21];
         if (values34[1] < 0.235F) {
            items.add(new float[]{values34[0], -0.07000001F, values34[1]});
         }
      }

      items.add(new float[]{-0.24000001F, -0.07000001F, 0.27500004F});
      worldModelRenderer13.a(0, value29);
      worldModelRenderer13.a(items.toArray(new float[0][]), 0.027999999F, new float[]{0.0F, 1.0F, 0.0F});
      float[] values35 = new float[]{0.0F, -0.07000001F, -0.314F};
      worldModelRenderer13.a(0, value28);
      worldModelRenderer13.a(values35[0], values35[1], values35[2], 0.03F, 0.025999999F, 0.02F, 5, 10);

      for (int index22 = -1; index22 <= 1; index22 += 2) {
         float[][] values36 = a(values35, new float[]{index22 * 0.35F, -1.0F, -0.34999996F}, 0.17000002F, 7, wingAnimation11, index22 * 4.0F, 1.6F);
         a(worldModelRenderer13, values36, 0.022000002F, new float[]{1.0F, 0.0F, 0.0F}, null);
      }
   }

   private static float[][] a(float amount83, float amount84, float amount85, float amount86, int value33) {
      float[][] values37 = new float[value33 + 1][];

      for (int index23 = 0; index23 <= value33; index23++) {
         float amount87 = 6.283186F * index23 / value33;
         float amount88 = MathHelper.sin(amount87);
         float amount89 = 16.0F * amount88 * amount88 * amount88;
         float amount90 = 13.0F * MathHelper.cos(amount87) - 5.0F * MathHelper.cos(2.0F * amount87) - 2.0F * MathHelper.cos(3.0F * amount87) - MathHelper.cos(4.0F * amount87);
         values37[index23] = new float[]{amount83 + amount89 / 16.0F * amount86, amount84 + amount90 / 16.0F * amount86, amount85};
      }

      return values37;
   }

   private static void d(WorldModelRenderer worldModelRenderer14, EffectGeometry effectGeometry11, int value34, float amount91) {
      MatrixStack matrices9 = worldModelRenderer14.a_method286();
      float amount92 = 0.28499997F;
      float amount93 = -0.025999997F;
      int value35 = WorldModelRenderer.f(-1, value34, 0.35F);
      int value36 = WorldModelRenderer.f(-36952, value34, 0.4F);

      for (int index24 = -1; index24 <= 1; index24 += 2) {
         float amount94 = index24 * 0.105000004F;
         float[][] values38 = a(amount94, amount93, amount92, 0.07500001F, 40);
         worldModelRenderer14.a(2, value36);

         for (int index25 = 0; index25 < 40; index25++) {
            float[] values39 = values38[index25];
            float[] values40 = values38[index25 + 1];
            worldModelRenderer14.a(amount94, amount93 - 0.004F, amount92, values39[0], values39[1], values39[2], values40[0], values40[1], values40[2], amount94, amount93 - 0.004F, amount92);
         }

         worldModelRenderer14.a(11, value35);
         worldModelRenderer14.a(values38, 0.0069999998F, 6);
         worldModelRenderer14.a(
            new float[][]{
               {index24 * 0.17799999F, amount93 + 0.034999996F, amount92 - 0.004F},
               {index24 * 0.29F, amount93 + 0.03F, amount92 - 0.05F},
               {index24 * 0.3F, amount93 + 0.025999999F, 0.15F},
               {index24 * 0.3F, amount93 + 0.02F, -0.020000001F},
               {index24 * 0.292F, amount93 - 0.02F, -0.07999999F}
            },
            0.0055000004F,
            6
         );
         float amount95 = k(amount91, index24 * 2.0F);
         if (amount95 > 0.03F) {
            effectGeometry11.a(matrices9.peek(), amount94 - 0.025000002F, amount93 + 0.03F, amount92 + 0.01F, 0.040000003F * amount95, EffectRenderLayers.c(-1, 0.9F), 3, 0.0F);
         }
      }

      worldModelRenderer14.a(11, value35);
      worldModelRenderer14.a(
         new float[][]{
            {-0.040000003F, amount93 + 0.03F, amount92 + 0.002F}, {0.0F, amount93 + 0.038000003F, amount92 + 0.0060000005F}, {0.040000003F, amount93 + 0.03F, amount92 + 0.002F}
         },
         0.0060000005F,
         6
      );
   }

   private static void p(WorldModelRenderer worldModelRenderer15, EffectGeometry effectGeometry12, int value37, float amount96) {
      MatrixStack matrices10 = worldModelRenderer15.a_method286();
      float amount97 = -0.029999997F;
      float[][] values41 = CosmeticLayers.a(0.29800004F, 0.05F, 48);
      float[][] values42 = new float[49][];

      for (int index26 = 0; index26 <= 48; index26++) {
         float[] values43 = values41[index26 % 48];
         values42[index26] = new float[]{values43[0], amount97, values43[1]};
      }

      worldModelRenderer15.a(7, -14802388);
      worldModelRenderer15.a(values42, 0.031999998F, new float[]{0.0F, 1.0F, 0.0F});
      float[][] values44 = new float[49][];

      for (int index27 = 0; index27 <= 48; index27++) {
         values44[index27] = new float[]{values42[index27][0] * 1.0119998F, amount97, values42[index27][2] * 1.0119998F};
      }

      worldModelRenderer15.a(7, value37);
      worldModelRenderer15.a(values44, 0.008999999F, new float[]{0.0F, 1.0F, 0.0F});

      for (int index28 = -1; index28 <= 1; index28 += 2) {
         matrices10.push();
         matrices10.translate(index28 * 0.1F, amount97, 0.25900003F);
         matrices10.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
         worldModelRenderer15.a(11, -14670802);
         worldModelRenderer15.a(0.0F, 0.044999998F, 0.07400001F, 0.06600001F, 28, false, false);
         matrices10.translate(0.0F, 0.044999998F, 0.0F);
         worldModelRenderer15.a(1, -722689);
         worldModelRenderer15.a(0.06600001F, 0.008000001F, 32, 7);
         matrices10.translate(0.0F, 0.002F, 0.0F);
         worldModelRenderer15.a(5, WorldModelRenderer.f(value37, -1, 0.25F));
         worldModelRenderer15.c(0.061000004F, 28);
         matrices10.pop();
         effectGeometry12.a(matrices10.peek(), index28 * 0.1F - 0.025000002F, amount97 + 0.025000002F, 0.31499997F, 0.034999996F * (0.4F + k(amount96, index28)), EffectRenderLayers.c(-1, 0.8F), 3, 0.0F);
      }

      worldModelRenderer15.a(11, -14670802);
      worldModelRenderer15.a(
         new float[][]{{-0.029999997F, amount97 + 0.011999999F, 0.28499997F}, {0.0F, amount97 + 0.017999997F, 0.28899997F}, {0.03F, amount97 + 0.011999999F, 0.28499997F}},
         0.011999999F,
         6
      );
   }

   private static void a(WorldModelRenderer worldModelRenderer16, EffectGeometry effectGeometry13, int value38, float amount98, WingAnimation wingAnimation12) {
      MatrixStack matrices11 = worldModelRenderer16.a_method286();
      int value39 = -11915232;
      int value40 = WorldModelRenderer.f(-722689, value38, 0.2F);
      matrices11.push();
      matrices11.translate(0.0F, -0.14000002F, -0.029999997F);
      matrices11.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(28.0F));
      matrices11.push();
      matrices11.scale(1.0F, 1.0F, 0.7799999F);
      worldModelRenderer16.a(11, value39);
      worldModelRenderer16.a(-0.29999998F, 0.19000001F, 0.059999995F, 0.06999999F, 20, true, false);
      worldModelRenderer16.a(1, value40);

      for (float amount99 : new float[]{-0.25999996F, 0.08F, 0.17000002F}) {
         matrices11.push();
         matrices11.translate(0.0F, amount99, 0.0F);
         worldModelRenderer16.a(0.06800001F + 0.002F * amount99, 0.0060000005F, 24, 5);
         matrices11.pop();
      }

      matrices11.pop();

      for (int index29 = 0; index29 < 6; index29++) {
         float amount100 = 0.033999998F * MathHelper.cos(index29 * 2.4F);
         float amount101 = 0.025999999F * MathHelper.sin(index29 * 2.4F);
         float amount102 = 0.33000004F + 0.03F * MathHelper.sin(index29 * 1.7F);
         worldModelRenderer16.a(11, -4679058);
         worldModelRenderer16.a(new float[][]{{amount100, 0.12F, amount101}, {amount100 * 1.1F, amount102, amount101 * 1.1F}}, 0.005F, 5);
         matrices11.push();
         matrices11.translate(amount100 * 1.1F, amount102 - 0.07500001F, amount101 * 1.1F);

         for (int index30 = 0; index30 < 3; index30++) {
            matrices11.push();
            matrices11.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(index30 * 120.0F + index29 * 20.0F));
            matrices11.multiply(RotationAxis.POSITIVE_X.rotationDegrees(4.0F * wingAnimation12.n(index29 + index30 * 0.3F)));
            worldModelRenderer16.a(0, index30 == 0 ? -855310 : WorldModelRenderer.f(value38, -15724008, 0.15F));
            worldModelRenderer16.a(0.06999999F, 0.022000002F, 0.55F, 4, 0.1F);
            matrices11.pop();
         }

         matrices11.pop();
         worldModelRenderer16.a(1, value40);
         worldModelRenderer16.a(amount100 * 1.1F, amount102 + 0.004F, amount101 * 1.1F, 0.0060000005F, 1.0F, 4, 8);
      }

      matrices11.pop();
      worldModelRenderer16.a(11, -12966890);
      worldModelRenderer16.a(
         new float[][]{
            {-0.10000001F, 0.059999995F, -0.020000001F},
            {-0.13000001F, 0.17000002F, 0.040000003F},
            {-0.13000001F, 0.2F, 0.15999998F},
            {-0.07999999F, 0.08F, 0.31000003F},
            {0.059999995F, -0.15999998F, 0.31499997F},
            {0.15F, -0.39999998F, 0.3F}
         },
         0.022000002F,
         new float[]{1.0F, 0.0F, 0.0F}
      );
      worldModelRenderer16.a(1, value40);
      worldModelRenderer16.a(-0.011999999F, -0.050000004F, 0.31199998F, 0.03F, -0.020000001F, 0.32400003F);
   }

   private static void c(WorldModelRenderer worldModelRenderer17, EffectGeometry effectGeometry14, int value41, float amount103, WingAnimation wingAnimation13) {
      MatrixStack matrices12 = worldModelRenderer17.a_method286();
      int value42 = -14999768;
      int value43 = WorldModelRenderer.f(-722689, value41, 0.35F);
      float amount104 = a(wingAnimation13);
      worldModelRenderer17.a(11, value42);
      a(worldModelRenderer17, 0.0F, -0.14999999F, -0.07000001F, 0.08499999F, 0.17000002F, 0.054999996F, 5.0F);

      for (int index31 = -1; index31 <= 1; index31 += 2) {
         float amount105 = index31 * 0.10999999F;
         matrices12.push();
         matrices12.translate(amount105, 0.0F, -0.07000001F);
         worldModelRenderer17.a(1, value43);
         worldModelRenderer17.a(-0.36000004F, 0.0F, 0.056000005F, 0.056000005F, 22, false, false);
         worldModelRenderer17.a(0.0F, 0.0F, 0.0F, 0.056000005F, 0.7F, 6, 22);
         worldModelRenderer17.a(11, WorldModelRenderer.f(value41, -16777216, 0.4F));

         for (float amount106 : new float[]{-0.29999998F, -0.059999995F}) {
            matrices12.push();
            matrices12.translate(0.0F, amount106, 0.0F);
            worldModelRenderer17.a(0.057999995F, 0.0060000005F, 24, 5);
            matrices12.pop();
         }

         worldModelRenderer17.a(4, -12959664);
         worldModelRenderer17.a(-0.42000002F, -0.36000004F, 0.045999996F, 0.040000003F, 18, false, false);
         float amount107 = 0.05F + 0.21999998F * amount104;
         worldModelRenderer17.a(12, WorldModelRenderer.f(-34262, value41, 0.35F));
         worldModelRenderer17.a(-0.42000002F - amount107, -0.42000002F, 0.0060000005F, 0.040000003F, 14, false, false);
         worldModelRenderer17.a(12, -3368);
         worldModelRenderer17.a(-0.42000002F - amount107 * 0.55F, -0.42000002F, 0.002F, 0.022000002F, 10, false, false);
         effectGeometry14.a(
            matrices12.peek(),
            0.0F,
            -0.45000002F - amount107 * 0.3F,
            0.0F,
            0.059999995F + 0.1F * amount104,
            EffectRenderLayers.c(WorldModelRenderer.f(-30150, value41, 0.3F) & 16777215, 0.35F + 0.4F * amount104),
            0,
            0.0F
         );
         matrices12.pop();
      }

      worldModelRenderer17.a(7, -15460578);

      for (int index32 = -1; index32 <= 1; index32 += 2) {
         float amount108 = index32 * 0.1F;
         worldModelRenderer17.a(
            new float[][]{
               {amount108, 0.02F, -0.059999995F},
               {amount108, 0.15F, -0.020000001F},
               {amount108, 0.20999998F, 0.059999995F},
               {amount108, 0.2F, 0.17000002F},
               {amount108 * 1.0400001F, 0.12F, 0.3F},
               {amount108 * 1.08F, -0.059999995F, 0.30500004F},
               {amount108 * 1.1F, -0.20000002F, 0.3F}
            },
            0.02F,
            new float[]{1.0F, 0.0F, 0.0F}
         );
      }
   }

   static float a(WingAnimation wingAnimation14) {
      return Math.min(1.0F, 0.18F + Math.abs(wingAnimation14.ah) * 0.10999999F + wingAnimation14.ju * 0.040000003F);
   }

   private static void n(WorldModelRenderer worldModelRenderer18, EffectGeometry effectGeometry15, int value44, float amount109, WingAnimation wingAnimation15) {
      MatrixStack matrices13 = worldModelRenderer18.a_method286();
      matrices13.push();
      matrices13.translate(0.0F, -0.48999998F, 0.1F);
      float[] values45 = wingAnimation15.b(1.0F);
      byte value45 = 16;
      float[][] values46 = new float[value45][];
      float[] values47 = new float[value45];
      int[] values48 = new int[value45];
      int value46 = WorldModelRenderer.f(-2525394, value44, 0.35F);
      int value47 = -527380;
      float amount110 = 0.0F;
      float amount111 = 0.0F;
      float amount112 = 0.0F;
      float amount113 = MathHelper.sin(amount109 * 1.9F) * 0.35F;

      for (int index33 = 0; index33 < value45; index33++) {
         float amount114 = (float)index33 / (value45 - 1);
         values46[index33] = new float[]{amount110, amount111, amount112};
         values47[index33] = 0.027999999F
            + 0.06999999F * (float)Math.pow(MathHelper.sin(3.1415925F * Math.min(1.0F, amount114 * 1.1199999F)), 0.8000000119209288)
            + 0.004F;
         float amount115 = Math.max(0.0F, Math.min(1.0F, (amount114 - 0.7200001F) / 0.1F));
         values48[index33] = (amount114 < 0.1F ? 160 : 255) << 24 | WorldModelRenderer.f(value46, value47, amount115) & 16777215;
         float amount116 = -0.75F + 1.5F * amount114 - values45[0] * 1.3F * amount114 + Math.max(-0.5F, Math.min(0.6F, -wingAnimation15.ak * 1.6F)) * amount114;
         float amount117 = (amount113 + values45[1] * 1.4F) * amount114 + 0.12F * wingAnimation15.n(amount114 * 2.0F) * amount114;
         float amount118 = 0.045999996F;
         amount110 += MathHelper.sin(amount117) * MathHelper.cos(amount116) * amount118;
         amount111 += MathHelper.sin(amount116) * amount118;
         amount112 -= MathHelper.cos(amount117) * MathHelper.cos(amount116) * amount118;
      }

      worldModelRenderer18.a(9, value46);
      worldModelRenderer18.a(values46, values47, values48, 14, true);
      matrices13.pop();
   }

   private static void e(WorldModelRenderer worldModelRenderer19, EffectGeometry effectGeometry16, int value48, float amount119, WingAnimation wingAnimation16) {
      MatrixStack matrices14 = worldModelRenderer19.a_method286();
      matrices14.push();
      matrices14.translate(0.0F, 0.08F, 0.15999998F);
      int value49 = WorldModelRenderer.f(value48, -15065818, 0.2F);
      int value50 = WorldModelRenderer.f(value48, -1, 0.45F);
      byte value51 = 36;
      float[][] values49 = CosmeticLayers.a(0.25500003F, 0.14799999F, 0.089999996F, value51);

      for (int index34 = 0; index34 < 2; index34++) {
         float[][] values50 = new float[value51 + 1][];
         float[] values51 = new float[value51 + 1];
         int[] values52 = new int[value51 + 1];

         for (int index35 = 0; index35 <= value51; index35++) {
            float[] values53 = values49[index35 % value51];
            values50[index35] = new float[]{values53[0], -0.029999997F - 0.05F * index34 + 0.008000001F * MathHelper.sin(index35 * 0.9F + index34), values53[1]};
            values51[index35] = 0.036000002F;
            values52[index35] = 0xFF000000 | ((index35 / 3 + index34) % 3 == 0 ? value50 : value49) & 16777215;
         }

         worldModelRenderer19.a(9, value49);
         worldModelRenderer19.a(values50, values51, values52, 10, false);
      }

      float[][] values54 = a(new float[]{0.1F, -0.07000001F, 0.17000002F}, new float[]{0.08F, -1.0F, 0.12F}, 0.33999997F, 8, wingAnimation16, 1.0F, 0.6F);
      int[] values55 = new int[values54.length];

      for (int index36 = 0; index36 < values55.length; index36++) {
         values55[index36] = index36 % 3 == 1 ? value50 : value49;
      }

      worldModelRenderer19.a(9, value49);
      a(worldModelRenderer19, values54, 0.054999996F, new float[]{1.0F, 0.0F, 0.0F}, values55);
      float[] values56 = values54[values54.length - 1];

      for (int index37 = -2; index37 <= 2; index37++) {
         worldModelRenderer19.a(
            new float[][]{{values56[0] + index37 * 0.02F, values56[1], values56[2]}, {values56[0] + index37 * 0.022000002F, values56[1] - 0.044999998F, values56[2] + 0.005F}},
            0.005F,
            4
         );
      }

      float[][] values57 = a(
         new float[]{-0.16999999F, -0.040000003F, -0.120000005F}, new float[]{-0.14999999F, -0.6999999F, -0.59999996F}, 0.46000004F, 10, wingAnimation16, -2.0F, 1.9F
      );
      int[] values58 = new int[values57.length];

      for (int index38 = 0; index38 < values58.length; index38++) {
         values58[index38] = index38 % 3 == 2 ? value50 : value49;
      }

      a(worldModelRenderer19, values57, 0.054999996F, new float[]{1.0F, 0.0F, 0.0F}, values58);
      matrices14.pop();
   }

   private static void a(WorldModelRenderer worldModelRenderer20, float amount120, float amount121, float amount122, float amount123, float amount124) {
      byte value52 = 32;
      float amount125 = (amount124 + amount123) * 0.5F;
      float amount126 = (amount124 - amount123) * 0.5F;
      float[][] values59 = CosmeticLayers.a(amount122, amount125, Math.min(amount122, 0.06999999F), value52);

      for (int index39 = 0; index39 < value52; index39++) {
         float[] values60 = values59[index39];
         float[] values61 = values59[(index39 + 1) % value52];
         worldModelRenderer20.a(
            values60[0], amount120 - amount121, amount126 + values60[1], values61[0], amount120 - amount121, amount126 + values61[1], values61[0], amount120, amount126 + values61[1], values60[0], amount120, amount126 + values60[1]
         );
         worldModelRenderer20.a(0.0F, amount120 - amount121, amount126, 0.0F, amount120 - amount121, amount126, values61[0], amount120 - amount121, amount126 + values61[1], values60[0], amount120 - amount121, amount126 + values60[1]);
         worldModelRenderer20.a(0.0F, amount120, amount126, values60[0], amount120, amount126 + values60[1], values61[0], amount120, amount126 + values61[1], 0.0F, amount120, amount126);
      }
   }

   private static void b(WorldModelRenderer worldModelRenderer21, EffectGeometry effectGeometry17, int value53, float amount127, int value54, float amount128, float amount129) {
      int value55 = WorldModelRenderer.f(-13425636, value53, 0.21999998F);
      int value56 = WorldModelRenderer.f(value55, -1, 0.35F);
      float amount130 = -0.5860001F;
      worldModelRenderer21.a(11, value55);
      a(worldModelRenderer21, amount128, amount130 + 0.077999994F, 0.0F, amount129 + 0.022000002F, 0.08799999F, 0.13899998F, 7.0F);
      worldModelRenderer21.a(11, WorldModelRenderer.f(value55, -16777216, 0.15F));
      a(worldModelRenderer21, amount128, amount130 + 0.15F, amount130 + 0.21499999F, amount129 + 0.025999999F, 0.14299999F, 0.03F, 0.008000001F, 28);
      worldModelRenderer21.a(1, WorldModelRenderer.f(-722689, value53, 0.25F));
      MatrixStack matrices15 = worldModelRenderer21.a_method286();
      matrices15.push();
      matrices15.translate(amount128 + value54 * (amount129 + 0.033999998F), amount130 + 0.18F, 0.02F);
      matrices15.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value54 * 90.0F));
      worldModelRenderer21.c(0.0139999995F, 12);
      matrices15.pop();
      worldModelRenderer21.a(0, value56);

      for (int index40 = -1; index40 <= 1; index40++) {
         float amount131 = index40 * 0.054999996F;
         worldModelRenderer21.a(
            new float[][]{{amount128 + value54 * (amount129 + 0.022999998F), amount130 + 0.14F, amount131}, {amount128 + value54 * (amount129 + 0.023999998F), amount130 + 0.03F, amount131 * 1.08F}},
            0.0028000001F,
            4
         );
      }

      worldModelRenderer21.a(11, WorldModelRenderer.f(value55, -1, 0.059999995F));

      for (int index41 = 0; index41 < 4; index41++) {
         float amount132 = -0.074999996F + 0.05F * index41;
         worldModelRenderer21.a(amount128 + value54 * (amount129 + 0.011999999F), amount130 + 0.017999997F, amount132, 0.015999999F, 0.0139999995F, 0.02F, 4, 8);
      }
   }

   private static void a(WorldModelRenderer worldModelRenderer22, EffectGeometry effectGeometry18, int value57, float amount133, int value58, float amount134, float amount135) {
      MatrixStack matrices16 = worldModelRenderer22.a_method286();
      int value59 = WorldModelRenderer.f(-3550498, value57, 0.12F);
      int value60 = -14012614;
      float amount136 = -0.5860001F;

      for (int index42 = 0; index42 < 4; index42++) {
         float amount137 = amount136 + 0.31000003F - index42 * 0.06999999F;
         float amount138 = amount137 - 0.08499999F;
         float amount139 = 0.023999998F + 0.0060000005F * index42;
         worldModelRenderer22.a(4, WorldModelRenderer.f(value59, value60, 0.08F * (index42 % 2)));
         a(worldModelRenderer22, amount134, amount138, amount137, amount135 + amount139, 0.117000006F + amount139, 0.034999996F, 0.01F, 28);
         worldModelRenderer22.a(1, WorldModelRenderer.f(value59, -2052530, 0.35F));
         worldModelRenderer22.a(amount134 + value58 * (amount135 + amount139 + 0.0060000005F), (amount138 + amount137) * 0.5F, 0.0F, 0.008000001F, 1.0F, 4, 8);
      }

      worldModelRenderer22.a(4, value59);
      a(worldModelRenderer22, amount134, amount136 + 0.05F, 0.0F, amount135 + 0.03F, 0.059999995F, 0.14699998F, 6.0F);

      for (int index43 = 0; index43 < 3; index43++) {
         matrices16.push();
         matrices16.translate(amount134 + value58 * (amount135 + 0.03F), amount136 + 0.040000003F, -0.059999995F + 0.059999995F * index43);
         matrices16.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value58 * -90.0F));
         worldModelRenderer22.a(0.0F, 0.034999996F, 0.013000001F, 0.0F, 8, false, false);
         matrices16.pop();
      }

      matrices16.push();
      matrices16.translate(amount134 + value58 * (amount135 + 0.033999998F), amount136 + 0.10999999F, 0.0F);
      matrices16.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value58 * -90.0F));
      worldModelRenderer22.a(1, -2052530);
      worldModelRenderer22.a(0.02F, 0.005F, 16, 5);
      worldModelRenderer22.a(6, value57);
      worldModelRenderer22.a(0.017999997F, 0.008999999F, 0.011999999F, 8);
      matrices16.pop();
      effectGeometry18.a(matrices16.peek(), amount134 + value58 * (amount135 + 0.059999995F), amount136 + 0.10999999F, 0.0F, 0.03F + 0.03F * k(amount133, value58 * 5.0F), EffectRenderLayers.c(-1, 0.85F), 3, 0.0F);
   }

   private static void a(WorldModelRenderer worldModelRenderer23, EffectGeometry effectGeometry19, int value61, float amount140, int value62) {
      MatrixStack matrices17 = worldModelRenderer23.a_method286();
      int value63 = WorldModelRenderer.f(-3550498, value61, 0.12F);
      int value64 = WorldModelRenderer.f(-2052530, value61, 0.25F);
      float amount141 = -0.70299995F;
      float amount142 = 0.14100002F;
      worldModelRenderer23.a(4, value63);
      a(worldModelRenderer23, 0.0F, amount141 + 0.08F, amount141 + 0.32000002F, amount142, amount142, 0.059999995F, 0.008000001F, 32);
      worldModelRenderer23.a(1, value64);
      a(worldModelRenderer23, 0.0F, amount141 + 0.31000003F, amount141 + 0.33000004F, amount142 + 0.008000001F, amount142 + 0.008000001F, 0.06600001F, 0.0F, 32);

      for (int index44 = 0; index44 < 4; index44++) {
         float amount143 = 0.02F + 0.05F * index44;
         worldModelRenderer23.a(4, WorldModelRenderer.f(value63, -14012614, 0.059999995F * (index44 % 2)));
         a(worldModelRenderer23, 0.0F, amount141 + 0.059999995F - 0.008000001F * index44, amount143, amount142 - 0.01F * index44, 0.059999995F - 0.008000001F * index44, 0.05F, 5.0F);
         worldModelRenderer23.a(1, value64);
         worldModelRenderer23.a(value62 * (amount142 - 0.01F * index44), amount141 + 0.059999995F, amount143, 0.0069999998F, 1.0F, 4, 8);
      }

      matrices17.push();
      matrices17.translate(0.0F, amount141 + 0.034999996F, 0.20999998F);
      matrices17.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      worldModelRenderer23.a(4, value63);
      worldModelRenderer23.a(0.0F, 0.06999999F, 0.05F, 0.002F, 10, false, false);
      matrices17.pop();
      worldModelRenderer23.a(11, -14934234);
      a(worldModelRenderer23, amount141, 0.02F, amount142, amount142 + 0.01F, 0.23999998F);
      effectGeometry19.a(matrices17.peek(), value62 * 0.02F, amount141 + 0.25F, amount142 + 0.02F, 0.03F * k(amount140, value62 * 7.0F), EffectRenderLayers.c(-1, 0.85F), 3, 0.0F);
   }

   private static void c(WorldModelRenderer worldModelRenderer24, EffectGeometry effectGeometry20, int value65, float amount144, int value66) {
      MatrixStack matrices18 = worldModelRenderer24.a_method286();
      int value67 = WorldModelRenderer.f(-11915488, value65, 0.18F);
      int value68 = -15068659;
      float amount145 = -0.70299995F;
      float amount146 = 0.13700001F;
      worldModelRenderer24.a(11, value67);
      a(worldModelRenderer24, 0.0F, amount145, amount145 + 0.3F, amount146, amount146, 0.040000003F, 0.0060000005F, 32);
      worldModelRenderer24.a(11, WorldModelRenderer.f(value67, -1, 0.1F));
      a(worldModelRenderer24, 0.0F, amount145 + 0.28499997F, amount145 + 0.35F, amount146 + 0.011999999F, amount146 + 0.011999999F, 0.05F, 0.01F, 32);
      worldModelRenderer24.a(11, value67);
      a(worldModelRenderer24, 0.0F, amount145 + 0.05F, 0.1F, amount146 - 0.0060000005F, 0.054999996F, 0.1F, 4.0F);
      worldModelRenderer24.a(11, value68);
      a(worldModelRenderer24, amount145, 0.033999998F, amount146 + 0.008000001F, amount146 + 0.011999999F, 0.21499999F);
      a(worldModelRenderer24, 0.0F, amount145 - 0.040000003F, -0.07999999F, amount146 - 0.01F, 0.025000002F, 0.044999998F, 6.0F);
      worldModelRenderer24.a(0, WorldModelRenderer.f(-1516344, value65, 0.25F));

      for (int index45 = 0; index45 < 6; index45++) {
         float amount147 = amount145 + 0.059999995F + 0.040000003F * index45;
         float amount148 = amount146 + 0.004F + (index45 == 0 ? 0.040000003F : 0.0F);
         worldModelRenderer24.a(new float[][]{{-0.050000004F, amount147, amount148}, {0.05F, amount147 + 0.03F, amount148}}, 0.0032000002F, 4);
         worldModelRenderer24.a(new float[][]{{0.05F, amount147, amount148}, {-0.050000004F, amount147 + 0.03F, amount148}}, 0.0032000002F, 4);
      }

      worldModelRenderer24.a(11, value68);
      a(worldModelRenderer24, 0.0F, amount145 + 0.10999999F, amount145 + 0.13500002F, amount146 + 0.008000001F, amount146 + 0.008000001F, 0.044999998F, 0.0F, 32);
      matrices18.push();
      matrices18.translate(value66 * (amount146 + 0.011999999F), amount145 + 0.121999994F, 0.0F);
      worldModelRenderer24.a(1, WorldModelRenderer.f(-2052530, value65, 0.25F));
      worldModelRenderer24.a(-0.0039999997F, -0.022000002F, -0.025999999F, 0.0060000005F, 0.022000002F, 0.025999999F);
      matrices18.pop();
   }

   private static void b(WorldModelRenderer worldModelRenderer25, EffectGeometry effectGeometry21, int value69, float amount149, int value70) {
      MatrixStack matrices19 = worldModelRenderer25.a_method286();
      float amount150 = -0.70299995F;
      float amount151 = 0.13499998F;
      int value71 = WorldModelRenderer.f(-854793, value69, 0.18F);
      int value72 = WorldModelRenderer.f(value69, -15724008, 0.12F);
      worldModelRenderer25.a(0, value71);
      a(worldModelRenderer25, 0.0F, amount150, amount150 + 0.12999998F, amount151, amount151, 0.05F, 0.008000001F, 32);
      a(worldModelRenderer25, 0.0F, amount150 + 0.044999998F, 0.105000004F, amount151 - 0.004F, 0.05F, 0.1F, 4.0F);
      worldModelRenderer25.a(11, value72);
      a(worldModelRenderer25, 0.0F, amount150 + 0.02F, amount150 + 0.06999999F, amount151 + 0.004F, amount151 + 0.004F, 0.05F, 0.002F, 32);
      worldModelRenderer25.a(9, WorldModelRenderer.f(value72, -16777216, 0.2F));
      a(worldModelRenderer25, 0.0F, amount150 + 0.12F, amount150 + 0.15499999F, amount151 + 0.01F, amount151 + 0.01F, 0.059999995F, 0.004F, 32);
      worldModelRenderer25.a(11, -526086);
      a(worldModelRenderer25, amount150, 0.05F, amount151 + 0.011999999F, amount151 + 0.015999999F, 0.22499998F);
      worldModelRenderer25.a(3, WorldModelRenderer.f(value69, -1, 0.2F));
      a(worldModelRenderer25, amount150 - 0.02F, 0.008000001F, amount151 + 0.015999999F, amount151 + 0.02F, 0.22900002F);
      worldModelRenderer25.a(0, -1);

      for (int index46 = 0; index46 < 4; index46++) {
         float amount152 = amount150 + 0.059999995F + 0.022000002F * index46;
         float amount153 = amount151 + 0.07500001F - 0.015999999F * index46;
         worldModelRenderer25.a(new float[][]{{-0.044999998F, amount152, amount153}, {0.044999998F, amount152 + 0.0060000005F, amount153}}, 0.0034999999F, 4);
      }

      matrices19.push();
      matrices19.translate(0.0F, amount150 + 0.18F, -amount151 - 0.004F);
      worldModelRenderer25.a(11, value72);
      worldModelRenderer25.a(-0.025000002F, -0.029999997F, -0.0060000005F, 0.025000002F, 0.011999999F, 0.004F);
      matrices19.pop();
      effectGeometry21.a(matrices19.peek(), value70 * 0.059999995F, amount150 - 0.023999998F, 0.2F, 0.034999996F, EffectRenderLayers.c(value69 & 16777215, 0.35F), 0, 0.0F);
   }

   private static void a(WorldModelRenderer worldModelRenderer26, EffectGeometry effectGeometry22, int value73, float amount154, WingAnimation wingAnimation17, int value74) {
      MatrixStack matrices20 = worldModelRenderer26.a_method286();
      float amount155 = -0.70299995F;
      float amount156 = 0.12699999F;
      int value75 = WorldModelRenderer.f(-3630494, value73, 0.2F);
      worldModelRenderer26.a(11, WorldModelRenderer.f(value75, -16777216, 0.35F));
      a(worldModelRenderer26, amount155, 0.025999999F, amount156 + 0.01F, amount156 + 0.011999999F, 0.2F);
      worldModelRenderer26.a(11, value75);

      for (int index47 = 0; index47 < 4; index47++) {
         a(worldModelRenderer26, 0.0F, amount155 + 0.02F + 0.065000005F * index47, amount155 + 0.040000003F + 0.065000005F * index47, amount156 + 0.002F, amount156 + 0.002F, 0.040000003F, 0.0F, 28);
      }

      worldModelRenderer26.a(
         new float[][]{{-0.059999995F, amount155 + 0.005F, 0.19000001F}, {0.0F, amount155 + 0.03F, amount156 + 0.059999995F}, {0.059999995F, amount155 + 0.005F, 0.19000001F}},
         0.008000001F,
         5
      );
      float amount157 = 2.5F + Math.min(14.0F, wingAnimation17.ju * 2.2F + Math.abs(wingAnimation17.ah) * 1.5F);
      float amount158 = MathHelper.sin(amount154 * amount157 * 6.283186F * 0.5F) * (6.0F + Math.min(28.0F, wingAnimation17.ju * 5.0F));

      for (int index48 = 0; index48 < 5; index48++) {
         matrices20.push();
         matrices20.translate(value74 * (amount156 + 0.011999999F), amount155 + 0.2F, -0.020000001F);
         matrices20.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value74 * (70.0F + amount158)));
         matrices20.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value74 * (-20.0F - 16.0F * index48)));
         int value76 = -461072;
         int value77 = WorldModelRenderer.f(-1, value73, 0.3F + 0.1F * index48);
         worldModelRenderer26.a(0, value76);
         worldModelRenderer26.a(0.12F - 0.011999999F * index48, 0.034999996F, 7, 0.015000001F, value76, value77, -1, value77);
         matrices20.pop();
      }

      effectGeometry22.a(
         matrices20.peek(),
         value74 * (amount156 + 0.05F),
         amount155 + 0.23999998F,
         -0.050000004F,
         0.03F * (0.3F + k(amount154 * 2.0F, value74)),
         EffectRenderLayers.c(WorldModelRenderer.f(value73, -1, 0.5F) & 16777215, 0.7F),
         3,
         0.0F
      );
   }

   private static void a(WorldModelRenderer worldModelRenderer27, EffectGeometry effectGeometry23, int value78, float amount159, float amount160) {
      MatrixStack matrices21 = worldModelRenderer27.a_method286();
      matrices21.push();
      matrices21.translate(0.0F, -0.120000005F, -0.029999997F);
      matrices21.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(38.0F));
      matrices21.push();
      matrices21.scale(1.0F, 1.0F, 0.6F);
      worldModelRenderer27.a(4, WorldModelRenderer.f(-15328734, value78, 0.12F));
      worldModelRenderer27.a(-0.42000002F, 0.2F, 0.025999999F, 0.031000001F, 20, false, false);
      worldModelRenderer27.a(1, -722689);
      worldModelRenderer27.a(-0.47000003F, -0.42000002F, 0.0060000005F, 0.025999999F, 20, false, false);
      worldModelRenderer27.a(0.16500002F, 0.20500001F, 0.033999998F, 0.033999998F, 20, false, true);
      worldModelRenderer27.a(7, WorldModelRenderer.f(value78, -15987180, 0.25F));
      worldModelRenderer27.a(-0.10000001F, -0.07000001F, 0.030500002F, 0.031000001F, 20, false, false);
      matrices21.pop();
      matrices21.push();
      matrices21.translate(0.0F, 0.15F, -0.022000002F);
      matrices21.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
      worldModelRenderer27.a(6, value78);
      worldModelRenderer27.a(0.0139999995F, 0.0060000005F, 0.011999999F, 8);
      matrices21.pop();
      effectGeometry23.a(matrices21.peek(), 0.0F, 0.15F, -0.034999996F, 0.034999996F * HatFeature.h(amount159, 5.0F), EffectRenderLayers.c(16777215, 0.85F), 3, 0.0F);
      worldModelRenderer27.a(1, -2052530);
      worldModelRenderer27.a(0.20500001F, 0.21800001F, 0.05F, 0.05F, 24, true, true);
      worldModelRenderer27.a(7, WorldModelRenderer.f(-14934232, value78, 0.2F));
      worldModelRenderer27.a(0.21800001F, 0.4F, 0.020999998F, 0.018999998F, 14, false, false);
      worldModelRenderer27.a(1, -2052530);

      for (int index49 = 0; index49 < 5; index49++) {
         matrices21.push();
         matrices21.translate(0.0F, 0.23999998F + index49 * 0.036000002F, 0.0F);
         worldModelRenderer27.a(0.020499999F, 0.0028000001F, 16, 4);
         matrices21.pop();
      }

      worldModelRenderer27.a(0.0F, 0.41500002F, 0.0F, 0.023999998F, 0.85F, 8, 14);
      effectGeometry23.a(matrices21.peek(), -0.011999999F, 0.42500004F, -0.020000001F, 0.03F * HatFeature.h(amount159, 6.0F), EffectRenderLayers.c(16777215, 0.8F), 3, 0.0F);
      float amount161 = amount160 * 1.4F + 0.1F * MathHelper.sin(amount159 * 1.1F);
      worldModelRenderer27.a(7, WorldModelRenderer.f(value78, -1, 0.1F));
      float amount162 = 0.05F;
      float amount163 = 0.20999998F;
      float[][] values62 = new float[6][];

      for (int index50 = 0; index50 < 6; index50++) {
         float amount164 = index50 / 5.0F;
         values62[index50] = new float[]{
            amount162 + MathHelper.sin(-0.65999997F + amount161 * amount164) * 0.089999996F * amount164,
            amount163 - MathHelper.cos(-0.65999997F + amount161 * amount164) * 0.089999996F * amount164,
            -0.029999997F * amount164
         };
      }

      worldModelRenderer27.a(values62, 0.004F, 5);
      float[] values63 = values62[5];
      matrices21.push();
      matrices21.translate(values63[0], values63[1], values63[2]);
      matrices21.multiply(RotationAxis.POSITIVE_Z.rotation(-0.65999997F + amount161 + 3.1415925F));
      worldModelRenderer27.c(0.05F, 0.027999999F, 0.25F, 5);
      matrices21.pop();
      matrices21.pop();
   }

   private static void i(WorldModelRenderer worldModelRenderer28, EffectGeometry effectGeometry24, int value79, float amount165) {
      MatrixStack matrices22 = worldModelRenderer28.a_method286();
      float amount166 = 0.06800001F;
      float amount167 = 0.121999994F;
      float amount168 = 0.28499997F;
      float amount169 = -0.025999997F;

      for (int index51 = -1; index51 <= 1; index51 += 2) {
         matrices22.push();
         matrices22.translate(index51 * amount167, amount169, amount168);
         matrices22.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
         worldModelRenderer28.a(2, WorldModelRenderer.f(value79, -1, 0.35F));
         worldModelRenderer28.a(-0.0025000002F, 0.0024999997F, amount166, amount166, 40, true, true);
         worldModelRenderer28.a(1, -722689);
         worldModelRenderer28.a(amount166 + 0.002F, 0.0074999994F, 48, 8);
         matrices22.pop();
         worldModelRenderer28.a(1, -722689);
         float amount170 = index51 * (amount167 + amount166 + 0.004F);
         worldModelRenderer28.a(
            new float[][]{
               {amount170, amount169 + 0.011999999F, amount168 - 0.004F},
               {index51 * 0.288F, amount169 + 0.0139999995F, amount168 - 0.03F},
               {index51 * 0.3F, amount169 + 0.011999999F, 0.12F},
               {index51 * 0.3F, amount169 + 0.008000001F, -0.020000001F},
               {index51 * 0.292F, amount169 - 0.03F, -0.08500001F}
            },
            0.0055000004F,
            6
         );
         worldModelRenderer28.a(amount170, amount169 + 0.011999999F, amount168 - 0.004F, 0.008000001F, 1.0F, 5, 10);
         effectGeometry24.a(matrices22.peek(), index51 * amount167 - 0.03F, amount169 + 0.031999998F, amount168 + 0.0060000005F, 0.03F * HatFeature.h(amount165, index51), EffectRenderLayers.c(16777215, 0.8F), 3, 0.0F);
      }

      worldModelRenderer28.a(1, -722689);
      worldModelRenderer28.a(
         new float[][]{
            {-amount167 + amount166 * 0.8600001F, amount169 + 0.02F, amount168 + 0.002F},
            {-0.025000002F, amount169 + 0.033999998F, amount168 + 0.011999999F},
            {0.025000002F, amount169 + 0.033999998F, amount168 + 0.011999999F},
            {amount167 - amount166 * 0.8600001F, amount169 + 0.02F, amount168 + 0.002F}
         },
         0.0060000005F,
         6
      );
   }

   private static void a(WorldModelRenderer worldModelRenderer29, EffectGeometry effectGeometry25, int value80, float amount171) {
      MatrixStack matrices23 = worldModelRenderer29.a_method286();
      int value81 = WorldModelRenderer.f(value80, -1, 0.3F);
      float amount172 = 0.75F + 0.25F * MathHelper.sin(amount171 * 2.1F);
      matrices23.push();
      matrices23.translate(0.0F, -0.07000001F, -0.0049999994F);
      matrices23.push();
      matrices23.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      worldModelRenderer29.a(4, WorldModelRenderer.f(-15065303, value80, 0.1F));
      worldModelRenderer29.a(-0.011999999F, 0.017999997F, 0.12800002F, 0.11799999F, 36, true, true);
      matrices23.translate(0.0F, -0.031999998F, 0.0F);
      worldModelRenderer29.a(1, -722689);
      worldModelRenderer29.a(0.11200001F, 0.013000001F, 48, 10);
      matrices23.pop();
      matrices23.push();
      matrices23.translate(0.0F, 0.0F, -0.050000004F);
      matrices23.multiply(RotationAxis.POSITIVE_Y.rotation(amount171 * 1.6F));
      matrices23.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      worldModelRenderer29.a(3, value81);
      worldModelRenderer29.a(0.08200001F, 0.0045000003F, 40, 6);
      matrices23.pop();
      worldModelRenderer29.a(3, WorldModelRenderer.f(value81, -1, 0.35F * amount172));
      worldModelRenderer29.a(0.0F, 0.0F, -0.050000004F, 0.042000003F * (0.95F + 0.05F * amount172), 1.0F, 10, 18);
      effectGeometry25.a(matrices23.peek(), 0.0F, 0.0F, -0.059999995F, 0.15999998F * amount172, EffectRenderLayers.c(value81 & 16777215, 0.55F), 0, 0.0F);
      worldModelRenderer29.a(1, -722689);

      for (int index52 = 0; index52 < 3; index52++) {
         float amount173 = amount171 * 2.2F + index52 * 2.0939999F;
         worldModelRenderer29.a(MathHelper.cos(amount173) * 0.11200001F, MathHelper.sin(amount173) * 0.11200001F, -0.055999998F, 0.010999999F, 1.0F, 5, 10);
      }

      matrices23.pop();
   }

   private static void f(WorldModelRenderer worldModelRenderer30, EffectGeometry effectGeometry26, int value82, float amount174) {
      MatrixStack matrices24 = worldModelRenderer30.a_method286();
      byte value83 = 20;
      byte value84 = 10;
      float[][][] values64 = new float[value83 + 1][value84 + 1][];

      for (int index53 = 0; index53 <= value83; index53++) {
         float amount175 = (float)index53 / value83 * 2.0F - 1.0F;
         float amount176 = amount175 * 0.21499999F;
         float amount177 = -0.034999996F - 0.044999998F * Math.abs(amount175) * Math.abs(amount175);
         float amount178 = -0.23499998F + 0.02F * amount175 * amount175;

         for (int index54 = 0; index54 <= value84; index54++) {
            float amount179 = (float)index54 / value84;
            float amount180 = amount178 + (amount177 - amount178) * amount179;
            float amount181 = 1.0F - Math.abs(amount179 - 0.42F) * 1.3F;
            float amount182 = 0.27300003F + 0.044999998F * (1.0F - amount175 * amount175) * Math.max(0.3F, amount181) - 0.034999996F * amount175 * amount175 * amount175 * amount175;
            values64[index53][index54] = new float[]{amount176, amount180, amount182};
         }
      }

      worldModelRenderer30.a(5, WorldModelRenderer.f(-2300948, value82, 0.3F));
      worldModelRenderer30.a(values64, null);
      int value85 = WorldModelRenderer.f(value82, -1, 0.25F);
      float[][] values65 = new float[13][];

      for (int index55 = 0; index55 <= 12; index55++) {
         float amount183 = index55 / 12.0F * 2.0F - 1.0F;
         float amount184 = amount183 * 0.12F;
         values65[index55] = new float[]{amount184, -0.14199999F, 0.27300003F + 0.044999998F * (1.0F - amount184 / 0.21499999F * (amount184 / 0.21499999F)) * 0.95F + 0.004F};
      }

      worldModelRenderer30.a(3, value85);
      worldModelRenderer30.a(values65, 0.0048000007F, 6);
      effectGeometry26.a(matrices24.peek(), values65, false, 0.023999998F, 0.023999998F, value85 & 16777215, 0.55F, 0.55F, amount174 * 0.059999995F, 9);
      float amount185 = 0.6F + 0.4F * MathHelper.sin(amount174 * 2.4F);

      for (int index56 = -1; index56 <= 1; index56 += 2) {
         matrices24.push();
         matrices24.translate(index56 * 0.15499999F, -0.16500002F, 0.28499997F);
         matrices24.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(index56 * 32.0F));
         matrices24.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
         worldModelRenderer30.a(4, WorldModelRenderer.f(-14012356, value82, 0.12F));
         worldModelRenderer30.a(-0.0049999994F, 0.025999999F, 0.042000003F, 0.038000003F, 28, true, true);
         worldModelRenderer30.a(1, -722689);
         matrices24.translate(0.0F, 0.027000003F, 0.0F);
         worldModelRenderer30.a(0.036000002F, 0.005F, 32, 6);
         worldModelRenderer30.a(3, value85);
         worldModelRenderer30.a(0.0F, 0.002F, 0.022000002F, 0.022000002F, 24, false, true);
         effectGeometry26.a(matrices24.peek(), 0.0F, 0.004F, 0.0F, 0.05F * amount185, EffectRenderLayers.c(value85 & 16777215, 0.55F), 0, 0.0F);
         matrices24.pop();
      }

      worldModelRenderer30.a(7, WorldModelRenderer.f(-15460320, value82, 0.1F));

      for (int index57 = -1; index57 <= 1; index57 += 2) {
         float amount186 = -0.10499999F;
         worldModelRenderer30.a(
            new float[][]{
               {index57 * 0.20500001F, amount186, 0.27500004F},
               {index57 * 0.29F, amount186, 0.2F},
               {index57 * 0.3F, amount186 + 0.004F, 0.05F},
               {index57 * 0.3F, amount186 + 0.008000001F, -0.252F},
               {index57 * 0.285F, amount186 + 0.008999999F, -0.28699997F},
               {index57 * 0.25F, amount186 + 0.01F, -0.30199996F},
               {0.0F, amount186 + 0.011999999F, -0.30600002F}
            },
            0.011999999F,
            new float[]{0.0F, 1.0F, 0.0F}
         );
      }
   }

   private static void b(WorldModelRenderer worldModelRenderer31, EffectGeometry effectGeometry27, int value86, float amount187, WingAnimation wingAnimation18, int value87, float amount188, float amount189) {
      MatrixStack matrices25 = worldModelRenderer31.a_method286();
      float amount190 = -0.43600005F;
      float amount191 = -0.25600004F;
      worldModelRenderer31.a(11, -10864090);
      a(worldModelRenderer31, amount188, amount190, amount191, amount189 + 0.02F, 0.13700001F, 0.03F, 0.0060000005F, 28);
      worldModelRenderer31.a(1, WorldModelRenderer.f(-2052530, value86, 0.2F));
      a(worldModelRenderer31, amount188, amount191 - 0.011999999F, amount191 + 0.0060000005F, amount189 + 0.03F, 0.14699998F, 0.034999996F, 0.0F, 28);
      a(worldModelRenderer31, amount188, amount190 - 0.0060000005F, amount190 + 0.011999999F, amount189 + 0.033999998F, 0.15099998F, 0.038000003F, 0.0F, 28);
      matrices25.push();
      matrices25.translate(amount188 + value87 * (amount189 + 0.027999999F), (amount190 + amount191) * 0.5F, 0.0F);
      matrices25.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value87 * -90.0F));
      worldModelRenderer31.a(1, WorldModelRenderer.f(-2052530, value86, 0.2F));
      worldModelRenderer31.a(0.0F, 0.01F, 0.040000003F, 0.036000002F, 18, false, true);
      matrices25.translate(0.0F, 0.010999999F, 0.0F);
      worldModelRenderer31.a(6, value86);
      worldModelRenderer31.a(0.023999998F, 0.01F, 0.0139999995F, 10);
      matrices25.pop();

      for (int index58 = -1; index58 <= 1; index58++) {
         float[] values66 = new float[]{amount188 + value87 * (amount189 + 0.03F), amount190, index58 * 0.05F};
         float[][] values67 = a(values66, new float[]{value87 * 0.2F, -1.0F, 0.0F}, 0.08F, 5, wingAnimation18, index58 * 3.0F + value87, 1.2F);
         worldModelRenderer31.a(7, WorldModelRenderer.f(value86, -15724008, 0.3F));
         worldModelRenderer31.a(values67, 0.0034999999F, 4);
         float[] values68 = values67[values67.length - 1];
         worldModelRenderer31.a(8, index58 == 0 ? WorldModelRenderer.f(value86, -1, 0.4F) : -724758);
         worldModelRenderer31.a(values68[0], values68[1] - 0.008000001F, values68[2], 0.010999999F, 1.0F, 5, 10);
      }

      effectGeometry27.a(
         matrices25.peek(),
         amount188 + value87 * (amount189 + 0.059999995F),
         (amount190 + amount191) * 0.5F,
         0.0F,
         0.034999996F * (0.3F + k(amount187, 3.0F + value87)),
         EffectRenderLayers.c(-1, 0.8F),
         3,
         0.0F
      );
   }

   private static void a(WorldModelRenderer worldModelRenderer32, EffectGeometry effectGeometry28, int value88, float amount192, WingAnimation wingAnimation19, int value89, float amount193, float amount194) {
      int value90 = WorldModelRenderer.f(-921622, value88, 0.18F);
      int value91 = WorldModelRenderer.f(value90, -16777216, 0.12F);
      byte value92 = 28;
      byte value93 = 5;
      float[][] values69 = CosmeticLayers.a(amount194 + 0.011999999F, 0.12900001F, 0.03F, value92);
      float[][] values70 = new float[value92 * value93 + 1][];

      for (int index59 = 0; index59 <= value92 * value93; index59++) {
         float amount195 = (float)index59 / (value92 * value93);
         float[] values71 = values69[index59 % value92];
         values70[index59] = new float[]{amount193 + values71[0], -0.57400006F + 0.26999998F * amount195, values71[1]};
      }

      worldModelRenderer32.a(0, value90);
      worldModelRenderer32.a(values70, 0.03F, new float[]{0.0F, 1.0F, 0.0F});
      worldModelRenderer32.a(0, value91);
      float[][] values72 = new float[values70.length][];

      for (int index60 = 0; index60 < values70.length; index60++) {
         values72[index60] = new float[]{values70[index60][0] * 1.0F, values70[index60][1] + 0.027999999F, values70[index60][2]};
      }

      worldModelRenderer32.a(values72, 0.003F, 3);
      float[] values73 = new float[]{amount193 + value89 * (amount194 + 0.011999999F), -0.33600006F, -0.059999995F};

      for (int index61 = 0; index61 < 2; index61++) {
         float[][] values74 = a(values73, new float[]{value89 * 0.3F, -0.5F, -0.79999995F}, 0.12999998F + 0.040000003F * index61, 7, wingAnimation19, index61 * 2.0F + value89, 2.0F);
         worldModelRenderer32.a(0, value90);
         a(worldModelRenderer32, values74, 0.017999997F, new float[]{0.0F, 1.0F, 0.0F}, null);
      }
   }

   private static float[][] a(float amount196, int value94) {
      float amount197 = 0.25F;
      float amount198 = 0.25199994F;
      float amount199 = amount198 - amount196;
      float amount200 = 0.078539826F;
      float amount201 = 2.0F * amount197;
      float amount202 = 2.0F * amount199 + 2.0F * amount200 + amount201;
      float[][] values75 = new float[value94 + 1][];

      for (int index62 = 0; index62 <= value94; index62++) {
         float amount203 = amount202 * index62 / value94;
         float amount204;
         float amount205;
         if (amount203 < amount199) {
            amount204 = -0.29999998F;
            amount205 = amount196 + amount203;
         } else if ((amount203 = amount203 - amount199) < amount200) {
            float amount206 = amount203 / 0.05F;
            amount204 = -amount197 - 0.05F * MathHelper.cos(amount206);
            amount205 = amount198 + 0.05F * MathHelper.sin(amount206);
         } else if ((amount203 = amount203 - amount200) < amount201) {
            amount204 = -amount197 + amount203;
            amount205 = 0.30199996F + 0.01F * (1.0F - amount204 / amount197 * (amount204 / amount197));
         } else if ((amount203 = amount203 - amount201) < amount200) {
            float amount207 = amount203 / 0.05F;
            amount204 = amount197 + 0.05F * MathHelper.sin(amount207);
            amount205 = amount198 + 0.05F * MathHelper.cos(amount207);
         } else {
            amount203 -= amount200;
            amount204 = 0.3F;
            amount205 = amount198 - amount203;
         }

         values75[index62] = new float[]{amount204, amount205};
      }

      return values75;
   }

   private static void b(WorldModelRenderer worldModelRenderer33, EffectGeometry effectGeometry29, int value95, float amount208, WingAnimation wingAnimation20, int value96) {
      MatrixStack matrices26 = worldModelRenderer33.a_method286();
      float amount209 = -0.70299995F;
      float amount210 = 0.13700001F;
      int value97 = WorldModelRenderer.f(-38370, value95, 0.3F);
      worldModelRenderer33.a(11, -15790832);
      a(worldModelRenderer33, 0.0F, amount209, amount209 + 0.27999997F, amount210, amount210, 0.040000003F, 0.0060000005F, 32);
      a(worldModelRenderer33, 0.0F, amount209 + 0.05F, 0.1F, amount210 - 0.0060000005F, 0.054999996F, 0.1F, 4.0F);
      worldModelRenderer33.a(11, -16448506);
      a(worldModelRenderer33, amount209, 0.033999998F, amount210 + 0.008000001F, amount210 + 0.011999999F, 0.21499999F);
      worldModelRenderer33.a(3, value97);
      a(worldModelRenderer33, 0.0F, amount209 + 0.27500004F, amount209 + 0.28999996F, amount210 + 0.004F, amount210 + 0.004F, 0.044999998F, 0.0F, 32);
      float amount211 = Math.min(1.0F, wingAnimation20.ju / 6.0F);

      for (int index63 = 0; index63 < 9; index63++) {
         float amount212 = 6.283186F * index63 / 9.0F;
         float amount213 = MathHelper.cos(amount212) * (amount210 + 0.02F);
         float amount214 = 0.040000003F + MathHelper.sin(amount212) * (amount210 + 0.059999995F);
         float amount215 = 0.7F + 0.3F * MathHelper.sin(amount208 * (7.0F + index63) + index63 * 2.1F);
         float amount216 = (0.059999995F + 0.040000003F * MathHelper.sin(index63 * 1.9F)) * amount215 * (1.0F + amount211 * 0.8F);
         matrices26.push();
         matrices26.translate(amount213, amount209 + 0.01F, amount214);
         matrices26.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-amount211 * 55.0F - 10.0F));
         worldModelRenderer33.a(12, index63 % 2 == 0 ? value97 : WorldModelRenderer.f(value97, -6496, 0.4F));
         worldModelRenderer33.a(0.0F, amount216, 0.017999997F, 0.0F, 6, false, false);
         matrices26.pop();
      }

      effectGeometry29.a(matrices26.peek(), 0.0F, amount209 + 0.040000003F, 0.040000003F, 0.12F + 0.05F * MathHelper.sin(amount208 * 9.0F), EffectRenderLayers.c(value97 & 16777215, 0.45F), 0, 0.0F);
   }

   private static void c(WorldModelRenderer worldModelRenderer34, EffectGeometry effectGeometry30, int value98, float amount217, float amount218) {
      MatrixStack matrices27 = worldModelRenderer34.a_method286();
      int value99 = WorldModelRenderer.f(value98, -15328732, 0.62F);
      int value100 = WorldModelRenderer.f(value98, -15328732, 0.45F);
      int value101 = WorldModelRenderer.f(-15592164, value98, 0.1F);
      matrices27.push();
      matrices27.translate(0.0F, -0.120000005F, -0.08500001F);
      worldModelRenderer34.a(7, value99);
      worldModelRenderer34.a(0.19500001F, 0.2F, 0.095000006F, 3.2F, 10, 48, 0.0, 6.283185307179585);
      matrices27.scale(1.0F, -1.0F, 1.0F);
      worldModelRenderer34.a(0.19500001F, 0.2F, 0.095000006F, 4.5F, 10, 48, 0.0, 6.283185307179585);
      matrices27.pop();
      matrices27.push();
      matrices27.translate(0.0F, -0.20000002F, -0.16999999F);
      worldModelRenderer34.a(7, value100);
      worldModelRenderer34.a(0.12999998F, 0.07500001F, 0.042000003F, 3.5F, 8, 36, 0.0, 6.283185307179585);
      matrices27.scale(1.0F, -1.0F, 1.0F);
      worldModelRenderer34.a(0.12999998F, 0.07500001F, 0.042000003F, 4.5F, 8, 36, 0.0, 6.283185307179585);
      matrices27.pop();
      worldModelRenderer34.a(1, -722689);
      float[][] values76 = new float[11][];

      for (int index64 = 0; index64 <= 10; index64++) {
         float amount219 = index64 / 10.0F * 2.0F - 1.0F;
         values76[index64] = new float[]{amount219 * 0.1F, -0.14999999F, -0.20499998F + 0.011999999F * amount219 * amount219};
      }

      worldModelRenderer34.a(values76, 0.0045000003F, 5);
      float amount220 = 0.1F;
      float amount221 = -0.15200001F;
      float amount222 = -0.19499998F;
      worldModelRenderer34.a(amount220, amount221, amount222, 0.0069999998F, 1.0F, 5, 10);
      float amount223 = amount218 + 0.08F * MathHelper.sin(amount217 * 1.3F);
      float amount224 = 0.054999996F;
      float amount225 = amount220 + MathHelper.sin(amount223) * amount224 * 0.35F;
      float amount226 = amount221 - MathHelper.cos(amount223) * amount224;
      float amount227 = amount222 - 0.01F + MathHelper.sin(amount223) * amount224 * 0.6F;
      worldModelRenderer34.a(
         new float[][]{{amount220, amount221, amount222}, {(amount220 + amount225) / 2.0F, (amount221 + amount226) / 2.0F - 0.003F, (amount222 + amount227) / 2.0F}, {amount225, amount226, amount227}},
         0.0021999998F,
         4
      );
      worldModelRenderer34.a(5, WorldModelRenderer.f(-1511691, value98, 0.35F));
      worldModelRenderer34.a(amount225, amount226 - 0.0139999995F, amount227, 0.013000001F, 1.3500001F, 6, 12);
      effectGeometry30.a(matrices27.peek(), amount225 - 0.004F, amount226 - 0.008000001F, amount227 - 0.011999999F, 0.025000002F * HatFeature.h(amount217, 3.0F), EffectRenderLayers.c(16777215, 0.8F), 3, 0.0F);
      worldModelRenderer34.a(7, value101);

      for (int index65 = -1; index65 <= 1; index65 += 2) {
         float amount228 = index65 * 0.11799999F;
         worldModelRenderer34.a(
            new float[][]{
               {amount228, 0.040000003F, -0.074999996F},
               {amount228, 0.15999998F, -0.029999997F},
               {amount228, 0.21499999F, 0.040000003F},
               {amount228, 0.21199998F, 0.15999998F},
               {amount228 * 1.0199999F, 0.15F, 0.28999996F},
               {amount228 * 1.0599998F, 0.02F, 0.30500004F},
               {amount228 * 1.1F, -0.15999998F, 0.3F}
            },
            0.022000002F,
            new float[]{1.0F, 0.0F, 0.0F}
         );
         worldModelRenderer34.a(1, -722689);
         worldModelRenderer34.a(amount228 - 0.025999999F, -0.040000003F, 0.30199996F, amount228 + 0.025999999F, -0.011999999F, 0.31399998F);
         worldModelRenderer34.a(7, value101);
      }
   }

   private static void c(WorldModelRenderer worldModelRenderer35, EffectGeometry effectGeometry31, int value102, float amount229, int value103, float amount230, float amount231) {
      MatrixStack matrices28 = worldModelRenderer35.a_method286();
      float amount232 = -0.5860001F;
      worldModelRenderer35.a(11, -15855336);
      a(worldModelRenderer35, amount230, amount232 + 0.1F, 0.0F, amount231 + 0.015999999F, 0.10999999F, 0.13300002F, 9.0F);
      int value104 = WorldModelRenderer.f(value102, -1, 0.2F);
      float amount233 = 0.6F + 0.4F * MathHelper.sin(amount229 * 3.0F);
      worldModelRenderer35.a(3, value104);
      float amount234 = amount230 + value103 * (amount231 + 0.017999997F);

      for (int index66 = -1; index66 <= 1; index66++) {
         float amount235 = index66 * 0.05F;
         float[][] values77 = new float[][]{
            {amount234, amount232 + 0.2F, amount235},
            {amount234, amount232 + 0.10999999F, amount235},
            {amount234, amount232 + 0.08F, amount235 + 0.025000002F * index66},
            {amount234, amount232 + 0.02F, amount235 + 0.025000002F * index66}
         };
         worldModelRenderer35.a(values77, 0.004F, 4);
         worldModelRenderer35.a(amount234, amount232 + 0.2F, amount235, 0.008000001F, 1.0F, 4, 8);
         effectGeometry31.a(matrices28.peek(), values77, false, 0.011999999F, 0.011999999F, value102 & 16777215, 0.35F * amount233, 0.35F * amount233, amount229 * 0.08F + index66, 9);
      }

      worldModelRenderer35.a(3, value104);
      float[][] values78 = CosmeticLayers.a(amount231 + 0.02F, 0.13700001F, 0.03F, 28);
      float[][] values79 = new float[29][];

      for (int index67 = 0; index67 <= 28; index67++) {
         values79[index67] = new float[]{amount230 + values78[index67 % 28][0], amount232 + 0.20500001F, values78[index67 % 28][1]};
      }

      worldModelRenderer35.a(values79, 0.005F, 5);
      effectGeometry31.a(matrices28.peek(), values79, false, 0.02F, 0.02F, value102 & 16777215, 0.4F * amount233, 0.4F * amount233, amount229 * 0.05F, 9);
      float amount236 = amount229 * 0.7F % 1.0F;
      effectGeometry31.a(matrices28.peek(), amount234, amount232 + 0.2F - 0.18F * amount236, 0.0F, 0.025000002F, EffectRenderLayers.c(-1, 0.9F * (1.0F - amount236)), 0, 0.0F);
   }

   private static void q(WorldModelRenderer worldModelRenderer36, EffectGeometry effectGeometry32, int value105, float amount237) {
      MatrixStack matrices29 = worldModelRenderer36.a_method286();
      float amount238 = 0.28700003F;
      float amount239 = -0.029999997F;
      int value106 = WorldModelRenderer.f(value105, -1, 0.2F);
      float amount240 = 0.85F + 0.15F * MathHelper.sin(amount237 * 7.0F) * MathHelper.sin(amount237 * 2.3F);

      for (int index68 = -1; index68 <= 1; index68 += 2) {
         float[][] values80 = new float[][]{
            {index68 * 0.027999999F, amount239 + 0.033999998F, amount238},
            {index68 * 0.21400002F, amount239 + 0.042000003F, amount238 - 0.011999999F},
            {index68 * 0.19799998F, amount239 - 0.057999995F, amount238 - 0.01F},
            {index68 * 0.05F, amount239 - 0.06999999F, amount238}
         };
         worldModelRenderer36.a(2, WorldModelRenderer.f(-15986922, value105, 0.21999998F));
         worldModelRenderer36.a(
            values80[0][0],
            values80[0][1],
            values80[0][2],
            values80[1][0],
            values80[1][1],
            values80[1][2],
            values80[2][0],
            values80[2][1],
            values80[2][2],
            values80[3][0],
            values80[3][1],
            values80[3][2]
         );
         float[][] values81 = new float[][]{values80[0], values80[1], values80[2], values80[3], values80[0]};
         worldModelRenderer36.a(3, value106);
         worldModelRenderer36.a(values81, 0.0041999994F, 5);
         effectGeometry32.a(matrices29.peek(), values81, false, 0.022000002F * amount240, 0.022000002F * amount240, value106 & 16777215, 0.6F, 0.6F, amount237 * 0.08F, 9);
         worldModelRenderer36.a(4, -14933976);
         worldModelRenderer36.a(
            new float[][]{
               {index68 * 0.21199998F, amount239 + 0.03F, amount238 - 0.011999999F},
               {index68 * 0.29F, amount239 + 0.027999999F, amount238 - 0.05F},
               {index68 * 0.3F, amount239 + 0.025999999F, 0.15F},
               {index68 * 0.3F, amount239 + 0.02F, -0.020000001F},
               {index68 * 0.292F, amount239 - 0.02F, -0.07999999F}
            },
            0.0055000004F,
            6
         );
      }

      worldModelRenderer36.a(3, value106);
      worldModelRenderer36.a(new float[][]{{-0.029999997F, amount239 + 0.025999999F, amount238 + 0.002F}, {0.03F, amount239 + 0.025999999F, amount238 + 0.002F}}, 0.004F, 5);
   }

   private static void n(WorldModelRenderer worldModelRenderer37, EffectGeometry effectGeometry33, int value107, float amount241) {
      MatrixStack matrices30 = worldModelRenderer37.a_method286();
      byte value108 = 40;
      byte value109 = 6;
      float[][] values82 = a(0.1F, value108);
      float[][][] values83 = new float[value108 + 1][value109 + 1][];
      int[] values84 = new int[value108 + 1];

      for (int index69 = 0; index69 <= value108; index69++) {
         float amount242 = (float)index69 / value108 * 2.0F - 1.0F;
         float amount243 = 0.040000003F - 0.02F * amount242 * amount242;
         float amount244 = -0.10500001F + 0.034999996F * amount242 * amount242;

         for (int index70 = 0; index70 <= value109; index70++) {
            float amount245 = (float)index70 / value109;
            float amount246 = amount244 + (amount243 - amount244) * amount245;
            values83[index69][index70] = new float[]{values82[index69][0], amount246, values82[index69][1]};
         }

         int value110 = WorldModelRenderer.f(value107, -8394497, 0.55F);
         int value111 = WorldModelRenderer.f(value107, -28720, 0.55F);
         values84[index69] = amount242 < 0.0F ? WorldModelRenderer.f(value107, value110, -amount242) : WorldModelRenderer.f(value107, value111, amount242);
      }

      worldModelRenderer37.a(2, value107);
      worldModelRenderer37.a(values83, values84);
      worldModelRenderer37.a(1, -722689);
      float[][] values85 = new float[value108 + 1][];
      float[][] values86 = new float[value108 + 1][];

      for (int index71 = 0; index71 <= value108; index71++) {
         values85[index71] = values83[index71][value109];
         values86[index71] = values83[index71][0];
      }

      worldModelRenderer37.a(values85, 0.0055000004F, 6);
      worldModelRenderer37.a(values86, 0.0055000004F, 6);

      for (int index72 = -1; index72 <= 1; index72 += 2) {
         matrices30.push();
         matrices30.translate(index72 * 0.30400005F, -0.035999995F, 0.1F);
         matrices30.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
         worldModelRenderer37.a(-0.011999999F, 0.011999999F, 0.027999999F, 0.023999998F, 18, true, true);
         matrices30.pop();
      }

      int value112 = Math.round((MathHelper.sin(amount241 * 1.25F) * 0.46000004F + 0.5F) * value108);
      float[] values87 = values82[Math.max(0, Math.min(value108, value112))];
      effectGeometry33.a(
         matrices30.peek(), values87[0] * 1.0400001F, -0.032999996F, values87[1] * 1.0400001F, 0.059999995F, EffectRenderLayers.c(WorldModelRenderer.f(value107, -1, 0.6F) & 16777215, 0.75F), 3, 0.0F
      );
      float[][] values88 = new float[value108 + 1][];

      for (int index73 = 0; index73 <= value108; index73++) {
         values88[index73] = new float[]{values86[index73][0], values86[index73][1] - 0.004F, values86[index73][2]};
      }

      effectGeometry33.a(matrices30.peek(), values88, false, 0.02F, 0.02F, value107 & 16777215, 0.32000002F, 0.32000002F, amount241 * 0.05F, 9);
   }

   public enum Mode {
      NONE,
      GLOVES,
      GAUNTLETS,
      BRACERS,
      WRAPS,
      CIRCUIT,
      CLAWS,
      BOXING,
      MITTENS,
      FLAME,
      FROST,
      ROBOT,
      BANGLES,
      WATCH,
      BUCKLER,
      BLADE,
      CRYSTAL,
      VINES,
      BONE,
      RUNES,
      CHAINS,
      CANNON,
      DRAGONSCALE,
      TESLA,
      RINGS,
      LOBSTER;
   }

   public enum Mode2 {
      NONE,
      PACK,
      SHEATH,
      CORE,
      QUIVER,
      JETPACK,
      TAIL,
      SCARF,
      CAPE,
      SHIELD,
      GUITAR,
      CROSSED,
      AURA,
      CLOCKWORK,
      TANK,
      BALLOON,
      TEDDY,
      LANTERN,
      SCROLLS,
      SPIRIT,
      BANNER,
      SPIDER,
      TENTACLES,
      BLADES,
      SURFBOARD,
      SHELL;
   }

   public enum Mode3 {
      NONE,
      VISOR,
      ROUND,
      MASK,
      NEON,
      KITSUNE,
      MASQUERADE,
      MONOCLE,
      BANDANA,
      HEARTS,
      GOGGLES,
      AVIATORS,
      STARS,
      CYBER,
      ONI,
      SKI,
      EYEPATCH,
      RESPIRATOR,
      BUTTERFLY,
      MENPO,
      HOLOGRAM,
      PLAGUE,
      VR,
      SKULL,
      HOCKEY,
      MUSTACHE;
   }

   public enum Mode4 {
      NONE,
      BOOTS,
      SNEAKERS,
      SABATONS,
      WINGED,
      BLAZE,
      COWBOY,
      ASTRO,
      SLIPPERS,
      ICE,
      ROCKET,
      GETA,
      MECH,
      CRYSTAL,
      HIKING,
      SOCKS,
      FOREST,
      HOVER,
      PAWS,
      SPIKES,
      SAMURAI,
      ROLLERS,
      VALENKI,
      LAVA,
      FLIPPERS,
      DRAGONCLAW;
   }
}
