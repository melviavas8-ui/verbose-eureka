package daamky.ua.api.module.impl.combat.aura.rotations;

import daamky.ua.api.module.impl.combat.AuraModule;
import daamky.ua.api.module.impl.combat.aura.Angle;
import daamky.ua.api.module.impl.combat.aura.MathAngle;
import daamky.ua.api.module.impl.combat.aura.attack.StrikeManager;
import daamky.ua.api.module.impl.combat.aura.impl.RotateConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ThreadLocalRandom;

/**
 * FunTime2 — port of Wexside AttackAura "Polar" rotation (JitterRotationSmoother + RotationJitter2).
 *
 * Polar behaviour:
 *  - Continuous soft jitter while tracking (yaw ±20°, pitch ±10°, update every 2 ticks, lerp 0.6)
 *  - On hard attack window: random offset snap (yaw 18–24°, pitch 12–16°) then hold
 *  - When not attacking / no target: return toward player view with reduced speed
 */
public final class FunTime2Angle extends RotateConstructor {

    private static final float MAX_YAW_JITTER = 20.0F;
    private static final float MAX_PITCH_JITTER = 10.0F;
    private static final int JITTER_INTERVAL_TICKS = 2;
    private static final float JITTER_SMOOTHING = 0.6F;

    private static final float HARD_YAW_MIN = 18.0F;
    private static final float HARD_YAW_MAX = 24.0F;
    private static final float HARD_PITCH_MIN = 12.0F;
    private static final float HARD_PITCH_MAX = 16.0F;

    private final Minecraft mc = Minecraft.getInstance();

    // Jitter state (from RotationJitter2)
    private Angle targetOffset = Angle.DEFAULT;
    private Angle currentOffset = Angle.DEFAULT;
    private int jitterTicks = 0;

    // Last applied rotation while tracking
    private Angle lastRotation = null;

    public FunTime2Angle() {
        super("FunTime2");
    }

    @Override
    public Angle limitAngleChange(Angle current, Angle target, Vec3 aimPoint, Entity entity) {
        AuraModule aura = AuraModule.getInstance();
        if (aura == null || this.mc.player == null) {
            return current;
        }

        StrikeManager attackHandler = aura.getAttackHandlerRaw();
        boolean canAttack = attackHandler != null
                && aura.getConfig() != null
                && attackHandler.canAttack(aura.getConfig(), 2);

        // No target / module off → reset jitter and return to player view
        if (!aura.isEnabled() || AuraModule.target == null || entity == null || target == null) {
            this.resetJitter();
            this.lastRotation = null;
            Angle playerView = new Angle(this.mc.player.getYRot(), this.mc.player.getXRot());
            return this.stepToward(current, playerView, 35.0F);
        }

        // Hard attack window (Polar "HARD" urgency) → random offset + hold
        if (canAttack) {
            Angle hard = this.applyHardRandomOffset(target);
            this.lastRotation = hard;
            this.jitterTicks = 0;
            return hard;
        }

        // Soft tracking: apply continuous jitter on top of current aim
        Angle base = this.lastRotation != null ? this.lastRotation : current;
        Angle jittered = this.stepJitter(base);

        // Also slowly pull toward the real target so we don't drift forever
        Angle delta = MathAngle.calculateDelta(jittered, target);
        float yawDelta = delta.getYaw();
        float pitchDelta = delta.getPitch();
        float diff = this.safeRotationDifference(yawDelta, pitchDelta);

        float pullSpeed = 28.0F;
        float straightYaw = Math.abs(yawDelta / diff) * pullSpeed;
        float straightPitch = Math.abs(pitchDelta / diff) * pullSpeed;

        float nextYaw = jittered.getYaw() + Mth.clamp(yawDelta, -straightYaw, straightYaw);
        float nextPitch = Mth.clamp(jittered.getPitch() + Mth.clamp(pitchDelta, -straightPitch, straightPitch), -90.0F, 90.0F);

        Angle result = new Angle(nextYaw, nextPitch);
        this.lastRotation = result;
        return result;
    }

    @Override
    public Vec3 randomValue() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        return new Vec3(
                rng.nextDouble(-0.15, 0.15),
                rng.nextDouble(-0.08, 0.12),
                rng.nextDouble(-0.15, 0.15)
        );
    }

    // ─── Polar / RotationJitter2 logic ───────────────────────────────────────

    private Angle stepJitter(Angle base) {
        if (++this.jitterTicks >= JITTER_INTERVAL_TICKS) {
            this.jitterTicks = 0;
            float yaw = ThreadLocalRandom.current().nextFloat(-MAX_YAW_JITTER, MAX_YAW_JITTER);
            float pitch = ThreadLocalRandom.current().nextFloat(-MAX_PITCH_JITTER, MAX_PITCH_JITTER);
            this.targetOffset = new Angle(yaw, pitch);
        }

        float yaw = Mth.lerp(JITTER_SMOOTHING, this.currentOffset.getYaw(), this.targetOffset.getYaw());
        float pitch = Mth.lerp(JITTER_SMOOTHING, this.currentOffset.getPitch(), this.targetOffset.getPitch());
        this.currentOffset = new Angle(yaw, pitch);

        float outYaw = base.getYaw() + this.currentOffset.getYaw();
        float outPitch = Mth.clamp(base.getPitch() + this.currentOffset.getPitch(), -90.0F, 90.0F);
        return new Angle(outYaw, outPitch);
    }

    private Angle applyHardRandomOffset(Angle target) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        float yawOff = (rng.nextBoolean() ? 1.0F : -1.0F) * rng.nextFloat(HARD_YAW_MIN, HARD_YAW_MAX);
        float pitchOff = rng.nextFloat(HARD_PITCH_MIN, HARD_PITCH_MAX);

        boolean canUp = target.getPitch() + pitchOff <= 90.0F;
        boolean canDown = target.getPitch() - pitchOff >= -90.0F;
        float sign;
        if (canUp && canDown) {
            sign = rng.nextBoolean() ? 1.0F : -1.0F;
        } else if (canDown) {
            sign = -1.0F;
        } else {
            sign = 1.0F;
        }

        float pitch = Mth.clamp(target.getPitch() + sign * pitchOff, -90.0F, 90.0F);
        return new Angle(target.getYaw() + yawOff, pitch);
    }

    private Angle stepToward(Angle current, Angle target, float speed) {
        Angle delta = MathAngle.calculateDelta(current, target);
        float yawDelta = delta.getYaw();
        float pitchDelta = delta.getPitch();
        float diff = this.safeRotationDifference(yawDelta, pitchDelta);

        float straightYaw = Math.abs(yawDelta / diff) * speed;
        float straightPitch = Math.abs(pitchDelta / diff) * speed;

        return new Angle(
                current.getYaw() + Mth.clamp(yawDelta, -straightYaw, straightYaw),
                Mth.clamp(current.getPitch() + Mth.clamp(pitchDelta, -straightPitch, straightPitch), -90.0F, 90.0F)
        );
    }

    private void resetJitter() {
        this.currentOffset = Angle.DEFAULT;
        this.targetOffset = Angle.DEFAULT;
        this.jitterTicks = 0;
    }
}
