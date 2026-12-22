package ru.morevisuals.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.render.world.EffectRenderLayers;
import ru.morevisuals.render.world.LightCache;
import ru.morevisuals.render.world.EffectTransforms;
import ru.morevisuals.ui.layout.ThemeColors;

final class HitEffects {
   private static final int gy = 16774364;
   private static final int tf = 8191944;
   private static final int rd = 16747066;
   int ge;
   private long db;
   private static final int li = 2762274;
   private static final int fk = 3815478;
   private static final int nv = 7236198;
   private static final int sp = 8388568;
   private final List<HitEffects.Entry> bf = new ArrayList();
   private static final int ry = 15263978;
   private static final int pd = 12102288;
   int hx;
   private final WeakHashMap a = new WeakHashMap();
   private static final int gw = 12;
   private static final int mu = 3;
   private static final int zf = 10288970;
   private static final int pj = 5916210;
   private static final int yw = 6191660;

   boolean at() {
      return this.bf.isEmpty();
   }

   float ci() {
      return this.bf.isEmpty() ? -1.0F : ((HitEffects.Entry)this.bf.get(this.bf.size() - 1)).bs();
   }

   void hw() {
      this.bf.clear();
      this.a.clear();
   }

   boolean a(Entity entity2) {
      for (HitEffects.Entry entry : this.bf) {
         if (entry.e == entity2) {
            return true;
         }
      }

      if (this.a.isEmpty()) {
         return false;
      } else {
         Long result = (Long)this.a.get(entity2);
         if (result == null) {
            return false;
         } else if (entity2 instanceof LivingEntity livingEntity && livingEntity.isDead() && System.nanoTime() - result < 120000000000L) {
            return true;
         } else {
            this.a.remove(entity2);
            return false;
         }
      }
   }

   void a(HitEffects.Mode mode, LivingEntity livingEntity2, Vec3d vec3d, int value) {
      while (this.bf.size() >= 3) {
         this.bf.remove(0);
      }

      Vec3d entityPos = livingEntity2.getEntityPos();
      Vec3d vec3d2 = new Vec3d(entityPos.x - vec3d.x, 0.0, entityPos.z - vec3d.z);
      vec3d2 = vec3d2.lengthSquared() < 1.0E-4 ? new Vec3d(0.0, 0.0, 1.0) : vec3d2.normalize();
      this.bf.add(new HitEffects.Entry(mode, livingEntity2, entityPos, livingEntity2.getHeight(), livingEntity2.bodyYaw, vec3d2, value));
      this.hx++;
   }

   void q(WorldRenderContext worldRenderContext) {
      if (!this.bf.isEmpty()) {
         long timestamp = System.nanoTime();
         float amount = this.db == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.db) / 1.0E9F);
         this.db = timestamp;
         MinecraftClient instance = MinecraftClient.getInstance();
         if (instance.isPaused()) {
            amount = 0.0F;
         }

         HitEffects.Entry2 entry2 = new HitEffects.Entry2(worldRenderContext, instance.getRenderTickCounter().getTickProgress(false), amount);
         Iterator iterator2 = this.bf.iterator();

         while (iterator2.hasNext()) {
            HitEffects.Entry entry3 = (HitEffects.Entry)iterator2.next();
            float amount2 = entry3.bs();

            boolean enabled = switch (entry3.a_recovered3) {
               case HELICOPTER -> this.d(entry2, entry3, amount2);
               case DRONE -> this.b(entry2, entry3, amount2);
               case ROT -> this.h(entry2, entry3, amount2);
               case UFO -> this.f(entry2, entry3, amount2);
               case METEOR -> this.i(entry2, entry3, amount2);
               case ROCKET -> this.j(entry2, entry3, amount2);
               case BLACK_HOLE -> this.a(entry2, entry3, amount2);
               case LIGHTNING -> this.c(entry2, entry3, amount2);
               case SHARK -> this.g(entry2, entry3, amount2);
               case CLAW -> this.e(entry2, entry3, amount2);
            };
            if (!enabled) {
               this.a.put(entry3.e, timestamp);
               iterator2.remove();
            }
         }

         VertexConsumerProvider vertexConsumerProvider = worldRenderContext.consumers();
         entry2.a_recovered2.a(vertexConsumerProvider);
         if (!entry2.be.isEmpty()) {
            VertexConsumer buffer = vertexConsumerProvider.getBuffer(EffectRenderLayers.c);

            for (Consumer consumer : entry2.be) {
               consumer.accept(buffer);
            }
         }

         if (!entry2.d.isEmpty()) {
            VertexConsumer buffer2 = vertexConsumerProvider.getBuffer(EffectRenderLayers.a);

            for (Consumer consumer2 : entry2.d) {
               consumer2.accept(buffer2);
            }
         }
      }
   }

   private boolean d(HitEffects.Entry2 entry22, HitEffects.Entry entry4, float amount3) {
      float amount4 = 1.7F;
      float amount5 = 7.6F;
      if (amount3 > 7.6F) {
         return false;
      }

      Vec3d vec3d3 = entry4.a_recovered1.add(0.0, 8.5, 0.0);
      Vec3d vec3d4 = vec3d3.add(entry4.f.multiply(34.0)).add(0.0, 9.0, 0.0);
      Vec3d vec3d5 = vec3d3.add(entry4.f.multiply(-46.0)).add(0.0, 26.0, 0.0);
      float amount6 = 0.0F;
      Vec3d vec3d6;
      float amount7;
      if (amount3 < 2.2F) {
         float amount8 = q(amount3 / 2.2F);
         vec3d6 = b(vec3d4, vec3d3, amount8);
         amount7 = 14.0F * (1.0F - amount8) - 6.0F * MathHelper.sin(amount8 * 3.1415925F) * 0.4F;
         amount6 = -8.0F * (1.0F - amount8);
      } else if (amount3 < 4.3F) {
         vec3d6 = vec3d3.add(0.0, 0.25 * MathHelper.sin((amount3 - 2.2F) * 2.1F), 0.0);
         amount7 = -3.0F * MathHelper.sin((amount3 - 2.2F) * 1.3F);
      } else {
         float amount9 = (amount3 - 4.3F) / 3.3F;
         vec3d6 = b(vec3d3, vec3d5, v(amount9));
         amount7 = 15.0F * Math.min(1.0F, amount9 * 3.0F);
         amount6 = 6.0F * Math.min(1.0F, amount9 * 2.0F);
      }

      float amount10 = EffectTransforms.a(-entry4.f.x, -entry4.f.z);
      entry22.a_recovered2.a("fx/heli", entry22.a_recovered2.a(vec3d6, amount10, amount7, amount6, 1.7F), entry4.xs);
      Vec3d vec3d7 = vec3d6.add(EffectTransforms.a(amount10, amount7, amount6, 1.7F, 0.0F, -6.6300006F, -2.9299998F));
      float amount11 = (float)(vec3d7.y - (entry4.a_recovered1.y + 1.5));
      float amount12;
      if (amount3 < 2.6F) {
         amount12 = 0.0F;
      } else if (amount3 < 3.6F) {
         amount12 = amount11 * p(2.6F, 3.6F, amount3);
      } else if (amount3 < 4.3F) {
         amount12 = amount11 - amount11 * 0.05F * p(3.6F, 4.3F, amount3);
      } else {
         amount12 = amount11 * (0.95F - 0.3F * p(4.3F, 6.0F, amount3));
      }

      float amount13 = amount3 < 4.3F
         ? 0.0F
         : 18.0F * MathHelper.sin((amount3 - 4.3F) * 3.0999997F) * (float)Math.exp(-(amount3 - 4.3F) * 0.35F) - 16.0F * p(4.3F, 5.0F, amount3);
      Quaternionf quaternionf = new Quaternionf().rotateAxis(amount13 * 0.017453294F, (float)entry4.h.x, 0.0F, (float)entry4.h.z);
      Vec3d vec3d8 = a(quaternionf, new Vec3d(0.0, -amount12, 0.0));
      Vec3d vec3d9 = vec3d7.add(vec3d8);
      if (amount12 > 0.05F) {
         Vec3d vec3d10 = vec3d7;
         Vec3d vec3d11 = vec3d9;
         entry22.be.add(vertexConsumer -> a(entry22, vertexConsumer, vec3d10, vec3d11, 0.044999998F, 0.044999998F, 13160150, 1.0F, 1.0F, 0.3F, 6));
         entry22.a_recovered2.a("fx/hook", entry22.a_recovered2.a(vec3d9, amount10, 0.0F, 0.0F, 1.5F), entry4.xs);
      }

      Vec3d vec3d12 = vec3d9.add(a(quaternionf, new Vec3d(0.0, -0.9749999642372132, 0.0)));
      if (amount3 < 3.6F) {
         this.a(entry22, entry4, entry4.a_recovered1, null, 1.0F, 20.0F, 1.0F, 0.0F);
      } else {
         float amount14 = p(3.6F, 4.25F, amount3);
         Vec3d vec3d13 = vec3d12.add(a(quaternionf, new Vec3d(0.0, -entry4.kt - 0.05000000000000001, 0.0)));
         Vec3d vec3d14 = b(entry4.a_recovered1, vec3d13, g(amount14));
         this.a(entry22, entry4, vec3d14, amount14 >= 1.0F ? quaternionf : null, 1.0F, 20.0F * (1.0F - amount14), 1.0F, amount14 >= 0.5F ? 1.0F : 0.0F);
      }

      if (amount3 > 1.4F && amount3 < 4.8F) {
         float amount15 = p(1.4F, 2.2F, amount3) * (1.0F - p(4.4F, 4.8F, amount3));
         int value2 = 0;

         for (int index = a(entry4, 34.0F * amount15, entry22.rq); value2 < index; value2++) {
            double amount16 = entry4.d.nextDouble() * 3.1415926535897936 * 2.0;
            double amount17 = 0.7999999999999999 + entry4.d.nextDouble() * 2.5;
            LightCache.a(
               21,
               entry4.a_recovered1.x + Math.cos(amount16) * amount17,
               entry4.a_recovered1.y + 0.14999999999999997,
               entry4.a_recovered1.z + Math.sin(amount16) * amount17,
               Math.cos(amount16) * 3.1999999999999997,
               0.25 + entry4.d.nextDouble() * 0.4000000000000001,
               Math.sin(amount16) * 3.1999999999999997,
               0.35F + entry4.d.nextFloat() * 0.35F,
               1.3F,
               12102288,
               0.0F,
               0.35F,
               16
            );
         }

         float amount18 = (amount3 - 1.4F) * 1.6F % 1.0F;
         Vec3d a_recovered12 = entry4.a_recovered1;
         entry22.d
            .add(
               vertexConsumer2 -> EffectRenderLayers.a(
                  entry22.c,
                  vertexConsumer2,
                  entry22.b(a_recovered12),
                  entry22.c(a_recovered12) + 0.040000003F,
                  entry22.a(a_recovered12),
                  4.2000003F,
                  0.0F,
                  EffectRenderLayers.c(12102288, 0.35F * amount15),
                  25,
                  amount3 * 0.1F,
                  amount18,
                  0.0F,
                  0.0F
               )
            );
      }

      float amount19 = p(1.5F, 2.1F, amount3) * (1.0F - p(3.9F, 4.4F, amount3));
      if (amount19 > 0.01F) {
         Vec3d vec3d15 = vec3d6.add(EffectTransforms.a(amount10, amount7, amount6, 1.7F, 0.0F, -2.6000001F, 13.5F));
         Vec3d vec3d16 = new Vec3d(vec3d15.x, entry4.a_recovered1.y, vec3d15.z);
         float amount20 = (float)(vec3d15.y - entry4.a_recovered1.y);
         entry22.d
            .add(
               vertexConsumer3 -> {
                  EffectRenderLayers.a(entry22.c, vertexConsumer3, entry22.b(vec3d15), entry22.c(vec3d15), entry22.a(vec3d15), -amount20 * 1.3F, 1.1F, EffectRenderLayers.c(16774364, 0.15F * amount19), amount3 * 0.05F);
                  EffectRenderLayers.a(
                     entry22.c,
                     vertexConsumer3,
                     entry22.b(vec3d15),
                     entry22.c(vec3d15),
                     entry22.a(vec3d15),
                     entry22.b,
                     entry22.a_recovered3,
                     0.8F,
                     EffectRenderLayers.c(16774364, 0.85F * amount19),
                     0,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  );
                  EffectRenderLayers.a(
                     entry22.c,
                     vertexConsumer3,
                     entry22.b(vec3d16),
                     entry22.c(vec3d16) + 0.05F,
                     entry22.a(vec3d16),
                     2.6F,
                     0.0F,
                     EffectRenderLayers.c(16774364, 0.5F * amount19),
                     0,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  );
               }
            );
      }

      return true;
   }

   private boolean b(HitEffects.Entry2 entry23, HitEffects.Entry entry5, float amount21) {
      float amount22 = 5.2F;
      float amount23 = 2.45F;
      if (amount21 > 5.2F) {
         return false;
      }

      Vec3d vec3d17 = entry5.a_recovered1.add(0.0, entry5.kt * 0.4000000000000001, 0.0);
      Vec3d vec3d18 = entry5.a_recovered1.add(entry5.f.multiply(10.0)).add(0.0, 9.0, 0.0);
      Vec3d vec3d19 = entry5.a_recovered1.add(entry5.f.multiply(1.6000000000000003)).add(0.0, 4.199999999999999, 0.0);
      if (amount21 < 2.45F) {
         float amount24 = EffectTransforms.a(-entry5.f.x, -entry5.f.z);
         Vec3d vec3d20;
         float amount25;
         if (amount21 < 1.3F) {
            float amount26 = q(amount21 / 1.3F);
            vec3d20 = b(vec3d18, vec3d19, amount26);
            amount25 = 20.0F * (1.0F - amount26);
         } else if (amount21 < 2.1F) {
            vec3d20 = vec3d19.add(0.0, 0.07999999999999999 * MathHelper.sin(amount21 * 7.0F), 0.0);
            amount25 = 0.0F;
            amount24 = EffectTransforms.a(vec3d17.x - vec3d20.x, vec3d17.z - vec3d20.z);
         } else {
            float amount27 = v((amount21 - 2.1F) / 0.3500001F);
            vec3d20 = b(vec3d19, vec3d17, amount27);
            amount24 = EffectTransforms.a(vec3d17.x - vec3d19.x, vec3d17.z - vec3d19.z);
            amount25 = 55.0F;
         }

         entry23.a_recovered2.a("fx/drone", entry23.a_recovered2.a(vec3d20, amount24, amount25, 0.0F, 1.25F), entry5.xs);
         if (amount21 > 1.3F && amount21 < 2.45F) {
            float amount28 = amount21 < 2.1F ? 0.6F + 0.4F * MathHelper.sin(amount21 * 20.0F) : 1.0F;
            Vec3d vec3d21 = vec3d20.add(EffectTransforms.a(amount24, amount25, 0.0F, 1.25F, 0.0F, 1.5F, 4.8F));
            Vec3d vec3d22 = vec3d17;
            entry23.d.add(vertexConsumer4 -> a(entry23, vertexConsumer4, vec3d21, vec3d22, 0.03F, 0.03F, 16719904, amount28, amount28, amount21 * 0.2F, 9));
            Vec3d a_recovered13 = entry5.a_recovered1;
            entry23.d
               .add(
                  vertexConsumer5 -> EffectRenderLayers.a(
                     entry23.c,
                     vertexConsumer5,
                     entry23.b(a_recovered13),
                     entry23.c(a_recovered13) + 0.05F,
                     entry23.a(a_recovered13),
                     1.1F,
                     amount21 * 2.0F,
                     EffectRenderLayers.c(16724016, 0.8F * amount28),
                     22,
                     amount21 * 0.3F,
                     1.0F,
                     0.0F,
                     0.0F
                  )
               );
         }

         this.a(entry23, entry5, entry5.a_recovered1, null, 1.0F, 20.0F, 1.0F, 0.0F);
         return true;
      } else {
         float amount29 = amount21 - 2.45F;
         if (entry5.a(1)) {
            a(entry5, vec3d17, 1.0F);
         }

         a(entry23, vec3d17, amount29, 0.3F, 3.6F, 16769712);
         if (amount29 < 1.8F) {
            float amount30 = 1.0F - p(0.2F, 1.8F, amount29);
            Vec3d a_recovered14 = entry5.a_recovered1;
            entry23.d
               .add(
                  vertexConsumer6 -> EffectRenderLayers.a(
                     entry23.c,
                     vertexConsumer6,
                     entry23.b(a_recovered14),
                     entry23.c(a_recovered14) + 0.06999999F,
                     entry23.a(a_recovered14),
                     3.2F,
                     0.0F,
                     EffectRenderLayers.c(16747066, 0.55F * amount30),
                     0,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  )
               );
         }

         Vec3d a_recovered15 = entry5.a_recovered1;
         if (amount29 < 0.9F) {
            entry23.d
               .add(
                  vertexConsumer7 -> EffectRenderLayers.a(
                     entry23.c,
                     vertexConsumer7,
                     entry23.b(a_recovered15),
                     entry23.c(a_recovered15) + 0.059999995F,
                     entry23.a(a_recovered15),
                     4.5F,
                     0.0F,
                     EffectRenderLayers.c(16767136, 0.9F),
                     25,
                     0.3F,
                     amount29 / 0.9F,
                     0.0F,
                     0.0F
                  )
               );
         }

         entry23.be
            .add(
               vertexConsumer8 -> EffectRenderLayers.a(
                  entry23.c,
                  vertexConsumer8,
                  entry23.b(a_recovered15),
                  entry23.c(a_recovered15) + 0.03F,
                  entry23.a(a_recovered15),
                  1.8F,
                  0.7F,
                  EffectRenderLayers.c(16777215, 1.0F),
                  28,
                  0.36999997F,
                  Math.min(1.0F, amount29 / 2.75F),
                  0.0F,
                  0.0F
               )
            );
         if (amount29 < 1.05F) {
            Vec3d vec3d23 = entry5.a_recovered1.add(entry5.h.multiply(3.3999999999999995 * amount29)).add(0.0, 7.0 * amount29 - 9.0 * amount29 * amount29, 0.0);
            if (vec3d23.y < entry5.a_recovered1.y) {
               vec3d23 = new Vec3d(vec3d23.x, entry5.a_recovered1.y, vec3d23.z);
            }

            Vector3f vector3f = new Vector3f((float)entry5.f.x, 0.4F, (float)entry5.f.z).normalize();
            Quaternionf quaternionf2 = new Quaternionf().rotateAxis(amount29 * 9.5F, vector3f.x, vector3f.y, vector3f.z);
            float amount31 = 1.0F - p(0.8F, 1.05F, amount29);
            this.a(entry23, entry5, vec3d23, quaternionf2, amount31, 20.0F * Math.min(1.0F, amount29 * 3.0F), 0.25F, 0.6F);
         } else if (entry5.a(2)) {
            entry5.bs = true;
            Vec3d vec3d24 = entry5.a_recovered1.add(entry5.h.multiply(3.3999999999999995)).add(0.0, 0.6000000000000001, 0.0);

            for (int index2 = 0; index2 < 8; index2++) {
               LightCache.a(
                  21,
                  vec3d24.x,
                  vec3d24.y,
                  vec3d24.z,
                  (entry5.d.nextDouble() - 0.5) * 1.5,
                  0.6000000000000001 + entry5.d.nextDouble(),
                  (entry5.d.nextDouble() - 0.5) * 1.5,
                  0.5F + entry5.d.nextFloat() * 0.3F,
                  1.6F,
                  2762274,
                  -0.20000002F,
                  0.4F,
                  16
               );
            }
         }

         return true;
      }
   }

   private boolean h(HitEffects.Entry2 entry24, HitEffects.Entry entry6, float amount32) {
      float amount33 = 10.0F;
      if (amount32 > 10.0F) {
         return false;
      }

      Vec3d vec3d25 = entry6.a();
      float amount34 = 1.3F * p(2.5F, 8.2F, amount32);
      if (amount32 < 8.3F) {
         float amount35 = 1.0F - 0.67999995F * p(0.5F, 4.5F, amount32);
         this.a(entry24, entry6, entry6.a_recovered1.add(0.0, -amount34, 0.0), null, 1.0F, Math.min(20.0F, 6.0F + amount32 * 30.0F), amount35, 0.0F);
      } else {
         entry6.bs = true;
      }

      int value3 = amount32 < 8.6F ? 9 : 0;

      for (int index3 = 0; index3 < value3; index3++) {
         float amount36 = index3 * 1.6180001F;
         float amount37 = 3.2F + index3 % 4 * 0.9F;
         float amount38 = 0.35F + index3 % 3 * 0.21999998F;
         float amount39 = amount32 * amount37 + amount36 * 6.0F;
         float amount40 = p(0.6F + index3 * 0.25F, 1.2F + index3 * 0.25F, amount32);
         if (!(amount40 <= 0.0F)) {
            Vec3d vec3d26 = vec3d25.add(
               amount38 * MathHelper.cos(amount39) + 0.12F * MathHelper.sin(amount39 * 2.7F),
               0.35F + 0.25F * MathHelper.sin(amount39 * 1.9F + amount36) - amount34 * 0.6F,
               amount38 * MathHelper.sin(amount39 * 1.1299999F) + 0.12F * MathHelper.cos(amount39 * 3.0999997F)
            );
            float amount41 = amount40;
            entry24.be
               .add(
                  vertexConsumer9 -> EffectRenderLayers.a(
                     entry24.c,
                     vertexConsumer9,
                     entry24.b(vec3d26),
                     entry24.c(vec3d26),
                     entry24.a(vec3d26),
                     entry24.b,
                     entry24.a_recovered3,
                     0.040000003F,
                     EffectRenderLayers.c(16777215, amount41),
                     27,
                     amount32 * 0.36999997F + amount36,
                     0.0F,
                     0.0F,
                     0.0F
                  )
               );
         }
      }

      if (amount32 > 1.0F && amount32 < 8.4F) {
         int value4 = 0;

         for (int index4 = a(entry6, 7.0F, entry24.rq); value4 < index4; value4++) {
            LightCache.a(
               21,
               vec3d25.x + (entry6.d.nextDouble() - 0.5) * entry6.kt * 0.7999999999999999,
               vec3d25.y - amount34 * 0.7999999999999999,
               vec3d25.z + (entry6.d.nextDouble() - 0.5) * entry6.kt * 0.7999999999999999,
               (entry6.d.nextDouble() - 0.5) * 0.2,
               0.35000000000000003 + entry6.d.nextDouble() * 0.30000000000000004,
               (entry6.d.nextDouble() - 0.5) * 0.2,
               0.25F + entry6.d.nextFloat() * 0.2F,
               2.2F,
               6191660,
               -0.050000004F,
               0.5F,
               20
            );
         }
      }

      float amount42 = p(1.0F, 2.5F, amount32) * (1.0F - p(7.8000007F, 8.6F, amount32));
      if (amount42 > 0.01F) {
         Vec3d vec3d27 = new Vec3d(vec3d25.x, entry6.a_recovered1.y, vec3d25.z);
         float amount43 = 0.75F + 0.25F * MathHelper.sin(amount32 * 2.2F);
         entry24.d
            .add(
               vertexConsumer10 -> EffectRenderLayers.a(
                  entry24.c,
                  vertexConsumer10,
                  entry24.b(vec3d27),
                  entry24.c(vec3d27) + 0.059999995F,
                  entry24.a(vec3d27),
                  1.6F + entry6.kt * 0.5F,
                  0.0F,
                  EffectRenderLayers.c(10288970, 0.32000002F * amount42 * amount43),
                  0,
                  0.0F,
                  0.0F,
                  0.0F,
                  0.0F
               )
            );
         int value5 = 0;

         for (int index5 = a(entry6, 5.0F * amount42, entry24.rq); value5 < index5; value5++) {
            LightCache.a(
               0,
               vec3d25.x + (entry6.d.nextDouble() - 0.5) * entry6.kt * 0.6999999999999998,
               vec3d25.y - amount34 * 0.7999999999999999,
               vec3d25.z + (entry6.d.nextDouble() - 0.5) * entry6.kt * 0.6999999999999998,
               (entry6.d.nextDouble() - 0.5) * 0.14999999999999997,
               0.30000000000000004 + entry6.d.nextDouble() * 0.30000000000000004,
               (entry6.d.nextDouble() - 0.5) * 0.14999999999999997,
               0.05F + entry6.d.nextFloat() * 0.040000003F,
               2.0F,
               10288970,
               -0.050000004F,
               0.6F,
               18
            );
         }
      }

      if (amount32 > 2.5F && amount32 < 8.2F) {
         int value6 = 0;

         for (int index6 = a(entry6, 9.0F, entry24.rq); value6 < index6; value6++) {
            double amount44 = entry6.d.nextDouble() * 3.1415926535897936 * 2.0;
            LightCache.a(
               29,
               vec3d25.x + Math.cos(amount44) * entry6.kt * 0.5499999999999999,
               entry6.a_recovered1.y + 0.05000000000000001,
               vec3d25.z + Math.sin(amount44) * 0.44999999999999996,
               Math.cos(amount44) * 0.6000000000000001,
               1.4000000000000001 + entry6.d.nextDouble(),
               Math.sin(amount44) * 0.6000000000000001,
               0.03F + entry6.d.nextFloat() * 0.03F,
               0.9F,
               5916210,
               9.0F,
               0.6F,
               1
            );
         }
      }

      if (amount32 > 6.6F) {
         float amount45 = q(p(6.6F, 7.5F, amount32)) - p(9.400001F, 10.0F, amount32);
         if (entry6.a(1)) {
            for (int index7 = 0; index7 < 18; index7++) {
               double amount46 = entry6.d.nextDouble() * 3.1415926535897936 * 2.0;
               LightCache.a(
                  29,
                  vec3d25.x,
                  entry6.a_recovered1.y + 0.10000000000000002,
                  vec3d25.z,
                  Math.cos(amount46) * 1.6000000000000003,
                  3.0 + entry6.d.nextDouble() * 2.0,
                  Math.sin(amount46) * 1.6000000000000003,
                  0.040000003F + entry6.d.nextFloat() * 0.040000003F,
                  1.2F,
                  5916210,
                  12.0F,
                  0.7F,
                  1
               );
            }
         }

         float amount47 = EffectTransforms.a(entry24.j.x - vec3d25.x, entry24.j.z - vec3d25.z);
         entry24.a_recovered2
            .a("fx/grave", entry24.a_recovered2.a(vec3d25.x, entry6.a_recovered1.y - 1.3F * (1.0F - amount45), vec3d25.z, amount47, 0.0F, 0.0F, 1.3500001F), entry6.xs);
         float amount48 = p(7.3999996F, 8.0F, amount32) * (1.0F - p(9.300001F, 10.0F, amount32));
         if (amount48 > 0.01F) {
            Vec3d vec3d28 = new Vec3d(
               vec3d25.x + 0.30000000000000004 * MathHelper.sin(amount32 * 1.3F),
               entry6.a_recovered1.y + 1.3500000000000003 + 0.10000000000000002 * MathHelper.sin(amount32 * 2.1F),
               vec3d25.z + 0.30000000000000004 * MathHelper.cos(amount32 * 1.1F)
            );
            entry24.d
               .add(
                  vertexConsumer11 -> {
                     EffectRenderLayers.a(
                        entry24.c,
                        vertexConsumer11,
                        entry24.b(vec3d28),
                        entry24.c(vec3d28),
                        entry24.a(vec3d28),
                        entry24.b,
                        entry24.a_recovered3,
                        0.6499999F,
                        EffectRenderLayers.c(8191944, 0.5F * amount48),
                        0,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F
                     );
                     EffectRenderLayers.a(
                        entry24.c,
                        vertexConsumer11,
                        entry24.b(vec3d28),
                        entry24.c(vec3d28),
                        entry24.a(vec3d28),
                        entry24.b,
                        entry24.a_recovered3,
                        0.17000002F,
                        EffectRenderLayers.c(16777215, 0.95F * amount48),
                        0,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F
                     );
                  }
               );
         }
      }

      return true;
   }

   private boolean f(HitEffects.Entry2 entry25, HitEffects.Entry entry7, float amount49) {
      float amount50 = 7.6F;
      float amount51 = 1.5F;
      if (amount49 > 7.6F) {
         return false;
      }

      Vec3d vec3d29 = entry7.a_recovered1.add(0.0, 7.5, 0.0);
      float amount52 = 0.0F;
      Vec3d vec3d30;
      if (amount49 < 1.6F) {
         vec3d30 = b(entry7.a_recovered1.add(entry7.f.multiply(8.0)).add(0.0, 34.0, 0.0), vec3d29, q(amount49 / 1.6F));
         amount52 = 8.0F * MathHelper.sin(amount49 * 5.0F) * (1.0F - amount49 / 1.6F);
      } else if (amount49 < 5.3F) {
         vec3d30 = vec3d29.add(0.0, 0.17999999999999997 * MathHelper.sin(amount49 * 1.7F), 0.0);
         amount52 = 3.0F * MathHelper.sin(amount49 * 1.3F);
      } else {
         float amount53 = v((amount49 - 5.3F) / 2.3F);
         vec3d30 = vec3d29.add(entry7.f.multiply(-34.0F * amount53)).add(0.0, 26.0F * amount53, 0.0);
         amount52 = -24.0F * Math.min(1.0F, (amount49 - 5.3F) * 2.0F);
      }

      entry25.a_recovered2.a("fx/ufo", entry25.a_recovered2.a(vec3d30, amount49 * 25.0F, 0.0F, amount52, 1.5F), entry7.xs);
      float amount54 = p(1.8F, 2.1F, amount49) * (1.0F - p(4.8499994F, 5.0499997F, amount49));
      if (amount54 > 0.01F) {
         Vec3d a_recovered16 = entry7.a_recovered1;
         float amount55 = (float)(vec3d30.y - 0.525 - entry7.a_recovered1.y);
         int value7 = ThemeColors.a(-8388648, 0xFF000000 | entry7.xs, 0.35F) & 16777215;
         entry25.d
            .add(
               vertexConsumer12 -> {
                  EffectRenderLayers.a(entry25.c, vertexConsumer12, entry25.b(a_recovered16), entry25.c(a_recovered16), entry25.a(a_recovered16), amount55, 1.1500001F, EffectRenderLayers.c(value7, 0.55F * amount54), amount49 * 0.05F);
                  EffectRenderLayers.a(entry25.c, vertexConsumer12, entry25.b(a_recovered16), entry25.c(a_recovered16), entry25.a(a_recovered16), amount55, 0.45F, EffectRenderLayers.c(16777215, 0.5F * amount54), amount49 * 0.05F + 0.3F);
                  EffectRenderLayers.a(
                     entry25.c, vertexConsumer12, entry25.b(a_recovered16), entry25.c(a_recovered16) + 0.05F, entry25.a(a_recovered16), 2.4F, 0.0F, EffectRenderLayers.c(value7, 0.5F * amount54), 0, 0.0F, 0.0F, 0.0F, 0.0F
                  );

                  for (int index8 = 0; index8 < 4; index8++) {
                     float amount56 = (amount49 * 0.55F + index8 / 4.0F) % 1.0F;
                     EffectRenderLayers.a(
                        entry25.c,
                        vertexConsumer12,
                        entry25.b(a_recovered16),
                        entry25.c(a_recovered16) + amount56 * amount55,
                        entry25.a(a_recovered16),
                        1.5F,
                        0.0F,
                        EffectRenderLayers.c(value7, amount54 * (1.0F - amount56) * 0.8F),
                        25,
                        0.2F,
                        0.62F,
                        0.0F,
                        0.0F
                     );
                  }
               }
            );
         int value8 = 0;

         for (int index9 = a(entry7, 14.0F * amount54, entry25.rq); value8 < index9; value8++) {
            double amount57 = entry7.d.nextDouble() * 3.1415926535897936 * 2.0;
            double amount58 = entry7.d.nextDouble() * 0.8999999999999999;
            LightCache.a(
               0,
               entry7.a_recovered1.x + Math.cos(amount57) * amount58,
               entry7.a_recovered1.y + 0.10000000000000002,
               entry7.a_recovered1.z + Math.sin(amount57) * amount58,
               0.0,
               2.3999999999999995 + entry7.d.nextDouble(),
               0.0,
               0.05F + entry7.d.nextFloat() * 0.040000003F,
               2.2F,
               value7,
               0.0F,
               0.95F,
               18
            );
         }
      }

      if (amount49 < 2.2F) {
         this.a(entry25, entry7, entry7.a_recovered1, null, 1.0F, 20.0F, 1.0F, 0.0F);
      } else if (amount49 < 4.9F) {
         float amount59 = g(p(2.2F, 4.7F, amount49));
         Vec3d vec3d31 = entry7.a();
         Vec3d vec3d32 = b(vec3d31, new Vec3d(entry7.a_recovered1.x, vec3d30.y - 0.8999999999999998, entry7.a_recovered1.z), amount59);
         float amount60 = 1.0F - 0.85F * p(4.4F, 4.9F, amount49);
         Quaternionf quaternionf3 = new Quaternionf().rotateY(-(amount49 - 2.2F) * 2.4F).rotateZ(MathHelper.sin((amount49 - 2.2F) * 1.7F) * 0.35F);
         Vec3d vec3d33 = vec3d32.subtract(a(quaternionf3, vec3d31.subtract(entry7.a_recovered1)).multiply(amount60));
         this.a(entry25, entry7, vec3d33, quaternionf3, amount60, 20.0F - 8.0F * amount59, 1.0F, 0.0F);
      } else {
         entry7.bs = true;
      }

      return true;
   }

   private boolean i(HitEffects.Entry2 entry26, HitEffects.Entry entry8, float amount61) {
      float amount62 = 6.0F;
      float amount63 = 1.5F;
      float amount64 = 1.5F;
      if (amount61 > 6.0F) {
         return false;
      }

      Vec3d vec3d34 = entry8.a_recovered1.add(0.0, 0.5499999999999999, 0.0);
      Vec3d vec3d35 = entry8.a_recovered1.add(entry8.f.multiply(26.0)).add(entry8.h.multiply(-8.0)).add(0.0, 44.0, 0.0);
      if (amount61 < 1.5F) {
         Vec3d vec3d36 = a(vec3d35, vec3d34, amount61 / 1.5F);
         entry26.a_recovered2.a("fx/meteor", entry26.a_recovered2.a(vec3d36, amount61 * 180.0F, amount61 * 420.0F, 0.0F, 1.5F), entry8.xs);
         ArrayList items = new ArrayList();

         for (int index10 = 0; index10 <= 12; index10++) {
            items.add(a(vec3d35, vec3d34, Math.max(0.0F, amount61 / 1.5F - index10 * 0.022000002F)));
         }

         entry26.d.add(vertexConsumer13 -> a(entry26, vertexConsumer13, items, 1.2F, 0.25F, 16742954, 1.0F, 0.1F, amount61 * 0.6F, 16));
         int value9 = 0;

         for (int index11 = a(entry8, 40.0F, entry26.rq); value9 < index11; value9++) {
            LightCache.a(
               value9 % 3 == 0 ? 15 : 21,
               vec3d36.x + (entry8.d.nextDouble() - 0.5) * 0.6000000000000001,
               vec3d36.y + (entry8.d.nextDouble() - 0.5) * 0.6000000000000001,
               vec3d36.z + (entry8.d.nextDouble() - 0.5) * 0.6000000000000001,
               (entry8.d.nextDouble() - 0.5) * 0.7999999999999999,
               (entry8.d.nextDouble() - 0.5) * 0.7999999999999999,
               (entry8.d.nextDouble() - 0.5) * 0.7999999999999999,
               value9 % 3 == 0 ? 0.08F : 0.45F,
               value9 % 3 == 0 ? 0.8F : 1.8F,
               value9 % 3 == 0 ? 16747066 : 2762274,
               0.0F,
               0.4F,
               16
            );
         }

         this.a(entry26, entry8, entry8.a_recovered1, null, 1.0F, 20.0F, 1.0F, 0.0F);
         return true;
      } else {
         float amount65 = amount61 - 1.5F;
         if (entry8.a(1)) {
            entry8.bs = true;
            a(entry8, vec3d34, 1.4F);

            for (int index12 = 0; index12 < 26; index12++) {
               double amount66 = entry8.d.nextDouble() * 3.1415926535897936 * 2.0;
               double amount67 = 2.0 + entry8.d.nextDouble() * 4.0;
               LightCache.a(
                  29,
                  vec3d34.x,
                  vec3d34.y,
                  vec3d34.z,
                  Math.cos(amount66) * amount67,
                  4.0 + entry8.d.nextDouble() * 5.0,
                  Math.sin(amount66) * amount67,
                  0.059999995F + entry8.d.nextFloat() * 0.06999999F,
                  2.2F,
                  entry8.d.nextBoolean() ? 5916210 : 7236198,
                  16.0F,
                  0.8F,
                  1
               );
            }
         }

         Vec3d a_recovered17 = entry8.a_recovered1;
         if (amount65 < 1.0F) {
            entry26.d
               .add(
                  vertexConsumer14 -> EffectRenderLayers.a(
                     entry26.c,
                     vertexConsumer14,
                     entry26.b(a_recovered17),
                     entry26.c(a_recovered17) + 0.059999995F,
                     entry26.a(a_recovered17),
                     6.5F,
                     0.0F,
                     EffectRenderLayers.c(16763024, 0.9F),
                     25,
                     0.6F,
                     amount65,
                     0.0F,
                     0.0F
                  )
               );
         }

         entry26.be
            .add(
               vertexConsumer15 -> EffectRenderLayers.a(
                  entry26.c,
                  vertexConsumer15,
                  entry26.b(a_recovered17),
                  entry26.c(a_recovered17) + 0.03F,
                  entry26.a(a_recovered17),
                  2.6F,
                  1.3F,
                  EffectRenderLayers.c(16777215, 1.0F),
                  28,
                  0.6100001F,
                  Math.min(1.0F, amount65 / 4.5F),
                  0.0F,
                  0.0F
               )
            );
         float amount68 = 0.45F + 0.9F * p(4.8F, 6.0F, amount61);
         entry26.a_recovered2
            .a(
               "fx/meteor",
               entry26.a_recovered2.a(entry8.a_recovered1.x, entry8.a_recovered1.y + 0.30000000000000004 - amount68, entry8.a_recovered1.z, 30.0F, 50.0F, 0.0F, 1.5F),
               entry8.xs
            );
         float amount69 = 1.0F - p(0.3F, 4.2000003F, amount65);
         if (amount69 > 0.01F) {
            Vec3d vec3d37 = new Vec3d(entry8.a_recovered1.x, entry8.a_recovered1.y + 0.44999999999999996 - amount68, entry8.a_recovered1.z);
            Vec3d a_recovered18 = entry8.a_recovered1;
            int value10 = ThemeColors.a(-46566, -16272, amount69) & 16777215;
            entry26.d
               .add(
                  vertexConsumer16 -> {
                     EffectRenderLayers.a(
                        entry26.c,
                        vertexConsumer16,
                        entry26.b(vec3d37),
                        entry26.c(vec3d37),
                        entry26.a(vec3d37),
                        entry26.b,
                        entry26.a_recovered3,
                        1.4F,
                        EffectRenderLayers.c(value10, 0.55F * amount69),
                        0,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F
                     );
                     EffectRenderLayers.a(
                        entry26.c,
                        vertexConsumer16,
                        entry26.b(a_recovered18),
                        entry26.c(a_recovered18) + 0.06999999F,
                        entry26.a(a_recovered18),
                        2.8000002F,
                        0.0F,
                        EffectRenderLayers.c(value10, 0.4F * amount69),
                        0,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F
                     );
                  }
               );
         }

         a(entry26, vec3d34, amount65, 0.3F, 4.4F, 16771264);
         if (amount65 < 3.8F) {
            int value11 = 0;

            for (int index13 = a(entry8, 6.0F, entry26.rq); value11 < index13; value11++) {
               LightCache.a(
                  21,
                  entry8.a_recovered1.x + (entry8.d.nextDouble() - 0.5),
                  entry8.a_recovered1.y + 0.4000000000000001,
                  entry8.a_recovered1.z + (entry8.d.nextDouble() - 0.5),
                  0.0,
                  0.8999999999999999 + entry8.d.nextDouble() * 0.5,
                  0.0,
                  0.4F + entry8.d.nextFloat() * 0.3F,
                  2.4F,
                  2762274,
                  -0.14999999F,
                  0.5F,
                  20
               );
            }
         }

         return true;
      }
   }

   private boolean j(HitEffects.Entry2 entry27, HitEffects.Entry entry9, float amount70) {
      float amount71 = 7.2F;
      float amount72 = 1.3F;
      float amount73 = 3.046875F;
      float amount74 = 4.4F;
      if (amount70 > 7.2F) {
         return false;
      }

      if (amount70 < 4.4F) {
         float amount75;
         if (amount70 < 0.7F) {
            amount75 = (float)(entry9.a_recovered1.y - 3.046875 - 0.2 + 3.1468750000000005 * q(amount70 / 0.7F));
         } else if (amount70 < 1.7F) {
            amount75 = (float)entry9.a_recovered1.y - 0.1F;
         } else {
            float amount76 = amount70 - 1.7F;
            amount75 = (float)entry9.a_recovered1.y - 0.1F + 4.25F * amount76 * amount76;
         }

         float amount77 = amount70 > 0.9F && amount70 < 2.2F ? 0.034999996F : 0.0F;
         Vec3d vec3d38 = new Vec3d(entry9.a_recovered1.x + (entry9.d.nextFloat() - 0.5F) * amount77, amount75, entry9.a_recovered1.z + (entry9.d.nextFloat() - 0.5F) * amount77);
         float amount78 = amount70 > 1.7F ? (amount70 - 1.7F) * 90.0F : 0.0F;
         entry27.a_recovered2.a("fx/rocket", entry27.a_recovered2.a(vec3d38, amount78, 0.0F, 0.0F, 1.3F), entry9.xs);
         if (entry9.a(1)) {
            for (int index14 = 0; index14 < 16; index14++) {
               double amount79 = entry9.d.nextDouble() * 3.1415926535897936 * 2.0;
               LightCache.a(
                  29,
                  entry9.a_recovered1.x,
                  entry9.a_recovered1.y + 0.10000000000000002,
                  entry9.a_recovered1.z,
                  Math.cos(amount79) * 2.0,
                  3.0 + entry9.d.nextDouble() * 3.0,
                  Math.sin(amount79) * 2.0,
                  0.05F + entry9.d.nextFloat() * 0.05F,
                  1.3F,
                  5916210,
                  14.0F,
                  0.7F,
                  1
               );
            }
         }

         float amount80 = p(0.2F, 0.75F, amount70);
         Vec3d vec3d39 = vec3d38.add(0.0, 3.046875, 0.0);
         this.a(entry27, entry9, b(entry9.a_recovered1, vec3d39, q(amount80)), null, 1.0F, 20.0F * (1.0F - amount80), 1.0F, amount70 > 1.7F ? 1.0F : 0.0F);
         if (amount70 > 0.8F) {
            float amount81 = p(0.8F, 1.1F, amount70);
            Vec3d vec3d40 = vec3d38;
            entry27.d
               .add(
                  vertexConsumer17 -> {
                     EffectRenderLayers.b(
                        entry27.c,
                        vertexConsumer17,
                        entry27.b(vec3d40),
                        entry27.c(vec3d40),
                        entry27.a(vec3d40),
                        0.7149999F,
                        -2.3400002F * amount81,
                        EffectRenderLayers.c(16751162, 1.0F),
                        20,
                        amount70 * 0.9F,
                        0.35F,
                        0.0F,
                        0.0F
                     );
                     EffectRenderLayers.b(
                        entry27.c,
                        vertexConsumer17,
                        entry27.b(vec3d40),
                        entry27.c(vec3d40),
                        entry27.a(vec3d40),
                        0.39F,
                        -1.56F * amount81,
                        EffectRenderLayers.c(16773312, 1.0F),
                        20,
                        amount70 * 1.3F + 0.5F,
                        0.3F,
                        0.0F,
                        0.0F
                     );
                  }
               );
            float amount82 = 1.0F - p(1.7F, 2.8000002F, amount70);
            Vec3d a_recovered19 = entry9.a_recovered1;
            entry27.d
               .add(
                  vertexConsumer18 -> {
                     EffectRenderLayers.a(
                        entry27.c,
                        vertexConsumer18,
                        entry27.b(vec3d40),
                        entry27.c(vec3d40) - 0.39F,
                        entry27.a(vec3d40),
                        entry27.b,
                        entry27.a_recovered3,
                        1.3F * amount81,
                        EffectRenderLayers.c(16756832, 0.6F * amount81),
                        0,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F
                     );
                     if (amount82 > 0.01F) {
                        EffectRenderLayers.a(
                           entry27.c,
                           vertexConsumer18,
                           entry27.b(a_recovered19),
                           entry27.c(a_recovered19) + 0.059999995F,
                           entry27.a(a_recovered19),
                           3.6F,
                           0.0F,
                           EffectRenderLayers.c(16751162, 0.5F * amount81 * amount82),
                           0,
                           0.0F,
                           0.0F,
                           0.0F,
                           0.0F
                        );
                     }
                  }
               );
            boolean enabled2 = amount70 < 2.4F;
            int value12 = 0;

            for (int index15 = a(entry9, enabled2 ? 40.0F : 22.0F, entry27.rq); value12 < index15; value12++) {
               double amount83 = entry9.d.nextDouble() * 3.1415926535897936 * 2.0;
               double amount84 = enabled2 ? 3.5 : 0.6000000000000001;
               LightCache.a(
                  21,
                  vec3d40.x,
                  vec3d40.y - 0.2,
                  vec3d40.z,
                  Math.cos(amount83) * amount84,
                  enabled2 ? 0.30000000000000004 : -0.5,
                  Math.sin(amount83) * amount84,
                  0.55F + entry9.d.nextFloat() * 0.4F,
                  2.6F,
                  15263978,
                  -0.10000001F,
                  0.35F,
                  16
               );
            }
         }

         return true;
      } else {
         if (entry9.a(2)) {
            entry9.bs = true;
            float amount85 = 2.7F;
            Vec3d vec3d41 = new Vec3d(entry9.a_recovered1.x, entry9.a_recovered1.y - 0.10000000000000002 + 4.25 * amount85 * amount85 + 1.828125, entry9.a_recovered1.z);
            a(entry9, vec3d41, entry9.xs, 1.0F);
         }

         if (amount70 < 4.8F) {
            float amount86 = 2.7F;
            float amount87 = (amount70 - 4.4F) / 0.4F;
            Vec3d vec3d42 = new Vec3d(entry9.a_recovered1.x, entry9.a_recovered1.y - 0.10000000000000002 + 4.25 * amount86 * amount86 + 1.828125, entry9.a_recovered1.z);
            entry27.d
               .add(
                  vertexConsumer19 -> EffectRenderLayers.a(
                     entry27.c,
                     vertexConsumer19,
                     entry27.b(vec3d42),
                     entry27.c(vec3d42),
                     entry27.a(vec3d42),
                     entry27.b,
                     entry27.a_recovered3,
                     6.0F * (0.6F + 0.4F * amount87),
                     EffectRenderLayers.c(entry9.xs, 0.8F * (1.0F - amount87)),
                     0,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  )
               );
         }

         if (amount70 > 4.9500003F && entry9.a(4)) {
            float amount88 = 2.7F;
            Vec3d vec3d43 = new Vec3d(entry9.a_recovered1.x, entry9.a_recovered1.y - 0.10000000000000002 + 4.25 * amount88 * amount88 + 1.828125, entry9.a_recovered1.z)
               .add(entry9.f.multiply(2.5))
               .add(0.0, 2.0, 0.0);
            a(entry9, vec3d43, ThemeColors.a(0xFF000000 | entry9.xs, -1, 0.6F) & 16777215, 0.7F);
         }

         return true;
      }
   }

   private boolean a(HitEffects.Entry2 entry28, HitEffects.Entry entry10, float amount89) {
      float amount90 = 5.8F;
      if (amount89 > 5.8F) {
         return false;
      }

      Vec3d vec3d44 = entry10.a_recovered1.add(0.0, entry10.kt + 1.8999999999999997, 0.0);
      float amount91 = p(0.0F, 0.8F, amount89) * (1.0F - p(4.0F, 4.6F, amount89));
      if (amount91 > 0.01F) {
         entry28.be
            .add(
               vertexConsumer20 -> {
                  EffectRenderLayers.a(
                     entry28.c,
                     vertexConsumer20,
                     entry28.b(vec3d44),
                     entry28.c(vec3d44),
                     entry28.a(vec3d44),
                     3.2F * amount91,
                     amount89 * 1.7F,
                     EffectRenderLayers.c(entry10.xs, 1.0F),
                     24,
                     amount89 * 0.12F,
                     1.0F,
                     0.0F,
                     0.0F
                  );
                  EffectRenderLayers.a(
                     entry28.c,
                     vertexConsumer20,
                     entry28.b(vec3d44),
                     entry28.c(vec3d44),
                     entry28.a(vec3d44),
                     entry28.b,
                     entry28.a_recovered3,
                     1.6F,
                     EffectRenderLayers.c(entry10.xs, 1.0F),
                     24,
                     amount89 * 0.2F,
                     amount91,
                     1.0F,
                     0.0F
                  );
               }
            );
         entry28.d
            .add(
               vertexConsumer21 -> {
                  for (int index16 = 0; index16 < 28; index16++) {
                     float amount92 = (amount89 * (0.35F + index16 % 5 * 0.059999995F) + index16 * 0.13700001F) % 1.0F;
                     float amount93 = (1.0F - amount92) * (2.6F + index16 % 3 * 0.6F) + 0.15F;
                     float amount94 = index16 * 2.3999603F + amount92 * (5.0F + index16 % 4) * 3.1415925F;
                     float amount95 = entry28.b(vec3d44) + amount93 * MathHelper.cos(amount94);
                     float amount96 = entry28.c(vec3d44) + (index16 % 2 == 0 ? 1 : -1) * amount93 * 0.12F;
                     float amount97 = entry28.a(vec3d44) + amount93 * MathHelper.sin(amount94);
                     int value13 = index16 % 3 == 0 ? 16777215 : entry10.xs;
                     EffectRenderLayers.a(
                        entry28.c,
                        vertexConsumer21,
                        amount95,
                        amount96,
                        amount97,
                        entry28.b,
                        entry28.a_recovered3,
                        0.06999999F,
                        EffectRenderLayers.c(value13, amount91 * amount92 * 0.9F),
                        0,
                        amount92,
                        0.0F,
                        0.0F,
                        0.0F
                     );
                  }
               }
            );
         int value14 = 0;

         for (int index17 = a(entry10, 10.0F * amount91, entry28.rq); value14 < index17; value14++) {
            double amount98 = entry10.d.nextDouble() * 3.1415926535897936 * 2.0;
            double amount99 = 1.2000000000000002 + entry10.d.nextDouble() * 2.1999999999999997;
            Vec3d vec3d45 = entry10.a_recovered1.add(Math.cos(amount98) * amount99, 0.10000000000000002, Math.sin(amount98) * amount99);
            Vec3d vec3d46 = vec3d44.subtract(vec3d45).normalize().multiply(3.0);
            LightCache.a(29, vec3d45.x, vec3d45.y, vec3d45.z, vec3d46.x, vec3d46.y, vec3d46.z, 0.03F + entry10.d.nextFloat() * 0.03F, 0.9F, 5916210, 0.0F, 0.95F, 8);
         }
      }

      if (amount89 < 0.6F) {
         this.a(entry28, entry10, entry10.a_recovered1, null, 1.0F, 20.0F, 1.0F, 0.0F);
      } else if (amount89 < 3.95F) {
         float amount100 = (float)Math.pow(p(0.6F, 3.9F, amount89), 1.6000000238418577);
         float amount101 = 1.0F + 2.4F * amount100;
         float amount102 = 1.0F - 0.7200001F * amount100;
         float amount103 = 1.0F - p(3.3000002F, 3.95F, amount89);
         Vec3d vec3d47 = b(entry10.a_recovered1, vec3d44.add(0.0, -0.19999999999999998, 0.0), amount100);
         Quaternionf quaternionf4 = new Quaternionf().rotateY((amount89 - 0.6F) * (2.0F + 9.0F * amount100));
         this.a(
            entry28,
            entry10,
            vec3d47.add(0.0, -entry10.kt * amount101 * amount103 * 0.5 * amount100, 0.0),
            quaternionf4,
            20.0F * (1.0F - p(0.6F, 1.3F, amount89)),
            1.0F - 0.7F * amount100,
            0.8F,
            amount102 * amount103,
            amount101 * amount103,
            amount102 * amount103
         );
      } else {
         entry10.bs = true;
      }

      if (amount89 > 4.6F && entry10.a(1)) {
         for (int index18 = 0; index18 < 30; index18++) {
            double amount104 = entry10.d.nextDouble() * 3.1415926535897936 * 2.0;
            double amount105 = (entry10.d.nextDouble() - 0.5) * 3.1415926535897936;
            LightCache.a(
               3,
               vec3d44.x,
               vec3d44.y,
               vec3d44.z,
               Math.cos(amount104) * Math.cos(amount105) * 7.0,
               Math.sin(amount105) * 7.0,
               Math.sin(amount104) * Math.cos(amount105) * 7.0,
               0.12F,
               0.7F,
               entry10.d.nextBoolean() ? 16777215 : entry10.xs,
               0.0F,
               0.3F,
               10
            );
         }
      }

      if (amount89 > 4.6F && amount89 < 5.5F && entry28.a(vec3d44, 2.5)) {
         float amount106 = (amount89 - 4.6F) / 0.9F;
         entry28.d
            .add(
               vertexConsumer22 -> {
                  EffectRenderLayers.a(
                     entry28.c,
                     vertexConsumer22,
                     entry28.b(vec3d44),
                     entry28.c(vec3d44),
                     entry28.a(vec3d44),
                     entry28.b,
                     entry28.a_recovered3,
                     4.5F,
                     EffectRenderLayers.c(entry10.xs, 1.0F),
                     25,
                     0.4F,
                     amount106,
                     0.0F,
                     0.0F
                  );
                  EffectRenderLayers.a(
                     entry28.c,
                     vertexConsumer22,
                     entry28.b(vec3d44),
                     entry28.c(vec3d44),
                     entry28.a(vec3d44),
                     entry28.b,
                     entry28.a_recovered3,
                     1.6F * (1.0F - amount106),
                     EffectRenderLayers.c(16777215, 1.0F - amount106),
                     0,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  );
               }
            );
      }

      return true;
   }

   private boolean c(HitEffects.Entry2 entry29, HitEffects.Entry entry11, float amount107) {
      float amount108 = 5.6F;
      float amount109 = 0.8F;
      if (amount107 > 5.6F) {
         return false;
      }

      Vec3d vec3d48 = entry11.a_recovered1.add(0.0, 14.0, 0.0);
      if (entry11.a(1)) {
         for (int index19 = 0; index19 < 16; index19++) {
            double amount110 = entry11.d.nextDouble() * 3.1415926535897936 * 2.0;
            double amount111 = entry11.d.nextDouble() * 3.5;
            LightCache.a(
               21,
               vec3d48.x + Math.cos(amount110) * amount111,
               vec3d48.y + (entry11.d.nextDouble() - 0.5) * 1.5,
               vec3d48.z + Math.sin(amount110) * amount111,
               (entry11.d.nextDouble() - 0.5) * 0.30000000000000004,
               0.0,
               (entry11.d.nextDouble() - 0.5) * 0.30000000000000004,
               1.6F + entry11.d.nextFloat(),
               4.5F,
               3421756,
               0.0F,
               0.6F,
               16
            );
         }
      }

      if (amount107 < 3.5F && entry11.d.nextFloat() < entry29.rq * 6.0F) {
         Vec3d vec3d49 = vec3d48.add((entry11.d.nextDouble() - 0.5) * 5.0, (entry11.d.nextDouble() - 0.5) * 1.2000000000000002, (entry11.d.nextDouble() - 0.5) * 5.0);
         LightCache.a(0, vec3d49.x, vec3d49.y, vec3d49.z, 0.0, 0.0, 0.0, 1.4F, 0.15F, 14543103, 0.0F, 0.0F, 0);
      }

      Vec3d vec3d50 = entry11.a_recovered1.add(0.0, entry11.kt * 0.4000000000000001, 0.0);
      if (amount107 >= 0.8F && amount107 < 1.3F) {
         long timestamp2 = System.nanoTime();
         if (timestamp2 - entry11.ez > 60000000L || entry11.a_recovered2[0] == null) {
            entry11.ez = timestamp2;

            for (int index20 = 0; index20 < entry11.a_recovered2.length; index20++) {
               float amount112 = (float)index20 / (entry11.a_recovered2.length - 1);
               float amount113 = index20 != 0 && index20 != entry11.a_recovered2.length - 1 ? 1.1F * MathHelper.sin(amount112 * 3.1415925F) : 0.0F;
               entry11.a_recovered2[index20] = b(vec3d48, vec3d50, amount112).add((entry11.d.nextDouble() - 0.5) * amount113, 0.0, (entry11.d.nextDouble() - 0.5) * amount113);
            }
         }

         List items2 = List.of(entry11.a_recovered2);
         float amount114 = 0.7F + 0.3F * entry11.d.nextFloat();
         entry29.d.add(vertexConsumer23 -> {
            a(entry29, vertexConsumer23, items2, 0.9F, 0.9F, entry11.xs, 0.35F * amount114, 0.35F * amount114, amount107, 9);
            a(entry29, vertexConsumer23, items2, 0.21999998F, 0.21999998F, 16777215, amount114, amount114, amount107, 9);
         });
         if (entry11.a(2)) {
            for (int index21 = 0; index21 < 34; index21++) {
               double amount115 = entry11.d.nextDouble() * 3.1415926535897936 * 2.0;
               LightCache.a(
                  1,
                  vec3d50.x,
                  vec3d50.y,
                  vec3d50.z,
                  Math.cos(amount115) * (3.0 + entry11.d.nextDouble() * 5.0),
                  2.0 + entry11.d.nextDouble() * 5.0,
                  Math.sin(amount115) * (3.0 + entry11.d.nextDouble() * 5.0),
                  0.089999996F,
                  0.5F + entry11.d.nextFloat() * 0.4F,
                  entry11.d.nextBoolean() ? 16777215 : entry11.xs,
                  14.0F,
                  0.5F,
                  1
               );
            }
         }

         if (amount107 < 1.05F && entry29.a(vec3d50, 3.0)) {
            float amount116 = (amount107 - 0.8F) / 0.25F;
            entry29.d
               .add(
                  vertexConsumer24 -> EffectRenderLayers.a(
                     entry29.c,
                     vertexConsumer24,
                     entry29.b(vec3d50),
                     entry29.c(vec3d50),
                     entry29.a(vec3d50),
                     entry29.b,
                     entry29.a_recovered3,
                     3.2F * (1.0F - amount116 * 0.5F),
                     EffectRenderLayers.c(15660287, 1.0F - amount116),
                     0,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  )
               );
         }
      }

      Vec3d a_recovered110 = entry11.a_recovered1;
      if (amount107 > 0.8F && amount107 < 1.6F) {
         float amount117 = (amount107 - 0.8F) / 0.8F;
         entry29.d
            .add(
               vertexConsumer25 -> EffectRenderLayers.a(
                  entry29.c, vertexConsumer25, entry29.b(a_recovered110), entry29.c(a_recovered110) + 0.059999995F, entry29.a(a_recovered110), 4.0F, 0.0F, EffectRenderLayers.c(entry11.xs, 1.0F), 25, 0.2F, amount117, 0.0F, 0.0F
               )
            );
      }

      if (amount107 < 0.8F) {
         this.a(entry29, entry11, entry11.a_recovered1, null, 1.0F, 20.0F, 1.0F, 0.0F);
      } else if (amount107 < 4.7F) {
         float amount118 = p(2.7F, 4.6F, amount107);
         this.a(entry29, entry11, entry11.a_recovered1.add(0.0, -0.25 * amount118, 0.0), null, 20.0F, 0.02F, 0.0F, 1.0F, 1.0F - 0.85F * amount118, 1.0F);
         Vec3d vec3d51 = entry11.a();
         int value15 = 0;

         for (int index22 = a(entry11, amount118 > 0.0F ? 26.0F : 5.0F, entry29.rq); value15 < index22; value15++) {
            boolean enabled3 = amount118 > 0.0F && entry11.d.nextBoolean();
            LightCache.a(
               enabled3 ? 29 : 21,
               vec3d51.x + (entry11.d.nextDouble() - 0.5) * entry11.kt * 0.8999999999999999,
               vec3d51.y,
               vec3d51.z + (entry11.d.nextDouble() - 0.5) * 0.5,
               entry11.f.x * 1.6000000000000003 + (entry11.d.nextDouble() - 0.5) * 0.4000000000000001,
               enabled3 ? 0.6000000000000001 : 0.6999999999999998,
               entry11.f.z * 1.6000000000000003 + (entry11.d.nextDouble() - 0.5) * 0.4000000000000001,
               enabled3 ? 0.03F : 0.3F,
               enabled3 ? 1.6F : 2.0F,
               enabled3 ? 3815478 : 2762274,
               enabled3 ? 1.5F : -0.10000001F,
               0.6F,
               enabled3 ? 0 : 16
            );
         }

         if (amount107 < 3.4F && entry11.d.nextFloat() < entry29.rq * 12.0F) {
            LightCache.a(
               15,
               vec3d51.x + (entry11.d.nextDouble() - 0.5) * entry11.kt * 0.7999999999999999,
               vec3d51.y + 0.10000000000000002,
               vec3d51.z + (entry11.d.nextDouble() - 0.5) * 0.4000000000000001,
               0.0,
               0.5,
               0.0,
               0.059999995F,
               0.9F,
               16747066,
               -0.29999998F,
               0.6F,
               2
            );
         }
      } else {
         entry11.bs = true;
      }

      entry29.be
         .add(
            vertexConsumer26 -> EffectRenderLayers.a(
               entry29.c,
               vertexConsumer26,
               entry29.b(a_recovered110),
               entry29.c(a_recovered110) + 0.03F,
               entry29.a(a_recovered110),
               1.6F,
               2.1F,
               EffectRenderLayers.c(16777215, 1.0F),
               28,
               0.83000004F,
               Math.max(0.0F, Math.min(1.0F, (amount107 - 0.8F) / 4.799999F)),
               0.0F,
               0.0F
            )
         );
      return true;
   }

   private boolean g(HitEffects.Entry2 entry210, HitEffects.Entry entry12, float amount119) {
      float amount120 = 6.6F;
      float amount121 = 1.3F;
      if (amount119 > 6.6F) {
         return false;
      }

      double amount122 = entry12.a_recovered1.y;
      float amount123 = 0.0F;
      Vec3d vec3d52;
      float amount124;
      float amount125;
      if (amount119 < 1.9F) {
         float amount126 = amount119 / 1.9F;
         float amount127 = 7.8539824F * amount126;
         float amount128 = 3.4F - 1.7F * amount126;
         vec3d52 = new Vec3d(entry12.a_recovered1.x + amount128 * MathHelper.cos(amount127), amount122 - 0.95, entry12.a_recovered1.z + amount128 * MathHelper.sin(amount127));
         amount124 = EffectTransforms.a(-MathHelper.sin(amount127), MathHelper.cos(amount127));
         amount125 = 0.0F;
         int value16 = 0;

         for (int index23 = a(entry12, 30.0F, entry210.rq); value16 < index23; value16++) {
            double amount129 = entry12.d.nextDouble() * 0.6000000000000001;
            LightCache.a(
               value16 % 3 == 0 ? 21 : 29,
               vec3d52.x + MathHelper.sin(amount127) * amount129,
               amount122 + 0.07999999999999999,
               vec3d52.z - MathHelper.cos(amount127) * amount129,
               (entry12.d.nextDouble() - 0.5) * 1.5,
               1.2000000000000002 + entry12.d.nextDouble() * 1.6000000000000003,
               (entry12.d.nextDouble() - 0.5) * 1.5,
               value16 % 3 == 0 ? 0.3F : 0.040000003F + entry12.d.nextFloat() * 0.03F,
               value16 % 3 == 0 ? 1.1F : 0.9F,
               value16 % 3 == 0 ? 12102288 : 5916210,
               value16 % 3 == 0 ? 0.0F : 12.0F,
               0.6F,
               value16 % 3 == 0 ? 16 : 1
            );
         }
      } else if (amount119 < 2.1F) {
         vec3d52 = new Vec3d(entry12.a_recovered1.x, amount122 - 4.6000000000000005, entry12.a_recovered1.z);
         amount124 = 0.0F;
         amount125 = -90.0F;
      } else if (amount119 < 2.85F) {
         float amount130 = q(p(2.1F, 2.7F, amount119));
         vec3d52 = new Vec3d(entry12.a_recovered1.x, amount122 - 4.6000000000000005 + 4.3999999999999995 * amount130, entry12.a_recovered1.z);
         amount124 = EffectTransforms.a(entry12.h.x, entry12.h.z);
         amount125 = -90.0F;
         amount123 = 55.0F * p(2.1F, 2.4F, amount119) * (1.0F - p(2.7F, 2.82F, amount119));
         if (entry12.a(1)) {
            for (int index24 = 0; index24 < 40; index24++) {
               double amount131 = entry12.d.nextDouble() * 3.1415926535897936 * 2.0;
               double amount132 = 1.0 + entry12.d.nextDouble() * 3.0;
               LightCache.a(
                  index24 % 4 == 0 ? 21 : 29,
                  entry12.a_recovered1.x,
                  amount122 + 0.10000000000000002,
                  entry12.a_recovered1.z,
                  Math.cos(amount131) * amount132,
                  3.0 + entry12.d.nextDouble() * 4.0,
                  Math.sin(amount131) * amount132,
                  index24 % 4 == 0 ? 0.5F : 0.05F + entry12.d.nextFloat() * 0.05F,
                  1.5F,
                  index24 % 4 == 0 ? 12102288 : 5916210,
                  index24 % 4 == 0 ? 0.0F : 14.0F,
                  0.7F,
                  index24 % 4 == 0 ? 16 : 1
               );
            }
         }
      } else {
         float amount133 = p(2.85F, 4.1000004F, amount119);
         Vec3d vec3d53 = new Vec3d(entry12.a_recovered1.x, amount122 - 0.2, entry12.a_recovered1.z);
         vec3d52 = vec3d53.add(entry12.h.multiply(3.1999999999999997 * amount133))
            .add(0.0, 2.3999999999999995 * MathHelper.sin(amount133 * 3.1415925F) - 4.6000000000000005 * amount133 * amount133, 0.0);
         amount124 = EffectTransforms.a(entry12.h.x, entry12.h.z);
         amount125 = -90.0F + 190.0F * amount133;
         if (amount119 > 3.9F && entry12.a(2)) {
            Vec3d vec3d54 = entry12.a_recovered1.add(entry12.h.multiply(3.1999999999999997));

            for (int index25 = 0; index25 < 30; index25++) {
               double amount134 = entry12.d.nextDouble() * 3.1415926535897936 * 2.0;
               double amount135 = 1.0 + entry12.d.nextDouble() * 2.5;
               LightCache.a(
                  index25 % 4 == 0 ? 21 : 29,
                  vec3d54.x,
                  amount122 + 0.10000000000000002,
                  vec3d54.z,
                  Math.cos(amount134) * amount135,
                  2.5 + entry12.d.nextDouble() * 3.0,
                  Math.sin(amount134) * amount135,
                  index25 % 4 == 0 ? 0.45F : 0.05F,
                  1.3F,
                  index25 % 4 == 0 ? 12102288 : 5916210,
                  index25 % 4 == 0 ? 0.0F : 14.0F,
                  0.7F,
                  index25 % 4 == 0 ? 16 : 1
               );
            }
         }
      }

      if (amount119 < 4.6F) {
         MatrixStack matrices2 = entry210.a_recovered2.a(vec3d52, amount124, amount125, 0.0F, 1.3F);
         entry210.a_recovered2.a("fx/shark", matrices2, entry12.xs);
         matrices2.translate(0.0F, -0.13812502F, 1.0956249F);
         matrices2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(amount123));
         entry210.a_recovered2.a("fx/shark_jaw", matrices2, entry12.xs);
      }

      if (amount119 < 2.3F) {
         this.a(entry210, entry12, entry12.a_recovered1, null, 1.0F, 20.0F, 1.0F, 0.0F);
      } else if (amount119 < 2.82F) {
         float amount136 = p(2.3F, 2.75F, amount119);
         this.a(entry210, entry12, entry12.a_recovered1.add(0.0, 2.5999999999999996 * amount136, 0.0), null, 1.0F, 20.0F * (1.0F - amount136), 1.0F, 1.0F);
      } else {
         entry12.bs = true;
      }

      Vec3d a_recovered111 = entry12.a_recovered1;
      Vec3d vec3d55 = entry12.a_recovered1.add(entry12.h.multiply(3.1999999999999997));

      for (float amount137 : new float[]{2.1F, 4.0F}) {
         if (amount119 > amount137 && amount119 < amount137 + 1.6F) {
            float amount138 = (amount119 - amount137) / 1.6F;
            Vec3d vec3d56 = amount137 < 3.0F ? a_recovered111 : vec3d55;
            entry210.be
               .add(
                  vertexConsumer27 -> EffectRenderLayers.a(
                     entry210.c,
                     vertexConsumer27,
                     entry210.b(vec3d56),
                     entry210.c(vec3d56) + 0.05F,
                     entry210.a(vec3d56),
                     3.4F,
                     0.0F,
                     EffectRenderLayers.c(16777215, 1.0F),
                     28,
                     0.20999998F + amount137,
                     0.4F + amount138 * 0.6F,
                     0.0F,
                     0.0F
                  )
               );
         }

         if (amount119 > amount137 && amount119 < amount137 + 0.7F) {
            float amount139 = (amount119 - amount137) / 0.7F;
            Vec3d vec3d57 = amount137 < 3.0F ? a_recovered111 : vec3d55;
            entry210.d
               .add(
                  vertexConsumer28 -> EffectRenderLayers.a(
                     entry210.c,
                     vertexConsumer28,
                     entry210.b(vec3d57),
                     entry210.c(vec3d57) + 0.06999999F,
                     entry210.a(vec3d57),
                     4.2000003F,
                     0.0F,
                     EffectRenderLayers.c(entry12.xs, 0.85F),
                     25,
                     0.3F + amount137,
                     amount139,
                     0.0F,
                     0.0F
                  )
               );
         }
      }

      return true;
   }

   private boolean e(HitEffects.Entry2 entry211, HitEffects.Entry entry13, float amount140) {
      float amount141 = 7.2F;
      float amount142 = 1.6F;
      if (amount140 > 7.2F) {
         return false;
      }

      Vec3d vec3d58 = entry13.a();
      Vec3d vec3d59 = new Vec3d(vec3d58.x, entry13.a_recovered1.y + 0.2 + 1.1000000163912775, vec3d58.z);
      float amount143 = 0.0F;
      Vec3d vec3d60;
      float amount144;
      if (amount140 < 1.4F) {
         vec3d60 = b(vec3d59.add(0.0, 24.0, 0.0), vec3d59.add(0.0, 1.2000000000000002, 0.0), q(amount140 / 1.4F));
         amount144 = 42.0F;
      } else if (amount140 < 1.9F) {
         vec3d60 = b(vec3d59.add(0.0, 1.2000000000000002, 0.0), vec3d59, p(1.4F, 1.9F, amount140));
         amount144 = 42.0F;
      } else if (amount140 < 2.3F) {
         vec3d60 = vec3d59;
         amount144 = 42.0F - 34.0F * p(1.9F, 2.25F, amount140);
      } else {
         amount144 = 8.0F;
         float amount145 = amount140 < 2.7F ? 0.0F : 34.0F * v(p(2.7F, 6.8999996F, amount140));
         float amount146 = amount140 > 3.6F && amount140 < 3.9F ? -0.59999996F * MathHelper.sin((amount140 - 3.6F) / 0.3F * 3.1415925F) : 0.0F;
         vec3d60 = vec3d59.add(0.0, amount145 + amount146 * 0.2F, 0.0);
         amount143 = amount140 < 2.7F ? 7.0F * MathHelper.sin((amount140 - 2.3F) * 30.0F) : 4.0F * MathHelper.sin(amount140 * 3.0F);
      }

      if (amount140 > 2.15F && entry13.a(1)) {
         for (int index26 = 0; index26 < 20; index26++) {
            double amount147 = entry13.d.nextDouble() * 3.1415926535897936 * 2.0;
            double amount148 = entry13.d.nextDouble() * 0.7999999999999999;
            LightCache.a(
               3,
               vec3d60.x,
               vec3d60.y - 0.4000000000000001,
               vec3d60.z,
               Math.cos(amount147) * 3.0 * Math.cos(amount148),
               2.0 + Math.sin(amount148) * 3.0,
               Math.sin(amount147) * 3.0 * Math.cos(amount148),
               0.1F,
               0.8F,
               index26 % 2 == 0 ? 16769658 : entry13.xs,
               3.0F,
               0.4F,
               10
            );
         }
      }

      float amount149 = EffectTransforms.a(entry13.h.x, entry13.h.z);
      MatrixStack matrices3 = entry211.a_recovered2.a(vec3d60, amount149, 0.0F, amount143, 1.6F);
      entry211.a_recovered2.a("fx/claw_hub", matrices3, entry13.xs);

      for (int index27 = 0; index27 < 3; index27++) {
         matrices3.push();
         matrices3.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(index27 * 120.0F));
         matrices3.translate(0.1875F, -0.45000002F, 0.0F);
         matrices3.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(amount144));
         entry211.a_recovered2.a("fx/claw_finger", matrices3, entry13.xs);
         matrices3.pop();
      }

      float amount150 = 0.53999996F;
      float amount151 = 0.36F;
      Vec3d vec3d61 = vec3d60;
      entry211.d
         .add(
            vertexConsumer29 -> {
               for (int index28 = 0; index28 < 12; index28++) {
                  float amount152 = index28 * 6.283186F / 12.0F + amount149 * 0.017453294F;
                  float amount153 = ((index28 - amount140 * 10.0F) % 12.0F + 12.0F) % 12.0F / 12.0F;
                  float amount154 = 0.25F + 0.75F * (1.0F - amount153) * (1.0F - amount153) * (1.0F - amount153);
                  EffectRenderLayers.a(
                     entry211.c,
                     vertexConsumer29,
                     entry211.b(vec3d61) + amount151 * MathHelper.cos(amount152),
                     entry211.c(vec3d61) - amount150,
                     entry211.a(vec3d61) + amount151 * MathHelper.sin(amount152),
                     entry211.b,
                     entry211.a_recovered3,
                     0.089999996F,
                     EffectRenderLayers.c(index28 % 2 == 0 ? entry13.xs : 16769658, amount154),
                     0,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  );
               }
            }
         );
      float amount155 = p(0.4F, 1.4F, amount140) * (1.0F - p(2.6F, 3.2F, amount140));
      if (amount155 > 0.01F) {
         Vec3d a_recovered112 = entry13.a_recovered1;
         entry211.d
            .add(
               vertexConsumer30 -> EffectRenderLayers.a(
                  entry211.c,
                  vertexConsumer30,
                  entry211.b(a_recovered112),
                  entry211.c(a_recovered112) + 0.059999995F,
                  entry211.a(a_recovered112),
                  2.0F,
                  0.0F,
                  EffectRenderLayers.c(entry13.xs, 0.4F * amount155),
                  0,
                  0.0F,
                  0.0F,
                  0.0F,
                  0.0F
               )
            );
      }

      Vec3d vec3d62 = vec3d60;
      Vec3d vec3d63 = vec3d60.add(0.0, 40.0, 0.0);
      entry211.be.add(vertexConsumer31 -> a(entry211, vertexConsumer31, vec3d62, vec3d63, 0.05F, 0.05F, 13160150, 1.0F, 0.0F, 0.2F, 6));
      if (amount140 < 2.7F) {
         this.a(entry211, entry13, entry13.a_recovered1, null, 1.0F, 20.0F, 1.0F, 0.0F);
      } else if (amount140 < 6.8999996F) {
         float amount156 = p(2.7F, 3.0999997F, amount140);
         float amount157 = amount140 > 3.6F && amount140 < 3.9F ? 0.6F * MathHelper.sin((amount140 - 3.6F) / 0.3F * 3.1415925F) : 0.0F;
         Vec3d vec3d64 = vec3d60.add(0.0, -1.000000014901161 - entry13.kt - amount157, 0.0);
         Quaternionf quaternionf5 = new Quaternionf().rotateAxis(9.0F * MathHelper.sin(amount140 * 2.6F) * 0.017453294F, (float)entry13.h.x, 0.0F, (float)entry13.h.z);
         this.a(entry211, entry13, b(entry13.a_recovered1, vec3d64, amount156), amount156 >= 1.0F ? quaternionf5 : null, 1.0F, 20.0F * (1.0F - amount156), 1.0F, 1.0F);
      } else {
         entry13.bs = true;
      }

      return true;
   }

   private static void a(HitEffects.Entry entry14, Vec3d vec3d65, float amount158) {
      for (int index29 = 0; index29 < 3; index29++) {
         LightCache.a(
            26,
            vec3d65.x + (entry14.d.nextDouble() - 0.5) * 0.6000000000000001 * amount158,
            vec3d65.y + 0.30000000000000004 * index29 * amount158,
            vec3d65.z + (entry14.d.nextDouble() - 0.5) * 0.6000000000000001 * amount158,
            0.0,
            0.6000000000000001 + index29 * 0.4000000000000001,
            0.0,
            (1.7F - index29 * 0.4F) * amount158,
            1.5F + index29 * 0.2F,
            16777215,
            -0.20000002F,
            0.5F,
            0
         );
      }

      for (int index30 = 0; index30 < 30; index30++) {
         double amount159 = entry14.d.nextDouble() * 3.1415926535897936 * 2.0;
         double amount160 = entry14.d.nextDouble() * 1.2000000000000002;
         double amount161 = (4.0 + entry14.d.nextDouble() * 6.0) * amount158;
         LightCache.a(
            1,
            vec3d65.x,
            vec3d65.y,
            vec3d65.z,
            Math.cos(amount159) * Math.cos(amount160) * amount161,
            Math.sin(amount160) * amount161 + 2.0,
            Math.sin(amount159) * Math.cos(amount160) * amount161,
            0.1F * amount158,
            0.5F + entry14.d.nextFloat() * 0.5F,
            16765578,
            12.0F,
            0.5F,
            1
         );
      }

      for (int index31 = 0; index31 < 24; index31++) {
         double amount162 = entry14.d.nextDouble() * 3.1415926535897936 * 2.0;
         double amount163 = (1.5 + entry14.d.nextDouble() * 3.0) * amount158;
         LightCache.a(
            15,
            vec3d65.x,
            vec3d65.y,
            vec3d65.z,
            Math.cos(amount162) * amount163,
            2.0 + entry14.d.nextDouble() * 4.0,
            Math.sin(amount162) * amount163,
            0.06999999F,
            1.2F + entry14.d.nextFloat(),
            16747066,
            4.0F,
            0.6F,
            2
         );
      }

      for (int index32 = 0; index32 < 18; index32++) {
         double amount164 = entry14.d.nextDouble() * 3.1415926535897936 * 2.0;
         double amount165 = (2.0 + entry14.d.nextDouble() * 3.0) * amount158;
         LightCache.a(
            29,
            vec3d65.x,
            vec3d65.y,
            vec3d65.z,
            Math.cos(amount164) * amount165,
            4.0 + entry14.d.nextDouble() * 4.0,
            Math.sin(amount164) * amount165,
            0.05F + entry14.d.nextFloat() * 0.05F,
            1.8F,
            entry14.d.nextBoolean() ? 5916210 : 7236198,
            16.0F,
            0.8F,
            1
         );
      }

      for (int index33 = 0; index33 < 10; index33++) {
         double amount166 = entry14.d.nextDouble() * 3.1415926535897936 * 2.0;
         double amount167 = 0.6000000000000001 + entry14.d.nextDouble() * 1.2000000000000002;
         LightCache.a(
            21,
            vec3d65.x,
            vec3d65.y + 0.5,
            vec3d65.z,
            Math.cos(amount166) * amount167,
            1.0 + entry14.d.nextDouble(),
            Math.sin(amount166) * amount167,
            (0.8F + entry14.d.nextFloat() * 0.6F) * amount158,
            2.8000002F,
            2762274,
            -0.20000002F,
            0.45F,
            16
         );
      }
   }

   private static void a(HitEffects.Entry2 entry212, Vec3d vec3d66, float amount168, float amount169, float amount170, int value17) {
      if (!(amount168 < 0.0F) && !(amount168 >= amount169) && entry212.a(vec3d66, 3.0)) {
         float amount171 = amount168 / amount169;
         entry212.d
            .add(
               vertexConsumer32 -> EffectRenderLayers.a(
                  entry212.c,
                  vertexConsumer32,
                  entry212.b(vec3d66),
                  entry212.c(vec3d66),
                  entry212.a(vec3d66),
                  entry212.b,
                  entry212.a_recovered3,
                  amount170 * (1.0F - amount171 * 0.4F),
                  EffectRenderLayers.c(value17, 1.0F - amount171),
                  0,
                  0.0F,
                  0.0F,
                  0.0F,
                  0.0F
               )
            );
      }
   }

   private static void a(HitEffects.Entry entry15, Vec3d vec3d67, int value18, float amount172) {
      LightCache.a(26, vec3d67.x, vec3d67.y, vec3d67.z, 0.0, 0.0, 0.0, 0.8F * amount172, 0.6F, 16777215, 0.0F, 0.5F, 0);

      for (int index34 = 0; index34 < 70.0F * amount172; index34++) {
         double amount173 = entry15.d.nextDouble() * 3.1415926535897936 * 2.0;
         double amount174 = Math.asin(entry15.d.nextDouble() * 2.0 - 1.0);
         double amount175 = 8.0F * amount172 * (0.8499999999999999 + entry15.d.nextDouble() * 0.30000000000000004);
         LightCache.a(
            index34 % 4 == 0 ? 0 : 3,
            vec3d67.x,
            vec3d67.y,
            vec3d67.z,
            Math.cos(amount173) * Math.cos(amount174) * amount175,
            Math.sin(amount174) * amount175,
            Math.sin(amount173) * Math.cos(amount174) * amount175,
            index34 % 4 == 0 ? 0.12F : 0.15999998F,
            1.8F + entry15.d.nextFloat() * 0.8F,
            index34 % 5 == 0 ? 16777215 : value18,
            2.5F,
            0.25F,
            2
         );
      }
   }

   private void a(HitEffects.Entry2 entry213, HitEffects.Entry entry16, Vec3d vec3d68, @Nullable Quaternionf quaternionf6, float amount176, float amount177, float amount178, float amount179) {
      this.a(entry213, entry16, vec3d68, quaternionf6, amount177, amount178, amount179, amount176, amount176, amount176);
   }

   private void a(
      HitEffects.Entry2 entry214,
      HitEffects.Entry entry17,
      Vec3d vec3d69,
      @Nullable Quaternionf quaternionf7,
      float amount180,
      float amount181,
      float amount182,
      float amount183,
      float amount184,
      float amount185
   ) {
      if (!entry17.bs && !(amount183 <= 0.01F) && !(amount184 <= 0.01F)) {
         MinecraftClient instance2 = MinecraftClient.getInstance();
         EntityRenderer renderer = instance2.getEntityRenderDispatcher().getRenderer(entry17.e);
         if (renderer != null) {
            EntityRenderState andUpdateRenderState = renderer.getAndUpdateRenderState(entry17.e, entry214.pe);
            andUpdateRenderState.displayName = null;
            andUpdateRenderState.outlineColor = 0;
            andUpdateRenderState.onFire = false;
            if (amount181 < 0.999F) {
               int light2 = andUpdateRenderState.light;
               andUpdateRenderState.light = LightmapTextureManager.pack(
                  Math.round(LightmapTextureManager.getBlockLightCoordinates(light2) * amount181),
                  Math.round(LightmapTextureManager.getSkyLightCoordinates(light2) * amount181)
               );
            }

            if (andUpdateRenderState instanceof LivingEntityRenderState livingEntityRenderState) {
               livingEntityRenderState.deathTime = Math.max(0.0F, amount180);
               livingEntityRenderState.hurt = false;
               if (amount182 > 0.0F) {
                  livingEntityRenderState.limbSwingAmplitude = amount182;
                  livingEntityRenderState.limbSwingAnimationProgress = entry17.bs() * 11.0F;
               } else {
                  livingEntityRenderState.limbSwingAmplitude = 0.0F;
               }
            }

            MatrixStack matrices4 = new MatrixStack();
            matrices4.peek().getPositionMatrix().set(entry214.c.getPositionMatrix());
            matrices4.peek().getNormalMatrix().set(entry214.c.getNormalMatrix());
            matrices4.translate(entry214.b(vec3d69), entry214.c(vec3d69), entry214.a(vec3d69));
            if (quaternionf7 != null) {
               matrices4.multiply(quaternionf7);
            }

            if (amount183 != 1.0F || amount184 != 1.0F || amount185 != 1.0F) {
               matrices4.scale(amount183, amount184, amount185);
            }

            renderer.render(andUpdateRenderState, matrices4, entry214.a_recovered1.commandQueue(), entry214.a_recovered1.worldState().cameraRenderState);
            this.ge++;
         }
      }
   }

   private static void a(
      HitEffects.Entry2 entry215, VertexConsumer vertexConsumer33, Vec3d vec3d70, Vec3d vec3d71, float amount186, float amount187, int value19, float amount188, float amount189, float amount190, int value20
   ) {
      float amount191 = entry215.b(vec3d70);
      float amount192 = entry215.c(vec3d70);
      float amount193 = entry215.a(vec3d70);
      float amount194 = entry215.b(vec3d71);
      float amount195 = entry215.c(vec3d71);
      float amount196 = entry215.a(vec3d71);
      Vector3f vector3f2 = new Vector3f(amount194 - amount191, amount195 - amount192, amount196 - amount193);
      Vector3f vector3f3 = vector3f2.cross(new Vector3f((amount191 + amount194) / 2.0F, (amount192 + amount195) / 2.0F, (amount193 + amount196) / 2.0F), new Vector3f());
      if (!(vector3f3.lengthSquared() < 1.0E-10F)) {
         vector3f3.normalize();
         EffectRenderLayers.a(
            entry215.c,
            vertexConsumer33,
            amount191,
            amount192,
            amount193,
            vector3f3.x * amount186 / 2.0F,
            vector3f3.y * amount186 / 2.0F,
            vector3f3.z * amount186 / 2.0F,
            amount194,
            amount195,
            amount196,
            vector3f3.x * amount187 / 2.0F,
            vector3f3.y * amount187 / 2.0F,
            vector3f3.z * amount187 / 2.0F,
            0.0F,
            1.0F,
            value19,
            amount188,
            amount189,
            amount190,
            value20
         );
      }
   }

   private static void a(HitEffects.Entry2 entry216, VertexConsumer vertexConsumer34, List items3, float amount197, float amount198, int value21, float amount199, float amount200, float amount201, int value22) {
      int value23 = items3.size();

      for (int index35 = 0; index35 + 1 < value23; index35++) {
         float amount202 = (float)index35 / (value23 - 1);
         float amount203 = (float)(index35 + 1) / (value23 - 1);
         Vec3d vec3d72 = (Vec3d)items3.get(index35);
         Vec3d vec3d73 = (Vec3d)items3.get(index35 + 1);
         float amount204 = entry216.b(vec3d72);
         float amount205 = entry216.c(vec3d72);
         float amount206 = entry216.a(vec3d72);
         float amount207 = entry216.b(vec3d73);
         float amount208 = entry216.c(vec3d73);
         float amount209 = entry216.a(vec3d73);
         Vector3f vector3f4 = new Vector3f(amount207 - amount204, amount208 - amount205, amount209 - amount206);
         Vector3f vector3f5 = vector3f4.cross(new Vector3f((amount204 + amount207) / 2.0F, (amount205 + amount208) / 2.0F, (amount206 + amount209) / 2.0F), new Vector3f());
         if (!(vector3f5.lengthSquared() < 1.0E-10F)) {
            vector3f5.normalize();
            float amount210 = MathHelper.lerp(amount202, amount197, amount198) / 2.0F;
            float amount211 = MathHelper.lerp(amount203, amount197, amount198) / 2.0F;
            EffectRenderLayers.a(
               entry216.c,
               vertexConsumer34,
               amount204,
               amount205,
               amount206,
               vector3f5.x * amount210,
               vector3f5.y * amount210,
               vector3f5.z * amount210,
               amount207,
               amount208,
               amount209,
               vector3f5.x * amount211,
               vector3f5.y * amount211,
               vector3f5.z * amount211,
               amount202,
               amount203,
               value21,
               MathHelper.lerp(amount202, amount199, amount200),
               MathHelper.lerp(amount203, amount199, amount200),
               amount201,
               value22
            );
         }
      }
   }

   private static Vec3d a(Vec3d vec3d74, Vec3d vec3d75, float amount212) {
      float amount213 = amount212 * amount212 * (0.45F + 0.55F * amount212);
      return b(vec3d74, vec3d75, amount213);
   }

   private static int a(HitEffects.Entry entry18, float amount214, float amount215) {
      return (int)Math.floor(amount214 * amount215 + entry18.d.nextFloat());
   }

   private static Vec3d a(Quaternionf quaternionf8, Vec3d vec3d76) {
      Vector3f vector3f6 = quaternionf8.transform(new Vector3f((float)vec3d76.x, (float)vec3d76.y, (float)vec3d76.z));
      return new Vec3d(vector3f6.x, vector3f6.y, vector3f6.z);
   }

   private static Vec3d b(Vec3d vec3d77, Vec3d vec3d78, float amount216) {
      return new Vec3d(vec3d77.x + (vec3d78.x - vec3d77.x) * amount216, vec3d77.y + (vec3d78.y - vec3d77.y) * amount216, vec3d77.z + (vec3d78.z - vec3d77.z) * amount216);
   }

   static float p(float amount217, float amount218, float amount219) {
      float amount220 = Math.max(0.0F, Math.min(1.0F, (amount219 - amount217) / (amount218 - amount217)));
      return amount220 * amount220 * (3.0F - 2.0F * amount220);
   }

   private static float q(float amount221) {
      float amount222 = Math.max(0.0F, Math.min(1.0F, amount221));
      return 1.0F - (1.0F - amount222) * (1.0F - amount222) * (1.0F - amount222);
   }

   private static float v(float amount223) {
      float amount224 = Math.max(0.0F, Math.min(1.0F, amount223));
      return amount224 * amount224 * amount224;
   }

   private static float g(float amount225) {
      float amount226 = Math.max(0.0F, Math.min(1.0F, amount225));
      return amount226 < 0.5F ? 4.0F * amount226 * amount226 * amount226 : 1.0F - (float)Math.pow(-2.0F * amount226 + 2.0F, 3.0) / 2.0F;
   }

   static final class Entry {
      final Vec3d a_recovered1;
      final long en;
      final Vec3d h;
      final float sn;
      boolean bs;
      long ez;
      final Vec3d f;
      final float kt;
      final Vec3d[] a_recovered2;
      final HitEffects.Mode a_recovered3;
      final Random d = Random.create();
      final int xs;
      final LivingEntity e;
      int ss;

      Vec3d a() {
         float amount227 = this.sn * 0.017453294F;
         return this.a_recovered1.add(MathHelper.cos(amount227) * this.kt * 0.5, 0.25, MathHelper.sin(amount227) * this.kt * 0.5);
      }

      Entry(HitEffects.Mode mode2, LivingEntity livingEntity3, Vec3d vec3d79, float amount228, float amount229, Vec3d vec3d80, int value24) {
         this.a_recovered2 = new Vec3d[15];
         this.a_recovered3 = mode2;
         this.e = livingEntity3;
         this.a_recovered1 = vec3d79;
         this.kt = amount228;
         this.sn = amount229;
         this.h = vec3d80;
         this.f = new Vec3d(-vec3d80.z, 0.0, vec3d80.x);
         this.en = System.nanoTime();
         this.xs = value24 & 16777215;
      }

      float bs() {
         return (float)(System.nanoTime() - this.en) / 1.0E9F;
      }

      boolean a(int value25) {
         if ((this.ss & value25) != 0) {
            return false;
         }

         this.ss |= value25;
         return true;
      }
   }

   enum Mode {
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

   private static final class Entry2 {
      final Vec3d j;
      final WorldRenderContext a_recovered1;
      final EffectTransforms a_recovered2;
      final net.minecraft.client.util.math.MatrixStack.Entry c;
      final float pe;
      final List<java.util.function.Consumer<VertexConsumer>> be = new ArrayList();
      final Vector3f a_recovered3;
      final List<java.util.function.Consumer<VertexConsumer>> d = new ArrayList();
      final float rq;
      final Vector3f b;

      float a(Vec3d vec3d81) {
         return (float)(vec3d81.z - this.j.z);
      }

      boolean a(Vec3d vec3d82, double amount230) {
         return vec3d82.squaredDistanceTo(this.j) > amount230 * amount230;
      }

      float b(Vec3d vec3d83) {
         return (float)(vec3d83.x - this.j.x);
      }

      Entry2(WorldRenderContext worldRenderContext2, float amount231, float amount232) {
         this.a_recovered1 = worldRenderContext2;
         this.j = worldRenderContext2.worldState().cameraRenderState.pos;
         this.c = worldRenderContext2.matrices().peek();
         this.a_recovered2 = new EffectTransforms(this.c, this.j);
         Quaternionf orientation2 = worldRenderContext2.worldState().cameraRenderState.orientation;
         this.b = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation2);
         this.a_recovered3 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation2);
         this.pe = amount231;
         this.rq = amount232;
      }

      float c(Vec3d vec3d84) {
         return (float)(vec3d84.y - this.j.y);
      }
   }
}
