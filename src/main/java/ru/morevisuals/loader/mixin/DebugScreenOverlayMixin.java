package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.morevisuals.loader.MvHooks;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin {
   @WrapOperation(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntry;display(Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/chunk/LevelChunk;)V"
      )
   )
   private void morevisuals$streamer(DebugScreenEntry entry, DebugScreenDisplayer out, Level level, LevelChunk client, LevelChunk server, Operation<Void> original) {
      if (MvHooks.streamer && hides(entry)) {
         if (entry == DebugScreenEntries.getEntry(DebugScreenEntries.PLAYER_POSITION)) {
            out.addLine("XYZ: •••");
         }
      } else {
         original.call(new Object[]{entry, out, level, client, server});
      }
   }

   private static boolean hides(DebugScreenEntry e) {
      return e == DebugScreenEntries.getEntry(DebugScreenEntries.PLAYER_POSITION)
         || e == DebugScreenEntries.getEntry(DebugScreenEntries.PLAYER_SECTION_POSITION)
         || e == DebugScreenEntries.getEntry(DebugScreenEntries.LOOKING_AT_BLOCK)
         || e == DebugScreenEntries.getEntry(DebugScreenEntries.LOOKING_AT_FLUID)
         || e == DebugScreenEntries.getEntry(DebugScreenEntries.LOOKING_AT_ENTITY)
         || e == DebugScreenEntries.getEntry(DebugScreenEntries.HEIGHTMAP);
   }
}
