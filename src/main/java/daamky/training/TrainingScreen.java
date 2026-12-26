package daamky.training;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TrainingScreen extends Screen {
    private final Screen parent;
    private Training.Tier selected = Training.Tier.NORMAL;
    private String message = "";
    private boolean loading;

    public TrainingScreen(Screen parent) {
        super(Component.literal("Тренировка"));
        this.parent = parent;
    }

    @Override protected void init() {
        int x = width / 2 - 139, y = height / 2;
        boolean ready = FabricLoader.getInstance().getModContainer("carpet")
            .filter(m -> m.getMetadata().getVersion().getFriendlyString().equals("19"))
            .filter(m -> m.findPath("carpet/pvp/bot/CombatCommands.class").isPresent()).isPresent();
        if (!ready) message = "Установи Carpet PvP 19 для 1.21.11";
        for (var tier : Training.Tier.values()) {
            Button choice = Button.builder(Component.literal(tier.label), b -> {
                selected = tier;
                rebuildWidgets();
            }).bounds(x + 94 * tier.ordinal(), y - 28, 90, 23).build();
            choice.active = !loading && tier != selected;
            addRenderableWidget(choice);
        }
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
            .bounds(x, y + 40, 100, 22).build()).active = !loading;
        addRenderableWidget(Button.builder(Component.literal("Подтвердить"), b -> {
            loading = true;
            message = "Подготовка арены…";
            rebuildWidgets();
            Training.open(minecraft, this, selected);
        }).bounds(x + 106, y + 40, 172, 22).build()).active = ready && !loading;
    }

    void failed() {
        loading = false;
        message = "Не удалось открыть арену. Подробности в latest.log";
        minecraft.setScreen(this);
    }

    @Override public boolean shouldCloseOnEsc() { return !loading; }
    @Override public void onClose() { if (!loading) minecraft.setScreen(parent); }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = width / 2, y = height / 2;
        super.render(g, mx, my, delta);
        g.fill(x - 139, y - 74, x + 139, y - 73, 0xff599aff);
        g.drawCenteredString(font, "DAAMKY  /  ТРЕНИРОВКА", x, y - 65, 0xff8cbaff);
        g.drawCenteredString(font, "Сложность соперника", x, y - 46, 0xffffffff);
        int left = x - 139 + selected.ordinal() * 94;
        g.fill(left, y - 5, left + 90, y - 3, 0xff599aff);
        g.drawCenteredString(font, selected.label + "  •  Незерит  •  33 тотема", x, y + 6, 0xffbcd8ff);
        g.drawCenteredString(font, message.isEmpty() ? "64 золотых яблока и 16 зачарованных" : message,
            x, y + 21, message.isEmpty() || loading ? 0xffced4e1 : 0xffff9999);
    }
}
