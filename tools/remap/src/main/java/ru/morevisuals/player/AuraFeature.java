package ru.morevisuals.player;

import java.util.Random;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.render.world.EffectRenderLayers;
import ru.morevisuals.render.world.LightCache;
import ru.morevisuals.render.world.EffectTransforms;
import ru.morevisuals.cosmetics.CosmeticRenderer;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.geometry.EffectColor;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public final class AuraFeature extends Feature {
   public int ax;
   private SettingTypes.FloatSetting ao;
   private SettingTypes.ColorChoiceSetting c;
   private final Random d = new Random();
   public int er;
   public static final String cz = "player.aura";
   private SettingTypes.EnumSetting as;
   private static boolean l;
   private static final int rw = 36;

   public AuraFeature() {
      super(
         FeatureDescriptor.b("player.aura")
            .a(FeatureCategory.PLAYER)
            .a("ring")
            .a(0, 1)
            .c("aura", "аура", "орбиты", "огоньки", "свечение", "пламя", "разряды", "клинки", "кристаллы", "печать", "тень", "планеты")
            .a()
      );
   }

   private static void a(Entry entry, VertexConsumer vertexConsumer, float[] values, float[] values2, float amount, int value, float amount2, float amount3) {
      Vector3f vector3f = new Vector3f(values2[0] - values[0], values2[1] - values[1], values2[2] - values[2]);
      Vector3f vector3f2 = vector3f.cross(new Vector3f((values[0] + values2[0]) / 2.0F, (values[1] + values2[1]) / 2.0F, (values[2] + values2[2]) / 2.0F), new Vector3f());
      if (!(vector3f2.lengthSquared() < 1.0E-10F)) {
         vector3f2.normalize().mul(amount / 2.0F);
         EffectRenderLayers.a(
            entry,
            vertexConsumer,
            values[0],
            values[1],
            values[2],
            vector3f2.x,
            vector3f2.y,
            vector3f2.z,
            values2[0],
            values2[1],
            values2[2],
            vector3f2.x,
            vector3f2.y,
            vector3f2.z,
            0.0F,
            1.0F,
            value,
            amount2,
            amount2,
            amount3 * 0.1F,
            9
         );
      }
   }

   private static void a(Entry entry2, VertexConsumer vertexConsumer2, Matrix4f matrix4f, float amount4, int value2, float amount5, float amount6, float amount7, float amount8) {
      float amount9 = 0.040000003F;
      float[][] values3 = new float[37][];
      float[][] values4 = new float[37][];
      float[] values5 = new float[37];

      for (int index = 0; index <= 36; index++) {
         float amount10 = 6.283186F * index / 36.0F;
         Vector4f vector4f = matrix4f.transform(new Vector4f(MathHelper.cos(amount10) * amount4, 0.0F, MathHelper.sin(amount10) * amount4, 1.0F));
         Vector4f vector4f2 = matrix4f.transform(new Vector4f(-MathHelper.sin(amount10), 0.0F, MathHelper.cos(amount10), 0.0F));
         Vector3f vector3f3 = new Vector3f(vector4f2.x, vector4f2.y, vector4f2.z).cross(new Vector3f(-vector4f.x, -vector4f.y, -vector4f.z));
         if (vector3f3.lengthSquared() < 1.0E-10F) {
            vector3f3.set(0.0F, 1.0F, 0.0F);
         }

         vector3f3.normalize().mul(amount9);
         values3[index] = new float[]{vector4f.x, vector4f.y, vector4f.z};
         values4[index] = new float[]{vector3f3.x, vector3f3.y, vector3f3.z};
         values5[index] = b(amount10, amount6, amount7) * amount8;
      }

      for (int index2 = 0; index2 < 36; index2++) {
         float[] values6 = values3[index2];
         float[] values7 = values3[index2 + 1];
         float[] values8 = values4[index2];
         float[] values9 = values4[index2 + 1];
         EffectRenderLayers.a(
            entry2,
            vertexConsumer2,
            values6[0],
            values6[1],
            values6[2],
            values8[0],
            values8[1],
            values8[2],
            values7[0],
            values7[1],
            values7[2],
            values9[0],
            values9[1],
            values9[2],
            index2 / 36.0F,
            (index2 + 1) / 36.0F,
            value2,
            values5[index2],
            values5[index2 + 1],
            amount5,
            9
         );
      }
   }

   private static void a(Entry entry3, VertexConsumer vertexConsumer3, Matrix4f matrix4f2, float amount11, int value3, float amount12, float amount13, float amount14) {
      a(entry3, vertexConsumer3, matrix4f2, amount11, value3, amount12, amount13, amount14, 1.0F);
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.as = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", AuraFeature.Mode.class, AuraFeature.Mode.ORBITS));
      this.c = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.THEME));
      this.ao = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".size", 0.7F, 1.4F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %"));
   }

   private void am(MinecraftClient client2) {
      CosmeticRenderer.iq();
      ClientPlayerEntity player2 = client2.player;
      if (a(client2, player2)) {
         AuraFeature.Mode mode = (AuraFeature.Mode)this.as.a();
         int value4 = this.c.f();
         float amount15 = (Float)this.ao.a();
         switch (mode) {
            case FLAMES:
               for (int index3 = 0; index3 < 2; index3++) {
                  double amount16 = this.d.nextDouble() * 3.1415926535897936 * 2.0;
                  double amount17 = 0.44999999999999996 * amount15;
                  LightCache.a(
                     15,
                     player2.getX() + Math.cos(amount16) * amount17,
                     player2.getY() + 0.30000000000000004 + this.d.nextDouble() * 0.5,
                     player2.getZ() + Math.sin(amount16) * amount17,
                     0.0,
                     0.7999999999999999 + this.d.nextDouble() * 0.6000000000000001,
                     0.0,
                     0.05F,
                     0.9F,
                     this.d.nextInt(3) == 0 ? 16765562 : 16742954,
                     -0.29999998F,
                     0.7F,
                     6
                  );
               }

               return;
            case ELECTRIC:
               if (this.d.nextInt(4) == 0) {
                  double amount18 = this.d.nextDouble() * 3.1415926535897936 * 2.0;
                  LightCache.a(
                     1,
                     player2.getX() + Math.cos(amount18) * 0.5 * amount15,
                     player2.getY() + this.d.nextDouble() * player2.getHeight(),
                     player2.getZ() + Math.sin(amount18) * 0.5 * amount15,
                     Math.cos(amount18) * 2.1999999999999997,
                     1.0 + this.d.nextDouble() * 1.5,
                     Math.sin(amount18) * 2.1999999999999997,
                     0.05F,
                     0.35F,
                     this.d.nextBoolean() ? 16777215 : value4,
                     9.0F,
                     0.5F,
                     1
                  );
               }

               return;
            case BLADES:
            case SEAL:
            default:
               if (mode != AuraFeature.Mode.WISPS) {
                  return;
               }

               for (int index4 = 0; index4 < 2; index4++) {
                  double amount19 = this.d.nextDouble() * 3.1415926535897936 * 2.0;
                  double amount20 = (0.35000000000000003 + this.d.nextDouble() * 0.25) * amount15;
                  int value5 = this.d.nextInt(4) == 0 ? ThemeColors.a(0xFF000000 | value4, -1, 0.6F) & 16777215 : value4;
                  LightCache.a(
                     0,
                     player2.getX() + Math.cos(amount19) * amount20,
                     player2.getY() + 0.05000000000000001 + this.d.nextDouble() * 0.2,
                     player2.getZ() + Math.sin(amount19) * amount20,
                     (this.d.nextDouble() - 0.5) * 0.14999999999999997,
                     0.5499999999999999 + this.d.nextDouble() * 0.44999999999999996,
                     (this.d.nextDouble() - 0.5) * 0.14999999999999997,
                     (0.059999995F + this.d.nextFloat() * 0.05F) * amount15,
                     1.1F + this.d.nextFloat() * 0.6F,
                     value5,
                     -0.25F,
                     0.6F,
                     28
                  );
                  this.er++;
               }

               return;
            case CRYSTALS:
               if (this.d.nextInt(6) == 0) {
                  double amount21 = this.d.nextDouble() * 3.1415926535897936 * 2.0;
                  LightCache.a(
                     3,
                     player2.getX() + Math.cos(amount21) * 0.7999999999999999 * amount15,
                     player2.getY() + 0.4000000000000001 + this.d.nextDouble() * 1.2000000000000002,
                     player2.getZ() + Math.sin(amount21) * 0.7999999999999999 * amount15,
                     0.0,
                     0.10000000000000002,
                     0.0,
                     0.089999996F,
                     0.6F,
                     16777215,
                     0.0F,
                     0.5F,
                     10
                  );
               }

               return;
            case SHADOW:
               for (int index5 = 0; index5 < 2; index5++) {
                  double amount22 = this.d.nextDouble() * 3.1415926535897936 * 2.0;
                  double amount23 = (0.30000000000000004 + this.d.nextDouble() * 0.30000000000000004) * amount15;
                  LightCache.a(
                     21,
                     player2.getX() + Math.cos(amount22) * amount23,
                     player2.getY() + 0.05000000000000001,
                     player2.getZ() + Math.sin(amount22) * amount23,
                     -Math.sin(amount22) * 0.35000000000000003,
                     0.5499999999999999 + this.d.nextDouble() * 0.4000000000000001,
                     Math.cos(amount22) * 0.35000000000000003,
                     (0.27999997F + this.d.nextFloat() * 0.18F) * amount15,
                     1.6F,
                     ThemeColors.a(-15988204, 0xFF000000 | value4, 0.18F) & 16777215,
                     -0.10000001F,
                     0.6F,
                     20
                  );
               }
         }
      }
   }

   private static void a(
      Entry entry4, VertexConsumer vertexConsumer4, float amount24, float amount25, float amount26, float amount27, float amount28, int value6, float amount29, Vector3f vector3f4, Vector3f vector3f5
   ) {
      byte value7 = 48;
      float amount30 = amount27 * 1.08F;
      float amount31 = 1.6F;
      float amount32 = 0.033999998F;
      float[][] values10 = new float[value7 + 1][3];
      float[][] values11 = new float[value7 + 1][3];
      float[] values12 = new float[value7 + 1];
      int value8 = ThemeColors.a(0xFF000000 | value6, -1, 0.55F) & 16777215;

      for (int index6 = 0; index6 < 2; index6++) {
         float amount33 = amount29 * 0.9F + index6 * 3.1415925F;
         float amount34 = (amount29 * 0.32000002F + index6 * 0.5F) % 1.0F;

         for (int index7 = 0; index7 <= value7; index7++) {
            float amount35 = (float)index7 / value7;
            float amount36 = amount35 * amount31 * 6.283186F + amount33;
            float amount37 = (0.62F - 0.2F * amount35) * amount28;
            values10[index7][0] = amount24 + MathHelper.cos(amount36) * amount37;
            values10[index7][1] = amount25 + 0.05F + amount35 * amount30;
            values10[index7][2] = amount26 + MathHelper.sin(amount36) * amount37;
            float amount38 = -MathHelper.sin(amount36) * amount37 * amount31 * 6.283186F;
            float amount39 = amount30;
            float amount40 = MathHelper.cos(amount36) * amount37 * amount31 * 6.283186F;
            Vector3f vector3f6 = new Vector3f(amount38, amount39, amount40).cross(new Vector3f(-values10[index7][0], -values10[index7][1], -values10[index7][2]));
            if (vector3f6.lengthSquared() < 1.0E-10F) {
               vector3f6.set(1.0F, 0.0F, 0.0F);
            }

            vector3f6.normalize().mul(amount32);
            values11[index7][0] = vector3f6.x;
            values11[index7][1] = vector3f6.y;
            values11[index7][2] = vector3f6.z;
            float amount41 = MathHelper.sin(3.1415925F * amount35);
            float amount42 = amount34 - amount35;
            amount42 -= (float)Math.floor(amount42);
            values12[index7] = amount41 * (0.15999998F + 0.84000003F * (float)Math.exp(-amount42 * 4.5F));
         }

         for (int index8 = 0; index8 < value7; index8++) {
            float[] values13 = values10[index8];
            float[] values14 = values10[index8 + 1];
            float[] values15 = values11[index8];
            float[] values16 = values11[index8 + 1];
            EffectRenderLayers.a(
               entry4,
               vertexConsumer4,
               values13[0],
               values13[1],
               values13[2],
               values15[0],
               values15[1],
               values15[2],
               values14[0],
               values14[1],
               values14[2],
               values16[0],
               values16[1],
               values16[2],
               (float)index8 / value7,
               (float)(index8 + 1) / value7,
               value6,
               values12[index8],
               values12[index8 + 1],
               amount29 * 0.2F + index6 * 0.5F,
               9
            );
         }

         int value9 = Math.min(value7, Math.round(amount34 * value7));
         float amount43 = MathHelper.sin(3.1415925F * amount34);
         EffectRenderLayers.a(
            entry4,
            vertexConsumer4,
            values10[value9][0],
            values10[value9][1],
            values10[value9][2],
            vector3f4,
            vector3f5,
            0.23999998F * amount28,
            EffectRenderLayers.c(value6, 0.3F * amount43),
            0,
            amount29,
            0.0F,
            0.0F,
            0.0F
         );
         EffectRenderLayers.a(
            entry4,
            vertexConsumer4,
            values10[value9][0],
            values10[value9][1],
            values10[value9][2],
            vector3f4,
            vector3f5,
            0.08499999F * amount28,
            EffectRenderLayers.c(value8, 0.95F * amount43),
            0,
            amount29,
            0.0F,
            0.0F,
            0.0F
         );
      }
   }

   static float b(float amount44, float amount45, float amount46) {
      float amount47 = amount46 >= 0.0F ? amount45 - amount44 : amount44 - amount45;
      amount47 -= 6.283186F * (float)Math.floor(amount47 / 6.283186F);
      return 0.14F + 0.8600001F * (float)Math.exp(-amount47 * 1.05F);
   }

   private void a(WorldRenderContext worldRenderContext, ClientPlayerEntity player3, AuraFeature.Mode mode2) {
      MinecraftClient instance = MinecraftClient.getInstance();
      float tickProgress = instance.getRenderTickCounter().getTickProgress(false);
      Vec3d lerpedPos = player3.getLerpedPos(tickProgress);
      Vec3d vec3d = worldRenderContext.worldState().cameraRenderState.pos;
      float amount48 = (float)(System.nanoTime() % 600000000000L / 1.0E9);
      float amount49 = (Float)this.ao.a();
      float height = player3.getHeight();
      int value10 = this.c.f();
      Entry entry5 = worldRenderContext.matrices().peek();
      Quaternionf orientation2 = worldRenderContext.worldState().cameraRenderState.orientation;
      Vector3f vector3f7 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation2);
      Vector3f vector3f8 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation2);
      float amount50 = (float)(lerpedPos.x - vec3d.x);
      float amount51 = (float)(lerpedPos.y - vec3d.y);
      float amount52 = (float)(lerpedPos.z - vec3d.z);
      switch (mode2) {
         case FLAMES:
            VertexConsumer buffer = worldRenderContext.consumers().getBuffer(EffectRenderLayers.a);
            byte value11 = 12;

            for (int index9 = 0; index9 < value11; index9++) {
               float amount53 = 6.283186F * index9 / value11 + amount48 * 0.6F;
               float amount54 = 0.5F * amount49;
               float amount55 = (0.75F + 0.3F * MathHelper.sin(amount48 * 5.3F + index9 * 1.7F) + 0.15F * MathHelper.sin(amount48 * 11.0F + index9)) * amount49;
               EffectRenderLayers.b(
                  entry5,
                  buffer,
                  amount50 + MathHelper.cos(amount53) * amount54,
                  amount51,
                  amount52 + MathHelper.sin(amount53) * amount54,
                  0.21999998F * amount49,
                  amount55,
                  EffectRenderLayers.c(16751162, 0.95F),
                  20,
                  (amount48 * 0.31000003F + index9 * 0.17000002F) % 1.0F,
                  0.5F,
                  0.0F,
                  0.0F
               );
            }

            for (int index10 = 0; index10 < 6; index10++) {
               float amount56 = 6.283186F * index10 / 6.0F - amount48 * 0.4F;
               float amount57 = 0.32000002F * amount49;
               EffectRenderLayers.b(
                  entry5,
                  buffer,
                  amount50 + MathHelper.cos(amount56) * amount57,
                  amount51,
                  amount52 + MathHelper.sin(amount56) * amount57,
                  0.2F * amount49,
                  (1.25F + 0.25F * MathHelper.sin(amount48 * 4.0F + index10)) * amount49,
                  EffectRenderLayers.c(value10, 0.75F),
                  20,
                  (amount48 * 0.26999998F + index10 * 0.31000003F) % 1.0F,
                  0.5F,
                  0.0F,
                  0.0F
               );
            }
            break;
         case ELECTRIC:
            VertexConsumer buffer2 = worldRenderContext.consumers().getBuffer(EffectRenderLayers.a);
            long time = System.nanoTime() / 70000000L;
            Random random = new Random(time * 31L + player3.getId());

            for (int index11 = 0; index11 < 4; index11++) {
               float amount58 = random.nextFloat() * 6.283186F;
               float amount59 = amount58 + (0.8F + random.nextFloat() * 1.6F) * (random.nextBoolean() ? 1 : -1);
               float amount60 = random.nextFloat() * height * 1.05F;
               float amount61 = MathHelper.clamp(amount60 + (random.nextFloat() - 0.5F) * 1.2F, 0.05F, height * 1.05F);
               float amount62 = 0.55F * amount49;
               byte value12 = 9;
               float[][] values17 = new float[value12 + 1][];

               for (int index12 = 0; index12 <= value12; index12++) {
                  float amount63 = (float)index12 / value12;
                  float amount64 = MathHelper.lerp(amount63, amount58, amount59);
                  float amount65 = index12 != 0 && index12 != value12 ? 0.12999998F * amount49 : 0.0F;
                  float amount66 = amount62 + (random.nextFloat() - 0.5F) * amount65 * 2.0F;
                  values17[index12] = new float[]{
                     amount50 + MathHelper.cos(amount64) * amount66,
                     amount51 + MathHelper.lerp(amount63, amount60, amount61) + (random.nextFloat() - 0.5F) * amount65 * 2.0F,
                     amount52 + MathHelper.sin(amount64) * amount66
                  };
               }

               float amount67 = 0.6F + 0.4F * random.nextFloat();

               for (int index13 = 0; index13 < 2; index13++) {
                  float amount68 = index13 == 0 ? 0.089999996F : 0.025000002F;
                  int value13 = index13 == 0 ? value10 : 16777215;

                  for (int index14 = 0; index14 < value12; index14++) {
                     a(entry5, buffer2, values17[index14], values17[index14 + 1], amount68, value13, amount67 * (index13 == 0 ? 0.5F : 1.0F), amount48);
                  }
               }
            }
            break;
         case BLADES:
            EffectTransforms effectTransforms = new EffectTransforms(entry5, vec3d);

            for (int index15 = 0; index15 < 4; index15++) {
               float amount69 = amount48 * 1.1F + index15 * 1.5707963F;
               float amount70 = 1.05F * amount49;
               double amount71 = lerpedPos.x + MathHelper.cos(amount69) * amount70;
               double amount72 = lerpedPos.z + MathHelper.sin(amount69) * amount70;
               double amount73 = lerpedPos.y + height * 0.5 + 0.12 * MathHelper.sin(amount48 * 2.2F + index15 * 1.6F);
               float amount74 = -amount69 * 57.295773F + 90.0F;
               MatrixStack matrices2 = effectTransforms.a(amount71, amount73 + 0.75 * amount49, amount72, amount74, 0.0F, 192.0F, 0.9F * amount49);
               effectTransforms.a("sword/longsword", matrices2, value10);
            }

            effectTransforms.a(worldRenderContext.consumers());
            break;
         case CRYSTALS:
            EffectTransforms effectTransforms2 = new EffectTransforms(entry5, vec3d);

            for (int index16 = 0; index16 < 5; index16++) {
               float amount75 = amount48 * (0.5F + 0.12999998F * index16) + index16 * 1.2570001F;
               float amount76 = (0.75F + 0.12F * (index16 % 3)) * amount49;
               double amount77 = lerpedPos.x + MathHelper.cos(amount75) * amount76;
               double amount78 = lerpedPos.z + MathHelper.sin(amount75) * amount76;
               double amount79 = lerpedPos.y
                  + 0.30000000000000004
                  + index16 * 0.31999999999999995 * height / 1.8000000000000003
                  + 0.10000000000000002 * MathHelper.sin(amount48 * 1.7F + index16);
               effectTransforms2.a(
                  "fx/crystals",
                  effectTransforms2.a(amount77, amount79, amount78, amount48 * 40.0F + index16 * 70.0F, 25.0F * MathHelper.sin(amount48 * 0.9F + index16), 15.0F, 0.27999997F * amount49),
                  value10
               );
            }

            effectTransforms2.a(worldRenderContext.consumers());
            break;
         case SEAL:
            VertexConsumer buffer3 = worldRenderContext.consumers().getBuffer(EffectRenderLayers.a);
            EffectRenderLayers.a(
               entry5,
               buffer3,
               amount50,
               amount51 + 0.040000003F,
               amount52,
               1.1500001F * amount49,
               amount48 * 0.6F,
               EffectRenderLayers.c(value10, 0.95F),
               22,
               amount48 * 0.05F % 1.0F,
               1.0F,
               0.0F,
               0.0F
            );
            EffectRenderLayers.a(
               entry5,
               buffer3,
               amount50,
               amount51 + height + 0.35F,
               amount52,
               0.5F * amount49,
               -amount48 * 0.9F,
               EffectRenderLayers.c(value10, 0.8F),
               22,
               (amount48 * 0.06999999F + 0.5F) % 1.0F,
               1.0F,
               0.0F,
               0.0F
            );

            for (int index17 = 0; index17 < 7; index17++) {
               float amount80 = -amount48 * 0.8F + 6.283186F * index17 / 7.0F;
               float amount81 = 0.75F * amount49;
               EffectRenderLayers.a(
                  entry5,
                  buffer3,
                  amount50 + MathHelper.cos(amount80) * amount81,
                  amount51 + height * 0.55F + 0.08F * MathHelper.sin(amount48 * 2.0F + index17),
                  amount52 + MathHelper.sin(amount80) * amount81,
                  vector3f7,
                  vector3f8,
                  0.12999998F * amount49,
                  EffectRenderLayers.c(value10, 0.9F),
                  30,
                  (index17 * 0.07309999F + 0.10999999F) % 1.0F,
                  0.0F,
                  0.0F,
                  0.0F
               );
            }
            break;
         case SHADOW:
            VertexConsumer buffer4 = worldRenderContext.consumers().getBuffer(EffectRenderLayers.c);
            EffectRenderLayers.a(
               entry5,
               buffer4,
               amount50,
               amount51 + 0.03F,
               amount52,
               0.95F * amount49,
               amount48 * 1.2F,
               EffectRenderLayers.c(ThemeColors.a(-16777216, 0xFF000000 | value10, 0.5F) & 16777215, 1.0F),
               24,
               amount48 * 0.08F % 1.0F,
               0.9F,
               0.0F,
               0.0F
            );
            break;
         case PLANETS:
            EffectTransforms effectTransforms3 = new EffectTransforms(entry5, vec3d);
            String[] values18 = new String[]{"fx/planet_ring", "fx/planet_moon", "fx/planet_ocean"};
            float[][] values19 = new float[][]{{1.1500001F, 0.5F, 14.0F, 0.55F}, {0.8F, 1.1F, -22.0F, 0.4F}, {1.4F, 0.75F, 30.0F, 0.45F}};
            float amount82 = (float)(lerpedPos.y + height * 0.5499999999999999);

            for (int index18 = 0; index18 < 3; index18++) {
               float amount83 = values19[index18][0] * amount49;
               float amount84 = values19[index18][1];
               float amount85 = values19[index18][2] * 0.017453294F;
               float amount86 = values19[index18][3] * amount49;
               float amount87 = amount48 * amount84 + index18 * 2.1F;
               double amount88 = lerpedPos.x + MathHelper.cos(amount87) * amount83;
               double amount89 = amount82 - MathHelper.sin(amount87) * amount83 * MathHelper.sin(amount85);
               double amount90 = lerpedPos.z + MathHelper.sin(amount87) * amount83 * MathHelper.cos(amount85);
               effectTransforms3.a(values18[index18], effectTransforms3.a(amount88, amount89, amount90, amount48 * 30.0F, 0.0F, 0.0F, amount86), value10);
            }

            effectTransforms3.a(worldRenderContext.consumers());
            VertexConsumer buffer5 = worldRenderContext.consumers().getBuffer(EffectRenderLayers.a);

            for (int index19 = 0; index19 < 3; index19++) {
               float amount91 = values19[index19][0] * amount49;
               float amount92 = values19[index19][2];
               Matrix4f matrix4f3 = new Matrix4f().translate(amount50, (float)(amount82 - vec3d.y), amount52).rotateX(amount92 * 0.017453294F);
               a(entry5, buffer5, matrix4f3, amount91, value10, amount48 * 0.2F + index19 * 0.3F, amount48 * values19[index19][1] + index19 * 2.1F, 1.0F, 0.35F);
            }
      }
   }

   private static boolean a(MinecraftClient client3, ClientPlayerEntity player4) {
      return player4 != null && !client3.options.getPerspective().isFirstPerson() && !player4.isInvisible() && !player4.isSpectator();
   }

   private void l(WorldRenderContext worldRenderContext2) {
      MinecraftClient instance2 = MinecraftClient.getInstance();
      ClientPlayerEntity player5 = instance2.player;
      AuraFeature.Mode mode3 = (AuraFeature.Mode)this.as.a();
      if (mode3 != AuraFeature.Mode.WISPS && a(instance2, player5)) {
         RenderBudget.a(RenderBudget.b("player.aura"), ProfilingStage.WORLD);

         try {
            if (mode3.ordinal() >= AuraFeature.Mode.FLAMES.ordinal()) {
               this.a(worldRenderContext2, player5, mode3);
               this.ax++;
               return;
            }

            float tickProgress2 = instance2.getRenderTickCounter().getTickProgress(false);
            Vec3d lerpedPos2 = player5.getLerpedPos(tickProgress2);
            Vec3d vec3d2 = worldRenderContext2.worldState().cameraRenderState.pos;
            float amount93 = (float)(System.nanoTime() % 600000000000L / 1.0E9);
            float amount94 = (Float)this.ao.a();
            int value14 = this.c.f();
            VertexConsumer buffer6 = worldRenderContext2.consumers().getBuffer(EffectRenderLayers.a);
            Entry entry6 = worldRenderContext2.matrices().peek();
            Quaternionf orientation3 = worldRenderContext2.worldState().cameraRenderState.orientation;
            Vector3f vector3f9 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation3);
            Vector3f vector3f10 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation3);
            if (mode3 != AuraFeature.Mode.SPIRAL) {
               float[][] values20 = new float[][]{{62.0F, 0.0F, 1.0F, 0.62F}, {-58.0F, 120.0F, -0.79999995F, 0.56000006F}, {14.0F, 240.0F, 0.6F, 0.67999995F}};

               for (int index20 = 0; index20 < values20.length; index20++) {
                  float amount95 = values20[index20][0];
                  float amount96 = values20[index20][1] + amount93 * 25.0F * values20[index20][2];
                  float amount97 = values20[index20][2];
                  float amount98 = values20[index20][3] * amount94;
                  Matrix4f matrix4f4 = new Matrix4f()
                     .translate((float)(lerpedPos2.x - vec3d2.x), (float)(lerpedPos2.y - vec3d2.y + player5.getHeight() * 0.5499999999999999), (float)(lerpedPos2.z - vec3d2.z))
                     .rotateY(amount96 * 0.017453294F)
                     .rotateX(amount95 * 0.017453294F);
                  float amount99 = amount93 * 2.2F * amount97 + index20 * 2.1F;
                  a(entry6, buffer6, matrix4f4, amount98, value14, amount93 * 0.2F + index20 * 0.33000004F, amount99, Math.signum(amount97));
                  Vector4f vector4f3 = matrix4f4.transform(new Vector4f(MathHelper.cos(amount99) * amount98, 0.0F, MathHelper.sin(amount99) * amount98, 1.0F));
                  int value15 = ThemeColors.a(0xFF000000 | value14, -1, 0.55F) & 16777215;
                  EffectRenderLayers.a(entry6, buffer6, vector4f3.x, vector4f3.y, vector4f3.z, vector3f9, vector3f10, 0.25999996F * amount94, EffectRenderLayers.c(value14, 0.32000002F), 0, amount93, 0.0F, 0.0F, 0.0F);
                  EffectRenderLayers.a(entry6, buffer6, vector4f3.x, vector4f3.y, vector4f3.z, vector3f9, vector3f10, 0.089999996F * amount94, EffectRenderLayers.c(value15, 0.95F), 0, amount93, 0.0F, 0.0F, 0.0F);
               }

               this.ax++;
               return;
            }

            a(entry6, buffer6, (float)(lerpedPos2.x - vec3d2.x), (float)(lerpedPos2.y - vec3d2.y), (float)(lerpedPos2.z - vec3d2.z), player5.getHeight(), amount94, value14, amount93, vector3f9, vector3f10);
            this.ax++;
         } finally {
            RenderBudget.ht();
         }
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      subscriptions.a(ClientTickChannel.a, client4 -> {
         RenderBudget.a(RenderBudget.b("player.aura"), ProfilingStage.TICK);

         try {
            this.am(client4);
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("player.aura", exception);
         } finally {
            RenderBudget.ht();
         }
      });
      if (!l) {
         l = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext3 -> {
            if (ClientRuntime.a_method249().b("player.aura") instanceof AuraFeature auraFeature && ClientRuntime.a_method249().c("player.aura")) {
               auraFeature.l(worldRenderContext3);
            }
         });
      }
   }

   public enum Mode {
      ORBITS,
      WISPS,
      SPIRAL,
      FLAMES,
      ELECTRIC,
      BLADES,
      CRYSTALS,
      SEAL,
      SHADOW,
      PLANETS;
   }
}
