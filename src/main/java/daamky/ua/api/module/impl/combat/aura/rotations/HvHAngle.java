package daamky.ua.api.module.impl.combat.aura.rotations;

import daamky.ua.api.module.impl.combat.aura.Angle;
import daamky.ua.api.module.impl.combat.aura.impl.RotateConstructor;
import daamky.ua.api.module.impl.combat.aura.util.MathUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * HvH — ported from Phobia updateHVHRotation, adapted to daamky RotateConstructor.
 * Fast GCD-stepped snap with per-tick yaw/pitch clamps.
 */
public final class HvHAngle extends RotateConstructor {

   private static final float MAX_YAW_STEP = 28.0F;
   private static final float MAX_PITCH_STEP = 18.0F;

   private final Minecraft mc = Minecraft.getInstance();
   private int lastTick = Integer.MIN_VALUE;

   public HvHAngle() {
      super("HvH");
   }

   @Override
   public Angle limitAngleChange(Angle current, Angle target, Vec3 aimPoint, Entity entity) {
      if (this.mc.player == null) {
         return current;
      }

      int tick = this.mc.player.tickCount;
      if (tick == this.lastTick) {
         return current;
      }
      this.lastTick = tick;

      float currentYaw = current.getYaw();
      float currentPitch = current.getPitch();
      float desiredYaw = target.getYaw();
      float desiredPitch = target.getPitch();

      float yawDelta = Mth.clamp(Mth.wrapDegrees(desiredYaw - currentYaw), -MAX_YAW_STEP, MAX_YAW_STEP);
      float pitchDelta = Mth.clamp(desiredPitch - currentPitch, -MAX_PITCH_STEP, MAX_PITCH_STEP);

      float mouseStep = Math.max(1.0E-4F, (float) MathUtils.computeGcd());
      float yawSteps = Math.round(yawDelta / mouseStep);
      float pitchSteps = Math.round(pitchDelta / mouseStep);

      float newYaw = currentYaw + mouseStep * yawSteps;
      float newPitch = Mth.clamp(currentPitch + pitchSteps * mouseStep, -90.0F, 90.0F);

      return new Angle(newYaw, newPitch);
   }

   @Override
   public Vec3 randomValue() {
      return Vec3.ZERO;
   }
}
