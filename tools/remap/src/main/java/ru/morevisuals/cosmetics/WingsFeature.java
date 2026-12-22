package ru.morevisuals.cosmetics;

import java.util.Locale;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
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
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.events.Subscriptions;

public final class WingsFeature extends Feature {
   public static volatile boolean bz;
   private float uh;
   SettingTypes.EnumSetting z;
   public static final String ba = "cosmetic.wings";
   SettingTypes.FloatSetting w;
   private SettingTypes.BooleanSetting bw;
   private float cp;
   private EffectGeometry b = new EffectGeometry();
   SettingTypes.ColorChoiceSetting d;
   private float di;
   public int ej;

   @Override
   protected void a(ConfigManager configManager) {
      this.z = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", WingsFeature.Mode.class, WingsFeature.Mode.ENERGY));
      this.d = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.w = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".size", 0.8F, 1.2F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %"));
      this.bw = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hd", true));
   }

   private void a(WingsFeature.Mode mode, int value, @Nullable WorldModelRenderer worldModelRenderer, MatrixStack matrices, int value2, float amount, float amount2) {
      matrices.push();
      matrices.translate(value2 * 0.1F, 0.02F, 0.0F);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value2 * (-14.0F + 22.0F * amount + 18.0F * amount2 * amount)));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value2 * (6.0F * amount2 * amount)));
      float amount3 = MathHelper.lerp(amount, 168.0F, 68.0F);
      float amount4 = MathHelper.lerp(amount, 0.5199999F, 1.0F);
      float amount5 = value2 * MathHelper.sin(amount3 * 0.017453294F) * amount4;
      float amount6 = MathHelper.cos(amount3 * 0.017453294F) * amount4;
      byte value3 = 8;

      for (int index = 0; index < value3; index++) {
         float amount7 = (index + 0.5F) / value3;
         float amount8 = 0.5F + 0.5F * amount7;
         float amount9 = MathHelper.lerp(amount, 6.0F + 10.0F * amount7, 22.0F + 70.0F * amount7 * amount7);
         float amount10 = MathHelper.lerp(amount, 0.5F + 0.12F * amount7, 0.55F + 0.42F * amount7);
         this.a(
            worldModelRenderer,
            matrices,
            mode,
            value,
            value2,
            amount5 * amount8,
            amount6 * amount8 + 0.05F * MathHelper.sin(amount8 * 3.1415925F),
            -0.011999999F * index,
            amount9,
            amount10,
            0.15999998F,
            2,
            amount7
         );
      }

      byte value4 = 7;

      for (int index2 = 0; index2 < value4; index2++) {
         float amount11 = (index2 + 0.5F) / value4;
         float amount12 = 0.05F + 0.47000003F * amount11;
         float amount13 = MathHelper.lerp(amount, 3.0F + 4.0F * amount11, 4.0F + 16.0F * amount11);
         float amount14 = MathHelper.lerp(amount, 0.42F, 0.44000003F + 0.08F * amount11);
         this.a(
            worldModelRenderer,
            matrices,
            mode,
            value,
            value2,
            amount5 * amount12,
            amount6 * amount12 + 0.05F * MathHelper.sin(amount12 * 3.1415925F),
            -0.029999997F - 0.008000001F * index2,
            amount13,
            amount14,
            0.17000002F,
            1,
            amount11
         );
      }

      byte value5 = 10;

      for (int index3 = 0; index3 < value5; index3++) {
         float amount15 = (index3 + 0.5F) / value5;
         float amount16 = 0.040000003F + 0.92F * amount15;
         float amount17 = MathHelper.lerp(amount, 4.0F, 10.0F + 30.0F * amount15);
         this.a(
            worldModelRenderer,
            matrices,
            mode,
            value,
            value2,
            amount5 * amount16,
            amount6 * amount16 + 0.059999995F * MathHelper.sin(amount16 * 3.1415925F) + 0.02F,
            -0.059999995F,
            amount17,
            0.2F + 0.06999999F * amount15,
            0.12999998F,
            0,
            amount15
         );
      }

      if (worldModelRenderer != null) {
         a(worldModelRenderer, mode, value, value2, amount5, amount6);
      }

      matrices.pop();
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.cp = 0.0F;
      CosmeticLayers.bd();
      subscriptions.a(ClientTickChannel.a, client2 -> CosmeticRenderer.iq());
   }

   private static int[] a(WingsFeature.Mode mode2, int value6, int value7, float amount18) {
      float amount19 = value7 == 2 ? 0.25F + 0.45F * amount18 : (value7 == 1 ? 0.14F + 0.15999998F * amount18 : 0.059999995F);

      return switch (mode2) {
         case ANGEL -> new int[]{-1643791, WorldModelRenderer.f(-1, value6, amount19), -1, -1};
         default -> new int[]{value6, value6, value6, value6};
         case MERCURY -> new int[]{WorldModelRenderer.f(-4602929, value6, 0.15F), WorldModelRenderer.f(-985864, value6, amount19 + 0.1F), -1, -722689};
         case ICE -> new int[]{WorldModelRenderer.f(-5709070, value6, 0.25F), WorldModelRenderer.f(-852481, value6, amount19 * 0.8F), -1, WorldModelRenderer.f(-1902081, value6, 0.15F)};
         case SHADOW -> new int[]{
            -16053231,
            WorldModelRenderer.f(-15197660, value6, value7 == 2 ? 0.3F + 0.4F * amount18 : 0.12F + 0.1F * amount18),
            WorldModelRenderer.f(value6, -16777216, 0.5F),
            WorldModelRenderer.f(-14539206, value6, 0.3F)
         };
      };
   }

   static boolean a_method24(WingsFeature.Mode mode3) {
      return mode3.ordinal() <= WingsFeature.Mode.DRAGON.ordinal();
   }

   public static @Nullable CosmeticRenderer a_method25(WingsFeature.Mode mode4) {
      return a_method24(mode4) && ClientRuntime.a_method249().b("cosmetic.wings") instanceof WingsFeature wingsFeature && wingsFeature.bw != null && !wingsFeature.bw.a()
         ? null
         : CosmeticRenderer.a_method27("wings/" + mode4.name().toLowerCase(Locale.ROOT));
   }

   void a(PlayerEntityModel playerEntityModel, WorldModelRenderer worldModelRenderer2, EffectGeometry effectGeometry, PlayerEntityRenderState playerEntityRenderState, WingAnimation wingAnimation, CosmeticState cosmeticState, Entity entity2, CosmeticStateCache.Entry entry) {
      WingsFeature.Mode mode5 = cosmeticState.wings();
      if (mode5 != null && !playerEntityRenderState.equippedChestStack.isOf(Items.ELYTRA)) {
         long timestamp = System.nanoTime();
         float amount20 = entry.be == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - entry.be) / 1.0E9F);
         entry.be = timestamp;
         float amount21 = (float)(timestamp % 600000000000L / 1.0E9);
         boolean enabled = bz || !entity2.isOnGround() && !entity2.hasVehicle();
         entry.kv = entry.kv + ((enabled ? 1.0F : 0.0F) - entry.kv) * Math.min(1.0F, amount20 * 6.0F);
         float amount22 = entry.kv;
         if (entity2 == MinecraftClient.getInstance().player) {
            this.cp = amount22;
         }

         float amount23 = cosmeticState.wingsSize();
         int value8 = cosmeticState.wingsTint().by();
         float amount24 = enabled ? MathHelper.sin(amount21 * 9.0F) : MathHelper.sin(amount21 * 1.7F) * 0.12F + wingAnimation.n(1.3F) * 0.12F;
         MatrixStack matrices2 = worldModelRenderer2.a_method286();
         matrices2.push();

         try {
            CosmeticLayers.a(playerEntityModel, matrices2);
            CosmeticRenderer cosmeticRenderer = a_method25(mode5);
            if (cosmeticRenderer == null || CosmeticLayers.a == null) {
               matrices2.translate(0.0F, -0.10625001F, -0.15999998F);
               float[] values = wingAnimation.b(0.5F);
               matrices2.multiply(RotationAxis.POSITIVE_X.rotation(Math.min(0.0F, values[0]) * (1.0F - amount22)));
               matrices2.scale(amount23, amount23, amount23);
               this.b = effectGeometry;
               this.di = HatFeature.s();
               this.uh = amount21 * 0.35F;
               WingsFeature.Mode mode6 = mode5;
               int value9 = 0xFF000000 | value8;

               for (int index4 = -1; index4 <= 1; index4 += 2) {
                  if (mode6 == WingsFeature.Mode.BUTTERFLY) {
                     b(worldModelRenderer2, effectGeometry, matrices2, index4, value9, amount22, amount24, amount21);
                  } else if (mode6 == WingsFeature.Mode.DRAGON) {
                     a(worldModelRenderer2, effectGeometry, matrices2, index4, value9, amount22, amount24, amount21);
                  } else {
                     this.a(mode6, value9, mode6 == WingsFeature.Mode.ENERGY ? null : worldModelRenderer2, matrices2, index4, amount22, amount24);
                  }
               }

               this.ej++;
               return;
            }

            float[] values2 = wingAnimation.b(0.5F);
            matrices2.multiply(RotationAxis.POSITIVE_X.rotation(Math.min(0.0F, values2[0]) * (1.0F - amount22)));
            matrices2.scale(amount23, amount23, amount23);
            cosmeticRenderer.a(matrices2, CosmeticLayers.a, value8 & 16777215, new CosmeticRenderer.Data(wingAnimation, HatFeature.s(), amount22, amount24, CosmeticLayers.bn), effectGeometry);
            this.ej++;
         } finally {
            matrices2.pop();
         }
      }
   }

   private void a(MatrixStack matrices3, WingsFeature.Mode mode7, int value10, int value11, float amount25, float amount26) {
      if (value11 == 2) {
         float amount27 = this.di;
         float amount28 = amount26 * 0.94000006F;
         float amount29 = -amount26 * 0.14F * 0.88000005F;
         switch (mode7) {
            case ANGEL:
               this.b.a(matrices3.peek(), 0.0F, amount28, amount29, 0.089999996F, EffectRenderLayers.c(WorldModelRenderer.f(value10, -1, 0.3F) & 16777215, 0.35F), 0, 0.0F);
            case ENERGY:
            default:
               break;
            case MERCURY:
               float amount30 = HatFeature.h(amount27, amount25 * 7.0F + 3.0F);
               if (amount30 > 0.02F) {
                  this.b.a(matrices3.peek(), 0.0F, amount28 * 0.8F, amount29 * 0.7F, 0.06999999F * amount30, EffectRenderLayers.c(16777215, 0.8F), 3, 0.0F);
               }
               break;
            case ICE:
               float amount31 = HatFeature.h(amount27 * 1.3F, amount25 * 9.0F);
               if (amount31 > 0.02F) {
                  this.b.a(matrices3.peek(), 0.0F, amount28, amount29, 0.089999996F * amount31, EffectRenderLayers.c(16777215, 0.9F), 3, 0.0F);
               }
               break;
            case SHADOW:
               float amount32 = amount27 * 0.5F + amount25 * 3.6999998F;
               float amount33 = amount32 - (float)Math.floor(amount32);
               this.b
                  .a(
                     matrices3.peek(),
                     0.03F * MathHelper.sin(amount32 * 5.0F),
                     amount28 - 0.25F * amount33,
                     amount29,
                     0.034999996F * (1.0F - amount33),
                     EffectRenderLayers.c(WorldModelRenderer.f(value10, -1, 0.2F) & 16777215, 0.9F * (1.0F - amount33)),
                     0,
                     0.0F
                  );
         }
      }
   }

   public void a(WingsFeature.Mode mode8, WorldModelRenderer worldModelRenderer3, EffectGeometry effectGeometry2, int value12, float amount34) {
      MatrixStack matrices4 = worldModelRenderer3.a_method286();
      this.b = effectGeometry2;
      this.di = HatFeature.s();
      this.uh = amount34 * 0.35F;
      float amount35 = MathHelper.sin(amount34 * 1.7F) * 0.2F;

      for (int index5 = -1; index5 <= 1; index5 += 2) {
         if (mode8 == WingsFeature.Mode.BUTTERFLY) {
            b(worldModelRenderer3, effectGeometry2, matrices4, index5, value12, 0.7F, amount35, amount34);
         } else if (mode8 == WingsFeature.Mode.DRAGON) {
            a(worldModelRenderer3, effectGeometry2, matrices4, index5, value12, 0.7F, amount35, amount34);
         } else {
            this.a(mode8, value12, mode8 == WingsFeature.Mode.ENERGY ? null : worldModelRenderer3, matrices4, index5, 0.7F, amount35);
         }
      }
   }

   private void a(
      @Nullable WorldModelRenderer worldModelRenderer4,
      MatrixStack matrices5,
      WingsFeature.Mode mode9,
      int value13,
      int value14,
      float amount36,
      float amount37,
      float amount38,
      float amount39,
      float amount40,
      float amount41,
      int value15,
      float amount42
   ) {
      matrices5.push();
      matrices5.translate(amount36, amount37, amount38);
      matrices5.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F + value14 * amount39));
      if (mode9 == WingsFeature.Mode.ENERGY) {
         int value16 = 0xFF000000 | ThemeColors.a(value13, -1, value15 == 0 ? 0.25F : 0.0F) & 16777215;
         this.b.a(matrices5.peek(), amount41 * 0.62F, amount40, value16, 11, this.uh + amount42 * 0.3F + value15 * 0.17000002F);
      } else if (worldModelRenderer4 != null) {
         int[] values3 = a(mode9, value13, value15, amount42);
         worldModelRenderer4.a(a(mode9, value15), values3[0]);
         worldModelRenderer4.a(amount40, amount41, 9, amount40 * 0.14F, values3[0], values3[1], values3[2], values3[3]);
         this.a(matrices5, mode9, value13, value15, amount42, amount40);
      }

      matrices5.pop();
   }

   public WingsFeature() {
      super(FeatureDescriptor.b("cosmetic.wings").a(FeatureCategory.COSMETICS).a("wings").a(1, 1).c("wings", "крылья", "крылышки").a());
   }

   private static void b(WorldModelRenderer worldModelRenderer5, EffectGeometry effectGeometry3, MatrixStack matrices6, int value17, int value18, float amount43, float amount44, float amount45) {
      matrices6.push();
      matrices6.translate(value17 * 0.05F, 0.0F, -0.020000001F);
      float amount46 = MathHelper.lerp(amount43, 72.0F, 18.0F + 34.0F * (0.5F + 0.5F * amount44));
      matrices6.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value17 * amount46));
      int value19 = WorldModelRenderer.f(value18, -16119278, 0.6499999F);
      int value20 = value18;
      int value21 = WorldModelRenderer.f(value18, -1, 0.55F);
      int value22 = -15724520;
      int[] values4 = new int[]{value19, WorldModelRenderer.f(value19, value20, 0.5F), value20, value20, WorldModelRenderer.f(value20, value21, 0.6F), value21, value22};
      float[][][] values5 = a(
         value17, 8.0F, 92.0F, 14, 6, result2 -> 0.5F * (0.82000005F + 0.18F * MathHelper.sin(result2 * 2.0F)) + 0.011999999F * MathHelper.sin(result2 * 14.0F)
      );
      worldModelRenderer5.a(10, value20);
      worldModelRenderer5.a(values5, values4);
      float[][][] values6 = a(value17, -78.0F, 4.0F, 12, 6, result3 -> 0.33999997F + 0.12F * (float)Math.exp(-(result3 + 1.1500001F) * (result3 + 1.1500001F) * 18.0F));
      worldModelRenderer5.a(values6, values4);
      worldModelRenderer5.a(11, value22);

      for (float amount47 : new float[]{20.0F, 40.0F, 60.0F, 80.0F, -20.0F, -45.0F, -68.0F}) {
         float amount48 = amount47 > 0.0F ? 0.48000002F : 0.33000004F;
         float amount49 = amount47 * 0.017453294F;
         worldModelRenderer5.a(
            new float[][]{
               {0.0F, 0.0F, 0.0F},
               {value17 * MathHelper.cos(amount49) * amount48 * 0.5F, MathHelper.sin(amount49) * amount48 * 0.5F, -0.011999999F},
               {value17 * MathHelper.cos(amount49) * amount48, MathHelper.sin(amount49) * amount48, -0.0019999999F}
            },
            0.0034999999F,
            4
         );
      }

      float amount50 = 0.90757114F;
      float amount51 = 0.3F;
      matrices6.push();
      matrices6.translate(value17 * MathHelper.cos(amount50) * amount51, MathHelper.sin(amount50) * amount51, -0.029999997F);
      matrices6.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      worldModelRenderer5.a(3, value21);
      worldModelRenderer5.a(0.040000003F, 0.0069999998F, 20, 5);
      worldModelRenderer5.a(11, value22);
      worldModelRenderer5.c(0.03F, 16);
      matrices6.pop();
      effectGeometry3.a(
         matrices6.peek(),
         value17 * MathHelper.cos(amount50) * amount51,
         MathHelper.sin(amount50) * amount51,
         -0.020000001F,
         0.05F,
         EffectRenderLayers.c(value18 & 16777215, 0.4F + 0.2F * MathHelper.sin(amount45 * 2.0F + value17)),
         0,
         0.0F
      );
      float amount52 = HatFeature.h(amount45 * 1.4F, value17 * 3.0F);
      if (amount52 > 0.03F) {
         effectGeometry3.a(matrices6.peek(), value17 * 0.42F, 0.36000004F, -0.010000001F, 0.05F * amount52, EffectRenderLayers.c(16777215, 0.9F), 3, 0.0F);
      }

      matrices6.pop();
   }

   private static void a(WorldModelRenderer worldModelRenderer6, WingsFeature.Mode mode10, int value23, int value24, float amount53, float amount54) {
      byte value25 = 10;
      float amount55 = (float)Math.sqrt(amount53 * amount53 + amount54 * amount54);
      if (!(amount55 < 1.0E-4F)) {
         float amount56 = -amount54 / amount55;
         float amount57 = amount53 / amount55;
         if (amount57 < 0.0F) {
            amount56 = -amount56;
            amount57 = -amount57;
         }

         switch (mode10) {
            case ANGEL:
               worldModelRenderer6.a(0, WorldModelRenderer.f(-1, value23, 0.08F));
               break;
            case ENERGY:
            default:
               worldModelRenderer6.a(7, WorldModelRenderer.f(-15395041, value23, 0.12F));
               break;
            case MERCURY:
               worldModelRenderer6.a(5, WorldModelRenderer.f(-1642761, value23, 0.3F));
               break;
            case ICE:
               worldModelRenderer6.a(2, WorldModelRenderer.f(-2557953, value23, 0.2F));
         }

         for (int index6 = 0; index6 < value25; index6++) {
            float amount58 = (float)index6 / value25;
            float amount59 = (float)(index6 + 1) / value25;
            float amount60 = amount53 * amount58;
            float amount61 = amount54 * amount58 + 0.059999995F * MathHelper.sin(amount58 * 3.1415925F) + 0.02F;
            float amount62 = amount53 * amount59;
            float amount63 = amount54 * amount59 + 0.059999995F * MathHelper.sin(amount59 * 3.1415925F) + 0.02F;
            float amount64 = 0.034999996F * (1.0F - 0.6F * amount58);
            float amount65 = 0.034999996F * (1.0F - 0.6F * amount59);
            float amount66 = 0.06999999F * (1.0F - 0.55F * amount58);
            float amount67 = 0.06999999F * (1.0F - 0.55F * amount59);
            worldModelRenderer6.a(
               amount60 - amount56 * amount66,
               amount61 - amount57 * amount66,
               -0.07199999F,
               amount62 - amount56 * amount67,
               amount63 - amount57 * amount67,
               -0.07199999F,
               amount62 + amount56 * amount65,
               amount63 + amount57 * amount65,
               -0.07199999F,
               amount60 + amount56 * amount64,
               amount61 + amount57 * amount64,
               -0.07199999F
            );
         }

         worldModelRenderer6.a(3, ThemeColors.a(0xFF000000 | value23, -1, mode10 == WingsFeature.Mode.SHADOW ? 0.1F : 0.5F) & 16777215);

         for (int index7 = 0; index7 < value25; index7++) {
            float amount68 = (float)index7 / value25;
            float amount69 = (float)(index7 + 1) / value25;
            float amount70 = amount53 * amount68;
            float amount71 = amount54 * amount68 + 0.059999995F * MathHelper.sin(amount68 * 3.1415925F) + 0.02F;
            float amount72 = amount53 * amount69;
            float amount73 = amount54 * amount69 + 0.059999995F * MathHelper.sin(amount69 * 3.1415925F) + 0.02F;
            float amount74 = 0.034999996F * (1.0F - 0.6F * amount68);
            float amount75 = 0.034999996F * (1.0F - 0.6F * amount69);
            worldModelRenderer6.a(
               amount70 + amount56 * (amount74 - 0.008000001F),
               amount71 + amount57 * (amount74 - 0.008000001F),
               -0.07400001F,
               amount72 + amount56 * (amount75 - 0.008000001F),
               amount73 + amount57 * (amount75 - 0.008000001F),
               -0.07400001F,
               amount72 + amount56 * amount75,
               amount73 + amount57 * amount75,
               -0.07400001F,
               amount70 + amount56 * amount74,
               amount71 + amount57 * amount74,
               -0.07400001F
            );
         }
      }
   }

   private static void a(WorldModelRenderer worldModelRenderer7, float[] values7, float[] values8, float[] values9) {
      byte value26 = 6;
      float[][][] values10 = new float[value26 + 1][2][];

      for (int index8 = 0; index8 <= value26; index8++) {
         float amount76 = (float)index8 / value26;
         float amount77 = 0.05F * MathHelper.sin(amount76 * 3.1415925F);
         float amount78 = values8[0] + (values9[0] - values8[0]) * amount76;
         float amount79 = values8[1] + (values9[1] - values8[1]) * amount76;
         float amount80 = values8[2] + (values9[2] - values8[2]) * amount76;
         values10[index8][0] = new float[]{values7[0], values7[1], values7[2]};
         values10[index8][1] = new float[]{amount78 + (values7[0] - amount78) * amount77 * 2.0F, amount79 + (values7[1] - amount79) * amount77 * 2.0F, amount80 - amount77 * 0.4F};
      }

      worldModelRenderer7.a(values10, null);
   }

   public float ak() {
      return this.cp;
   }

   private static float[][][] a(int value27, float amount81, float amount82, int value28, int value29, Function<Float, Float> function2) {
      float[][][] values11 = new float[value29 + 1][value28 + 1][];

      for (int index9 = 0; index9 <= value29; index9++) {
         float amount83 = (float)index9 / value29;

         for (int index10 = 0; index10 <= value28; index10++) {
            float amount84 = (amount81 + (amount82 - amount81) * index10 / value28) * 0.017453294F;
            float amount85 = (Float)function2.apply(amount84) * (0.040000003F + 0.96000004F * amount83);
            values11[index9][index10] = new float[]{value27 * MathHelper.cos(amount84) * amount85, MathHelper.sin(amount84) * amount85, -0.040000003F * amount83 * (1.0F - amount83) * 4.0F};
         }
      }

      return values11;
   }

   private static int a(WingsFeature.Mode mode11, int value30) {
      return switch (mode11) {
         case MERCURY -> value30 == 0 ? 5 : 1;
         case ICE -> 2;
         case SHADOW -> 7;
         default -> 0;
      };
   }

   private static void a(WorldModelRenderer worldModelRenderer8, EffectGeometry effectGeometry4, MatrixStack matrices7, int value31, int value32, float amount86, float amount87, float amount88) {
      matrices7.push();
      matrices7.translate(value31 * 0.06999999F, 0.03F, -0.029999997F);
      matrices7.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(value31 * (MathHelper.lerp(amount86, 40.0F, -6.0F) + 22.0F * amount87 * amount86)));
      int value33 = WorldModelRenderer.f(-13951713, value32, 0.1F);
      int value34 = WorldModelRenderer.f(-9826280, value32, 0.4F);
      float[] values12 = new float[]{value31 * MathHelper.lerp(amount86, 0.2F, 0.5F), MathHelper.lerp(amount86, 0.36000004F, 0.33999997F), -0.059999995F};
      worldModelRenderer8.a(11, value33);
      worldModelRenderer8.a(
         new float[][]{{0.0F, 0.0F, 0.0F}, {values12[0] * 0.5F, values12[1] * 0.62F, -0.050000004F}, values12},
         new float[]{0.03F, 0.022000002F, 0.015999999F},
         null,
         8,
         false
      );
      matrices7.push();
      matrices7.translate(values12[0], values12[1], values12[2]);
      matrices7.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(value31 * -30.0F));
      worldModelRenderer8.a(11, -1450296);
      worldModelRenderer8.a(0.0F, 0.059999995F, 0.011999999F, 0.0F, 8, false, false);
      matrices7.pop();
      byte value35 = 4;
      float[][] values13 = new float[value35][];

      for (int index11 = 0; index11 < value35; index11++) {
         float amount89 = (float)index11 / (value35 - 1);
         float amount90 = MathHelper.lerp(amount86, -70.0F - 8.0F * index11, 18.0F - 52.0F * amount89) * 0.017453294F;
         float amount91 = MathHelper.lerp(amount86, 0.32000002F, 0.62F - 0.14F * amount89);
         float[] values14 = new float[]{values12[0] + value31 * MathHelper.cos(amount90) * amount91 * 0.5F, values12[1] + MathHelper.sin(amount90) * amount91 * 0.5F, -0.07000001F};
         values13[index11] = new float[]{
            values12[0] + value31 * MathHelper.cos(amount90) * amount91, values12[1] + MathHelper.sin(amount90) * amount91 - 0.040000003F * amount89, -0.050000004F
         };
         worldModelRenderer8.a(11, value33);
         worldModelRenderer8.a(new float[][]{values12, values14, values13[index11]}, new float[]{0.013000001F, 0.008999999F, 0.003F}, null, 6, false);
      }

      worldModelRenderer8.a(10, value34);

      for (int index12 = 0; index12 < value35; index12++) {
         float[] values15 = values13[index12];
         float[] values16 = index12 + 1 < value35 ? values13[index12 + 1] : new float[]{value31 * 0.05F, -0.42000002F, -0.040000003F};
         a(worldModelRenderer8, values12, values15, values16);
      }

      a(worldModelRenderer8, new float[]{0.0F, 0.0F, 0.0F}, values12, values13[0]);
      effectGeometry4.a(matrices7.peek(), values12[0], values12[1] - 0.15F, -0.020000001F, 0.12F, EffectRenderLayers.c(value32 & 16777215, 0.18F + 0.1F * MathHelper.sin(amount88 * 1.5F)), 0, 0.0F);
      matrices7.pop();
   }

   public enum Mode {
      ANGEL,
      ENERGY,
      MERCURY,
      ICE,
      SHADOW,
      BUTTERFLY,
      DRAGON,
      PHOENIX,
      MECH,
      FAIRY,
      BAT,
      DEMON,
      CRYSTAL,
      LEAF,
      NEON,
      CLOUD,
      BONE,
      STEAM,
      GALAXY,
      SAKURA,
      SERAPH,
      DRAGONFLY,
      STAINED,
      GOLDEN,
      HEX;
   }
}
