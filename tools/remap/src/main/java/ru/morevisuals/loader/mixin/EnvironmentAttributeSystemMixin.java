package ru.morevisuals.loader.mixin;

import net.minecraft.util.math.Vec3d;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.WeightedAttributeList;
import net.minecraft.world.attribute.WorldEnvironmentAttributeAccess;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;

@Mixin(WorldEnvironmentAttributeAccess.class)
public abstract class EnvironmentAttributeSystemMixin {
   @Inject(
      method = "getAttributeValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/world/attribute/WeightedAttributeList;)Ljava/lang/Object;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void morevisuals$value(
      EnvironmentAttribute<?> attribute, Vec3d pos, @Nullable WeightedAttributeList interpolator, CallbackInfoReturnable<Object> cir
   ) {
      MvHooks.EnvAttribute h = MvHooks.environment;
      if (h != MvHooks.NO_ENV) {
         Object v = cir.getReturnValue();
         Object w = h.adjust(this, attribute, v);
         if (w != v) {
            cir.setReturnValue(w);
         }
      }
   }

   @Inject(method = "getAttributeValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;)Ljava/lang/Object;", at = @At("RETURN"), cancellable = true)
   private void morevisuals$dimension(EnvironmentAttribute<?> attribute, CallbackInfoReturnable<Object> cir) {
      MvHooks.EnvAttribute h = MvHooks.environment;
      if (h != MvHooks.NO_ENV) {
         Object v = cir.getReturnValue();
         Object w = h.adjust(this, attribute, v);
         if (w != v) {
            cir.setReturnValue(w);
         }
      }
   }
}
