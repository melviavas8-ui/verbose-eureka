package daamky.ua.newyear;

import daamky.ua.newyear.NewYearStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class NewYearEvents {
    private static int joinDelay = -1;

    private NewYearEvents() {
    }

    public static void onJoin() {
        joinDelay = 45;
    }

    public static void tick() {
        CosmeticSync.tick();
        if (joinDelay < 0) {
            return;
        }
        if (joinDelay > 0) {
            --joinDelay;
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) {
            joinDelay = 20;
            return;
        }
        if (mc.screen != null) {
            return;
        }
        joinDelay = -1;
    }
}

