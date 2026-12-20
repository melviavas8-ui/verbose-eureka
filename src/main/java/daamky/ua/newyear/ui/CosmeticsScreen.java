package daamky.ua.newyear.ui;

import daamky.ua.newmenu.render.Render2D;
import daamky.ua.newmenu.render.font.Fonts;
import daamky.ua.newyear.CosmeticCatalog;
import daamky.ua.newyear.NewYearStore;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix3x2fStack;

/**
 * Standalone cosmetics shop. It deliberately does not depend on GuiStyle or
 * DaamkyClickGui, so it opens reliably from the main menu and from the
 * "Косметика" tab of the system screen.
 */
public final class CosmeticsScreen extends Screen {
    private static final float CARD_W = 760.0f;
    private static final float CARD_H = 500.0f;
    private static final int COLS = 3;
    private static final int ROWS = 4;
    private static final int PER_PAGE = COLS * ROWS;
    private static final float GRID_X = 34.0f;
    private static final float GRID_Y = 94.0f;
    private static final float ITEM_W = 222.0f;
    private static final float ITEM_H = 76.0f;
    private static final float GAP_X = 10.0f;
    private static final float GAP_Y = 6.0f;
    private static final int GOLD = -12694;
    private static final int TEXT = -722945;
    private static final int DIM = -6641217;

    private static final String[] TAB_LABELS = {
            "ВСЁ", "НОВОГОДНЕЕ", "ГОЛОВА", "ПЛАЩ", "СПИНА", "ПИТОМЕЦ", "КУРТКА", "НОГИ", "ОРУЖИЕ", "ПЕРСОНАЖИ"
    };
    private static final Filter[] TABS = {
            Filter.ALL, Filter.NEW_YEAR, Filter.HEAD, Filter.CAPE, Filter.BACK, Filter.PET, Filter.BODY, Filter.LEGS, Filter.WEAPON, Filter.CHARACTER
    };

    private final Screen parent;
    private Filter filter = Filter.ALL;
    private int page;
    private float ox;
    private float oy;
    private float sc = 1.0f;
    private String notice = "";
    private int noticeColor = GOLD;
    private long noticeUntil;
    private long lastScroll;

    public CosmeticsScreen(Screen parent) {
        super((Component) Component.literal((String) "Косметика"));
        this.parent = parent;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
    }

    private void layout() {
        this.sc = Math.min(1.0f, Math.min(((float) this.width - 16.0f) / CARD_W,
                ((float) this.height - 16.0f) / CARD_H));
        if (this.sc < 0.35f) {
            this.sc = 0.35f;
        }
        this.ox = ((float) this.width - CARD_W * this.sc) * 0.5f;
        this.oy = ((float) this.height - CARD_H * this.sc) * 0.5f;
    }

    private float vx(double mouseX) {
        return (float) ((mouseX - (double) this.ox) / (double) this.sc);
    }

    private float vy(double mouseY) {
        return (float) ((mouseY - (double) this.oy) / (double) this.sc);
    }

    private List<CosmeticCatalog.Item> filtered() {
        ArrayList<CosmeticCatalog.Item> out = new ArrayList<CosmeticCatalog.Item>();
        for (CosmeticCatalog.Item item : CosmeticCatalog.items()) {
            if (!this.filter.accepts(item)) {
                continue;
            }
            out.add(item);
        }
        return out;
    }

    private int pageCount(List<CosmeticCatalog.Item> items) {
        return Math.max(1, (items.size() + PER_PAGE - 1) / PER_PAGE);
    }

    private boolean overClose(double mouseX, double mouseY) {
        float mx = this.vx(mouseX);
        float my = this.vy(mouseY);
        return mx >= CARD_W - 28.0f && mx <= CARD_W - 8.0f && my >= 8.0f && my <= 28.0f;
    }

    private float tabWidth(int index) {
        switch (index) {
            case 1:
                return 88.0f;
            case 2:
                return 68.0f;
            case 3:
                return 56.0f;
            case 4:
                return 58.0f;
            case 5:
                return 76.0f;
            case 6:
                return 64.0f;
            case 7:
                return 54.0f;
            case 8:
                return 62.0f;
            case 9:
                return 86.0f;
            default:
                return 50.0f;
        }
    }

    private float tabsTotalWidth() {
        float total = 0.0f;
        for (int i = 0; i < TABS.length; ++i) {
            total += this.tabWidth(i);
            if (i < TABS.length - 1) {
                total += 4.0f;
            }
        }
        return total;
    }

    private float tabX(int index) {
        float x = (CARD_W - this.tabsTotalWidth()) * 0.5f;
        for (int i = 0; i < index; ++i) {
            x += this.tabWidth(i) + 4.0f;
        }
        return x;
    }

    private int tabAt(double mouseX, double mouseY) {
        float mx = this.vx(mouseX);
        float my = this.vy(mouseY);
        if (my < 60.0f || my > 82.0f) {
            return -1;
        }
        for (int i = 0; i < TABS.length; ++i) {
            float x = this.tabX(i);
            if (mx >= x && mx <= x + this.tabWidth(i)) {
                return i;
            }
        }
        return -1;
    }

    private boolean overPrevious(double mouseX, double mouseY) {
        float mx = this.vx(mouseX);
        float my = this.vy(mouseY);
        return mx >= CARD_W * 0.5f - 134.0f && mx <= CARD_W * 0.5f - 62.0f && my >= 426.0f && my <= 452.0f;
    }

    private boolean overNext(double mouseX, double mouseY) {
        float mx = this.vx(mouseX);
        float my = this.vy(mouseY);
        return mx >= CARD_W * 0.5f + 62.0f && mx <= CARD_W * 0.5f + 134.0f && my >= 426.0f && my <= 452.0f;
    }

    private CosmeticCatalog.Item itemAt(double mouseX, double mouseY) {
        float mx = this.vx(mouseX);
        float my = this.vy(mouseY);
        if (mx < GRID_X || my < GRID_Y) {
            return null;
        }
        int col = (int) ((mx - GRID_X) / (ITEM_W + GAP_X));
        int row = (int) ((my - GRID_Y) / (ITEM_H + GAP_Y));
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return null;
        }
        float localX = mx - (GRID_X + (float) col * (ITEM_W + GAP_X));
        float localY = my - (GRID_Y + (float) row * (ITEM_H + GAP_Y));
        if (localX < 0.0f || localX > ITEM_W || localY < 0.0f || localY > ITEM_H) {
            return null;
        }
        List<CosmeticCatalog.Item> items = this.filtered();
        int index = this.page * PER_PAGE + row * COLS + col;
        return index >= 0 && index < items.size() ? items.get(index) : null;
    }

    private void notify(String text, int color) {
        this.notice = text;
        this.noticeColor = color;
        this.noticeUntil = System.currentTimeMillis() + 2600L;
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        this.layout();
        int width = this.width;
        int height = this.height;

        Matrix3x2fStack ms = context.pose();
        ms.pushMatrix();
        ms.translate(this.ox, this.oy);
        ms.scale(this.sc, this.sc);

        Render2D.drawGradientRound(context, 0.0f, 0.0f, CARD_W, CARD_H, 14.0f,
                -233825490, -233825490, -234353126, -234353126);
        Render2D.drawGradientRound(context, 1.0f, 1.0f, CARD_W - 2.0f, 54.0f, 13.0f,
                1090506346, 318754410, 16764522, 16764522);
        Render2D.drawRoundOutline(context, 0.0f, 0.0f, CARD_W, CARD_H, 14.0f, 1.2f, -1996500358);

        Fonts.SEMIBOLD.drawString(context, "МАГАЗИН КОСМЕТИКИ", 24.0f, 10.0f, 12.5f, GOLD);
        Fonts.REGULAR.drawString(context, "Новогодняя коллекция — за монеты, остальное бесплатно",
                24.0f, 30.0f, 7.0f, DIM);

        NewYearStore store = NewYearStore.get();
        int coins = store.coins();
        NewYearUi.coin(context, CARD_W - 118.0f, 23.0f, 8.0f);
        Fonts.SEMIBOLD.drawRightString(context, String.valueOf(coins), CARD_W - 132.0f, 17.0f, 9.0f, GOLD);
        Fonts.REGULAR.drawRightString(context, "монет", CARD_W - 132.0f, 28.0f, 5.6f, DIM);

        boolean closeHover = this.overClose(mouseX, mouseY);
        Render2D.drawRound(context, CARD_W - 28.0f, 8.0f, 20.0f, 20.0f, 6.0f,
                closeHover ? -2130771713 : -2139037356);
        Fonts.SEMIBOLD.drawCenteredString(context, "×", CARD_W - 18.0f, 11.0f, 13.0f, closeHover ? -32640 : -6311736);

        List<CosmeticCatalog.Item> items = this.filtered();
        int pages = this.pageCount(items);
        if (this.page >= pages) {
            this.page = pages - 1;
        }
        if (this.page < 0) {
            this.page = 0;
        }

        for (int i = 0; i < TABS.length; ++i) {
            float x = this.tabX(i);
            float w = this.tabWidth(i);
            boolean active = this.filter == TABS[i];
            boolean hover = this.vx(mouseX) >= x && this.vx(mouseX) <= x + w
                    && this.vy(mouseY) >= 60.0f && this.vy(mouseY) <= 82.0f;
            Render2D.drawRound(context, x, 60.0f, w, 22.0f, 7.0f,
                    active ? -2145368064 : (hover ? -2137781934 : -2143078358));
            if (active) {
                Render2D.drawRoundOutline(context, x, 60.0f, w, 22.0f, 7.0f, 1.0f, -1711279932);
            }
            Fonts.SEMIBOLD.drawCenteredString(context, TAB_LABELS[i], x + w * 0.5f, 67.0f, 7.2f,
                    active ? GOLD : (hover ? -723724 : -4674379));
        }

        int start = this.page * PER_PAGE;
        int end = Math.min(items.size(), start + PER_PAGE);
        for (int i = start; i < end; ++i) {
            CosmeticCatalog.Item item = items.get(i);
            int visibleIndex = i - start;
            int col = visibleIndex % COLS;
            int row = visibleIndex / COLS;
            float x = GRID_X + (float) col * (ITEM_W + GAP_X);
            float y = GRID_Y + (float) row * (ITEM_H + GAP_Y);
            this.drawItem(context, store, item, x, y, mouseX, mouseY, coins);
        }

        if (items.isEmpty()) {
            Fonts.SEMIBOLD.drawCenteredString(context, "Ничего не найдено", CARD_W * 0.5f, GRID_Y + 40.0f, 9.0f, DIM);
        }

        boolean prevHover = this.overPrevious(mouseX, mouseY);
        boolean nextHover = this.overNext(mouseX, mouseY);
        this.drawPageButton(context, CARD_W * 0.5f - 134.0f, 426.0f, 72.0f, "<", prevHover);
        this.drawPageButton(context, CARD_W * 0.5f + 62.0f, 426.0f, 72.0f, ">", nextHover);
        String pageText = "СТР. " + (this.page + 1) + " / " + pages + "   ·   " + items.size() + " ПРЕДМЕТОВ";
        Fonts.SEMIBOLD.drawCenteredString(context, pageText, CARD_W * 0.5f, 432.0f, 7.2f, -7242620);

        if (System.currentTimeMillis() < this.noticeUntil && !this.notice.isEmpty()) {
            Fonts.SEMIBOLD.drawCenteredString(context, this.notice, CARD_W * 0.5f, 478.0f, 7.8f, this.noticeColor);
        } else {
            Fonts.REGULAR.drawCenteredString(context, "Выбери предмет и нажми на карточку, чтобы надеть или купить",
                    CARD_W * 0.5f, 478.0f, 7.0f, -8153942);
        }

        ms.popMatrix();

        // Let the global snow overlay settle flakes on our custom widgets too.
        GlobalSnowOverlay.addZone(this.ox, this.oy + 8.0f * this.sc, CARD_W * this.sc, 20.0f * this.sc);
        for (int i = 0; i < TABS.length; ++i) {
            GlobalSnowOverlay.addZone(this.ox + this.tabX(i) * this.sc, this.oy + 60.0f * this.sc,
                    this.tabWidth(i) * this.sc, 22.0f * this.sc);
        }
        GlobalSnowOverlay.addZone(this.ox + (CARD_W * 0.5f - 134.0f) * this.sc, this.oy + 426.0f * this.sc,
                72.0f * this.sc, 26.0f * this.sc);
        GlobalSnowOverlay.addZone(this.ox + (CARD_W * 0.5f + 62.0f) * this.sc, this.oy + 426.0f * this.sc,
                72.0f * this.sc, 26.0f * this.sc);
    }

    private void drawPageButton(GuiGraphics context, float x, float y, float w, String label, boolean hover) {
        Render2D.drawGradientRound(context, x, y, w, 26.0f, 8.0f,
                hover ? -2135105536 : -2142936534, hover ? -2135105536 : -2142936534,
                hover ? -2140913296 : -2145395096, hover ? -2140913296 : -2145395096);
        Render2D.drawRoundOutline(context, x, y, w, 26.0f, 8.0f, 1.0f, hover ? -1711279932 : -2131699592);
        Fonts.SEMIBOLD.drawCenteredString(context, label, x + w * 0.5f, y + 7.0f, 9.0f, hover ? -1 : -5000269);
    }

    private void drawItem(GuiGraphics context, NewYearStore store, CosmeticCatalog.Item item,
                          float x, float y, double mouseX, double mouseY, int coins) {
        boolean owned = store.owns(item.id);
        boolean equipped = store.isEquipped(item.id);
        boolean hover = this.vx(mouseX) >= x && this.vx(mouseX) <= x + ITEM_W
                && this.vy(mouseY) >= y && this.vy(mouseY) <= y + ITEM_H;
        int rarity = item.rarity.color;

        int top = mix(-2073204727, rarity, hover ? 0.20f : 0.11f);
        int bottom = mix(-2073204727, rarity, hover ? 0.13f : 0.06f);
        Render2D.drawGradientRound(context, x, y, ITEM_W, ITEM_H, 9.0f, top, top, bottom, bottom);
        Render2D.drawRoundOutline(context, x, y, ITEM_W, ITEM_H, 9.0f,
                equipped ? 1.5f : 1.0f, equipped ? mix(-1, rarity, 0.5f) : (hover ? -1711279932 : -2131699592));
        Render2D.drawRound(context, x + 3.0f, y + 8.0f, 2.5f, ITEM_H - 16.0f, 1.25f, rarity);

        boolean drew = false;
        if (this.minecraft != null && this.minecraft.getResourceManager() != null) {
            Identifier texture = Identifier.fromNamespaceAndPath((String) "daamky",
                    (String) ("textures/gui/cosmetics/" + item.id + ".png"));
            if (this.minecraft.getResourceManager().getResource(texture).isPresent()) {
                Render2D.drawRoundTexture(context, texture, x + 8.0f, y + 12.0f, 52.0f, 52.0f, 8.0f, -1);
                drew = true;
            }
        }
        if (!drew) {
            Render2D.drawRound(context, x + 8.0f, y + 12.0f, 52.0f, 52.0f, 8.0f, mix(-2073204727, rarity, 0.35f));
            String initial = item.slot.ru.isEmpty() ? "?" : item.slot.ru.substring(0, 1);
            Fonts.SEMIBOLD.drawCenteredString(context, initial, x + 34.0f, y + 26.0f, 15.0f, mix(-1, rarity, 0.35f));
        }

        String itemName = Fonts.SEMIBOLD.trimToWidth(item.name, 146.0f, 9.0f);
        Fonts.SEMIBOLD.drawString(context, itemName, x + 68.0f, y + 8.0f, 9.0f, -1);
        String sub = item.rarity.ru + (item.isNewYear() ? " · Новый год" : "");
        sub = Fonts.REGULAR.trimToWidth(sub, 146.0f, 6.8f);
        Fonts.REGULAR.drawString(context, sub, x + 68.0f, y + 24.0f, 6.8f, mix(-6641217, rarity, 0.4f));

        if (owned) {
            boolean canEquip = true;
            String action = equipped ? "СНЯТЬ" : "НАДЕТЬ";
            Fonts.SEMIBOLD.drawString(context, action, x + 68.0f, y + 48.0f, 8.0f,
                    equipped ? -4601378 : -8801025);
            Fonts.REGULAR.drawString(context, "Куплено", x + 68.0f + Fonts.SEMIBOLD.getWidth(action, 8.0f) + 7.0f,
                    y + 49.5f, 6.2f, -9840986);
        } else if (item.price() <= 0) {
            Fonts.SEMIBOLD.drawString(context, "БЕСПЛАТНО", x + 68.0f, y + 48.0f, 8.0f, -7623961);
            Fonts.REGULAR.drawString(context, "получить", x + 68.0f + Fonts.SEMIBOLD.getWidth("БЕСПЛАТНО", 8.0f) + 6.0f,
                    y + 49.5f, 6.2f, -7623961);
        } else {
            boolean afford = coins >= item.price();
            Render2D.drawRound(context, x + 68.0f, y + 48.0f, 5.0f, 5.0f, 2.5f, -10370);
            Fonts.SEMIBOLD.drawString(context, String.valueOf(item.price()), x + 76.0f, y + 46.0f, 8.6f,
                    afford ? GOLD : -2069910);
            Fonts.SEMIBOLD.drawString(context, afford ? "КУПИТЬ" : "МАЛО МОНЕТ", x + 102.0f, y + 48.0f, 7.0f,
                    afford ? -10370 : -2069910);
        }
        GlobalSnowOverlay.addZone(this.ox + x * this.sc, this.oy + y * this.sc, ITEM_W * this.sc, ITEM_H * this.sc);
    }

    private void buyOrEquip(CosmeticCatalog.Item item) {
        NewYearStore store = NewYearStore.get();
        if (store.owns(item.id)) {
            store.toggleEquip(item.id);
            this.notify(store.isEquipped(item.id) ? "Надето: " + item.name : "Снято: " + item.name,
                    store.isEquipped(item.id) ? -4601378 : -8153942);
            return;
        }
        if (item.price() <= 0) {
            if (store.buy(item.id)) {
                this.notify("Получено бесплатно: " + item.name, -7623961);
            }
            return;
        }
        if (store.coins() < item.price()) {
            this.notify("Не хватает монет: нужно " + item.price(), -2069910);
            return;
        }
        if (store.buy(item.id)) {
            this.notify("Куплено и надето: " + item.name, GOLD);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (click.button() != 0) {
            return super.mouseClicked(click, doubled);
        }
        double mouseX = click.x();
        double mouseY = click.y();
        if (this.overClose(mouseX, mouseY)) {
            this.onClose();
            return true;
        }
        int tab = this.tabAt(mouseX, mouseY);
        if (tab >= 0) {
            if (this.filter != TABS[tab]) {
                this.filter = TABS[tab];
                this.page = 0;
            }
            return true;
        }
        if (this.overPrevious(mouseX, mouseY)) {
            List<CosmeticCatalog.Item> items = this.filtered();
            this.page = Math.max(0, this.page - 1);
            this.lastScroll = System.currentTimeMillis();
            return true;
        }
        if (this.overNext(mouseX, mouseY)) {
            List<CosmeticCatalog.Item> items = this.filtered();
            this.page = Math.min(this.pageCount(items) - 1, this.page + 1);
            this.lastScroll = System.currentTimeMillis();
            return true;
        }
        CosmeticCatalog.Item item = this.itemAt(mouseX, mouseY);
        if (item != null) {
            this.buyOrEquip(item);
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount == 0.0) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        long now = System.currentTimeMillis();
        if (now - this.lastScroll < 90L) {
            return true;
        }
        this.lastScroll = now;
        List<CosmeticCatalog.Item> items = this.filtered();
        if (verticalAmount > 0.0) {
            this.page = Math.max(0, this.page - 1);
        } else {
            this.page = Math.min(this.pageCount(items) - 1, this.page + 1);
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        int key = input.key();
        if (key == 256 || key == 257) {
            this.onClose();
            return true;
        }
        if (key == 263) {
            this.page = Math.max(0, this.page - 1);
            return true;
        }
        if (key == 262) {
            List<CosmeticCatalog.Item> items = this.filtered();
            this.page = Math.min(this.pageCount(items) - 1, this.page + 1);
            return true;
        }
        return super.keyPressed(input);
    }

    private static int mix(int from, int to, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int a = Math.round((float) (from >>> 24 & 0xFF) + (float) ((to >>> 24 & 0xFF) - (from >>> 24 & 0xFF)) * t);
        int r = Math.round((float) (from >>> 16 & 0xFF) + (float) ((to >>> 16 & 0xFF) - (from >>> 16 & 0xFF)) * t);
        int g = Math.round((float) (from >>> 8 & 0xFF) + (float) ((to >>> 8 & 0xFF) - (from >>> 8 & 0xFF)) * t);
        int b = Math.round((float) (from & 0xFF) + (float) ((to & 0xFF) - (from & 0xFF)) * t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    private enum Filter {
        ALL, NEW_YEAR, HEAD, CAPE, BACK, PET, BODY, LEGS, WEAPON, CHARACTER;

        boolean accepts(CosmeticCatalog.Item item) {
            switch (this) {
                case ALL:
                    return true;
                case NEW_YEAR:
                    return item.isNewYear();
                case HEAD:
                    return item.slot == CosmeticCatalog.Slot.HEAD;
                case CAPE:
                    return item.slot == CosmeticCatalog.Slot.CAPE;
                case BACK:
                    return item.slot == CosmeticCatalog.Slot.BACK;
                case PET:
                    return item.slot == CosmeticCatalog.Slot.PET;
                case BODY:
                    return item.slot == CosmeticCatalog.Slot.BODY;
                case LEGS:
                    return item.slot == CosmeticCatalog.Slot.LEGS;
                case WEAPON:
                    return item.slot == CosmeticCatalog.Slot.WEAPON;
                case CHARACTER:
                    return item.slot == CosmeticCatalog.Slot.CHARACTER;
                default:
                    return true;
            }
        }
    }
}
