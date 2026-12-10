package daamky.ua.api.module.impl.movement;

import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.mixin.accessor.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** Attacks automatically while holding a spear with the Lunge enchantment. */
public final class SpearSpeed extends Module {
   public SpearSpeed() {
      super("Spear Speed", "Uses a Lunge spear in the main hand to speed you up.", ModuleCategory.MOVEMENT);
   }

   @Override
   public void onTick(Minecraft client) {
      if (client.player == null || client.level == null || client.screen != null) {
         return;
      }

      ItemStack held = client.player.getMainHandItem();
      if (!hasLunge(client, held)) {
         return;
      }

      ((MinecraftAccessor)client).daamky$startAttack();
   }

   private boolean hasLunge(Minecraft client, ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return false;
      }

      Holder<Enchantment> lunge = client.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LUNGE);
      return EnchantmentHelper.getItemEnchantmentLevel(lunge, stack) > 0;
   }
}
