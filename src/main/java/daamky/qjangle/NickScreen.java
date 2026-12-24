package daamky.qjangle;

import daamky.ua.newmenu.mainmenu.AccountManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontManager;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.menu.DaamkyNightBackground;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.ui.layout.ThemeColors;

/** Local nickname profiles, using the same Canvas, fonts and winter scene as the main menu. */
public final class NickScreen extends Screen {
    private static final FontStyle TITLE = FontStyle.a(FontFace.UNBOUNDED_800, 24F);
    private static final FontStyle TITLE_SMALL = FontStyle.a(FontFace.UNBOUNDED_800, 18F);
    private static final FontStyle BUTTON = FontStyle.a(FontFace.GOLOS_500, 13F);
    private static final FontStyle LABEL = FontStyle.a(FontFace.GOLOS_400, 11F);
    private static final FontStyle SECTION = FontStyle.a(FontFace.GOLOS_700, 12F);
    private static final int TEXT = 0xFFF0F5FF, MUTED = 0xFFB4C7E0;

    private final Screen parent;
    // Real Minecraft buttons are registered for focus, narration and input, but painted by Canvas.
    private final List<StyledButton> buttons = new ArrayList<>();
    private EditBox box;
    private String status = "";
    private boolean error;
    private String currentNick;
    private int page, pages, panelX, panelY, panelW, panelH, pad, fieldX, fieldY, fieldW, fieldH;
    private int listY, footerY, listLabelY, titleY, subtitleY, pageSize;
    private boolean compact, pendingRebuild;
    private long lastFrame;

    private enum Kind { PRIMARY, SECONDARY, PROFILE, CURRENT }
    private static final class StyledButton {
        final Button button;
        final Kind kind;
        float hover;
        StyledButton(Button button, Kind kind) { this.button = button; this.kind = kind; }
    }

    public NickScreen(Screen parent) {
        super(Component.literal(tr("Аккаунт", "Account")));
        this.parent = parent;
    }

    private static String tr(String ru, String en) {
        return Translations.cl() ? ru : en;
    }

    @Override
    protected void init() {
        String draft = box == null ? this.minecraft.getUser().getName() : box.getValue();
        currentNick = this.minecraft.getUser().getName();
        buttons.clear();
        lastFrame = 0L;
        FontManager.a(FontFace.UNBOUNDED_800, FontFace.GOLOS_400, FontFace.GOLOS_500, FontFace.GOLOS_700);

        compact = this.height < 270;
        panelW = Math.min(484, Math.max(100, this.width - 24));
        panelH = Math.min(338, Math.max(100, this.height - 16));
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;
        pad = compact ? 10 : 18;
        int left = panelX + pad;
        int inner = panelW - pad * 2;
        int right = left + inner;
        titleY = panelY + (compact ? 17 : 26);
        subtitleY = panelY + (compact ? 33 : 49);
        fieldX = left;
        fieldY = panelY + (compact ? 46 : 67);
        fieldH = compact ? 22 : 30;
        int gap = compact ? 5 : 8;
        boolean inline = inner >= (compact ? 228 : 270);
        int applyW = inline ? (compact ? 66 : 81) : (inner - gap) / 2;
        int randomW = inline ? (compact ? 70 : 78) : inner - applyW - gap;
        fieldW = inline ? inner - applyW - randomW - gap * 2 : inner;

        // Unbordered native EditBox retains clipboard, selection, cursor and IME behavior.
        int textTop = fieldY + (fieldH - 9) / 2;
        box = new EditBox(this.font, fieldX + 9, textTop, Math.max(1, fieldW - 18),
            Math.max(10, fieldY + fieldH - textTop), Component.literal(tr("Ник", "Nickname")));
        box.setBordered(false);
        box.setMaxLength(16);
        box.setValue(draft);
        this.addRenderableWidget(box);

        int actionY = inline ? fieldY : fieldY + fieldH + gap;
        int applyX = inline ? fieldX + fieldW + gap : left;
        addButton(tr("Сменить", "Apply"), applyX, actionY, applyW, fieldH, Kind.PRIMARY,
            () -> use(box.getValue().trim()));
        addButton(tr("Случайный", "Random"), applyX + applyW + gap, actionY, randomW, fieldH, Kind.SECONDARY,
            () -> box.setValue(AccountManager.getInstance().generateRandomNickname()));

        listLabelY = actionY + fieldH + (compact ? 11 : 18);
        listY = listLabelY + (compact ? 9 : 13);
        int rowH = compact ? 20 : 26;
        int rowGap = compact ? 4 : 6;
        int footerH = compact ? 22 : 27;
        footerY = panelY + panelH - pad - footerH;
        int columns = inner >= 290 ? 2 : 1;
        int available = Math.max(0, footerY - listY - 5);
        int rows = Math.max(0, (available + rowGap) / (rowH + rowGap));
        pageSize = Math.max(1, rows * columns);

        AccountManager am = AccountManager.getInstance();
        am.getActiveAccount(); // Ensure the current nickname is included before taking the snapshot.
        List<AccountManager.AccountEntry> saved = am.getAccountEntries();
        pages = Math.max(1, (saved.size() + pageSize - 1) / pageSize);
        page = Math.max(0, Math.min(page, pages - 1));
        int cellW = (inner - rowGap * (columns - 1)) / columns;
        for (int i = 0; i < Math.min(rows * columns, saved.size() - page * pageSize); i++) {
            String nickname = saved.get(page * pageSize + i).getNickname();
            addButton(nickname, left + i % columns * (cellW + rowGap),
                listY + i / columns * (rowH + rowGap), cellW, rowH,
                nickname.equalsIgnoreCase(currentNick) ? Kind.CURRENT : Kind.PROFILE, () -> use(nickname));
        }

        int backW = Math.min(112, inner - 64);
        addButton(tr("Назад", "Back"), left, footerY, backW, footerH, Kind.SECONDARY, this::onClose);
        if (pages > 1 && rows > 0) {
            addButton("<", right - 64, footerY, 29, footerH, Kind.SECONDARY,
                () -> changePage(-1)).active = page > 0;
            addButton(">", right - 29, footerY, 29, footerH, Kind.SECONDARY,
                () -> changePage(1)).active = page + 1 < pages;
        }
    }

    private Button addButton(String label, int x, int y, int w, int h, Kind kind, Runnable action) {
        Button button = Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, h).build();
        this.addWidget(button);
        buttons.add(new StyledButton(button, kind));
        return button;
    }

    private void changePage(int direction) {
        int next = Math.max(0, Math.min(pages - 1, page + direction));
        if (next != page) {
            page = next;
            pendingRebuild = true;
        }
    }

    private void use(String nick) {
        if (!nick.matches("[A-Za-z0-9_]{3,16}")) {
            status = tr("3–16 символов: латиница, цифры, _", "3–16 characters: letters, digits, _");
            error = true;
            return;
        }
        AccountManager am = AccountManager.getInstance();
        am.addAccount(nick);
        boolean success = am.switchAccount(nick);
        error = !success;
        status = success ? tr("Ник успешно изменён", "Nickname changed") : tr("Не удалось сменить ник", "Could not change nickname");
        if (success) box.setValue(nick);
        pendingRebuild = true;
    }

    @Override
    public void tick() {
        // Do not remove the focused/clicked widget while Minecraft is dispatching its event.
        if (pendingRebuild) {
            pendingRebuild = false;
            this.rebuildWidgets();
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        DaamkyNightBackground.draw(g, this.width, this.height,
            (float)(System.nanoTime() % 600_000_000_000L / 1E9), 0F, 0F);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = lastFrame == 0L ? 0F : Math.min(0.05F, (now - lastFrame) / 1.0E9F);
        lastFrame = now;
        float step = ClientSettings.bc ? 1F : 1F - (float)Math.exp(-15F * dt);
        Canvas c = new Canvas(g);

        g.fill(0, 0, this.width, this.height, 0x38070D19);
        g.nextStratum();
        float radius = compact ? 12F : 18F;
        c.a(panelX, panelY, panelW, panelH, radius, 0xE91A263C, 0xF00B1324, 33, false);
        c.a(panelX, panelY, panelW, panelH, radius, 1F, ThemeColors.w(85));
        c.a(panelX + pad, panelY + 1, panelW - pad * 2, 1.5F, 1F,
            ThemeColors.w(140), ThemeColors.w(40), 0, false);

        int left = panelX + pad;
        int right = panelX + panelW - pad;
        FontStyle title = compact ? TITLE_SMALL : TITLE;
        c.a(title, tr("Аккаунт", "Account"), left, c.a(title, titleY), TEXT);
        String current = tr("Локальный ник: ", "Local nickname: ") + currentNick;
        float statusWidth = c.b(LABEL, status);
        boolean separateStatus = !status.isEmpty() && c.b(LABEL, current) + statusWidth + 12F <= right - left;
        String subtitle = status.isEmpty() || separateStatus ? current : status;
        int feedbackColor = error ? 0xFFFF9B9B : 0xFF8EE6C2;
        c.a(LABEL, subtitle, left, c.a(LABEL, subtitleY), subtitle.equals(current) ? MUTED : feedbackColor);
        if (separateStatus) {
            c.a(LABEL, status, right - statusWidth, c.a(LABEL, subtitleY), feedbackColor);
        }

        // A custom input shell; only the editable text/cursor itself is rendered by Minecraft.
        boolean fieldHover = inside(mouseX, mouseY, fieldX, fieldY, fieldW, fieldH);
        c.a(fieldX, fieldY, fieldW, fieldH, 8F, 0xCE0D1729, 0xD5101C2F, 0, false);
        c.a(fieldX, fieldY, fieldW, fieldH, 8F, 1F,
            box.isFocused() ? ThemeColors.nh : fieldHover ? ThemeColors.w(120) : 0x386F8FB5);

        c.a(SECTION, tr("Сохранённые ники", "Saved nicknames"), left, c.a(SECTION, listLabelY), TEXT);
        if (pages > 1) {
            String pageText = (page + 1) + " / " + pages;
            c.a(LABEL, pageText, right - c.b(LABEL, pageText), c.a(LABEL, listLabelY), MUTED);
        }
        for (StyledButton item : buttons) {
            drawButton(c, item, mouseX, mouseY, step);
        }
        g.nextStratum();
        super.render(g, mouseX, mouseY, delta);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void drawButton(Canvas c, StyledButton item, int mx, int my, float step) {
        Button b = item.button;
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        boolean focused = b.isFocused();
        boolean hover = b.active && (inside(mx, my, x, y, w, h) || focused);
        item.hover += ((hover ? 1F : 0F) - item.hover) * step;
        float a = item.hover;
        boolean primary = item.kind == Kind.PRIMARY;
        boolean current = item.kind == Kind.CURRENT;
        int top = primary ? ThemeColors.a(ThemeColors.nh, ThemeColors.ws, 0.3F * a)
            : ThemeColors.a(0xB9293A54, ThemeColors.w(170), 0.48F * a);
        int bottom = primary ? ThemeColors.a(ThemeColors.jh, ThemeColors.nh, 0.35F * a)
            : ThemeColors.a(0xCB152237, ThemeColors.w(90), 0.55F * a);
        if (current) {
            top = ThemeColors.a(top, ThemeColors.w(155), 0.46F);
            bottom = ThemeColors.a(bottom, ThemeColors.w(104), 0.46F);
        }
        if (!b.active) {
            top = Canvas.a(top, 0.42F);
            bottom = Canvas.a(bottom, 0.42F);
        }
        c.a(x, y, w, h, 8F, top, bottom, 0, false);
        c.a(x, y, w, h, 8F, 1F, focused || current ? ThemeColors.ws
            : ThemeColors.w(Math.round(31F + 94F * a)));
        String label = b.getMessage().getString();
        float textWidth = c.b(BUTTON, label);
        // Long profiles remain fully accessible; scissor only constrains their visual label.
        boolean clipped = textWidth > w - 10;
        if (clipped) c.b(x + 5, y, Math.max(0, w - 10), h);
        c.a(BUTTON, label, x + Math.max(5F, (w - textWidth) / 2F), c.a(BUTTON, y + h / 2F),
            b.active ? (primary ? ThemeColors.uy : TEXT) : 0xFF8092A9);
        if (clipped) c.bm();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() == 0 && inside(click.x(), click.y(), fieldX, fieldY, fieldW, fieldH)) {
            this.setFocused(box);
            box.setFocused(true);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount != 0 && inside(mouseX, mouseY, panelX, listY, panelW, Math.max(0, footerY - listY))) {
            changePage(verticalAmount > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (box != null && box.isFocused() && (input.key() == 257 || input.key() == 335)) {
            use(box.getValue().trim());
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
