package ru.morevisuals.loader.mixin;

import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.SpatialAttributeInterpolator;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;

@Mixin(EnvironmentAttributeSystem.class)
public abstract class EnvironmentAttributeSystemMixin {
   @Inject(
      method = "getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/attribute/SpatialAttributeInterpolator;)Ljava/lang/Object;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void morevisuals$value(
      EnvironmentAttribute<?> attribute, Vec3 pos, @Nullable SpatialAttributeInterpolator interpolator, CallbackInfoReturnable<Object> cir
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

   @Inject(method = "getDimensionValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;)Ljava/lang/Object;", at = @At("RETURN"), cancellable = true)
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
