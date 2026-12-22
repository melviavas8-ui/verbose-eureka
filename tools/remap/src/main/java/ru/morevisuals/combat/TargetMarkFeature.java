package ru.morevisuals.combat;


import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.render.world.EffectRenderLayers;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.geometry.BoxRenderer;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public final class TargetMarkFeature extends Feature {
   private static boolean ck;
   private long cs;
   private int ft;
   private @Nullable LivingEntity d;
   private SettingTypes.EnumSetting ab;
   private SettingTypes.BooleanSetting bq;
   private float bz;
   private int ha;
   private final float[] ap = new float[6];
   public static final String bv = "combat.target_mark";
   private SettingTypes.EnumSetting an;

   private static float[] a(int value, int value2, float amount, float amount2, float amount3) {
      double amount4 = amount * 1.6999999999999997 + value * 3.1415926535897936 * 2.0 / value2;
      float amount5 = amount2 * 0.7F + 0.21999998F + 0.059999995F * (float)Math.sin(amount * 2.3000000000000003 + value);
      float amount6 = amount3 * (0.18F + 0.67999995F * (0.5F + 0.5F * (float)Math.sin(amount * 0.8499999999999999 + value * 1.8999999999999997)));
      return new float[]{(float)Math.cos(amount4) * amount5, amount6, (float)Math.sin(amount4) * amount5};
   }

   public @Nullable LivingEntity a() {
      return this.bz > 0.5F ? this.d : null;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      CombatEvents.hj();
      this.d = null;
      this.bz = 0.0F;
      if (!ck) {
         ck = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext -> {
            if (ClientRuntime.a_method249().b("combat.target_mark") instanceof TargetMarkFeature targetMarkFeature && ClientRuntime.a_method249().c("combat.target_mark")) {
               targetMarkFeature.k(worldRenderContext);
            }
         });
      }
   }

   private static float[] r(float amount7, float amount8, float amount9) {
      float amount10 = (float)Math.sqrt(amount7 * amount7 + amount8 * amount8);
      float amount11 = amount9 * 0.5F + 0.1F;
      return amount10 < 1.0E-4F ? new float[]{0.0F, 0.0F} : new float[]{-amount7 / amount10 * amount11, -amount8 / amount10 * amount11};
   }

   private void a(
      MatrixStack matrices2,
      VertexConsumer vertexConsumer,
      Vector3f vector3f,
      Vector3f vector3f2,
      LivingEntity livingEntity,
      float amount12,
      float amount13,
      float amount14,
      float amount15,
      float amount16,
      float amount17,
      float amount18,
      float amount19,
      int value3
   ) {
      float amount20 = (float)Math.toRadians(MathHelper.lerpAngleDegrees(amount12, livingEntity.lastBodyYaw, livingEntity.bodyYaw));
      float amount21 = -((float)Math.cos(amount20));
      float amount22 = -((float)Math.sin(amount20));
      float amount23 = -((float)Math.sin(amount20));
      float amount24 = (float)Math.cos(amount20);
      float animationProgress = livingEntity.limbAnimator.getAnimationProgress(amount12);
      float amount25 = Math.min(1.0F, livingEntity.limbAnimator.getAmplitude(amount12));
      float amount26 = (float)Math.sin(animationProgress * 0.6661999F) * 0.27999997F * amount25 * amount17;
      float amount27 = amount16 * 0.5F;
      float[][] values = new float[][]{
         {0.0F, amount17 * 0.92999995F, 0.0F},
         {0.0F, amount17 * 0.76000005F, 0.0F},
         {-amount27 * 1.0F, amount17 * 0.7300001F, 0.0F},
         {amount27 * 1.0F, amount17 * 0.7300001F, 0.0F},
         {-amount27 * 1.1199999F, amount17 * 0.56000006F, -amount26 * 0.35F},
         {amount27 * 1.1199999F, amount17 * 0.56000006F, amount26 * 0.35F},
         {-amount27 * 1.08F, amount17 * 0.41000003F, -amount26 * 0.7F},
         {amount27 * 1.08F, amount17 * 0.41000003F, amount26 * 0.7F},
         {-amount27 * 0.42F, amount17 * 0.47000003F, 0.0F},
         {amount27 * 0.42F, amount17 * 0.47000003F, 0.0F},
         {-amount27 * 0.42F, amount17 * 0.25F, amount26 * 0.5F},
         {amount27 * 0.42F, amount17 * 0.25F, -amount26 * 0.5F},
         {-amount27 * 0.42F, amount17 * 0.03F, amount26},
         {amount27 * 0.42F, amount17 * 0.03F, -amount26}
      };
      int[][] values2 = new int[][]{{0, 1}, {1, 2}, {1, 3}, {2, 4}, {4, 6}, {3, 5}, {5, 7}, {1, 8}, {1, 9}, {8, 9}, {8, 10}, {10, 12}, {9, 11}, {11, 13}};
      float[][] values3 = new float[values.length][];
      float[] values4 = r(amount13, amount15, amount16);

      for (int index = 0; index < values.length; index++) {
         float amount28 = values[index][0];
         float amount29 = values[index][2];
         values3[index] = new float[]{amount13 + values4[0] + amount21 * amount28 + amount23 * amount29, amount14 + values[index][1], amount15 + values4[1] + amount22 * amount28 + amount24 * amount29};
      }

      for (int[] values5 : values2) {
         float[] values6 = values3[values5[0]];
         float[] values7 = values3[values5[1]];
         EffectRenderLayers.a(
            matrices2.peek(),
            vertexConsumer,
            values6[0],
            values6[1],
            values6[2],
            values7[0],
            values7[1],
            values7[2],
            0.025000002F,
            0.025000002F,
            0.0F,
            1.0F,
            value3,
            (0.45F + 0.4F * amount19) * this.bz,
            (0.45F + 0.4F * amount19) * this.bz,
            amount18 * 0.2F
         );
      }

      for (int index2 = 0; index2 < values3.length; index2++) {
         float amount30 = 0.75F + 0.25F * (float)Math.sin(amount18 * 3.0999997F + index2 * 1.7F);
         float amount31 = (index2 == 0 ? 0.10999999F : 0.07500001F) * amount30 * (1.0F + amount19 * 0.6F);
         EffectRenderLayers.a(
            matrices2.peek(),
            vertexConsumer,
            values3[index2][0],
            values3[index2][1],
            values3[index2][2],
            vector3f,
            vector3f2,
            amount31 * 2.2F,
            EffectRenderLayers.c(value3, 0.35F * this.bz),
            0,
            0.0F,
            0.0F,
            0.0F,
            0.0F
         );
         EffectRenderLayers.a(
            matrices2.peek(),
            vertexConsumer,
            values3[index2][0],
            values3[index2][1],
            values3[index2][2],
            vector3f,
            vector3f2,
            amount31,
            EffectRenderLayers.c(16777215, 0.95F * this.bz),
            3,
            amount18 * 0.2F + index2,
            0.0F,
            0.0F,
            0.0F
         );
      }
   }

   private static int a(float amount32, int value4) {
      return Math.round(Math.max(0.0F, Math.min(1.0F, amount32)) * 255.0F) << 24 | value4;
   }

   private void b(
      MatrixStack param1,
      VertexConsumer param2,
      Vector3f param3,
      Vector3f param4,
      float param5,
      float param6,
      float param7,
      float param8,
      float param9,
      float param10,
      float param11,
      int param12
   ) {
      byte value5 = 22;
      float amount33 = param8 * 0.62F + 0.18F;
      float amount34 = param10 * (2.2F + 3.0F * param11);

      for (int index3 = 0; index3 < 2; index3++) {
         float amount35 = index3 * 3.1415925F;
         float amount36 = 0.0F;
         float amount37 = 0.0F;
         float amount38 = 0.0F;

         for (int index4 = 0; index4 <= value5; index4++) {
            float amount39 = (float)index4 / value5;
            float amount40 = amount39 * 3.1415925F * 3.2F + amount34 + amount35;
            float amount41 = param5 + (float)Math.cos(amount40) * amount33;
            float amount42 = param6 + 0.05F + amount39 * param9 * 1.0199999F;
            float amount43 = param7 + (float)Math.sin(amount40) * amount33;
            if (index4 > 0) {
               float amount44 = (float)Math.sin(3.1415926535897936 * (index4 - 0.5F) / value5);
               EffectRenderLayers.a(
                  param1.peek(),
                  param2,
                  amount36,
                  amount37,
                  amount38,
                  amount41,
                  amount42,
                  amount43,
                  0.05F,
                  0.05F,
                  (float)(index4 - 1) / value5,
                  (float)index4 / value5,
                  param12,
                  0.75F * amount44 * this.bz,
                  0.75F * amount44 * this.bz,
                  param10 * 0.3F + index3
               );
            }

            amount36 = amount41;
            amount37 = amount42;
            amount38 = amount43;
         }

         float amount45 = (param10 * 0.55F + index3 * 0.5F) % 1.0F;
         float amount46 = amount45 * 3.1415925F * 3.2F + amount34 + amount35;
         EffectRenderLayers.a(
            param1.peek(),
            param2,
            param5 + (float)Math.cos(amount46) * amount33,
            param6 + 0.05F + amount45 * param9 * 1.0199999F,
            param7 + (float)Math.sin(amount46) * amount33,
            param3,
            param4,
            0.089999996F,
            EffectRenderLayers.c(16777215, 0.9F * this.bz * (float)Math.sin(3.1415926535897936 * amount45)),
            3,
            param10,
            0.0F,
            0.0F,
            0.0F
         );
      }
   }

   private void a(
      MatrixStack matrices3,
      VertexConsumerProvider vertexConsumerProvider,
      Vector3f vector3f3,
      Vector3f vector3f4,
      LivingEntity livingEntity2,
      float amount47,
      float amount48,
      float amount49,
      float amount50,
      float amount51,
      float amount52,
      float amount53,
      int value6
   ) {
      if (livingEntity2.hurtTime > this.ft && livingEntity2.hurtTime >= livingEntity2.maxHurtTime - 2) {
         this.ap[this.ha] = amount52;
         this.ha = (this.ha + 1) % this.ap.length;
      }

      this.ft = livingEntity2.hurtTime;
      VertexConsumer buffer = vertexConsumerProvider.getBuffer(EffectRenderLayers.c);
      float amount54 = 0.5F + 0.5F * (float)Math.sin(amount52 * 2.4F);
      EffectRenderLayers.a(
         matrices3.peek(), buffer, amount47, amount48 + 0.03F, amount49, amount50 * 0.62F + 0.12F, 0.08F, 0.02F, amount52 * 0.1F, EffectRenderLayers.c(value6, (0.35F + 0.2F * amount54) * this.bz)
      );
      VertexConsumer buffer2 = vertexConsumerProvider.getBuffer(EffectRenderLayers.a);

      for (float amount55 : this.ap) {
         float amount56 = amount52 - amount55;
         if (!(amount55 <= 0.0F) && !(amount56 < 0.0F) && !(amount56 > 0.9F)) {
            float amount57 = amount56 / 0.9F;
            float amount58 = (1.0F - amount57) * (1.0F - amount57);
            float amount59 = amount50 * 0.6F + 0.15F + 2.2F * (1.0F - (1.0F - amount57) * (1.0F - amount57));
            EffectRenderLayers.a(
               matrices3.peek(),
               buffer,
               amount47,
               amount48 + 0.05F,
               amount49,
               amount59,
               0.14F * (1.0F - amount57) + 0.03F,
               0.05F,
               amount52 * 0.2F,
               EffectRenderLayers.c(value6, 0.9F * amount58 * this.bz)
            );
            EffectRenderLayers.a(
               matrices3.peek(),
               buffer,
               amount47,
               amount48 + amount51 * 0.5F,
               amount49,
               amount59 * 0.8F,
               0.1F * (1.0F - amount57) + 0.02F,
               0.05F,
               amount52 * 0.2F + 1.0F,
               EffectRenderLayers.c(value6, 0.6F * amount58 * this.bz)
            );
            EffectRenderLayers.a(
               matrices3.peek(),
               buffer2,
               amount47,
               amount48 + amount51 * 0.5F,
               amount49,
               vector3f3,
               vector3f4,
               (0.4F + amount50) * (1.0F - amount57 * 0.5F),
               EffectRenderLayers.c(value6, 0.35F * amount58 * this.bz),
               0,
               0.0F,
               0.0F,
               0.0F,
               0.0F
            );
         }
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ab = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", TargetMarkFeature.Mode2.class, TargetMarkFeature.Mode2.RING));
      this.an = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".color", TargetMarkFeature.Mode.class, TargetMarkFeature.Mode.ICE));
      this.bq = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".players_only", false));
   }

   public TargetMarkFeature() {
      super(
         FeatureDescriptor.b("combat.target_mark")
            .a(FeatureCategory.COMBAT)
            .a("target")
            .a(0, 1)
            .c("target esp", "targetesp", "esp цели", "метка", "призраки", "кольцо цели")
            .a(true)
            .a()
      );
   }

   private void k(WorldRenderContext worldRenderContext2) {
      RenderBudget.a(RenderBudget.b("combat.target_mark"), ProfilingStage.WORLD);

      try {
         MinecraftClient instance = MinecraftClient.getInstance();
         long timestamp = System.nanoTime();
         float amount60 = this.cs == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.cs) / 1.0E9F);
         this.cs = timestamp;
         LivingEntity livingEntity3 = CombatEvents.a(instance, (Boolean)this.bq.a());
         if (livingEntity3 != null) {
            this.d = livingEntity3;
         }

         this.bz = Math.max(0.0F, Math.min(1.0F, this.bz + (livingEntity3 != null ? amount60 * 6.0F : -amount60 * 4.0F)));
         LivingEntity livingEntity4 = this.d;
         if (livingEntity4 == null || this.bz <= 0.01F) {
            if (this.bz <= 0.01F) {
               this.d = null;
            }

            return;
         }

         float tickProgress = instance.getRenderTickCounter().getTickProgress(false);
         Vec3d lerpedPos = livingEntity4.getLerpedPos(tickProgress);
         Vec3d vec3d = worldRenderContext2.worldState().cameraRenderState.pos;
         double amount61 = lerpedPos.x - vec3d.x;
         double amount62 = lerpedPos.y - vec3d.y;
         double amount63 = lerpedPos.z - vec3d.z;
         float amount64 = Math.max(0.0F, livingEntity4.hurtTime - tickProgress) / 10.0F;
         int value7 = this.b(livingEntity4);
         float minimumLineWidth = instance.getWindow().getMinimumLineWidth();
         double amount65 = timestamp % 600000000000L / 1.0E9;
         MatrixStack matrices4 = worldRenderContext2.matrices();
         VertexConsumerProvider vertexConsumerProvider2 = worldRenderContext2.consumers();
         float width = livingEntity4.getWidth();
         float height = livingEntity4.getHeight();
         Quaternionf orientation2 = worldRenderContext2.worldState().cameraRenderState.orientation;
         Vector3f vector3f5 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation2);
         Vector3f vector3f6 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation2);
         float amount66 = (float)amount61;
         float amount67 = (float)amount62;
         float amount68 = (float)amount63;
         float amount69 = (float)amount65;
         switch ((TargetMarkFeature.Mode2)this.ab.a()) {
            case RING:
               float amount70 = width * 0.75F + 0.2F + amount64 * 0.25F;
               float amount71 = amount67 + 0.040000003F;
               VertexConsumer buffer3 = vertexConsumerProvider2.getBuffer(EffectRenderLayers.c);
               EffectRenderLayers.a(
                  matrices4.peek(),
                  buffer3,
                  amount66,
                  amount71,
                  amount68,
                  amount70,
                  0.15999998F + amount64 * 0.08F,
                  0.034999996F + amount64 * 0.05F,
                  amount69 * 0.15F,
                  EffectRenderLayers.c(value7, this.bz)
               );
               VertexConsumer buffer4 = vertexConsumerProvider2.getBuffer(EffectRenderLayers.a);

               for (int index5 = 0; index5 < 3; index5++) {
                  double amount72 = amount65 * 1.8000000000000003 + index5 * 3.1415926535897936 * 2.0 / 3.0;
                  EffectRenderLayers.a(
                     matrices4.peek(),
                     buffer4,
                     (float)(amount61 + Math.cos(amount72) * amount70),
                     amount71 + 0.02F,
                     (float)(amount63 + Math.sin(amount72) * amount70),
                     vector3f5,
                     vector3f6,
                     0.12F + amount64 * 0.08F,
                     EffectRenderLayers.c(value7, this.bz),
                     0,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  );
               }
               break;
            case BRACKETS:
               double amount73 = 0.15999999999999998 - amount64 * 0.10000000000000002;
               Box box = new Box(amount61 - width / 2.0, amount62, amount63 - width / 2.0, amount61 + width / 2.0, amount62 + height, amount63 + width / 2.0).expand(amount73);
               VertexConsumer buffer5 = vertexConsumerProvider2.getBuffer(RenderLayers.linesTranslucent());
               BoxRenderer.a(matrices4, buffer5, box, 0.22000000000000003, 0.35000000000000003, a(0.2F * this.bz, value7), minimumLineWidth * 4.0F);
               VertexConsumer buffer6 = vertexConsumerProvider2.getBuffer(RenderLayers.lines());
               BoxRenderer.a(matrices4, buffer6, box, 0.22000000000000003, 0.35000000000000003, a((0.85F + 0.15F * amount64) * this.bz, value7), minimumLineWidth * (1.7F + amount64));
               break;
            case SOULS:
               this.c(matrices4, vertexConsumerProvider2.getBuffer(EffectRenderLayers.a), vector3f5, vector3f6, amount66, amount67, amount68, width, height, amount69, amount64, value7);
               break;
            case CONSTELLATION:
               this.a(matrices4, vertexConsumerProvider2.getBuffer(EffectRenderLayers.a), vector3f5, vector3f6, livingEntity4, tickProgress, amount66, amount67, amount68, width, height, amount69, amount64, value7);
               break;
            case PULSE:
               this.a(matrices4, vertexConsumerProvider2, vector3f5, vector3f6, livingEntity4, amount66, amount67, amount68, width, height, amount69, amount64, value7);
               break;
            case RETICLE:
               this.a(matrices4, vertexConsumerProvider2.getBuffer(EffectRenderLayers.a), vector3f5, vector3f6, amount66, amount67, amount68, width, height, amount69, amount64, value7);
               break;
            case HELIX:
               this.b(matrices4, vertexConsumerProvider2.getBuffer(EffectRenderLayers.a), vector3f5, vector3f6, amount66, amount67, amount68, width, height, amount69, amount64, value7);
         }
      } finally {
         RenderBudget.ht();
      }
   }

   private void c(
      MatrixStack matrices5,
      VertexConsumer vertexConsumer2,
      Vector3f vector3f7,
      Vector3f vector3f8,
      float amount74,
      float amount75,
      float amount76,
      float amount77,
      float amount78,
      float amount79,
      float amount80,
      int value8
   ) {
      byte value9 = 4;

      for (int index6 = 0; index6 < value9; index6++) {
         float[] values8 = a(index6, value9, amount79, amount77, amount78);
         float[] values9 = values8;

         for (int index7 = 1; index7 <= 9; index7++) {
            float[] values10 = a(index6, value9, amount79 - index7 * 0.044999998F, amount77, amount78);
            float amount81 = (1.0F - (index7 - 1) / 9.0F) * 0.75F * this.bz;
            float amount82 = (1.0F - index7 / 9.0F) * 0.75F * this.bz;
            EffectRenderLayers.a(
               matrices5.peek(),
               vertexConsumer2,
               amount74 + values9[0],
               amount75 + values9[1],
               amount76 + values9[2],
               amount74 + values10[0],
               amount75 + values10[1],
               amount76 + values10[2],
               0.089999996F * (1.0F - (index7 - 1) / 10.0F),
               0.089999996F * (1.0F - index7 / 10.0F),
               (index7 - 1) / 9.0F,
               index7 / 9.0F,
               value8,
               amount81,
               amount82,
               amount79 * 0.4F + index6
            );
            values9 = values10;
         }

         float amount83 = 0.1F + 0.08F * amount80;
         EffectRenderLayers.a(
            matrices5.peek(),
            vertexConsumer2,
            amount74 + values8[0],
            amount75 + values8[1],
            amount76 + values8[2],
            vector3f7,
            vector3f8,
            amount83 * 1.8F,
            EffectRenderLayers.c(value8, 0.45F * this.bz),
            0,
            0.0F,
            0.0F,
            0.0F,
            0.0F
         );
         EffectRenderLayers.a(
            matrices5.peek(),
            vertexConsumer2,
            amount74 + values8[0],
            amount75 + values8[1],
            amount76 + values8[2],
            vector3f7,
            vector3f8,
            amount83 * 0.7F,
            EffectRenderLayers.c(16777215, 0.9F * this.bz),
            3,
            amount79 * 0.3F + index6,
            0.0F,
            0.0F,
            0.0F
         );
      }
   }

   private int b(LivingEntity livingEntity5) {
      return switch ((TargetMarkFeature.Mode)this.an.a()) {
         case ICE -> ThemeColors.nh & 16777215;
         case HEALTH -> {
            float amount84 = Math.max(0.0F, Math.min(1.0F, livingEntity5.getHealth() / Math.max(1.0F, livingEntity5.getMaxHealth())));
            yield (amount84 > 0.5F ? ThemeColors.a(-14249, -10754917, (amount84 - 0.5F) * 2.0F) : ThemeColors.a(-38022, -14249, amount84 * 2.0F)) & 16777215;
         }
         case GOLD -> 16767083;
         case WHITE -> 15988217;
      };
   }

   private void a(
      MatrixStack matrices6,
      VertexConsumer vertexConsumer3,
      Vector3f vector3f9,
      Vector3f vector3f10,
      float amount85,
      float amount86,
      float amount87,
      float amount88,
      float amount89,
      float amount90,
      float amount91,
      int value10
   ) {
      float[] values11 = r(amount85, amount87, amount88);
      float amount92 = amount85 + values11[0];
      float amount93 = amount86 + amount89 * 0.55F;
      float amount94 = amount87 + values11[1];
      float amount95 = Math.max(amount88, amount89 * 0.5F) * 0.9F + 0.15F - amount91 * 0.25F;
      float amount96 = amount90 * 0.6F;
      byte value11 = 40;

      for (int index8 = 0; index8 < value11; index8++) {
         float amount97 = amount96 + index8 * 3.1415925F * 2.0F / value11;
         float amount98 = amount96 + (index8 + 1) * 3.1415925F * 2.0F / value11;
         float amount99 = (float)Math.cos(amount97);
         float amount100 = (float)Math.sin(amount97);
         float amount101 = (float)Math.cos(amount98);
         float amount102 = (float)Math.sin(amount98);
         EffectRenderLayers.a(
            matrices6.peek(),
            vertexConsumer3,
            amount92 + (vector3f9.x * amount99 + vector3f10.x * amount100) * amount95,
            amount93 + (vector3f9.y * amount99 + vector3f10.y * amount100) * amount95,
            amount94 + (vector3f9.z * amount99 + vector3f10.z * amount100) * amount95,
            amount92 + (vector3f9.x * amount101 + vector3f10.x * amount102) * amount95,
            amount93 + (vector3f9.y * amount101 + vector3f10.y * amount102) * amount95,
            amount94 + (vector3f9.z * amount101 + vector3f10.z * amount102) * amount95,
            0.025000002F,
            0.025000002F,
            (float)index8 / value11,
            (float)(index8 + 1) / value11,
            value10,
            0.45F * this.bz,
            0.45F * this.bz,
            amount90 * 0.2F
         );
      }

      for (int index9 = 0; index9 < 4; index9++) {
         float amount103 = amount96 + index9 * 3.1415925F / 2.0F;
         float amount104 = (float)Math.cos(amount103);
         float amount105 = (float)Math.sin(amount103);
         float amount106 = amount92 + (vector3f9.x * amount104 + vector3f10.x * amount105) * amount95;
         float amount107 = amount93 + (vector3f9.y * amount104 + vector3f10.y * amount105) * amount95;
         float amount108 = amount94 + (vector3f9.z * amount104 + vector3f10.z * amount105) * amount95;
         Vector3f vector3f11 = new Vector3f(vector3f9).mul(-amount104).add(new Vector3f(vector3f10).mul(-amount105)).normalize();
         EffectRenderLayers.a(matrices6.peek(), vertexConsumer3, amount106, amount107, amount108, vector3f11, 0.21999998F, 0.059999995F, EffectRenderLayers.c(value10, (0.9F + 0.1F * amount91) * this.bz), amount90 * 0.2F);
         float amount109 = amount103 + 0.7853981F;
         float amount110 = (float)Math.cos(amount109);
         float amount111 = (float)Math.sin(amount109);
         EffectRenderLayers.a(
            matrices6.peek(),
            vertexConsumer3,
            amount92 + (vector3f9.x * amount110 + vector3f10.x * amount111) * amount95,
            amount93 + (vector3f9.y * amount110 + vector3f10.y * amount111) * amount95,
            amount94 + (vector3f9.z * amount110 + vector3f10.z * amount111) * amount95,
            vector3f9,
            vector3f10,
            0.054999996F,
            EffectRenderLayers.c(value10, 0.75F * this.bz),
            0,
            0.0F,
            0.0F,
            0.0F,
            0.0F
         );
      }

      EffectRenderLayers.a(
         matrices6.peek(),
         vertexConsumer3,
         amount92,
         amount93,
         amount94,
         vector3f9,
         vector3f10,
         0.06999999F + 0.040000003F * amount91,
         EffectRenderLayers.c(16777215, 0.9F * this.bz),
         3,
         amount90 * 0.1F,
         0.0F,
         0.0F,
         0.0F
      );
      EffectRenderLayers.a(
         matrices6.peek(),
         vertexConsumer3,
         amount92,
         amount93,
         amount94,
         vector3f9,
         vector3f10,
         amount95 * 1.1500001F,
         EffectRenderLayers.c(value10, (0.059999995F + 0.2F * amount91) * this.bz),
         0,
         0.0F,
         0.0F,
         0.0F,
         0.0F
      );
   }

   public enum Mode {
      ICE,
      HEALTH,
      GOLD,
      WHITE;
   }

   public enum Mode2 {
      RING,
      BRACKETS,
      SOULS,
      CONSTELLATION,
      PULSE,
      RETICLE,
      HELIX;
   }
}
