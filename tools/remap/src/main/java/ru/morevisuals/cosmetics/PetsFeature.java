package ru.morevisuals.cosmetics;

import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Quaternionf;
import org.joml.Vector3f;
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
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public final class PetsFeature extends Feature {
   SettingTypes.EnumSetting ak;
   private @Nullable Vec3d n;
   public int qw;
   public static final String cb = "cosmetic.pets";
   public int lf;
   public static int dx;
   SettingTypes.ColorChoiceSetting k;
   private static boolean fu;
   private SettingTypes.BooleanSetting ag;

   private static void m(WorldModelRenderer worldModelRenderer, EffectGeometry effectGeometry, int value, float amount) {
      MatrixStack matrices2 = worldModelRenderer.a_method286();
      float amount2 = 1.0F + 0.06999999F * MathHelper.sin(amount * 3.2F);
      int value2 = WorldModelRenderer.f(-4395009, value, 0.4F);
      int value3 = WorldModelRenderer.f(value, -1, 0.3F);
      matrices2.push();
      matrices2.scale(amount2, 1.0F / amount2, amount2);
      float[][] values = new float[][]{
         {0.0F, 0.105000004F},
         {0.059999995F, 0.1F},
         {0.114999995F, 0.08F},
         {0.15499999F, 0.044999998F},
         {0.17200002F, 0.005F},
         {0.17000002F, -0.022000002F},
         {0.15499999F, -0.040000003F}
      };
      worldModelRenderer.a(2, value2);
      worldModelRenderer.a(values, 28);
      worldModelRenderer.a(3, value3);
      worldModelRenderer.a(0.0F, 0.02F, 0.0F, 0.05F, 0.9F, 7, 14);

      for (int index = 0; index < 4; index++) {
         float amount3 = index * 1.5707963F + 0.4F;
         worldModelRenderer.a(MathHelper.cos(amount3) * 0.07500001F, 0.034999996F, MathHelper.sin(amount3) * 0.07500001F, 0.022000002F, 0.6F, 4, 10);
      }

      worldModelRenderer.a(3, WorldModelRenderer.f(value, -1, 0.55F));

      for (int index2 = 0; index2 < 18; index2++) {
         float amount4 = index2 * 6.283186F / 18.0F;
         worldModelRenderer.a(MathHelper.cos(amount4) * 0.15800002F, -0.037999995F, MathHelper.sin(amount4) * 0.15800002F, 0.0074999994F, 1.0F, 4, 8);
      }

      matrices2.pop();

      for (int index3 = 0; index3 < 4; index3++) {
         float amount5 = index3 * 1.5707963F + 0.3F;
         float[][] values2 = new float[8][];

         for (int index4 = 0; index4 < values2.length; index4++) {
            float amount6 = index4 / (values2.length - 1.0F);
            float amount7 = 0.03F * amount6 * MathHelper.sin(amount * 2.2F + index3 * 1.4F - amount6 * 5.0F);
            values2[index4] = new float[]{
               MathHelper.cos(amount5) * (0.025000002F + amount7), -0.034999996F - 0.25F * amount6, MathHelper.sin(amount5) * (0.025000002F + amount7)
            };
         }

         effectGeometry.a(
            matrices2.peek(), values2, false, 0.025999999F, 0.008000001F, WorldModelRenderer.f(value2, -1, 0.3F) & 16777215, 0.55F, 0.08F, amount * 0.040000003F + index3 * 0.2F, 10
         );
      }

      for (int index5 = 0; index5 < 8; index5++) {
         float amount8 = index5 * 6.283186F / 8.0F + 0.2F;
         float[][] values3 = new float[9][];

         for (int index6 = 0; index6 < values3.length; index6++) {
            float amount9 = index6 / (values3.length - 1.0F);
            float amount10 = 0.034999996F * amount9 * MathHelper.sin(amount * 2.4F + index5 * 0.9F - amount9 * 4.0F);
            float amount11 = 0.14F * amount2 - 0.03F * amount9;
            values3[index6] = new float[]{
               MathHelper.cos(amount8) * amount11 + amount10 * MathHelper.sin(amount8),
               -0.040000003F - 0.42F * amount9,
               MathHelper.sin(amount8) * amount11 - amount10 * MathHelper.cos(amount8)
            };
         }

         effectGeometry.a(matrices2.peek(), values3, false, 0.010999999F, 0.003F, value3 & 16777215, 0.85F, 0.1F, amount * 0.05F + index5 * 0.12999998F, 9);
      }

      for (int index7 = 0; index7 < 4; index7++) {
         float amount12 = amount * 0.4F + index7 / 4.0F;
         float amount13 = amount12 - (float)Math.floor(amount12);
         float amount14 = index7 * 2.3F + (float)Math.floor(amount12) * 1.9F;
         effectGeometry.a(
            matrices2.peek(),
            MathHelper.cos(amount14) * 0.2F,
            -0.10000001F + 0.45F * amount13,
            MathHelper.sin(amount14) * 0.2F,
            0.022000002F,
            EffectRenderLayers.c(value3 & 16777215, 0.8F * MathHelper.sin(amount13 * 3.1415925F)),
            0,
            0.0F
         );
      }

      effectGeometry.a(matrices2.peek(), 0.0F, 0.02F, 0.0F, 0.33999997F, EffectRenderLayers.c(value & 16777215, 0.21999998F + 0.059999995F * MathHelper.sin(amount * 3.2F)), 0, 0.0F);
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      subscriptions.a(ClientTickChannel.a, client2 -> CosmeticRenderer.iq());
      cu();
   }

   static boolean a_method10(PetsFeature.Mode2 mode2) {
      return mode2.ordinal() <= PetsFeature.Mode2.JELLY.ordinal();
   }

   public static @Nullable CosmeticRenderer a_method11(PetsFeature.Mode2 mode22) {
      return a_method10(mode22) && ClientRuntime.a_method249().b("cosmetic.pets") instanceof PetsFeature petsFeature && petsFeature.ag != null && !petsFeature.ag.a()
         ? null
         : CosmeticRenderer.a_method27("pets/" + mode22.name().toLowerCase(Locale.ROOT));
   }

   private static void b(WorldModelRenderer worldModelRenderer2, EffectGeometry effectGeometry2, int value4, float amount15, float amount16) {
      MatrixStack matrices3 = worldModelRenderer2.a_method286();
      float amount17 = MathHelper.clamp(amount15 * 0.059999995F, 0.0F, 0.21999998F);
      float amount18 = 0.03F * MathHelper.sin(amount16 * 3.0F);
      float amount19 = 1.0F + amount17 + amount18;
      float[][] values4 = new float[20][];

      for (int index8 = 0; index8 < values4.length; index8++) {
         float amount20 = 3.1415925F * index8 / (values4.length - 1.0F);
         values4[index8] = new float[]{0.19500001F * MathHelper.sin(amount20) * MathHelper.sin(amount20 / 2.0F), 0.05F + 0.2F * MathHelper.cos(amount20) * amount19};
      }

      worldModelRenderer2.a(5, WorldModelRenderer.f(-2826776, value4, 0.5F));
      worldModelRenderer2.a(values4, 28);
      float amount21 = g(amount16, 0.0F);

      for (int index9 = -1; index9 <= 1; index9 += 2) {
         matrices3.push();
         matrices3.translate(index9 * 0.056000005F, 0.02F, 0.12999998F);
         matrices3.scale(1.0F, Math.max(0.12F, 1.0F - amount21), 1.0F);
         worldModelRenderer2.a(1, -15920872);
         worldModelRenderer2.a(0.0F, 0.0F, 0.0F, 0.028999997F, 1.3F, 7, 12);
         worldModelRenderer2.a(3, -1);
         worldModelRenderer2.a(-index9 * 0.002F - 0.008999999F, 0.0139999995F, 0.022000002F, 0.008999999F, 1.0F, 4, 8);
         worldModelRenderer2.a(0.008000001F, -0.011999999F, 0.025000002F, 0.0045000003F, 1.0F, 3, 6);
         matrices3.pop();
         worldModelRenderer2.a(3, -25160);
         matrices3.push();
         matrices3.translate(index9 * 0.09200001F, -0.027999999F, 0.11200001F);
         matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(index9 * 38.0F));
         matrices3.scale(1.0F, 0.55F, 0.25F);
         worldModelRenderer2.a(0.0F, 0.0F, 0.0F, 0.022000002F, 1.0F, 4, 10);
         matrices3.pop();
      }

      effectGeometry2.a(matrices3.peek(), 0.0F, 0.05F + 0.2F * amount19, 0.0F, 0.05F * HatFeature.h(amount16, 0.5F), EffectRenderLayers.c(16777215, 0.85F), 3, 0.0F);
      effectGeometry2.a(matrices3.peek(), 0.0F, 0.0F, 0.0F, 0.3F, EffectRenderLayers.c(value4 & 16777215, 0.15999998F), 0, 0.0F);
   }

   public static void cu() {
      if (!fu) {
         fu = true;
         WorldRenderEvents.AFTER_ENTITIES.register(PetsFeature::i);
      }
   }

   private static double a(MinecraftClient client3, double amount22, double amount23, double amount24) {
      Vec3d vec3d = new Vec3d(amount22, amount23 + 1.1, amount24);
      Vec3d vec3d2 = new Vec3d(amount22, amount23 - 4.0, amount24);
      BlockHitResult blockHitResult = client3.world.raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, ShapeContext.absent()));
      return blockHitResult.getType() == Type.MISS ? amount23 : blockHitResult.getPos().y;
   }

   private static void b(WorldModelRenderer worldModelRenderer3, EffectGeometry effectGeometry3, int value5, float amount25) {
      MatrixStack matrices4 = worldModelRenderer3.a_method286();
      float amount26 = 0.12F;
      float amount27 = 0.09799999F;
      float amount28 = 0.12F;
      float amount29 = 4.0F;
      worldModelRenderer3.a(8, -920328);
      worldModelRenderer3.a(amount26, amount27, amount28, amount29, 8, 32, 0.0, 6.283185307179585);
      matrices4.push();
      matrices4.scale(1.0F, -1.0F, 1.0F);
      worldModelRenderer3.a(amount26, amount27 * 0.9F, amount28, amount29, 8, 32, 0.0, 6.283185307179585);
      matrices4.pop();
      worldModelRenderer3.a(1, -16118251);

      for (int index10 = -1; index10 <= 1; index10 += 2) {
         matrices4.push();
         matrices4.scale(1.0F, index10, 1.0F);
         worldModelRenderer3.a(amount26 * 1.05F, 0.05F, amount28 * 1.05F, amount29, 6, 16, 0.6207963267948965, 2.520796326794897);
         matrices4.pop();
      }

      float amount30 = MathHelper.sin(amount25 * 1.4F) * 0.044999998F;
      int value6 = WorldModelRenderer.f(value5, -1, 0.25F);
      worldModelRenderer3.a(3, value6);
      matrices4.push();
      matrices4.translate(amount30, 0.0F, amount28 * 1.05F + 0.002F);
      matrices4.scale(1.6F, 0.75F, 0.35F);
      worldModelRenderer3.a(0.0F, 0.0F, 0.0F, 0.015999999F, 1.0F, 5, 12);
      matrices4.pop();
      effectGeometry3.a(matrices4.peek(), amount30, 0.0F, amount28 * 1.05F + 0.01F, 0.05F, EffectRenderLayers.c(value6 & 16777215, 0.8F), 0, 0.0F);
      worldModelRenderer3.a(1, -2234897);
      worldModelRenderer3.a(amount27 - 0.01F, amount27 + 0.054999996F, 0.011999999F, 0.008999999F, 10, false, false);
      worldModelRenderer3.a(0.0F, amount27 + 0.059999995F, 0.0F, 0.016999999F, 0.7F, 5, 12);
      matrices4.push();
      matrices4.translate(0.0F, amount27 + 0.061999995F, 0.0F);
      matrices4.multiply(RotationAxis.POSITIVE_Y.rotation(amount25 * 26.0F));
      worldModelRenderer3.a(8, -920328);
      worldModelRenderer3.a(-0.16999999F, -0.0039999997F, -0.018999998F, 0.17000002F, 0.004F, 0.018999998F);
      worldModelRenderer3.a(-0.018999998F, -0.0039999997F, -0.16999999F, 0.018999998F, 0.004F, 0.17000002F);
      worldModelRenderer3.a(3, value5);
      worldModelRenderer3.a(0.15F, -0.0049999994F, -0.020000001F, 0.17000002F, 0.005F, 0.02F);
      worldModelRenderer3.a(-0.16999999F, -0.0049999994F, -0.020000001F, -0.14999999F, 0.005F, 0.02F);
      matrices4.pop();
      worldModelRenderer3.a(1, -3550237);
      matrices4.push();
      matrices4.translate(0.0F, -amount27 * 0.9F, 0.0F);
      worldModelRenderer3.a(0.044999998F, 0.01F, 20, 6);
      worldModelRenderer3.a(3, WorldModelRenderer.f(value5, -1, 0.4F));
      worldModelRenderer3.a(-0.0060000005F, 0.0F, 0.040000003F, 0.040000003F, 20, true, false);
      float amount31 = 0.85F + 0.15F * MathHelper.sin(amount25 * 31.0F) * MathHelper.sin(amount25 * 17.0F);
      effectGeometry3.a(matrices4.peek(), 0.0F, -0.040000003F, 0.0F, 0.10999999F * amount31, EffectRenderLayers.c(value5 & 16777215, 0.75F), 0, 0.0F);
      effectGeometry3.a(
         matrices4.peek(),
         new float[][]{{0.0F, -0.010000001F, 0.0F}, {0.0F, -0.089999996F, 0.0F}, {0.0F, -0.16999999F, 0.0F}},
         false,
         0.03F * amount31,
         0.004F,
         value5 & 16777215,
         0.7F,
         0.0F,
         amount25 * 0.3F,
         9
      );
      matrices4.pop();

      for (int index11 = -1; index11 <= 1; index11 += 2) {
         boolean enabled = ((int)(amount25 * 1.6F) + (index11 > 0 ? 1 : 0)) % 2 == 0;
         int value7 = index11 > 0 ? value5 : -1;
         worldModelRenderer3.a(enabled ? 3 : 1, enabled ? value7 : -13025204);
         worldModelRenderer3.a(index11 * (amount26 + 0.004F), 0.03F, -0.029999997F, 0.011999999F, 1.0F, 4, 8);
         if (enabled) {
            effectGeometry3.a(matrices4.peek(), index11 * (amount26 + 0.011999999F), 0.03F, -0.029999997F, 0.044999998F, EffectRenderLayers.c(value7 & 16777215, 0.8F), 0, 0.0F);
         }
      }
   }

   public PetsFeature() {
      super(FeatureDescriptor.b("cosmetic.pets").a(FeatureCategory.COSMETICS).a("paw").a(0, 0).c("pets", "pet", "companion", "питомец", "питомцы", "спутник").a());
   }

   private static float g(float amount32, float amount33) {
      float amount34 = (amount32 + amount33) % 3.6999998F;
      return amount34 < 0.14F ? MathHelper.sin(amount34 / 0.14F * 3.1415925F) : 0.0F;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ak = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".form", PetsFeature.Mode2.class, PetsFeature.Mode2.DROPLET));
      this.k = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.ag = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hd", true));
   }

   private void a(WorldRenderContext worldRenderContext, LivingEntity livingEntity, PetsFeature.Mode2 mode23, int value8) {
      MinecraftClient instance = MinecraftClient.getInstance();
      if (!livingEntity.isSleeping()) {
         CosmeticStateCache.Entry entry = CosmeticStateCache.a_method4(livingEntity);
         long timestamp = System.nanoTime();
         float amount35 = entry.ck == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - entry.ck) / 1.0E9F);
         entry.ck = timestamp;
         float amount36 = HatFeature.s();
         float tickProgress = instance.getRenderTickCounter().getTickProgress(false);
         float amount37 = MathHelper.lerpAngleDegrees(tickProgress, livingEntity.lastBodyYaw, livingEntity.bodyYaw);
         float amount38 = MathHelper.lerpAngleDegrees(tickProgress, livingEntity.lastHeadYaw, livingEntity.headYaw);
         CosmeticRenderer cosmeticRenderer = a_method11(mode23);
         PetsFeature.Mode mode = cosmeticRenderer != null ? a_method12(mode23) : PetsFeature.Mode.FLY;
         double amount39 = Math.toRadians(-amount37);
         Vec3d vec3d3 = entry.l;
         Vec3d vec3d4 = entry.m;
         float amount40 = entry.dw;
         if (mode == PetsFeature.Mode.FLY) {
            double amount41 = 0.6799999999999999;
            double amount42 = -0.5500000000000002;
            Vec3d vec3d5 = livingEntity.getLerpedPos(tickProgress)
               .add(
                  amount41 * Math.cos(amount39) + amount42 * Math.sin(amount39),
                  1.7199999999999998 + 0.05999999999999999 * Math.sin(amount36 * 2.0999999999999996),
                  -amount41 * Math.sin(amount39) + amount42 * Math.cos(amount39)
               );
            if (vec3d3 == null || vec3d3.squaredDistanceTo(vec3d5) > 64.0) {
               vec3d3 = vec3d5;
               vec3d4 = Vec3d.ZERO;
            }

            Vec3d vec3d6 = vec3d5.subtract(vec3d3).multiply(55.0).subtract(vec3d4.multiply(12.0));
            vec3d4 = vec3d4.add(vec3d6.multiply(amount35));
            vec3d3 = vec3d3.add(vec3d4.multiply(amount35));
            amount40 = MathHelper.lerpAngleDegrees(Math.min(1.0F, amount35 * 6.0F), amount40, amount38);
            entry.ni = 0.6F;
         } else {
            double amount43 = 0.95;
            double amount44 = -0.6999999999999998;
            Vec3d lerpedPos = livingEntity.getLerpedPos(tickProgress);
            double amount45 = lerpedPos.x + amount43 * Math.cos(amount39) + amount44 * Math.sin(amount39);
            double amount46 = lerpedPos.z - amount43 * Math.sin(amount39) + amount44 * Math.cos(amount39);
            double amount47 = a(instance, amount45, lerpedPos.y, amount46);
            Vec3d vec3d7 = new Vec3d(amount45, amount47, amount46);
            if (vec3d3 == null || vec3d3.squaredDistanceTo(vec3d7) > 144.0 || Math.abs(vec3d3.y - amount47) > 3.0) {
               vec3d3 = vec3d7;
               vec3d4 = Vec3d.ZERO;
            }

            double amount48 = mode == PetsFeature.Mode.CRAWL ? 1.6000000000000003 : 7.5;
            Vec3d vec3d8 = new Vec3d(vec3d7.x - vec3d3.x, 0.0, vec3d7.z - vec3d3.z);
            double amount49 = vec3d8.length();
            Vec3d vec3d9 = amount49 < 0.12 ? Vec3d.ZERO : vec3d8.multiply(Math.min(amount48, amount49 * 3.1999999999999997) / amount49);
            vec3d4 = vec3d4.add(vec3d9.subtract(vec3d4).multiply(Math.min(1.0, amount35 * 6.0)));
            double amount50 = vec3d3.y + (a(instance, vec3d3.x, vec3d3.y + 0.6000000000000001, vec3d3.z) - vec3d3.y) * Math.min(1.0, amount35 * 14.0);
            vec3d3 = new Vec3d(vec3d3.x + vec3d4.x * amount35, amount50, vec3d3.z + vec3d4.z * amount35);
            double amount51 = Math.sqrt(vec3d4.x * vec3d4.x + vec3d4.z * vec3d4.z);
            if (amount51 > 0.25) {
               amount40 = MathHelper.lerpAngleDegrees(Math.min(1.0F, amount35 * 8.0F), amount40, (float)Math.toDegrees(Math.atan2(-vec3d4.x, vec3d4.z)));
            } else {
               amount40 = MathHelper.lerpAngleDegrees(Math.min(1.0F, amount35 * 2.0F), amount40, amount38);
            }

            entry.oo = entry.oo + (float)(amount51 / (mode == PetsFeature.Mode.CRAWL ? 0.12 : 0.26000000000000006) * 3.1415926535897936 * amount35);
            entry.ni = entry.ni + ((float)Math.min(1.0, amount51 / 3.0) - entry.ni) * Math.min(1.0F, amount35 * 8.0F);
         }

         entry.l = vec3d3;
         entry.m = vec3d4;
         entry.dw = amount40;
         Vec3d vec3d10 = worldRenderContext.worldState().cameraRenderState.pos;
         float amount52 = cosmeticRenderer != null ? Math.max(0.5F, (cosmeticRenderer.ey - cosmeticRenderer.sl) * 0.0625F) : 0.6F;
         if (!a(instance, worldRenderContext.worldState().cameraRenderState.orientation, vec3d10, vec3d3.add(0.0, amount52 * 0.5, 0.0), amount52)) {
            this.qw++;
         } else {
            MatrixStack matrices5 = worldRenderContext.matrices();
            matrices5.push();
            matrices5.translate(vec3d3.x - vec3d10.x, vec3d3.y - vec3d10.y, vec3d3.z - vec3d10.z);
            float amount53 = livingEntity.hurtTime > 0 ? MathHelper.sin(livingEntity.hurtTime * 2.4F) * livingEntity.hurtTime / 10.0F : 0.0F;
            matrices5.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-amount40 + amount53 * 25.0F));
            matrices5.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(amount53 * 12.0F));
            EffectGeometry effectGeometry4 = new EffectGeometry();
            int value9 = 0xFF000000 | value8;
            if (cosmeticRenderer != null) {
               float amount54 = WorldModelRenderer.a(instance.world, vec3d3.add(0.0, 0.30000000000000004, 0.0));
               if (mode != PetsFeature.Mode.FLY) {
                  matrices5.translate(0.0F, -cosmeticRenderer.sl * 0.0625F, 0.0F);
               }

               cosmeticRenderer.a(
                  matrices5,
                  CosmeticRenderer.a(worldRenderContext.consumers().getBuffer(CosmeticRenderer.d_recovered2)),
                  value9 & 16777215,
                  new CosmeticRenderer.Data(HatFeature.a(), amount36, entry.ni, (float)Math.sin(amount36 * 6.0F), amount54, entry.oo),
                  effectGeometry4
               );
               matrices5.pop();
               if (!effectGeometry4.az()) {
                  effectGeometry4.c(worldRenderContext.consumers().getBuffer(EffectRenderLayers.a));
               }

               this.lf++;
            } else {
               WorldModelRenderer worldModelRenderer4 = new WorldModelRenderer(matrices5, worldRenderContext.consumers().getBuffer(WorldModelRenderer.b_recovered2), WorldModelRenderer.a(instance.world, vec3d3));
               worldModelRenderer4.b(amount36);
               switch (mode23) {
                  case DROPLET:
                     b(worldModelRenderer4, effectGeometry4, value9, (float)vec3d4.length(), amount36);
                     break;
                  case DRONE:
                     b(worldModelRenderer4, effectGeometry4, value9, amount36);
                     break;
                  case JELLY:
                     m(worldModelRenderer4, effectGeometry4, value9, amount36);
               }

               matrices5.pop();
               if (!effectGeometry4.az()) {
                  effectGeometry4.c(worldRenderContext.consumers().getBuffer(EffectRenderLayers.a));
               }

               this.lf++;
            }
         }
      }
   }

   public static void a(PetsFeature.Mode2 mode24, WorldModelRenderer worldModelRenderer5, EffectGeometry effectGeometry5, int value10, float amount55) {
      switch (mode24) {
         case DROPLET:
            b(worldModelRenderer5, effectGeometry5, value10, 0.0F, amount55);
            break;
         case DRONE:
            b(worldModelRenderer5, effectGeometry5, value10, amount55);
            break;
         case JELLY:
            m(worldModelRenderer5, effectGeometry5, value10, amount55);
      }
   }

   public @Nullable Vec3d b() {
      return this.n;
   }

   public static PetsFeature.Mode a_method12(PetsFeature.Mode2 mode25) {
      return switch (mode25) {
         case CORGI, SHIBA, HUSKY, DACHSHUND, KITTEN, FOX, BUNNY, HAMSTER, TURTLE, PENGUIN -> PetsFeature.Mode.WALK;
         case CATERPILLAR, WORM -> PetsFeature.Mode.CRAWL;
         default -> PetsFeature.Mode.FLY;
      };
   }

   private static void i(WorldRenderContext worldRenderContext2) {
      MinecraftClient instance2 = MinecraftClient.getInstance();
      if (instance2.player != null && instance2.world != null && ClientRuntime.a_method249().b("cosmetic.pets") instanceof PetsFeature petsFeature2) {
         RenderBudget.a(RenderBudget.b("cosmetic.pets"), ProfilingStage.WORLD);

         try {
            if (ClientRuntime.a_method249().c("cosmetic.pets")) {
               CosmeticState cosmeticState = CosmeticState.b();
               if (cosmeticState.pet() != null) {
                  petsFeature2.a(worldRenderContext2, instance2.player, cosmeticState.pet(), cosmeticState.petTint().by());
                  petsFeature2.n = CosmeticStateCache.a_method4(instance2.player).l;
               }
            } else {
               petsFeature2.n = null;
            }

            for (AbstractClientPlayerEntity abstractClientPlayerEntity : instance2.world.getPlayers()) {
               if (abstractClientPlayerEntity != instance2.player) {
                  CosmeticState cosmeticState2 = CosmeticStateCache.c(abstractClientPlayerEntity.getUuid());
                  if (cosmeticState2 != null && cosmeticState2.pet() != null && !abstractClientPlayerEntity.isInvisible()) {
                     petsFeature2.a(worldRenderContext2, abstractClientPlayerEntity, cosmeticState2.pet(), cosmeticState2.petTint().by());
                     dx++;
                  }
               }
            }

            if (CosmeticStateCache.at) {
               for (Entity entity2 : instance2.world.getEntities()) {
                  if (entity2 instanceof PlayerLikeEntity playerLikeEntity && !(entity2 instanceof PlayerEntity)) {
                     CosmeticState cosmeticState3 = CosmeticStateCache.c(entity2.getUuid());
                     if (cosmeticState3 != null && cosmeticState3.pet() != null) {
                        petsFeature2.a(worldRenderContext2, playerLikeEntity, cosmeticState3.pet(), cosmeticState3.petTint().by());
                        dx++;
                     }
                  }
               }
            }
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("cosmetic.pets", exception);
         } finally {
            RenderBudget.ht();
         }
      }
   }

   static boolean a(MinecraftClient client4, Quaternionf quaternionf, Vec3d vec3d11, Vec3d vec3d12, float amount56) {
      double amount57 = vec3d12.x - vec3d11.x;
      double amount58 = vec3d12.y - vec3d11.y;
      double amount59 = vec3d12.z - vec3d11.z;
      double amount60 = Math.sqrt(amount57 * amount57 + amount58 * amount58 + amount59 * amount59);
      if (amount60 < amount56 + 1.0) {
         return true;
      }

      Vector3f vector3f = new Vector3f(0.0F, 0.0F, -1.0F).rotate(quaternionf);
      double amount61 = (amount57 * vector3f.x + amount58 * vector3f.y + amount59 * vector3f.z) / amount60;
      double amount62 = Math.max(1.0, (double)client4.getWindow().getFramebufferWidth() / Math.max(1, client4.getWindow().getFramebufferHeight()));
      double amount63 = Math.atan(
         Math.tan(Math.toRadians(client4.options.getFov().getValue().intValue() * 1.2000000000000002) / 2.0) * Math.sqrt(1.0 + amount62 * amount62)
      );
      double amount64 = Math.min(3.1415926535897936, amount63 + Math.asin(Math.min(1.0, amount56 / amount60)) + Math.toRadians(8.0));
      return amount61 > Math.cos(amount64);
   }

   public enum Mode {
      FLY,
      WALK,
      CRAWL;
   }

   public enum Mode2 {
      DROPLET,
      DRONE,
      JELLY,
      CORGI,
      SHIBA,
      HUSKY,
      DACHSHUND,
      KITTEN,
      FOX,
      BUNNY,
      HAMSTER,
      CATERPILLAR,
      WORM,
      AXOLOTL,
      TURTLE,
      PENGUIN,
      OWL,
      BULLFINCH,
      KOI,
      DRAGON;
   }
}
