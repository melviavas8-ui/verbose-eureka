package uwukozhurok.daamky.cosmetics;

import java.util.Locale;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.util.Mth;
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
      Quaternionf quaternionf = new Quaternionf().rotationZYX(modelPart2.zRot, modelPart2.yRot, modelPart2.xRot);
      Quaternionf quaternionf2 = new Quaternionf().rotationZYX(modelPart.zRot, modelPart.yRot, modelPart.xRot).conjugate();
      float amount2 = 0.0F;
      float amount3 = 6.5F;

      for (float index = 5.5F; index <= 10.6F; index += 1.7F) {
         Vector3f vector3f = quaternionf.transform(new Vector3f(amount, index, 0.0F))
            .add(modelPart2.x - modelPart.x, modelPart2.y - modelPart.y, modelPart2.z - modelPart.z);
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
         modelPart3.xRot += amount7;
      } else if (value == 1) {
         modelPart3.yRot += amount7;
      } else {
         modelPart3.zRot += amount7;
      }
   }

   static void a(PlayerModel playerEntityModel) {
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
      modelPart5.xRot = modelPart5.xRot + (amount14 - modelPart5.xRot) * amount17;
      modelPart5.yRot = modelPart5.yRot + (amount15 - modelPart5.yRot) * amount17;
      modelPart5.zRot = modelPart5.zRot + (amount16 - modelPart5.zRot) * amount17;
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

   void a(PlayerModel playerEntityModel2, float amount19, float amount20) {
      switch (this) {
         case DANCE:
            a(playerEntityModel2.rightArm, -2.9499998F, 0.12999998F, -0.25999996F + 0.21999998F * Mth.sin(amount19 * 9.5F), amount20);
            a(playerEntityModel2.head, playerEntityModel2.head.xRot, playerEntityModel2.head.yRot, 0.08F * Mth.sin(amount19 * 4.75F), amount20);
            break;
         case SALUTE:
            a(playerEntityModel2.rightArm, -2.7999997F, -0.20000002F, -0.20000002F, amount20);
            a(playerEntityModel2.head, -0.059999995F, 0.0F, 0.0F, amount20);
            a(playerEntityModel2.body, -0.029999997F, 0.0F, 0.0F, amount20);
            break;
         case SIT:
            float amount21 = amount19 * 6.2000003F;
            float amount22 = Mth.sin(amount21);
            float amount23 = Mth.sin(amount21 * 0.5F);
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
            a(playerEntityModel2.head, 0.05F + 0.040000003F * Mth.sin(amount19 * 0.9F), 0.15F * Mth.sin(amount19 * 0.4F), 0.0F, amount20);
            break;
         case CLAP:
            float amount24 = (1.0F + Mth.cos(amount19 * 13.0F)) * 0.5F;
            a(playerEntityModel2.rightArm, -1.2000002F, -(0.27999997F + 0.17000002F * amount24), 0.0F, amount20);
            a(playerEntityModel2.leftArm, -1.2000002F, 0.27999997F + 0.17000002F * amount24, 0.0F, amount20);
            a(playerEntityModel2.head, 0.05F + 0.05F * Mth.sin(amount19 * 13.0F), 0.0F, 0.0F, amount20);
            break;
         case GG:
            a(playerEntityModel2.rightArm, -2.0500002F, -0.26999998F, -0.29999998F, amount20);
            a(playerEntityModel2.leftArm, 0.0F, 0.0F, -0.050000004F, amount20);
            a(playerEntityModel2.head, 0.5F, -0.25F + 0.1F * Mth.sin(amount19 * 2.2F), 0.0F, amount20);
            a(playerEntityModel2.body, 0.1F, 0.0F, 0.0F, amount20);
            break;
         case FACEPALM:
            a(playerEntityModel2.rightArm, -0.14999999F, 0.0F, 2.3F + 0.1F * Mth.sin(amount19 * 5.0F), amount20);
            a(playerEntityModel2.leftArm, -0.14999999F, 0.0F, -(2.3F + 0.1F * Mth.sin(amount19 * 5.0F + 1.0F)), amount20);
            a(playerEntityModel2.head, -0.22000001F, 0.0F, 0.0F, amount20);
            break;
         case WAVE:
            float amount25 = Math.max(0.0F, Mth.sin(amount19 * 7.0F));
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

   private static void b(PlayerModel playerEntityModel3, float amount27, float amount28) {
      float amount29 = amount27 * amount28;
      playerEntityModel3.head.y += amount29;
      playerEntityModel3.body.y += amount29;
      playerEntityModel3.rightArm.y += amount29;
      playerEntityModel3.leftArm.y += amount29;
      playerEntityModel3.rightLeg.y += amount29;
      playerEntityModel3.leftLeg.y += amount29;
   }
}
