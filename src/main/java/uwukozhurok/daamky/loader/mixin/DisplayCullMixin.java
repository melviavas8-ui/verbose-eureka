package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(Display.class)
public abstract class DisplayCullMixin {
   @ModifyReturnValue(method = "affectedByCulling()Z", at = @At("RETURN"), require = 0)
   private boolean qjangle$cull(boolean culled) {
      QjangleHooks.Optimize o = QjangleHooks.optimize;
      return culled || o != null && o.displayReach((Display)(Object)this) > 0.0;
   }

   @ModifyReturnValue(method = "getBoundingBoxForCulling", at = @At("RETURN"), require = 0)
   private AABB qjangle$box(AABB box) {
      QjangleHooks.Optimize o = QjangleHooks.optimize;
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
