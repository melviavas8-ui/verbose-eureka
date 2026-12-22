package ru.morevisuals.cosmetics;

import java.util.Locale;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public enum AnimationPose {
      WAVE(true, 2.8000002F),
      SALUTE(true, 2.4F),
      DANCE(false, 12.0F),
      SIT(false, 0.0F),
      CLAP(true, 3.2F),
      FACEPALM(true, 2.8000002F),
      GG(true, 3.2F),
      FLEX(true, 2.8000002F);

   private static final float[] bi = new float[]{-0.050000004F, 0.05F};
   final float gb;
   final boolean fz;

   private static float a(ModelPart modelPart, ModelPart modelPart2, float amount) {
      Quaternionf quaternionf = new Quaternionf().rotationZYX(modelPart2.roll, modelPart2.yaw, modelPart2.pitch);
      Quaternionf quaternionf2 = new Quaternionf().rotationZYX(modelPart.roll, modelPart.yaw, modelPart.pitch).conjugate();
      float amount2 = 0.0F;
      float amount3 = 6.5F;

      for (float index = 5.5F; index <= 10.6F; index += 1.7F) {
         Vector3f vector3f = quaternionf.transform(new Vector3f(amount, index, 0.0F))
            .add(modelPart2.originX - modelPart.originX, modelPart2.originY - modelPart.originY, modelPart2.originZ - modelPart.originZ);
         quaternionf2.transform(vector3f);
         vector3f.y += 4.0F;
         float amount4 = amount3 - Math.abs(vector3f.x);
         float amount5 = amount3 - Math.abs(vector3f.y);
         float amount6 = amount3 - Math.abs(vector3f.z);
         if (amount4 > 0.0F && amount5 > 0.0F && amount6 > 0.0F) {
            amount2 += Math.min(amount4, Math.min(amount5, amount6));
         }
      }

      return amount2;
   }

   private static void a(ModelPart modelPart3, int value, float amount7) {
      if (value == 0) {
         modelPart3.pitch += amount7;
      } else if (value == 1) {
         modelPart3.yaw += amount7;
      } else {
         modelPart3.roll += amount7;
      }
   }

   static void a(PlayerEntityModel playerEntityModel) {
      for (int index2 = -1; index2 <= 1; index2 += 2) {
         ModelPart modelPart4 = index2 < 0 ? playerEntityModel.rightArm : playerEntityModel.leftArm;
         float amount8 = index2;

         for (int index3 = 0; index3 < 28; index3++) {
            float amount9 = a(playerEntityModel.head, modelPart4, amount8);
            if (amount9 <= 1.0E-4F) {
               break;
            }

            float amount10 = amount9;
            float amount11 = 0.0F;
            int value2 = -1;

            for (int index4 = 0; index4 < 3; index4++) {
               for (float amount12 : bi) {
                  a(modelPart4, index4, amount12);
                  float amount13 = a(playerEntityModel.head, modelPart4, amount8);
                  a(modelPart4, index4, -amount12);
                  if (amount13 < amount10) {
                     amount10 = amount13;
                     value2 = index4;
                     amount11 = amount12;
                  }
               }
            }

            if (value2 < 0) {
               break;
            }

            a(modelPart4, value2, amount11);
         }
      }
   }

   private static void a(ModelPart modelPart5, float amount14, float amount15, float amount16, float amount17) {
      modelPart5.pitch = modelPart5.pitch + (amount14 - modelPart5.pitch) * amount17;
      modelPart5.yaw = modelPart5.yaw + (amount15 - modelPart5.yaw) * amount17;
      modelPart5.roll = modelPart5.roll + (amount16 - modelPart5.roll) * amount17;
   }

   AnimationPose(boolean enabled, float amount18) {
      this.fz = enabled;
      this.gb = amount18;
   }

   static @Nullable AnimationPose a(String text) {
      for (AnimationPose animationPose : values()) {
         if (animationPose.name().equalsIgnoreCase(text)) {
            return animationPose;
         }
      }

      return null;
   }

   void a(PlayerEntityModel playerEntityModel2, float amount19, float amount20) {
      switch (this) {
         case DANCE:
            a(playerEntityModel2.rightArm, -2.9499998F, 0.12999998F, -0.25999996F + 0.21999998F * MathHelper.sin(amount19 * 9.5F), amount20);
            a(playerEntityModel2.head, playerEntityModel2.head.pitch, playerEntityModel2.head.yaw, 0.08F * MathHelper.sin(amount19 * 4.75F), amount20);
            break;
         case SALUTE:
            a(playerEntityModel2.rightArm, -2.7999997F, -0.20000002F, -0.20000002F, amount20);
            a(playerEntityModel2.head, -0.059999995F, 0.0F, 0.0F, amount20);
            a(playerEntityModel2.body, -0.029999997F, 0.0F, 0.0F, amount20);
            break;
         case SIT:
            float amount21 = amount19 * 6.2000003F;
            float amount22 = MathHelper.sin(amount21);
            float amount23 = MathHelper.sin(amount21 * 0.5F);
            b(playerEntityModel2, 1.8F * Math.abs(amount22), amount20);
            a(playerEntityModel2.rightArm, -1.0F + 1.1F * amount22, 0.0F, 0.5F, amount20);
            a(playerEntityModel2.leftArm, -1.0F - 1.1F * amount22, 0.0F, -0.5F, amount20);
            a(playerEntityModel2.rightLeg, 0.45F * amount22, 0.0F, 0.05F, amount20);
            a(playerEntityModel2.leftLeg, -0.45000002F * amount22, 0.0F, -0.050000004F, amount20);
            a(playerEntityModel2.body, 0.0F, 0.3F * amount23, 0.0F, amount20);
            a(playerEntityModel2.head, 0.05F, 0.2F * amount23, 0.18F * amount22, amount20);
            break;
         case FLEX:
            b(playerEntityModel2, 10.0F, amount20);
            a(playerEntityModel2.rightLeg, -1.4499999F, 0.21999998F, 0.0F, amount20);
            a(playerEntityModel2.leftLeg, -1.4499999F, -0.22000001F, 0.0F, amount20);
            a(playerEntityModel2.rightArm, -0.75F, 0.0F, 0.08F, amount20);
            a(playerEntityModel2.leftArm, -0.75F, 0.0F, -0.07999999F, amount20);
            a(playerEntityModel2.head, 0.05F + 0.040000003F * MathHelper.sin(amount19 * 0.9F), 0.15F * MathHelper.sin(amount19 * 0.4F), 0.0F, amount20);
            break;
         case CLAP:
            float amount24 = (1.0F + MathHelper.cos(amount19 * 13.0F)) * 0.5F;
            a(playerEntityModel2.rightArm, -1.2000002F, -(0.27999997F + 0.17000002F * amount24), 0.0F, amount20);
            a(playerEntityModel2.leftArm, -1.2000002F, 0.27999997F + 0.17000002F * amount24, 0.0F, amount20);
            a(playerEntityModel2.head, 0.05F + 0.05F * MathHelper.sin(amount19 * 13.0F), 0.0F, 0.0F, amount20);
            break;
         case GG:
            a(playerEntityModel2.rightArm, -2.0500002F, -0.26999998F, -0.29999998F, amount20);
            a(playerEntityModel2.leftArm, 0.0F, 0.0F, -0.050000004F, amount20);
            a(playerEntityModel2.head, 0.5F, -0.25F + 0.1F * MathHelper.sin(amount19 * 2.2F), 0.0F, amount20);
            a(playerEntityModel2.body, 0.1F, 0.0F, 0.0F, amount20);
            break;
         case FACEPALM:
            a(playerEntityModel2.rightArm, -0.14999999F, 0.0F, 2.3F + 0.1F * MathHelper.sin(amount19 * 5.0F), amount20);
            a(playerEntityModel2.leftArm, -0.14999999F, 0.0F, -(2.3F + 0.1F * MathHelper.sin(amount19 * 5.0F + 1.0F)), amount20);
            a(playerEntityModel2.head, -0.22000001F, 0.0F, 0.0F, amount20);
            break;
         case WAVE:
            float amount25 = Math.max(0.0F, MathHelper.sin(amount19 * 7.0F));
            a(playerEntityModel2.rightArm, -3.0499997F + 0.35F * amount25, -0.32999998F, -0.29999998F, amount20);
            a(playerEntityModel2.leftArm, -0.20000002F, 0.0F, -0.54999995F, amount20);
            a(playerEntityModel2.body, -0.10000001F, -0.120000005F, 0.0F, amount20);
            a(playerEntityModel2.head, -0.17999999F, -0.10000001F, 0.0F, amount20);
            float amount26 = 1.0F + 0.059999995F * amount20;
            playerEntityModel2.body.xScale = amount26;
            playerEntityModel2.body.zScale = amount26;
      }
   }

   String cu() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   private static void b(PlayerEntityModel playerEntityModel3, float amount27, float amount28) {
      float amount29 = amount27 * amount28;
      playerEntityModel3.head.originY += amount29;
      playerEntityModel3.body.originY += amount29;
      playerEntityModel3.rightArm.originY += amount29;
      playerEntityModel3.leftArm.originY += amount29;
      playerEntityModel3.rightLeg.originY += amount29;
      playerEntityModel3.leftLeg.originY += amount29;
   }
}
