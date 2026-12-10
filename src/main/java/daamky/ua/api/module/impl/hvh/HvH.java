package daamky.ua.api.module.impl.hvh;

import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.mixin.accessor.MinecraftAccessor;
import daamky.ua.utils.move.MoveUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * HvH category: rage modules ported from Meteor Client. Anti-cheat bypass is not a goal here.
 * Every module is named "HvH <Name>" and lives in {@link ModuleCategory#HVH}.
 */
public final class HvH {
   private HvH() {
   }

   static final Minecraft MC = Minecraft.getInstance();

   /** All modules of this file, in the order they are registered. */
   public static List<Module> all() {
      List<Module> list = new ArrayList<>(HvhMore.all());
      list.addAll(HvhExtra.all());
      list.addAll(List.of(
         new Sprint(), new NoFall(), new Step(), new Flight(), new HighJump(), new LongJump(), new Jesus(), new FastClimb(),
         new Parkour(), new Sneak(), new AirJump(), new Spider(), new ElytraBoost(),
         new Offhand(), new AutoWeapon(), new BowSpam(), new Surround(), new SelfTrap(), new AutoWeb(), new AutoEXP(),
         new AutoGap(), new AutoEat(), new AutoClicker(), new AutoRespawn(), new Reach(), new FastUse(), new Spam(), new AutoReplenish()
      ));
      return list;
   }

   // ------------------------------------------------------------------ helpers

   static boolean ready() {
      return MC.player != null && MC.level != null && MC.gameMode != null && MC.getConnection() != null;
   }

   /** Hotbar slot (0-8) holding the item, or -1. */
   static int hotbar(Item item) {
      for (int i = 0; i < 9; i++) {
         if (MC.player.getInventory().getItem(i).is(item)) {
            return i;
         }
      }

      return -1;
   }

   /** Inventory slot (0-35) holding the item, or -1. */
   static int inventory(Item item) {
      for (int i = 0; i < 36; i++) {
         if (MC.player.getInventory().getItem(i).is(item)) {
            return i;
         }
      }

      return -1;
   }

   static int menuSlot(int invSlot) {
      return invSlot < 9 ? invSlot + 36 : invSlot;
   }

   static void swap(int invSlot, int button) {
      MC.gameMode.handleInventoryMouseClick(MC.player.inventoryMenu.containerId, menuSlot(invSlot), button, ClickType.SWAP, MC.player);
   }

   static boolean replaceable(BlockPos pos) {
      return MC.level.getBlockState(pos).canBeReplaced();
   }

   /** Places the block of the given hotbar slot at pos against any solid neighbour. */
   static boolean place(BlockPos pos, int slot) {
      if (slot < 0 || !replaceable(pos)) {
         return false;
      }

      for (Direction dir : Direction.values()) {
         BlockPos neighbour = pos.relative(dir);
         if (MC.level.getBlockState(neighbour).isAir() || MC.level.getBlockState(neighbour).canBeReplaced()) {
            continue;
         }

         Direction face = dir.getOpposite();
         Vec3 hit = Vec3.atCenterOf(neighbour).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
         int prev = MC.player.getInventory().getSelectedSlot();
         MC.player.getInventory().setSelectedSlot(slot);
         MC.gameMode.useItemOn(MC.player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, neighbour, false));
         MC.player.swing(InteractionHand.MAIN_HAND);
         MC.player.getInventory().setSelectedSlot(prev);
         return true;
      }

      return false;
   }

   static int blockSlot(String mode) {
      Item item = switch (mode) {
         case "Obsidian" -> Items.OBSIDIAN;
         case "Crying Obsidian" -> Items.CRYING_OBSIDIAN;
         case "Netherite Block" -> Items.NETHERITE_BLOCK;
         case "Ender Chest" -> Items.ENDER_CHEST;
         default -> Items.OBSIDIAN;
      };
      int s = hotbar(item);
      if (s < 0 && mode.equals("Obsidian")) {
         s = hotbar(Items.CRYING_OBSIDIAN);
      }

      return s;
   }

   abstract static class Hvh extends Module {
      protected Hvh(String name, String description) {
         super("HvH " + name, description, ModuleCategory.HVH);
      }

      protected BooleanSetting bool(String name, boolean def) {
         return this.register(new BooleanSetting(name, name, def));
      }

      protected NumberSetting num(String name, double def, double min, double max, double step) {
         return this.register(new NumberSetting(name, name, def, min, max, step));
      }

      protected ModeSetting mode(String name, String def, String... modes) {
         return this.register(new ModeSetting(name, name, def, modes));
      }
   }

   // ------------------------------------------------------------------ movement

   public static final class Sprint extends Hvh {
      private final BooleanSetting omni = this.bool("Omni (all directions)", true);

      public Sprint() {
         super("Sprint", "Always sprints.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready() || c.player.isShiftKeyDown() || c.player.getFoodData().getFoodLevel() <= 6) {
            return;
         }

         boolean moving = this.omni.getValue() ? c.player.input.getMoveVector().length() > 0 : c.player.input.getMoveVector().y > 0;
         if (moving && !c.player.horizontalCollision) {
            c.player.setSprinting(true);
         }
      }
   }

   public static final class NoFall extends Hvh {
      private final NumberSetting distance = this.num("Fall distance", 2.0, 1.0, 10.0, 0.5);

      public NoFall() {
         super("NoFall", "Cancels fall damage with an on-ground packet.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready() && !c.player.isFallFlying() && !c.player.onGround() && c.player.fallDistance > this.distance.getValue()) {
            c.getConnection().send(new ServerboundMovePlayerPacket.StatusOnly(true, c.player.horizontalCollision));
            c.player.resetFallDistance();
         }
      }
   }

   public static final class Step extends Hvh {
      private final NumberSetting height = this.num("Height", 2.0, 0.6, 5.0, 0.1);

      public Step() {
         super("Step", "Walk up blocks.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready() && c.player.getAttribute(Attributes.STEP_HEIGHT) != null) {
            c.player.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(this.height.getValue());
         }
      }

      @Override
      protected void onDisable() {
         if (MC.player != null && MC.player.getAttribute(Attributes.STEP_HEIGHT) != null) {
            MC.player.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(0.6);
         }
      }
   }

   public static final class Flight extends Hvh {
      private final NumberSetting speed = this.num("Speed", 1.2, 0.1, 10.0, 0.1);
      private final NumberSetting vertical = this.num("Vertical speed", 0.8, 0.1, 5.0, 0.1);
      private final BooleanSetting noKick = this.bool("Anti kick", true);
      private int tick;

      public Flight() {
         super("Flight", "Vanilla flight.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready() || c.player.isFallFlying()) {
            return;
         }

         double up = c.options.keyJump.isDown() ? this.vertical.getValue() : (c.options.keyShift.isDown() ? -this.vertical.getValue() : 0.0);
         boolean moving = c.player.input.getMoveVector().length() > 0;
         double[] d = moving ? MoveUtil.calculateDirection(this.speed.getValue()) : new double[]{0.0, 0.0};
         if (this.noKick.getValue() && up == 0.0 && ++this.tick % 20 == 0) {
            up = -0.04;
         }

         c.player.setDeltaMovement(d[0], up, d[1]);
         c.player.resetFallDistance();
      }
   }

   public static final class HighJump extends Hvh {
      private final NumberSetting power = this.num("Jump power", 0.9, 0.42, 3.0, 0.05);

      public HighJump() {
         super("HighJump", "Jump much higher.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready() && c.player.onGround() && c.options.keyJump.isDown()) {
            Vec3 v = c.player.getDeltaMovement();
            c.player.setDeltaMovement(v.x, this.power.getValue(), v.z);
         }
      }
   }

   public static final class LongJump extends Hvh {
      private final NumberSetting boost = this.num("Boost", 1.8, 1.0, 5.0, 0.1);
      private boolean wasOnGround;

      public LongJump() {
         super("LongJump", "Boosts forward when you jump.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready()) {
            return;
         }

         boolean ground = c.player.onGround();
         if (this.wasOnGround && !ground && c.player.getDeltaMovement().y > 0.0 && c.player.input.getMoveVector().length() > 0) {
            Vec3 v = c.player.getDeltaMovement();
            c.player.setDeltaMovement(v.x * this.boost.getValue(), v.y, v.z * this.boost.getValue());
         }

         this.wasOnGround = ground;
      }
   }

   public static final class Jesus extends Hvh {
      public Jesus() {
         super("Jesus", "Walk on water and lava.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready() || c.options.keyShift.isDown()) {
            return;
         }

         Vec3 v = c.player.getDeltaMovement();
         if (c.player.isInWater() || c.player.isInLava()) {
            c.player.setDeltaMovement(v.x, c.options.keyJump.isDown() ? 0.3 : 0.11, v.z);
         }
      }
   }

   public static final class FastClimb extends Hvh {
      private final NumberSetting speed = this.num("Speed", 0.3, 0.1, 1.0, 0.05);

      public FastClimb() {
         super("FastClimb", "Climbs ladders and vines faster.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready() && c.player.onClimbable() && (c.player.horizontalCollision || c.options.keyJump.isDown())) {
            Vec3 v = c.player.getDeltaMovement();
            c.player.setDeltaMovement(v.x, this.speed.getValue(), v.z);
         }
      }
   }

   public static final class Parkour extends Hvh {
      public Parkour() {
         super("Parkour", "Jumps automatically at the edge of a block.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready() && c.player.onGround() && !c.player.isShiftKeyDown() && !c.options.keyJump.isDown()
            && c.level.noCollision(c.player, c.player.getBoundingBox().move(0.0, -0.5, 0.0).inflate(-0.001, 0.0, -0.001))) {
            daamky.ua.utils.inventory.interaction.PlayerInteractionHelper.jump();
         }
      }
   }

   public static final class Sneak extends Hvh {
      public Sneak() {
         super("Sneak", "Holds sneak for you.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready()) {
            c.options.keyShift.setDown(true);
         }
      }

      @Override
      protected void onDisable() {
         MC.options.keyShift.setDown(false);
      }
   }

   public static final class AirJump extends Hvh {
      private boolean wasDown;

      public AirJump() {
         super("AirJump", "Jump again while in the air.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready()) {
            return;
         }

         boolean down = c.options.keyJump.isDown();
         if (down && !this.wasDown && !c.player.onGround() && !c.player.isFallFlying()) {
            Vec3 v = c.player.getDeltaMovement();
            c.player.setDeltaMovement(v.x, 0.42, v.z);
         }

         this.wasDown = down;
      }
   }

   public static final class Spider extends Hvh {
      private final NumberSetting speed = this.num("Speed", 0.2, 0.05, 1.0, 0.05);

      public Spider() {
         super("Spider", "Climb walls.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready() && c.player.horizontalCollision && !c.player.isShiftKeyDown()) {
            Vec3 v = c.player.getDeltaMovement();
            c.player.setDeltaMovement(v.x, this.speed.getValue(), v.z);
         }
      }
   }

   public static final class ElytraBoost extends Hvh {
      private final NumberSetting power = this.num("Power", 0.08, 0.01, 0.5, 0.01);
      private final NumberSetting maxSpeed = this.num("Max speed", 2.5, 0.5, 8.0, 0.1);

      public ElytraBoost() {
         super("ElytraBoost", "Accelerates while gliding (hold forward).");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready() && c.player.isFallFlying() && c.options.keyUp.isDown()) {
            Vec3 v = c.player.getDeltaMovement();
            if (v.length() < this.maxSpeed.getValue()) {
               Vec3 look = c.player.getLookAngle().scale(this.power.getValue());
               c.player.setDeltaMovement(v.add(look));
            }
         }
      }
   }

   // ------------------------------------------------------------------ combat

   public static final class Offhand extends Hvh {
      private final ModeSetting item = this.mode("Item", "Totem", "Totem", "Crystal", "Golden Apple", "Shield");
      private final NumberSetting health = this.num("Totem below HP", 12.0, 0.0, 20.0, 1.0);
      private int cooldown;

      public Offhand() {
         super("Offhand", "Keeps the chosen item in the offhand.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready() || this.cooldown-- > 0) {
            return;
         }

         Item want = switch (this.item.getValue()) {
            case "Crystal" -> Items.END_CRYSTAL;
            case "Golden Apple" -> Items.GOLDEN_APPLE;
            case "Shield" -> Items.SHIELD;
            default -> Items.TOTEM_OF_UNDYING;
         };
         if (c.player.getHealth() + c.player.getAbsorptionAmount() <= this.health.getValue()) {
            want = Items.TOTEM_OF_UNDYING;
         }

         if (c.player.getOffhandItem().is(want)) {
            return;
         }

         int slot = inventory(want);
         if (slot >= 0) {
            swap(slot, 40);
            this.cooldown = 2;
         }
      }
   }

   public static final class AutoWeapon extends Hvh {
      private final ModeSetting weapon = this.mode("Weapon", "Sword", "Sword", "Axe", "Mace");
      private int prev = -1;

      public AutoWeapon() {
         super("AutoWeapon", "Switches to a weapon while you attack.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready()) {
            return;
         }

         boolean attacking = c.options.keyAttack.isDown() && c.hitResult != null && c.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY;
         if (!attacking) {
            if (this.prev >= 0) {
               c.player.getInventory().setSelectedSlot(this.prev);
               this.prev = -1;
            }

            return;
         }

         for (int i = 0; i < 9; i++) {
            ItemStack s = c.player.getInventory().getItem(i);
            boolean ok = switch (this.weapon.getValue()) {
               case "Axe" -> s.is(ItemTags.AXES);
               case "Mace" -> s.is(Items.MACE);
               default -> s.is(ItemTags.SWORDS);
            };
            if (ok) {
               if (this.prev < 0) {
                  this.prev = c.player.getInventory().getSelectedSlot();
               }

               c.player.getInventory().setSelectedSlot(i);
               return;
            }
         }
      }
   }

   public static final class BowSpam extends Hvh {
      private final NumberSetting charge = this.num("Charge ticks", 4.0, 3.0, 20.0, 1.0);

      public BowSpam() {
         super("BowSpam", "Releases and redraws the bow as fast as possible.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready() && c.player.isUsingItem() && c.player.getUseItem().is(Items.BOW) && c.player.getTicksUsingItem() >= this.charge.getValue()) {
            c.gameMode.releaseUsingItem(c.player);
            c.gameMode.useItem(c.player, c.player.getUsedItemHand());
         }
      }
   }

   public static final class Surround extends Hvh {
      private final ModeSetting block = this.mode("Block", "Obsidian", "Obsidian", "Crying Obsidian", "Netherite Block", "Ender Chest");
      private final NumberSetting perTick = this.num("Blocks per tick", 4.0, 1.0, 8.0, 1.0);
      private final BooleanSetting floor = this.bool("Floor", false);
      private final BooleanSetting center = this.bool("Center", true);

      public Surround() {
         super("Surround", "Surrounds your feet with blocks.");
      }

      @Override
      protected void onEnable() {
         if (ready() && this.center.getValue() && MC.player.onGround()) {
            BlockPos p = MC.player.blockPosition();
            MC.player.setPos(p.getX() + 0.5, MC.player.getY(), p.getZ() + 0.5);
         }
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready()) {
            return;
         }

         int slot = blockSlot(this.block.getValue());
         if (slot < 0) {
            return;
         }

         BlockPos feet = c.player.blockPosition();
         List<BlockPos> targets = new ArrayList<>();
         if (this.floor.getValue()) {
            targets.add(feet.below());
         }

         for (Direction d : Direction.Plane.HORIZONTAL) {
            targets.add(feet.relative(d));
         }

         int placed = 0;
         for (BlockPos p : targets) {
            if (placed >= this.perTick.getValue()) {
               break;
            }

            if (place(p, slot)) {
               placed++;
            } else if (replaceable(p) && replaceable(p.below())) {
               // build a support block first so the wall can be attached
               if (place(p.below(), slot)) {
                  placed++;
               }
            }
         }
      }
   }

   public static final class SelfTrap extends Hvh {
      private final ModeSetting block = this.mode("Block", "Obsidian", "Obsidian", "Crying Obsidian", "Netherite Block", "Ender Chest");
      private final ModeSetting top = this.mode("Top", "Full", "Full", "Top only", "Face only");
      private final NumberSetting perTick = this.num("Blocks per tick", 4.0, 1.0, 8.0, 1.0);

      public SelfTrap() {
         super("SelfTrap", "Traps your head with blocks.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready()) {
            return;
         }

         int slot = blockSlot(this.block.getValue());
         if (slot < 0) {
            return;
         }

         BlockPos head = c.player.blockPosition().above();
         List<BlockPos> targets = new ArrayList<>();
         if (!this.top.getValue().equals("Face only")) {
            targets.add(head.above());
         }

         if (!this.top.getValue().equals("Top only")) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
               targets.add(head.relative(d));
            }
         }

         int placed = 0;
         for (BlockPos p : targets) {
            if (placed >= this.perTick.getValue()) {
               break;
            }

            if (place(p, slot)) {
               placed++;
            }
         }
      }
   }

   public static final class AutoWeb extends Hvh {
      private final NumberSetting range = this.num("Range", 4.0, 1.0, 6.0, 0.5);
      private final BooleanSetting head = this.bool("Also head", false);

      public AutoWeb() {
         super("AutoWeb", "Places cobwebs on nearby enemies.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready()) {
            return;
         }

         int slot = hotbar(Items.COBWEB);
         if (slot < 0) {
            return;
         }

         Player best = null;
         for (Player p : c.level.players()) {
            if (p == c.player || !p.isAlive() || c.player.distanceTo(p) > this.range.getValue()) {
               continue;
            }

            if (best == null || c.player.distanceTo(p) < c.player.distanceTo(best)) {
               best = p;
            }
         }

         if (best != null) {
            BlockPos feet = best.blockPosition();
            if (!place(feet, slot) && this.head.getValue()) {
               place(feet.above(), slot);
            }
         }
      }
   }

   public static final class AutoEXP extends Hvh {
      private final NumberSetting delay = this.num("Delay (ticks)", 1.0, 0.0, 10.0, 1.0);
      private final BooleanSetting onlyDamaged = this.bool("Only when armor damaged", true);
      private int timer;
      private float savedPitch;

      public AutoEXP() {
         super("AutoEXP", "Throws experience bottles at your feet to mend armor.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready() || this.timer-- > 0) {
            return;
         }

         if (this.onlyDamaged.getValue()) {
            boolean damaged = false;
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
               ItemStack a = c.player.getItemBySlot(s);
               if (a.isDamaged()) {
                  damaged = true;
               }
            }

            if (!damaged) {
               return;
            }
         }

         int slot = hotbar(Items.EXPERIENCE_BOTTLE);
         if (slot < 0) {
            return;
         }

         int prev = c.player.getInventory().getSelectedSlot();
         this.savedPitch = c.player.getXRot();
         c.player.setXRot(90.0F);
         c.getConnection().send(new ServerboundMovePlayerPacket.Rot(c.player.getYRot(), 90.0F, c.player.onGround(), c.player.horizontalCollision));
         c.player.getInventory().setSelectedSlot(slot);
         c.gameMode.useItem(c.player, InteractionHand.MAIN_HAND);
         c.player.getInventory().setSelectedSlot(prev);
         c.player.setXRot(this.savedPitch);
         this.timer = (int)this.delay.getValue().doubleValue();
      }
   }

   private abstract static class Eater extends Hvh {
      protected int prev = -1;
      protected boolean eating;

      protected Eater(String name, String desc) {
         super(name, desc);
      }

      abstract boolean need();

      abstract boolean good(ItemStack s);

      @Override
      public void onTick(Minecraft c) {
         if (!ready()) {
            return;
         }

         if (!this.eating) {
            if (!this.need()) {
               return;
            }

            for (int i = 0; i < 9; i++) {
               if (this.good(c.player.getInventory().getItem(i))) {
                  this.prev = c.player.getInventory().getSelectedSlot();
                  c.player.getInventory().setSelectedSlot(i);
                  this.eating = true;
                  break;
               }
            }

            if (!this.eating) {
               return;
            }
         }

         if (this.need() && this.good(c.player.getMainHandItem())) {
            c.options.keyUse.setDown(true);
         } else {
            this.stop();
         }
      }

      protected void stop() {
         MC.options.keyUse.setDown(false);
         if (this.prev >= 0 && MC.player != null) {
            MC.player.getInventory().setSelectedSlot(this.prev);
         }

         this.prev = -1;
         this.eating = false;
      }

      @Override
      protected void onDisable() {
         this.stop();
      }
   }

   public static final class AutoGap extends Eater {
      private final NumberSetting health = this.num("Eat below HP", 14.0, 1.0, 20.0, 1.0);
      private final BooleanSetting enchanted = this.bool("Prefer enchanted", true);

      public AutoGap() {
         super("AutoGap", "Eats golden apples when your health is low.");
      }

      @Override
      boolean need() {
         return MC.player.getHealth() <= this.health.getValue();
      }

      @Override
      boolean good(ItemStack s) {
         return s.is(Items.ENCHANTED_GOLDEN_APPLE) || (!this.enchanted.getValue() || hotbar(Items.ENCHANTED_GOLDEN_APPLE) < 0) && s.is(Items.GOLDEN_APPLE);
      }
   }

   public static final class AutoEat extends Eater {
      private final NumberSetting hunger = this.num("Eat at hunger", 14.0, 1.0, 19.0, 1.0);

      public AutoEat() {
         super("AutoEat", "Eats food when you are hungry.");
      }

      @Override
      boolean need() {
         return MC.player.getFoodData().getFoodLevel() <= this.hunger.getValue();
      }

      @Override
      boolean good(ItemStack s) {
         return s.get(net.minecraft.core.component.DataComponents.FOOD) != null && !s.is(Items.GOLDEN_APPLE) && !s.is(Items.ENCHANTED_GOLDEN_APPLE)
            && !s.is(Items.CHORUS_FRUIT) && !s.is(Items.POISONOUS_POTATO) && !s.is(Items.PUFFERFISH) && !s.is(Items.SPIDER_EYE);
      }
   }

   public static final class AutoClicker extends Hvh {
      private final NumberSetting delay = this.num("Delay (ticks)", 1.0, 0.0, 20.0, 1.0);
      private final BooleanSetting cooldown = this.bool("Wait for cooldown", false);
      private int timer;

      public AutoClicker() {
         super("AutoClicker", "Attacks the entity you look at while the attack key is held.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready() || !c.options.keyAttack.isDown() || this.timer-- > 0) {
            return;
         }

         Entity e = c.crosshairPickEntity;
         if (e instanceof LivingEntity && e.isAlive() && (!this.cooldown.getValue() || c.player.getAttackStrengthScale(0.5F) >= 1.0F)) {
            c.gameMode.attack(c.player, e);
            c.player.swing(InteractionHand.MAIN_HAND);
            this.timer = (int)this.delay.getValue().doubleValue();
         }
      }
   }

   public static final class AutoRespawn extends Hvh {
      public AutoRespawn() {
         super("AutoRespawn", "Respawns immediately.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (c.player != null && c.screen instanceof DeathScreen) {
            c.player.respawn();
            c.setScreen(null);
         }
      }
   }

   public static final class Reach extends Hvh {
      private final NumberSetting entity = this.num("Entity reach", 6.0, 3.0, 12.0, 0.5);
      private final NumberSetting blocks = this.num("Block reach", 6.0, 4.5, 12.0, 0.5);

      public Reach() {
         super("Reach", "Extends your reach (client side).");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready()) {
            return;
         }

         if (c.player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE) != null) {
            c.player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE).setBaseValue(this.entity.getValue());
         }

         if (c.player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE) != null) {
            c.player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).setBaseValue(this.blocks.getValue());
         }
      }

      @Override
      protected void onDisable() {
         LocalPlayer p = MC.player;
         if (p != null) {
            if (p.getAttribute(Attributes.ENTITY_INTERACTION_RANGE) != null) {
               p.getAttribute(Attributes.ENTITY_INTERACTION_RANGE).setBaseValue(3.0);
            }

            if (p.getAttribute(Attributes.BLOCK_INTERACTION_RANGE) != null) {
               p.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).setBaseValue(4.5);
            }
         }
      }
   }

   public static final class FastUse extends Hvh {
      public FastUse() {
         super("FastUse", "Removes the delay between item uses and block placing.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready()) {
            ((MinecraftAccessor)c).daamky$setRightClickDelay(0);
         }
      }
   }

   public static final class Spam extends Hvh {
      private final NumberSetting delay = this.num("Delay (seconds)", 5.0, 1.0, 60.0, 1.0);
      private int timer;

      public Spam() {
         super("Spam", "Sends a chat message on a timer.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (ready() && this.timer++ >= this.delay.getValue() * 20.0) {
            this.timer = 0;
            c.getConnection().sendChat("Daamky on top");
         }
      }
   }

   public static final class AutoReplenish extends Hvh {
      private final NumberSetting threshold = this.num("Refill below", 8.0, 1.0, 63.0, 1.0);
      private int cooldown;

      public AutoReplenish() {
         super("AutoReplenish", "Refills hotbar stacks from the inventory.");
      }

      @Override
      public void onTick(Minecraft c) {
         if (!ready() || this.cooldown-- > 0) {
            return;
         }

         for (int h = 0; h < 9; h++) {
            ItemStack s = c.player.getInventory().getItem(h);
            if (s.isEmpty() || !s.isStackable() || s.getCount() > this.threshold.getValue()) {
               continue;
            }

            for (int i = 9; i < 36; i++) {
               ItemStack o = c.player.getInventory().getItem(i);
               if (ItemStack.isSameItemSameComponents(s, o)) {
                  c.gameMode.handleInventoryMouseClick(c.player.inventoryMenu.containerId, menuSlot(i), 0, ClickType.QUICK_MOVE, c.player);
                  this.cooldown = 3;
                  return;
               }
            }
         }
      }
   }
}
