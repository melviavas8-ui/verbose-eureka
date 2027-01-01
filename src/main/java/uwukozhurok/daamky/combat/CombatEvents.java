package uwukozhurok.daamky.combat;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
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
            if (world2.isClientSide() && entity2 instanceof LivingEntity livingEntity) {
               c = livingEntity;
               ci = world2.getGameTime();
               boolean enabled = a(player2);

               for (CombatEvents.Handler handler2 : ay) {
                  handler2.a(livingEntity, enabled);
               }
            }

            return InteractionResult.PASS;
         });
      }
   }

   public static @Nullable LivingEntity a(Minecraft client2, boolean enabled2) {
      return resolveTarget(client2, enabled2, false);
   }

   /** The HUD keeps showing an already selected target even if it becomes invisible. */
   public static @Nullable LivingEntity targetForHud(Minecraft client, boolean playersOnly) {
      return resolveTarget(client, playersOnly, true);
   }

   private static @Nullable LivingEntity resolveTarget(Minecraft client2, boolean enabled2, boolean allowInvisible) {
      LocalPlayer player3 = client2.player;
      if (player3 != null && client2.level != null) {
         LivingEntity livingEntity2 = null;
         LivingEntity livingEntity3 = c;
         if (livingEntity3 != null
            && livingEntity3.isAlive()
            && !livingEntity3.isRemoved()
            && livingEntity3.level() == player3.level()
            && client2.level.getGameTime() - ci <= 120L
            && livingEntity3.distanceToSqr(player3) < 2304.0) {
            livingEntity2 = livingEntity3;
         }

         if (livingEntity2 == null && client2.crosshairPickEntity instanceof LivingEntity livingEntity4 && livingEntity4.isAlive() && !(livingEntity4 instanceof ArmorStand)) {
            livingEntity2 = livingEntity4;
         }

         if (livingEntity2 != null && ((!allowInvisible && livingEntity2.isInvisibleTo(player3)) || (enabled2 && !(livingEntity2 instanceof Player)))) {
            livingEntity2 = null;
         }

         return livingEntity2;
      } else {
         return null;
      }
   }

   static boolean a(Player player4) {
      return player4.fallDistance > 0.0
         && !player4.onGround()
         && !player4.onClimbable()
         && !player4.isInWater()
         && !player4.hasEffect(MobEffects.BLINDNESS)
         && !player4.isPassenger()
         && !player4.isSprinting()
         && player4.getAttackStrengthScale(0.5F) > 0.9F;
   }

   @FunctionalInterface
   public interface Handler {
      void a(LivingEntity livingEntity5, boolean enabled3);
   }
}
