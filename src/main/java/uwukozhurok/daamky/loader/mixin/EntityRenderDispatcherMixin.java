package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.function.Predicate;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
   @ModifyReturnValue(method = "shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z", at = @At("RETURN"), require = 0)
   private boolean qjangle$behindWalls(boolean draw, Entity entity, Frustum frustum, double x, double y, double z) {
      if (!draw) {
         return false;
      }

      Predicate<Entity> taken = QjangleHooks.bodies;
      if (taken != null && taken.test(entity)) {
         return false;
      }

      QjangleHooks.Optimize o = QjangleHooks.optimize;
      return o == null || !o.entityHidden(entity, x, y, z);
   }
}
