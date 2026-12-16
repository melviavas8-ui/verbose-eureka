package daamky.ua.api.module.impl.misc.basefinder;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class BaseFinderCam {
    private static final long DELAY_MS = 0L;
    private static boolean active;
    private static boolean locked;
    private static boolean settle;
    private static float targetYaw;
    private static float targetPitch;
    private static long lastNano;
    private static long nextSpeedNano;
    private static double speed;
    private static double targetSpeed;
    private static double yawCarry;
    private static double pitchCarry;

    private BaseFinderCam() {
    }

    public static void reset() {
        active = false;
        locked = false;
        settle = false;
        lastNano = 0L;
        nextSpeedNano = 0L;
        yawCarry = 0.0;
        pitchCarry = 0.0;
        targetSpeed = speed = 0.9 + ThreadLocalRandom.current().nextDouble(0.2);
    }

    public static void look(LocalPlayer player, float yaw, float pitch) {
        if (player == null) {
            return;
        }
        targetYaw = yaw;
        targetPitch = Mth.clamp((float)pitch, (float)-90.0f, (float)90.0f);
        active = true;
        locked = false;
        settle = false;
    }

    public static void hold(LocalPlayer player, float yaw, float pitch) {
        if (player == null) {
            return;
        }
        float nextPitch = Mth.clamp((float)pitch, (float)-90.0f, (float)90.0f);
        boolean same = active && settle && targetYaw == yaw && targetPitch == nextPitch;
        targetYaw = yaw;
        targetPitch = nextPitch;
        active = true;
        settle = true;
        if (!same) {
            locked = false;
        }
    }

    public static void frame() {
        double pitchDelta;
        double yawDelta;
        if (!active || !BaseFinderEngine.isEnabled()) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || client.screen != null || client.isPaused()) {
            lastNano = 0L;
            return;
        }
        long now = System.nanoTime();
        double elapsedMs = lastNano == 0L ? 0.0 : (double)(now - lastNano) / 1000000.0;
        lastNano = now;
        if (elapsedMs < 0.0) {
            return;
        }
        if (settle && !locked && Math.hypot(yawDelta = BaseFinderCam.wrap(targetYaw - player.getYRot()), pitchDelta = (double)(targetPitch - player.getXRot())) < 0.8) {
            locked = true;
        }
        if (locked) {
            BaseFinderCam.write(player, targetYaw, targetPitch);
            yawCarry = 0.0;
            pitchCarry = 0.0;
            return;
        }
        if (elapsedMs > 50.0) {
            elapsedMs = 50.0;
        }
        BaseFinderCam.driftSpeed(now, elapsedMs);
        BaseFinderCam.apply(player, elapsedMs);
    }

    private static void apply(LocalPlayer player, double elapsedMs) {
        double pitchDelta;
        float yaw = player.getYRot();
        float pitch = player.getXRot();
        double yawDelta = BaseFinderCam.wrap(targetYaw - yaw);
        if (Math.hypot(yawDelta, pitchDelta = (double)(targetPitch - pitch)) < 0.8) {
            BaseFinderCam.write(player, targetYaw, targetPitch);
            yawCarry = 0.0;
            pitchCarry = 0.0;
            return;
        }
        double ease = 1.0 - Math.exp(-12.0 * speed * (elapsedMs / 1000.0));
        double gcd = BaseFinderCam.mouseGcd();
        double yawStep = BaseFinderCam.quantize(yawCarry += yawDelta * ease, gcd);
        double pitchStep = BaseFinderCam.quantize(pitchCarry += pitchDelta * ease, gcd);
        yawCarry -= yawStep;
        pitchCarry -= pitchStep;
        BaseFinderCam.write(player, yaw + (float)yawStep, Mth.clamp((float)(pitch + (float)pitchStep), (float)-90.0f, (float)90.0f));
    }

    private static void driftSpeed(long now, double elapsedMs) {
        if (nextSpeedNano == 0L || now >= nextSpeedNano) {
            nextSpeedNano = now + (500L + (long)ThreadLocalRandom.current().nextInt(700)) * 1000000L;
            targetSpeed = 0.78 + ThreadLocalRandom.current().nextDouble(0.38);
        }
        double blend = 1.0 - Math.exp(-6.0 * (elapsedMs / 1000.0));
        speed += (targetSpeed - speed) * blend;
    }

    private static void write(LocalPlayer player, float yaw, float pitch) {
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.yRotO = yaw;
        player.xRotO = pitch;
        player.setYHeadRot(yaw);
        player.yHeadRotO = yaw;
        player.yBodyRot = yaw;
        player.yBodyRotO = yaw;
    }

    private static double quantize(double carry, double gcd) {
        if (gcd <= 1.0E-4 || Math.abs(carry) < gcd) {
            return 0.0;
        }
        return carry - carry % gcd;
    }

    private static double wrap(double value) {
        if ((value %= 360.0) > 180.0) {
            value -= 360.0;
        }
        if (value < -180.0) {
            value += 360.0;
        }
        return value;
    }

    private static double mouseGcd() {
        Minecraft client = Minecraft.getInstance();
        double sensitivity = client == null ? 0.5 : (Double)client.options.sensitivity().get();
        double scaled = sensitivity * 0.6 + 0.2;
        return scaled * scaled * scaled * 1.2;
    }

    static {
        speed = 1.0;
        targetSpeed = 1.0;
    }
}

