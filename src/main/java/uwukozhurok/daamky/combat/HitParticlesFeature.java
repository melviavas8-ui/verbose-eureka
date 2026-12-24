package uwukozhurok.daamky.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.render.world.LightCache;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public final class HitParticlesFeature extends Feature {
   private final RandomSource b = RandomSource.create();
   private static boolean cf;
   public static final String fn = "combat.hit_particles";
   private SettingTypes.BooleanSetting cv;
   public int lt;
   private final List c = new ArrayList();
   private SettingTypes.EnumSetting aw;
   private SettingTypes.FloatSetting l;
   private static final long q = 600000000L;

   private void h(Minecraft client2) {
      long timestamp = System.nanoTime();
      Iterator iterator2 = this.c.iterator();

      while (iterator2.hasNext()) {
         HitParticlesFeature.Data data = (HitParticlesFeature.Data)iterator2.next();
         LivingEntity livingEntity = data.target();
         if (timestamp - data.at() > 600000000L || livingEntity.isRemoved() || client2.level == null || livingEntity.level() != client2.level) {
            iterator2.remove();
         } else if (livingEntity.hurtTime > 0 && (livingEntity.hurtTime > data.hurtBefore() || livingEntity.hurtTime >= livingEntity.hurtDuration - 1)) {
            this.a(client2, livingEntity, data.crit());
            iterator2.remove();
         }
      }
   }

   private void a(Minecraft client3, LivingEntity livingEntity2, boolean enabled) {
      LocalPlayer player2 = client3.player;
      if (client3.level != null && player2 != null) {
         ParticleStatus value = client3.options.particles().get();
         if (value != ParticleStatus.MINIMAL) {
            float amount2 = (Float)this.l.a() * (value == ParticleStatus.DECREASED ? 0.5F : 1.0F);
            Vec3 vec3d = livingEntity2.position().add(0.0, livingEntity2.getBbHeight() * 0.6000000000000001, 0.0);
            Vec3 vec3d2 = player2.getEyePosition().subtract(vec3d);
            vec3d2 = vec3d2.lengthSqr() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : vec3d2.normalize();
            Vec3 vec3d3 = vec3d.add(vec3d2.scale(livingEntity2.getBbWidth() * 0.5499999999999999));
            int value2 = Math.max(1, Math.round((enabled ? 16 : 10) * amount2));
            HitParticlesFeature.Mode mode = (HitParticlesFeature.Mode)this.aw.a();
            if (mode == HitParticlesFeature.Mode.CRACK) {
               this.a(vec3d3, vec3d2, enabled, amount2);
               this.lt++;
            } else {
               for (int index = 0; index < value2; index++) {
                  Vec3 vec3d4 = vec3d2.add(this.b(0.95), this.b(0.6999999999999998) + 0.30000000000000004, this.b(0.95)).normalize();
                  switch (mode) {
                     case SPARKS:
                        double amount3 = 4.5 + this.b.nextDouble() * 4.5;
                        LightCache.a(
                           1,
                           vec3d3.x,
                           vec3d3.y,
                           vec3d3.z,
                           vec3d4.x * amount3,
                           vec3d4.y * amount3,
                           vec3d4.z * amount3,
                           0.06999999F + this.b.nextFloat() * 0.040000003F,
                           0.35F + this.b.nextFloat() * 0.3F,
                           this.b.nextInt(3) == 0 ? 16777215 : 10218495,
                           11.0F,
                           0.2F,
                           1
                        );
                     case CRACK:
                     default:
                        break;
                     case STARS:
                        double amount4 = 2.1999999999999997 + this.b.nextDouble() * 2.5;
                        LightCache.a(
                           3,
                           vec3d3.x,
                           vec3d3.y,
                           vec3d3.z,
                           vec3d4.x * amount4,
                           vec3d4.y * amount4,
                           vec3d4.z * amount4,
                           0.1F + this.b.nextFloat() * 0.06999999F,
                           0.55F + this.b.nextFloat() * 0.3F,
                           12580095,
                           2.5F,
                           0.12F,
                           10
                        );
                        break;
                     case HEARTS:
                        double amount5 = 1.2000000000000002 + this.b.nextDouble() * 1.2000000000000002;
                        LightCache.a(
                           8,
                           vec3d3.x,
                           vec3d3.y,
                           vec3d3.z,
                           vec3d4.x * amount5,
                           Math.abs(vec3d4.y) * amount5 + 0.6000000000000001,
                           vec3d4.z * amount5,
                           0.10999999F + this.b.nextFloat() * 0.05F,
                           0.9F + this.b.nextFloat() * 0.3F,
                           16740250,
                           -0.79999995F,
                           0.2F,
                           16
                        );
                        break;
                     case DROPS:
                        double amount6 = 3.0 + this.b.nextDouble() * 3.5;
                        LightCache.a(
                           4,
                           vec3d3.x,
                           vec3d3.y,
                           vec3d3.z,
                           vec3d4.x * amount6,
                           vec3d4.y * amount6 + 1.5,
                           vec3d4.z * amount6,
                           0.044999998F + this.b.nextFloat() * 0.034999996F,
                           0.8F + this.b.nextFloat() * 0.4F,
                           8381439,
                           14.0F,
                           0.45F,
                           1
                        );
                  }
               }

               if (enabled && (Boolean)this.cv.a()) {
                  for (int index2 = 0; index2 < Math.round(7.0F * amount2); index2++) {
                     Vec3 vec3d5 = vec3d2.add(this.b(1.2000000000000002), this.b(1.0) + 0.4000000000000001, this.b(1.2000000000000002)).normalize();
                     double amount7 = 2.5 + this.b.nextDouble() * 2.5;
                     LightCache.a(
                        3,
                        vec3d3.x,
                        vec3d3.y,
                        vec3d3.z,
                        vec3d5.x * amount7,
                        vec3d5.y * amount7,
                        vec3d5.z * amount7,
                        0.14F + this.b.nextFloat() * 0.059999995F,
                        0.6F,
                        16765803,
                        2.0F,
                        0.12F,
                        10
                     );
                  }
               }

               this.lt++;
            }
         }
      }
   }

   public HitParticlesFeature() {
      super(
         FeatureDescriptor.b("combat.hit_particles").a(FeatureCategory.RENDER).a("sparkles").a(1, 1).c("hit particles", "hitparticles", "партиклы", "частицы", "искры").a(true).a()
      );
   }

   private double b(double amount8) {
      return (this.b.nextDouble() * 2.0 - 1.0) * amount8;
   }

   private void a(Vec3 vec3d6, Vec3 vec3d7, boolean enabled2, float amount9) {
      Vec3 vec3d8 = Math.abs(vec3d7.y) > 0.95 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
      Vec3 vec3d9 = vec3d7.cross(vec3d8).normalize();
      Vec3 vec3d10 = vec3d9.cross(vec3d7).normalize();
      int value3 = Math.max(3, Math.round((enabled2 ? 7 : 5) * Math.min(1.5F, amount9)));
      int value4 = enabled2 ? 16770976 : 15268607;

      for (int index3 = 0; index3 < value3; index3++) {
         double amount10 = 6.283185307179585 * index3 / value3 + this.b.nextDouble() * 0.6000000000000001;
         Vec3 vec3d11 = vec3d9.scale(Math.cos(amount10)).add(vec3d10.scale(Math.sin(amount10)));
         Vec3 vec3d12 = vec3d7.cross(vec3d11).normalize();
         Vec3 vec3d13 = vec3d6.add(vec3d7.scale(0.05000000000000001));
         int value5 = 4 + this.b.nextInt(3);
         double amount11 = enabled2 ? 0.2 : 0.15999999999999998;

         for (int index4 = 0; index4 < value5; index4++) {
            Vec3 vec3d14 = vec3d13.add(vec3d11.scale(amount11 * (1.0 - index4 * 0.10000000000000002))).add(vec3d12.scale((this.b.nextDouble() - 0.5) * 0.12));
            Vec3 vec3d15 = vec3d13.add(vec3d14).scale(0.5);
            Vec3 vec3d16 = vec3d14.subtract(vec3d13);
            double amount12 = vec3d16.length();
            if (amount12 > 1.0E-4) {
               Vec3 vec3d17 = vec3d16.scale(0.6000000000000001 / amount12);
               LightCache.a(
                  1,
                  vec3d15.x,
                  vec3d15.y,
                  vec3d15.z,
                  vec3d17.x,
                  vec3d17.y,
                  vec3d17.z,
                  (float)(amount12 * 0.5),
                  0.21999998F + this.b.nextFloat() * 0.059999995F,
                  index4 == 0 ? 16777215 : value4,
                  0.0F,
                  0.01F,
                  0
               );
            }

            vec3d13 = vec3d14;
         }
      }

      LightCache.a(0, vec3d6.x, vec3d6.y, vec3d6.z, 0.0, 0.0, 0.0, enabled2 ? 0.32000002F : 0.23999998F, 0.18F, value4, 0.0F, 0.0F, 8);
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.aw = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", HitParticlesFeature.Mode.class, HitParticlesFeature.Mode.SPARKS));
      this.l = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".amount", 0.25F, 3.0F, 1.0F, 0.25F)
            .a(result -> "×" + (result.floatValue() == Math.rint(result.floatValue()) ? Integer.toString(Math.round(result)) : Float.toString(result)).replace('.', ','))
      );
      this.cv = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".crit_gold", true));
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.c.clear();
      if (!cf) {
         cf = true;
         CombatEvents.a((livingEntity3, enabled3) -> {
            if (ClientRuntime.a_method249().b("combat.hit_particles") instanceof HitParticlesFeature hitParticlesFeature && ClientRuntime.a_method249().c("combat.hit_particles")) {
               hitParticlesFeature.c.add(new HitParticlesFeature.Data(livingEntity3, System.nanoTime(), enabled3, livingEntity3.hurtTime));
            }
         });
      }

      subscriptions.a(ClientTickChannel.a, client4 -> {
         RenderBudget.a(RenderBudget.b("combat.hit_particles"), ProfilingStage.TICK);

         try {
            this.h(client4);
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("combat.hit_particles", exception);
         } finally {
            RenderBudget.ht();
         }
      });
   }

   public enum Mode {
      SPARKS,
      CRACK,
      STARS,
      HEARTS,
      DROPS;
   }

   private record Data(LivingEntity target, long at, boolean crit, int hurtBefore) {
   }
}
