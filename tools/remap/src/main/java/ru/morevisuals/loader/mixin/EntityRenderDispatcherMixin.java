package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.function.Predicate;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.morevisuals.loader.MvHooks;

@Mixin(EntityRenderManager.class)
public abstract class EntityRenderDispatcherMixin {
   @ModifyReturnValue(method = "shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z", at = @At("RETURN"), require = 0)
   private boolean morevisuals$behindWalls(boolean draw, Entity entity, Frustum frustum, double x, double y, double z) {
      if (!draw) {
         return false;
      }

      Predicate<Entity> taken = MvHooks.bodies;
      if (taken != null && taken.test(entity)) {
         return false;
      }

      MvHooks.Optimize o = MvHooks.optimize;
      return o == null || !o.entityHidden(entity, x, y, z);
   }
}
