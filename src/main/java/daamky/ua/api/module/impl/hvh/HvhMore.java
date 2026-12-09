package daamky.ua.api.module.impl.hvh;

import daamky.ua.api.events.annotation.SubscribeEvent;
import daamky.ua.api.events.impl.AttackEvent;
import daamky.ua.api.events.impl.PacketEvent;
import daamky.ua.api.module.Module;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.api.settings.impl.StringSetting;
import daamky.ua.utils.inventory.interaction.PlayerInteractionHelper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/** HvH batch 2: packet, world and crystal modules. */
public final class HvhMore {
   private HvhMore() {
   }

   private static final Minecraft MC = HvH.MC;

   public static List<Module> all() {
      return List.of(
         new Velocity(), new Criticals(), new Blink(), new PacketCanceller(), new PacketLogger(), new NoRotate(), new SoundBlocker(),
         new SafeWalk(), new Scaffold(), new AirPlace(), new AutoTool(), new SpeedMine(), new FakePlayer(), new MiddleClickExtra(),
         new MessageAura(), new Timer(), new AntiAnchor(), new AntiBed(), new AntiAnvil(), new AutoCity(), new CrystalAura(),
         new BowAimbot(), new Nuker(), new LiquidFiller(), new SpawnProofer(), new EndermanLook()
      );
   }

   private static int blockItemSlot() {
      for (int i = 0; i < 9; i++) {
         ItemStack s = MC.player.getInventory().getItem(i);
         if (s.getItem() instanceof BlockItem bi && !bi.getBlock().defaultBlockState().hasBlockEntity() && !(bi.getBlock() instanceof net.minecraft.world.level.block.FallingBlock)) {
            return i;
         }
      }

      return -1;
   }

   private static Player nearest(double range) {
      Player best = null;
      for (Player p : MC.level.players()) {
         if (p == MC.player || !p.isAlive() || MC.player.distanceTo(p) > range) {
            continue;
         }

         if (best == null || MC.player.distanceTo(p) < MC.player.distanceTo(best)) {
            best = p;
         }
      }

      return best;
   }

   // ------------------------------------------------------------------ packets

   public static final class Velocity extends HvH.Hvh {
      private final NumberSetting horizontal = this.num("Horizontal %", 0.0, 0.0, 100.0, 1.0);
      private final NumberSetting vertical = this.num("Vertical %", 0.0, 0.0, 100.0, 1.0);

      public Velocity() {
         super("Velocity", "Scales knockback (0% = none).");
      }

      @SubscribeEvent
      private void onPacket(PacketEvent e) {
         if (!HvH.ready() || !e.isReceive() || !(e.getPacket() instanceof ClientboundSetEntityMotionPacket p) || p.getId() != MC.player.getId()) {
            return;
         }

         e.cancel();
         Vec3 m = p.getMovement();
         double h = this.horizontal.getValue() / 100.0;
         double v = this.vertical.getValue() / 100.0;
         if (h > 0.0 || v > 0.0) {
            MC.execute(() -> MC.player.setDeltaMovement(MC.player.getDeltaMovement().add(m.x * h, m.y * v, m.z * h)));
         }
      }
   }

   public static final class Criticals extends HvH.Hvh {
      private final ModeSetting mode = this.mode("Mode", "Packet", "Packet", "Mini jump");

      public Criticals() {
         super("Criticals", "Every hit is a critical.");
      }

      @SubscribeEvent
      private void onAttack(AttackEvent e) {
         if (!HvH.ready() || !MC.player.onGround() || MC.player.isInWater() || MC.player.isInLava() || !(e.getTarget() instanceof LivingEntity)) {
            return;
         }

         double x = MC.player.getX(), y = MC.player.getY(), z = MC.player.getZ();
         if (this.mode.is("Packet")) {
            MC.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y + 0.0625, z, false, MC.player.horizontalCollision));
            MC.getConnection().send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, MC.player.horizontalCollision));
         } else {
            MC.player.setDeltaMovement(MC.player.getDeltaMovement().x, 0.2, MC.player.getDeltaMovement().z);
         }
      }
   }

   public static final class Blink extends HvH.Hvh {
      private final NumberSetting maxSeconds = this.num("Auto release (s, 0=off)", 0.0, 0.0, 30.0, 1.0);
      private final List<Packet<?>> queue = new ArrayList<>();
      private boolean flushing;
      private int ticks;

      public Blink() {
         super("Blink", "Holds your movement packets until you turn it off.");
      }

      @SubscribeEvent
      private void onPacket(PacketEvent e) {
         if (!this.flushing && e.isSend() && e.getPacket() instanceof ServerboundMovePlayerPacket) {
            this.queue.add(e.getPacket());
            e.cancel();
         }
      }

      @Override
      public void onTick(Minecraft c) {
         if (this.maxSeconds.getValue() > 0.0 && ++this.ticks >= this.maxSeconds.getValue() * 20.0) {
            this.setEnabled(false);
         }
      }

      @Override
      protected void onEnable() {
         this.queue.clear();
         this.ticks = 0;
      }

      @Override
      protected void onDisable() {
         this.flushing = true;
         if (MC.getConnection() != null) {
            for (Packet<?> p : this.queue) {
               PlayerInteractionHelper.sendPacketWithOutEvent(p);
            }
         }

         this.queue.clear();
         this.flushing = false;
      }
   }

   public static final class PacketCanceller extends HvH.Hvh {
      private final BooleanSetting move = this.bool("Movement", false);
      private final BooleanSetting actions = this.bool("Player actions", false);
      private final BooleanSetting interact = this.bool("Interact", false);

      public PacketCanceller() {
         super("PacketCanceller", "Cancels the chosen outgoing packets.");
      }

      @SubscribeEvent
      private void onPacket(PacketEvent e) {
         if (!e.isSend()) {
            return;
         }

         Packet<?> p = e.getPacket();
         if (this.move.getValue() && p instanceof ServerboundMovePlayerPacket
            || this.actions.getValue() && p instanceof ServerboundPlayerCommandPacket
            || this.interact.getValue() && p instanceof ServerboundInteractPacket) {
            e.cancel();
         }
      }
   }

   public static final class PacketLogger extends HvH.Hvh {
      private final BooleanSetting sent = this.bool("Sent", true);
      private final BooleanSetting received = this.bool("Received", false);
      private final BooleanSetting chat = this.bool("Show in chat", false);

      public PacketLogger() {
         super("PacketLogger", "Logs packet names to the log (and chat).");
      }

      @SubscribeEvent
      private void onPacket(PacketEvent e) {
         if (e.isSend() ? !this.sent.getValue() : !this.received.getValue()) {
            return;
         }

         String line = (e.isSend() ? "[C->S] " : "[S->C] ") + e.getPacket().getClass().getSimpleName();
         System.out.println("[HvH PacketLogger] " + line);
         if (this.chat.getValue() && MC.gui != null) {
            MC.gui.getChat().addMessage(Component.literal(line));
         }
      }
   }

   public static final class NoRotate extends HvH.Hvh {
      private float yaw, pitch;
      private boolean restore;

      public NoRotate() {
         super("NoRotate", "Ignores the server rotating your camera.");
      }

      @SubscribeEvent
      private void onPacket(PacketEvent e) {
         if (e.isReceive() && e.getPacket() instanceof ClientboundPlayerPositionPacket && MC.player != null) {
            this.restore = true;
         }
      }

      @Override
      public void onTick(Minecraft c) {
         if (c.player == null) {
            return;
         }

         if (this.restore) {
            c.player.setYRot(this.yaw);
            c.player.setXRot(this.pitch);
            this.restore = false;
         }

         this.yaw = c.player.getYRot();
         this.pitch = c.player.getXRot();
      }
   }

   public static final class SoundBlocker extends HvH.Hvh {
      private final StringSetting filter = this.register(new StringSetting("Sound contains", "Part of the sound id to block.", "explode", 32));

      public SoundBlocker() {
         super("SoundBlocker", "Blocks sounds whose id contains the text.");
      }

      @SubscribeEvent
      private void onPacket(PacketEvent e) {
         if (e.isReceive() && e.getPacket() instanceof ClientboundSoundPacket p) {
            String id = p.getSound().value().location().getPath();
            String f = this.filter.getValue().trim();
            if (!f.isEmpty() && id.contains(f)) {
               e.cancel();
            }
         }
      }
   }

   // ------------------------------------------------------------------ movement / player

   public static final class SafeWalk extends HvH.Hvh {
      public SafeWalk() {
         super("SafeWalk", "Stops you at the edge of a block.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (HvH.ready() && c.player.onGround() && !c.player.isShiftKeyDown()) {
            Vec3 v = c.player.getDeltaMovement();
            if (c.level.noCollision(c.player, c.player.getBoundingBox().move(v.x, -0.6, v.z))) {
               c.player.setDeltaMovement(0.0, v.y, 0.0);
            }
         }
      }
   }

   public static final class Scaffold extends HvH.Hvh {
      private final BooleanSetting tower = this.bool("Tower", true);
      private final BooleanSetting safe = this.bool("Only when moving", false);

      public Scaffold() {
         super("Scaffold", "Places blocks under your feet.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         int slot = blockItemSlot();
         if (slot < 0 || this.safe.getValue() && c.player.input.getMoveVector().length() == 0) {
            return;
         }

         BlockPos below = c.player.blockPosition().below();
         if (HvH.replaceable(below) && HvH.place(below, slot) && this.tower.getValue() && c.options.keyJump.isDown()) {
            Vec3 v = c.player.getDeltaMovement();
            c.player.setDeltaMovement(v.x * 0.3, 0.42, v.z * 0.3);
         }
      }
   }

   public static final class AirPlace extends HvH.Hvh {
      private final NumberSetting range = this.num("Range", 5.0, 2.0, 8.0, 0.5);
      private boolean wasDown;

      public AirPlace() {
         super("AirPlace", "Places the held block in mid-air where you look.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         boolean down = c.options.keyUse.isDown();
         if (down && !this.wasDown && c.screen == null && c.player.getMainHandItem().getItem() instanceof BlockItem) {
            Vec3 eye = c.player.getEyePosition();
            BlockPos pos = BlockPos.containing(eye.add(c.player.getLookAngle().scale(this.range.getValue())));
            if (HvH.replaceable(pos)) {
               c.gameMode.useItemOn(c.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
               c.player.swing(InteractionHand.MAIN_HAND);
            }
         }

         this.wasDown = down;
      }
   }

   public static final class AutoTool extends HvH.Hvh {
      private int prev = -1;

      public AutoTool() {
         super("AutoTool", "Picks the fastest tool for the block you mine.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         if (c.options.keyAttack.isDown() && c.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockState state = c.level.getBlockState(hit.getBlockPos());
            int best = c.player.getInventory().getSelectedSlot();
            float speed = c.player.getInventory().getItem(best).getDestroySpeed(state);
            for (int i = 0; i < 9; i++) {
               float s = c.player.getInventory().getItem(i).getDestroySpeed(state);
               if (s > speed) {
                  speed = s;
                  best = i;
               }
            }

            if (best != c.player.getInventory().getSelectedSlot()) {
               if (this.prev < 0) {
                  this.prev = c.player.getInventory().getSelectedSlot();
               }

               c.player.getInventory().setSelectedSlot(best);
            }
         } else if (this.prev >= 0) {
            c.player.getInventory().setSelectedSlot(this.prev);
            this.prev = -1;
         }
      }
   }

   public static final class SpeedMine extends HvH.Hvh {
      private final NumberSetting mult = this.num("Multiplier", 2.0, 1.0, 10.0, 0.25);

      public SpeedMine() {
         super("SpeedMine", "Breaks blocks faster.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (HvH.ready() && c.player.getAttribute(Attributes.BLOCK_BREAK_SPEED) != null) {
            c.player.getAttribute(Attributes.BLOCK_BREAK_SPEED).setBaseValue(this.mult.getValue());
         }
      }

      @Override
      protected void onDisable() {
         if (MC.player != null && MC.player.getAttribute(Attributes.BLOCK_BREAK_SPEED) != null) {
            MC.player.getAttribute(Attributes.BLOCK_BREAK_SPEED).setBaseValue(1.0);
         }
      }
   }

   public static final class FakePlayer extends HvH.Hvh {
      private RemotePlayer dummy;

      public FakePlayer() {
         super("FakePlayer", "Spawns a training dummy at your position.");
      }

      @Override
      protected void onEnable() {
         if (!HvH.ready()) {
            return;
         }

         ClientLevel level = MC.level;
         this.dummy = new RemotePlayer(level, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Dummy"));
         this.dummy.copyPosition(MC.player);
         this.dummy.setHealth(20.0F);
         level.addEntity(this.dummy);
      }

      @Override
      protected void onDisable() {
         if (this.dummy != null && MC.level != null) {
            MC.level.removeEntity(this.dummy.getId(), Entity.RemovalReason.DISCARDED);
         }

         this.dummy = null;
      }
   }

   public static final class MiddleClickExtra extends HvH.Hvh {
      private boolean wasDown;

      public MiddleClickExtra() {
         super("MiddleClickExtra", "Middle click throws an ender pearl.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready() || c.screen != null) {
            return;
         }

         boolean down = GLFW.glfwGetMouseButton(c.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
         if (down && !this.wasDown) {
            int slot = HvH.hotbar(Items.ENDER_PEARL);
            if (slot >= 0) {
               int prev = c.player.getInventory().getSelectedSlot();
               c.player.getInventory().setSelectedSlot(slot);
               c.gameMode.useItem(c.player, InteractionHand.MAIN_HAND);
               c.player.getInventory().setSelectedSlot(prev);
            }
         }

         this.wasDown = down;
      }
   }

   public static final class MessageAura extends HvH.Hvh {
      private final StringSetting message = this.register(new StringSetting("Message", "Sent as /msg to new players.", "Daamky on top", 64));
      private final NumberSetting range = this.num("Range", 40.0, 5.0, 128.0, 1.0);
      private final Set<java.util.UUID> told = new HashSet<>();

      public MessageAura() {
         super("MessageAura", "Whispers a message to players that come near.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready() || c.level.getGameTime() % 20 != 0) {
            return;
         }

         for (Player p : c.level.players()) {
            if (p != c.player && c.player.distanceTo(p) <= this.range.getValue() && this.told.add(p.getUUID())) {
               c.getConnection().sendCommand("msg " + p.getGameProfile().name() + " " + this.message.getValue());
               return;
            }
         }
      }

      @Override
      protected void onDisable() {
         this.told.clear();
      }
   }

   public static final class Timer extends HvH.Hvh {
      private final NumberSetting speed = this.num("Speed", 2.0, 0.1, 10.0, 0.1);

      public Timer() {
         super("Timer", "Changes the game speed.");
      }

      @Override
      public void onTick(Minecraft c) {
         daamky.ua.api.module.impl.movement.Timer.setBoostMultiplier(this.speed.getFloat());
      }

      @Override
      protected void onDisable() {
         daamky.ua.api.module.impl.movement.Timer.resetBoostMultiplier();
      }
   }

   // ------------------------------------------------------------------ anti-trap

   private abstract static class Cover extends HvH.Hvh {
      private final ModeSetting block = this.mode("Block", "Obsidian", "Obsidian", "Crying Obsidian", "Netherite Block", "Ender Chest");

      protected Cover(String name, String desc) {
         super(name, desc);
      }

      abstract boolean danger();

      abstract List<BlockPos> spots(BlockPos feet);

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready() || !this.danger()) {
            return;
         }

         int slot = HvH.blockSlot(this.block.getValue());
         if (slot < 0) {
            return;
         }

         for (BlockPos p : this.spots(c.player.blockPosition())) {
            if (HvH.place(p, slot)) {
               return;
            }
         }
      }

      static boolean near(Block block, int r) {
         BlockPos o = MC.player.blockPosition();
         for (BlockPos p : BlockPos.betweenClosed(o.offset(-r, -r, -r), o.offset(r, r, r))) {
            if (MC.level.getBlockState(p).is(block)) {
               return true;
            }
         }

         return false;
      }
   }

   public static final class AntiAnchor extends Cover {
      public AntiAnchor() {
         super("AntiAnchor", "Covers your head when a respawn anchor is near.");
      }

      @Override
      boolean danger() {
         return near(Blocks.RESPAWN_ANCHOR, 7);
      }

      @Override
      List<BlockPos> spots(BlockPos feet) {
         return List.of(feet.above(2), feet.above().north(), feet.above().south(), feet.above().east(), feet.above().west());
      }
   }

   public static final class AntiBed extends Cover {
      public AntiBed() {
         super("AntiBed", "Covers your head when a bed is near.");
      }

      @Override
      boolean danger() {
         BlockPos o = MC.player.blockPosition();
         for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, -4, -6), o.offset(6, 4, 6))) {
            if (MC.level.getBlockState(p).is(net.minecraft.tags.BlockTags.BEDS)) {
               return true;
            }
         }

         return false;
      }

      @Override
      List<BlockPos> spots(BlockPos feet) {
         return List.of(feet.above(2), feet.above().north(), feet.above().south(), feet.above().east(), feet.above().west());
      }
   }

   public static final class AntiAnvil extends Cover {
      public AntiAnvil() {
         super("AntiAnvil", "Roofs you in when an anvil is above.");
      }

      @Override
      boolean danger() {
         BlockPos head = MC.player.blockPosition().above(2);
         for (int i = 0; i < 6; i++) {
            if (MC.level.getBlockState(head.above(i)).is(net.minecraft.tags.BlockTags.ANVIL)) {
               return true;
            }
         }

         for (Entity e : MC.level.getEntities(MC.player, MC.player.getBoundingBox().inflate(0.5, 6.0, 0.5))) {
            if (e instanceof net.minecraft.world.entity.item.FallingBlockEntity) {
               return true;
            }
         }

         return false;
      }

      @Override
      List<BlockPos> spots(BlockPos feet) {
         return List.of(feet.above(2), feet.above(3));
      }
   }

   // ------------------------------------------------------------------ combat

   public static final class AutoCity extends HvH.Hvh {
      private final NumberSetting range = this.num("Range", 5.0, 2.0, 6.0, 0.5);
      private BlockPos mining;

      public AutoCity() {
         super("AutoCity", "Mines the surround block of the nearest enemy.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         Player t = nearest(this.range.getValue() + 2.0);
         if (t == null) {
            this.mining = null;
            return;
         }

         if (this.mining == null || c.level.getBlockState(this.mining).isAir()) {
            this.mining = null;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               BlockPos p = t.blockPosition().relative(d);
               if (c.level.getBlockState(p).is(Blocks.OBSIDIAN) && c.player.getEyePosition().distanceTo(Vec3.atCenterOf(p)) <= this.range.getValue()) {
                  this.mining = p;
                  break;
               }
            }
         }

         if (this.mining != null) {
            int best = c.player.getInventory().getSelectedSlot();
            float speed = 0.0F;
            for (int i = 0; i < 9; i++) {
               float s = c.player.getInventory().getItem(i).getDestroySpeed(c.level.getBlockState(this.mining));
               if (s > speed) {
                  speed = s;
                  best = i;
               }
            }

            c.player.getInventory().setSelectedSlot(best);
            c.gameMode.continueDestroyBlock(this.mining, Direction.UP);
            c.player.swing(InteractionHand.MAIN_HAND);
         }
      }
   }

   public static final class CrystalAura extends HvH.Hvh {
      private final NumberSetting targetRange = this.num("Target range", 8.0, 3.0, 12.0, 0.5);
      private final NumberSetting placeRange = this.num("Place range", 5.0, 2.0, 6.0, 0.5);
      private final NumberSetting breakRange = this.num("Break range", 5.0, 2.0, 6.0, 0.5);
      private final NumberSetting minOwnDistance = this.num("Min own distance", 2.0, 0.0, 5.0, 0.5);
      private final NumberSetting delay = this.num("Delay (ticks)", 1.0, 0.0, 10.0, 1.0);
      private final BooleanSetting rotate = this.bool("Rotate", true);
      private int timer;

      public CrystalAura() {
         super("CrystalAura", "Places and breaks end crystals around the nearest enemy.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready() || this.timer-- > 0) {
            return;
         }

         Player target = nearest(this.targetRange.getValue());
         if (target == null) {
            return;
         }

         // 1) break crystals that are close to the target
         EndCrystal bestCrystal = null;
         for (Entity e : c.level.getEntities(c.player, c.player.getBoundingBox().inflate(this.breakRange.getValue()))) {
            if (e instanceof EndCrystal cr && cr.distanceTo(target) <= 6.0F && c.player.distanceTo(cr) <= this.breakRange.getValue()) {
               if (bestCrystal == null || cr.distanceTo(target) < bestCrystal.distanceTo(target)) {
                  bestCrystal = cr;
               }
            }
         }

         if (bestCrystal != null) {
            this.look(bestCrystal.position());
            c.gameMode.attack(c.player, bestCrystal);
            c.player.swing(InteractionHand.MAIN_HAND);
            this.timer = (int)this.delay.getValue().doubleValue();
            return;
         }

         // 2) place a crystal on the base block that is closest to the target
         boolean offhand = c.player.getOffhandItem().is(Items.END_CRYSTAL);
         int slot = offhand ? -2 : HvH.hotbar(Items.END_CRYSTAL);
         if (slot == -1) {
            return;
         }

         BlockPos origin = c.player.blockPosition();
         int r = (int)Math.ceil(this.placeRange.getValue());
         BlockPos bestBase = null;
         double bestDist = Double.MAX_VALUE;
         for (BlockPos p : BlockPos.betweenClosed(origin.offset(-r, -3, -r), origin.offset(r, 3, r))) {
            BlockState st = c.level.getBlockState(p);
            if (!st.is(Blocks.OBSIDIAN) && !st.is(Blocks.BEDROCK)) {
               continue;
            }

            BlockPos up = p.above();
            if (!c.level.getBlockState(up).isAir() || !c.level.getBlockState(up.above()).isAir()) {
               continue;
            }

            Vec3 center = Vec3.atCenterOf(up);
            if (c.player.getEyePosition().distanceTo(center) > this.placeRange.getValue() || c.player.position().distanceTo(center) < this.minOwnDistance.getValue()) {
               continue;
            }

            if (!c.level.getEntities(null, new net.minecraft.world.phys.AABB(up)).isEmpty()) {
               continue;
            }

            double d = center.distanceTo(target.position());
            if (d < bestDist) {
               bestDist = d;
               bestBase = p.immutable();
            }
         }

         if (bestBase != null) {
            this.look(Vec3.atCenterOf(bestBase.above()));
            InteractionHand hand = offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            int prev = c.player.getInventory().getSelectedSlot();
            if (!offhand) {
               c.player.getInventory().setSelectedSlot(slot);
            }

            c.gameMode.useItemOn(c.player, hand, new BlockHitResult(Vec3.atCenterOf(bestBase).add(0.0, 0.5, 0.0), Direction.UP, bestBase, false));
            c.player.swing(hand);
            if (!offhand) {
               c.player.getInventory().setSelectedSlot(prev);
            }

            this.timer = (int)this.delay.getValue().doubleValue();
         }
      }

      private void look(Vec3 pos) {
         if (!this.rotate.getValue()) {
            return;
         }

         Vec3 d = pos.subtract(MC.player.getEyePosition());
         float yaw = (float)(Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0);
         float pitch = (float)-Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
         MC.player.setYRot(yaw);
         MC.player.setXRot(pitch);
      }
   }

   public static final class BowAimbot extends HvH.Hvh {
      private final NumberSetting range = this.num("Range", 60.0, 10.0, 120.0, 1.0);

      public BowAimbot() {
         super("BowAimbot", "Aims the bow at the nearest player.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready() || !c.player.isUsingItem() || !(c.player.getUseItem().is(Items.BOW) || c.player.getUseItem().is(Items.CROSSBOW))) {
            return;
         }

         Player t = nearest(this.range.getValue());
         if (t == null) {
            return;
         }

         double dist = c.player.distanceTo(t);
         Vec3 lead = t.position().add(t.getDeltaMovement().scale(dist / 2.5)).add(0.0, t.getBbHeight() * 0.5, 0.0);
         Vec3 d = lead.subtract(c.player.getEyePosition());
         double flat = Math.hypot(d.x, d.z);
         double drop = dist * dist * 0.0055;
         c.player.setYRot((float)(Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0));
         c.player.setXRot((float)-Math.toDegrees(Math.atan2(d.y + drop, flat)));
      }
   }

   // ------------------------------------------------------------------ world

   public static final class Nuker extends HvH.Hvh {
      private final NumberSetting range = this.num("Range", 4.0, 1.0, 6.0, 0.5);
      private final ModeSetting mode = this.mode("Mode", "All", "All", "Flatten");

      public Nuker() {
         super("Nuker", "Breaks blocks around you.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         int r = (int)Math.ceil(this.range.getValue());
         BlockPos o = c.player.blockPosition();
         BlockPos best = null;
         double bestD = Double.MAX_VALUE;
         for (BlockPos p : BlockPos.betweenClosed(o.offset(-r, -r, -r), o.offset(r, r, r))) {
            BlockState st = c.level.getBlockState(p);
            if (st.isAir() || st.getDestroySpeed(c.level, p) < 0.0F || !st.getFluidState().isEmpty()) {
               continue;
            }

            if (this.mode.is("Flatten") && p.getY() < o.getY()) {
               continue;
            }

            double d = c.player.getEyePosition().distanceTo(Vec3.atCenterOf(p));
            if (d <= this.range.getValue() && d < bestD) {
               bestD = d;
               best = p.immutable();
            }
         }

         if (best != null) {
            c.gameMode.continueDestroyBlock(best, Direction.UP);
            c.player.swing(InteractionHand.MAIN_HAND);
         }
      }
   }

   public static final class LiquidFiller extends HvH.Hvh {
      private final NumberSetting range = this.num("Range", 4.0, 1.0, 6.0, 0.5);
      private final NumberSetting perTick = this.num("Blocks per tick", 2.0, 1.0, 8.0, 1.0);

      public LiquidFiller() {
         super("LiquidFiller", "Fills lava and water sources with blocks.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         int slot = blockItemSlot();
         if (slot < 0) {
            return;
         }

         int r = (int)Math.ceil(this.range.getValue());
         BlockPos o = c.player.blockPosition();
         int placed = 0;
         for (BlockPos p : BlockPos.betweenClosed(o.offset(-r, -r, -r), o.offset(r, r, r))) {
            if (placed >= this.perTick.getValue()) {
               return;
            }

            if (c.level.getFluidState(p).isSource() && c.player.getEyePosition().distanceTo(Vec3.atCenterOf(p)) <= this.range.getValue() && HvH.place(p.immutable(), slot)) {
               placed++;
            }
         }
      }
   }

   public static final class SpawnProofer extends HvH.Hvh {
      private final NumberSetting range = this.num("Range", 4.0, 1.0, 6.0, 0.5);

      public SpawnProofer() {
         super("SpawnProofer", "Places torches on dark spots.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!HvH.ready()) {
            return;
         }

         int slot = HvH.hotbar(Items.TORCH);
         if (slot < 0) {
            return;
         }

         int r = (int)Math.ceil(this.range.getValue());
         BlockPos o = c.player.blockPosition();
         for (BlockPos p : BlockPos.betweenClosed(o.offset(-r, -2, -r), o.offset(r, 2, r))) {
            BlockPos up = p.above();
            if (c.level.getBlockState(p).isSolidRender() && c.level.getBlockState(up).isAir()
               && c.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, up) < 1
               && c.player.getEyePosition().distanceTo(Vec3.atCenterOf(up)) <= this.range.getValue() && HvH.place(up.immutable(), slot)) {
               return;
            }
         }
      }
   }

   public static final class EndermanLook extends HvH.Hvh {
      public EndermanLook() {
         super("EndermanLook", "Looks at the ground when you aim at an enderman (no aggro).");
      }

      @Override
      public void onTick(Minecraft c) {
         if (HvH.ready() && c.crosshairPickEntity instanceof EnderMan) {
            c.player.setXRot(90.0F);
         }
      }
   }
}
