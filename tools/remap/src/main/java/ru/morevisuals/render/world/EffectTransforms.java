package ru.morevisuals.render.world;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.morevisuals.cosmetics.CosmeticRenderer;
import ru.morevisuals.cosmetics.HatFeature;

public final class EffectTransforms {
   private final Entry b_recovered1;
   public int rm;
   private final CosmeticRenderer.Entry2 b_recovered2 = CosmeticRenderer.Entry2.a();
   private final EffectGeometry a = new EffectGeometry();
   private final Vec3d d;

   public MatrixStack a(double amount, double amount2, double amount3, float amount4, float amount5, float amount6, float amount7) {
      MatrixStack matrices = new MatrixStack();
      matrices.peek().getPositionMatrix().set(this.b_recovered1.getPositionMatrix());
      matrices.peek().getNormalMatrix().set(this.b_recovered1.getNormalMatrix());
      matrices.translate((float)(amount - this.d.x), (float)(amount2 - this.d.y), (float)(amount3 - this.d.z));
      if (amount4 != 0.0F) {
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(amount4));
      }

      if (amount5 != 0.0F) {
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(amount5));
      }

      if (amount6 != 0.0F) {
         matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(amount6));
      }

      if (amount7 != 1.0F) {
         matrices.scale(amount7, amount7, amount7);
      }

      return matrices;
   }

   public MatrixStack a(Vec3d vec3d, float amount8, float amount9, float amount10, float amount11) {
      return this.a(vec3d.x, vec3d.y, vec3d.z, amount8, amount9, amount10, amount11);
   }

   public EffectTransforms(Entry entry, Vec3d vec3d2) {
      this.b_recovered1 = entry;
      this.d = vec3d2;
   }

   public static float a(double amount12, double amount13) {
      return (float)Math.toDegrees(Math.atan2(amount12, amount13));
   }

   public boolean v() {
      return this.b_recovered2.dk();
   }

   public boolean a(String text, MatrixStack matrices2, int value, float amount14, float amount15) {
      CosmeticRenderer cosmeticRenderer = CosmeticRenderer.a_method27(text);
      if (cosmeticRenderer == null) {
         return false;
      }

      cosmeticRenderer.a(matrices2, this.b_recovered2, value & 16777215, new CosmeticRenderer.Data(HatFeature.a(), HatFeature.s(), amount14, amount15, 1.0F), this.a);
      this.rm++;
      return true;
   }

   public void a(VertexConsumerProvider vertexConsumerProvider) {
      if (!this.b_recovered2.dk()) {
         this.b_recovered2.b(vertexConsumerProvider.getBuffer(CosmeticRenderer.d_recovered2));
      }

      if (!this.a.az()) {
         this.a.c(vertexConsumerProvider.getBuffer(EffectRenderLayers.a));
      }
   }

   public boolean a(String text2, MatrixStack matrices3, int value2) {
      return this.a(text2, matrices3, value2, 0.0F, 0.0F);
   }

   public static Vec3d a(float amount16, float amount17, float amount18, float amount19, float amount20, float amount21, float amount22) {
      Quaternionf quaternionf = new Quaternionf().rotateY(amount16 * 0.017453294F).rotateX(amount17 * 0.017453294F).rotateZ(amount18 * 0.017453294F);
      Vector3f vector3f = quaternionf.transform(new Vector3f(amount20, amount21, amount22).mul(amount19 / 16.0F));
      return new Vec3d(vector3f.x, vector3f.y, vector3f.z);
   }
}
