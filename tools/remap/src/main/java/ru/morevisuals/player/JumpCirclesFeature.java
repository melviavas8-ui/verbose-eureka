package ru.morevisuals.player;

import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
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

public final class JumpCirclesFeature extends Feature {
   private SettingTypes.ColorChoiceSetting i;
   private static final float lu = 0.7F;
   private static boolean er;
   private SettingTypes.EnumSetting c;
   public static final String m = "player.jump_circles";
   private final Random b_recovered1;
   public int ow;
   private SettingTypes.BooleanSetting am;
   private SettingTypes.BooleanSetting au;
   private final List<JumpCirclesFeature.Entry> b_recovered2 = new ArrayList();
   private boolean ds;
   private double j;

   private void a(WorldRenderContext worldRenderContext, JumpCirclesFeature.Mode mode, float amount, long time, Vec3d vec3d, int value) {
      net.minecraft.client.util.math.MatrixStack.Entry entry = worldRenderContext.matrices().peek();
      if (mode != JumpCirclesFeature.Mode.FLOWERS && mode != JumpCirclesFeature.Mode.CRYSTALS) {
         boolean enabled = mode == JumpCirclesFeature.Mode.PORTAL;
         VertexConsumer buffer = worldRenderContext.consumers().getBuffer(enabled ? EffectRenderLayers.c : EffectRenderLayers.a);

         for (JumpCirclesFeature.Entry entry2 : this.b_recovered2) {
            float amount2 = (float)(time - entry2.b()) / 1.0E9F / amount;
            if (!(amount2 >= 1.0F)) {
               float amount3 = (float)(entry2.c().x - vec3d.x);
               float amount4 = (float)(entry2.c().y - vec3d.y) + 0.03F;
               float amount5 = (float)(entry2.c().z - vec3d.z);
               float amount6 = entry2.bi();
               switch (mode) {
                  case SHOCKWAVE:
                     EffectRenderLayers.a(entry, buffer, amount3, amount4, amount5, 2.4F * amount6, 0.0F, EffectRenderLayers.c(value, 1.0F), 25, entry2.m(), amount2, 0.0F, 0.0F);
                     continue;
                  case RUNES:
                     float amount7 = 1.0F - h(0.7F, 1.0F, amount2);
                     EffectRenderLayers.a(
                        entry,
                        buffer,
                        amount3,
                        amount4,
                        amount5,
                        1.3500001F * amount6,
                        entry2.m() * 6.283186F,
                        EffectRenderLayers.c(value, amount7),
                        22,
                        entry2.m() + amount2 * 0.35F,
                        h(0.0F, 0.4F, amount2),
                        0.0F,
                        0.0F
                     );
                     continue;
                  case HEX:
                     EffectRenderLayers.a(
                        entry,
                        buffer,
                        amount3,
                        amount4,
                        amount5,
                        2.1F * amount6,
                        entry2.m(),
                        EffectRenderLayers.c(value, 1.0F - h(0.75F, 1.0F, amount2)),
                        23,
                        entry2.m(),
                        amount2,
                        0.0F,
                        0.0F
                     );
                     continue;
                  case PORTAL:
                     float amount8 = h(0.0F, 0.25F, amount2) * (1.0F - h(0.7F, 1.0F, amount2));
                     EffectRenderLayers.a(
                        entry, buffer, amount3, amount4, amount5, 1.25F * amount6, amount2 * 3.0F, EffectRenderLayers.c(value, 1.0F), 24, entry2.m() + amount2 * 0.6F, amount8, 0.0F, 0.0F
                     );
                  case FLOWERS:
                  case CRYSTALS:
                  default:
                     continue;
                  case FIRE:
               }

               byte value2 = 18;
               float amount9 = (0.35F + 1.1500001F * (1.0F - (1.0F - amount2) * (1.0F - amount2))) * amount6;
               float amount10 = 1.0F - h(0.55F, 1.0F, amount2);

               for (int index = 0; index < value2; index++) {
                  float amount11 = 6.283186F * index / value2 + entry2.m() * 6.283186F;
                  float amount12 = (0.55F + 0.25F * MathHelper.sin(index * 2.3F + amount2 * 9.0F)) * amount6 * amount10;
                  EffectRenderLayers.b(
                     entry,
                     buffer,
                     amount3 + MathHelper.cos(amount11) * amount9,
                     amount4 - 0.02F,
                     amount5 + MathHelper.sin(amount11) * amount9,
                     0.2F * amount6,
                     amount12,
                     EffectRenderLayers.c(16751162, 1.0F),
                     20,
                     entry2.m() + index * 0.12999998F + amount2 * 0.4F,
                     Math.min(0.98999995F, amount2),
                     0.0F,
                     0.0F
                  );
               }
            }
         }

         if (enabled) {
            VertexConsumer buffer2 = worldRenderContext.consumers().getBuffer(EffectRenderLayers.a);
            Quaternionf orientation2 = worldRenderContext.worldState().cameraRenderState.orientation;
            Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation2);
            Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation2);

            for (JumpCirclesFeature.Entry entry3 : this.b_recovered2) {
               float amount13 = (float)(time - entry3.b()) / 1.0E9F / amount;
               if (!(amount13 >= 1.0F)) {
                  float amount14 = h(0.0F, 0.25F, amount13) * (1.0F - h(0.7F, 1.0F, amount13));

                  for (int index2 = 0; index2 < 16; index2++) {
                     float amount15 = (amount13 * 1.7F + index2 * 0.16100001F) % 1.0F;
                     float amount16 = (1.0F - amount15) * 1.3F * entry3.bi();
                     float amount17 = index2 * 2.4F + amount15 * 6.0F;
                     float amount18 = (float)(entry3.c().x - vec3d.x) + amount16 * MathHelper.cos(amount17);
                     float amount19 = (float)(entry3.c().z - vec3d.z) + amount16 * MathHelper.sin(amount17);
                     float amount20 = (float)(entry3.c().y - vec3d.y) + 0.08F + 0.25F * (1.0F - amount15);
                     EffectRenderLayers.a(
                        entry,
                        buffer2,
                        amount18,
                        amount20,
                        amount19,
                        vector3f,
                        vector3f2,
                        0.05F,
                        EffectRenderLayers.c(index2 % 3 == 0 ? 16777215 : value, amount14 * amount15),
                        0,
                        amount15,
                        0.0F,
                        0.0F,
                        0.0F
                     );
                  }
               }
            }
         }
      } else {
         EffectTransforms effectTransforms = new EffectTransforms(entry, vec3d);

         for (JumpCirclesFeature.Entry entry4 : this.b_recovered2) {
            float amount21 = (float)(time - entry4.b()) / 1.0E9F / amount;
            if (!(amount21 >= 1.0F)) {
               int value3 = mode == JumpCirclesFeature.Mode.FLOWERS ? 9 : 7;

               for (int index3 = 0; index3 < value3; index3++) {
                  float amount22 = 6.283186F * index3 / value3 + entry4.m() * 6.283186F;
                  float amount23 = index3 % 3 * 0.05F;
                  float amount24 = MathHelper.clamp((amount21 - amount23) / (1.0F - amount23), 0.0F, 1.0F);
                  if (mode == JumpCirclesFeature.Mode.FLOWERS) {
                     float amount25 = (float)Math.sin(Math.min(1.0F, amount24 / 0.25F) * 1.5707963F)
                        * (1.0F + 0.18F * (float)Math.sin(Math.min(1.0F, amount24 / 0.35F) * 3.1415925F));
                     float amount26 = 1.0F - h(0.7200001F, 1.0F, amount24);
                     float amount27 = 0.7200001F * entry4.bi() * amount25 * amount26;
                     if (!(amount27 < 0.02F)) {
                        float amount28 = (0.85F + 0.25F * (index3 % 2)) * entry4.bi();
                        effectTransforms.a(
                           "fx/flower",
                           effectTransforms.a(
                              entry4.c().x + MathHelper.cos(amount22) * amount28,
                              entry4.c().y,
                              entry4.c().z + MathHelper.sin(amount22) * amount28,
                              amount22 * 57.295773F + 90.0F,
                              -12.0F * MathHelper.sin(amount22 * 3.0F),
                              0.0F,
                              amount27
                           ),
                           value
                        );
                     }
                  } else {
                     float amount29 = (float)Math.pow(h(0.0F, 0.12F, amount24), 0.5);
                     float amount30 = h(0.62F, 0.7799999F, amount24);
                     float amount31 = 0.62F * entry4.bi() * amount29 * (1.0F - amount30);
                     if (!(amount31 < 0.02F)) {
                        float amount32 = (0.7F + 0.15F * amount29) * entry4.bi();
                        double amount33 = entry4.c().x + MathHelper.cos(amount22) * amount32;
                        double amount34 = entry4.c().z + MathHelper.sin(amount22) * amount32;
                        effectTransforms.a("fx/crystals", effectTransforms.a(amount33, entry4.c().y - 0.05000000000000001, amount34, amount22 * 57.295773F + 90.0F, 0.0F, 0.0F, amount31), value);
                     }
                  }
               }

               if (mode == JumpCirclesFeature.Mode.CRYSTALS && amount21 > 0.62F && !entry4.ap()) {
                  this.a(entry4, value);
               }
            }
         }

         effectTransforms.a(worldRenderContext.consumers());
      }
   }

   private static void a(net.minecraft.client.util.math.MatrixStack.Entry entry5, VertexConsumer vertexConsumer, float amount35, float amount36, float amount37, float amount38, float amount39, float amount40, int value4, float amount41) {
      if (!(amount38 <= 0.0F) && !(amount38 >= 1.0F)) {
         float amount42 = 1.0F - (1.0F - amount38) * (1.0F - amount38) * (1.0F - amount38);
         float amount43 = (1.0F - amount38) * (1.0F - amount38) * amount41;
         float amount44 = (0.21999998F + amount42 * 0.98F) * amount39;
         float amount45 = (0.18F + 0.12F * (1.0F - amount38)) * amount39;
         EffectRenderLayers.a(entry5, vertexConsumer, amount35, amount36, amount37, amount44, amount45, 0.059999995F * (1.0F - amount38), amount40 + amount38 * 0.5F, EffectRenderLayers.c(value4, amount43));
      }
   }

   private void a(JumpCirclesFeature.Entry entry6, int value5) {
      entry6.gc();

      for (int index4 = 0; index4 < 26; index4++) {
         double amount46 = this.b_recovered1.nextDouble() * 3.1415926535897936 * 2.0;
         double amount47 = 0.7999999999999999 * entry6.bi();
         double amount48 = 1.5 + this.b_recovered1.nextDouble() * 2.0;
         double amount49 = entry6.c().x + Math.cos(amount46) * amount47;
         double amount50 = entry6.c().z + Math.sin(amount46) * amount47;
         LightCache.a(
            index4 % 2 == 0 ? 3 : 29,
            amount49,
            entry6.c().y + 0.30000000000000004,
            amount50,
            Math.cos(amount46) * amount48,
            1.5 + this.b_recovered1.nextDouble() * 2.0,
            Math.sin(amount46) * amount48,
            index4 % 2 == 0 ? 0.1F : 0.040000003F,
            0.8F,
            index4 % 2 == 0 ? 16777215 : ThemeColors.a(0xFF000000 | value5, -1, 0.5F) & 16777215,
            9.0F,
            0.5F,
            index4 % 2 == 0 ? 10 : 1
         );
      }
   }

   private void w(MinecraftClient client2) {
      CosmeticRenderer.iq();
      ClientPlayerEntity player2 = client2.player;
      if (player2 != null) {
         boolean enabled2 = player2.isOnGround();
         if (!enabled2) {
            this.j = Math.max(this.j, player2.getY());
         }

         if (this.ds && !enabled2 && player2.getVelocity().y > 0.2 && (Boolean)this.am.a()) {
            this.a(player2.getEntityPos(), 1.0F);
         }

         float amount51 = (float)(this.j - player2.getY());
         if (!this.ds && enabled2 && (Boolean)this.au.a() && amount51 >= 2.0F) {
            this.a(player2.getEntityPos(), amount51 >= 4.0F ? 1.6F : 1.2F);
         }

         if (enabled2) {
            this.j = player2.getY();
         }

         this.ds = enabled2;
      }
   }

   private static float a(JumpCirclesFeature.Mode mode2) {
      return switch (mode2) {
         case LOTUS -> 0.95F;
         case RIPPLE, SPLASH -> 0.7F;
         case SHOCKWAVE -> 0.75F;
         case RUNES -> 1.5F;
         case HEX -> 1.1F;
         case PORTAL -> 1.3F;
         case FLOWERS -> 1.8F;
         case CRYSTALS -> 1.4F;
         case FIRE -> 1.0F;
      };
   }

   private void v(WorldRenderContext worldRenderContext2) {
      if (!this.b_recovered2.isEmpty()) {
         RenderBudget.a(RenderBudget.b("player.jump_circles"), ProfilingStage.WORLD);

         try {
            long timestamp = System.nanoTime();
            JumpCirclesFeature.Mode mode3 = (JumpCirclesFeature.Mode)this.c.a();
            float amount52 = a(mode3);
            this.b_recovered2.removeIf(entry7 -> (float)(timestamp - entry7.b()) / 1.0E9F > amount52 + 0.2F);
            Vec3d vec3d2 = worldRenderContext2.worldState().cameraRenderState.pos;
            int value6 = this.i.f();
            if (mode3.ordinal() >= JumpCirclesFeature.Mode.SHOCKWAVE.ordinal()) {
               this.a(worldRenderContext2, mode3, amount52, timestamp, vec3d2, value6);
               return;
            }

            if (mode3 != JumpCirclesFeature.Mode.LOTUS) {
               net.minecraft.client.util.math.MatrixStack.Entry entry8 = worldRenderContext2.matrices().peek();
               VertexConsumer buffer3 = worldRenderContext2.consumers().getBuffer(EffectRenderLayers.c);

               for (JumpCirclesFeature.Entry entry9 : this.b_recovered2) {
                  float amount53 = (float)(timestamp - entry9.b()) / 1.0E9F;
                  float amount54 = (float)(entry9.c().x - vec3d2.x);
                  float amount55 = (float)(entry9.c().y - vec3d2.y) + 0.025000002F;
                  float amount56 = (float)(entry9.c().z - vec3d2.z);
                  a(entry8, buffer3, amount54, amount55, amount56, amount53 / 0.7F, entry9.bi(), entry9.m(), value6, 1.0F);
                  if (this.c.a() == JumpCirclesFeature.Mode.RIPPLE) {
                     a(entry8, buffer3, amount54, amount55 + 0.002F, amount56, (amount53 - 0.14F) / 0.7F, entry9.bi() * 0.7200001F, entry9.m() + 0.36999997F, value6, 0.55F);
                  }
               }

               return;
            }

            VertexConsumer buffer4 = worldRenderContext2.consumers().getBuffer(EffectRenderLayers.a);

            for (JumpCirclesFeature.Entry entry10 : this.b_recovered2) {
               a(worldRenderContext2.matrices(), buffer4, entry10, (float)(timestamp - entry10.b()) / 1.0E9F, vec3d2, value6);
            }
         } finally {
            RenderBudget.ht();
         }
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.b_recovered2.clear();
      this.ds = true;
      subscriptions.a(ClientTickChannel.a, client3 -> {
         RenderBudget.a(RenderBudget.b("player.jump_circles"), ProfilingStage.TICK);

         try {
            this.w(client3);
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("player.jump_circles", exception);
         } finally {
            RenderBudget.ht();
         }
      });
      if (!er) {
         er = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext3 -> {
            if (ClientRuntime.a_method249().b("player.jump_circles") instanceof JumpCirclesFeature jumpCirclesFeature && ClientRuntime.a_method249().c("player.jump_circles")) {
               jumpCirclesFeature.v(worldRenderContext3);
            }
         });
      }
   }

   private static float h(float amount57, float amount58, float amount59) {
      float amount60 = Math.max(0.0F, Math.min(1.0F, (amount59 - amount57) / (amount58 - amount57)));
      return amount60 * amount60 * (3.0F - 2.0F * amount60);
   }

   public JumpCirclesFeature() {
      super(
         FeatureDescriptor.b("player.jump_circles")
            .a(FeatureCategory.PLAYER)
            .a("ring")
            .a(0, 0)
            .c(
               "jump circles",
               "jumpcircles",
               "круги",
               "круги прыжка",
               "кольца",
               "рябь",
               "ударная волна",
               "руны",
               "соты",
               "портал",
               "цветы",
               "кристаллы",
               "огненное кольцо"
            )
            .a()
      );
      this.b_recovered1 = new Random();
      this.ds = true;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.c = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", JumpCirclesFeature.Mode.class, JumpCirclesFeature.Mode.LOTUS));
      this.i = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.am = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".jump", true));
      this.au = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".land", true));
   }

   public void a(Vec3d vec3d3, float amount61) {
      this.b_recovered2.add(new JumpCirclesFeature.Entry(vec3d3, System.nanoTime(), amount61, this.b_recovered1.nextFloat()));
      JumpCirclesFeature.Mode mode4 = (JumpCirclesFeature.Mode)this.c.a();
      int value7 = this.i.f();
      switch (mode4) {
         case SHOCKWAVE:
            for (int index5 = 0; index5 < 12; index5++) {
               double amount62 = 6.283185307179585 * index5 / 12.0 + this.b_recovered1.nextFloat() * 0.4000000000000001;
               double amount63 = (2.5 + this.b_recovered1.nextFloat() * 1.5) * amount61;
               LightCache.a(
                  21,
                  vec3d3.x + Math.cos(amount62) * 0.4000000000000001,
                  vec3d3.y + 0.10000000000000002,
                  vec3d3.z + Math.sin(amount62) * 0.4000000000000001,
                  Math.cos(amount62) * amount63,
                  0.30000000000000004 + this.b_recovered1.nextFloat() * 0.30000000000000004,
                  Math.sin(amount62) * amount63,
                  (0.21999998F + this.b_recovered1.nextFloat() * 0.15F) * amount61,
                  0.8F,
                  14209732,
                  0.0F,
                  0.15F,
                  16
               );
            }
            break;
         case RUNES:
            for (int index6 = 0; index6 < 6; index6++) {
               double amount64 = 6.283185307179585 * index6 / 6.0 + this.b_recovered1.nextFloat() * 0.30000000000000004;
               LightCache.a(
                  0,
                  vec3d3.x + Math.cos(amount64) * 1.0 * amount61,
                  vec3d3.y + 0.10000000000000002,
                  vec3d3.z + Math.sin(amount64) * 1.0 * amount61,
                  0.0,
                  0.7999999999999999 + this.b_recovered1.nextFloat() * 0.4000000000000001,
                  0.0,
                  0.06999999F,
                  1.2F,
                  value7,
                  0.0F,
                  0.8F,
                  18
               );
            }
         case HEX:
         case PORTAL:
         case CRYSTALS:
         default:
            break;
         case FLOWERS:
            for (int index7 = 0; index7 < 10; index7++) {
               double amount65 = this.b_recovered1.nextDouble() * 3.1415926535897936 * 2.0;
               LightCache.a(
                  12,
                  vec3d3.x + Math.cos(amount65) * 0.6000000000000001 * amount61,
                  vec3d3.y + 0.30000000000000004,
                  vec3d3.z + Math.sin(amount65) * 0.6000000000000001 * amount61,
                  Math.cos(amount65) * 0.6000000000000001,
                  0.8999999999999999 + this.b_recovered1.nextFloat() * 0.5,
                  Math.sin(amount65) * 0.6000000000000001,
                  0.06999999F + this.b_recovered1.nextFloat() * 0.040000003F,
                  1.6F,
                  value7,
                  0.6F,
                  0.6F,
                  20
               );
            }
            break;
         case FIRE:
            for (int index8 = 0; index8 < 16; index8++) {
               double amount66 = this.b_recovered1.nextDouble() * 3.1415926535897936 * 2.0;
               double amount67 = 1.0 + this.b_recovered1.nextFloat() * 1.5;
               LightCache.a(
                  15,
                  vec3d3.x,
                  vec3d3.y + 0.10000000000000002,
                  vec3d3.z,
                  Math.cos(amount66) * amount67,
                  1.2000000000000002 + this.b_recovered1.nextFloat() * 1.2000000000000002,
                  Math.sin(amount66) * amount67,
                  0.059999995F,
                  0.9F,
                  this.b_recovered1.nextInt(3) == 0 ? 16765562 : 16742954,
                  2.0F,
                  0.6F,
                  2
               );
            }
      }

      if (mode4 == JumpCirclesFeature.Mode.SPLASH) {
         int value8 = this.i.f();

         for (int index9 = 0; index9 < 9; index9++) {
            double amount68 = 6.283185307179585 * index9 / 9.0 + this.b_recovered1.nextFloat() * 0.5;
            double amount69 = (1.6000000000000003 + this.b_recovered1.nextFloat() * 1.4000000000000001) * amount61;
            LightCache.a(
               4,
               vec3d3.x + Math.cos(amount68) * 0.30000000000000004,
               vec3d3.y + 0.05000000000000001,
               vec3d3.z + Math.sin(amount68) * 0.30000000000000004,
               Math.cos(amount68) * amount69,
               2.1999999999999997 + this.b_recovered1.nextFloat() * 1.6000000000000003,
               Math.sin(amount68) * amount69,
               0.044999998F + this.b_recovered1.nextFloat() * 0.03F,
               0.9F,
               value8,
               13.0F,
               0.5F,
               1
            );
         }
      }

      this.ow++;
   }

   private static void a(MatrixStack matrices2, VertexConsumer vertexConsumer2, JumpCirclesFeature.Entry entry11, float amount70, Vec3d vec3d4, int value9) {
      float amount71 = 0.95F;
      if (!(amount70 >= amount71)) {
         float amount72 = amount70 / amount71;
         float amount73 = 1.0F - (float)Math.pow(1.0F - Math.min(1.0F, amount70 / 0.42F), 3.0);
         float amount74 = amount72 < 0.45F ? 1.0F : 1.0F - (amount72 - 0.45F) / 0.55F;
         amount74 *= amount74;
         float amount75 = entry11.bi();

         for (int index10 = 0; index10 < 2; index10++) {
            byte value10 = 8;
            float amount76 = (index10 == 0 ? 0.62F : 0.38000003F) * amount75 * (0.55F + 0.45F * amount73);
            float amount77 = (index10 == 0 ? 0.10999999F : 0.089999996F) * amount75;
            float amount78 = MathHelper.lerp(amount73, 78.0F, index10 == 0 ? 10.0F : 24.0F);
            float amount79 = (index10 == 0 ? 1.0F : -1.0F) * (18.0F * amount73 + 12.0F * amount72) + (index10 == 0 ? 0.0F : 22.5F) + entry11.m() * 360.0F;
            int value11 = index10 == 0 ? value9 : ThemeColors.a(0xFF000000 | value9, -1, 0.45F) & 16777215;

            for (int index11 = 0; index11 < value10; index11++) {
               matrices2.push();
               matrices2.translate(entry11.c().x - vec3d4.x, entry11.c().y - vec3d4.y + 0.029999999999999995 + 0.04000000000000001 * index10, entry11.c().z - vec3d4.z);
               matrices2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(amount79 + index11 * 360.0F / value10));
               matrices2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F - amount78));
               EffectRenderLayers.a(matrices2.peek(), vertexConsumer2, amount77, amount76, EffectRenderLayers.c(value11, amount74 * (index10 == 0 ? 0.95F : 0.8F)), 11, amount72 * 0.9F + index11 * 0.05F);
               matrices2.pop();
            }
         }
      }
   }

   private static final class Entry {
      private final long az;
      private final float ov;
      private boolean a;
      private final Vec3d b;
      private final float pi;

      Vec3d c() {
         return this.b;
      }

      boolean ap() {
         return this.a;
      }

      long b() {
         return this.az;
      }

      void gc() {
         this.a = true;
      }

      float bi() {
         return this.ov;
      }

      Entry(Vec3d vec3d5, long time2, float amount80, float amount81) {
         this.b = vec3d5;
         this.az = time2;
         this.ov = amount80;
         this.pi = amount81;
      }

      float m() {
         return this.pi;
      }
   }

   public enum Mode {
      LOTUS,
      RIPPLE,
      SPLASH,
      SHOCKWAVE,
      RUNES,
      HEX,
      PORTAL,
      FLOWERS,
      CRYSTALS,
      FIRE;
   }
}
