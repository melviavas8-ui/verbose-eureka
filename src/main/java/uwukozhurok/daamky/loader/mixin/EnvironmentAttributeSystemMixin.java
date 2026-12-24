package uwukozhurok.daamky.loader.mixin;

import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.SpatialAttributeInterpolator;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(EnvironmentAttributeSystem.class)
public abstract class EnvironmentAttributeSystemMixin {
   @Inject(
      method = "getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/attribute/SpatialAttributeInterpolator;)Ljava/lang/Object;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void qjangle$value(
      EnvironmentAttribute<?> attribute, Vec3 pos, @Nullable SpatialAttributeInterpolator interpolator, CallbackInfoReturnable<Object> cir
   ) {
      QjangleHooks.EnvAttribute h = QjangleHooks.environment;
      if (h != QjangleHooks.NO_ENV) {
         Object v = cir.getReturnValue();
         Object w = h.adjust(this, attribute, v);
         if (w != v) {
            cir.setReturnValue(w);
         }
      }
   }

   @Inject(method = "getDimensionValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;)Ljava/lang/Object;", at = @At("RETURN"), cancellable = true)
   private void qjangle$dimension(EnvironmentAttribute<?> attribute, CallbackInfoReturnable<Object> cir) {
      QjangleHooks.EnvAttribute h = QjangleHooks.environment;
      if (h != QjangleHooks.NO_ENV) {
         Object v = cir.getReturnValue();
         Object w = h.adjust(this, attribute, v);
         if (w != v) {
            cir.setReturnValue(w);
         }
      }
   }
}
