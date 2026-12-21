package daamky.mv;

import daamky.gui.GuiStyle;
import daamky.gui.Modules;
import daamky.render.FontAtlas;
import daamky.render.Fonts;
import daamky.render.Gfx;
import daamky.render.Icons;
import daamky.render.MsdfText;
import daamky.render.SdfRect;
import daamky.render.Theme;
import daamky.render.Txt;
import daamky.ua.newmenu.mainmenu.AccountManager;
import daamky.ua.newmenu.mainmenu.ProxyManager;
import daamky.ua.newmenu.multibot.BotProxyConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2f;

/**
 * Daamky 1.3 main menu: space background, rotatable 3D character on the left, button column on
 * the right, account / proxy panels. Drawn with the project's own SDF + MSDF pipelines (Gfx),
 * the same ones the System ClickGUI uses, so it behaves the same on MobileGLues.
 */
public class MvMainMenuScreen extends Screen {
    private static final int TEXT = 0xFFF2F3F8, MUTED = 0xFF98A0B6, DIM = 0xFF5E667C, DANGER = 0xFFFF5C6C, OK = 0xFF5CE6A0;

    private enum Panel { NONE, ACCOUNTS, PROXY }

    private record Hit(float x, float y, float w, float h, Runnable act) {
        boolean contains(float px, float py) {
            return px >= x && px <= x + w && py >= y && py <= y + h;
        }
    }

    private final Minecraft mc = Minecraft.getInstance();
    private final CharacterView character = new CharacterView();
    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, float[]> hov = new HashMap<>();

    private GuiGraphics g;
    private Matrix3x2f m;
    private float u = 1f, W, H, mx, my, dt, time, intro;
    private long lastNs;
    private boolean reported;

    // stars
    private final float[] stX = new float[56], stY = new float[56], stS = new float[56], stP = new float[56];

    // panels
    private Panel panel = Panel.NONE, shown = Panel.ACCOUNTS;
    private float panelT;
    private String input = "";
    private boolean inputFocus;
    private boolean proxyHttp;
    private float accScroll, proxScroll, accMax, proxMax;
    private float[] listRegion; // x,y,w,h of the scrollable list, or null

    // pointer state
    private Hit pressed;
    private boolean listPress, moved;
    private float pressX, pressY;

    // toast
    private String toast;
    private int toastColor = TEXT;
    private long toastAt;

    public MvMainMenuScreen() {
        super(Component.literal("Daamky"));
        Random r = new Random(1337L);
        for (int i = 0; i < stX.length; i++) {
            stX[i] = r.nextFloat();
            stY[i] = r.nextFloat() * 0.8f;
            stS[i] = 0.6f + r.nextFloat() * 1.3f;
            stP[i] = r.nextFloat() * 6.28f;
        }
    }

    @Override
    protected void init() {
        SkinStore.refresh();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics gg, int mouseX, int mouseY, float delta) {
        // drawn in render()
    }

    // ------------------------------------------------------------------ helpers

    private static int a(int argb, float k) {
        int al = Math.round(((argb >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, k)));
        return (al << 24) | (argb & 0xFFFFFF);
    }

    private static int argb(int alpha, int rgb) {
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }

    private static int lerpC(int c1, int c2, float t) {
        int r = Math.round(((c1 >> 16) & 0xFF) * (1 - t) + ((c2 >> 16) & 0xFF) * t);
        int gg = Math.round(((c1 >> 8) & 0xFF) * (1 - t) + ((c2 >> 8) & 0xFF) * t);
        int b = Math.round((c1 & 0xFF) * (1 - t) + (c2 & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (gg << 8) | b;
    }

    private static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return 1f - (float) Math.pow(1f - t, 3);
    }

    private static int accent() {
        return Theme.custom ? (0xFF000000 | Theme.rgb()) : 0xFF4791FA;
    }

    private boolean in(float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private float hover(String id, boolean over) {
        float[] s = hov.computeIfAbsent(id, k -> new float[]{0f});
        s[0] += ((over ? 1f : 0f) - s[0]) * (1f - (float) Math.exp(-dt * 16f));
        return s[0];
    }

    private void hit(float x, float y, float w, float h, Runnable act) {
        hits.add(new Hit(x, y, w, h, act));
    }

    private float lineH(boolean bold, float size) {
        FontAtlas f = bold && Fonts.bold() != null ? Fonts.bold() : Fonts.regular();
        return (f != null ? f.lineHeight : 1.2f) * size;
    }

    private float tw(String s, float size, boolean bold) {
        return bold ? Txt.wBold(s, size) : Txt.wReg(s, size);
    }

    private void text(String s, float x, float y, float size, int color, boolean bold) {
        if (s == null || s.isEmpty() || (color >>> 24) == 0) return;
        if (bold) Txt.bold(m, s, x, y, size, color);
        else Txt.reg(m, s, x, y, size, color);
    }

    /** Text with its vertical centre at cy. */
    private void textMid(String s, float x, float cy, float size, int color, boolean bold) {
        text(s, x, cy - lineH(bold, size) / 2f, size, color, bold);
    }

    private void textCenter(String s, float cx, float cy, float size, int color, boolean bold) {
        textMid(s, cx - tw(s, size, bold) / 2f, cy, size, color, bold);
    }

    private void icon(int cp, float cx, float cy, float size, int color) {
        if ((color >>> 24) == 0) return;
        Txt.icon(m, cp, cx - size / 2f, cy - size / 2f, size, color);
    }

    private String fitTail(String s, float size, float maxW) {
        while (s.length() > 0 && tw(s, size, false) > maxW) s = s.substring(1);
        return s;
    }

    private String fitHead(String s, float size, float maxW) {
        if (tw(s, size, false) <= maxW) return s;
        while (s.length() > 1 && tw(s + "...", size, false) > maxW) s = s.substring(0, s.length() - 1);
        return s + "...";
    }

    private void glass(float x, float y, float w, float h, float r, float hv, float alpha) {
        SdfRect.fill(m, x, y, w, h, r, a(argb(0x30, 0x0C1020), alpha));
        SdfRect.gradient(m, x, y, w, h, r,
                a(0x1CFFFFFF, alpha), a(0x0EFFFFFF, alpha), a(0x06FFFFFF, alpha), a(0x12FFFFFF, alpha));
        if (hv > 0.01f) SdfRect.flow(m, x, y, w, h, r, 0.20f * hv * alpha);
        SdfRect.border(m, x, y, w, h, r, 1f, lerpAlpha(a(0x26FFFFFF, alpha), a(accent(), alpha * 0.9f), hv));
    }

    private static int lerpAlpha(int c1, int c2, float t) {
        int al = Math.round(((c1 >>> 24) & 0xFF) * (1 - t) + ((c2 >>> 24) & 0xFF) * t);
        return (al << 24) | (lerpC(c1, c2, t) & 0xFFFFFF);
    }

    private void toast(String s, int color) {
        toast = s;
        toastColor = color;
        toastAt = System.currentTimeMillis();
    }

    // ------------------------------------------------------------------ render

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float delta) {
        this.g = gg;
        Gfx.ctx = gg;
        Gfx.scissor = null;
        try {
            Modules.refreshFromTarget();
            MsdfText.msdfMode = Modules.useMsdf();
            MsdfText.baseWeight = Modules.weight();
        } catch (Throwable ignored) {
        }
        this.m = new Matrix3x2f(gg.pose());
        long ns = System.nanoTime();
        dt = lastNs == 0 ? 0.016f : Math.min(0.05f, (ns - lastNs) / 1.0e9f);
        lastNs = ns;
        time += dt;
        intro = Math.min(1f, intro + dt / 0.75f);
        W = this.width;
        H = this.height;
        u = Math.max(0.65f, Math.min(1.7f, Math.min(H / 300f, W / 520f)));
        mx = mouseX;
        my = mouseY;
        hits.clear();
        listRegion = null;

        panelT += ((panel != Panel.NONE ? 1f : 0f) - panelT) * (1f - (float) Math.exp(-dt * 14f));
        if (panel != Panel.NONE) shown = panel;

        try {
            drawBackground();
            drawCharacterBlock();
            drawUi();
            if (panelT > 0.02f) drawPanel();
            drawToast();
        } catch (Throwable t) {
            Gfx.scissor = null;
            if (!reported) {
                reported = true;
                t.printStackTrace();
            }
        }
        Gfx.scissor = null;
    }

    private void drawBackground() {
        SdfRect.gradient(m, 0, 0, W, H, 0f, 0xFF04050B, 0xFF04050B, 0xFF0C1226, 0xFF0C1226);
        int acc = accent();
        // stars
        for (int i = 0; i < stX.length; i++) {
            float tw = 0.55f + 0.45f * (float) Math.sin(time * (0.8f + stS[i] * 0.4f) + stP[i]);
            float s = stS[i] * Math.max(1f, u * 0.8f);
            SdfRect.fill(m, stX[i] * W, stY[i] * H, s, s, s / 2f, argb(Math.round(150 * tw), 0xDCE6FF));
        }
        // planet horizon
        float R = W * 0.78f;
        float top = H * 0.90f;
        SdfRect.glow(m, W * 0.5f - R, top, R * 2f, R * 2f, R, 26f * u, a(acc, 0.20f));
        SdfRect.fill(m, W * 0.5f - R, top, R * 2f, R * 2f, R, 0xFF080B17);
        SdfRect.border(m, W * 0.5f - R, top, R * 2f, R * 2f, R, 1.6f * u, a(acc, 0.55f));
        // soft vignette towards the button side
        SdfRect.gradient(m, W * 0.55f, 0, W * 0.45f, H, 0f, 0x00000000, 0x66000000, 0x66000000, 0x00000000);
    }

    private void drawCharacterBlock() {
        float colW = Math.min(280f * u, W * 0.44f);
        float margin = 30f * u;
        float colX0 = W - colW - margin;
        float cx = colX0 / 2f + 6f * u;
        float feetY = H * 0.77f;
        float ch = Math.min(H * 0.50f, 230f * u);
        float e = ease((intro - 0.15f) / 0.85f);
        int acc = accent();

        // halo and floor
        float hr = ch * 0.55f;
        SdfRect.glow(m, cx - hr, feetY - ch * 0.5f - hr, hr * 2f, hr * 2f, hr, 40f * u, a(acc, 0.16f * e));
        SdfRect.fill(m, cx - 44f * u, feetY - 4f * u, 88f * u, 9f * u, 4.5f * u, argb(Math.round(110 * e), 0x000000));
        SdfRect.border(m, cx - 44f * u, feetY - 4f * u, 88f * u, 9f * u, 4.5f * u, 1f, a(acc, 0.45f * e));

        SkinStore.Skin skin = SkinStore.current();
        character.render(g, cx, feetY, ch, skin, e);

        if (panel == Panel.NONE) {
            // skin picker
            float py = feetY + 20f * u;
            float bw = 24f * u, bh = 24f * u;
            String name = SkinStore.currentName();
            float nameW = Math.max(110f * u, tw(name, 10f * u, false) + 24f * u);
            float rowX = cx - (bw * 2 + nameW + 12f * u) / 2f;
            smallBtn("skin_prev", "<", rowX, py, bw, bh, e, () -> SkinStore.select(-1));
            float nx = rowX + bw + 6f * u;
            glass(nx, py, nameW, bh, 8f * u, 0f, e);
            textCenter(fitHead(name, 10f * u, nameW - 14f * u), nx + nameW / 2f, py + bh / 2f, 10f * u, a(TEXT, e), false);
            smallBtn("skin_next", ">", nx + nameW + 6f * u, py, bw, bh, e, () -> SkinStore.select(1));

            boolean slim = skin != null && skin.slim;
            String sl = "Тонкие руки: " + (slim ? "да" : "нет");
            float sw = tw(sl, 8.5f * u, false) + 22f * u;
            float sy = py + bh + 7f * u;
            smallBtn("skin_slim", sl, cx - sw / 2f, sy, sw, 22f * u, e, SkinStore::toggleSlim);
            textCenter("Крути модель мышью или пальцем. Свои скины: папка daamky/skins",
                    cx, sy + 22f * u + 11f * u, 7.2f * u, a(DIM, e), false);
        }
    }

    private void smallBtn(String id, String label, float x, float y, float w, float h, float alpha, Runnable act) {
        float hv = hover(id, panel == Panel.NONE && in(x, y, w, h));
        glass(x, y, w, h, 8f * u, hv, alpha);
        textCenter(label, x + w / 2f, y + h / 2f, Math.min(10f * u, h * 0.42f), a(lerpC(MUTED, TEXT, hv), alpha), false);
        if (panel == Panel.NONE) hit(x, y, w, h, act);
    }

    private void drawUi() {
        float e = ease(intro);
        float colW = Math.min(280f * u, W * 0.44f);
        float margin = 30f * u;
        float colX = W - colW - margin + (1f - e) * 46f * u;
        float bigH = 44f * u, gap = 8f * u, rowH = 54f * u;
        float total = bigH * 3 + gap * 2 + 14f * u + rowH;
        float y0 = Math.max(54f * u, H * 0.5f - total / 2f + 10f * u);
        boolean live = panel == Panel.NONE;

        // title
        float te = ease(intro * 1.4f);
        text("Daamky", margin, margin - 4f * u, 27f * u, a(TEXT, te), true);
        text("Minecraft 1.21.11", margin + 1f, margin + 26f * u, 8.5f * u, a(MUTED, te), false);

        // account badge (top right)
        String nick = activeNick();
        float bw = Math.max(110f * u, tw(nick, 10f * u, true) + 52f * u);
        float bx = W - margin - bw, by = margin - 6f * u, bh = 28f * u;
        float bhv = hover("badge", live && in(bx, by, bw, bh));
        glass(bx, by, bw, bh, 10f * u, bhv, te);
        SdfRect.flow(m, bx + 10f * u, by + bh / 2f - 4f * u, 8f * u, 8f * u, 4f * u, te);
        textMid(fitHead(nick, 10f * u, bw - 40f * u), bx + 26f * u, by + bh / 2f, 10f * u, a(TEXT, te), true);
        if (live) hit(bx, by, bw, bh, () -> openPanel(Panel.ACCOUNTS));

        bigButton("single", "Одиночная игра", "Миры и сохранения", colX, y0, colW, bigH, e, false,
                () -> mc.setScreen(new SelectWorldScreen(this)), live);
        bigButton("multi", "Сетевая игра", "Серверы", colX, y0 + bigH + gap, colW, bigH, e, false,
                () -> mc.setScreen(new JoinMultiplayerScreen(this)), live);
        bigButton("daamky", "Daamky", "Модули и настройки клиента", colX, y0 + (bigH + gap) * 2, colW, bigH, e, true,
                () -> mc.setScreen(GuiStyle.create()), live);

        float ry = y0 + (bigH + gap) * 3 + 6f * u;
        float sgap = 8f * u;
        float sw = (colW - sgap * 3) / 4f;
        iconButton("acc", "Аккаунты", Icons.PLAYER, colX, ry, sw, rowH, e, () -> openPanel(Panel.ACCOUNTS), live);
        iconButton("prox", "Прокси", Icons.CONFIGS, colX + (sw + sgap), ry, sw, rowH, e, () -> openPanel(Panel.PROXY), live);
        iconButton("opt", "Настройки", Icons.GEAR, colX + (sw + sgap) * 2, ry, sw, rowH, e,
                () -> mc.setScreen(new OptionsScreen(this, mc.options)), live);
        iconButton("quit", "Выход", Icons.POWER, colX + (sw + sgap) * 3, ry, sw, rowH, e, () -> mc.stop(), live);
    }

    private void bigButton(String id, String label, String sub, float x, float y, float w, float h, float alpha,
                           boolean accentBtn, Runnable act, boolean live) {
        float hv = hover(id, live && in(x, y, w, h));
        float r = 12f * u;
        glass(x, y, w, h, r, hv, alpha);
        if (accentBtn) SdfRect.flow(m, x, y, w, h, r, (0.10f + 0.12f * hv) * alpha);
        float bar = 3f * u;
        SdfRect.flow(m, x + 8f * u, y + h * 0.5f - (h * 0.28f) * (0.4f + 0.6f * hv), bar, h * 0.56f * (0.4f + 0.6f * hv), bar / 2f, alpha * (0.35f + 0.65f * hv));
        float tx = x + 22f * u + 3f * u * hv;
        textMid(label, tx, y + h * 0.40f, 13.5f * u, a(lerpC(0xFFD6DAE8, TEXT, hv), alpha), true);
        textMid(sub, tx, y + h * 0.72f, 8f * u, a(MUTED, alpha), false);
        icon(Icons.CHEVRON, x + w - 20f * u + 3f * u * hv, y + h / 2f, 13f * u, a(lerpC(DIM, TEXT, hv), alpha));
        if (live) hit(x, y, w, h, act);
    }

    private void iconButton(String id, String label, int ic, float x, float y, float w, float h, float alpha,
                            Runnable act, boolean live) {
        float hv = hover(id, live && in(x, y, w, h));
        glass(x, y, w, h, 12f * u, hv, alpha);
        icon(ic, x + w / 2f, y + h * 0.37f - 1.5f * u * hv, 18f * u, a(lerpC(MUTED, TEXT, hv), alpha));
        textCenter(label, x + w / 2f, y + h * 0.78f, 7.8f * u, a(lerpC(DIM, MUTED, hv), alpha), false);
        if (live) hit(x, y, w, h, act);
    }

    private String activeNick() {
        try {
            String n = AccountManager.getInstance().getActiveAccount();
            if (n != null && !n.isBlank()) return n;
        } catch (Throwable ignored) {
        }
        return mc.getUser() != null ? mc.getUser().getName() : "Player";
    }

    // ------------------------------------------------------------------ panels

    private void openPanel(Panel p) {
        panel = p;
        input = "";
        inputFocus = false;
        accScroll = 0f;
        proxScroll = 0f;
    }

    private void closePanel() {
        panel = Panel.NONE;
        inputFocus = false;
    }

    private void drawPanel() {
        float t = ease(panelT);
        float pw = Math.min(W - 24f, 400f * u);
        float ph = Math.min(H - 24f, 300f * u);
        float px = (W - pw) / 2f;
        float py = (H - ph) / 2f + (1f - t) * 16f * u;

        SdfRect.fill(m, 0, 0, W, H, 0f, argb(Math.round(150 * t), 0x02030A));
        if (panel != Panel.NONE) hit(0, 0, W, H, this::closePanel);

        SdfRect.fill(m, px, py, pw, ph, 14f * u, a(0xF2090C18, t));
        SdfRect.gradient(m, px, py, pw, ph, 14f * u, a(0x16FFFFFF, t), a(0x08FFFFFF, t), a(0x02FFFFFF, t), a(0x0AFFFFFF, t));
        SdfRect.border(m, px, py, pw, ph, 14f * u, 1f, a(0x30FFFFFF, t));
        SdfRect.flow(m, px + 14f * u, py, pw - 28f * u, 1.6f * u, 0.8f * u, t * 0.9f);
        if (panel != Panel.NONE) hit(px, py, pw, ph, () -> inputFocus = false);

        boolean acc = shown == Panel.ACCOUNTS;
        text(acc ? "Аккаунты" : "Прокси", px + 18f * u, py + 14f * u, 14f * u, a(TEXT, t), true);

        float cs = 24f * u;
        float cxb = px + pw - cs - 12f * u, cyb = py + 10f * u;
        float chv = hover("pclose", panel != Panel.NONE && in(cxb, cyb, cs, cs));
        glass(cxb, cyb, cs, cs, 8f * u, chv, t);
        icon(Icons.CLOSE, cxb + cs / 2f, cyb + cs / 2f, 11f * u, a(lerpC(MUTED, TEXT, chv), t));
        if (panel != Panel.NONE) hit(cxb, cyb, cs, cs, this::closePanel);

        if (acc) drawAccounts(px, py, pw, ph, t);
        else drawProxy(px, py, pw, ph, t);
    }

    private void field(String hint, float x, float y, float w, float h, float t) {
        boolean live = panel != Panel.NONE;
        float hv = hover("field", live && in(x, y, w, h));
        SdfRect.fill(m, x, y, w, h, 9f * u, a(0xFF0E1222, t));
        SdfRect.border(m, x, y, w, h, 9f * u, 1f, inputFocus ? a(accent(), t) : a(lerpAlpha(0x2AFFFFFF, 0x55FFFFFF, hv), t));
        float size = 10f * u;
        if (input.isEmpty() && !inputFocus) {
            textMid(hint, x + 11f * u, y + h / 2f, size, a(DIM, t), false);
        } else {
            String s = fitTail(input, size, w - 24f * u);
            textMid(s, x + 11f * u, y + h / 2f, size, a(TEXT, t), false);
            if (inputFocus && ((int) (time * 2f)) % 2 == 0) {
                float cx = x + 11f * u + tw(s, size, false) + 1f * u;
                SdfRect.fill(m, cx, y + h / 2f - 6f * u, 1.3f * u, 12f * u, 0.6f * u, a(TEXT, t));
            }
        }
        if (live) hit(x, y, w, h, () -> inputFocus = true);
    }

    private void textBtn(String id, String label, float x, float y, float w, float h, float t, boolean primary, Runnable act) {
        boolean live = panel != Panel.NONE;
        float hv = hover(id, live && in(x, y, w, h));
        glass(x, y, w, h, 9f * u, hv, t);
        if (primary) SdfRect.flow(m, x, y, w, h, 9f * u, (0.18f + 0.15f * hv) * t);
        textCenter(label, x + w / 2f, y + h / 2f, 9.2f * u, a(lerpC(0xFFD0D5E4, TEXT, hv), t), false);
        if (live) hit(x, y, w, h, act);
    }

    private void clipOn(float x, float y, float w, float h) {
        Gfx.scissor = new ScreenRectangle(Math.round(x), Math.round(y), Math.round(w), Math.round(h));
    }

    private void drawAccounts(float px, float py, float pw, float ph, float t) {
        AccountManager am = AccountManager.getInstance();
        float pad = 18f * u;
        float x = px + pad, w = pw - pad * 2f;
        String active = activeNick();
        text("Сейчас: " + active, x, py + 38f * u, 9f * u, a(MUTED, t), false);

        float fy = py + 56f * u, fh = 28f * u;
        field("Ник (3-16 символов: буквы, цифры, _)", x, fy, w, fh, t);
        float by = fy + fh + 8f * u, bh = 26f * u;
        float bw = (w - 8f * u) / 2f;
        textBtn("acc_add", "Добавить и войти", x, by, bw, bh, t, true, this::submitAccount);
        textBtn("acc_rnd", "Случайный ник", x + bw + 8f * u, by, bw, bh, t, false, () -> {
            input = am.generateRandomNickname();
            inputFocus = true;
        });

        float ly = by + bh + 10f * u;
        float lh = py + ph - 26f * u - ly;
        text("Нажми на ник, чтобы войти. Кружок слева - избранное.", x, py + ph - 20f * u, 7.4f * u, a(DIM, t), false);
        if (lh < 30f * u) return;

        List<AccountManager.AccountEntry> list = new ArrayList<>(am.getAccountEntries());
        list.sort((p, q) -> Boolean.compare(q.isFavorite(), p.isFavorite()));
        float rowH = 30f * u, rgap = 5f * u;
        accMax = Math.max(0f, list.size() * (rowH + rgap) - rgap - lh);
        accScroll = Math.max(0f, Math.min(accMax, accScroll));
        listRegion = new float[]{x, ly, w, lh};
        clipOn(x - 2f, ly, w + 4f, lh);
        if (list.isEmpty()) {
            textCenter("Пока нет аккаунтов", x + w / 2f, ly + 24f * u, 9f * u, a(DIM, t), false);
        }
        for (int i = 0; i < list.size(); i++) {
            AccountManager.AccountEntry en = list.get(i);
            String nk = en.getNickname();
            float ry = ly + i * (rowH + rgap) - accScroll;
            if (ry + rowH < ly || ry > ly + lh) continue;
            boolean isActive = nk.equalsIgnoreCase(active);
            float cy = Math.max(ly, ry), ch = Math.min(ry + rowH, ly + lh) - cy;
            boolean live = panel != Panel.NONE;
            float hv = hover("a_" + nk, live && in(x, cy, w, ch));
            glass(x, ry, w, rowH, 9f * u, Math.max(hv * 0.8f, isActive ? 0.6f : 0f), t);
            float dot = 10f * u;
            float dx = x + 10f * u, dy = ry + rowH / 2f - dot / 2f;
            if (en.isFavorite()) SdfRect.flow(m, dx, dy, dot, dot, dot / 2f, t);
            else SdfRect.border(m, dx, dy, dot, dot, dot / 2f, 1.2f, a(0x66FFFFFF, t));
            textMid(fitHead(nk, 10.5f * u, w - 110f * u), x + 30f * u, ry + rowH / 2f, 10.5f * u, a(TEXT, t), isActive);
            float xs = 20f * u;
            float xx = x + w - xs - 6f * u;
            float xhv = hover("ad_" + nk, live && in(xx, ry + 5f * u, xs, xs) && ry + 5f * u >= ly);
            icon(Icons.CLOSE, xx + xs / 2f, ry + rowH / 2f, 9f * u, a(lerpC(DIM, DANGER, xhv), t));
            if (isActive) textMid("активен", xx - tw("активен", 8f * u, false) - 8f * u, ry + rowH / 2f, 8f * u, a(OK, t), false);
            if (live) {
                final String fnk = nk;
                hit(x, cy, w, ch, () -> {
                    if (am.switchAccount(fnk)) toast("Аккаунт: " + fnk, OK);
                    else toast("Не удалось войти как " + fnk, DANGER);
                });
                hit(dx - 4f * u, Math.max(ly, dy - 6f * u), dot + 8f * u, dot + 12f * u, () -> am.toggleFavorite(fnk));
                hit(xx, Math.max(ly, ry + 5f * u), xs, xs, () -> {
                    am.removeAccount(fnk);
                    toast("Удалён: " + fnk, MUTED);
                });
            }
        }
        Gfx.scissor = null;
    }

    private void submitAccount() {
        String nick = input.trim();
        if (!nick.matches("[A-Za-z0-9_]{3,16}")) {
            toast("Ник: 3-16 символов, буквы, цифры и _", DANGER);
            return;
        }
        AccountManager am = AccountManager.getInstance();
        am.addAccount(nick);
        if (am.switchAccount(nick)) {
            toast("Аккаунт: " + nick, OK);
            input = "";
        } else {
            toast("Не удалось войти как " + nick, DANGER);
        }
    }

    private void drawProxy(float px, float py, float pw, float ph, float t) {
        ProxyManager pm = ProxyManager.getInstance();
        float pad = 18f * u;
        float x = px + pad, w = pw - pad * 2f;

        // enable switch
        boolean on = pm.isProxyEnabled();
        ProxyManager.ProxyItem act = pm.getActiveProxy();
        String cur = act == null ? "прокси не выбран" : (act.getLabel() != null && !act.getLabel().isBlank() ? act.getLabel() : act.getDisplayAddress());
        text("Активный: " + fitHead(cur, 9f * u, w - 90f * u), x, py + 38f * u, 9f * u, a(MUTED, t), false);
        float sw = 34f * u, sh = 18f * u;
        float sx = x + w - sw, sy = py + 34f * u;
        float shv = hover("pswitch", panel != Panel.NONE && in(sx, sy, sw, sh));
        SdfRect.fill(m, sx, sy, sw, sh, sh / 2f, on ? a(accent(), t * 0.9f) : a(0xFF232838, t));
        SdfRect.border(m, sx, sy, sw, sh, sh / 2f, 1f, a(lerpAlpha(0x30FFFFFF, 0x66FFFFFF, shv), t));
        float kx = sx + 2f * u + (on ? sw - sh : 0f);
        SdfRect.fill(m, kx, sy + 2f * u, sh - 4f * u, sh - 4f * u, (sh - 4f * u) / 2f, a(0xFFF2F3F8, t));
        if (panel != Panel.NONE) hit(sx, sy, sw, sh, () -> pm.setProxyEnabled(!pm.isProxyEnabled()));

        float fy = py + 58f * u, fh = 28f * u;
        float typeW = 62f * u;
        field("host:port:user:pass  или  socks5://...", x, fy, w - typeW - 8f * u, fh, t);
        textBtn("p_type", proxyHttp ? "HTTP" : "SOCKS5", x + w - typeW, fy, typeW, fh, t, false, () -> proxyHttp = !proxyHttp);
        float by = fy + fh + 8f * u, bh = 26f * u;
        float bw = (w - 8f * u) / 2f;
        textBtn("p_add", "Добавить", x, by, bw, bh, t, true, this::submitProxy);
        textBtn("p_chk", "Проверить все", x + bw + 8f * u, by, bw, bh, t, false, () -> {
            for (ProxyManager.ProxyItem p : new ArrayList<>(pm.getSavedProxies())) p.testAsync(r -> { });
            toast("Проверка запущена", MUTED);
        });

        float ly = by + bh + 10f * u;
        float lh = py + ph - 26f * u - ly;
        text("Нажми на прокси, чтобы выбрать его активным.", x, py + ph - 20f * u, 7.4f * u, a(DIM, t), false);
        if (lh < 30f * u) return;

        List<ProxyManager.ProxyItem> list = new ArrayList<>(pm.getSavedProxies());
        float rowH = 32f * u, rgap = 5f * u;
        proxMax = Math.max(0f, list.size() * (rowH + rgap) - rgap - lh);
        proxScroll = Math.max(0f, Math.min(proxMax, proxScroll));
        listRegion = new float[]{x, ly, w, lh};
        clipOn(x - 2f, ly, w + 4f, lh);
        if (list.isEmpty()) textCenter("Список пуст", x + w / 2f, ly + 24f * u, 9f * u, a(DIM, t), false);
        for (int i = 0; i < list.size(); i++) {
            ProxyManager.ProxyItem p = list.get(i);
            float ry = ly + i * (rowH + rgap) - proxScroll;
            if (ry + rowH < ly || ry > ly + lh) continue;
            boolean isAct = act != null && p.getId().equals(act.getId());
            float cy = Math.max(ly, ry), ch = Math.min(ry + rowH, ly + lh) - cy;
            boolean live = panel != Panel.NONE;
            float hv = hover("p_" + p.getId(), live && in(x, cy, w, ch));
            glass(x, ry, w, rowH, 9f * u, Math.max(hv * 0.8f, isAct ? 0.6f : 0f), t);
            String title = p.getLabel() != null && !p.getLabel().isBlank() ? p.getLabel() : p.getDisplayAddress();
            textMid(fitHead(title, 9.8f * u, w - 130f * u), x + 12f * u, ry + rowH * 0.36f, 9.8f * u, a(TEXT, t), isAct);
            String info = p.getType().name() + "  " + p.getDisplayAddress();
            textMid(fitHead(info, 7.6f * u, w - 130f * u), x + 12f * u, ry + rowH * 0.72f, 7.6f * u, a(DIM, t), false);
            float xs = 20f * u, xx = x + w - xs - 6f * u;
            float xhv = hover("pd_" + p.getId(), live && in(xx, ry + 6f * u, xs, xs) && ry + 6f * u >= ly);
            icon(Icons.CLOSE, xx + xs / 2f, ry + rowH / 2f, 9f * u, a(lerpC(DIM, DANGER, xhv), t));
            String st = p.isTesting() ? "..." : (p.getPingMs() > 0 ? p.getPingMs() + " мс" : "");
            if (!st.isEmpty()) {
                int col = p.getPingMs() > 0 ? (p.getPingMs() < 300 ? OK : MUTED) : MUTED;
                textMid(st, xx - tw(st, 8f * u, false) - 8f * u, ry + rowH / 2f, 8f * u, a(col, t), false);
            }
            if (live) {
                final ProxyManager.ProxyItem fp = p;
                hit(x, cy, w, ch, () -> {
                    pm.setActiveProxy(fp);
                    toast("Прокси выбран", OK);
                });
                hit(xx, Math.max(ly, ry + 6f * u), xs, xs, () -> {
                    pm.removeProxy(fp);
                    toast("Прокси удалён", MUTED);
                });
            }
        }
        Gfx.scissor = null;
    }

    private void submitProxy() {
        BotProxyConfig.Type type = proxyHttp ? BotProxyConfig.Type.HTTP : BotProxyConfig.Type.SOCKS5;
        ProxyManager.ProxyItem p = ProxyManager.getInstance().parseCombined(input, type);
        if (p == null) {
            toast("Неверный формат прокси", DANGER);
            return;
        }
        ProxyManager.getInstance().addProxy(p);
        input = "";
        toast("Прокси добавлен", OK);
    }

    private void drawToast() {
        if (toast == null) return;
        long age = System.currentTimeMillis() - toastAt;
        if (age > 2600) {
            toast = null;
            return;
        }
        float k = Math.min(1f, age / 180f) * Math.min(1f, (2600 - age) / 300f);
        float size = 9.5f * u;
        float w = tw(toast, size, false) + 30f * u, h = 26f * u;
        float x = (W - w) / 2f, y = H - 40f * u - 10f * u * (1f - ease(Math.min(1f, age / 180f)));
        glass(x, y, w, h, 10f * u, 0f, k);
        SdfRect.fill(m, x + 10f * u, y + h / 2f - 3f * u, 6f * u, 6f * u, 3f * u, a(toastColor, k));
        textMid(toast, x + 22f * u, y + h / 2f, size, a(TEXT, k), false);
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (click.button() != 0) return true;
        mx = (float) click.x();
        my = (float) click.y();
        pressX = mx;
        pressY = my;
        moved = false;
        pressed = null;
        listPress = listRegion != null && mx >= listRegion[0] && mx <= listRegion[0] + listRegion[2]
                && my >= listRegion[1] && my <= listRegion[1] + listRegion[3];
        for (int i = hits.size() - 1; i >= 0; i--) {
            if (hits.get(i).contains(mx, my)) {
                pressed = hits.get(i);
                break;
            }
        }
        if (panel == Panel.NONE && character.contains(mx, my) && (pressed == null)) character.beginDrag();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
        mx = (float) click.x();
        my = (float) click.y();
        if (character.isDragging()) {
            character.drag((float) offsetX);
            return true;
        }
        if (listPress) {
            if (!moved && Math.abs(my - pressY) > 6f) moved = true;
            if (moved) {
                pressed = null;
                scrollBy(-(float) offsetY);
            }
            return true;
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        mx = (float) click.x();
        my = (float) click.y();
        if (character.isDragging()) {
            character.endDrag();
        } else if (pressed != null && pressed.contains(mx, my)) {
            Hit h = pressed;
            pressed = null;
            h.act().run();
        }
        pressed = null;
        listPress = false;
        return true;
    }

    private void scrollBy(float d) {
        if (shown == Panel.ACCOUNTS) accScroll = Math.max(0f, Math.min(accMax, accScroll + d));
        else proxScroll = Math.max(0f, Math.min(proxMax, proxScroll + d));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (panel != Panel.NONE) {
            scrollBy(-(float) verticalAmount * 28f);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        int key = input.key();
        if (key == 256) { // ESC
            if (panel != Panel.NONE) closePanel();
            return true;
        }
        if (panel == Panel.NONE) return super.keyPressed(input);
        if (inputFocus) {
            if (key == 259) { // backspace
                if (!this.input.isEmpty()) this.input = this.input.substring(0, this.input.length() - 1);
                return true;
            }
            if (key == 261) { // delete
                this.input = "";
                return true;
            }
            if (key == 257 || key == 335) { // enter
                if (panel == Panel.ACCOUNTS) submitAccount();
                else submitProxy();
                return true;
            }
            if (key == 86 && (input.modifiers() & 2) != 0) { // ctrl+V
                if (mc.keyboardHandler != null) {
                    String clip = mc.keyboardHandler.getClipboard();
                    if (clip != null && !clip.isBlank()) {
                        String c = clip.trim().replace("\n", "").replace("\r", "");
                        this.input = (this.input + c);
                        if (this.input.length() > 160) this.input = this.input.substring(0, 160);
                    }
                }
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        if (panel == Panel.NONE || !inputFocus) return super.charTyped(input);
        char ch = (char) input.codepoint();
        if (Character.isISOControl(ch)) return true;
        int limit = panel == Panel.ACCOUNTS ? 24 : 160;
        if (this.input.length() < limit) this.input += ch;
        return true;
    }
}
