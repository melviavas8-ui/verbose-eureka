package ru.morevisuals.world;

import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;

public final class ItemPhysicsFeature extends Feature implements MvHooks.ItemPhysics {
   public int oz;
   public int io;
   public static final String gh = "world.item_physics";

   public ItemPhysicsFeature() {
      super(
         FeatureDescriptor.b("world.item_physics").a(FeatureCategory.WORLD).a("grid").a(0, 0).c("item physics", "itemphysics", "физика предметов", "предметы плашмя", "дроп").a()
      );
   }

   @Override
   protected void ah() {
      if (MvHooks.itemPhysics == this) {
         MvHooks.itemPhysics = null;
      }
   }

   @Override
   public boolean place(MatrixStack matrices, ItemEntityRenderState itemEntityRenderState, boolean enabled, boolean enabled2) {
      if (enabled2) {
         return false;
      }

      Box modelBoundingBox = itemEntityRenderState.itemRenderState.getModelBoundingBox();
      float amount = (float)modelBoundingBox.getLengthZ();
      boolean enabled3 = amount <= 0.0625F;
      float amount2 = itemEntityRenderState.uniqueOffset * 57.295795F * 7.0F % 360.0F;
      if (enabled) {
         if (enabled3) {
            float amount3 = amount * 1.5F * Math.max(0, itemEntityRenderState.renderedAmount - 1) / 2.0F;
            matrices.translate(0.0F, amount / 2.0F + 0.011999999F + amount3, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(amount2));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            this.oz++;
         } else {
            matrices.translate(0.0F, (float)(-modelBoundingBox.minY), 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(amount2));
         }
      } else {
         float amount4 = itemEntityRenderState.age * 22.0F + amount2;
         matrices.translate(0.0F, (float)(-modelBoundingBox.minY * 0.5 + 0.05999999999999999), 0.0F);
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(amount2));
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(amount4));
         matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(amount4 * 0.35F));
      }

      this.io++;
      return true;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      MvHooks.itemPhysics = this;
   }
}
