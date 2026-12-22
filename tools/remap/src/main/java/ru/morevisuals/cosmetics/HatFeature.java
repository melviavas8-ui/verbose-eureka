package ru.morevisuals.cosmetics;

import java.util.Locale;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.render.world.EffectRenderLayers;
import ru.morevisuals.render.world.EffectGeometry;
import ru.morevisuals.render.model.WorldModelRenderer;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.geometry.EffectColor;
import ru.morevisuals.events.Subscriptions;

public final class HatFeature extends Feature {
   private SettingTypes.BooleanSetting r;
   SettingTypes.EnumSetting y;
   public int ub;
   public int vf;
   private static final int vk = -2052530;
   SettingTypes.ColorChoiceSetting a;
   SettingTypes.FloatSetting j;
   public static final String bi = "cosmetic.hat";
   private static final int kg = -722689;

   public HatFeature() {
      super(
         FeatureDescriptor.b("cosmetic.hat")
            .a(FeatureCategory.COSMETICS)
            .a("hat")
            .a(0, 0)
            .c(
               "hats",
               "hat",
               "china hat",
               "шляпа",
               "шляпы",
               "корона",
               "ушки",
               "нимб",
               "кепка",
               "цилиндр",
               "венок",
               "лавр",
               "рожки",
               "колпак",
               "шапка",
               "зайка",
               "пропеллер",
               "мухомор",
               "обруч",
               "наушники",
               "ковбойская"
            )
            .a()
      );
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.y = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", HatFeature.Mode.class, HatFeature.Mode.DROP));
      this.a = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.j = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".size", 0.8F, 1.2F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %"));
      this.r = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hd", true));
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      CosmeticLayers.bd();
      subscriptions.a(ClientTickChannel.a, client2 -> CosmeticRenderer.iq());
   }

   public static float s() {
      return (float)(System.nanoTime() % 576000000000L / 1.0E9);
   }

   void a(PlayerEntityModel playerEntityModel, WorldModelRenderer worldModelRenderer, EffectGeometry effectGeometry, PlayerEntityRenderState playerEntityRenderState, WingAnimation wingAnimation, float amount, CosmeticState cosmeticState) {
      HatFeature.Mode mode = cosmeticState.hat();
      if (mode != null) {
         MatrixStack matrices = worldModelRenderer.a_method286();
         matrices.push();

         try {
            CosmeticLayers.b(playerEntityModel, matrices);
            boolean enabled = !playerEntityRenderState.equippedHeadStack.isEmpty() || playerEntityRenderState.wearingSkullType != null;
            matrices.translate(0.0F, 0.46875F + (enabled ? 0.06999999F : 0.0F), 0.0F);
            wingAnimation.a(matrices, mode == HatFeature.Mode.HALO ? 0.5F : (mode != HatFeature.Mode.HEADPHONES && mode != HatFeature.Mode.CIRCLET ? 1.0F : 0.25F));
            float amount2 = cosmeticState.hatSize();
            matrices.scale(amount2, amount2, amount2);
            int value = effectGeometry.az() ? 0 : 1;
            int value2 = cosmeticState.hatTint().by();
            CosmeticRenderer cosmeticRenderer = a(mode);
            if (cosmeticRenderer != null && CosmeticLayers.a != null) {
               matrices.translate(0.0F, -0.46875F, 0.0F);
               cosmeticRenderer.a(matrices, CosmeticLayers.a, value2, new CosmeticRenderer.Data(wingAnimation, amount, 0.0F, 0.0F, CosmeticLayers.bn), effectGeometry);
            } else {
               a(mode, worldModelRenderer, effectGeometry, 0xFF000000 | value2, amount, wingAnimation);
            }

            if (!effectGeometry.az() || value > 0) {
               this.vf++;
            }

            this.ub++;
         } finally {
            matrices.pop();
         }
      }
   }

   public static void a(HatFeature.Mode mode2, WorldModelRenderer worldModelRenderer2, EffectGeometry effectGeometry2, int value3, float amount3, WingAnimation wingAnimation2) {
      switch (mode2) {
         case DROP:
            e(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case TOP_HAT:
            h(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case CROWN:
            l(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case EARS:
            m(worldModelRenderer2, effectGeometry2, value3, amount3, wingAnimation2);
            break;
         case HALO:
            c(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case CAP:
            u(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case WREATH:
            b(worldModelRenderer2, effectGeometry2, value3, amount3, wingAnimation2);
            break;
         case LAUREL:
            j(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case HORNS:
            r(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case WITCH:
            f(worldModelRenderer2, effectGeometry2, value3, amount3, wingAnimation2);
            break;
         case BEANIE:
            j(worldModelRenderer2, effectGeometry2, value3, amount3, wingAnimation2);
            break;
         case BUNNY:
            h(worldModelRenderer2, effectGeometry2, value3, amount3, wingAnimation2);
            break;
         case PROPELLER:
            d(worldModelRenderer2, effectGeometry2, value3, amount3, wingAnimation2);
            break;
         case MUSHROOM:
            t(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case CIRCLET:
            s(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case HEADPHONES:
            o(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case ICE_CROWN:
            g(worldModelRenderer2, effectGeometry2, value3, amount3);
            break;
         case COWBOY:
            k(worldModelRenderer2, effectGeometry2, value3, amount3);
      }
   }

   public static @Nullable CosmeticRenderer a(HatFeature.Mode mode3) {
      return mode3.ordinal() < HatFeature.Mode.USHANKA.ordinal()
            && ClientRuntime.a_method249().b("cosmetic.hat") instanceof HatFeature hatFeature
            && hatFeature.r != null
            && !hatFeature.r.a()
         ? null
         : CosmeticRenderer.a_method27("hat/" + mode3.name().toLowerCase(Locale.ROOT));
   }

   public static WingAnimation a() {
      return WingAnimation.c;
   }

   private static float x(float amount4) {
      return amount4 - (float)Math.floor(amount4);
   }

   static float h(float amount5, float amount6) {
      float amount7 = MathHelper.sin(amount5 * 1.9F + amount6 * 2.7F) * 0.5F + 0.5F;
      return amount7 * amount7 * amount7 * amount7 * amount7 * amount7;
   }

   private static float s(float amount8) {
      return 0.011999999F + 0.26999998F * (1.0F - (float)Math.pow(amount8, 0.8199999928474425));
   }

   private static void e(WorldModelRenderer worldModelRenderer3, EffectGeometry effectGeometry3, int value4, float amount9) {
      MatrixStack matrices2 = worldModelRenderer3.a_method286();
      float[][] values = new float[14][];

      for (int index = 0; index < values.length; index++) {
         float amount10 = index / (values.length - 1.0F);
         values[index] = new float[]{0.5F * amount10, s(amount10)};
      }

      worldModelRenderer3.a(5, WorldModelRenderer.f(-2300948, value4, 0.45F));
      worldModelRenderer3.a(values, 64);
      worldModelRenderer3.a(7, WorldModelRenderer.f(-15723491, value4, 0.27999997F));
      worldModelRenderer3.a(new float[][]{{0.48800004F, 0.0060000005F}, {0.36000004F, 0.027999999F}, {0.18F, 0.044000003F}, {0.0F, 0.05F}}, 64);
      worldModelRenderer3.a(1, -722689);
      matrices2.push();
      matrices2.translate(0.0F, 0.011999999F, 0.0F);
      worldModelRenderer3.a(0.5F, 0.015999999F, 64, 10);
      matrices2.pop();
      int value5 = WorldModelRenderer.f(value4, -1, 0.2F);
      worldModelRenderer3.a(3, value5);
      matrices2.push();
      matrices2.translate(0.0F, -0.0049999994F, 0.0F);
      worldModelRenderer3.a(0.48000002F, 0.0055000004F, 64, 6);
      matrices2.pop();
      worldModelRenderer3.a(1, -722689);
      worldModelRenderer3.a(0.0F, 0.28400004F, 0.0F, 0.020999998F, 1.0F, 7, 14);
      worldModelRenderer3.a(5, WorldModelRenderer.f(-1051398, value4, 0.3F));

      for (int index2 = 0; index2 < 3; index2++) {
         float amount11 = amount9 / 3.8F + index2 / 3.0F;
         float amount12 = x(amount11);
         float amount13 = index2 * 2.0899997F + 0.6F + (float)Math.floor(amount11) * 1.7F;
         float amount14 = 0.015000001F + 0.008999999F * Math.min(1.0F, amount12 / 0.85F);
         float amount15;
         float amount16;
         if (amount12 < 0.85F) {
            float amount17 = amount12 / 0.85F;
            amount15 = 0.1F + 0.88000005F * amount17 * amount17;
            amount16 = s(amount15) + amount14 * 0.6F;
         } else {
            float amount18 = (amount12 - 0.85F) / 0.15F;
            amount15 = 0.98F + 0.059999995F * amount18;
            amount16 = s(0.98F) + amount14 * 0.6F - 0.3F * amount18 * amount18;
            amount14 *= 1.0F - 0.55F * amount18;
         }

         worldModelRenderer3.a(MathHelper.cos(amount13) * 0.5F * amount15, amount16, MathHelper.sin(amount13) * 0.5F * amount15, amount14, 0.85F, 5, 10);
      }

      effectGeometry3.a(matrices2.peek(), EffectGeometry.b(0.48000002F, -0.0049999994F, 72), true, 0.031999998F, 0.031999998F, value5 & 16777215, 0.5F, 0.5F, amount9 * 0.040000003F, 9);
      effectGeometry3.a(matrices2.peek(), 0.0F, 0.28999996F, 0.0F, 0.05F + 0.05F * h(amount9, 0.0F), EffectRenderLayers.c(16777215, 0.85F), 3, 0.0F);
   }

   private static void j(WorldModelRenderer worldModelRenderer4, EffectGeometry effectGeometry4, int value6, float amount19) {
      MatrixStack matrices3 = worldModelRenderer4.a_method286();
      byte value7 = 64;
      float[][] values2 = CosmeticLayers.a(0.26999998F, 0.06999999F, value7);
      int value8 = WorldModelRenderer.f(-2052530, value6, 0.15999998F);
      int value9 = WorldModelRenderer.f(value8, -10864110, 0.35F);

      for (int index3 = -1; index3 <= 1; index3 += 2) {
         int value10 = value7 / 2 - 3;
         float[][] values3 = new float[value10][];

         for (int index4 = 0; index4 < value10; index4++) {
            float[] values4 = values2[index3 > 0 ? 1 + index4 : (value7 - 1 - index4) % value7];
            float amount20 = (float)index4 / (value10 - 1);
            values3[index4] = new float[]{values4[0], -0.034999996F + 0.03F * amount20, values4[1]};
         }

         worldModelRenderer4.a(1, value9);
         worldModelRenderer4.a(values3, 0.0065000006F, 6);

         for (int index5 = 1; index5 < value10 - 1; index5 += 2) {
            float[] values5 = values3[index5];
            float[] values6 = values3[index5 + 1];
            float amount21 = values6[0] - values5[0];
            float amount22 = values6[2] - values5[2];
            float amount23 = 0.6499999F + 0.35F * index5 / value10;

            for (int index6 = -1; index6 <= 1; index6 += 2) {
               matrices3.push();
               matrices3.translate(values5[0], values5[1], values5[2]);
               matrices3.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(amount21, amount22)));
               matrices3.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index3 * 22.0F));
               matrices3.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F - index6 * 32.0F));
               matrices3.scale(amount23, amount23, amount23);
               worldModelRenderer4.a(1, WorldModelRenderer.f(value8, -3384, 0.12F * ((index5 / 2 + (index6 > 0 ? 1 : 0)) % 2)));
               worldModelRenderer4.a(0.7F + 0.3F * ((index5 + index6) % 3) / 2.0F);
               worldModelRenderer4.a(0.08200001F, 0.03F, 0.42F, 5, 0.25999996F);
               matrices3.pop();
            }

            if (index5 % 6 == 3) {
               worldModelRenderer4.a(values5[0], values5[1] - 0.011999999F, values5[2], 0.008999999F, 1.0F, 5, 8);
            }
         }

         float[] values7 = values3[value10 - 1];
         worldModelRenderer4.a(values7[0], values7[1], values7[2], 0.01F, 1.0F, 5, 8);
      }

      float amount24 = amount19 * 0.21999998F % 1.0F;
      float[] values8 = values2[(int)(amount24 * value7) % value7];
      effectGeometry4.a(matrices3.peek(), values8[0] * 1.05F, 0.0F, values8[1] * 1.05F, 0.044999998F * (0.5F + 0.5F * h(amount19 * 1.5F, 2.0F)), EffectRenderLayers.c(-2856, 0.8F), 3, 0.0F);
   }

   private static void a(WorldModelRenderer worldModelRenderer5, int value11, int value12) {
      byte value13 = 64;
      byte value14 = 5;
      float amount25 = 0.22599998F;
      float amount26 = 0.36999997F;
      float amount27 = 0.011999999F;
      float amount28 = 0.054999996F;
      float[][][] values9 = new float[value13 + 1][value14 + 1][];

      for (int index7 = 0; index7 <= value13; index7++) {
         double amount29 = 6.283185307179585 * index7 / value13;
         float amount30 = (float)Math.cos(amount29);
         float amount31 = (float)Math.sin(amount29);

         for (int index8 = 0; index8 <= value14; index8++) {
            float amount32 = (float)index8 / value14;
            float amount33 = amount25 + (amount26 - amount25) * amount32;
            float amount34 = amount28 * amount32 * amount32 * amount30 * amount30;
            values9[index7][index8] = new float[]{amount30 * amount33, amount34, amount31 * amount33};
         }
      }

      worldModelRenderer5.a(7, value11);

      for (int index9 = 0; index9 < value13; index9++) {
         for (int index10 = 0; index10 < value14; index10++) {
            float[] values10 = values9[index9][index10];
            float[] values11 = values9[index9 + 1][index10];
            float[] values12 = values9[index9 + 1][index10 + 1];
            float[] values13 = values9[index9][index10 + 1];
            worldModelRenderer5.a(values10[0], values10[1], values10[2], values13[0], values13[1], values13[2], values12[0], values12[1], values12[2], values11[0], values11[1], values11[2]);
            worldModelRenderer5.a(
               values10[0],
               values10[1] - amount27,
               values10[2],
               values11[0],
               values11[1] - amount27,
               values11[2],
               values12[0],
               values12[1] - amount27,
               values12[2],
               values13[0],
               values13[1] - amount27,
               values13[2]
            );
         }
      }

      worldModelRenderer5.a(7, value12);

      for (int index11 = 0; index11 < value13; index11++) {
         float[] values14 = values9[index11][value14];
         float[] values15 = values9[index11 + 1][value14];
         worldModelRenderer5.a(
            values14[0],
            values14[1] + 0.003F,
            values14[2],
            values15[0],
            values15[1] + 0.003F,
            values15[2],
            values15[0],
            values15[1] - amount27 - 0.003F,
            values15[2],
            values14[0],
            values14[1] - amount27 - 0.003F,
            values14[2]
         );
      }
   }

   private static void h(WorldModelRenderer worldModelRenderer6, EffectGeometry effectGeometry5, int value15, float amount35, WingAnimation wingAnimation3) {
      MatrixStack matrices4 = worldModelRenderer6.a_method286();
      int value16 = WorldModelRenderer.f(value15, -1, 0.6F);
      int value17 = WorldModelRenderer.f(-19512, value15, 0.1F);
      float[][] values16 = new float[][]{
         {0.054999996F, 0.0F}, {0.061999995F, 0.059999995F}, {0.057999995F, 0.12999998F}, {0.045999996F, 0.19000001F}, {0.025999999F, 0.22499998F}
      };
      float[][] values17 = new float[][]{{0.045999996F, 0.0F}, {0.048000004F, 0.05F}, {0.040000003F, 0.10999999F}, {0.023999998F, 0.15999998F}, {0.0F, 0.18F}};
      float[] values18 = wingAnimation3.b(1.0F);

      for (int index12 = -1; index12 <= 1; index12 += 2) {
         float amount36 = (amount35 + (index12 > 0 ? 1.1F : 3.4F)) % 6.0999994F;
         float amount37 = amount36 < 0.25F ? MathHelper.sin(amount36 / 0.25F * 3.1415925F) : 0.0F;
         matrices4.push();
         matrices4.translate(index12 * 0.095000006F, -0.010000001F, -0.020000001F);
         matrices4.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index12 * 9.0F + (float)Math.toDegrees(values18[1]) * 0.6F));
         matrices4.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-8.0F - 10.0F * amount37 + (float)Math.toDegrees(values18[0]) * 0.55F + 2.0F * wingAnimation3.n(index12 * 2.0F)));
         a(worldModelRenderer6, values16, value16, value17);
         matrices4.translate(0.0F, 0.20999998F, 0.0F);
         float amount38 = index12 > 0 ? 38.0F : 8.0F;
         matrices4.multiply(
            RotationAxis.POSITIVE_X
               .rotationDegrees(-amount38 + (float)Math.toDegrees(values18[0]) * 1.2F - 18.0F * Math.max(0.0F, wingAnimation3.ak) * 3.0F + 4.0F * wingAnimation3.n(index12 * 3.6999998F))
         );
         a(worldModelRenderer6, values17, value16, value17);
         matrices4.pop();
      }
   }

   private static void u(WorldModelRenderer worldModelRenderer7, EffectGeometry effectGeometry6, int value18, float amount39) {
      int value19 = WorldModelRenderer.f(value18, -14933976, 0.45F);
      float amount40 = 0.28499997F;
      float amount41 = 0.17499998F;
      float amount42 = 0.28499997F;
      float amount43 = 3.4F;
      float amount44 = -0.074999996F;
      MatrixStack matrices5 = worldModelRenderer7.a_method286();
      matrices5.push();
      matrices5.translate(0.0F, amount44, 0.0F);

      for (int index13 = 0; index13 < 6; index13++) {
         double amount45 = 6.283185307179585 * index13 / 6.0;
         double amount46 = 6.283185307179585 * (index13 + 1) / 6.0;
         worldModelRenderer7.a(7, WorldModelRenderer.f(value19, index13 % 2 == 0 ? -1 : -16777216, 0.05F));
         worldModelRenderer7.a(amount40, amount41, amount42, amount43, 10, 8, amount45, amount46);
         worldModelRenderer7.a(7, WorldModelRenderer.f(value19, -16777216, 0.4F));
         worldModelRenderer7.a(amount40 * 1.0060002F, amount41 * 1.0060002F, amount42 * 1.0060002F, amount43, 10, 1, amount46 - 0.011999999999999999, amount46 + 0.011999999999999999);
      }

      worldModelRenderer7.a(7, WorldModelRenderer.f(value19, -16777216, 0.25F));
      worldModelRenderer7.a(0.0F, amount41, 0.0F, 0.03F, 0.55F, 5, 12);
      worldModelRenderer7.a(1, value18);
      byte value20 = 48;

      for (int index14 = 0; index14 < value20; index14++) {
         double amount47 = 6.283185307179585 * index14 / value20;
         double amount48 = 6.283185307179585 * (index14 + 1) / value20;
         float[] values19 = WorldModelRenderer.a(amount40 * 1.0119998F, amount42 * 1.0119998F, amount43, amount47);
         float[] values20 = WorldModelRenderer.a(amount40 * 1.0119998F, amount42 * 1.0119998F, amount43, amount48);
         worldModelRenderer7.a(values19[0], -0.0039999997F, values19[1], values20[0], -0.0039999997F, values20[1], values20[0], 0.025999999F, values20[1], values19[0], 0.025999999F, values19[1]);
      }

      worldModelRenderer7.a(5, WorldModelRenderer.f(-1510145, value18, 0.35F));
      matrices5.push();
      matrices5.translate(0.0F, 0.08499999F, amount42 * 0.92999995F);
      matrices5.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-18.0F));
      worldModelRenderer7.a(0.0F, 0.0F, 0.0F, 0.025999999F, 1.0F, 6, 12);
      worldModelRenderer7.a(0.017999997F, 0.054999996F, 0.020999998F, 0.0F, 12, false, false);
      effectGeometry6.a(matrices5.peek(), -0.008000001F, 0.01F, 0.025999999F, 0.040000003F * h(amount39, 2.0F), EffectRenderLayers.c(16777215, 0.8F), 3, 0.0F);
      matrices5.pop();
      a(worldModelRenderer7, value19, value18, amount42);
      matrices5.pop();
   }

   private static void m(WorldModelRenderer worldModelRenderer8, EffectGeometry effectGeometry7, int value21, float amount49, WingAnimation wingAnimation4) {
      MatrixStack matrices6 = worldModelRenderer8.a_method286();
      int value22 = WorldModelRenderer.f(value21, -1, 0.5199999F);
      int value23 = WorldModelRenderer.f(-22074, value21, 0.12F);
      float[][] values21 = new float[][]{
         {0.10400001F, 0.0F}, {0.1F, 0.05F}, {0.08299999F, 0.10999999F}, {0.052000005F, 0.16799998F}, {0.017999997F, 0.21199998F}, {0.0F, 0.22800002F}
      };
      float[] values22 = wingAnimation4.b(0.35F);

      for (int index15 = -1; index15 <= 1; index15 += 2) {
         float amount50 = (amount49 + (index15 > 0 ? 0.0F : 2.6F)) % 5.3F;
         float amount51 = amount50 < 0.3F ? MathHelper.sin(amount50 / 0.3F * 3.1415925F) : 0.0F;
         matrices6.push();
         matrices6.translate(index15 * 0.14499998F, -0.044999998F, -0.010000001F);
         matrices6.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index15 * (14.0F + 12.0F * amount51) + (float)Math.toDegrees(values22[1])));
         matrices6.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-6.0F - 16.0F * amount51 + (float)Math.toDegrees(values22[0]) + 3.0F * wingAnimation4.n(index15)));
         worldModelRenderer8.a(7, value22);
         worldModelRenderer8.a(values21, 18, 2.821592653589793, 6.603185307179587);
         matrices6.push();
         matrices6.translate(0.0F, 0.01F, 0.0060000005F);
         matrices6.scale(0.8F, 0.8600001F, 0.6F);
         worldModelRenderer8.a(7, value23);
         worldModelRenderer8.a(values21, 14, 3.0915926535897937, 6.333185307179587);
         matrices6.pop();
         worldModelRenderer8.a(7, WorldModelRenderer.f(value23, -1, 0.6F));
         matrices6.push();
         matrices6.translate(0.0F, 0.011999999F, 0.03F);
         matrices6.multiply(RotationAxis.POSITIVE_X.rotationDegrees(12.0F));
         worldModelRenderer8.c(0.08499999F, 0.05F, 0.35F, 6);
         matrices6.pop();
         worldModelRenderer8.a(7, WorldModelRenderer.f(value22, -1, 0.35F));
         matrices6.push();
         matrices6.translate(0.0F, 0.20800002F, -0.010000001F);
         matrices6.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-25.0F));
         worldModelRenderer8.c(0.044999998F, 0.025999999F, 0.35F, 4);
         matrices6.pop();
         matrices6.pop();
      }
   }

   private static void k(WorldModelRenderer worldModelRenderer9, EffectGeometry effectGeometry8, int value24, float amount52) {
      MatrixStack matrices7 = worldModelRenderer9.a_method286();
      int value25 = WorldModelRenderer.f(-8760010, value24, 0.14F);
      int value26 = WorldModelRenderer.f(-14018032, value24, 0.1F);
      worldModelRenderer9.a(7, value25);
      worldModelRenderer9.a(
         new float[][]{
            {0.23600002F, -0.0039999997F},
            {0.23999998F, 0.06999999F},
            {0.23199998F, 0.15F},
            {0.20999998F, 0.2F},
            {0.15999998F, 0.22199999F},
            {0.08F, 0.21400002F},
            {0.0F, 0.19000001F}
         },
         48
      );
      byte value27 = 64;
      byte value28 = 6;
      float amount53 = 0.23199998F;
      float amount54 = 0.47000003F;
      float amount55 = 0.011999999F;
      float[][][] values23 = new float[value27 + 1][value28 + 1][];

      for (int index16 = 0; index16 <= value27; index16++) {
         double amount56 = 6.283185307179585 * index16 / value27;
         float amount57 = (float)Math.cos(amount56);
         float amount58 = (float)Math.sin(amount56);

         for (int index17 = 0; index17 <= value28; index17++) {
            float amount59 = (float)index17 / value28;
            float amount60 = amount53 + (amount54 - amount53) * amount59;
            float amount61 = 0.10999999F * amount59 * amount59 * amount57 * amount57 - 0.03F * amount59 * amount58 * amount58;
            values23[index16][index17] = new float[]{amount57 * amount60, amount61, amount58 * amount60};
         }
      }

      worldModelRenderer9.a(7, value25);

      for (int index18 = 0; index18 < value27; index18++) {
         for (int index19 = 0; index19 < value28; index19++) {
            float[] values24 = values23[index18][index19];
            float[] values25 = values23[index18 + 1][index19];
            float[] values26 = values23[index18 + 1][index19 + 1];
            float[] values27 = values23[index18][index19 + 1];
            worldModelRenderer9.a(values24[0], values24[1], values24[2], values27[0], values27[1], values27[2], values26[0], values26[1], values26[2], values25[0], values25[1], values25[2]);
            worldModelRenderer9.a(
               values24[0],
               values24[1] - amount55,
               values24[2],
               values25[0],
               values25[1] - amount55,
               values25[2],
               values26[0],
               values26[1] - amount55,
               values26[2],
               values27[0],
               values27[1] - amount55,
               values27[2]
            );
         }
      }

      worldModelRenderer9.a(11, value26);
      worldModelRenderer9.a(new float[][]{{0.24149999F, 0.008000001F}, {0.24249999F, 0.040000003F}, {0.24049999F, 0.059999995F}}, 48);
      worldModelRenderer9.a(1, WorldModelRenderer.f(-722689, value24, 0.3F));

      for (int index20 = 0; index20 < 12; index20++) {
         double amount62 = 6.283185307179585 * index20 / 12.0;
         worldModelRenderer9.a((float)Math.cos(amount62) * 0.24499999F, 0.033999998F, (float)Math.sin(amount62) * 0.24499999F, 0.0074999994F, 0.8F, 4, 8);
      }

      effectGeometry8.a(matrices7.peek(), 0.0F, 0.033999998F, 0.25F, 0.03F * h(amount52, 6.0F), EffectRenderLayers.c(-1, 0.8F), 3, 0.0F);
   }

   private static void r(WorldModelRenderer worldModelRenderer10, EffectGeometry effectGeometry9, int value29, float amount63) {
      MatrixStack matrices8 = worldModelRenderer10.a_method286();
      byte value30 = 15;
      int value31 = WorldModelRenderer.f(-14937064, value29, 0.12F);
      int value32 = WorldModelRenderer.f(value29, -3360, 0.35F);

      for (int index21 = -1; index21 <= 1; index21 += 2) {
         float[][] values28 = new float[value30][];
         float[] values29 = new float[value30];
         int[] values30 = new int[value30];
         float amount64 = index21 * 0.15F;
         float amount65 = -0.020000001F;
         float amount66 = 0.06999999F;

         for (int index22 = 0; index22 < value30; index22++) {
            float amount67 = (float)index22 / (value30 - 1);
            values28[index22] = new float[]{amount64, amount65, amount66};
            values29[index22] = 0.052000005F * (1.0F - 0.92F * amount67) * (index22 % 2 == 0 ? 1.0599998F : 0.9700001F);
            values30[index22] = (index22 % 2 == 0 ? 230 : 255) << 24 | WorldModelRenderer.f(value31, value32, amount67 * amount67) & 16777215;
            float amount68 = 0.25F + 1.8499999F * amount67;
            float amount69 = 0.03F * (1.0F - 0.35F * amount67);
            amount65 += MathHelper.cos(amount68) * amount69;
            amount66 -= MathHelper.sin(amount68) * amount69;
            amount64 += index21 * amount69 * (0.32000002F - 0.2F * amount67);
         }

         worldModelRenderer10.a(11, value31);
         worldModelRenderer10.a(values28, values29, values30, 10, true);
         float[] values31 = values28[value30 - 1];
         effectGeometry9.a(matrices8.peek(), values31[0], values31[1], values31[2], 0.05F, EffectRenderLayers.c(value29 & 16777215, 0.45F + 0.25F * MathHelper.sin(amount63 * 2.0F + index21)), 0, 0.0F);
      }
   }

   private static void j(WorldModelRenderer worldModelRenderer11, EffectGeometry effectGeometry10, int value33, float amount70, WingAnimation wingAnimation5) {
      MatrixStack matrices9 = worldModelRenderer11.a_method286();
      int value34 = WorldModelRenderer.f(value33, -14012872, 0.35F);
      int value35 = WorldModelRenderer.f(value34, -16777216, 0.12F);
      matrices9.push();
      matrices9.translate(0.0F, -0.10000001F, 0.0F);
      worldModelRenderer11.a(9, value34);
      worldModelRenderer11.a(0.28800002F, 0.33000004F, 0.28800002F, 3.0999997F, 10, 48, 0.0, 6.283185307179585);
      matrices9.pop();
      byte value36 = 96;
      float[][] values32 = CosmeticLayers.a(0.3F, 0.08499999F, value36);

      for (int index23 = 0; index23 < value36; index23++) {
         float[] values33 = values32[index23];
         float[] values34 = values32[(index23 + 1) % value36];
         float amount71 = index23 % 2 == 0 ? 1.0F : 1.0349998F;
         worldModelRenderer11.a(9, index23 % 2 == 0 ? value35 : WorldModelRenderer.f(value35, -1, 0.059999995F));
         worldModelRenderer11.a(index23 % 2 == 0 ? 0.75F : 1.0F);
         worldModelRenderer11.a(
            values33[0] * amount71,
            -0.125F,
            values33[1] * amount71,
            values34[0] * amount71,
            -0.125F,
            values34[1] * amount71,
            values34[0] * amount71,
            -0.034999996F,
            values34[1] * amount71,
            values33[0] * amount71,
            -0.034999996F,
            values33[1] * amount71
         );
      }

      float[][] values35 = new float[value36 + 1][];

      for (int index24 = 0; index24 <= value36; index24++) {
         float[] values36 = values32[index24 % value36];
         values35[index24] = new float[]{values36[0] * 1.0199999F, -0.034999996F, values36[1] * 1.0199999F};
      }

      worldModelRenderer11.a(9, value35);
      worldModelRenderer11.a(values35, 0.010999999F, 6);
      matrices9.push();
      matrices9.translate(0.10999999F, -0.07999999F, 0.31199998F);
      worldModelRenderer11.a(11, -11914202);
      worldModelRenderer11.a(-0.027999999F, -0.017999997F, 0.0F, 0.027999999F, 0.017999997F, 0.0060000005F);
      matrices9.pop();
      float[] values37 = wingAnimation5.b(1.0F);
      float amount72 = (float)Math.sin(values37[1]) * 0.059999995F;
      float amount73 = (float)Math.sin(values37[0]) * 0.06999999F;
      float amount74 = 0.24499999F + Math.max(-0.029999997F, Math.min(0.05F, -wingAnimation5.ak * 0.35F)) + 0.004F * MathHelper.sin(amount70 * 2.2F);
      worldModelRenderer11.a(9, WorldModelRenderer.f(value33, -1, 0.42F));
      worldModelRenderer11.a(new float[][]{{0.0F, 0.20999998F, 0.0F}, {amount72 * 0.5F, amount74 - 0.03F, amount73 * 0.5F}}, 0.011999999F, 6);
      worldModelRenderer11.a(amount72, amount74, amount73, 0.06999999F, 0.12F, 9, 16, 3);
   }

   private static void t(WorldModelRenderer worldModelRenderer12, EffectGeometry effectGeometry11, int value37, float amount75) {
      MatrixStack matrices10 = worldModelRenderer12.a_method286();
      int value38 = WorldModelRenderer.f(-2936534, value37, 0.3F);
      int value39 = -857896;
      float[][] values38 = new float[][]{
         {0.35500002F, -0.011999999F},
         {0.38500002F, 0.011999999F},
         {0.36999997F, 0.059999995F},
         {0.32000002F, 0.12999998F},
         {0.23999998F, 0.19000001F},
         {0.12999998F, 0.22800002F},
         {0.0F, 0.23999998F}
      };
      worldModelRenderer12.a(11, value38);
      worldModelRenderer12.a(values38, 56);
      worldModelRenderer12.a(0, value39);

      for (int index25 = 0; index25 < 48; index25++) {
         double amount76 = 6.283185307179585 * index25 / 48.0;
         float amount77 = (float)Math.cos(amount76);
         float amount78 = (float)Math.sin(amount76);
         worldModelRenderer12.a(0.55F);
         worldModelRenderer12.a(
            amount77 * 0.17000002F,
            0.03F,
            amount78 * 0.17000002F,
            amount77 * 0.36000004F,
            -0.008000001F,
            amount78 * 0.36000004F,
            amount77 * 0.36000004F,
            -0.0019999999F,
            amount78 * 0.36000004F,
            amount77 * 0.17000002F,
            0.040000003F,
            amount78 * 0.17000002F
         );
      }

      worldModelRenderer12.a(0, WorldModelRenderer.f(value39, -16777216, 0.15F));
      worldModelRenderer12.a(new float[][]{{0.36000004F, -0.0060000005F}, {0.25F, 0.025999999F}, {0.15999998F, 0.036000002F}}, 48);
      float[][] values39 = new float[][]{
         {0.0F, 0.23999998F, 0.0F, 0.05F},
         {0.2F, 0.17000002F, 0.12F, 0.040000003F},
         {-0.15999998F, 0.18F, 0.17000002F, 0.044999998F},
         {0.05F, 0.15999998F, -0.25F, 0.038000003F},
         {-0.26999998F, 0.1F, -0.120000005F, 0.042000003F},
         {0.3F, 0.08F, -0.13000001F, 0.03F},
         {0.02F, 0.089999996F, 0.33000004F, 0.036000002F},
         {-0.31000003F, 0.059999995F, 0.17000002F, 0.027999999F},
         {0.25F, 0.05F, 0.26999998F, 0.03F},
         {-0.11000001F, 0.20999998F, -0.11000001F, 0.03F}
      };
      worldModelRenderer12.a(9, -330002);

      for (float[] values40 : values39) {
         matrices10.push();
         matrices10.translate(values40[0], values40[1], values40[2]);
         float amount79 = (float)Math.sqrt(values40[0] * values40[0] + values40[2] * values40[2]);
         matrices10.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(values40[0], values40[2])));
         matrices10.multiply(RotationAxis.POSITIVE_X.rotation((float)Math.atan2(amount79, 0.239999994635582) * 0.9F));
         worldModelRenderer12.a(0.0F, 0.0F, 0.0F, values40[3], values40[3] * 0.27999997F, values40[3] * 0.85F, 4, 10);
         matrices10.pop();
      }

      effectGeometry11.a(matrices10.peek(), -0.07999999F, 0.235F, 0.05F, 0.040000003F * h(amount75, 5.0F), EffectRenderLayers.c(-1, 0.7F), 3, 0.0F);
   }

   private static void l(WorldModelRenderer worldModelRenderer13, EffectGeometry effectGeometry12, int value40, float amount80) {
      MatrixStack matrices11 = worldModelRenderer13.a_method286();
      float amount81 = 0.26199996F;
      worldModelRenderer13.a(7, WorldModelRenderer.f(value40, -16120302, 0.62F));
      matrices11.push();
      matrices11.translate(0.0F, 0.02F, 0.0F);
      worldModelRenderer13.a(0.24800001F, 0.15F, 0.24800001F, 2.2F, 8, 32, 0.0, 6.283185307179585);
      matrices11.pop();
      worldModelRenderer13.a(1, -2052530);
      worldModelRenderer13.a(0.0F, 0.18800001F, 0.0F, 0.023999998F, 1.0F, 7, 14);
      worldModelRenderer13.a(-0.0039999997F, 0.20500001F, -0.0039999997F, 0.004F, 0.25F, 0.004F);
      worldModelRenderer13.a(-0.016000003F, 0.22599998F, -0.0039999997F, 0.015999999F, 0.23299998F, 0.004F);
      worldModelRenderer13.a(new float[][]{{amount81, -0.011999999F}, {amount81 + 0.005F, 0.03F}, {amount81, 0.07500001F}}, 64);
      matrices11.push();
      matrices11.translate(0.0F, -0.011999999F, 0.0F);
      worldModelRenderer13.a(amount81 + 0.002F, 0.010999999F, 64, 8);
      matrices11.translate(0.0F, 0.089999996F, 0.0F);
      worldModelRenderer13.a(amount81, 0.008000001F, 64, 8);
      matrices11.pop();

      for (int index26 = 0; index26 < 8; index26++) {
         float amount82 = index26 * 6.283186F / 8.0F + 1.5707963F;
         boolean enabled2 = index26 % 2 == 0;
         matrices11.push();
         matrices11.translate(MathHelper.cos(amount82) * amount81, 0.077999994F, MathHelper.sin(amount82) * amount81);
         matrices11.multiply(RotationAxis.POSITIVE_Y.rotation(-amount82 + 0.7853981F));
         worldModelRenderer13.a(1, -2052530);
         if (!enabled2) {
            worldModelRenderer13.a(0.0F, 0.07500001F, 0.03F, 0.003F, 4, false, false);
            matrices11.translate(0.0F, 0.08799999F, 0.0F);
            worldModelRenderer13.a(6, WorldModelRenderer.f(value40, -1, 0.15F));
            worldModelRenderer13.a(0.0139999995F, 0.0069999998F, 0.011999999F, 6);
         } else {
            worldModelRenderer13.a(0.0F, 0.15F, 0.036000002F, 0.003F, 4, false, false);
            matrices11.push();
            matrices11.multiply(RotationAxis.POSITIVE_Y.rotation(0.7853981F));

            for (int index27 = -1; index27 <= 1; index27 += 2) {
               matrices11.push();
               matrices11.translate(index27 * 0.0139999995F, 0.011999999F, 0.0F);
               matrices11.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index27 * 38.0F));
               worldModelRenderer13.c(0.07500001F, 0.036000002F, 0.45F, 5);
               matrices11.pop();
            }

            matrices11.pop();
            worldModelRenderer13.a(8, -527378);
            worldModelRenderer13.a(0.0F, 0.16799998F, 0.0F, 0.022000002F, 1.0F, 7, 14);
         }

         matrices11.pop();
      }

      for (int index28 = 0; index28 < 8; index28++) {
         float amount83 = (index28 + 0.5F) * 6.283186F / 8.0F + 1.5707963F;
         matrices11.push();
         matrices11.translate(MathHelper.cos(amount83) * (amount81 + 0.0060000005F), 0.031999998F, MathHelper.sin(amount83) * (amount81 + 0.0060000005F));
         matrices11.multiply(RotationAxis.POSITIVE_Y.rotation(-amount83));
         matrices11.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-90.0F));
         worldModelRenderer13.a(1, -2052530);
         worldModelRenderer13.a(0.016999999F, 0.004F, 14, 5);
         worldModelRenderer13.a(6, index28 % 2 == 0 ? value40 : -722177);
         worldModelRenderer13.a(0.015000001F, 0.0069999998F, 0.010999999F, 8);
         matrices11.pop();
      }

      matrices11.push();
      matrices11.translate(0.0F, 0.033000004F, amount81 + 0.008000001F);
      matrices11.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      worldModelRenderer13.a(1, -2052530);
      worldModelRenderer13.a(0.03F, 0.0060000005F, 20, 6);
      worldModelRenderer13.a(6, value40);
      worldModelRenderer13.a(0.027000003F, 0.011999999F, 0.02F, 10);
      matrices11.pop();
      int value41 = EffectRenderLayers.c(16777215, 0.9F);
      effectGeometry12.a(matrices11.peek(), 0.0F, 0.040000003F, amount81 + 0.03F, 0.03F + 0.06999999F * h(amount80, 0.0F), value41, 3, 0.0F);

      for (int index29 = 0; index29 < 8; index29 += 2) {
         float amount84 = index29 * 6.283186F / 8.0F + 1.5707963F;
         float amount85 = h(amount80, 1.3F + index29);
         if (amount85 > 0.02F) {
            effectGeometry12.a(matrices11.peek(), MathHelper.cos(amount84) * (amount81 + 0.01F), 0.25F, MathHelper.sin(amount84) * (amount81 + 0.01F), 0.059999995F * amount85, value41, 3, 0.0F);
         }
      }

      effectGeometry12.a(matrices11.peek(), 0.0F, 0.040000003F, amount81 + 0.02F, 0.059999995F, EffectRenderLayers.c(value40 & 16777215, 0.55F), 0, 0.0F);
   }

   private static void b(WorldModelRenderer worldModelRenderer14, EffectGeometry effectGeometry13, int value42, float amount86, WingAnimation wingAnimation6) {
      MatrixStack matrices12 = worldModelRenderer14.a_method286();
      byte value43 = 48;
      float[][] values41 = CosmeticLayers.a(0.27400002F, 0.06999999F, value43);
      float[][] values42 = new float[value43 + 1][];

      for (int index30 = 0; index30 <= value43; index30++) {
         float[] values43 = values41[index30 % value43];
         float amount87 = Math.max(0.0F, values43[1]) / 0.27400002F;
         values42[index30] = new float[]{values43[0], -0.029999997F - 0.027999999F * amount87 + 0.0060000005F * MathHelper.sin(index30 * 1.9F), values43[1]};
      }

      worldModelRenderer14.a(11, -12899810);
      worldModelRenderer14.a(values42, 0.010499999F, 6);

      for (int index31 = 0; index31 < value43; index31++) {
         float[] values44 = values42[index31];

         for (int index32 = -1; index32 <= 1; index32 += 2) {
            matrices12.push();
            matrices12.translate(values44[0], values44[1], values44[2]);
            matrices12.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(values44[0], values44[2])));
            matrices12.multiply(
               RotationAxis.POSITIVE_Z.rotationDegrees(index32 * (48.0F + 12.0F * MathHelper.sin(index31 * 1.7F)) + 7.0F * wingAnimation6.n(index31 * 0.36999997F + index32))
            );
            matrices12.multiply(RotationAxis.POSITIVE_X.rotationDegrees(38.0F + 16.0F * MathHelper.sin(index31 * 2.3F + index32)));
            float amount88 = 0.5F + 0.5F * MathHelper.sin(index31 * 0.9F + index32 * 1.3F);
            worldModelRenderer14.a(10, WorldModelRenderer.f(index31 % 3 == 0 ? -13868248 : -11826122, -5845150, 0.27999997F * amount88));
            worldModelRenderer14.a(0.55F + 0.45F * amount88);
            worldModelRenderer14.a(0.07400001F, 0.033999998F, 0.45F, 5, 0.3F);
            matrices12.pop();
         }
      }

      int[] values45 = new int[]{value43 / 2 - 9, value43 / 2 - 4, value43 / 2, value43 / 2 + 4, value43 / 2 + 9, value43 / 2 - 15, value43 / 2 + 15, 4, value43 - 4};

      for (int index33 = 0; index33 < values45.length; index33++) {
         float[] values46 = values42[values45[index33] % value43];
         float amount89 = index33 < 5 ? 1.0F : 0.8F;
         int value44 = index33 % 3 == 1 ? WorldModelRenderer.f(-1, value42, 0.18F) : WorldModelRenderer.f(value42, -1, 0.2F + 0.1F * (index33 % 2));
         matrices12.push();
         matrices12.translate(values46[0], values46[1] + 0.011999999F, values46[2]);
         matrices12.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(values46[0], values46[2])));
         matrices12.multiply(RotationAxis.POSITIVE_X.rotationDegrees(48.0F));
         matrices12.scale(amount89, amount89, amount89);

         for (int index34 = 0; index34 < 5; index34++) {
            matrices12.push();
            matrices12.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(index34 * 72.0F + index33 * 13.0F));
            matrices12.multiply(RotationAxis.POSITIVE_X.rotationDegrees(70.0F + 6.0F * wingAnimation6.n(index33 + index34)));
            worldModelRenderer14.a(10, value44);
            worldModelRenderer14.a(0.045999996F, 0.036000002F, 0.5799999F, 4, 0.15999998F);
            matrices12.pop();
         }

         worldModelRenderer14.a(9, index33 % 3 == 1 ? WorldModelRenderer.f(value42, -11174, 0.5F) : -868018);
         worldModelRenderer14.a(0.0F, 0.0060000005F, 0.0F, 0.013500001F, 0.15999998F, 5, 8, index33);
         matrices12.pop();
      }

      for (int index35 = 0; index35 < 3; index35++) {
         float amount90 = amount86 * 0.45F + index35 * 2.0939999F;
         effectGeometry13.a(
            matrices12.peek(),
            MathHelper.cos(amount90) * 0.33999997F,
            0.05F + 0.03F * MathHelper.sin(amount86 * 1.3F + index35),
            MathHelper.sin(amount90) * 0.33999997F,
            0.017999997F,
            EffectRenderLayers.c(WorldModelRenderer.f(value42, -2872, 0.6F) & 16777215, 0.55F + 0.3F * h(amount86, index35)),
            0,
            0.0F
         );
      }
   }

   private static void a(WorldModelRenderer worldModelRenderer15, float[][] values47, int value45, int value46) {
      MatrixStack matrices13 = worldModelRenderer15.a_method286();
      matrices13.push();
      matrices13.scale(1.0F, 1.0F, 0.42F);
      worldModelRenderer15.a(9, value45);
      worldModelRenderer15.a(values47, 14, 2.841592653589793, 6.583185307179585);
      matrices13.translate(0.0F, 0.004F, 0.01F);
      matrices13.scale(0.7200001F, 0.96000004F, 0.6F);
      worldModelRenderer15.a(7, value46);
      worldModelRenderer15.a(values47, 10, 3.0915926535897937, 6.333185307179587);
      matrices13.pop();
   }

   private static void s(WorldModelRenderer worldModelRenderer16, EffectGeometry effectGeometry14, int value47, float amount91) {
      MatrixStack matrices14 = worldModelRenderer16.a_method286();
      int value48 = WorldModelRenderer.f(-722689, value47, 0.2F);
      byte value49 = 64;
      float[][] values48 = CosmeticLayers.a(0.28199998F, 0.059999995F, value49);
      float[][] values49 = new float[value49 + 1][];

      for (int index36 = 0; index36 <= value49; index36++) {
         float[] values50 = values48[index36 % value49];
         float amount92 = Math.max(0.0F, values50[1]) / 0.28199998F;
         values49[index36] = new float[]{values50[0], -0.10000001F - 0.025000002F * amount92 * amount92, values50[1]};
      }

      worldModelRenderer16.a(1, value48);
      worldModelRenderer16.a(values49, 0.0074999994F, 6);

      for (int index37 = -1; index37 <= 1; index37 += 2) {
         for (int index38 = 0; index38 < 2; index38++) {
            matrices14.push();
            matrices14.translate(index37 * (0.034999996F + 0.031999998F * index38), -0.111999996F + 0.011999999F * index38, 0.29199997F);
            matrices14.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            worldModelRenderer16.a(0.011999999F - 0.003F * index38, 0.0028000001F, 16, 5);
            matrices14.pop();
         }
      }

      matrices14.push();
      matrices14.translate(0.0F, -0.12800002F, 0.29600003F);
      matrices14.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      worldModelRenderer16.a(1, value48);
      worldModelRenderer16.a(0.02F, 0.0045000003F, 20, 6);
      worldModelRenderer16.a(6, value47);
      worldModelRenderer16.a(0.017999997F, 0.008999999F, 0.0139999995F, 8);
      matrices14.pop();
      effectGeometry14.a(matrices14.peek(), 0.0F, -0.125F, 0.31000003F, 0.025000002F + 0.05F * h(amount91, 7.0F), EffectRenderLayers.c(-1, 0.85F), 3, 0.0F);
      effectGeometry14.a(matrices14.peek(), 0.0F, -0.12800002F, 0.30500004F, 0.05F, EffectRenderLayers.c(value47 & 16777215, 0.35F), 0, 0.0F);
   }

   private static void a(MatrixStack matrices15, float[] values51, float amount93) {
      matrices15.translate(values51[0], amount93, values51[1]);
      matrices15.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(values51[0], values51[1])));
   }

   private static void d(WorldModelRenderer worldModelRenderer17, EffectGeometry effectGeometry15, int value50, float amount94, WingAnimation wingAnimation7) {
      MatrixStack matrices16 = worldModelRenderer17.a_method286();
      float amount95 = 0.28599998F;
      float amount96 = 0.17000002F;
      float amount97 = 0.28599998F;
      float amount98 = 3.3000002F;
      matrices16.push();
      matrices16.translate(0.0F, -0.059999995F, 0.0F);

      for (int index39 = 0; index39 < 6; index39++) {
         double amount99 = 6.283185307179585 * index39 / 6.0;
         double amount100 = 6.283185307179585 * (index39 + 1) / 6.0;
         worldModelRenderer17.a(11, index39 % 2 == 0 ? WorldModelRenderer.f(value50, -15723488, 0.08F) : -920585);
         worldModelRenderer17.a(amount95, amount96, amount97, amount98, 9, 8, amount99, amount100);
      }

      worldModelRenderer17.a(1, -722689);
      worldModelRenderer17.a(0.0F, amount96, 0.0F, 0.025999999F, 0.6F, 5, 12);
      worldModelRenderer17.a(amount96, amount96 + 0.06999999F, 0.008999999F, 0.0069999998F, 8, false, true);
      matrices16.translate(0.0F, amount96 + 0.07199999F, 0.0F);
      float amount101 = amount94 * (2.2F + Math.min(18.0F, wingAnimation7.ju * 3.4F + wingAnimation7.ke * 8.0F));
      matrices16.multiply(RotationAxis.POSITIVE_Y.rotation(amount101));
      worldModelRenderer17.a(11, -11174);
      worldModelRenderer17.a(0.0F, 0.0F, 0.0F, 0.017999997F, 0.7F, 5, 10);

      for (int index40 = 0; index40 < 2; index40++) {
         matrices16.push();
         matrices16.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(index40 * 180.0F));
         matrices16.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
         matrices16.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(24.0F));
         worldModelRenderer17.a(11, index40 == 0 ? WorldModelRenderer.f(value50, -1, 0.25F) : -11174);
         worldModelRenderer17.a(0.2F, 0.059999995F, 0.62F, 6, 0.08F);
         matrices16.pop();
      }

      matrices16.pop();
   }

   private static void g(WorldModelRenderer worldModelRenderer18, EffectGeometry effectGeometry16, int value51, float amount102) {
      MatrixStack matrices17 = worldModelRenderer18.a_method286();
      byte value52 = 16;
      float[][] values52 = CosmeticLayers.a(0.25500003F, 0.08F, value52);
      int value53 = WorldModelRenderer.f(-2690049, value51, 0.3F);
      float[][] values53 = new float[value52 + 1][];

      for (int index41 = 0; index41 <= value52; index41++) {
         float[] values54 = values52[index41 % value52];
         values53[index41] = new float[]{values54[0] * 1.0599998F, -0.011999999F, values54[1] * 1.0599998F};
      }

      worldModelRenderer18.a(2, WorldModelRenderer.f(value53, -1, 0.2F));
      worldModelRenderer18.a(values53, 0.0139999995F, 6);

      for (int index42 = 0; index42 < value52; index42++) {
         float[] values55 = values52[index42];
         float amount103 = (values55[1] / 0.25500003F + 1.0F) * 0.5F;
         float amount104 = 0.089999996F + 0.17000002F * amount103 * amount103 + 0.03F * MathHelper.sin(index42 * 2.7F);
         float amount105 = 0.017999997F + 0.011999999F * amount103;
         matrices17.push();
         a(matrices17, values55, -0.020000001F);
         matrices17.multiply(RotationAxis.POSITIVE_X.rotationDegrees(14.0F + 6.0F * MathHelper.sin(index42 * 1.3F)));
         matrices17.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(8.0F * MathHelper.sin(index42 * 3.0999997F)));
         worldModelRenderer18.a(2, WorldModelRenderer.f(value53, -1, 0.1F * (index42 % 3)));
         worldModelRenderer18.a(0.0F, amount104 * 0.7200001F, amount105, amount105 * 0.8600001F, 6, true, false);
         worldModelRenderer18.a(amount104 * 0.7200001F, amount104, amount105 * 0.8600001F, 0.0F, 6, false, false);
         float amount106 = h(amount102 * 1.2F, index42 * 1.7F);
         if (amount106 > 0.03F) {
            effectGeometry16.a(matrices17.peek(), 0.0F, amount104 * 0.98F, 0.0F, 0.05F * amount106, EffectRenderLayers.c(-1, 0.9F), 3, 0.0F);
         }

         matrices17.pop();
      }

      effectGeometry16.a(matrices17.peek(), 0.0F, 0.12F, 0.26999998F, 0.10999999F, EffectRenderLayers.c(value51 & 16777215, 0.21999998F), 0, 0.0F);
   }

   private static void o(WorldModelRenderer worldModelRenderer19, EffectGeometry effectGeometry17, int value54, float amount107) {
      MatrixStack matrices18 = worldModelRenderer19.a_method286();
      int value55 = -14933975;
      int value56 = -14013131;
      byte value57 = 22;
      float[][] values56 = new float[value57 + 1][];

      for (int index43 = 0; index43 <= value57; index43++) {
         float amount108 = 3.1415925F * index43 / value57;
         values56[index43] = new float[]{MathHelper.cos(amount108) * 0.31799996F, -0.20000002F + MathHelper.sin(amount108) * 0.25500003F, -0.010000001F};
      }

      worldModelRenderer19.a(11, value55);
      worldModelRenderer19.a(values56, 0.025999999F, new float[]{0.0F, 0.0F, 1.0F});
      float[][] values57 = new float[value57 - 5][];

      for (int index44 = 3; index44 <= value57 - 3; index44++) {
         float amount109 = 3.1415925F * index44 / value57;
         values57[index44 - 3] = new float[]{MathHelper.cos(amount109) * 0.3F, -0.20000002F + MathHelper.sin(amount109) * 0.23799999F, -0.010000001F};
      }

      worldModelRenderer19.a(9, value56);
      worldModelRenderer19.a(values57, 0.0139999995F, 8);
      float amount110 = MathHelper.sin(amount107 * 6.2999997F) * 0.5F + 0.5F;
      float amount111 = amount110 * amount110;

      for (int index45 = -1; index45 <= 1; index45 += 2) {
         matrices18.push();
         matrices18.translate(index45 * 0.3F, -0.24000001F, -0.010000001F);
         matrices18.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(index45 * -90.0F));
         worldModelRenderer19.a(1, -722689);
         worldModelRenderer19.a(-0.011999999F, 0.0F, -0.011999999F, 0.011999999F, 0.05F, 0.011999999F);
         worldModelRenderer19.a(9, value56);
         worldModelRenderer19.a(-0.040000003F, 0.011999999F, 0.095000006F, 0.1F, 24, false, false);
         worldModelRenderer19.a(11, value55);
         worldModelRenderer19.a(0.011999999F, 0.05F, 0.1F, 0.08799999F, 24, false, true);
         matrices18.translate(0.0F, 0.050999995F, 0.0F);
         worldModelRenderer19.a(3, WorldModelRenderer.f(value54, -1, 0.2F + 0.3F * amount111));
         worldModelRenderer19.a(0.06800001F, 0.0045000003F, 32, 6);
         worldModelRenderer19.a(1, WorldModelRenderer.f(-722689, value54, 0.25F));
         worldModelRenderer19.c(0.040000003F, 20);
         effectGeometry17.a(
            matrices18.peek(),
            EffectGeometry.b(0.06800001F, 0.002F, 40),
            true,
            0.022000002F,
            0.022000002F,
            value54 & 16777215,
            0.3F + 0.4F * amount111,
            0.3F + 0.4F * amount111,
            amount107 * 0.05F,
            9
         );
         matrices18.pop();
      }
   }

   private static void c(WorldModelRenderer worldModelRenderer20, EffectGeometry effectGeometry18, int value58, float amount112) {
      MatrixStack matrices19 = worldModelRenderer20.a_method286();
      matrices19.translate(0.0F, 0.17000002F + 0.015000001F * MathHelper.sin(amount112 * 2.0F), 0.0F);
      matrices19.multiply(RotationAxis.POSITIVE_X.rotationDegrees(17.0F + 3.0F * MathHelper.sin(amount112 * 1.3F)));
      matrices19.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(2.5F * MathHelper.sin(amount112 * 0.9F)));
      int value59 = WorldModelRenderer.f(value58, -1, 0.3F);
      worldModelRenderer20.a(3, value59);
      worldModelRenderer20.a(0.28999996F, 0.018999998F, 72, 10);
      effectGeometry18.a(matrices19.peek(), EffectGeometry.b(0.28999996F, 0.0F, 80), true, 0.07500001F, 0.07500001F, value59 & 16777215, 0.6F, 0.6F, amount112 * 0.040000003F, 9);

      for (int index46 = 0; index46 < 3; index46++) {
         float amount113 = amount112 * 0.9F + index46 * 2.0939999F;
         effectGeometry18.a(matrices19.peek(), MathHelper.cos(amount113) * 0.28999996F, 0.0F, MathHelper.sin(amount113) * 0.28999996F, 0.054999996F, EffectRenderLayers.c(16777215, 0.95F), 3, 0.0F);
      }

      for (int index47 = 0; index47 < 6; index47++) {
         float amount114 = amount112 * 0.33000004F + index47 / 6.0F;
         float amount115 = x(amount114);
         float amount116 = index47 * 1.9F + (float)Math.floor(amount114) * 2.3F;
         effectGeometry18.a(
            matrices19.peek(),
            MathHelper.cos(amount116) * 0.26999998F,
            -0.29999998F * amount115,
            MathHelper.sin(amount116) * 0.26999998F,
            0.027999999F * (1.0F - amount115),
            EffectRenderLayers.c(value59 & 16777215, 0.8F * (1.0F - amount115)),
            0,
            0.0F
         );
      }
   }

   private static void h(WorldModelRenderer worldModelRenderer21, EffectGeometry effectGeometry19, int value60, float amount117) {
      MatrixStack matrices20 = worldModelRenderer21.a_method286();
      matrices20.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-6.0F));
      int value61 = WorldModelRenderer.f(-15065817, value60, 0.059999995F);
      int value62 = WorldModelRenderer.f(value60, -15987180, 0.12F);
      worldModelRenderer21.a(7, value61);
      worldModelRenderer21.a(
         new float[][]{
            {0.22900002F, -0.0039999997F},
            {0.22399999F, 0.089999996F},
            {0.22599998F, 0.19000001F},
            {0.23600002F, 0.3F},
            {0.23799999F, 0.32499996F},
            {0.23199998F, 0.34099996F},
            {0.21499999F, 0.34799996F},
            {0.12F, 0.35199997F},
            {0.0F, 0.35299996F}
         },
         56
      );
      a(worldModelRenderer21, value61, value62);
      worldModelRenderer21.a(7, value62);
      worldModelRenderer21.a(new float[][]{{0.23150001F, 0.011999999F}, {0.22949998F, 0.044999998F}, {0.22850001F, 0.077999994F}}, 56);
      matrices20.push();
      matrices20.translate(0.23199998F, 0.045999996F, 0.01F);
      matrices20.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));

      for (int index48 = -1; index48 <= 1; index48 += 2) {
         matrices20.push();
         matrices20.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(index48 * 72.0F));
         worldModelRenderer21.c(0.06999999F, 0.054999996F, 0.6F, 6);
         matrices20.pop();
         matrices20.push();
         matrices20.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F + index48 * 22.0F));
         worldModelRenderer21.c(0.07500001F, 0.03F, 0.25F, 5);
         matrices20.pop();
      }

      matrices20.translate(0.0F, 0.0F, 0.004F);
      worldModelRenderer21.a(0.0F, 0.0F, 0.0F, 0.0139999995F, 1.25F, 5, 10);
      matrices20.pop();
      effectGeometry19.a(matrices20.peek(), 0.24400002F, 0.045999996F, 0.01F, 0.034999996F * h(amount117, 1.0F), EffectRenderLayers.c(16777215, 0.7F), 3, 0.0F);
   }

   private static void a(WorldModelRenderer worldModelRenderer22, int value63, int value64, float amount118) {
      byte value65 = 18;
      byte value66 = 6;
      float amount119 = 0.25999996F;
      float amount120 = 0.26999998F;
      float amount121 = 0.013000001F;
      float[][][] values58 = new float[value65 + 1][value66 + 1][];

      for (int index49 = 0; index49 <= value65; index49++) {
         float amount122 = -1.0F + 2.0F * index49 / value65;
         float amount123 = amount118 * 0.9F + 0.034999996F * (1.0F - amount122 * amount122);
         float amount124 = amount123 + amount120 * (float)Math.sqrt(Math.max(0.0, 1.0 - 0.8200000000000001 * amount122 * amount122));

         for (int index50 = 0; index50 <= value66; index50++) {
            float amount125 = (float)index50 / value66;
            float amount126 = amount123 + (amount124 - amount123) * amount125;
            float amount127 = amount122 * amount119 * (1.0F - 0.12F * amount125);
            float amount128 = 0.004F - 0.031999998F * amount122 * amount122 - 0.05F * amount125 * amount125;
            values58[index49][index50] = new float[]{amount127, amount128, amount126};
         }
      }

      worldModelRenderer22.a(7, value63);

      for (int index51 = 0; index51 < value65; index51++) {
         for (int index52 = 0; index52 < value66; index52++) {
            float[] values59 = values58[index51][index52];
            float[] values60 = values58[index51 + 1][index52];
            float[] values61 = values58[index51 + 1][index52 + 1];
            float[] values62 = values58[index51][index52 + 1];
            worldModelRenderer22.a(values59[0], values59[1], values59[2], values62[0], values62[1], values62[2], values61[0], values61[1], values61[2], values60[0], values60[1], values60[2]);
         }
      }

      worldModelRenderer22.a(7, WorldModelRenderer.f(value63, -16777216, 0.45F));

      for (int index53 = 0; index53 < value65; index53++) {
         for (int index54 = 0; index54 < value66; index54++) {
            float[] values63 = values58[index53][index54];
            float[] values64 = values58[index53 + 1][index54];
            float[] values65 = values58[index53 + 1][index54 + 1];
            float[] values66 = values58[index53][index54 + 1];
            worldModelRenderer22.a(
               values63[0],
               values63[1] - amount121,
               values63[2],
               values64[0],
               values64[1] - amount121,
               values64[2],
               values65[0],
               values65[1] - amount121,
               values65[2],
               values66[0],
               values66[1] - amount121,
               values66[2]
            );
         }
      }

      worldModelRenderer22.a(1, value64);

      for (int index55 = 0; index55 < value65; index55++) {
         float[] values67 = values58[index55][value66];
         float[] values68 = values58[index55 + 1][value66];
         worldModelRenderer22.a(
            values67[0],
            values67[1] + 0.002F,
            values67[2],
            values68[0],
            values68[1] + 0.002F,
            values68[2],
            values68[0],
            values68[1] - amount121 - 0.002F,
            values68[2],
            values67[0],
            values67[1] - amount121 - 0.002F,
            values67[2]
         );
      }

      for (int index56 = 0; index56 <= 1; index56++) {
         byte value67 = index56 == 0 ? 0 : value65;

         for (int index57 = 0; index57 < value66; index57++) {
            float[] values69 = values58[value67][index57];
            float[] values70 = values58[value67][index57 + 1];
            worldModelRenderer22.a(values69[0], values69[1], values69[2], values70[0], values70[1], values70[2], values70[0], values70[1] - amount121, values70[2], values69[0], values69[1] - amount121, values69[2]);
         }
      }
   }

   private static void f(WorldModelRenderer worldModelRenderer23, EffectGeometry effectGeometry20, int value68, float amount129, WingAnimation wingAnimation8) {
      MatrixStack matrices21 = worldModelRenderer23.a_method286();
      int value69 = WorldModelRenderer.f(-14541522, value68, 0.12F);
      int value70 = WorldModelRenderer.f(value68, -15988206, 0.15F);
      byte value71 = 56;
      byte value72 = 5;
      float amount130 = 0.20500001F;
      float amount131 = 0.45F;
      float amount132 = 0.011999999F;
      float[][][] values71 = new float[value71 + 1][value72 + 1][];

      for (int index58 = 0; index58 <= value71; index58++) {
         double amount133 = 6.283185307179585 * index58 / value71;
         float amount134 = (float)Math.cos(amount133);
         float amount135 = (float)Math.sin(amount133);

         for (int index59 = 0; index59 <= value72; index59++) {
            float amount136 = (float)index59 / value72;
            float amount137 = amount130 + (amount131 - amount130) * amount136;
            float amount138 = 0.0139999995F + 0.011999999F * amount136 * MathHelper.sin((float)amount133 * 4.0F + 0.7F) - 0.044999998F * amount136 * amount136;
            values71[index58][index59] = new float[]{amount134 * amount137, amount138, amount135 * amount137};
         }
      }

      worldModelRenderer23.a(9, value69);

      for (int index60 = 0; index60 < value71; index60++) {
         for (int index61 = 0; index61 < value72; index61++) {
            float[] values72 = values71[index60][index61];
            float[] values73 = values71[index60 + 1][index61];
            float[] values74 = values71[index60 + 1][index61 + 1];
            float[] values75 = values71[index60][index61 + 1];
            worldModelRenderer23.a(values72[0], values72[1], values72[2], values75[0], values75[1], values75[2], values74[0], values74[1], values74[2], values73[0], values73[1], values73[2]);
            worldModelRenderer23.a(
               values72[0],
               values72[1] - amount132,
               values72[2],
               values73[0],
               values73[1] - amount132,
               values73[2],
               values74[0],
               values74[1] - amount132,
               values74[2],
               values75[0],
               values75[1] - amount132,
               values75[2]
            );
         }
      }

      float[] values76 = wingAnimation8.b(0.9F);
      byte value73 = 16;
      float[][] values77 = new float[value73][];
      float[] values78 = new float[value73];
      int[] values79 = new int[value73];
      float amount139 = 0.0F;
      float amount140 = 0.01F;
      float amount141 = 0.0F;

      for (int index62 = 0; index62 < value73; index62++) {
         float amount142 = (float)index62 / (value73 - 1);
         values77[index62] = new float[]{amount139, amount140, amount141};
         values78[index62] = 0.20500001F * (1.0F - amount142) * (1.0F - 0.18F * amount142) + 0.004F;
         values79[index62] = (amount142 < 0.08F ? 156 : 255) << 24 | WorldModelRenderer.f(value69, WorldModelRenderer.f(value69, -1, 0.059999995F), amount142) & 16777215;
         float amount143 = amount142 * amount142 * (1.3F - values76[0] * 1.2F) + 0.12F * MathHelper.sin(amount129 * 0.8F) * amount142 * amount142;
         float amount144 = amount142 * amount142 * (0.35F + values76[1] * 1.1F);
         float amount145 = 0.044999998F;
         amount140 += MathHelper.cos(amount143) * amount145;
         amount141 -= MathHelper.sin(amount143) * amount145;
         amount139 += MathHelper.sin(amount144) * amount145 * 0.6F;
      }

      worldModelRenderer23.a(9, value69);
      worldModelRenderer23.a(values77, values78, values79, 22, true);
      worldModelRenderer23.a(7, value70);
      worldModelRenderer23.a(new float[][]{{0.20850001F, 0.017999997F}, {0.20500001F, 0.05F}, {0.2F, 0.07400001F}}, 48);
      matrices21.push();
      matrices21.translate(0.0F, 0.045999996F, 0.20500001F);
      worldModelRenderer23.a(1, -2052530);
      worldModelRenderer23.a(-0.031999998F, -0.024000002F, 0.0F, 0.031999998F, -0.016000003F, 0.011999999F);
      worldModelRenderer23.a(-0.031999998F, 0.015999999F, 0.0F, 0.031999998F, 0.023999998F, 0.011999999F);
      worldModelRenderer23.a(-0.031999998F, -0.024000002F, 0.0F, -0.024000002F, 0.023999998F, 0.011999999F);
      worldModelRenderer23.a(0.023999998F, -0.024000002F, 0.0F, 0.031999998F, 0.023999998F, 0.011999999F);
      matrices21.pop();
      effectGeometry20.a(matrices21.peek(), 0.02F, 0.059999995F, 0.22199999F, 0.03F * h(amount129, 4.0F), EffectRenderLayers.c(-3376, 0.8F), 3, 0.0F);
      float[] values80 = values77[value73 - 1];
      effectGeometry20.a(matrices21.peek(), values80[0], values80[1], values80[2], 0.034999996F, EffectRenderLayers.c(value68 & 16777215, 0.5F), 0, 0.0F);
   }

   public enum Mode {
      DROP,
      TOP_HAT,
      CROWN,
      EARS,
      HALO,
      CAP,
      WREATH,
      LAUREL,
      HORNS,
      WITCH,
      BEANIE,
      BUNNY,
      PROPELLER,
      MUSHROOM,
      CIRCLET,
      HEADPHONES,
      ICE_CROWN,
      COWBOY,
      USHANKA,
      PIRATE,
      KABUTO,
      MAGIC,
      VIKING,
      KNIGHT,
      PHARAOH,
      SANTA,
      ASTRONAUT;
   }
}
