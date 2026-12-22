package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.morevisuals.loader.MvHooks;

@Mixin(Display.class)
public abstract class DisplayCullMixin {
   @ModifyReturnValue(method = "affectedByCulling()Z", at = @At("RETURN"), require = 0)
   private boolean morevisuals$cull(boolean culled) {
      MvHooks.Optimize o = MvHooks.optimize;
      return culled || o != null && o.displayReach((Display)(Object)this) > 0.0;
   }

   @ModifyReturnValue(method = "getBoundingBoxForCulling", at = @At("RETURN"), require = 0)
   private AABB morevisuals$box(AABB box) {
      MvHooks.Optimize o = MvHooks.optimize;
      if (o != null && !(box.getSize() > 0.01)) {
         Display self = (Display)(Object)this;
         double r = o.displayReach(self);
         if (r <= 0.0) {
            return box;
         }

         double x = self.getX();
         double y = self.getY();
         double z = self.getZ();
         return new AABB(x - r, y - r, z - r, x + r, y + r, z + r);
      } else {
         return box;
      }
   }
}
