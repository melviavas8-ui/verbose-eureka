package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.entity.state.ItemStackEntityRenderState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.morevisuals.loader.MvHooks;

@Mixin(ItemStackEntityRenderState.class)
public abstract class ItemClusterRenderStateMixin {
   @ModifyExpressionValue(
      method = "update",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/state/ItemStackEntityRenderState;getRenderedAmount(I)I"),
      require = 0
   )
   private int morevisuals$copies(int copies, @Local(argsOnly = true) Entity entity) {
      MvHooks.Optimize o = MvHooks.optimize;
      return o == null ? copies : o.itemCopies(copies, entity);
   }
}
