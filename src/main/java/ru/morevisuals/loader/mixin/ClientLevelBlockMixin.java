package ru.morevisuals.loader.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(ClientLevel.class)
public abstract class ClientLevelBlockMixin {
   @Inject(
      method = "sendBlockUpdated(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;I)V",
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
