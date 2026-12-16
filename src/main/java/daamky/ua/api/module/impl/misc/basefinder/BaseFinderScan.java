package daamky.ua.api.module.impl.misc.basefinder;

import daamky.ua.utils.string.chat.ChatMessage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/** Looks for containers around the player while the bot digs and reports new ones in the chat. */
public final class BaseFinderScan {
   private static final int RADIUS = 70;
   private static final Set<String> known = new HashSet<>();

   public static final String[] KIND_NAMES = {"Chest", "Trapped chest", "Ender chest", "Shulker", "Barrel", "Hopper"};

   private BaseFinderScan() {
   }

   public static void reset() {
      known.clear();
   }

   public static void notifyText(String text) {
      if (text == null || text.isEmpty()) {
         return;
      }

      ChatMessage.brandmessage(text.replace("\n", " | "));
   }

   public static void scan(Minecraft client) {
      if (!BaseFinderConfig.notifyFinds || client.player == null || client.level == null) {
         return;
      }

      String anarchy = BaseFinderScore.read(client);
      BlockPos player = client.player.blockPosition();
      Map<Integer, List<BlockPos>> fresh = new TreeMap<>();
      int minChunkX = player.getX() - RADIUS >> 4;
      int maxChunkX = player.getX() + RADIUS >> 4;
      int minChunkZ = player.getZ() - RADIUS >> 4;
      int maxChunkZ = player.getZ() + RADIUS >> 4;
      for (int cx = minChunkX; cx <= maxChunkX; cx++) {
         for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
            if (!client.level.hasChunk(cx, cz)) {
               continue;
            }

            LevelChunk chunk = client.level.getChunk(cx, cz);
            for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
               BlockPos pos = entry.getKey();
               if (pos.distSqr(player) > RADIUS * RADIUS) {
                  continue;
               }

               int kind = kindOf(client.level.getBlockState(pos).getBlock());
               if (kind < 0 || (BaseFinderConfig.findMask & 1 << kind) == 0) {
                  continue;
               }

               String key = anarchy + ":" + pos.getX() + ":" + pos.getY() + ":" + pos.getZ();
               if (known.add(key)) {
                  fresh.computeIfAbsent(kind, ignored -> new ArrayList<>()).add(pos.immutable());
               }
            }
         }
      }

      if (fresh.isEmpty()) {
         return;
      }

      StringBuilder text = new StringBuilder();
      for (Map.Entry<Integer, List<BlockPos>> entry : fresh.entrySet()) {
         List<BlockPos> positions = entry.getValue();
         BlockPos found = nearest(player, positions);
         text.append(KIND_NAMES[entry.getKey()]);
         if (positions.size() > 1) {
            text.append(" x").append(positions.size());
         }

         text.append(": ").append(found.getX()).append(' ').append(found.getY()).append(' ').append(found.getZ()).append("; ");
      }

      text.append(anarchy);
      notifyText(text.toString());
   }

   private static BlockPos nearest(BlockPos player, List<BlockPos> positions) {
      BlockPos best = positions.get(0);
      double bestDist = best.distSqr(player);
      for (int i = 1; i < positions.size(); i++) {
         BlockPos candidate = positions.get(i);
         double dist = candidate.distSqr(player);
         if (dist < bestDist) {
            best = candidate;
            bestDist = dist;
         }
      }

      return best;
   }

   private static int kindOf(Block block) {
      if (block instanceof ShulkerBoxBlock) {
         return 3;
      } else if (block == Blocks.TRAPPED_CHEST) {
         return 1;
      } else if (block == Blocks.CHEST) {
         return 0;
      } else if (block == Blocks.ENDER_CHEST) {
         return 2;
      } else if (block == Blocks.BARREL) {
         return 4;
      } else {
         return block == Blocks.HOPPER ? 5 : -1;
      }
   }
}
