package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;

@Mixin(BlockEntityRenderManager.class)
public abstract class BlockEntityRenderDispatcherMixin {
   @Inject(method = "getRenderState", at = @At("HEAD"), cancellable = true, require = 0)
   private void morevisuals$behindWalls(CallbackInfoReturnable<BlockEntityRenderState> cir, @Local(argsOnly = true) BlockEntity blockEntity) {
      MvHooks.Optimize o = MvHooks.optimize;
      if (o != null && o.blockEntityHidden(blockEntity)) {
         cir.setReturnValue(null);
      }
   }
}
