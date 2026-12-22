package ru.morevisuals.render.geometry;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.util.math.Box;
import org.joml.Vector3f;

public final class BoxRenderer {
   public static void a(MatrixStack matrices, VertexConsumer vertexConsumer, Box box, double amount, double amount2, int value, float amount3) {
      double amount4 = Math.min(amount2, box.getLengthX() * amount);
      double amount5 = Math.min(amount2, box.getLengthY() * amount);
      double amount6 = Math.min(amount2, box.getLengthZ() * amount);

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
      MatrixStack matrices2, VertexConsumer vertexConsumer2, double amount10, double amount11, double amount12, double amount13, int value2, double amount14, double amount15, int value3, float amount16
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
      MatrixStack matrices3, VertexConsumer vertexConsumer3, double amount22, double amount23, double amount24, double amount25, double amount26, double amount27, int value6, float amount28
   ) {
      Entry entry = matrices3.peek();
      Vector3f vector3f = new Vector3f((float)(amount25 - amount22), (float)(amount26 - amount23), (float)(amount27 - amount24));
      if (!(vector3f.lengthSquared() < 1.0E-12F)) {
         vector3f.normalize();
         vertexConsumer3.vertex(entry, (float)amount22, (float)amount23, (float)amount24).color(value6).normal(entry, vector3f).lineWidth(amount28);
         vertexConsumer3.vertex(entry, (float)amount25, (float)amount26, (float)amount27).color(value6).normal(entry, vector3f).lineWidth(amount28);
      }
   }
}
