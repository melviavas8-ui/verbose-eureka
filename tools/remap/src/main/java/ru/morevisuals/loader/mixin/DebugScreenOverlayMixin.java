package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.hud.DebugHud;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.client.gui.hud.debug.DebugHudEntry;
import net.minecraft.client.gui.hud.debug.DebugHudLines;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.morevisuals.loader.MvHooks;

@Mixin(DebugHud.class)
public abstract class DebugScreenOverlayMixin {
   @WrapOperation(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/debug/DebugHudEntry;render(Lnet/minecraft/client/gui/hud/debug/DebugHudLines;Lnet/minecraft/world/World;Lnet/minecraft/world/chunk/WorldChunk;Lnet/minecraft/world/chunk/WorldChunk;)V"
      )
   )
   private void morevisuals$streamer(DebugHudEntry entry, DebugHudLines out, World level, WorldChunk client, WorldChunk server, Operation<Void> original) {
      if (MvHooks.streamer && hides(entry)) {
         if (entry == DebugHudEntries.get(DebugHudEntries.PLAYER_POSITION)) {
            out.addLine("XYZ: •••");
         }
      } else {
         original.call(new Object[]{entry, out, level, client, server});
      }
   }

   private static boolean hides(DebugHudEntry e) {
      return e == DebugHudEntries.get(DebugHudEntries.PLAYER_POSITION)
         || e == DebugHudEntries.get(DebugHudEntries.PLAYER_SECTION_POSITION)
         || e == DebugHudEntries.get(DebugHudEntries.LOOKING_AT_BLOCK)
         || e == DebugHudEntries.get(DebugHudEntries.LOOKING_AT_FLUID)
         || e == DebugHudEntries.get(DebugHudEntries.LOOKING_AT_ENTITY)
         || e == DebugHudEntries.get(DebugHudEntries.HEIGHTMAP);
   }
}
