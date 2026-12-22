package ru.morevisuals.combat;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import org.jspecify.annotations.Nullable;

public final class CombatEvents {
   private static long ci;
   private static final List<CombatEvents.Handler> ay = new CopyOnWriteArrayList();
   private static final int fn = 120;
   private static @Nullable LivingEntity c;
   private static boolean bx;

   private CombatEvents() {
   }

   public static void a(CombatEvents.Handler handler) {
      hj();
      ay.add(handler);
   }

   public static void hj() {
      if (!bx) {
         bx = true;
         AttackEntityCallback.EVENT.register((AttackEntityCallback)(player2, world2, hand, entity2, entityHitResult) -> {
            if (world2.isClient() && entity2 instanceof LivingEntity livingEntity) {
               c = livingEntity;
               ci = world2.getTime();
               boolean enabled = a(player2);

               for (CombatEvents.Handler handler2 : ay) {
                  handler2.a(livingEntity, enabled);
               }
            }

            return ActionResult.PASS;
         });
      }
   }

   public static @Nullable LivingEntity a(MinecraftClient client2, boolean enabled2) {
      ClientPlayerEntity player3 = client2.player;
      if (player3 != null && client2.world != null) {
         LivingEntity livingEntity2 = null;
         LivingEntity livingEntity3 = c;
         if (livingEntity3 != null
            && livingEntity3.isAlive()
            && !livingEntity3.isRemoved()
            && livingEntity3.getEntityWorld() == player3.getEntityWorld()
            && client2.world.getTime() - ci <= 120L
            && livingEntity3.squaredDistanceTo(player3) < 2304.0) {
            livingEntity2 = livingEntity3;
         }

         if (livingEntity2 == null && client2.targetedEntity instanceof LivingEntity livingEntity4 && livingEntity4.isAlive() && !(livingEntity4 instanceof ArmorStandEntity)) {
            livingEntity2 = livingEntity4;
         }

         if (livingEntity2 != null && (livingEntity2.isInvisibleTo(player3) || enabled2 && !(livingEntity2 instanceof PlayerEntity))) {
            livingEntity2 = null;
         }

         return livingEntity2;
      } else {
         return null;
      }
   }

   static boolean a(PlayerEntity player4) {
      return player4.fallDistance > 0.0
         && !player4.isOnGround()
         && !player4.isClimbing()
         && !player4.isTouchingWater()
         && !player4.hasStatusEffect(StatusEffects.BLINDNESS)
         && !player4.hasVehicle()
         && !player4.isSprinting()
         && player4.getAttackCooldownProgress(0.5F) > 0.9F;
   }

   @FunctionalInterface
   public interface Handler {
      void a(LivingEntity livingEntity5, boolean enabled3);
   }
}
