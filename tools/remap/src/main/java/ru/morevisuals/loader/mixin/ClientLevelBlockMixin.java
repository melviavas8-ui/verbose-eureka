package ru.morevisuals.loader.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(ClientWorld.class)
public abstract class ClientLevelBlockMixin {
   @Inject(
      method = "updateListeners(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;I)V",
      at = @At("HEAD"),
      require = 0
   )
   private void morevisuals$changed(BlockPos pos, BlockState before, BlockState after, int flags, CallbackInfo ci) {
      MvHooks.Optimize o = MvHooks.optimize;
      if (o != null) {
         o.blockChanged(pos, before, after);
      }
   }
}
