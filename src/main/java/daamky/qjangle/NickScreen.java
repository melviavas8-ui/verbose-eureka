package daamky.qjangle;

import daamky.ua.newmenu.mainmenu.AccountManager;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Nick change, opened from the main menu. */
public final class NickScreen extends Screen {
    private final Screen parent;
    private EditBox box;
    private String status = "";

    public NickScreen(Screen parent) {
        super(Component.literal("Аккаунт"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = Math.max(56, this.height / 2 - 60);
        box = new EditBox(this.font, cx - 100, y, 200, 20, Component.literal("Ник"));
        box.setMaxLength(16);
        box.setValue(this.minecraft.getUser().getName());
        this.addRenderableWidget(box);
        this.addRenderableWidget(Button.builder(Component.literal("Сменить ник"), b -> use(box.getValue().trim()))
                .bounds(cx - 100, y + 26, 98, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Случайный"),
                        b -> box.setValue(AccountManager.getInstance().generateRandomNickname()))
                .bounds(cx + 2, y + 26, 98, 20).build());

        List<AccountManager.AccountEntry> saved = AccountManager.getInstance().getAccountEntries();
        int rows = Math.min(saved.size(), Math.max(0, (this.height - (y + 60) - 36) / 22));
        for (int i = 0; i < rows; i++) {
            String nick = saved.get(i).getNickname();
            this.addRenderableWidget(Button.builder(Component.literal(nick), b -> use(nick))
                    .bounds(cx - 100, y + 58 + i * 22, 200, 20).build());
        }
        this.addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(cx - 100, this.height - 28, 200, 20).build());
    }

    private void use(String nick) {
        if (!nick.matches("[A-Za-z0-9_]{3,16}")) {
            status = "3-16 символов: буквы, цифры, _";
            return;
        }
        AccountManager am = AccountManager.getInstance();
        am.addAccount(nick);
        status = am.switchAccount(nick) ? "Текущий ник: " + nick : "Не удалось сменить ник";
        this.rebuildWidgets();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        uwukozhurok.daamky.menu.DaamkyNightBackground.draw(g, this.width, this.height,
            (float)(System.nanoTime() % 600_000_000_000L / 1E9), 0F, 0F);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int cx = this.width / 2;
        int y = Math.max(56, this.height / 2 - 60);
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, "Аккаунт", cx, y - 42, 0xFFB7D0FF);
        g.drawCenteredString(this.font, "Локальный профиль · offline", cx, y - 29, 0xFF8DA8CD);
        g.drawCenteredString(this.font, status.isEmpty() ? "Ник: " + this.minecraft.getUser().getName() : status, cx, y - 15, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
