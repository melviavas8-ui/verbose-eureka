package ru.morevisuals.cosmetics;

import java.util.Arrays;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import ru.morevisuals.weather.WeatherFeature;

public final class WingAnimation {
   private double u;
   private double m;
   float rs;
   float sx;
   private static final WingAnimation b = new WingAnimation();
   private float hr;
   private float qq;
   float ak;
   private long dj;
   private float ap;
   private final float[] ba;
   float kz;
   private float af;
   float ju;
   private final float[] bb = new float[6];
   private boolean es;
   float ke;
   float g_recovered1;
   static final WingAnimation c = new WingAnimation();
   private float rl;
   float iv;
   float jf;
   private double g_recovered2;
   float ah;

   void a(MatrixStack matrices, float amount) {
      float amount2 = l(this.jf * 2.6F, -0.31999996F, 0.32000002F) * amount;
      float amount3 = l(-this.rs * 2.6F, -0.29999998F, 0.3F) * amount;
      matrices.translate(0.0F, l(this.sx * 0.45F, -0.025000002F, 0.025000002F) * amount, 0.0F);
      matrices.multiply(RotationAxis.POSITIVE_X.rotation(amount2));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotation(amount3));
   }

   void a(Entity entity2, float amount4) {
      long timestamp = System.nanoTime();
      float amount5 = this.dj == 0L ? 0.0F : (float)(timestamp - this.dj) / 1.0E9F;
      this.af = amount4;
      if (!this.es || !(amount5 < 0.0015F)) {
         this.dj = timestamp;
         amount5 = Math.min(amount5, 0.05F);
         float tickProgress = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
         Vec3d lerpedPos = entity2.getLerpedPos(tickProgress);
         if (!this.es || lerpedPos.squaredDistanceTo(this.m, this.u, this.g_recovered2) > 16.0) {
            this.m = lerpedPos.x;
            this.u = lerpedPos.y;
            this.g_recovered2 = lerpedPos.z;
            this.hr = this.ap = this.rl = 0.0F;
            this.es = true;
            Arrays.fill(this.bb, 0.0F);
            Arrays.fill(this.ba, 0.0F);
         } else if (!(amount5 <= 0.0F)) {
            this.qq += amount5;
            this.g_recovered1 = this.qq;
            float amount6 = 1.0F - (float)Math.exp(-amount5 * 18.0F);
            float amount7 = this.hr + ((float)((lerpedPos.x - this.m) / amount5) - this.hr) * amount6;
            float amount8 = this.ap + ((float)((lerpedPos.y - this.u) / amount5) - this.ap) * amount6;
            float amount9 = this.rl + ((float)((lerpedPos.z - this.g_recovered2) / amount5) - this.rl) * amount6;
            float amount10 = (amount7 - this.hr) / amount5;
            float amount11 = (amount8 - this.ap) / amount5;
            float amount12 = (amount9 - this.rl) / amount5;
            this.hr = amount7;
            this.ap = amount8;
            this.rl = amount9;
            this.m = lerpedPos.x;
            this.u = lerpedPos.y;
            this.g_recovered2 = lerpedPos.z;
            this.ju = (float)Math.sqrt(this.hr * this.hr + this.rl * this.rl);
            this.ah = this.ap;
            float[] values = WeatherFeature.b();
            float amount13 = values != null ? values[0] : 0.35F * MathHelper.cos(this.qq * 0.05F);
            float amount14 = values != null ? values[1] : 0.35F * MathHelper.sin(this.qq * 0.05F);
            float amount15 = 0.6F + 0.4F * MathHelper.sin(this.qq * 1.7F) * MathHelper.sin(this.qq * 0.43000004F + 1.1F);
            amount13 *= amount15;
            amount14 *= amount15;
            float amount16 = this.hr - amount13 * 0.5F;
            float amount17 = this.ap;
            float amount18 = this.rl - amount14 * 0.5F;
            this.ke = Math.min(1.0F, (float)Math.sqrt(amount16 * amount16 + amount18 * amount18) / 8.0F);
            amount10 = l(amount10, -60.0F, 60.0F);
            amount11 = l(amount11, -60.0F, 60.0F);
            amount12 = l(amount12, -60.0F, 60.0F);
            this.a(0, 70.0F, 8.5F, 0.7F, amount10, amount11, amount12, amount16, amount17, amount18, amount5, 0.089999996F);
            this.a(3, 16.0F, 2.4F, 0.55F, amount10, amount11, amount12, amount16, amount17, amount18, amount5, 0.32000002F);
            float amount19 = amount4 * 0.017453294F;
            float amount20 = -MathHelper.sin(amount19);
            float amount21 = MathHelper.cos(amount19);
            float amount22 = amount21;
            float amount23 = -amount20;
            this.jf = this.bb[0] * amount20 + this.bb[2] * amount21;
            this.rs = this.bb[0] * amount22 + this.bb[2] * amount23;
            this.sx = this.bb[1];
            this.iv = this.bb[3] * amount20 + this.bb[5] * amount21;
            this.kz = this.bb[3] * amount22 + this.bb[5] * amount23;
            this.ak = this.bb[4];
         }
      }
   }

   static WingAnimation a(ClientPlayerEntity player, float amount24) {
      b.a((Entity)player, amount24);
      return b;
   }

   WingAnimation() {
      this.ba = new float[6];
   }

   float[] b(float amount25) {
      return new float[]{l(this.iv * 3.2F, -1.1000001F, 1.1F) * amount25, l(-this.kz * 3.2F, -1.0F, 1.0F) * amount25};
   }

   private void a(
      int value, float amount26, float amount27, float amount28, float amount29, float amount30, float amount31, float amount32, float amount33, float amount34, float amount35, float amount36
   ) {
      int value2 = Math.max(1, (int)Math.ceil(amount35 / 0.008000001F));
      float amount37 = amount35 / value2;

      for (int index = 0; index < value2; index++) {
         for (int index2 = 0; index2 < 3; index2++) {
            float amount38 = index2 == 0 ? amount29 : (index2 == 1 ? amount30 : amount31);
            float amount39 = index2 == 0 ? amount32 : (index2 == 1 ? amount33 * 0.5F : amount34);
            float amount40 = -amount26 * this.bb[value + index2] - amount27 * this.ba[value + index2] - amount38 * 0.12F - amount28 * amount39;
            this.ba[value + index2] = this.ba[value + index2] + amount40 * amount37;
            this.bb[value + index2] = this.bb[value + index2] + this.ba[value + index2] * amount37;
            if (this.bb[value + index2] > amount36) {
               this.bb[value + index2] = amount36;
               this.ba[value + index2] = Math.min(0.0F, this.ba[value + index2]);
            } else if (this.bb[value + index2] < -amount36) {
               this.bb[value + index2] = -amount36;
               this.ba[value + index2] = Math.max(0.0F, this.ba[value + index2]);
            }
         }
      }
   }

   private static float l(float amount41, float amount42, float amount43) {
      return Math.max(amount42, Math.min(amount43, amount41));
   }

   float n(float amount44) {
      float amount45 = this.g_recovered1 * (5.0F + 9.0F * this.ke) + amount44 * 17.0F;
      return (MathHelper.sin(amount45) * 0.6F + MathHelper.sin(amount45 * 2.3F + 1.7F) * 0.4F) * (0.15F + 0.85F * this.ke);
   }
}
