package daamky.gui;

import daamky.render.Gfx;
import daamky.render.SdfRect;
import daamky.render.Txt;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.Setting;
import daamky.ua.api.settings.impl.BindSetting;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ButtonSetting;
import daamky.ua.api.settings.impl.ColorSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.MultiModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.api.settings.impl.StringSetting;
import daamky.ua.api.theme.ClientTheme;
import daamky.ua.api.theme.ThemeManager;
import daamky.ua.manager.Manager;
import daamky.ua.screens.csgui.CsAutoBuyPanel;
import daamky.ua.utils.render.item.RenderItem;
import daamky.ua.utils.render.ui.Render2D;
import daamky.ua.api.settings.bind.KeyBind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2f;
import net.minecraft.client.gui.navigation.ScreenRectangle;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Darklayer / System ClickGUI. It uses Daamky's current module and setting APIs. */
public final class SystemGuiScreen extends Screen {
    private static final float W = 620f;
    private static final float H = 360f;
    private static final float SIDEBAR = 132f;
    private static final float LIST_X = 144f;
    private static final float LIST_W = 220f;
    private static final float DETAIL_X = 374f;
    private static final float DETAIL_W = 232f;
    private static final float CONTENT_TOP = 58f;
    private static final float CONTENT_BOTTOM = 348f;

    private static final int C_WINDOW = 0xFF09090A;
    private static final int C_SIDEBAR = 0xFF070708;
    private static final int C_PANEL = 0xFF0E0E10;
    private static final int C_FIELD = 0xFF151518;
    private static final int C_HOVER = 0xFF202023;
    private static final int C_BORDER = 0xFF29292D;
    private static final int C_WHITE = 0xFFF0F0F2;
    private static final int C_MUTED = 0xFF929298;
    private static final int C_DIM = 0xFF66666D;
    private static final int C_ON = 0xFFDCDCE0;
    private static final int C_OFF = 0xFF39393E;

    private static final ModuleCategory[] CATEGORIES = {
            ModuleCategory.COMBAT, ModuleCategory.MOVEMENT, ModuleCategory.VISUAL,
            ModuleCategory.PLAYER, ModuleCategory.WORLD, ModuleCategory.MISC,
            ModuleCategory.DISPLAY
    };
    private static final String[] CATEGORY_NAMES = {
            "Combat", "Movement", "Visual", "Player", "World", "Misc", "Appearance"
    };

    private record Hit(float x, float y, float w, float h, Runnable left, Runnable right) {
        boolean contains(float px, float py) {
            return px >= x && px <= x + w && py >= y && py <= y + h;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    private final java.util.IdentityHashMap<MultiModeSetting, Integer> multiModeCursor = new java.util.IdentityHashMap<>();
    private final CsAutoBuyPanel autoBuyPanel = new CsAutoBuyPanel();
    private ModuleCategory category = ModuleCategory.COMBAT;
    private Module selectedModule;
    private Setting<?> bindingSetting;
    private boolean searchFocused;
    private boolean themesPage;
    private boolean autoBuyPage;
    private String search = "";
    private String editingText = "";
    private String originalText = "";
    private StringSetting textSetting;
    private float scale = 1f;
    private float originX;
    private float originY;
    private float mouseX;
    private float mouseY;
    private float moduleScroll;
    private float settingsScroll;
    private float maxModuleScroll;
    private float maxSettingsScroll;
    private NumberSetting draggingNumber;
    private float draggingX;
    private float draggingW;
    private float lastFrameDelta = 0.016f;
    private long lastFrameNanos;
    private float openProgress;
    private boolean closing;

    public SystemGuiScreen() {
        super(Component.literal("Daamky System"));
        selectFirstModule();
    }

    @Override
    protected void init() {
        super.init();
        this.selectFirstModule();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!GuiStyle.isDarklayer() && Minecraft.getInstance().screen == this) {
            Minecraft.getInstance().setScreen(GuiStyle.create());
        }
    }

    private void selectFirstModule() {
        List<Module> modules = modulesForPage();
        if (selectedModule == null || !modules.contains(selectedModule)) {
            selectedModule = modules.isEmpty() ? null : modules.getFirst();
            settingsScroll = 0f;
        }
    }

    private List<Module> modulesForPage() {
        if (Manager.getModules() == null || themesPage || autoBuyPage || category == null) return List.of();
        String query = search.trim().toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module module : Manager.getModules().getByCategory(category)) {
            if (module == null || module.isHidden()) continue;
            if (category == ModuleCategory.DISPLAY && !module.getName().equalsIgnoreCase("Appearance")) continue;
            if (!query.isEmpty() && !module.getName().toLowerCase(Locale.ROOT).contains(query)
                    && !module.getDescription().toLowerCase(Locale.ROOT).contains(query)) continue;
            out.add(module);
        }
        out.sort(Comparator.comparing(module -> module.getName().toLowerCase(Locale.ROOT)));
        return out;
    }

    private void selectCategory(ModuleCategory next) {
        this.autoBuyPanel.onGuiClosed();
        this.category = next;
        this.themesPage = false;
        this.autoBuyPage = false;
        this.search = "";
        this.searchFocused = false;
        this.moduleScroll = 0f;
        this.settingsScroll = 0f;
        this.selectFirstModule();
    }

    private void selectThemes() {
        this.autoBuyPanel.onGuiClosed();
        this.themesPage = true;
        this.autoBuyPage = false;
        this.search = "";
        this.searchFocused = false;
        this.moduleScroll = 0f;
        this.selectedModule = null;
    }

    private void selectAutoBuy() {
        this.autoBuyPanel.onGuiClosed();
        this.autoBuyPage = true;
        this.themesPage = false;
        this.search = "";
        this.searchFocused = false;
        this.moduleScroll = 0f;
        this.selectedModule = null;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float deltaTicks) {
        long now = System.nanoTime();
        lastFrameDelta = lastFrameNanos == 0L ? 0.016f : Math.min(0.05f, (now - lastFrameNanos) / 1.0E9f);
        lastFrameNanos = now;
        openProgress = Math.min(1f, openProgress + lastFrameDelta * 4.8f);

        Gfx.ctx = graphics;
        Gfx.scissor = null;
        hits.clear();
        float fit = Math.min(1f, Math.min((this.width - 18f) / W, (this.height - 18f) / H));
        float guiScale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        scale = Math.min(fit, Math.min(2f / Math.max(1f, guiScale), fit));
        if (scale <= 0f) scale = 1f;
        originX = (this.width - W * scale) * 0.5f;
        originY = (this.height - H * scale) * 0.5f;
        this.mouseX = (mouseX - originX) / scale;
        this.mouseY = (mouseY - originY) / scale;

        graphics.fill(0, 0, this.width, this.height, 0x65000000);
        graphics.pose().pushMatrix();
        graphics.pose().translate(originX, originY);
        graphics.pose().scale(scale, scale);
        Matrix3x2f matrix = new Matrix3x2f(graphics.pose());

        float a = easeOutCubic(openProgress);
        drawWindow(matrix, a);
        drawSidebar(matrix, a);
        drawHeader(matrix, a);
        if (themesPage) drawThemes(matrix, a);
        else if (autoBuyPage) drawAutoBuy(graphics);
        else {
            drawModuleList(matrix, a);
            drawDetails(matrix, a);
        }

        graphics.pose().popMatrix();
        Gfx.scissor = null;
    }

    private static float easeOutCubic(float t) {
        float v = Math.max(0f, Math.min(1f, t));
        return 1f - (float)Math.pow(1f - v, 3);
    }

    private void rect(Matrix3x2f m, float x, float y, float w, float h, float radius, int color) {
        SdfRect.fill(m, x, y, w, h, radius, color);
    }

    private void outline(Matrix3x2f m, float x, float y, float w, float h, float radius, int color) {
        SdfRect.border(m, x, y, w, h, radius, 1f, color);
    }

    private void label(Matrix3x2f m, String text, float x, float y, float size, int color) {
        Txt.reg(m, text, x, y, size, color);
    }

    private void strong(Matrix3x2f m, String text, float x, float y, float size, int color) {
        Txt.bold(m, text, x, y, size, color);
    }

    private void addHit(float x, float y, float w, float h, Runnable left, Runnable right) {
        hits.add(new Hit(x, y, w, h, left, right));
    }

    private void addHitClipped(float x, float y, float w, float h, Runnable left, Runnable right,
                               float clipX, float clipY, float clipW, float clipH) {
        float x1 = Math.max(x, clipX);
        float y1 = Math.max(y, clipY);
        float x2 = Math.min(x + w, clipX + clipW);
        float y2 = Math.min(y + h, clipY + clipH);
        if (x2 > x1 && y2 > y1) hits.add(new Hit(x1, y1, x2 - x1, y2 - y1, left, right));
    }

    private void setScissor(float x, float y, float w, float h) {
        int left = (int)Math.floor(originX + x * scale);
        int top = (int)Math.floor(originY + y * scale);
        int right = (int)Math.ceil(originX + (x + w) * scale);
        int bottom = (int)Math.ceil(originY + (y + h) * scale);
        Gfx.scissor = new ScreenRectangle(left, top, Math.max(0, right - left), Math.max(0, bottom - top));
    }

    private boolean hovered(float x, float y, float w, float h) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    private void drawWindow(Matrix3x2f m, float alpha) {
        rect(m, 0, 0, W, H, 9f, C_WINDOW);
        outline(m, 0, 0, W, H, 9f, (Math.round(alpha * 255f) << 24) | 0x303035);
        rect(m, 0, 0, SIDEBAR, H, 9f, C_SIDEBAR);
        rect(m, SIDEBAR - 2, 0, 2, H, 0f, C_SIDEBAR);
        rect(m, SIDEBAR, 0, 1f, H, 0f, C_BORDER);
    }

    private void drawSidebar(Matrix3x2f m, float alpha) {
        strong(m, "daamky", 16, 20, 13f, C_WHITE);
        label(m, "DARKLAYER", 17, 34, 6.2f, C_MUTED);
        label(m, "MODULES", 16, 62, 6.1f, C_DIM);
        for (int i = 0; i < CATEGORIES.length; i++) {
            final ModuleCategory target = CATEGORIES[i];
            float y = 67f + i * 27f;
            boolean active = !themesPage && !autoBuyPage && category == target;
            boolean hover = hovered(8, y, 116, 26);
            if (active) {
                rect(m, 8, y, 116, 26, 6f, C_HOVER);
                rect(m, 8, y + 6, 2f, 14f, 1f, C_WHITE);
            } else if (hover) {
                rect(m, 8, y, 116, 26, 6f, 0xFF151518);
            }
            label(m, CATEGORY_NAMES[i], 20, y + 16.5f, 8.2f, active ? C_WHITE : C_MUTED);
            addHit(8, y, 116, 26, () -> selectCategory(target), null);
        }
        float autoY = 67f + CATEGORIES.length * 27f + 5f;
        boolean autoActive = autoBuyPage;
        if (autoActive || hovered(8, autoY, 116, 26)) rect(m, 8, autoY, 116, 26, 6f, autoActive ? C_HOVER : 0xFF151518);
        if (autoActive) rect(m, 8, autoY + 6, 2f, 14f, 1f, C_WHITE);
        label(m, "AutoBuy", 20, autoY + 16.5f, 8.2f, autoActive ? C_WHITE : C_MUTED);
        addHit(8, autoY, 116, 26, this::selectAutoBuy, null);

        float ty = autoY + 31f;
        boolean themeActive = themesPage;
        if (themeActive || hovered(8, ty, 116, 26)) rect(m, 8, ty, 116, 26, 6f, themeActive ? C_HOVER : 0xFF151518);
        if (themeActive) rect(m, 8, ty + 6, 2f, 14f, 1f, C_WHITE);
        label(m, "Themes", 20, ty + 16.5f, 8.2f, themeActive ? C_WHITE : C_MUTED);
        addHit(8, ty, 116, 26, this::selectThemes, null);
        label(m, "DAAMKY CLIENT", 16, H - 19, 5.8f, C_DIM);
    }

    private void drawHeader(Matrix3x2f m, float alpha) {
        String title = themesPage ? "Themes" : (autoBuyPage ? "AutoBuy" : CATEGORY_NAMES[indexOf(category)]);
        strong(m, title, 146, 23, 11f, C_WHITE);
        label(m, themesPage ? "Choose your client accent" : (autoBuyPage ? "Auction assistant" : "Manage modules and settings"), 146, 36, 6.8f, C_MUTED);
        if (!themesPage && !autoBuyPage) {
            float sx = 432, sy = 13, sw = 174, sh = 24;
            rect(m, sx, sy, sw, sh, 5f, C_FIELD);
            outline(m, sx, sy, sw, sh, 5f, searchFocused ? 0xFF77777E : C_BORDER);
            String shown = search.isEmpty() ? "Search modules..." : search;
            label(m, shown, sx + 8, sy + 15.5f, 7f, search.isEmpty() ? C_DIM : C_WHITE);
            addHit(sx, sy, sw, sh, () -> searchFocused = true, null);
        } else if (themesPage) {
            String count = ThemeManager.themes().size() + " themes";
            label(m, count, 578f - Txt.wReg(count, 7f), 29f, 7f, C_MUTED);
        }
    }

    private int indexOf(ModuleCategory value) {
        for (int i = 0; i < CATEGORIES.length; i++) if (CATEGORIES[i] == value) return i;
        return 0;
    }

    private void drawModuleList(Matrix3x2f m, float alpha) {
        rect(m, LIST_X, CONTENT_TOP, LIST_W, CONTENT_BOTTOM - CONTENT_TOP, 7f, C_PANEL);
        outline(m, LIST_X, CONTENT_TOP, LIST_W, CONTENT_BOTTOM - CONTENT_TOP, 7f, C_BORDER);
        label(m, "MODULE LIST", LIST_X + 11, CONTENT_TOP + 15, 6f, C_DIM);

        List<Module> modules = modulesForPage();
        float contentHeight = modules.size() * 43f;
        maxModuleScroll = Math.max(0f, contentHeight - 258f);
        moduleScroll = Math.max(0f, Math.min(maxModuleScroll, moduleScroll));
        float y = CONTENT_TOP + 25f - moduleScroll;
        setScissor(LIST_X + 1, CONTENT_TOP + 22, LIST_W - 2, CONTENT_BOTTOM - CONTENT_TOP - 25);
        for (Module module : modules) {
            float rowY = y;
            if (rowY + 38f >= CONTENT_TOP + 22f && rowY <= CONTENT_BOTTOM - 4f) {
                boolean selected = module == selectedModule;
                boolean over = hovered(LIST_X + 7, rowY, LIST_W - 14, 38);
                int bg = selected ? 0xFF242428 : (over ? 0xFF19191C : 0xFF121214);
                rect(m, LIST_X + 7, rowY, LIST_W - 14, 38, 5f, bg);
                if (selected) outline(m, LIST_X + 7, rowY, LIST_W - 14, 38, 5f, 0xFF3A3A40);
                strong(m, clip(module.getName(), 145f, 8f), LIST_X + 16, rowY + 16, 8f, C_WHITE);
                label(m, clip(module.getDescription(), 168f, 6f), LIST_X + 16, rowY + 28, 6f, C_MUTED);
                float bx = LIST_X + LIST_W - 39f;
                drawSwitch(m, bx, rowY + 13, module.isEnabled());
                addHitClipped(LIST_X + 7, rowY, LIST_W - 14, 38,
                        () -> { selectedModule = module; settingsScroll = 0f; },
                        module::toggle, LIST_X + 7, CONTENT_TOP + 22, LIST_W - 14, CONTENT_BOTTOM - CONTENT_TOP - 25);
                addHitClipped(bx - 3, rowY + 7, 27, 24, module::toggle, null,
                        LIST_X + 7, CONTENT_TOP + 22, LIST_W - 14, CONTENT_BOTTOM - CONTENT_TOP - 25);
            }
            y += 43f;
        }
        if (modules.isEmpty()) label(m, "No modules here", LIST_X + 12, CONTENT_TOP + 54, 7.5f, C_MUTED);
        Gfx.scissor = null;
        if (maxModuleScroll > 0) drawScrollbar(m, LIST_X + LIST_W - 5, CONTENT_TOP + 26, CONTENT_BOTTOM - CONTENT_TOP - 35, moduleScroll, maxModuleScroll);
    }

    private void drawDetails(Matrix3x2f m, float alpha) {
        rect(m, DETAIL_X, CONTENT_TOP, DETAIL_W, CONTENT_BOTTOM - CONTENT_TOP, 7f, C_PANEL);
        outline(m, DETAIL_X, CONTENT_TOP, DETAIL_W, CONTENT_BOTTOM - CONTENT_TOP, 7f, C_BORDER);
        if (selectedModule == null) {
            label(m, "Select a module", DETAIL_X + 14, CONTENT_TOP + 27, 8f, C_MUTED);
            return;
        }

        strong(m, clip(selectedModule.getName(), 156f, 9f), DETAIL_X + 12, CONTENT_TOP + 18, 9f, C_WHITE);
        drawSwitch(m, DETAIL_X + DETAIL_W - 43, CONTENT_TOP + 7, selectedModule.isEnabled());
        addHit(DETAIL_X + DETAIL_W - 49, CONTENT_TOP + 3, 39, 27, selectedModule::toggle, null);
        label(m, clip(selectedModule.getDescription(), DETAIL_W - 24, 6.3f), DETAIL_X + 12, CONTENT_TOP + 31, 6.3f, C_MUTED);
        rect(m, DETAIL_X + 10, CONTENT_TOP + 41, DETAIL_W - 20, 1, 0, C_BORDER);

        List<Setting<?>> settings = selectedModule.getSettings();
        float contentHeight = 30f;
        for (Setting<?> setting : settings) if (setting.isVisible()) contentHeight += setting instanceof NumberSetting ? 42f : 30f;
        maxSettingsScroll = Math.max(0f, contentHeight - (CONTENT_BOTTOM - (CONTENT_TOP + 48f) - 2f));
        settingsScroll = Math.max(0f, Math.min(maxSettingsScroll, settingsScroll));
        float y = CONTENT_TOP + 51f - settingsScroll;
        float clipY = CONTENT_TOP + 48f;
        float clipH = CONTENT_BOTTOM - clipY - 2f;
        setScissor(DETAIL_X + 1, clipY, DETAIL_W - 2, clipH);
        drawBindRow(m, selectedModule.getBindSetting(), y, clipY, clipH);
        y += 30f;
        for (Setting<?> setting : settings) {
            if (!setting.isVisible()) continue;
            float rowH = setting instanceof NumberSetting ? 42f : 30f;
            if (y + rowH >= clipY && y <= CONTENT_BOTTOM - 3f) drawSetting(m, setting, y, rowH, clipY, clipH);
            y += rowH;
        }
        Gfx.scissor = null;
        if (maxSettingsScroll > 0) drawScrollbar(m, DETAIL_X + DETAIL_W - 5, CONTENT_TOP + 49, 224, settingsScroll, maxSettingsScroll);
    }

    private void drawBindRow(Matrix3x2f m, BindSetting bind, float y, float clipY, float clipH) {
        rect(m, DETAIL_X + 10, y, DETAIL_W - 20, 25, 4f, C_FIELD);
        label(m, "Bind", DETAIL_X + 17, y + 15.5f, 7f, C_MUTED);
        String value = bindingSetting == bind ? "Press a key..." : bind.getValue().getDisplayName();
        strong(m, value, DETAIL_X + DETAIL_W - 18 - Txt.wBold(value, 7f), y + 15.5f, 7f, bindingSetting == bind ? C_WHITE : C_MUTED);
        addHitClipped(DETAIL_X + 10, y, DETAIL_W - 20, 25, () -> bindingSetting = bind, null,
                DETAIL_X + 10, clipY, DETAIL_W - 20, clipH);
    }

    private void drawSetting(Matrix3x2f m, Setting<?> setting, float y, float rowH, float clipY, float clipH) {
        float x = DETAIL_X + 10;
        float w = DETAIL_W - 20;
        boolean over = hovered(x, y, w, rowH - 2);
        rect(m, x, y, w, rowH - 2, 4f, over ? 0xFF19191C : C_FIELD);
        String name = setting.getName();
        if (setting instanceof BooleanSetting bool) {
            label(m, name, x + 7, y + 17, 7.2f, C_WHITE);
            drawSwitch(m, x + w - 29, y + 7, bool.getValue());
            addHitClipped(x, y, w, rowH, bool::toggle, null, x, clipY, w, clipH);
        } else if (setting instanceof NumberSetting number) {
            label(m, name, x + 7, y + 14, 7f, C_WHITE);
            String value = format(number.getValue());
            strong(m, value, x + w - 8 - Txt.wBold(value, 7f), y + 14, 7f, C_MUTED);
            float sx = x + 8, sy = y + 25, sw = w - 16;
            rect(m, sx, sy, sw, 3, 2, C_OFF);
            double ratio = (number.getValue() - number.getMin()) / Math.max(0.0001, number.getMax() - number.getMin());
            rect(m, sx, sy, sw * (float)Math.max(0, Math.min(1, ratio)), 3, 2, C_ON);
            addHitClipped(sx, y + 20, sw, 18, () -> { draggingNumber = number; draggingX = sx; draggingW = sw; applyNumberDrag(mouseX); }, null, x, clipY, w, clipH);
        } else if (setting instanceof ModeSetting mode) {
            label(m, name, x + 7, y + 17, 7f, C_WHITE);
            String value = mode.getValue();
            strong(m, value, x + w - 9 - Txt.wBold(value, 7f), y + 17, 7f, C_MUTED);
            addHitClipped(x, y, w, rowH, () -> cycleMode(mode, 1), () -> cycleMode(mode, -1), x, clipY, w, clipH);
        } else if (setting instanceof MultiModeSetting multi) {
            label(m, name, x + 7, y + 17, 7f, C_WHITE);
            List<String> modes = multi.getModes();
            String nextMode = modes.isEmpty() ? "—" : modes.get(Math.floorMod(multiModeCursor.getOrDefault(multi, 0), modes.size()));
            String value = multi.selectedCount() + " · " + nextMode + (multi.isSelected(nextMode) ? " ✓" : " +");
            value = clip(value, w - 68f, 6f);
            strong(m, value, x + w - 9 - Txt.wBold(value, 6f), y + 17, 6f, C_MUTED);
            addHitClipped(x, y, w, rowH, () -> cycleMulti(multi, multiModeCursor), null, x, clipY, w, clipH);
        } else if (setting instanceof ButtonSetting button) {
            label(m, name, x + 7, y + 17, 7f, C_WHITE);
            String value = "Run";
            strong(m, value, x + w - 9 - Txt.wBold(value, 7f), y + 17, 7f, C_WHITE);
            addHitClipped(x, y, w, rowH, button::press, null, x, clipY, w, clipH);
        } else if (setting instanceof BindSetting bind) {
            label(m, name, x + 7, y + 17, 7f, C_WHITE);
            String value = bindingSetting == bind ? "Press a key..." : bind.getValue().getDisplayName();
            strong(m, value, x + w - 9 - Txt.wBold(value, 7f), y + 17, 7f, C_MUTED);
            addHitClipped(x, y, w, rowH, () -> bindingSetting = bind, null, x, clipY, w, clipH);
        } else if (setting instanceof ColorSetting color) {
            label(m, name, x + 7, y + 17, 7f, C_WHITE);
            Color v = color.getValue();
            rect(m, x + w - 30, y + 7, 20, 13, 3, v.getRGB());
            outline(m, x + w - 30, y + 7, 20, 13, 3, C_BORDER);
            addHitClipped(x, y, w, rowH, () -> color.setValue(nextColor(color.getValue())), null, x, clipY, w, clipH);
        } else if (setting instanceof StringSetting string) {
            label(m, name, x + 7, y + 17, 7f, C_WHITE);
            String value = string == textSetting ? editingText : string.getValue();
            value = value == null ? "" : value;
            value = clip(value, 112f, 6.6f);
            strong(m, value.isEmpty() ? "Edit" : value, x + w - 9 - Txt.wBold(value.isEmpty() ? "Edit" : value, 6.6f), y + 17, 6.6f, C_MUTED);
            addHitClipped(x, y, w, rowH, () -> {
                textSetting = string;
                editingText = string.getValue() == null ? "" : string.getValue();
                originalText = editingText;
            }, null, x, clipY, w, clipH);
        } else {
            label(m, name, x + 7, y + 17, 7f, C_WHITE);
        }
    }

    private void drawAutoBuy(GuiGraphics graphics) {
        // Reuse the same auction workspace from DaamkyClickGUI: catalog, rules and parser.
        Render2D.beginFrame(graphics);
        RenderItem.beginGuiFrame();
        int accent = ThemeManager.current().accent().getRGB();
        autoBuyPanel.render(graphics, LIST_X, CONTENT_TOP, W - LIST_X - 14f,
                CONTENT_BOTTOM - CONTENT_TOP, 1f, 0.82f, accent,
                Math.round(mouseX), Math.round(mouseY));
        Render2D.flush();
        graphics.nextStratum();
    }

    private void drawThemes(Matrix3x2f m, float alpha) {
        rect(m, LIST_X, CONTENT_TOP, W - LIST_X - 14, CONTENT_BOTTOM - CONTENT_TOP, 7f, C_PANEL);
        outline(m, LIST_X, CONTENT_TOP, W - LIST_X - 14, CONTENT_BOTTOM - CONTENT_TOP, 7f, C_BORDER);
        label(m, "CLIENT THEMES", LIST_X + 12, CONTENT_TOP + 17, 6f, C_DIM);
        List<ClientTheme> themes = ThemeManager.themes();
        float x0 = LIST_X + 12, y0 = CONTENT_TOP + 30;
        setScissor(LIST_X + 1, CONTENT_TOP + 24, W - LIST_X - 16, CONTENT_BOTTOM - CONTENT_TOP - 26);
        for (int i = 0; i < themes.size(); i++) {
            ClientTheme theme = themes.get(i);
            int col = i % 2, row = i / 2;
            float x = x0 + col * 218f, y = y0 + row * 42f;
            boolean selected = ThemeManager.current().name().equals(theme.name());
            rect(m, x, y, 204, 38, 5, selected ? 0xFF242428 : (hovered(x, y, 204, 38) ? 0xFF1B1B1E : C_FIELD));
            outline(m, x, y, 204, 38, 5, selected ? 0xFF55555B : C_BORDER);
            rect(m, x + 9, y + 9, 20, 20, 5, theme.accent().getRGB());
            label(m, theme.name(), x + 39, y + 16, 8f, C_WHITE);
            label(m, selected ? "Selected" : "Select theme", x + 39, y + 27, 6f, C_MUTED);
            addHitClipped(x, y, 204, 38, () -> ThemeManager.select(theme.name()), null,
                    LIST_X + 1, CONTENT_TOP + 24, W - LIST_X - 16, CONTENT_BOTTOM - CONTENT_TOP - 26);
        }
        Gfx.scissor = null;
    }

    private void drawSwitch(Matrix3x2f m, float x, float y, boolean on) {
        rect(m, x, y, 26, 12, 6, on ? C_ON : C_OFF);
        rect(m, x + (on ? 15 : 2), y + 2, 8, 8, 4, on ? 0xFF101012 : 0xFFB7B7BC);
    }

    private void drawScrollbar(Matrix3x2f m, float x, float y, float h, float value, float max) {
        rect(m, x, y, 2, h, 1, 0xFF222226);
        float thumbH = Math.max(24f, h * h / (h + max));
        float thumbY = y + (h - thumbH) * (max <= 0 ? 0 : value / max);
        rect(m, x, thumbY, 2, thumbH, 1, 0xFF77777E);
    }

    private static String clip(String text, float width, float size) {
        if (text == null) return "";
        String value = text;
        while (!value.isEmpty() && Txt.wReg(value, size) > width) value = value.substring(0, value.length() - 1);
        return value.equals(text) ? value : value + "…";
    }

    private static String format(double value) {
        if (Math.abs(value - Math.round(value)) < 0.0001) return Long.toString(Math.round(value));
        return String.format(Locale.ROOT, "%.2f", value)
                .replaceAll("0+$", "")
                .replaceAll("\\.$", "");
    }

    private static Color nextColor(Color current) {
        float[] hsb = Color.RGBtoHSB(current.getRed(), current.getGreen(), current.getBlue(), null);
        int rgb = Color.HSBtoRGB((hsb[0] + 0.08f) % 1f, Math.max(0.35f, hsb[1]), Math.max(0.55f, hsb[2]));
        return new Color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, current.getAlpha());
    }

    private static void cycleMode(ModeSetting setting, int direction) {
        List<String> modes = setting.getVisibleModes();
        if (modes.isEmpty()) return;
        int index = Math.max(0, modes.indexOf(setting.getValue()));
        int next = Math.floorMod(index + direction, modes.size());
        setting.setValue(modes.get(next));
    }

    private static void cycleMulti(MultiModeSetting setting, java.util.IdentityHashMap<MultiModeSetting, Integer> cursor) {
        List<String> modes = setting.getModes();
        if (modes.isEmpty()) return;
        int index = Math.floorMod(cursor.getOrDefault(setting, 0), modes.size());
        String mode = modes.get(index);
        setting.setSelected(mode, !setting.isSelected(mode));
        cursor.put(setting, (index + 1) % modes.size());
    }

    private void applyNumberDrag(float localX) {
        if (draggingNumber == null || draggingW <= 0f) return;
        double ratio = Math.max(0d, Math.min(1d, (localX - draggingX) / draggingW));
        double value = draggingNumber.getMin() + ratio * (draggingNumber.getMax() - draggingNumber.getMin());
        draggingNumber.setValue(value);
    }

    private void updateMouse(double x, double y) {
        mouseX = (float)((x - originX) / scale);
        mouseY = (float)((y - originY) / scale);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        updateMouse(click.x(), click.y());
        int button = click.button();
        if (autoBuyPage) {
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit hit = hits.get(i);
                if (hit.contains(mouseX, mouseY)) {
                    Runnable action = button == 1 && hit.right() != null ? hit.right() : hit.left();
                    if (action != null) action.run();
                    return true;
                }
            }
            autoBuyPanel.mouseClicked(mouseX, mouseY, button);
            return true;
        }
        if (bindingSetting != null) {
            BindSetting bind = (BindSetting) bindingSetting;
            bind.setValue(KeyBind.mouse(button));
            bindingSetting = null;
            return true;
        }
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit hit = hits.get(i);
            if (!hit.contains(mouseX, mouseY)) continue;
            Runnable action = button == 1 && hit.right() != null ? hit.right() : hit.left();
            if (action != null) action.run();
            return true;
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        updateMouse(click.x(), click.y());
        draggingNumber = null;
        if (autoBuyPage) {
            autoBuyPanel.mouseReleased(mouseX, mouseY, click.button());
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double dx, double dy) {
        updateMouse(click.x(), click.y());
        if (autoBuyPage) {
            if (autoBuyPanel.mouseDragged(mouseX, mouseY)) return true;
        }
        if (draggingNumber != null) {
            updateMouse(click.x(), click.y());
            applyNumberDrag(mouseX);
            return true;
        }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontalAmount, double verticalAmount) {
        updateMouse(x, y);
        if (themesPage) return true;
        if (autoBuyPage) return autoBuyPanel.mouseScrolled(mouseX, mouseY, verticalAmount);
        if (mouseX >= DETAIL_X) settingsScroll = clamp(settingsScroll - (float)verticalAmount * 24f, 0f, maxSettingsScroll);
        else if (mouseX >= LIST_X) moduleScroll = clamp(moduleScroll - (float)verticalAmount * 27f, 0f, maxModuleScroll);
        return true;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        int key = input.key();
        if (autoBuyPage && autoBuyPanel.keyPressed(key, input.scancode(), input.modifiers())) return true;
        if (bindingSetting instanceof BindSetting bind) {
            bind.setValue((key == 256 || key == 259 || key == 261) ? KeyBind.NONE : KeyBind.keyboard(key));
            bindingSetting = null;
            return true;
        }
        if (textSetting != null) {
            if (key == 257 || key == 335) {
                textSetting.setValue(editingText);
                textSetting = null;
                return true;
            }
            if (key == 256) {
                textSetting.setValue(originalText);
                textSetting = null;
                return true;
            }
            if ((key == 259 || key == 261) && !editingText.isEmpty()) {
                editingText = editingText.substring(0, editingText.length() - 1);
                textSetting.setValue(editingText);
                return true;
            }
            return true;
        }
        if (searchFocused) {
            if (key == 256 || key == 257) searchFocused = false;
            else if ((key == 259 || key == 261) && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
                moduleScroll = 0f;
                selectFirstModule();
            }
            return true;
        }
        if (key == 256) {
            Minecraft.getInstance().setScreen(null);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        if (autoBuyPage && autoBuyPanel.charTyped((char)input.codepoint(), input.modifiers())) return true;
        String chars = input.codepointAsString();
        if (chars == null || chars.isEmpty()) return true;
        char ch = chars.charAt(0);
        if (Character.isISOControl(ch)) return true;
        if (textSetting != null) {
            if (editingText.length() < 128) {
                editingText += ch;
                textSetting.setValue(editingText);
            }
            return true;
        }
        if (searchFocused && search.length() < 32) {
            search += ch;
            moduleScroll = 0f;
            selectFirstModule();
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public void onClose() {
        if (textSetting != null) textSetting.setValue(editingText);
        autoBuyPanel.onGuiClosed();
        super.onClose();
    }
}
