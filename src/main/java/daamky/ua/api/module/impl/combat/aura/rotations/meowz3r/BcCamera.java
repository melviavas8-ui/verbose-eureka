package daamky.ua.api.module.impl.combat.aura.rotations.meowz3r;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.Options;
import net.minecraft.world.entity.player.Input;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

public class BcCamera {
   private final Minecraft mc = Minecraft.getInstance();
   private final String text;
   private final int intValue;
   private final double doubleValue;
   private volatile BcCameraNet bcCameraNet;
   private CompletableFuture<Void> completableFuture;
   private volatile String status = "не загружался";
   private final Random random = new Random();
   private BcCameraNet.Entry2 entry2;
   private long longValue;
   private long longValue2 = Long.MIN_VALUE;
   private long longValue3 = Long.MIN_VALUE;
   private Rotation rotation;
   private Object obj;
   private double doubleValue2;
   private double doubleValue3;
   private boolean flag;
   private float floatValue = 1.0F;
   private int intValue3;
   public BcCamera(String var1, int var2, double var3) {
      this.text = var1;
      this.intValue = var2;
      this.doubleValue = var3;

   }

   private String name() {
      return this.intValue == 1 ? "NeuroBC" : (this.intValue == 4 ? "TestNerv" : "NeuroBC-" + this.intValue);
   }

   private synchronized BcCameraNet method3547() {
      if (this.bcCameraNet != null) {
         return this.bcCameraNet;
      } else {
         if (this.completableFuture == null) {
            this.completableFuture = CompletableFuture.runAsync(() -> {
               try (InputStream var1 = this.method3549()) {
                  BcCameraNet var2 = BcCameraNet.method3387(var1);
                  var2.doubleValue5 = this.doubleValue;
                  this.status = this.name() + " загружен (" + this.text + ", температура ненулевых ходов " + this.doubleValue + "). " + var2.text2;
                  this.bcCameraNet = var2;
               } catch (Exception var13) {
                  this.status = this.name() + " НЕ загружен (" + this.text + "): " + var13.getMessage();
               }

               System.out.println(this.status);
            });
         }

         return null;
      }
   }

   private InputStream method3549() throws IOException {
      InputStream stream = BcCamera.class.getResourceAsStream("/models/meowz3r/" + text);
      if (stream == null) throw new FileNotFoundException(text);
      return stream;
   }

   public void reset() {
      this.entry2 = null;
      this.rotation = null;
      this.longValue3 = Long.MIN_VALUE;
      this.flag = false;
      this.obj = null;
   }

   private double method3552() {
      double var0 = mc.options.sensitivity().get() * 0.6F + 0.2F;
      return var0 * var0 * var0 * 8.0 * 0.15;
   }

   void tick(Rotation var3, LivingEntity var12, double hold, int attacks) {
      this.longValue++;
      if (mc.player != null && mc.level != null) {
         BcCameraNet var2 = this.method3547();
         if (var2 == null) {
            this.reset();
         } else {
            if (this.intValue == 4 && var2.doubleValue2 >= 0.0) {
               var2.doubleValue2 = hold;
            }

            if (this.entry2 == null || mc.level != this.obj) {
               this.entry2 = var2.method3355();
               this.flag = false;
            }

            this.obj = mc.level;
            double var4 = var3.getFloatValue();
            double var6 = var3.getFloatValue2();
            BcCameraNet.Entry4 var8 = new BcCameraNet.Entry4();
            var8.doubleValue = mc.player.getX();
            var8.doubleValue2 = mc.player.getY();
            var8.doubleValue3 = mc.player.getZ();
            Input var9 = mc.player.input.keyPresses;
            var8.intValue = (var9.forward() ? 1 : 0)
               | (var9.backward() ? 2 : 0)
               | (var9.left() ? 4 : 0)
               | (var9.right() ? 8 : 0)
               | (var9.jump() ? 16 : 0)
               | (var9.shift() ? 32 : 0)
               | (var9.sprint() ? 64 : 0);
            var8.flag = mc.player.onGround();
            var8.flag2 = mc.player.horizontalCollision;
            int var10 = attacks;
            float var11 = mc.player.getAttackStrengthScale(0.0F);
            var8.flag3 = var10 != this.intValue3 || var11 < this.floatValue - 1.0E-4F;
            this.intValue3 = var10;
            this.floatValue = var11;
            if (var12 != null && var12.isAlive()) {
               var8.doubleValue4 = var12.getX();
               var8.doubleValue5 = var12.getY();
               var8.doubleValue6 = var12.getZ();
               var8.intValue2 = var12.getId();
               var8.intValue3 = 1;
               var8.flag4 = var12.isShiftKeyDown();
            }

            var8.doubleValue7 = var4;
            var8.doubleValue8 = var6;
            if (this.flag) {
               var8.doubleValue9 = var4 - this.doubleValue2;
               var8.doubleValue10 = var6 - this.doubleValue3;
               var8.flag5 = Math.abs(var8.doubleValue9) <= 180.0;
            } else {
               var8.flag5 = false;
            }

            this.doubleValue2 = var4;
            this.doubleValue3 = var6;
            this.flag = true;
            this.entry2.method3394(var8);
            double var13 = method3552();
            if (this.longValue3 != this.longValue - 1L) {
               this.entry2.method3396();
            }

            Options var15 = mc.options;
            int var16 = (var15.keyUp.isDown() ? 1 : 0)
               | (var15.keyDown.isDown() ? 2 : 0)
               | (var15.keyLeft.isDown() ? 4 : 0)
               | (var15.keyRight.isDown() ? 8 : 0)
               | (var15.keyJump.isDown() ? 16 : 0)
               | (var15.keyShift.isDown() ? 32 : 0)
               | (var15.keySprint.isDown() ? 64 : 0);
            double[] var17 = var2.method3365(this.entry2, var13);
            double[] var18 = var2.method3379(var17, var16);
            double[] var19;
            if (var2.method3381()) {
               var19 = var2.method3383(this.entry2, var17, var18, var13, this.random);
            } else if (var2.entry3 != null) {
               var19 = var2.method3350(this.entry2, var17, var18, var13, this.random);
            } else if (var2.flag3) {
               var19 = var2.method3348(this.entry2, var17, var18, var13, this.random);
            } else {
               var19 = var2.method3380(this.entry2, var18, var13, this.random);
            }

            var19 = var2.method3352(var17, var19[0], var19[1]);
            double[] var20 = BcCameraNet.method3384(this.entry2, var19[0], var19[1], var13, var6);
            this.rotation = var3.method3140((float)var20[0], (float)var20[1]);
            this.longValue2 = this.longValue;
         }
      } else {
         this.reset();
      }
   }

   Rotation sample(Rotation current) {
      if (rotation == null || longValue2 != longValue) return current;
      longValue3 = longValue;
      return rotation;
   }
}
