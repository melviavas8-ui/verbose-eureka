package daamky.ua.api.module.impl.movement;

import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.utils.inventory.interaction.PlayerInteractionHelper;
import daamky.ua.utils.move.MoveUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class NewNoWeb extends Module {

    private final ModeSetting webMode = this.register(new ModeSetting(
            "Mode", "Cobweb bypass mode.", "Grim Static",
            "Grim Static", "Grim Pulse"
    ));

    private final NumberSetting speed = this.register(new NumberSetting(
            "Speed", "Horizontal speed (BPS)", 7.0, 5.0, 60.0, 1.0
    ));

    private final NumberSetting verticalSpeed = this.register(new NumberSetting(
            "Vertical", "Vertical speed (BPS)", 13.0, 5.0, 60.0, 1.0
    ));

    private final NumberSetting pulseBoost = this.register(new NumberSetting(
            "Pulse Boost", "Ticks to boost", 2.0, 1.0, 6.0, 1.0
    ));

    private final NumberSetting pulseIdle = this.register(new NumberSetting(
            "Pulse Idle", "Ticks to idle (reset VL)", 1.0, 1.0, 6.0, 1.0
    ));

    private int pulseTick;

    public NewNoWeb() {
        super("New No Web", "Advanced cobweb bypass.", ModuleCategory.MOVEMENT);

        // Настройки пульса показываем только в режиме Grim Pulse
        this.pulseBoost.visible(() -> this.webMode.is("Grim Pulse"));
        this.pulseIdle.visible(() -> this.webMode.is("Grim Pulse"));
    }

    @Override
    public void onTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            return;
        }

        if (!PlayerInteractionHelper.isPlayerInBlock(Blocks.COBWEB)) {
            pulseTick = 0;
            return;
        }

        // Grim Pulse: часть тиков едем по обычной физике, чтобы сбросить VL
        if (webMode.is("Grim Pulse") && !shouldBoost()) {
            Vec3 v = client.player.getDeltaMovement();
            client.player.setDeltaMovement(0.0, v.y, 0.0);
            return;
        }

        applyBoost(client);
    }

    private boolean shouldBoost() {
        int boost = pulseBoost.getValue().intValue();
        int idle = pulseIdle.getValue().intValue();
        int cycle = boost + idle;

        boolean boostPhase = (pulseTick % cycle) < boost;
        pulseTick++;
        return boostPhase;
    }

    private void applyBoost(Minecraft client) {
        double perTickXZ = speed.getValue() / 20.0;
        double perTickY = verticalSpeed.getValue() / 20.0;

        double[] dir = MoveUtil.calculateDirection(perTickXZ);
        double vy = client.options.keyJump.isDown() ? perTickY
                : client.options.keyShift.isDown() ? -perTickY
                : 0.0;

        client.player.push(dir[0], 0.0, dir[1]);
        client.player.setDeltaMovement(dir[0], vy, dir[1]);
    }
}