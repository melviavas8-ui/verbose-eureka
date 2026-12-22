package ru.morevisuals.player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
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
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public final class TrailFeature extends Feature {
   private static final int aw = 4;
   private SettingTypes.FloatSetting ba;
   private final List<TrailFeature.Data2> ak;
   private SettingTypes.ColorChoiceSetting m;
   private Vec3d c_recovered1;
   private SettingTypes.EnumSetting al;
   private final Random c_recovered2;
   public int ew;
   public static final String ab = "player.trail";
   private SettingTypes.FloatSetting bd;
   private final Deque b = new ArrayDeque();
   private static boolean gm;

   @Override
   protected void a(ConfigManager configManager) {
      this.al = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", TrailFeature.Mode.class, TrailFeature.Mode.RIBBON));
      this.m = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.bd = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".length", 0.4F, 2.0F, 1.0F, 0.1F).a(result -> String.format(Locale.ROOT, "%.1f с", result).replace('.', ','))
      );
      this.ba = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".width", 0.5F, 1.6F, 1.0F, 0.05F).a(result2 -> Math.round(result2 * 100.0F) + " %")
      );

   }

   private static float i(float amount, float amount2, float amount3) {
      float amount4 = Math.max(0.0F, Math.min(1.0F, (amount3 - amount) / (amount2 - amount)));
      return amount4 * amount4 * (3.0F - 2.0F * amount4);
   }

   private static Vec3d a(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, float amount5) {
      float amount6 = amount5 * amount5;
      float amount7 = amount6 * amount5;
      return new Vec3d(
         0.5
            * (
               2.0 * vec3d2.x
                  + (-vec3d.x + vec3d3.x) * amount5
                  + (2.0 * vec3d.x - 5.0 * vec3d2.x + 4.0 * vec3d3.x - vec3d4.x) * amount6
                  + (-vec3d.x + 3.0 * vec3d2.x - 3.0 * vec3d3.x + vec3d4.x) * amount7
            ),
         0.5
            * (
               2.0 * vec3d2.y
                  + (-vec3d.y + vec3d3.y) * amount5
                  + (2.0 * vec3d.y - 5.0 * vec3d2.y + 4.0 * vec3d3.y - vec3d4.y) * amount6
                  + (-vec3d.y + 3.0 * vec3d2.y - 3.0 * vec3d3.y + vec3d4.y) * amount7
            ),
         0.5
            * (
               2.0 * vec3d2.z
                  + (-vec3d.z + vec3d3.z) * amount5
                  + (2.0 * vec3d.z - 5.0 * vec3d2.z + 4.0 * vec3d3.z - vec3d4.z) * amount6
                  + (-vec3d.z + 3.0 * vec3d2.z - 3.0 * vec3d3.z + vec3d4.z) * amount7
            )
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.b.clear();
      this.ak.clear();
      this.c_recovered1 = null;
      subscriptions.a(ClientTickChannel.a, client2 -> {
         RenderBudget.a(RenderBudget.b("player.trail"), ProfilingStage.TICK);

         try {
            this.be(client2);
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("player.trail", exception);
         } finally {
            RenderBudget.ht();
         }
      });
      if (!gm) {
         gm = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext -> {
            if (ClientRuntime.a_method249().b("player.trail") instanceof TrailFeature trailFeature && ClientRuntime.a_method249().c("player.trail")) {
               trailFeature.d(worldRenderContext);
            }
         });
      }
   }

   private void a(WorldRenderContext worldRenderContext2, TrailFeature.Mode mode, boolean enabled, Vec3d vec3d5) {
      if (!this.ak.isEmpty() && (mode == TrailFeature.Mode.BUTTERFLIES || mode == TrailFeature.Mode.CRYSTALS)) {
         long timestamp = System.nanoTime();
         Vec3d vec3d6 = worldRenderContext2.worldState().cameraRenderState.pos;
         EffectTransforms effectTransforms = new EffectTransforms(worldRenderContext2.matrices().peek(), vec3d6);
         int value = this.m.f();

         for (TrailFeature.Data2 data2 : this.ak) {
            float amount8 = data2.a(timestamp);
            if (mode == TrailFeature.Mode.BUTTERFLIES) {
               float amount9 = amount8 * data2.life();
               Vec3d vec3d7 = data2.at()
                  .add(data2.drift().multiply(amount9))
                  .add(
                     0.25 * MathHelper.sin(amount9 * 3.0999997F + data2.seed() * 9.0F),
                     0.12 * MathHelper.sin(amount9 * 7.0F + data2.seed() * 5.0F),
                     0.25 * MathHelper.cos(amount9 * 2.7F + data2.seed() * 7.0F)
                  );
               if (!enabled || !(vec3d7.squaredDistanceTo(vec3d5) < 1.9599999999999997)) {
                  float amount10 = data2.size() * (1.0F - i(0.75F, 1.0F, amount8)) * i(0.0F, 0.08F, amount8);
                  if (!(amount10 < 0.02F)) {
                     Vec3d vec3d8 = data2.drift();
                     float amount11 = EffectTransforms.a(vec3d8.x, vec3d8.z) + 20.0F * MathHelper.sin(amount9 * 2.0F + data2.seed() * 6.0F);
                     MatrixStack matrices2 = effectTransforms.a(vec3d7, amount11, 70.0F, 0.0F, amount10);
                     effectTransforms.a("fx/butterfly", matrices2, value);
                  }
               }
            } else {
               float amount12 = (float)Math.pow(i(0.0F, 0.12F, amount8), 0.6000000000000001) * (1.0F + 0.15F * MathHelper.sin(i(0.0F, 0.2F, amount8) * 3.1415925F));
               float amount13 = i(0.7F, 1.0F, amount8);
               float amount14 = data2.size() * amount12 * (1.0F - 0.4F * amount13);
               if (!(amount14 < 0.02F)) {
                  effectTransforms.a("fx/crystals", effectTransforms.a(data2.at().x, data2.at().y - amount13 * 0.75 * data2.size(), data2.at().z, data2.yaw(), 0.0F, 0.0F, amount14), value);
               }
            }
         }

         effectTransforms.a(worldRenderContext2.consumers());
      }
   }

   private static Vec3d a(List items, int value2) {
      Vec3d vec3d9 = (Vec3d)items.get(Math.max(0, value2 - 1));
      Vec3d vec3d10 = (Vec3d)items.get(Math.min(items.size() - 1, value2 + 1));
      Vec3d vec3d11 = vec3d10.subtract(vec3d9);
      return vec3d11.lengthSquared() < 1.0E-10 ? new Vec3d(1.0, 0.0, 0.0) : vec3d11.normalize();
   }

   private static float a(TrailFeature.Data data, long time, float amount15) {
      return Math.min(1.0F, (float)(time - data.at()) / 1.0E9F / amount15);
   }

   private int a(Entry entry, VertexConsumer vertexConsumer, List items2, List items3, Vec3d vec3d12, Vec3d vec3d13, boolean enabled2, float amount16, int value3, float amount17, int value4) {
      int value5 = items2.size();
      float[] values = new float[value5];
      float[] values2 = new float[value5];
      float[] values3 = new float[value5];
      float[] values4 = new float[value5];
      float[] values5 = new float[value5];
      float amount18 = 0.0F;

      for (int index = value5 - 1; index >= 0; index--) {
         if (index < value5 - 1) {
            amount18 += (float)((Vec3d)items2.get(index)).distanceTo((Vec3d)items2.get(index + 1));
         }

         values5[index] = amount18;
      }

      float amount19 = amount16 * (Float)this.ba.a();

      for (int index2 = 0; index2 < value5; index2++) {
         Vec3d vec3d14 = (Vec3d)items2.get(index2);
         Vec3d vec3d15 = a(items2, index2);
         Vec3d vec3d16 = vec3d12.subtract(vec3d14);
         Vec3d vec3d17 = vec3d15.crossProduct(vec3d16);
         if (vec3d17.lengthSquared() < 1.0E-8) {
            vec3d17 = new Vec3d(0.0, 1.0, 0.0);
         }

         vec3d17 = vec3d17.normalize();
         float amount20 = (Float)items3.get(index2);
         float amount21 = i(0.0F, 0.35F, values5[index2]);
         float amount22 = enabled2 ? i(1.3F, 2.4F, (float)Math.hypot(vec3d14.x - vec3d13.x, vec3d14.z - vec3d13.z)) : 1.0F;
         float amount23 = amount19 * (float)Math.pow(1.0F - amount20, 0.75) * (0.25F + 0.75F * amount21) * 0.5F;
         values[index2] = (float)vec3d17.x * amount23;
         values2[index2] = (float)vec3d17.y * amount23;
         values3[index2] = (float)vec3d17.z * amount23;
         values4[index2] = (float)Math.pow(1.0F - amount20, 1.4000000000000001) * amount21 * amount22;
      }

      int value6 = 0;

      for (int index3 = 0; index3 + 1 < value5; index3++) {
         if (!(values4[index3] < 0.01F) || !(values4[index3 + 1] < 0.01F)) {
            Vec3d vec3d18 = ((Vec3d)items2.get(index3)).subtract(vec3d12);
            Vec3d vec3d19 = ((Vec3d)items2.get(index3 + 1)).subtract(vec3d12);
            EffectRenderLayers.a(
               entry,
               vertexConsumer,
               (float)vec3d18.x,
               (float)vec3d18.y,
               (float)vec3d18.z,
               values[index3],
               values2[index3],
               values3[index3],
               (float)vec3d19.x,
               (float)vec3d19.y,
               (float)vec3d19.z,
               values[index3 + 1],
               values2[index3 + 1],
               values3[index3 + 1],
               (Float)items3.get(index3),
               (Float)items3.get(index3 + 1),
               value3,
               values4[index3],
               values4[index3 + 1],
               amount17,
               value4
            );
            value6++;
         }
      }

      return value6;
   }

   public TrailFeature() {
      super(
         FeatureDescriptor.b("player.trail")
            .a(FeatureCategory.PLAYER)
            .a("wave")
            .a(0, 0)
            .c("trails", "trail", "след", "шлейф", "лента", "неон", "аврора", "пламя", "молния", "космос", "бабочки", "кристаллы", "пузыри")
            .a()
      );
      this.ak = new ArrayList();
      this.c_recovered2 = new Random();
   }

   private void be(MinecraftClient client3) {
      CosmeticRenderer.iq();
      ClientPlayerEntity player2 = client3.player;
      if (player2 != null) {
         long timestamp2 = System.nanoTime();
         long time2 = (long)(((Float)this.bd.a()).floatValue() * 1.0E9);

         while (!this.b.isEmpty() && timestamp2 - ((TrailFeature.Data)this.b.peekFirst()).at() > time2) {
            this.b.pollFirst();
         }

         this.ak.removeIf(data22 -> data22.a(timestamp2) >= 1.0F);
         Vec3d vec3d20 = player2.getEntityPos().add(0.0, player2.getHeight() * 0.5200000000000001, 0.0);
         boolean enabled3 = this.b.isEmpty() || ((TrailFeature.Data)this.b.peekLast()).pos().squaredDistanceTo(vec3d20) > 0.02;
         if (enabled3) {
            this.b.addLast(new TrailFeature.Data(vec3d20, timestamp2));
         }

         if (enabled3 && !player2.isInvisible()) {
            TrailFeature.Mode mode2 = (TrailFeature.Mode)this.al.a();
            int value7 = this.m.f();
            float amount24 = (Float)this.ba.a();
            Vec3d vec3d21 = player2.getEntityPos().subtract(player2.getVelocity().normalize().multiply(0.6000000000000001));
            switch (mode2) {
               case FLAME:
                  for (int index4 = 0; index4 < 3; index4++) {
                     LightCache.a(
                        15,
                        vec3d21.x + (this.c_recovered2.nextDouble() - 0.5) * 0.4000000000000001 * amount24,
                        vec3d20.y + (this.c_recovered2.nextDouble() - 0.5) * 0.30000000000000004,
                        vec3d21.z + (this.c_recovered2.nextDouble() - 0.5) * 0.4000000000000001 * amount24,
                        (this.c_recovered2.nextDouble() - 0.5) * 0.30000000000000004,
                        0.6000000000000001 + this.c_recovered2.nextDouble() * 0.6999999999999998,
                        (this.c_recovered2.nextDouble() - 0.5) * 0.30000000000000004,
                        0.05F + this.c_recovered2.nextFloat() * 0.040000003F,
                        0.8F + this.c_recovered2.nextFloat() * 0.5F,
                        this.c_recovered2.nextInt(3) == 0 ? 16765562 : 16742954,
                        -0.39999998F,
                        0.6F,
                        6
                     );
                  }
                  break;
               case LIGHTNING:
                  if (this.c_recovered2.nextInt(3) == 0) {
                     double amount25 = this.c_recovered2.nextDouble() * 3.1415926535897936 * 2.0;
                     LightCache.a(
                        1,
                        vec3d21.x,
                        vec3d20.y,
                        vec3d21.z,
                        Math.cos(amount25) * 2.5,
                        1.0 + this.c_recovered2.nextDouble() * 2.0,
                        Math.sin(amount25) * 2.5,
                        0.059999995F,
                        0.35F,
                        this.c_recovered2.nextBoolean() ? 16777215 : value7,
                        9.0F,
                        0.5F,
                        1
                     );
                  }
                  break;
               case COSMOS:
                  if (this.c_recovered2.nextInt(2) == 0) {
                     LightCache.a(
                        3,
                        vec3d21.x + (this.c_recovered2.nextDouble() - 0.5) * 0.6000000000000001,
                        vec3d20.y + (this.c_recovered2.nextDouble() - 0.5) * 0.4000000000000001,
                        vec3d21.z + (this.c_recovered2.nextDouble() - 0.5) * 0.6000000000000001,
                        0.0,
                        0.14999999999999997,
                        0.0,
                        0.06999999F + this.c_recovered2.nextFloat() * 0.05F,
                        1.4F,
                        this.c_recovered2.nextInt(3) == 0 ? value7 : 16777215,
                        0.0F,
                        0.8F,
                        18
                     );
                  }
                  break;
               case BUTTERFLIES:
                  if (this.c_recovered2.nextInt(4) == 0) {
                     float amount26 = this.c_recovered2.nextFloat() * 360.0F;
                     double amount27 = Math.toRadians(amount26);
                     this.ak
                        .add(
                           new TrailFeature.Data2(
                              new Vec3d(vec3d21.x, vec3d20.y - 0.2 + this.c_recovered2.nextDouble() * 0.4000000000000001, vec3d21.z),
                              new Vec3d(
                                 Math.sin(amount27) * 0.8999999999999999,
                                 0.6999999999999998 + this.c_recovered2.nextDouble() * 0.5,
                                 Math.cos(amount27) * 0.8999999999999999
                              ),
                              timestamp2,
                              1.6F + this.c_recovered2.nextFloat() * 0.8F,
                              amount26,
                              (0.75F + this.c_recovered2.nextFloat() * 0.35F) * amount24,
                              this.c_recovered2.nextFloat()
                           )
                        );
                  }

                  if (this.c_recovered2.nextInt(2) == 0) {
                     LightCache.a(0, vec3d21.x, vec3d20.y, vec3d21.z, 0.0, 0.10000000000000002, 0.0, 0.040000003F, 1.0F, value7, 0.0F, 0.8F, 10);
                  }
                  break;
               case CRYSTALS:
                  Vec3d entityPos = player2.getEntityPos();
                  if (player2.isOnGround() && (this.c_recovered1 == null || this.c_recovered1.squaredDistanceTo(entityPos) > 0.30250000000000005)) {
                     this.c_recovered1 = entityPos;
                     Vec3d vec3d22 = entityPos.subtract(player2.getVelocity().normalize().multiply(0.35000000000000003));
                     this.ak
                        .add(
                           new TrailFeature.Data2(
                              new Vec3d(vec3d22.x, entityPos.y, vec3d22.z),
                              Vec3d.ZERO,
                              timestamp2,
                              1.9F,
                              this.c_recovered2.nextFloat() * 360.0F,
                              (0.42F + this.c_recovered2.nextFloat() * 0.25F) * amount24,
                              this.c_recovered2.nextFloat()
                           )
                        );
                     LightCache.a(3, vec3d22.x, entityPos.y + 0.30000000000000004, vec3d22.z, 0.0, 0.6000000000000001, 0.0, 0.12F, 0.5F, 16777215, 0.0F, 0.5F, 10);
                  }
                  break;
               case BUBBLES:
                  for (int index5 = 0; index5 < 2; index5++) {
                     LightCache.a(
                        19,
                        vec3d21.x + (this.c_recovered2.nextDouble() - 0.5) * 0.5,
                        vec3d20.y + (this.c_recovered2.nextDouble() - 0.5) * 0.5,
                        vec3d21.z + (this.c_recovered2.nextDouble() - 0.5) * 0.5,
                        (this.c_recovered2.nextDouble() - 0.5) * 0.25,
                        0.35000000000000003 + this.c_recovered2.nextDouble() * 0.35000000000000003,
                        (this.c_recovered2.nextDouble() - 0.5) * 0.25,
                        (0.089999996F + this.c_recovered2.nextFloat() * 0.1F) * amount24,
                        1.5F + this.c_recovered2.nextFloat() * 1.0F,
                        value7,
                        -0.050000004F,
                        0.7F,
                        20
                     );
                  }
            }
         }
      }
   }

   private void d(WorldRenderContext worldRenderContext3) {
      MinecraftClient instance = MinecraftClient.getInstance();
      ClientPlayerEntity player3 = instance.player;
      if (player3 != null && !player3.isInvisible()) {
         TrailFeature.Mode mode3 = (TrailFeature.Mode)this.al.a();
         if (mode3 == TrailFeature.Mode.BUTTERFLIES || mode3 == TrailFeature.Mode.CRYSTALS) {
            RenderBudget.a(RenderBudget.b("player.trail"), ProfilingStage.WORLD);

            try {
               this.a(worldRenderContext3, mode3, instance.options.getPerspective().isFirstPerson(), player3.getEyePos());
               if (!this.ak.isEmpty()) {
                  this.ew++;
               }
            } finally {
               RenderBudget.ht();
            }
         } else if (mode3 == TrailFeature.Mode.BUBBLES) {
            if (!this.b.isEmpty()) {
               this.ew++;
            }
         } else if (this.b.size() >= 2) {
            RenderBudget.a(RenderBudget.b("player.trail"), ProfilingStage.WORLD);

            try {
               long timestamp3 = System.nanoTime();
               float amount28 = (Float)this.bd.a();
               float tickProgress = instance.getRenderTickCounter().getTickProgress(false);
               boolean enabled4 = instance.options.getPerspective().isFirstPerson();
               ArrayList items4 = new ArrayList(this.b);
               Vec3d vec3d23 = player3.getLerpedPos(tickProgress).add(0.0, player3.getHeight() * 0.5200000000000001, 0.0);
               items4.add(new TrailFeature.Data(vec3d23, timestamp3));
               int value8 = items4.size();
               ArrayList items5 = new ArrayList(value8 * 4);
               ArrayList items6 = new ArrayList(value8 * 4);

               for (int index6 = 0; index6 + 1 < value8; index6++) {
                  Vec3d vec3d24 = ((TrailFeature.Data)items4.get(Math.max(0, index6 - 1))).pos();
                  Vec3d vec3d25 = ((TrailFeature.Data)items4.get(index6)).pos();
                  Vec3d vec3d26 = ((TrailFeature.Data)items4.get(index6 + 1)).pos();
                  Vec3d vec3d27 = ((TrailFeature.Data)items4.get(Math.min(value8 - 1, index6 + 2))).pos();
                  float amount29 = a((TrailFeature.Data)items4.get(index6), timestamp3, amount28);
                  float amount30 = a((TrailFeature.Data)items4.get(index6 + 1), timestamp3, amount28);

                  for (int index7 = 0; index7 < 4; index7++) {
                     float amount31 = index7 / 4.0F;
                     items5.add(a(vec3d24, vec3d25, vec3d26, vec3d27, amount31));
                     items6.add(amount29 + (amount30 - amount29) * amount31);
                  }
               }

               items5.add(vec3d23);
               items6.add(0.0F);
               Vec3d vec3d28 = worldRenderContext3.worldState().cameraRenderState.pos;
               Entry entry2 = worldRenderContext3.matrices().peek();
               TrailFeature.Mode mode4 = (TrailFeature.Mode)this.al.a();
               float amount32 = (float)(timestamp3 % 4000000000L) / 4.0E9F;
               int value9 = this.m.f();
               int value10;
               if (mode4 != TrailFeature.Mode.SPIRAL) {
                  byte value11 = switch (mode4) {
                     case NEON -> 9;
                     case AURORA -> 10;
                     default -> 6;
                     case FLAME -> 16;
                     case LIGHTNING -> 17;
                     case COSMOS -> 18;
                  };

                  float amount33 = switch (mode4) {
                     case FLAME -> 0.62F;
                     case LIGHTNING -> 0.55F;
                     case COSMOS -> 0.6F;
                     default -> 0.46000004F;
                  };
                  VertexConsumer buffer = worldRenderContext3.consumers().getBuffer(EffectRenderLayers.i(value11) ? EffectRenderLayers.c : EffectRenderLayers.a);
                  value10 = this.a(entry2, buffer, items5, items6, vec3d28, vec3d23, enabled4, amount33, value9, amount32, value11);
               } else {
                  VertexConsumer buffer2 = worldRenderContext3.consumers().getBuffer(EffectRenderLayers.c);
                  value10 = 0;

                  for (int index8 = 0; index8 < 2; index8++) {
                     ArrayList items7 = new ArrayList(items5.size());

                     for (int index9 = 0; index9 < items5.size(); index9++) {
                        Vec3d vec3d29 = a(items5, index9);
                        Vec3d vec3d30 = new Vec3d(-vec3d29.z, 0.0, vec3d29.x);
                        if (vec3d30.lengthSquared() < 1.0E-6) {
                           vec3d30 = new Vec3d(1.0, 0.0, 0.0);
                        }

                        vec3d30 = vec3d30.normalize();
                        float amount34 = (float)(index9 * 0.5499999999999999 - timestamp3 / 1.0E9 * 5.0 + index8 * 3.1415926535897936);
                        float amount35 = 0.2F * (0.4F + 0.6F * (1.0F - (Float)items6.get(index9)));
                        items7.add(((Vec3d)items5.get(index9)).add(vec3d30.multiply(MathHelper.cos(amount34) * amount35)).add(0.0, MathHelper.sin(amount34) * amount35, 0.0));
                     }

                     value10 += this.a(entry2, buffer2, items7, items6, vec3d28, vec3d23, enabled4, 0.12999998F, value9, amount32, 6);
                  }
               }

               if (value10 > 0) {
                  this.ew++;
               }
            } finally {
               RenderBudget.ht();
            }
         }
      }
   }

   private record Data(Vec3d pos, long at) {
   }

   private record Data2(Vec3d at, Vec3d drift, long born, float life, float yaw, float size, float seed) {
      float a(long time3) {
         return (float)(time3 - this.born) / 1.0E9F / this.life;
      }
   }

   public enum Mode {
      RIBBON,
      NEON,
      AURORA,
      SPIRAL,
      FLAME,
      LIGHTNING,
      COSMOS,
      BUTTERFLIES,
      CRYSTALS,
      BUBBLES;
   }
}
