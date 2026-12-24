package daamky.ua.api.module.impl.combat.aura.rotations.zenith;

import daamky.ua.api.module.impl.combat.aura.Angle;
import daamky.ua.api.module.impl.combat.aura.impl.RotateConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class ZenithAngle extends RotateConstructor {
    private final BcCamera camera;
    private final Motor motor;
    private Object player;

    public ZenithAngle(boolean funTime) {
        super(funTime ? "FunTime Zenith" : "HolyWorld Zenith");
        camera = funTime ? new BcCamera("bc_camera_testnerv.json", 4, 1.0) : null;
        motor = funTime ? null : new Motor();
    }

    public void tick(Angle current, LivingEntity target, double hold, int attacks) {
        var local = Minecraft.getInstance().player;
        if (player != local) {
            reset();
            player = local;
        }
        if (camera != null) {
            camera.tick(new Rotation(current.getYaw(), current.getPitch()), target, hold, attacks);
        } else {
            motor.method3660();
        }
    }

    public void reset() {
        if (camera != null) camera.reset();
        else motor.reset();
        player = null;
    }

    @Override
    public Angle limitAngleChange(Angle current, Angle desired, Vec3 point, Entity entity) {
        if (!(entity instanceof LivingEntity target)) return desired;
        Rotation base = new Rotation(current.getYaw(), current.getPitch());
        Rotation result = camera != null ? camera.sample(base) : motor.step(base, target).snapFrom(base);
        return new Angle(result.getFloatValue(), result.getFloatValue2());
    }

    @Override
    public Vec3 randomValue() {
        return Vec3.ZERO;
    }
}
