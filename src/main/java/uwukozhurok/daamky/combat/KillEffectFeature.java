package uwukozhurok.daamky.combat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.render.world.EffectRenderLayers;
import uwukozhurok.daamky.render.world.LightCache;
import uwukozhurok.daamky.cosmetics.CosmeticRenderer;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.geometry.EffectColor;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public final class KillEffectFeature extends Feature {
   private static final long e = 2000000000L;
   private final RandomSource c;
   public int wf;
   public static final String ej = "combat.kill_effect";
   private static boolean af;
   private final List<KillEffectFeature.Data> ao;
   private final Map au = new LinkedHashMap();
   private SettingTypes.EnumSetting bh;
   public int wj;
   private SettingTypes.ColorChoiceSetting l;
   private final HitEffects a;
   private SettingTypes.BooleanSetting by;

   @Override
   protected void a(ConfigManager configManager) {
      this.bh = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", KillEffectFeature.Mode.class, KillEffectFeature.Mode.HELICOPTER));
      this.l = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.by = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".sound", true));
   }

   public KillEffectFeature() {
      super(
         FeatureDescriptor.b("combat.kill_effect")
            .a(FeatureCategory.RENDER)
            .a("sparkles")
            .a(1, 1)
            .c(
               "kill effect",
               "killeffect",
               "kill effects",
               "эффект убийства",
               "киллэффект",
               "смерть",
               "катсцена",
               "вертолёт",
               "дрон",
               "нло",
               "метеорит",
               "ракета",
               "чёрная дыра",
               "молния",
               "акула"
            )
            .a()
      );
      this.ao = new ArrayList();
      this.c = RandomSource.create();
      this.a = new HitEffects();
   }

   @Override
   protected void ah() {
      this.a.hw();
      QjangleHooks.bodies = null;
   }

   public void a(LivingEntity livingEntity) {
      KillEffectFeature.Mode mode = (KillEffectFeature.Mode)this.bh.a();
      int value = this.l.f();
      if ((Boolean)this.by.a()) {
         this.a(mode, livingEntity.position());
      }

      if (mode.ordinal() >= KillEffectFeature.Mode.HELICOPTER.ordinal()) {
         LocalPlayer player2 = Minecraft.getInstance().player;
         this.a.a(HitEffects.Mode.valueOf(mode.name()), livingEntity, player2 == null ? livingEntity.position().add(0.0, 0.0, -5.0) : player2.position(), value);
         this.wj++;
      } else {
         Vec3 entityPos = livingEntity.position();
         float height2 = livingEntity.getBbHeight();
         float width = livingEntity.getBbWidth();
         this.ao.add(new KillEffectFeature.Data(mode, entityPos, height2, System.nanoTime(), value));
         switch (mode) {
            case SPLASH:
               for (int index = 0; index < 34; index++) {
                  double amount = this.c.nextDouble() * 3.1415926535897936 * 2.0;
                  double amount2 = 1.5 + this.c.nextDouble() * 3.0;
                  LightCache.a(
                     4,
                     entityPos.x + (this.c.nextDouble() - 0.5) * width,
                     entityPos.y + height2 * (0.25 + this.c.nextDouble() * 0.6000000000000001),
                     entityPos.z + (this.c.nextDouble() - 0.5) * width,
                     Math.cos(amount) * amount2,
                     2.5 + this.c.nextDouble() * 3.5,
                     Math.sin(amount) * amount2,
                     0.05F + this.c.nextFloat() * 0.059999995F,
                     1.1F + this.c.nextFloat() * 0.6F,
                     value,
                     13.0F,
                     0.5F,
                     1
                  );
               }

               for (int index2 = 0; index2 < 10; index2++) {
                  double amount3 = this.c.nextDouble() * 3.1415926535897936 * 2.0;
                  LightCache.a(
                     3,
                     entityPos.x,
                     entityPos.y + height2 * 0.5,
                     entityPos.z,
                     Math.cos(amount3) * 2.0,
                     1.5 + this.c.nextDouble() * 2.0,
                     Math.sin(amount3) * 2.0,
                     0.12F,
                     0.5F,
                     16777215,
                     2.0F,
                     0.2F,
                     10
                  );
               }
               break;
            case DISSOLVE:
               for (int index3 = 0; index3 < 46; index3++) {
                  LightCache.a(
                     0,
                     entityPos.x + (this.c.nextDouble() - 0.5) * width * 1.2000000000000002,
                     entityPos.y + this.c.nextDouble() * height2,
                     entityPos.z + (this.c.nextDouble() - 0.5) * width * 1.2000000000000002,
                     (this.c.nextDouble() - 0.5) * 0.4000000000000001,
                     0.6000000000000001 + this.c.nextDouble() * 0.8999999999999999,
                     (this.c.nextDouble() - 0.5) * 0.4000000000000001,
                     0.05F + this.c.nextFloat() * 0.05F,
                     1.2F + this.c.nextFloat() * 0.8F,
                     this.c.nextInt(3) == 0 ? 16777215 : value,
                     -0.39999998F,
                     0.6F,
                     6
                  );
               }
               break;
            case ASCEND:
               for (int index4 = 0; index4 < 16; index4++) {
                  double amount4 = index4 * 3.1415926535897936 / 4.0;
                  double amount5 = 0.44999999999999996;
                  LightCache.a(
                     3,
                     entityPos.x + Math.cos(amount4) * amount5,
                     entityPos.y + index4 * 0.12,
                     entityPos.z + Math.sin(amount4) * amount5,
                     -Math.sin(amount4) * 0.7999999999999999,
                     3.1999999999999997 + this.c.nextDouble(),
                     Math.cos(amount4) * 0.7999999999999999,
                     0.1F,
                     1.2F,
                     16777215,
                     -1.0F,
                     0.5F,
                     10
                  );
               }
         }

         this.wj++;
      }
   }

   private void a(KillEffectFeature.Mode mode2, Vec3 vec3d) {
      ClientLevel world2 = Minecraft.getInstance().level;
      if (world2 != null) {
         Identifier identifier = Identifier.fromNamespaceAndPath("qjangle", "kill." + mode2.name().toLowerCase(Locale.ROOT));
         world2.playLocalSound(vec3d.x, vec3d.y, vec3d.z, SoundEvent.createVariableRangeEvent(identifier), SoundSource.PLAYERS, 1.0F, 1.0F, false);
         this.wf++;
      }
   }

   private void am() {
      CosmeticRenderer.iq();
      long timestamp = System.nanoTime();
      Iterator iterator2 = this.au.entrySet().iterator();

      while (iterator2.hasNext()) {
         Entry entry = (Entry)iterator2.next();
         if (timestamp - (Long)entry.getValue() > 2000000000L) {
            iterator2.remove();
         } else if (((LivingEntity)entry.getKey()).isDeadOrDying()) {
            this.a((LivingEntity)entry.getKey());
            iterator2.remove();
         }
      }

      this.ao.removeIf(data -> timestamp - data.born() > 2200000000L);
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.au.clear();
      this.ao.clear();
      this.a.hw();
      QjangleHooks.bodies = this.a::a;
      subscriptions.a(ClientTickChannel.a, client2 -> {
         RenderBudget.a(RenderBudget.b("combat.kill_effect"), ProfilingStage.TICK);

         try {
            this.am();
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("combat.kill_effect", exception);
         } finally {
            RenderBudget.ht();
         }
      });
      if (!af) {
         af = true;
         CombatEvents.a((livingEntity2, enabled) -> {
            if (ClientRuntime.a_method249().b("combat.kill_effect") instanceof KillEffectFeature killEffectFeature && ClientRuntime.a_method249().c("combat.kill_effect")) {
               killEffectFeature.au.put(livingEntity2, System.nanoTime());

               while (killEffectFeature.au.size() > 8) {
                  killEffectFeature.au.remove(killEffectFeature.au.keySet().iterator().next());
               }
            }
         });
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext -> {
            if (ClientRuntime.a_method249().b("combat.kill_effect") instanceof KillEffectFeature killEffectFeature2 && ClientRuntime.a_method249().c("combat.kill_effect")) {
               killEffectFeature2.n(worldRenderContext);
            }
         });
      }
   }

   public float az() {
      return this.a.ci();
   }

   private void n(WorldRenderContext worldRenderContext2) {
      if (!this.ao.isEmpty() || !this.a.at()) {
         RenderBudget.a(RenderBudget.b("combat.kill_effect"), ProfilingStage.WORLD);

         try {
            this.a.q(worldRenderContext2);
            long timestamp2 = System.nanoTime();
            Vec3 vec3d2 = worldRenderContext2.worldState().cameraRenderState.pos;
            com.mojang.blaze3d.vertex.PoseStack.Pose entry2 = worldRenderContext2.matrices().last();
            MultiBufferSource vertexConsumerProvider = worldRenderContext2.consumers();
            VertexConsumer vertexConsumer = null;

            for (KillEffectFeature.Data data2 : this.ao) {
               float amount6 = (float)(timestamp2 - data2.born()) / 1.0E9F;
               float amount7 = (float)(data2.at().x - vec3d2.x);
               float amount8 = (float)(data2.at().y - vec3d2.y) + 0.03F;
               float amount9 = (float)(data2.at().z - vec3d2.z);
               if (data2.style() == KillEffectFeature.Mode.SPLASH && amount6 < 0.9F) {
                  float amount10 = amount6 / 0.9F;
                  float amount11 = 1.0F - (1.0F - amount10) * (1.0F - amount10) * (1.0F - amount10);
                  if (vertexConsumer == null) {
                     vertexConsumer = vertexConsumerProvider.getBuffer(EffectRenderLayers.c);
                  }

                  EffectRenderLayers.a(
                     entry2,
                     vertexConsumer,
                     amount7,
                     amount8,
                     amount9,
                     0.3F + amount11 * 1.9F,
                     0.32000002F * (1.0F - 0.4F * amount10),
                     0.059999995F * (1.0F - amount10),
                     amount6 * 0.6F,
                     EffectRenderLayers.c(data2.rgb(), (1.0F - amount10) * (1.0F - amount10))
                  );
               } else if (data2.style() == KillEffectFeature.Mode.DISSOLVE && amount6 < 1.3F) {
                  float amount12 = amount6 / 1.3F;
                  if (vertexConsumer == null) {
                     vertexConsumer = vertexConsumerProvider.getBuffer(EffectRenderLayers.c);
                  }

                  EffectRenderLayers.a(entry2, vertexConsumer, amount7, amount8, amount9, 0.5F + 0.3F * amount12, 0.15999998F, 0.05F, amount6 * 0.4F, EffectRenderLayers.c(data2.rgb(), (1.0F - amount12) * 0.85F));
               } else if (data2.style() == KillEffectFeature.Mode.ASCEND && amount6 < 1.6F) {
                  if (vertexConsumer == null) {
                     vertexConsumer = vertexConsumerProvider.getBuffer(EffectRenderLayers.c);
                  }

                  float amount13 = Math.min(1.0F, amount6 / 0.15F) * (amount6 > 1.1F ? 1.0F - (amount6 - 1.1F) / 0.5F : 1.0F);

                  for (int index5 = 0; index5 < 3; index5++) {
                     float amount14 = (amount6 * 0.8F + index5 / 3.0F) % 1.0F;
                     EffectRenderLayers.a(
                        entry2,
                        vertexConsumer,
                        amount7,
                        amount8 + 0.2F + amount14 * 4.5F,
                        amount9,
                        0.55F - 0.25F * amount14,
                        0.14F,
                        0.040000003F,
                        amount6 * 0.5F + index5 * 0.3F,
                        EffectRenderLayers.c(data2.rgb(), amount13 * (1.0F - amount14))
                     );
                  }
               }
            }

            VertexConsumer vertexConsumer2 = null;

            for (KillEffectFeature.Data data3 : this.ao) {
               float amount15 = (float)(timestamp2 - data3.born()) / 1.0E9F;
               if (data3.style() == KillEffectFeature.Mode.ASCEND && !(amount15 >= 1.6F)) {
                  float amount16 = Math.min(1.0F, amount15 / 0.15F) * (amount15 > 1.1F ? 1.0F - (amount15 - 1.1F) / 0.5F : 1.0F);
                  if (vertexConsumer2 == null) {
                     vertexConsumer2 = vertexConsumerProvider.getBuffer(EffectRenderLayers.a);
                  }

                  EffectRenderLayers.a(
                     entry2,
                     vertexConsumer2,
                     (float)(data3.at().x - vec3d2.x),
                     (float)(data3.at().y - vec3d2.y),
                     (float)(data3.at().z - vec3d2.z),
                     14.0F,
                     0.6F,
                     EffectRenderLayers.c(data3.rgb(), amount16 * 0.9F),
                     amount15 * 0.05F
                  );
               }
            }
         } finally {
            RenderBudget.ht();
         }
      }
   }

   public enum Mode {
      SPLASH,
      DISSOLVE,
      ASCEND,
      HELICOPTER,
      DRONE,
      ROT,
      UFO,
      METEOR,
      ROCKET,
      BLACK_HOLE,
      LIGHTNING,
      SHARK,
      CLAW;
   }

   private record Data(KillEffectFeature.Mode style, Vec3 at, float height, long born, int rgb) {
   }
}
