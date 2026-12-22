package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.morevisuals.loader.MvHooks;

@Mixin(DisplayEntity.class)
public abstract class DisplayCullMixin {
   @ModifyReturnValue(method = "shouldRender()Z", at = @At("RETURN"), require = 0)
   private boolean morevisuals$cull(boolean culled) {
      MvHooks.Optimize o = MvHooks.optimize;
      return culled || o != null && o.displayReach((DisplayEntity)(Object)this) > 0.0;
   }

   @ModifyReturnValue(method = "getVisibilityBoundingBox", at = @At("RETURN"), require = 0)
   private Box morevisuals$box(Box box) {
      MvHooks.Optimize o = MvHooks.optimize;
      if (o != null && !(box.getAverageSideLength() > 0.01)) {
         DisplayEntity self = (DisplayEntity)(Object)this;
         double r = o.displayReach(self);
         if (r <= 0.0) {
            return box;
         }

         double x = self.getX();
         double y = self.getY();
         double z = self.getZ();
         return new Box(x - r, y - r, z - r, x + r, y + r, z + r);
      } else {
         return box;
      }
   }
}
