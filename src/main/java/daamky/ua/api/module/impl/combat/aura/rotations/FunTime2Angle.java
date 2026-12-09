package daamky.ua.api.module.impl.combat.aura.rotations;

import daamky.ua.api.module.impl.combat.AuraModule;
import daamky.ua.api.module.impl.combat.aura.Angle;
import daamky.ua.api.module.impl.combat.aura.MathAngle;
import daamky.ua.api.module.impl.combat.aura.attack.StrikeManager;
import daamky.ua.api.module.impl.combat.aura.impl.RotateConstructor;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * FunTime2 — ported from Phobia FunTimeRotation, adapted to daamky RotateConstructor.
 */
public final class FunTime2Angle extends RotateConstructor {

   private static final float ATTACK_SPEED = 220.0F;
   private static final float RETURN_SPEED = 45.0F;
   private static final long RETURN_DELAY_MS = 350L;

   private final Minecraft mc = Minecraft.getInstance();
   private final float[] yawHistory = new float[30];
   private final float[] pitchHistory = new float[30];

   private int lastUpdateTick = Integer.MIN_VALUE;
   private boolean historyFilled;
   private boolean yawHistoryFilled;
   private int ticksSinceAttack = 99;
   private int attackCount;
   private long lastAttackAt;
   private double approachSm = 0.3;
   private float wanderYaw;
   private float wanderPitch;
   private float saccYaw;
   private float saccPitch;

   public FunTime2Angle() {
      super("FunTime2");
   }

   @Override
   public Angle limitAngleChange(Angle current, Angle target, Vec3 aimPoint, Entity entity) {
      if (this.mc.player == null) {
         return current;
      }

      AuraModule aura = AuraModule.getInstance();
      LivingEntity living = entity instanceof LivingEntity le && le.isAlive() ? le : null;
      if (living == null || aura == null || !aura.isEnabled()) {
         this.softReset();
         return current;
      }

      int tick = this.mc.player.tickCount;
      if (tick == this.lastUpdateTick) {
         // keep previous frame behaviour stable
         return current;
      }
      this.lastUpdateTick = tick;
      this.ticksSinceAttack++;

      float currentYaw = current.getYaw();
      float currentPitch = current.getPitch();
      float desiredYaw = target.getYaw();
      float desiredPitch = target.getPitch();

      if (!this.historyFilled) {
         Arrays.fill(this.pitchHistory, currentPitch);
         this.historyFilled = true;
      }
      System.arraycopy(this.pitchHistory, 0, this.pitchHistory, 1, this.pitchHistory.length - 1);
      this.pitchHistory[0] = desiredPitch;

      if (!this.yawHistoryFilled) {
         Arrays.fill(this.yawHistory, currentYaw);
         this.yawHistoryFilled = true;
      }
      System.arraycopy(this.yawHistory, 0, this.yawHistory, 1, this.yawHistory.length - 1);
      this.yawHistory[0] = desiredYaw;

      StrikeManager attackHandler = aura.getAttackHandlerRaw();
      boolean canAttack = attackHandler != null && aura.getConfig() != null && attackHandler.canAttack(aura.getConfig(), 4);
      float charge = this.mc.player.getAttackStrengthScale(0.5F);
      boolean attacking = canAttack || charge >= 0.75F;

      double time = (float) tick;
      double yawWobble = Math.sin(0.4 * time) * 3.0 + Math.sin(0.95 * time + 1.4) * 2.0;
      float pitchWobble = (float) (Math.cos(0.5 * time + 0.7) * 0.5 + Math.cos(0.78 * time + 3.1) * 1.5);

      float yaw;
      float pitch;

      if (attacking) {
         float[] limited = limitStraight(currentYaw, currentPitch, desiredYaw, desiredPitch, ATTACK_SPEED);
         yaw = limited[0] + Mth.clamp((float) yawWobble, -0.05F, 0.05F);
         pitch = Mth.clamp(limited[1] + Mth.clamp(pitchWobble, -0.05F, 0.05F), -90.0F, 90.0F);
      } else {
         float slowYawNoise = (float) Math.sin(0.13 * time);
         float slowPitchNoise = (float) Math.cos(0.11 * time);
         ThreadLocalRandom random = ThreadLocalRandom.current();
         this.wanderYaw = Mth.clamp((float) (random.nextDouble(-1.0, 1.0) * 0.12) + this.wanderYaw * 0.97F, -1.2F, 1.2F);
         this.wanderPitch = Mth.clamp((float) (random.nextDouble(-1.0, 1.0) * 0.09) + this.wanderPitch * 0.97F, -0.9F, 0.9F);
         this.approachSm = Mth.clamp(this.approachSm + random.nextDouble(-0.01, 0.01), 0.22, 0.38);

         if (random.nextDouble() < 0.06) {
            double angle = random.nextDouble(Math.PI * 2.0);
            double radius = random.nextDouble(1.5, 4.0);
            this.saccYaw += (float) (Math.cos(angle) * radius);
            this.saccPitch += (float) (radius * Math.sin(angle) * 0.7);
         }
         this.saccYaw *= 0.55F;
         this.saccPitch *= 0.55F;

         float delayedYaw = this.yawHistory[Mth.clamp(2, 0, this.yawHistory.length - 1)];
         float delayedPitch = this.pitchHistory[Mth.clamp(10 - this.ticksSinceAttack, 0, this.pitchHistory.length - 1)];
         float pitchTarget = slowPitchNoise * 0.6F + (delayedPitch + 1.5F * pitchWobble) + this.wanderPitch + this.saccPitch;
         float smoothedPitch = lerpAngle(currentPitch, pitchTarget, this.approachSm);
         float yawTarget = (float) (delayedYaw + yawWobble + slowYawNoise * 0.8F) + this.wanderYaw + this.saccYaw;
         float smoothedYaw = lerpAngle(currentYaw, yawTarget, this.approachSm);

         if (this.ticksSinceAttack <= 4 && this.attackCount % 2 == 0) {
            smoothedYaw = currentYaw;
         }

         float speed = this.timeSinceAttack() < RETURN_DELAY_MS ? 22.5F : RETURN_SPEED;
         float[] limited = limitStraight(currentYaw, currentPitch, smoothedYaw, smoothedPitch, speed);
         yaw = limited[0];
         pitch = Mth.clamp((limited[1] - currentPitch) * 0.85F + currentPitch, -90.0F, 90.0F);
      }

      return new Angle(yaw, pitch);
   }

   @Override
   public Vec3 randomValue() {
      return Vec3.ZERO;
   }

   /** Call from Aura when attack lands to keep Phobia-like post-hit behaviour. */
   public void onAttack() {
      this.attackCount++;
      this.ticksSinceAttack = 0;
      this.lastAttackAt = System.currentTimeMillis();
   }

   public void softReset() {
      this.attackCount = 0;
      this.ticksSinceAttack = 99;
      this.lastUpdateTick = Integer.MIN_VALUE;
      this.lastAttackAt = 0L;
      this.historyFilled = false;
      this.yawHistoryFilled = false;
      this.approachSm = 0.3;
      this.wanderYaw = 0.0F;
      this.wanderPitch = 0.0F;
      this.saccYaw = 0.0F;
      this.saccPitch = 0.0F;
   }

   private static float[] limitStraight(float curYaw, float curPitch, float targetYaw, float targetPitch, float maxSpeed) {
      float yawDelta = Mth.wrapDegrees(targetYaw - curYaw);
      float pitchDelta = targetPitch - curPitch;
      float hyp = (float) Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
      float yawLimit = hyp == 0.0F ? 0.0F : Math.abs(yawDelta / hyp) * maxSpeed;
      float pitchLimit = hyp == 0.0F ? 0.0F : Math.abs(pitchDelta / hyp) * maxSpeed;
      return new float[] {
         curYaw + Mth.clamp(yawDelta, -yawLimit, yawLimit),
         curPitch + Mth.clamp(pitchDelta, -pitchLimit, pitchLimit)
      };
   }

   private static float lerpAngle(float from, float to, double factor) {
      double t = Mth.clamp(factor, 0.0, 1.0);
      float delta = Mth.wrapDegrees(to - from);
      return Math.abs(delta) < 0.5F ? to : Mth.wrapDegrees((float) (from + delta * t));
   }

   private long timeSinceAttack() {
      return this.lastAttackAt <= 0L ? Long.MAX_VALUE : Math.max(0L, System.currentTimeMillis() - this.lastAttackAt);
   }
}
