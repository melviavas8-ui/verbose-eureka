package uwukozhurok.daamky.world;

import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.phys.AABB;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;

public final class ItemPhysicsFeature extends Feature implements QjangleHooks.ItemPhysics {
   public int oz;
   public int io;
   public static final String gh = "world.item_physics";

   public ItemPhysicsFeature() {
      super(
         FeatureDescriptor.b("world.item_physics").a(FeatureCategory.RENDER).a("grid").a(0, 0).c("item physics", "itemphysics", "физика предметов", "предметы плашмя", "дроп").a()
      );
   }

   @Override
   protected void ah() {
      if (QjangleHooks.itemPhysics == this) {
         QjangleHooks.itemPhysics = null;
      }
   }

   @Override
   public boolean place(PoseStack matrices, ItemEntityRenderState itemEntityRenderState, boolean enabled, boolean enabled2) {
      if (enabled2) {
         return false;
      }

      AABB modelBoundingBox = itemEntityRenderState.item.getModelBoundingBox();
      float amount = (float)modelBoundingBox.getZsize();
      boolean enabled3 = amount <= 0.0625F;
      float amount2 = itemEntityRenderState.bobOffset * 57.295795F * 7.0F % 360.0F;
      if (enabled) {
         if (enabled3) {
            float amount3 = amount * 1.5F * Math.max(0, itemEntityRenderState.count - 1) / 2.0F;
            matrices.translate(0.0F, amount / 2.0F + 0.011999999F + amount3, 0.0F);
            matrices.mulPose(Axis.YP.rotationDegrees(amount2));
            matrices.mulPose(Axis.XP.rotationDegrees(90.0F));
            this.oz++;
         } else {
            matrices.translate(0.0F, (float)(-modelBoundingBox.minY), 0.0F);
            matrices.mulPose(Axis.YP.rotationDegrees(amount2));
         }
      } else {
         float amount4 = itemEntityRenderState.ageInTicks * 22.0F + amount2;
         matrices.translate(0.0F, (float)(-modelBoundingBox.minY * 0.5 + 0.05999999999999999), 0.0F);
         matrices.mulPose(Axis.YP.rotationDegrees(amount2));
         matrices.mulPose(Axis.XP.rotationDegrees(amount4));
         matrices.mulPose(Axis.ZP.rotationDegrees(amount4 * 0.35F));
      }

      this.io++;
      return true;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      QjangleHooks.itemPhysics = this;
   }
}
