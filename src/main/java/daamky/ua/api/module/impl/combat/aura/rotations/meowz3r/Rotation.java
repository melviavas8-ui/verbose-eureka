package daamky.ua.api.module.impl.combat.aura.rotations.meowz3r;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

record Rotation(float getFloatValue, float getFloatValue2) {
    static float method3138() {
        double base = Minecraft.getInstance().options.sensitivity().get() * 0.6F + 0.2F;
        return (float)(base * base * base * 8.0 * 0.15F);
    }

    Rotation method3140(float yaw, float pitch) {
        return new Rotation(getFloatValue + yaw, Mth.clamp(getFloatValue2 + pitch, -90F, 90F));
    }

    Rotation snapFrom(Rotation base) {
        if (equals(base)) return this;
        float grid = method3138();
        if (!(grid > 0) || !Float.isFinite(grid)) return this;
        Rotation next = base.method3140(Mth.wrapDegrees(getFloatValue - base.getFloatValue),
                Mth.wrapDegrees(getFloatValue2 - base.getFloatValue2));
        return base.method3140(Math.round(Mth.wrapDegrees(next.getFloatValue - base.getFloatValue) / grid) * grid,
                Math.round(Mth.wrapDegrees(next.getFloatValue2 - base.getFloatValue2) / grid) * grid);
    }
}
