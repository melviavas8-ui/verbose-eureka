package uwukozhurok.daamky.weather;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import uwukozhurok.daamky.render.world.EffectRenderLayers;
import uwukozhurok.daamky.render.world.LightCache;

final class WeatherParticles {
   private static final int qx = 4200;
   private static final int lc = 200;
   private static final WeatherParticleKind[] a = WeatherParticleKind.values();
   private static final float hm = 22.0F;
   private int dy;
   private float tn;
   private final int[] r;
   private final float[] bq;
   private final double[] e_recovered1;
   private static final float pb = 12.0F;
   private final float[] cm;
   private final float[] ah;
   private final double[] d = new double[4200];
   private final int[] v;
   private final double[] g = new double[4200];
   private int or;
   private final float[] cc;
   private static final float kw = 18.0F;
   private final double[] l;
   private final float[] aa;
   private long ct;
   private final byte[] e_recovered2;
   private final double[] k;
   private final boolean[] c;
   private int cn;
   private int by;
   private final double[] i;
   float am;

   void a(Pose entry, MultiBufferSource vertexConsumerProvider, Vec3 vec3d, Quaternionf quaternionf, float amount, float amount2, float amount3) {
      Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(quaternionf);
      Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(quaternionf);
      Vector3f vector3f3 = new Vector3f();
      Vector3f vector3f4 = new Vector3f();
      Vector3f vector3f5 = new Vector3f();

      for (int index = 0; index < 2; index++) {
         VertexConsumer vertexConsumer = null;

         for (int index2 = 0; index2 < this.cn; index2++) {
            WeatherParticleKind weatherParticleKind = a[this.e_recovered2[index2]];
            if (EffectRenderLayers.i(weatherParticleKind.jb) == (index == 1)) {
               float amount4 = (float)(this.d[index2] - vec3d.x);
               float amount5 = (float)(this.g[index2] - vec3d.y);
               float amount6 = (float)(this.e_recovered1[index2] - vec3d.z);
               float amount7 = Math.max(Math.abs(amount4), Math.abs(amount6));
               float amount8 = this.aa[index2] * weatherParticleKind.ma * amount3 * Math.min(1.0F, (22.0F - amount7) / 4.0F);
               if (weatherParticleKind == WeatherParticleKind.DIAMOND) {
                  amount8 *= 0.35F + 0.6499999F * (float)Math.pow(0.5 + 0.5 * Math.sin(this.tn * (3.0F + this.ah[index2] * 5.0F) + this.ah[index2] * 30.0F), 3.0);
               }

               if (weatherParticleKind == WeatherParticleKind.EMBERS || weatherParticleKind == WeatherParticleKind.CINDERS) {
                  amount8 *= 0.7F + 0.3F * (float)Math.sin(this.tn * 9.0F + this.ah[index2] * 50.0F);
               }

               if (weatherParticleKind == WeatherParticleKind.FIREFLIES) {
                  amount8 *= (float)Math.pow(Math.max(0.0, Math.sin(this.tn * (0.9F + this.ah[index2]) + this.ah[index2] * 40.0F)), 3.0);
               }

               if (!(amount8 <= 0.01F)) {
                  if (vertexConsumer == null) {
                     vertexConsumer = vertexConsumerProvider.getBuffer(index == 0 ? EffectRenderLayers.a : EffectRenderLayers.c);
                  }

                  int value = weatherParticleKind.ad() ? this.v[index2] : WeatherFeature.d(this.v[index2], weatherParticleKind == WeatherParticleKind.DIAMOND ? 0.35F + 0.6499999F * this.am : this.am);
                  int value2 = EffectRenderLayers.c(value, Math.min(1.0F, amount8));
                  if (weatherParticleKind.bj()) {
                     vector3f5.set(amount * weatherParticleKind.pq, -this.bq[index2], amount2 * weatherParticleKind.pq).normalize();
                     EffectRenderLayers.a(entry, vertexConsumer, amount4, amount5, amount6, vector3f5, this.cc[index2], 0.016999999F, value2, this.ah[index2], 13);
                  } else if (weatherParticleKind.jb == 12) {
                     float amount9 = this.tn * (1.5F + this.ah[index2] * 2.0F) + this.ah[index2] * 20.0F;
                     float amount10 = Math.abs((float)Math.cos(this.tn * (2.0F + this.ah[index2] * 3.0F) + this.ah[index2] * 9.0F));
                     float amount11 = (float)Math.cos(amount9);
                     float amount12 = (float)Math.sin(amount9);
                     vector3f3.set(vector3f).mul(amount11).add(vector3f2.x * amount12, vector3f2.y * amount12, vector3f2.z * amount12).mul(0.35F + 0.6499999F * amount10);
                     vector3f4.set(vector3f2).mul(amount11).sub(vector3f.x * amount12, vector3f.y * amount12, vector3f.z * amount12);
                     EffectRenderLayers.a(entry, vertexConsumer, amount4, amount5, amount6, vector3f3, vector3f4, this.cc[index2], value2, weatherParticleKind.jb, this.ah[index2], 0.0F, 0.0F, 0.0F);
                  } else if (weatherParticleKind.jb == 5) {
                     EffectRenderLayers.a(
                        entry,
                        vertexConsumer,
                        amount4,
                        amount5,
                        amount6,
                        vector3f,
                        vector3f2,
                        this.cc[index2],
                        value2,
                        weatherParticleKind.jb,
                        this.ah[index2] + this.tn * 0.3F,
                        0.7200001F,
                        0.2F,
                        0.059999995F
                     );
                  } else {
                     EffectRenderLayers.a(entry, vertexConsumer, amount4, amount5, amount6, vector3f, vector3f2, this.cc[index2], value2, weatherParticleKind.jb, this.ah[index2] + this.tn * 0.02F, 0.0F, 0.0F, 0.0F);
                  }
               }
            }
         }
      }

      if (this.dy > 0) {
         VertexConsumer buffer = vertexConsumerProvider.getBuffer(EffectRenderLayers.c);

         for (int index3 = 0; index3 < this.dy; index3++) {
            float amount13 = this.cm[index3] / 0.7F;
            EffectRenderLayers.a(
               entry,
               buffer,
               (float)(this.i[index3] - vec3d.x),
               (float)(this.k[index3] - vec3d.y),
               (float)(this.l[index3] - vec3d.z),
               0.05F + 0.3F * amount13,
               0.011999999F,
               0.05F,
               amount13,
               EffectRenderLayers.c(WeatherFeature.d(13623536, this.am), (1.0F - amount13) * 0.55F * amount3)
            );
         }
      }
   }

   private void b(ClientLevel world2, Vec3 vec3d2) {
      long timestamp = System.nanoTime();
      int value3 = (int)Math.floor(vec3d2.x);
      int value4 = (int)Math.floor(vec3d2.z);
      if (timestamp - this.ct >= 400000000L || Math.abs(value3 - this.by) >= 4 || Math.abs(value4 - this.or) >= 4) {
         this.ct = timestamp;
         this.by = value3;
         this.or = value4;

         for (int index4 = 0; index4 < 72; index4++) {
            for (int index5 = 0; index5 < 72; index5++) {
               this.r[index4 * 72 + index5] = world2.getHeight(Types.MOTION_BLOCKING, value3 - 36 + index4, value4 - 36 + index5);
            }
         }
      }
   }

   void a(ClientLevel world3, Vec3 vec3d3, WeatherParticleKind[] values2, int[] values3, float amount14, float amount15, float amount16) {
      this.tn += amount16;
      this.b(world3, vec3d3);
      ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
      int[] values4 = new int[a.length];

      for (int index6 = 0; index6 < this.cn; index6++) {
         if (!this.c[index6]) {
            values4[this.e_recovered2[index6]]++;
         }
      }

      for (WeatherParticleKind weatherParticleKind2 : a) {
         int value5 = 0;

         for (int index7 = 0; index7 < values2.length; index7++) {
            if (values2[index7] == weatherParticleKind2) {
               value5 = values3[index7];
            }
         }

         int value6 = values4[weatherParticleKind2.ordinal()];
         if (value6 > value5) {
            int value7 = value6 - value5;

            for (int index8 = 0; index8 < this.cn && value7 > 0; index8++) {
               if (this.e_recovered2[index8] == weatherParticleKind2.ordinal() && !this.c[index8]) {
                  this.c[index8] = true;
                  value7--;
               }
            }
         } else if (value6 < value5) {
            int value8 = Math.min(value5 - value6, 80);

            for (int index9 = 0; index9 < value8 && this.cn < 4200; index9++) {
               this.a(this.cn++, weatherParticleKind2, vec3d3, true, threadLocalRandom);
            }
         }
      }

      int value9 = 0;

      while (value9 < this.cn) {
         WeatherParticleKind weatherParticleKind3 = a[this.e_recovered2[value9]];
         this.aa[value9] = this.c[value9] ? this.aa[value9] - amount16 * 1.4F : Math.min(1.0F, this.aa[value9] + amount16 * 0.9F);
         if (this.aa[value9] <= 0.0F) {
            this.a(value9);
         } else {
            float amount17 = weatherParticleKind3.py;
            float amount18 = this.tn * (1.3F + this.ah[value9]) + this.ah[value9] * 40.0F;
            double amount19 = amount14 * weatherParticleKind3.pq + Math.sin(amount18) * amount17;
            double amount20 = amount15 * weatherParticleKind3.pq + Math.cos(amount18 * 0.8F) * amount17;
            double amount21 = -this.bq[value9] + (weatherParticleKind3.be() ? 0.0 : Math.sin(amount18 * 0.7F) * amount17 * 0.25);
            this.d[value9] = this.d[value9] + amount19 * amount16;
            this.g[value9] = this.g[value9] + amount21 * amount16;
            this.e_recovered1[value9] = this.e_recovered1[value9] + amount20 * amount16;
            double amount22 = this.d[value9] - vec3d3.x;
            double amount23 = this.e_recovered1[value9] - vec3d3.z;
            if (amount22 > 22.0) {
               this.d[value9] = this.d[value9] - 44.0;
            } else if (amount22 < -22.0) {
               this.d[value9] = this.d[value9] + 44.0;
            }

            if (amount23 > 22.0) {
               this.e_recovered1[value9] = this.e_recovered1[value9] - 44.0;
            } else if (amount23 < -22.0) {
               this.e_recovered1[value9] = this.e_recovered1[value9] + 44.0;
            }

            if (weatherParticleKind3.be()) {
               if (this.g[value9] > vec3d3.y + 18.0) {
                  this.a(value9, weatherParticleKind3, vec3d3, false, threadLocalRandom);
               }
            } else {
               double amount24 = this.b(this.d[value9], this.e_recovered1[value9], vec3d3.y);
               if (this.g[value9] < amount24) {
                  if (weatherParticleKind3 == WeatherParticleKind.RAIN) {
                     this.a(world3, this.d[value9], amount24, this.e_recovered1[value9], threadLocalRandom);
                  }

                  this.a(value9, weatherParticleKind3, vec3d3, false, threadLocalRandom);
               } else if (this.g[value9] < vec3d3.y - 12.0 - 20.0 || this.g[value9] > vec3d3.y + 18.0 + 6.0 || weatherParticleKind3.ac() && this.g[value9] > amount24 + 4.5) {
                  this.a(value9, weatherParticleKind3, vec3d3, false, threadLocalRandom);
               }
            }

            value9++;
         }
      }

      value9 = 0;

      while (value9 < this.dy) {
         this.cm[value9] = this.cm[value9] + amount16;
         if (this.cm[value9] > 0.7F) {
            int value10 = --this.dy;
            this.i[value9] = this.i[value10];
            this.k[value9] = this.k[value10];
            this.l[value9] = this.l[value10];
            this.cm[value9] = this.cm[value10];
         } else {
            value9++;
         }
      }
   }

   WeatherParticles() {
      this.e_recovered1 = new double[4200];
      this.bq = new float[4200];
      this.cc = new float[4200];
      this.ah = new float[4200];
      this.aa = new float[4200];
      this.v = new int[4200];
      this.e_recovered2 = new byte[4200];
      this.c = new boolean[4200];
      this.i = new double[200];
      this.k = new double[200];
      this.l = new double[200];
      this.cm = new float[200];
      this.r = new int[5184];
      this.by = Integer.MIN_VALUE;
      this.am = 1.0F;
   }

   int be() {
      return this.cn;
   }

   private void a(int value11) {
      int value12 = --this.cn;
      if (value11 != value12) {
         this.d[value11] = this.d[value12];
         this.g[value11] = this.g[value12];
         this.e_recovered1[value11] = this.e_recovered1[value12];
         this.bq[value11] = this.bq[value12];
         this.cc[value11] = this.cc[value12];
         this.ah[value11] = this.ah[value12];
         this.aa[value11] = this.aa[value12];
         this.v[value11] = this.v[value12];
         this.e_recovered2[value11] = this.e_recovered2[value12];
         this.c[value11] = this.c[value12];
      }
   }

   private static int c(int value13, int value14, float amount25) {
      int value15 = Math.round((value13 >> 16 & 0xFF) + ((value14 >> 16 & 0xFF) - (value13 >> 16 & 0xFF)) * amount25);
      int value16 = Math.round((value13 >> 8 & 0xFF) + ((value14 >> 8 & 0xFF) - (value13 >> 8 & 0xFF)) * amount25);
      int value17 = Math.round((value13 & 0xFF) + ((value14 & 0xFF) - (value13 & 0xFF)) * amount25);
      return value15 << 16 | value16 << 8 | value17;
   }

   private void a(int value18, WeatherParticleKind weatherParticleKind4, Vec3 vec3d4, boolean enabled, ThreadLocalRandom threadLocalRandom2) {
      this.d[value18] = vec3d4.x + (threadLocalRandom2.nextDouble() * 2.0 - 1.0) * 22.0;
      this.e_recovered1[value18] = vec3d4.z + (threadLocalRandom2.nextDouble() * 2.0 - 1.0) * 22.0;
      double amount26 = Math.max(this.b(this.d[value18], this.e_recovered1[value18], vec3d4.y), vec3d4.y - 12.0);
      double amount27 = vec3d4.y + 18.0;
      if (weatherParticleKind4.ac()) {
         this.g[value18] = amount26 + 0.30000000000000004 + threadLocalRandom2.nextDouble() * 3.1999999999999997;
      } else if (enabled) {
         this.g[value18] = amount26 + threadLocalRandom2.nextDouble() * Math.max(1.0, amount27 - amount26);
      } else if (weatherParticleKind4.be()) {
         this.g[value18] = amount26 + threadLocalRandom2.nextDouble() * 2.0;
      } else {
         this.g[value18] = amount27 - threadLocalRandom2.nextDouble() * 4.0;
      }

      this.bq[value18] = weatherParticleKind4.cn + threadLocalRandom2.nextFloat() * (weatherParticleKind4.jh - weatherParticleKind4.cn);
      this.cc[value18] = weatherParticleKind4.ps + (float)Math.pow(threadLocalRandom2.nextFloat(), 2.1999999999999997) * (weatherParticleKind4.bc - weatherParticleKind4.ps);
      this.ah[value18] = threadLocalRandom2.nextFloat();
      this.v[value18] = c(weatherParticleKind4.ne, weatherParticleKind4.ny, threadLocalRandom2.nextFloat());
      this.e_recovered2[value18] = (byte)weatherParticleKind4.ordinal();
      if (enabled) {
         this.aa[value18] = 0.0F;
      }

      this.c[value18] = false;
   }

   private void a(ClientLevel world4, double amount28, double amount29, double amount30, ThreadLocalRandom threadLocalRandom3) {
      if (!(threadLocalRandom3.nextFloat() > 0.18F)) {
         BlockPos blockPos = BlockPos.containing(amount28, amount29 - 0.5, amount30);
         if (world4.getFluidState(blockPos).is(FluidTags.WATER)) {
            if (this.dy < 200) {
               this.i[this.dy] = amount28;
               this.k[this.dy] = amount29 - 0.10000000000000002;
               this.l[this.dy] = amount30;
               this.cm[this.dy] = 0.0F;
               this.dy++;
            }
         } else {
            for (int index10 = 0; index10 < 2; index10++) {
               double amount31 = threadLocalRandom3.nextDouble() * 3.1415926535897936 * 2.0;
               LightCache.a(
                  1,
                  amount28,
                  amount29 + 0.02,
                  amount30,
                  Math.cos(amount31) * 0.6000000000000001,
                  1.3000000000000003 + threadLocalRandom3.nextDouble() * 0.6000000000000001,
                  Math.sin(amount31) * 0.6000000000000001,
                  0.027999999F,
                  0.2F,
                  WeatherFeature.d(13622507, this.am),
                  11.0F,
                  0.6F,
                  0
               );
            }
         }
      }
   }

   private double b(double amount32, double amount33, double amount34) {
      int value19 = (int)Math.floor(amount32) - this.by + 36;
      int value20 = (int)Math.floor(amount33) - this.or + 36;
      return value19 >= 0 && value20 >= 0 && value19 < 72 && value20 < 72 ? this.r[value19 * 72 + value20] : amount34 - 40.0;
   }

   void bs() {
      this.cn = 0;
      this.dy = 0;
   }
}
