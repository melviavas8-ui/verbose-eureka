package daamky.ua.api.module.impl.movement;

import daamky.ua.api.drag.impl.Notifications;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.bind.KeyBind;
import daamky.ua.api.settings.impl.BindSetting;
import daamky.ua.mixin.accessor.MinecraftAccessor;
import daamky.ua.utils.inventory.lookup.InventoryUtils;
import daamky.ua.utils.sounds.SoundManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** On key press: takes a Lunge spear from the hotbar, jabs once (dash) and returns to the previous slot. */
public final class SpearSpeed extends Module {
   private static final int ATTACK_DELAY_TICKS = 1;
   private static final int RESTORE_DELAY_TICKS = 2;
   private static final int IDLE = 0;
   private static final int WAIT_ATTACK = 1;
   private static final int WAIT_RESTORE = 2;

   private final BindSetting keySetting = this.register(new BindSetting("Кнопка", "Кнопка для рывка копьём.", KeyBind.keyboard(-1)));
   private boolean lastBindDown;
   private int state = IDLE;
   private int timer;
   private int previousSlot = -1;

   public SpearSpeed() {
      super("Spear Speed", "Dash with a Lunge spear on a key press.", ModuleCategory.MOVEMENT);
   }

   @Override
   protected void onDisable() {
      this.restoreSlot();
      this.reset();
      this.lastBindDown = false;
   }

   @Override
   public void onTick(Minecraft client) {
      if (client.player == null || client.level == null) {
         this.reset();
         this.lastBindDown = false;
         return;
      }

      boolean pressed = this.pollBind(client);

      if (this.state == IDLE) {
         if (pressed) {
            this.start(client);
         }
         return;
      }

      this.timer--;
      if (this.timer > 0) {
         return;
      }

      if (this.state == WAIT_ATTACK) {
         ((MinecraftAccessor)client).daamky$startAttack();
         this.state = WAIT_RESTORE;
         this.timer = RESTORE_DELAY_TICKS;
      } else {
         this.restoreSlot();
         this.reset();
      }
   }

   private boolean pollBind(Minecraft client) {
      if (client.getWindow() == null || client.screen != null) {
         this.lastBindDown = false;
         return false;
      }

      boolean down = this.keySetting.getValue().isDown(client.getWindow().handle());
      boolean pressed = down && !this.lastBindDown;
      this.lastBindDown = down;
      return pressed;
   }

   private void start(Minecraft client) {
      int current = client.player.getInventory().getSelectedSlot();
      if (this.hasLunge(client, client.player.getMainHandItem())) {
         this.previousSlot = -1;
         this.state = WAIT_ATTACK;
         this.timer = 1;
         return;
      }

      int slot = this.findSpearSlot(client);
      if (slot == -1) {
         Notifications.push("Spear Speed", "Копьё с Lunge не найдено", 4000L, SoundManager.NOTIFICATION);
         return;
      }

      this.previousSlot = current;
      InventoryUtils.syncSelectedHotbarSlot(slot);
      this.state = WAIT_ATTACK;
      this.timer = ATTACK_DELAY_TICKS;
   }

   private int findSpearSlot(Minecraft client) {
      for (int i = 0; i < 9; i++) {
         if (this.hasLunge(client, client.player.getInventory().getItem(i))) {
            return i;
         }
      }

      return -1;
   }

   private void restoreSlot() {
      if (this.previousSlot != -1 && Minecraft.getInstance().player != null) {
         InventoryUtils.syncSelectedHotbarSlot(this.previousSlot);
      }
   }

   private void reset() {
      this.state = IDLE;
      this.timer = 0;
      this.previousSlot = -1;
   }

   private boolean hasLunge(Minecraft client, ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return false;
      }

      Holder<Enchantment> lunge = client.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LUNGE);
      return EnchantmentHelper.getItemEnchantmentLevel(lunge, stack) > 0;
   }
}
