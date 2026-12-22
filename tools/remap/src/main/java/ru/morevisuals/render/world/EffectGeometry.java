package ru.morevisuals.render.world;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class EffectGeometry {
   private final @Nullable Vector3f c;
   private static final Entry a = new MatrixStack().peek();
   private final List<Consumer<VertexConsumer>> ab = new ArrayList();

   private EffectGeometry(Vector3f vector3f) {
      this.c = new Vector3f(vector3f).normalize();
   }

   public void c(VertexConsumer vertexConsumer) {
      for (Consumer<VertexConsumer> consumer : this.ab) {
         consumer.accept(vertexConsumer);
      }

      this.ab.clear();
   }

   private Vector3f a(Vector3f vector3f2) {
      return this.c != null ? new Vector3f(this.c) : new Vector3f(vector3f2).negate().normalize();
   }

   public void a(Entry entry, float amount, float amount2, float amount3, float amount4, int value, int value2, float amount5) {
      Matrix4f positionMatrix = entry.getPositionMatrix();
      float amount6 = amount4 * a(positionMatrix);
      Vector3f vector3f3 = positionMatrix.transformPosition(amount, amount2, amount3, new Vector3f());
      if ((this.c != null || !(vector3f3.lengthSquared() < 1.0E-8F)) && !(amount6 <= 0.0F)) {
         Vector3f vector3f4 = this.a(vector3f3);
         Vector3f vector3f5 = new Vector3f(0.0F, 1.0F, 0.0F).cross(vector3f4, new Vector3f());
         if (vector3f5.lengthSquared() < 1.0E-8F) {
            vector3f5.set(1.0F, 0.0F, 0.0F);
         }

         vector3f5.normalize();
         Vector3f vector3f6 = new Vector3f(vector3f4).cross(vector3f5).normalize();
         this.ab.add(vertexConsumer2 -> EffectRenderLayers.a(a, vertexConsumer2, vector3f3.x, vector3f3.y, vector3f3.z, vector3f5, vector3f6, amount6, value, value2, amount5, 0.0F, 0.0F, 0.0F));
      }
   }

   public void a(Entry entry2, float amount7, float amount8, int value3, int value4, float amount9) {
      MatrixStack matrices = new MatrixStack();
      matrices.peek().getPositionMatrix().set(entry2.getPositionMatrix());
      matrices.peek().getNormalMatrix().set(entry2.getNormalMatrix());
      Entry entry3 = matrices.peek();
      this.ab.add(vertexConsumer3 -> EffectRenderLayers.a(entry3, vertexConsumer3, amount7, amount8, value3, value4, amount9));
   }

   public static float[][] b(float amount10, float amount11, int value5) {
      float[][] values = new float[value5][];

      for (int index = 0; index < value5; index++) {
         double amount12 = 6.283185307179585 * index / value5;
         values[index] = new float[]{(float)Math.cos(amount12) * amount10, amount11, (float)Math.sin(amount12) * amount10};
      }

      return values;
   }

   private static float a(Matrix4f matrix4f) {
      return matrix4f.transformDirection(1.0F, 0.0F, 0.0F, new Vector3f()).length();
   }

   public boolean az() {
      return this.ab.isEmpty();
   }

   public static EffectGeometry a(float amount13, float amount14, float amount15) {
      return new EffectGeometry(new Vector3f(amount13, amount14, amount15));
   }

   public void a(Entry entry4, float[][] values2, boolean enabled, float amount16, float amount17, int value6, float amount18, float amount19, float amount20, int value7) {
      int length2 = values2.length;
      if (length2 >= 2) {
         Matrix4f positionMatrix2 = entry4.getPositionMatrix();
         float amount21 = a(positionMatrix2);
         int value8 = enabled ? length2 + 1 : length2;
         Vector3f[] values3 = new Vector3f[value8];
         Vector3f[] values4 = new Vector3f[value8];

         for (int index2 = 0; index2 < value8; index2++) {
            float[] values5 = values2[index2 % length2];
            values3[index2] = positionMatrix2.transformPosition(values5[0], values5[1], values5[2], new Vector3f());
         }

         for (int index3 = 0; index3 < value8; index3++) {
            Vector3f vector3f7 = enabled ? values3[(index3 - 1 + length2) % length2] : values3[Math.max(0, index3 - 1)];
            Vector3f vector3f8 = enabled ? values3[(index3 + 1) % length2] : values3[Math.min(value8 - 1, index3 + 1)];
            Vector3f vector3f9 = new Vector3f(vector3f8).sub(vector3f7);
            Vector3f vector3f10 = vector3f9.cross(this.a(values3[index3]), new Vector3f());
            float amount22 = (float)index3 / (value8 - 1);
            if (vector3f10.lengthSquared() < 1.0E-14F) {
               vector3f10.set(0.0F, 0.0F, 0.0F);
            } else {
               vector3f10.normalize().mul((amount16 + (amount17 - amount16) * amount22) * amount21);
            }

            values4[index3] = vector3f10;
         }

         for (int index4 = 0; index4 + 1 < value8; index4++) {
            Vector3f vector3f11 = values3[index4];
            Vector3f vector3f12 = values3[index4 + 1];
            Vector3f vector3f13 = values4[index4];
            Vector3f vector3f14 = values4[index4 + 1];
            float amount23 = (float)index4 / (value8 - 1);
            float amount24 = (float)(index4 + 1) / (value8 - 1);
            float amount25 = amount18 + (amount19 - amount18) * amount23;
            float amount26 = amount18 + (amount19 - amount18) * amount24;
            this.ab
               .add(
                  vertexConsumer4 -> EffectRenderLayers.a(
                     a,
                     vertexConsumer4,
                     vector3f11.x,
                     vector3f11.y,
                     vector3f11.z,
                     vector3f13.x,
                     vector3f13.y,
                     vector3f13.z,
                     vector3f12.x,
                     vector3f12.y,
                     vector3f12.z,
                     vector3f14.x,
                     vector3f14.y,
                     vector3f14.z,
                     amount23,
                     amount24,
                     value6,
                     amount25,
                     amount26,
                     amount20,
                     value7
                  )
               );
         }
      }
   }

   public EffectGeometry() {
      this.c = null;
   }
}
