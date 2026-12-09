package daamky.ua.api.module.impl.hvh;

import daamky.ua.api.events.annotation.SubscribeEvent;
import daamky.ua.api.events.impl.PacketEvent;
import daamky.ua.api.module.Module;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.api.settings.impl.StringSetting;
import daamky.ua.mixin.accessor.MinecraftAccessor;
import daamky.ua.utils.inventory.interaction.PlayerInteractionHelper;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** HvH batch 3: modules that only needed tick or packet hooks. */
public final class HvhExtra {
   private HvhExtra() {
   }

   private static final Minecraft MC = HvH.MC;

   public static List<Module> all() {
      return List.of(
         new Hitboxes(), new NoSlow(), new GhostHand(), new TridentBoost(), new ServerSpoof(), new EXPThrower(), new AutoMend(),
         new Flamethrower(), new VeinMiner(), new EChestFarmer(), new StashFinder()
      );
   }

   public static final class Hitboxes extends HvH.Hvh {
      private final NumberSetting expand = this.num("Expand", 0.5, 0.0, 3.0, 0.05);
      private final NumberSetting reach = this.num("Reach", 3.0, 2.0, 6.0, 0.1);
      private boolean wasDown;

      public Hitboxes() {
         super("Hitboxes", "Lets you hit players slightly outside their real hitbox.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         boolean down = c.options.keyAttack.isDown();
         boolean edge = down && !this.wasDown;
         this.wasDown = down;
         if (!edge || c.screen != null || c.crosshairPickEntity != null) {
            return;
         }

         Vec3 eye = c.player.getEyePosition();
         Vec3 end = eye.add(c.player.getLookAngle().scale(this.reach.getValue()));
         double best = Double.MAX_VALUE;
         Entity target = null;
         double e = this.expand.getValue();
         for (Entity en : c.level.getEntities(c.player, c.player.getBoundingBox().inflate(this.reach.getValue() + e + 1.0), x -> x instanceof Player && x.isAlive())) {
            var hit = en.getBoundingBox().inflate(e).clip(eye, end);
            if (hit.isPresent()) {
               double d = eye.distanceToSqr(hit.get());
               if (d < best) {
                  best = d;
                  target = en;
               }
            }
         }

         if (target != null) {
            c.gameMode.attack(c.player, target);
            c.player.swing(InteractionHand.MAIN_HAND);
         }
      }
   }

   public static final class NoSlow extends HvH.Hvh {
      private final NumberSetting boost = this.num("Boost", 4.0, 1.0, 5.0, 0.25);
      private final NumberSetting cap = this.num("Max speed", 0.22, 0.1, 0.5, 0.01);

      public NoSlow() {
         super("NoSlow", "Reduces the slowdown while using items.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready() || !c.player.isUsingItem() || c.player.isPassenger() || c.player.input.getMoveVector().length() == 0) {
            return;
         }

         Vec3 v = c.player.getDeltaMovement();
         double h = Math.hypot(v.x, v.z);
         if (h > 1.0E-4) {
            double f = Math.min(this.boost.getValue(), this.cap.getValue() / h);
            if (f > 1.0) {
               c.player.setDeltaMovement(v.x * f, v.y, v.z * f);
            }
         }
      }
   }

   public static final class GhostHand extends HvH.Hvh {
      private final NumberSetting reach = this.num("Reach", 5.0, 2.0, 6.0, 0.5);
      private boolean wasDown;

      public GhostHand() {
         super("GhostHand", "Opens containers through walls.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         boolean down = c.options.keyUse.isDown();
         boolean edge = down && !this.wasDown;
         this.wasDown = down;
         if (!edge || c.screen != null) {
            return;
         }

         if (c.hitResult instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK && c.level.getBlockState(h.getBlockPos()).getMenuProvider(c.level, h.getBlockPos()) != null) {
            return;
         }

         Vec3 eye = c.player.getEyePosition();
         Vec3 look = c.player.getLookAngle();
         for (double d = 0.5; d <= this.reach.getValue(); d += 0.1) {
            BlockPos p = BlockPos.containing(eye.add(look.scale(d)));
            BlockState st = c.level.getBlockState(p);
            if (!st.isAir() && st.getMenuProvider(c.level, p) != null) {
               c.gameMode.useItemOn(c.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false));
               c.player.swing(InteractionHand.MAIN_HAND);
               return;
            }
         }
      }
   }

   public static final class TridentBoost extends HvH.Hvh {
      private final NumberSetting multiplier = this.num("Multiplier", 2.0, 1.0, 6.0, 0.25);
      private boolean wasSpin;

      public TridentBoost() {
         super("TridentBoost", "Riptide launches you farther.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         boolean spin = c.player.isAutoSpinAttack();
         if (spin && !this.wasSpin) {
            Vec3 v = c.player.getDeltaMovement();
            double m = this.multiplier.getValue();
            c.player.setDeltaMovement(v.x * m, v.y * m, v.z * m);
         }

         this.wasSpin = spin;
      }
   }

   public static final class ServerSpoof extends HvH.Hvh {
      private final StringSetting brand = this.register(new StringSetting("Brand", "Client brand sent to the server.", "vanilla", 32));

      public ServerSpoof() {
         super("ServerSpoof", "Spoofs the client brand.");
      }

      @SubscribeEvent
      private void onPacket(PacketEvent e) {
         if (e.isSend() && e.getPacket() instanceof ServerboundCustomPayloadPacket p && p.payload() instanceof BrandPayload bp && !bp.brand().equals(this.brand.getValue())) {
            e.cancel();
            PlayerInteractionHelper.sendPacketWithOutEvent(new ServerboundCustomPayloadPacket(new BrandPayload(this.brand.getValue())));
         }
      }
   }

   public static final class EXPThrower extends HvH.Hvh {
      public EXPThrower() {
         super("EXPThrower", "While you hold an XP bottle and right click, throws it at your feet at full speed.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (HvH.ready() && c.player.getMainHandItem().is(Items.EXPERIENCE_BOTTLE) && c.options.keyUse.isDown()) {
            c.player.setXRot(90.0F);
            c.getConnection().send(new ServerboundMovePlayerPacket.Rot(c.player.getYRot(), 90.0F, c.player.onGround(), c.player.horizontalCollision));
            ((MinecraftAccessor)c).daamky$setRightClickDelay(0);
         }
      }
   }

   public static final class AutoMend extends HvH.Hvh {
      private int cooldown;

      public AutoMend() {
         super("AutoMend", "Moves a damaged mending item to the offhand (pair with AutoEXP).");
      }

      private static boolean mendable(ItemStack s) {
         return !s.isEmpty() && s.isDamaged() && EnchantmentHelper.has(s, EnchantmentEffectComponents.REPAIR_WITH_XP);
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready() || this.cooldown-- > 0 || mendable(c.player.getOffhandItem()) || HvH.hotbar(Items.EXPERIENCE_BOTTLE) < 0) {
            return;
         }

         for (int i = 0; i < 36; i++) {
            if (mendable(c.player.getInventory().getItem(i))) {
               HvH.swap(i, 40);
               this.cooldown = 5;
               return;
            }
         }
      }
   }

   public static final class Flamethrower extends HvH.Hvh {
      private final NumberSetting range = this.num("Range", 4.0, 1.0, 5.0, 0.5);
      private int cooldown;

      public Flamethrower() {
         super("Flamethrower", "Sets nearby animals on fire (flint and steel).");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready() || this.cooldown-- > 0) {
            return;
         }

         int slot = HvH.hotbar(Items.FLINT_AND_STEEL);
         if (slot < 0) {
            return;
         }

         for (Entity e : c.level.getEntities(c.player, c.player.getBoundingBox().inflate(this.range.getValue()), x -> x instanceof Animal && x.isAlive() && !x.isOnFire())) {
            BlockPos below = e.blockPosition().below();
            if (c.level.getBlockState(below).isSolidRender() && c.level.getBlockState(below.above()).isAir()) {
               int prev = c.player.getInventory().getSelectedSlot();
               c.player.getInventory().setSelectedSlot(slot);
               c.gameMode.useItemOn(c.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below), Direction.UP, below, false));
               c.player.swing(InteractionHand.MAIN_HAND);
               c.player.getInventory().setSelectedSlot(prev);
               this.cooldown = 4;
               return;
            }
         }
      }
   }

   public static final class VeinMiner extends HvH.Hvh {
      private final NumberSetting reach = this.num("Reach", 5.0, 2.0, 6.0, 0.5);
      private final ArrayDeque<BlockPos> queue = new ArrayDeque<>();
      private BlockPos watching;
      private Block watchedBlock;

      public VeinMiner() {
         super("VeinMiner", "After you mine a block, mines the connected blocks of the same type.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         if (this.watching != null && c.level.getBlockState(this.watching).isAir() && this.watchedBlock != null) {
            for (int dx = -1; dx <= 1; dx++) {
               for (int dy = -1; dy <= 1; dy++) {
                  for (int dz = -1; dz <= 1; dz++) {
                     BlockPos p = this.watching.offset(dx, dy, dz);
                     if (c.level.getBlockState(p).is(this.watchedBlock) && !this.queue.contains(p)) {
                        this.queue.add(p.immutable());
                     }
                  }
               }
            }

            this.watching = null;
         }

         while (!this.queue.isEmpty() && !c.level.getBlockState(this.queue.peek()).is(this.watchedBlock == null ? Blocks.AIR : this.watchedBlock)) {
            this.queue.poll();
         }

         BlockPos next = this.queue.peek();
         if (next != null && c.player.getEyePosition().distanceTo(Vec3.atCenterOf(next)) <= this.reach.getValue()) {
            c.gameMode.continueDestroyBlock(next, Direction.UP);
            c.player.swing(InteractionHand.MAIN_HAND);
            this.watching = next;
         } else if (next != null) {
            this.queue.poll();
         } else if (c.options.keyAttack.isDown() && c.hitResult instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK) {
            this.watching = h.getBlockPos();
            this.watchedBlock = c.level.getBlockState(h.getBlockPos()).getBlock();
         }
      }

      @Override
      protected void onDisable() {
         this.queue.clear();
         this.watching = null;
      }
   }

   public static final class EChestFarmer extends HvH.Hvh {
      public EChestFarmer() {
         super("EChestFarmer", "Places an ender chest in front of you and mines it (needs ender chests and a pickaxe).");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         BlockPos pos = c.player.blockPosition().relative(c.player.getDirection());
         if (c.level.getBlockState(pos).is(Blocks.ENDER_CHEST)) {
            int best = c.player.getInventory().getSelectedSlot();
            float speed = 0.0F;
            for (int i = 0; i < 9; i++) {
               float s = c.player.getInventory().getItem(i).getDestroySpeed(c.level.getBlockState(pos));
               if (s > speed) {
                  speed = s;
                  best = i;
               }
            }

            c.player.getInventory().setSelectedSlot(best);
            c.gameMode.continueDestroyBlock(pos, c.player.getDirection().getOpposite());
            c.player.swing(InteractionHand.MAIN_HAND);
         } else if (HvH.replaceable(pos)) {
            HvH.place(pos, HvH.hotbar(Items.ENDER_CHEST));
         }
      }
   }

   public static final class StashFinder extends HvH.Hvh {
      private final NumberSetting minimum = this.num("Min storage blocks", 4.0, 1.0, 50.0, 1.0);
      private final Set<Long> reported = new HashSet<>();

      public StashFinder() {
         super("StashFinder", "Reports chunks with many chests, barrels, shulkers or hoppers.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready() || c.level.getGameTime() % 40 != 0) {
            return;
         }

         int r = c.options.getEffectiveRenderDistance();
         int cx = c.player.chunkPosition().x, cz = c.player.chunkPosition().z;
         for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
               LevelChunk chunk = c.level.getChunkSource().getChunkNow(x, z);
               if (chunk == null) {
                  continue;
               }

               int count = 0;
               for (BlockEntity be : chunk.getBlockEntities().values()) {
                  if (be instanceof RandomizableContainerBlockEntity) {
                     count++;
                  }
               }

               if (count >= this.minimum.getValue() && this.reported.add(ChunkPos.asLong(x, z))) {
                  c.gui.getChat().addMessage(Component.literal("[HvH StashFinder] " + count + " storage blocks near " + (x * 16 + 8) + ", " + (z * 16 + 8)));
               }
            }
         }
      }

      @Override
      protected void onDisable() {
         this.reported.clear();
      }
   }
}
