package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(ItemClusterRenderState.class)
public abstract class ItemClusterRenderStateMixin {
   @ModifyExpressionValue(
      method = "extractItemGroupRenderState",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/state/ItemClusterRenderState;getRenderedAmount(I)I"),
      require = 0
   )
   private int qjangle$copies(int copies, @Local(argsOnly = true) Entity entity) {
      QjangleHooks.Optimize o = QjangleHooks.optimize;
      return o == null ? copies : o.itemCopies(copies, entity);
   }
}
