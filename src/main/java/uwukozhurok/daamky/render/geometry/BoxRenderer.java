package uwukozhurok.daamky.render.geometry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

public final class BoxRenderer {
   public static void a(PoseStack matrices, VertexConsumer vertexConsumer, AABB box, double amount, double amount2, int value, float amount3) {
      double amount4 = Math.min(amount2, box.getXsize() * amount);
      double amount5 = Math.min(amount2, box.getYsize() * amount);
      double amount6 = Math.min(amount2, box.getZsize() * amount);

      for (int index = 0; index < 8; index++) {
         boolean enabled = (index & 1) != 0;
         boolean enabled2 = (index & 2) != 0;
         boolean enabled3 = (index & 4) != 0;
         double amount7 = enabled ? box.maxX : box.minX;
         double amount8 = enabled2 ? box.maxY : box.minY;
         double amount9 = enabled3 ? box.maxZ : box.minZ;
         a(matrices, vertexConsumer, amount7, amount8, amount9, amount7 + (enabled ? -amount4 : amount4), amount8, amount9, value, amount3);
         a(matrices, vertexConsumer, amount7, amount8, amount9, amount7, amount8 + (enabled2 ? -amount5 : amount5), amount9, value, amount3);
         a(matrices, vertexConsumer, amount7, amount8, amount9, amount7, amount8, amount9 + (enabled3 ? -amount6 : amount6), value, amount3);
      }
   }

   public static void a(
      PoseStack matrices2, VertexConsumer vertexConsumer2, double amount10, double amount11, double amount12, double amount13, int value2, double amount14, double amount15, int value3, float amount16
   ) {
      byte value4 = 64;
      double amount17 = 6.283185307179585 / value2;
      double amount18 = amount17 * Math.max(0.0, Math.min(1.0, amount14));
      int value5 = Math.max(2, (int)Math.ceil(value4 * amount18 / 6.283185307179585));

      for (int index2 = 0; index2 < value2; index2++) {
         double amount19 = amount15 + index2 * amount17;

         for (int index3 = 0; index3 < value5; index3++) {
            double amount20 = amount19 + amount18 * index3 / value5;
            double amount21 = amount19 + amount18 * (index3 + 1) / value5;
            a(
               matrices2,
               vertexConsumer2,
               amount10 + Math.cos(amount20) * amount13,
               amount11,
               amount12 + Math.sin(amount20) * amount13,
               amount10 + Math.cos(amount21) * amount13,
               amount11,
               amount12 + Math.sin(amount21) * amount13,
               value3,
               amount16
            );
         }
      }
   }

   private BoxRenderer() {
   }

   public static void a(
      PoseStack matrices3, VertexConsumer vertexConsumer3, double amount22, double amount23, double amount24, double amount25, double amount26, double amount27, int value6, float amount28
   ) {
      Pose entry = matrices3.last();
      Vector3f vector3f = new Vector3f((float)(amount25 - amount22), (float)(amount26 - amount23), (float)(amount27 - amount24));
      if (!(vector3f.lengthSquared() < 1.0E-12F)) {
         vector3f.normalize();
         vertexConsumer3.addVertex(entry, (float)amount22, (float)amount23, (float)amount24).setColor(value6).setNormal(entry, vector3f).setLineWidth(amount28);
         vertexConsumer3.addVertex(entry, (float)amount25, (float)amount26, (float)amount27).setColor(value6).setNormal(entry, vector3f).setLineWidth(amount28);
      }
   }
}
