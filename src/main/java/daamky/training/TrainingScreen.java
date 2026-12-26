package daamky.training;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** State for the modal rendered inside Daamky's main menu. */
public final class TrainingScreen {
    private final boolean ready = FabricLoader.getInstance().getModContainer("carpet")
        .filter(m -> m.getMetadata().getVersion().getFriendlyString().equals("19"))
        .filter(m -> m.findPath("carpet/pvp/bot/CombatCommands.class").isPresent()).isPresent();
    private Training.Tier tier = Training.Tier.NORMAL;
    public boolean regeneration, strength, loading;
    public String status = ready ? "" : "Убери отдельный Carpet из mods и перезапусти игру";
    public int selected() { return tier.ordinal(); }
    public String label(int i) { return Training.Tier.values()[i].label; }
    public void select(int i) { if (!loading) tier = Training.Tier.values()[i]; }
    public boolean available() { return ready && !loading; }

    public void start(Screen menu) {
        if (!available()) return;
        loading = true;
        status = "Подготовка арены…";
        Minecraft mc = Minecraft.getInstance();
        Training.open(mc, menu, tier, regeneration, strength, () -> {
            loading = false;
            status = "Ошибка загрузки арены • проверь latest.log";
            mc.setScreen(menu);
        });
    }
}
