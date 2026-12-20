package daamky.gui;

import daamky.gui.Modules.BindValue;
import daamky.gui.Modules.Bool;
import daamky.ua.newyear.ui.CosmeticsScreen;
import daamky.gui.Modules.Button;
import daamky.gui.Modules.ColorValue;
import daamky.gui.Modules.Group;
import daamky.gui.Modules.Mod;
import daamky.gui.Modules.Mode;
import daamky.gui.Modules.Multi;
import daamky.gui.Modules.Section;
import daamky.gui.Modules.Setting;
import daamky.gui.Modules.Slider;
import daamky.gui.Modules.TextValue;
import daamky.render.FontAtlas;
import daamky.render.Fonts;
import daamky.render.Gfx;
import daamky.render.Icons;
import daamky.render.MsdfText;
import daamky.render.SdfRect;
import daamky.render.Txt;
import daamky.ua.api.settings.bind.KeyBind;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

/**
 * Daamky "System" style ClickGUI (v2): fully animated.
 * <p>
 * It is NOT drawn from Screen#extractRenderState. Like the old menu, it is drawn from the
 * ScreenRenderEvent that MenuModule receives (see {@link #renderTop(Ctx)}),
 * because that is the phase where the project's own shaders/fonts are allowed to draw.
 * <p>
 * Animations: window open/close (fade + scale + slide), staggered sidebar and panels,
 * sliding selection pill, title cross-fade, panel glide when the layout changes,
 * smooth collapse of panels, dropdowns, groups and colour pickers, toggle ripple,
 * checkbox pop, smooth sliders, hover fades everywhere, scrollbar fade, caret blink.
 */
public class SystemGuiScreen extends Screen {
   private final Minecraft mc = Minecraft.getInstance();
   private GuiGraphics frameGraphics;

   // ---- layout (logical units, same unit system as NLMenuScreen) ----
   private static final float W = 560.0F;
   private static final float H = 316.0F;
   private static final float SB = 0.0F;
   private static final float PAD = 6.0F;
   private static final float TOP = 46.0F;
   private static final float GAP = 6.0F;
   private static final float HEAD = 22.0F;
   private static final float NAME_H = 10.0F;
   private static final float DESC_LH = 6.6F;

   // ---- palette: black / graphite, calm light accent ----
   private static final Col C_WIN = new Col(9, 9, 10, 255);
   private static final Col C_SIDE = new Col(7, 7, 8, 255);
   private static final Col C_PANEL = new Col(14, 14, 15, 255);
   private static final Col C_FIELD = new Col(20, 20, 22, 255);
   private static final Col C_HOVER = new Col(26, 26, 29, 255);
   private static final Col C_BORDER = new Col(33, 33, 37, 255);
   private static final Col C_TEXT = new Col(238, 238, 241, 255);
   private static final Col C_MUTED = new Col(142, 142, 150, 255);
   private static final Col C_DIM = new Col(92, 92, 99, 255);
   private static final Col C_ACCENT = new Col(236, 236, 240, 255);
   private static final Col C_OFF = new Col(40, 40, 45, 255);
   private static final Col C_KNOB_ON = new Col(12, 12, 13, 255);

   /** Modules.Mod#category ids: 0 Combat, 1 Movement, 2 Render, 3 Player, 4 Misc, 6 Themes (Display), 7 AutoBuy. */
   private static final int[] CATEGORIES = {0, 1, 2, 3, 4, 7, 6};
   private static final String[] CAT_NAMES = {"Combat", "Movement", "Render", "Player", "Misc", "AutoBuy", "Themes"};

   private record K(Object o, String t) {
   }

   private static final class Hit {
      final float x;
      final float y;
      final float w;
      final float h;
      final boolean content;
      final Runnable left;
      final Runnable right;
      final Runnable middle;

      Hit(float x, float y, float w, float h, boolean content, Runnable left, Runnable right, Runnable middle) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         this.content = content;
         this.left = left;
         this.right = right;
         this.middle = middle;
      }

      boolean contains(float px, float py) {
         return px >= this.x && px <= this.x + this.w && py >= this.y && py <= this.y + this.h;
      }
   }

   private interface DragFn {
      void apply(float ratio);
   }

   // ---- animation state ----
   private final Map<Object, float[]> states = new HashMap<>();
   private final Map<Object, float[]> pos = new HashMap<>();
   private final Map<Object, long[]> appear = new HashMap<>();
   private final Map<Mod, Boolean> lastState = new HashMap<>();
   private final Map<Mod, Long> toggledAt = new HashMap<>();
   private final Map<Object, Boolean> collapsed = new HashMap<>();
   private final Set<Setting> opened = new HashSet<>();
   private final Map<String, List<String>> wrapCache = new HashMap<>();
   private final Map<Object, Float> heightCache = new HashMap<>();
   private final Map<Mod, List<Setting>> settingsCache = new HashMap<>();
   private final List<Hit> hits = new ArrayList<>();

   private int category = -1;
   private String search = "";
   private boolean searchFocus;
   private float scroll;
   private float scrollTarget;
   private float maxScroll;
   private long scrollAt;
   private Mod bindModule;
   private BindValue bindSetting;
   private TextValue editText;
   private DragFn drag;
   private float dragX;
   private float dragW;
   private long lastSliderSound;
   private boolean mouseDown;
   private char pendingChar;
   private long pendingAt;

   private boolean closing;
   private boolean finished;
   private boolean reported;
   private float openV;
   private int epoch;
   private int page;

   // time
   private long openedAt = System.currentTimeMillis();
   private long lastNs;
   private long now = System.currentTimeMillis();
   private long animUntil;
   private float dt = 0.016F;
   private int frame;
   private int scissorDepth;

   // transform of the last rendered frame
   private float ox;
   private float oy;
   private float scale = 1.0F;
   private float alpha = 1.0F;
   private float localAlpha = 1.0F;
   private float rowOn = 1.0F;
   private boolean hitsOn = true;
   private float mx;
   private float my;

   public SystemGuiScreen() {
      super(Component.empty());
   }

   // =====================================================================
   //  tiny animation toolkit
   // =====================================================================

   private float smooth(Object key, float target, float speed) {
      float[] s = this.states.get(key);
      if (s == null) {
         s = new float[]{target, this.frame};
         this.states.put(key, s);
         return target;
      }

      if ((int)s[1] != this.frame) {
         s[0] += (target - s[0]) * (1.0F - (float)Math.exp(-this.dt * speed));
         if (Math.abs(target - s[0]) < 0.002F) {
            s[0] = target;
         }

         s[1] = this.frame;
      }

      return s[0];
   }

   private float anim(Object key, boolean on, float speed) {
      return Mth.clamp(this.smooth(key, on ? 1.0F : 0.0F, speed), 0.0F, 1.0F);
   }

   private static float ease(float t) {
      float c = Mth.clamp(t, 0.0F, 1.0F);
      float i = 1.0F - c;
      return 1.0F - i * i * i;
   }

   /** 0..1 progress of an entrance that starts delayMs after the window opened. */
   private float stage(long delayMs, long durMs) {
      return ease((this.now - this.openedAt - delayMs) / (float)durMs);
   }

   private Col k(Col c) {
      float a = this.alpha * this.localAlpha;
      return a >= 0.999F ? c : c.a(a);
   }

   private Col txtCol() {
      return C_MUTED.mix(C_TEXT, this.rowOn);
   }

   // =====================================================================
   //  sounds (the same events the old menu used)
   // =====================================================================

   private void sfx(int id) {
   }

   // =====================================================================
   //  drawing helpers
   // =====================================================================

   private void rr(Ctx c, float x, float y, float w, float h, float r, Col col) {
      c.drawRoundedRect(x, y, w, h, r, this.k(col));
   }

   private void bd(Ctx c, float x, float y, float w, float h, float r, Col col) {
      c.drawRoundedBorder(x, y, w, h, 0.5F, r, this.k(GuiStyle.glass() ? glassEdge(col) : col));
   }

   /** Glass mode: lighter, see-through edges instead of the flat graphite ones. */
   private static Col glassEdge(Col col) {
      return new Col(Math.min(255, col.r * 2 + 70), Math.min(255, col.g * 2 + 70), Math.min(255, col.b * 2 + 74), Math.round(col.al * 0.50F));
   }

   /** Glass mode: makes a surface colour see-through so the blurred backdrop shows. */
   private Col gl(Col col, float k) {
      return GuiStyle.glass() ? glassTint(col).a(k) : col;
   }

   /** Glass mode: the near-black neutral surfaces become a deep cool navy, so they read as tinted glass and not as grey murk. */
   private static Col glassTint(Col col) {
      return new Col(
         Math.round(col.r * 0.6F),
         Math.min(255, Math.round(col.g * 0.8F + 3.0F)),
         Math.min(255, Math.round(col.b * 1.5F + 14.0F)),
         col.al
      );
   }

   /** Glass mode: the muted grey texts and icons were made for a black window, so lift them to stay readable on glass. */
   private static Col glassInk(Col col) {
      int lo = Math.min(col.r, Math.min(col.g, col.b));
      int hi = Math.max(col.r, Math.max(col.g, col.b));
      if (hi - lo > 14 || hi < 70 || hi > 232) {
         return col;
      }

      float t = 0.62F;
      return new Col(
         Math.round(col.r + (255 - col.r) * t),
         Math.round(col.g + (255 - col.g) * t),
         Math.round(col.b + (255 - col.b) * t),
         col.al
      );
   }

   /** Glass mode: blurred scene + glass sheen behind the whole window (screen coordinates). */
   private void glassBackdrop(float open) {
      GuiGraphics g = this.frameGraphics;
      float o = Mth.clamp(open, 0.0F, 1.0F);
      if (g == null || o <= 0.01F) {
         return;
      }

      float x = this.ox;
      float y = this.oy;
      float w = W * this.scale;
      float h = H * this.scale;
      float r = 12.0F * this.scale;
      SysGlass.window(g, x, y, w, h, r, o);
   }

   private void txt(Ctx c, Fnt f, String s, float x, float y, Col col) {
      if (s != null && !s.isEmpty()) {
         c.drawText(f, s, x, y, this.k(col));
      }
   }

   private static Fnt fTitle() {
      return Fnt.of("newsemibold", 6.6F);
   }

   private static Fnt fHead() {
      return Fnt.of("newsemibold", 5.8F);
   }

   private static Fnt fName() {
      return Fnt.of("newmedium", 5.4F);
   }

   private static Fnt fDesc() {
      return Fnt.of("newregular", 4.5F);
   }

   private boolean over(float x, float y, float w, float h) {
      return this.mx >= x && this.mx <= x + w && this.my >= y && this.my <= y + h;
   }

   private void clip(Ctx c, float x, float y, float w, float h) {
      c.draw();
      c.enableScissor(x, y, x + Math.max(0.0F, w), y + Math.max(0.0F, h));
      this.scissorDepth++;
   }

   private void unclip(Ctx c) {
      c.draw();
      c.disableScissor();
      this.scissorDepth--;
   }

   private void hit(Ctx c, boolean content, float x, float y, float w, float h, Runnable left, Runnable right) {
      this.hit3(c, content, x, y, w, h, left, right, null);
   }

   private void hit3(Ctx c, boolean content, float x, float y, float w, float h, Runnable left, Runnable right, Runnable middle) {
      if (c != null && this.hitsOn) {
         this.hits.add(new Hit(x, y, w, h, content, left, right, middle));
      }
   }

   private List<String> wrap(Fnt f, String text, float maxW, int maxLines) {
      if (text == null || text.isEmpty()) {
         return List.of();
      }

      String key = text + "|" + (int)maxW + "|" + maxLines;
      List<String> cached = this.wrapCache.get(key);
      if (cached != null) {
         return cached;
      }

      List<String> out = new ArrayList<>();
      String[] words = text.split(" ");
      StringBuilder line = new StringBuilder();
      for (String word : words) {
         String test = line.length() == 0 ? word : line + " " + word;
         if (f.width(test) <= maxW || line.length() == 0) {
            line = new StringBuilder(test);
         } else {
            out.add(line.toString());
            line = new StringBuilder(word);
         }
      }

      if (line.length() > 0) {
         out.add(line.toString());
      }

      if (out.size() > maxLines) {
         List<String> cut = new ArrayList<>(out.subList(0, maxLines));
         StringBuilder tail = new StringBuilder(cut.get(maxLines - 1));
         for (int i = maxLines; i < out.size(); i++) {
            tail.append(' ').append(out.get(i));
         }

         cut.set(maxLines - 1, f.clip(tail.toString(), maxW));
         out = cut;
      }

      for (int i = 0; i < out.size(); i++) {
         if (f.width(out.get(i)) > maxW) {
            out.set(i, f.clip(out.get(i), maxW));
         }
      }

      this.wrapCache.put(key, out);
      return out;
   }

   /** Called after any change that can alter heights; heights are re-measured every frame while animating. */
   private void invalidate() {
      this.heightCache.clear();
      this.animUntil = System.currentTimeMillis() + 650L;
   }

   private static String keyLabel(int code) {
      return code <= 0 ? "None" : KeyBind.keyboard(code).getDisplayName();
   }

   // =====================================================================
   //  data
   // =====================================================================

   private List<Mod> visibleModules() {
      String q = this.search.trim().toLowerCase(Locale.ROOT);
      List<Mod> out = new ArrayList<>();
      for (Mod m : Modules.ALL) {
         if (m == null) {
            continue;
         }

         if (this.category < 0 ? m.category == 6 : m.category != this.category) {
            continue;
         }

         if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q)) {
            continue;
         }

         out.add(m);
      }

      out.sort(Comparator.comparing(m -> m.name.toLowerCase(Locale.ROOT)));
      return out;
   }

   private static List<Setting> visibleSettings(List<Setting> all) {
      List<Setting> out = new ArrayList<>();
      for (Setting s : all) {
         if (s != null && s.isVisible() && !(s instanceof BindValue b && "Module Bind".equals(b.name))) {
            out.add(s);
         }
      }

      return out;
   }

   // =====================================================================
   //  lifecycle (driven by MenuModule)
   // =====================================================================

   /** Starts the closing animation. The module keeps running until {@link #isFinish()} turns true. */
   public void requestClose() {
      if (!this.closing) {
         this.closing = true;
         this.searchFocus = false;
         this.editText = null;
         this.bindModule = null;
         this.bindSetting = null;
         this.drag = null;
         this.sfx(2);
      }
   }

   /** True while a text field, the search box or a key capture is active (the menu key must not toggle the menu then). */
   public boolean isCapturingInput() {
      return this.searchFocus || this.editText != null || this.bindModule != null || this.bindSetting != null;
   }

   public boolean isFinish() {
      return this.closing && this.openV <= 0.02F;
   }

   @Override
   public void onClose() {
      this.requestClose();
   }

   // =====================================================================
   //  render
   // =====================================================================

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   /**
    * Glass mode: no vanilla blurred/dimmed world behind the window. The world stays sharp and the
    * window itself frosts and refracts it, which is what makes the glass look like glass.
    */
   @Override
   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
      if (GuiStyle.glass() && this.minecraft != null && this.minecraft.level != null) {
         int dim = Math.round(34.0F * Mth.clamp(this.alpha, 0.0F, 1.0F));
         if (dim > 0) {
            g.fill(0, 0, this.width, this.height, dim << 24);
         }

         return;
      }

      super.renderBackground(g, mouseX, mouseY, delta);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isFinish()) {
         super.onClose();
      } else if (!this.closing && !GuiStyle.darklayer() && this.minecraft != null) {
         // Appearance -> Style was switched to Legacy
         this.minecraft.setScreen(GuiStyle.create());
      }
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
      Modules.refreshFromTarget();
      Gfx.ctx = g;
      this.frameGraphics = g;
      MsdfText.msdfMode = Modules.useMsdf();
      MsdfText.baseWeight = Modules.weight();
      this.renderTop(new Ctx(g, mouseX, mouseY));
   }

   private void renderTop(Ctx c) {
      try {
         this.renderFrame(c);
      } catch (Throwable t) {
         while (this.scissorDepth > 0) {
            c.disableScissor();
            this.scissorDepth--;
         }

         if (!this.reported) {
            this.reported = true;
            t.printStackTrace();
         }
      }
   }

   private void renderFrame(Ctx c) {
      long ns = System.nanoTime();
      this.dt = this.lastNs == 0L ? 0.016F : Math.min(0.05F, (ns - this.lastNs) / 1.0E9F);
      this.lastNs = ns;
      this.now = System.currentTimeMillis();
      this.frame++;

      float gw = mc.getWindow().getGuiScaledWidth();
      float gh = mc.getWindow().getGuiScaledHeight();
      float fit = Math.min(1.0F, Math.min(gw * 0.94F / W, gh * 0.92F / H));

      // window open / close animation
      this.openV += ((this.closing ? 0.0F : 1.0F) - this.openV) * (1.0F - (float)Math.exp(-this.dt * (this.closing ? 16.0F : 13.0F)));
      if (!this.closing && this.openV > 0.995F) {
         this.openV = 1.0F;
      }

      float o = Mth.clamp(this.openV, 0.0F, 1.0F);
      this.alpha = o;
      this.localAlpha = 1.0F;
      this.scale = fit * (0.93F + 0.07F * o);
      this.ox = (gw - W * this.scale) / 2.0F;
      this.oy = (gh - H * this.scale) / 2.0F + (1.0F - o) * 14.0F * fit;
      this.mx = (c.mouseX - this.ox) / this.scale;
      this.my = (c.mouseY - this.oy) / this.scale;

      if (this.frame % 40 == 0) {
         this.settingsCache.clear();
         if (this.now >= this.animUntil) {
            this.heightCache.clear();
         }
      }

      float f = 1.0F - (float)Math.exp(-this.dt * 14.0F);
      this.scroll += (this.scrollTarget - this.scroll) * f;
      if (Math.abs(this.scrollTarget - this.scroll) < 0.04F) {
         this.scroll = this.scrollTarget;
      }

      if (this.pendingChar != 0 && this.now - this.pendingAt > 70L) {
         // a key was pressed but no character event followed: type it ourselves
         char pc = this.pendingChar;
         this.pendingChar = 0;
         this.typeChar(pc);
      }

      this.hits.clear();
      this.hitsOn = !this.closing;
      c.pushMatrix();
      try {
         c.pose().translate(this.ox, this.oy);
         c.pose().scale(this.scale, this.scale);

         // window: graphite body, darker header strip
         if (GuiStyle.glass()) {
            this.glassBackdrop(o);
         }

         this.rr(c, 0.0F, 0.0F, W, H, 12.0F, this.gl(C_WIN, 0.30F));
         this.rr(c, 0.0F, TOP, W, 0.5F, 0.0F, C_BORDER);
         this.bd(c, 0.0F, 0.0F, W, H, 12.0F, C_BORDER);

         this.drawHeader(c);
         this.drawContent(c);
         c.draw();
      } finally {
         c.popMatrix();
      }
   }

   // ---------------------------------------------------------------------
   //  header: logo, sliding tab pill, search, close
   // ---------------------------------------------------------------------

   private static final String[] PAGE_LABELS = {"Cosmetics"};

   private void openCosmetics() {
      this.sfx(10);
      if (this.minecraft != null) {
         this.minecraft.setScreen(new CosmeticsScreen(this));
      }
   }

   private void selectTab(int i) {
      if (i >= CATEGORIES.length + 1) {
         this.openCosmetics();
         return;
      }

      int cat = i == 0 ? -1 : CATEGORIES[i - 1];
      if (this.category == cat) {
         return;
      }

      this.category = cat;
      this.sfx(10);
      this.scrollTarget = 0.0F;
      this.epoch++;
      this.pos.clear();
      this.invalidate();
   }

   private void headerLogo(float x, float y, float size) {
      if (this.frameGraphics == null) {
         return;
      }

      int alpha = Math.round(255.0F * Mth.clamp(this.alpha * this.localAlpha, 0.0F, 1.0F));
      if (alpha <= 0) {
         return;
      }

      float sx = this.ox + x * this.scale;
      float sy = this.oy + y * this.scale;
      float ss = size * this.scale;
      daamky.ua.utils.render.ui.Render2D.beginFrame(this.frameGraphics);
      daamky.ua.utils.render.ui.Render2D.image("daamky:textures/gui/atom64.png", sx, sy, ss, ss, 0.0F, alpha << 24 | 0xFFFFFF);
      daamky.ua.utils.render.ui.Render2D.flush();
   }

   private void drawHeader(Ctx c) {
      float cy1 = 14.0F;
      float cy2 = TOP - 12.0F;

      // row 1: logo, search, close
      this.localAlpha = this.stage(0L, 300L);
      this.headerLogo(14.0F, cy1 - 5.5F, 11.0F);
      this.txt(c, fTitle(), "Daamky", 31.0F, cy1 - fTitle().height() / 2.0F, C_TEXT);

      this.localAlpha = this.stage(120L, 300L);
      float focus = this.anim("search", this.searchFocus, 16.0F);
      float cs = 14.0F;
      float closeX = W - PAD - cs;
      float fh = 16.0F;
      float fx = 106.0F;
      float fw = closeX - 8.0F - fx;
      float fy = cy1 - fh / 2.0F;
      this.rr(c, fx, fy, fw, fh, 8.0F, this.gl(C_FIELD, 0.55F));
      this.bd(c, fx, fy, fw, fh, 8.0F, C_BORDER.mix(C_MUTED, focus));
      Fnt f = fName();
      float sx = fx + 9.0F;
      float sty = fy + (fh - f.height()) / 2.0F;
      if (this.search.isEmpty()) {
         this.txt(c, f, "Search", sx + focus * 2.0F, sty, C_DIM.a(Math.max(0.35F, 1.0F - focus)));
      } else {
         this.txt(c, f, f.clip(this.search, fw - 24.0F), sx, sty, C_TEXT);
      }

      if (this.searchFocus && (this.now / 500L) % 2L == 0L) {
         float cw = this.search.isEmpty() ? 0.0F : f.width(f.clip(this.search, fw - 24.0F));
         this.rr(c, sx + cw + 0.5F, fy + 4.0F, 0.6F, fh - 8.0F, 0.0F, C_TEXT);
      }

      this.hit(c, false, fx, fy, fw, fh, () -> this.searchFocus = true, null);

      boolean chov = this.over(closeX, cy1 - cs / 2.0F, cs, cs);
      float ca = this.anim("close", chov, 18.0F);
      if (ca > 0.01F) {
         this.rr(c, closeX, cy1 - cs / 2.0F, cs, cs, 7.0F, C_HOVER.a(ca));
      }

      this.txt(c, fName(), "x", closeX + (cs - fName().width("x")) / 2.0F, cy1 - fName().height() / 2.0F - 0.5F, C_MUTED.mix(C_TEXT, ca));
      this.hit(c, false, closeX, cy1 - cs / 2.0F, cs, cs, () -> {
         this.sfx(7);
         this.requestClose();
      }, null);

      // row 2: tabs (modules | pages)
      int n = CATEGORIES.length + 1 + PAGE_LABELS.length;
      String[] labels = new String[n];
      labels[0] = "All";
      for (int i = 0; i < CATEGORIES.length; i++) {
         labels[i + 1] = CAT_NAMES[i];
      }

      for (int i = 0; i < PAGE_LABELS.length; i++) {
         labels[CATEGORIES.length + 1 + i] = PAGE_LABELS[i];
      }

      Fnt tf = fName();
      float pad = 10.0F;
      float gap = 3.0F;
      float groupGap = 12.0F;
      float total = 0.0F;
      float[] tw = new float[n];
      for (int i = 0; i < n; i++) {
         tw[i] = tf.width(labels[i]) + pad * 2.0F;
         total += tw[i] + (i < n - 1 ? (i == CATEGORIES.length ? groupGap : gap) : 0.0F);
      }

      int sel = 0;
      for (int i = 0; i < CATEGORIES.length; i++) {
         if (CATEGORIES[i] == this.category) {
            sel = i + 1;
         }
      }

      float[] tx = new float[n];
      float cx = (W - total) / 2.0F;
      for (int i = 0; i < n; i++) {
         tx[i] = cx;
         cx += tw[i] + (i == CATEGORIES.length ? groupGap : gap);
      }

      float ph = 18.0F;
      float py = cy2 - ph / 2.0F;
      float pillX = this.smooth("tabx", tx[sel], 20.0F);
      float pillW = this.smooth("tabw", tw[sel], 20.0F);
      this.localAlpha = this.stage(60L, 300L);
      this.rr(c, pillX, py, pillW, ph, 7.0F, GuiStyle.glass() ? new Col(255, 255, 255, 40) : C_HOVER);
      this.bd(c, pillX, py, pillW, ph, 7.0F, C_BORDER);

      for (int i = 0; i < n; i++) {
         float st = this.stage(80L + i * 30L, 300L);
         this.localAlpha = st;
         boolean selected = i == sel;
         boolean hov = this.over(tx[i], py, tw[i], ph);
         float hv = this.anim(new K("tab", labels[i] + "h"), hov && !selected, 18.0F);
         float sv = this.anim(new K("tab", labels[i] + "s"), selected, 16.0F);
         if (hv > 0.01F) {
            this.rr(c, tx[i], py, tw[i], ph, 7.0F, (GuiStyle.glass() ? new Col(255, 255, 255, 40) : C_HOVER).a(hv * 0.6F));
         }

         Col col = C_MUTED.mix(C_TEXT, Math.max(sv, hv * 0.8F));
         this.txt(c, tf, labels[i], tx[i] + pad, cy2 - tf.height() / 2.0F + (1.0F - st) * 4.0F, col);
         final int idx = i;
         this.hit(c, false, tx[i], py, tw[i], ph, () -> this.selectTab(idx), null);
      }

      this.localAlpha = 1.0F;
   }

   // ---------------------------------------------------------------------
   //  content (masonry of module panels)
   // ---------------------------------------------------------------------

   private float panelHeight(Object item, float colW) {
      boolean animating = this.now < this.animUntil;
      Float cached = animating ? null : this.heightCache.get(item);
      if (cached != null) {
         return cached;
      }

      boolean prev = this.hitsOn;
      float h;
      h = this.panel(null, (Mod)item, 0.0F, 0.0F, colW, false);

      this.hitsOn = prev;
      if (!animating) {
         this.heightCache.put(item, h);
      }

      return h;
   }

   private List<Object> visibleItems() {
      return new ArrayList<Object>(this.visibleModules());
   }

   private void drawContent(Ctx c) {
      float vx = SB + PAD;
      float vy = TOP + PAD;
      float vw = W - SB - PAD * 2.0F;
      float vh = H - TOP - PAD * 2.0F;
      float colW = (vw - GAP * 2.0F) / 3.0F;

      List<Object> mods = this.visibleItems();
      int n = mods.size();
      float[] colH = new float[3];
      float[] tx = new float[n];
      float[] ty = new float[n];
      float[] ph = new float[n];
      for (int i = 0; i < n; i++) {
         int col = 0;
         for (int j = 1; j < 3; j++) {
            if (colH[j] < colH[col] - 0.01F) {
               col = j;
            }
         }

         Object m = mods.get(i);
         float h = this.panelHeight(m, colW);
         ph[i] = h;
         tx[i] = vx + col * (colW + GAP);
         ty[i] = colH[col];
         colH[col] += h + GAP;

         // entrance + glide bookkeeping
         long[] ap = this.appear.get(m);
         if (ap == null || ap[0] != this.epoch) {
            this.appear.put(m, new long[]{this.epoch, this.now + Math.min(i, 14) * 26L});
         }

         if (!this.pos.containsKey(m)) {
            this.pos.put(m, new float[]{tx[i], ty[i]});
         }
      }

      float total = Math.max(colH[0], Math.max(colH[1], colH[2])) - GAP;
      this.maxScroll = Math.max(0.0F, total - vh);
      this.scrollTarget = Mth.clamp(this.scrollTarget, 0.0F, this.maxScroll);
      this.scroll = Mth.clamp(this.scroll, 0.0F, this.maxScroll);

      float glide = 1.0F - (float)Math.exp(-this.dt * 15.0F);
      this.clip(c, vx - 1.0F, vy, vw + 2.0F, vh);
      for (int i = 0; i < n; i++) {
         Object m = mods.get(i);
         float[] p = this.pos.get(m);
         p[0] += (tx[i] - p[0]) * glide;
         p[1] += (ty[i] - p[1]) * glide;
         if (Math.abs(tx[i] - p[0]) < 0.05F) {
            p[0] = tx[i];
         }

         if (Math.abs(ty[i] - p[1]) < 0.05F) {
            p[1] = ty[i];
         }

         long[] ap = this.appear.get(m);
         float a = ap == null ? 1.0F : ease((this.now - ap[1]) / 320.0F);
         float y = vy + p[1] - this.scroll + (1.0F - a) * 10.0F;
         if (y + ph[i] < vy - 2.0F || y > vy + vh + 2.0F) {
            continue;
         }

         this.localAlpha = a;
         this.hitsOn = !this.closing && a > 0.7F;
         this.panel(c, (Mod)m, p[0], y, colW, true);
      }

      this.localAlpha = 1.0F;
      this.hitsOn = !this.closing;

      if (n == 0) {
         String msg = "Nothing found";
         this.localAlpha = this.anim("empty", true, 10.0F);
         this.txt(c, fName(), msg, vx + (vw - fName().width(msg)) / 2.0F, vy + 24.0F, C_DIM);
         this.localAlpha = 1.0F;
      }

      this.unclip(c);

      // scrollbar (fades in while scrolling / hovering the edge)
      float sbA = this.anim("sb", this.maxScroll > 0.5F && (this.now - this.scrollAt < 900L || this.mx > W - 14.0F), 10.0F);
      if (this.maxScroll > 0.5F && sbA > 0.01F) {
         float barH = Math.max(18.0F, vh * (vh / (vh + this.maxScroll)));
         float barY = vy + (vh - barH) * (this.scroll / this.maxScroll);
         this.localAlpha = sbA;
         this.rr(c, W - 4.5F, barY, 2.0F, barH, 1.0F, C_MUTED.a(0.55F));
         this.localAlpha = 1.0F;
      }
   }

   // ---------------------------------------------------------------------
   //  module panel
   // ---------------------------------------------------------------------

   /** Draws the panel when draw == true, otherwise only measures. Returns the (animated) panel height. */
   private float panel(Ctx c, Mod m, float x, float y, float w, boolean draw) {
      boolean on = m.enabled;
      List<Setting> all = this.settingsCache.computeIfAbsent(m, mm -> mm.settings);
      List<Setting> settings = visibleSettings(all);
      boolean hasBody = !settings.isEmpty();
      boolean isCollapsed = this.collapsed.getOrDefault(m, false);
      float t = hasBody ? this.anim(new K(m, "body"), !isCollapsed, 16.0F) : 0.0F;

      float bodyH = 0.0F;
      if (hasBody && t > 0.002F) {
         float yy = y + HEAD + 5.0F;
         for (Setting s : settings) {
            yy += this.setting(null, s, x + 8.0F, yy, w - 16.0F, 0);
         }

         bodyH = yy - (y + HEAD) - 1.0F;
      }

      float h = HEAD + bodyH * t;
      if (!draw || c == null) {
         return h;
      }

      boolean headHover = this.over(x, y, w, HEAD) && this.my > TOP;
      float hover = this.anim(new K(m, "hov"), headHover, 16.0F);
      float on01 = this.anim(new K(m, "on"), on, 14.0F);
      this.rowOn = on01;

      // state change from anywhere (hotkey, config, our own switch) -> ripple
      Boolean prev = this.lastState.put(m, on);
      if (prev != null && prev != on) {
         this.toggledAt.put(m, this.now);
      }

      this.rr(c, x, y, w, h, 6.0F, this.gl(C_PANEL, 0.55F));
      if (GuiStyle.glass() && on01 > 0.01F) {
         // enabled modules get a soft cool glow so they stand out on the glass
         this.rr(c, x, y, w, h, 6.0F, new Col(120, 150, 255, Math.round(26.0F * on01)));
      }
      this.bd(c, x, y, w, h, 6.0F, C_BORDER.mix(C_MUTED, Math.max(hover * 0.25F, on01 * 0.2F)));

      if (on01 > 0.01F) {
         this.rr(c, x + 10.0F, y, w - 20.0F, 1.2F, 0.6F, C_ACCENT.a(on01 * 0.7F));
      }

      Col headCol = C_MUTED.mix(C_TEXT, on01).mix(C_TEXT, hover * 0.5F);
      c.icon(iconFor(m.category), x + 8.0F, y + (HEAD - 6.0F) / 2.0F, 6.0F, this.k(headCol));

      // power dot indicator (filled circle when the module is on)
      float dot = 9.0F;
      float sx = x + w - 8.0F - dot;
      float sy = y + (HEAD - dot) / 2.0F;
      Long ta = this.toggledAt.get(m);
      if (ta != null) {
         float pr = (this.now - ta) / 520.0F;
         if (pr < 1.0F) {
            float e = ease(pr);
            float rad = 5.0F + 15.0F * e;
            float cx0 = sx + dot / 2.0F;
            float cy0 = sy + dot / 2.0F;
            this.bd(c, cx0 - rad, cy0 - rad, rad * 2.0F, rad * 2.0F, rad, C_ACCENT.a((1.0F - pr) * 0.55F));
         }
      }

      this.rr(c, sx, sy, dot, dot, dot / 2.0F, C_OFF.mix(C_ACCENT, on01));
      this.bd(c, sx, sy, dot, dot, dot / 2.0F, C_BORDER.mix(C_ACCENT, on01));
      float inner = 3.0F + 1.0F * on01;
      this.rr(c, sx + (dot - inner) / 2.0F, sy + (dot - inner) / 2.0F, inner, inner, inner / 2.0F, C_FIELD.mix(C_KNOB_ON, on01));

      // bind chip
      float rightEdge = sx - 6.0F;
      boolean binding = this.bindModule == m;
      int code = m.key;
      float chipA = this.anim(new K(m, "chip"), code > 0 || binding, 16.0F);
      if (chipA > 0.01F) {
         String label = binding ? "..." : keyLabel(code);
         Fnt cf = fDesc();
         float cw = cf.width(label) + 9.0F;
         float cx = rightEdge - cw;
         float pulse = binding ? 0.55F + 0.45F * (float)Math.sin(this.now / 160.0D) : 0.0F;
         float prevLocal = this.localAlpha;
         this.localAlpha = prevLocal * chipA;
         this.rr(c, cx, y + (HEAD - 11.0F) / 2.0F, cw, 11.0F, 5.5F, this.gl(C_FIELD, 0.55F));
         this.bd(c, cx, y + (HEAD - 11.0F) / 2.0F, cw, 11.0F, 5.5F, C_BORDER.mix(C_MUTED, binding ? pulse : 0.0F));
         this.txt(c, cf, label, cx + 4.5F, y + (HEAD - cf.height()) / 2.0F, binding ? C_TEXT : C_MUTED);
         this.localAlpha = prevLocal;
         rightEdge = cx - 5.0F;
      }

      Fnt hf = fHead();
      this.txt(c, hf, hf.clip(m.name, rightEdge - (x + 20.0F)), x + 20.0F, y + (HEAD - hf.height()) / 2.0F, headCol);

      // gestures: LMB on/off, RMB show/hide settings, MMB key bind
      this.hit3(c, true, x, y, w, HEAD, () -> {
         m.setEnabled(!m.enabled);
         this.sfx(m.enabled ? 3 : 4);
         this.invalidate();
      }, () -> {
         if (hasBody) {
            this.sfx(7);
            this.collapsed.put(m, !this.collapsed.getOrDefault(m, false));
            this.invalidate();
         }
      }, () -> {
         this.sfx(8);
         this.bindModule = m;
         this.bindSetting = null;
         this.editText = null;
      });

      // body (smooth collapse: the content is clipped to the animated height)
      if (hasBody && t > 0.002F) {
         boolean prevHits = this.hitsOn;
         this.hitsOn = prevHits && t > 0.98F;
         this.rr(c, x + 8.0F, y + HEAD, w - 16.0F, 0.5F, 0.0F, C_BORDER.a(t));
         this.clip(c, x, y + HEAD, w, bodyH * t + 1.0F);
         float yy = y + HEAD + 5.0F;
         for (Setting s : settings) {
            yy += this.setting(c, s, x + 8.0F, yy, w - 16.0F, 0);
         }

         this.unclip(c);
         this.hitsOn = prevHits;
      }

      return h;
   }

   // ---------------------------------------------------------------------
   //  settings
   // ---------------------------------------------------------------------

   private float labelBlock(Ctx c, Setting s, float x, float y, float maxW, Fnt nameFont) {
      float yy = y;
      if (c != null) {
         this.txt(c, nameFont, nameFont.clip(s.name, maxW), x, y + (NAME_H - nameFont.height()) / 2.0F, this.txtCol());
      }

      yy += NAME_H;
      String desc = null;
      if (desc != null && !desc.isEmpty()) {
         List<String> lines = this.wrap(fDesc(), desc, maxW + 14.0F, 2);
         for (String line : lines) {
            if (c != null) {
               this.txt(c, fDesc(), line, x, yy + (DESC_LH - fDesc().height()) / 2.0F, C_DIM);
            }

            yy += DESC_LH;
         }
      }

      return yy - y;
   }

   private float setting(Ctx c, Setting s, float x, float y, float w, int depth) {
      if (s instanceof Bool b) {
         return this.rowBoolean(c, b, x, y, w);
      } else if (s instanceof Slider sl) {
         return this.rowSlider(c, sl, x, y, w);
      } else if (s instanceof Mode ms) {
         return this.rowMode(c, ms, x, y, w);
      } else if (s instanceof Multi ms) {
         return this.rowMulti(c, ms, x, y, w);
      } else if (s instanceof Section sec) {
         return this.rowSection(c, sec, x, y, w);
      } else if (s instanceof BindValue bs) {
         return this.rowBind(c, bs, x, y, w);
      } else if (s instanceof Button bt) {
         return this.rowButton(c, bt, x, y, w);
      } else if (s instanceof ColorValue cs) {
         return this.rowColor(c, cs, x, y, w);
      } else if (s instanceof TextValue ts) {
         return this.rowText(c, ts, x, y, w);
      } else if (s instanceof Group g) {
         return this.rowGroup(c, g, x, y, w, depth);
      }

      return 0.0F;
   }

   private float rowSection(Ctx c, Section s, float x, float y, float w) {
      if (c != null) {
         this.txt(c, fDesc(), s.name, x, y + (NAME_H - fDesc().height()) / 2.0F, C_DIM);
      }

      return NAME_H + 3.0F;
   }

   /** Soft highlight behind a row while the mouse is over it. */
   private void rowHover(Ctx c, Object key, float x, float y, float w, float h) {
      float a = this.anim(new K(key, "rh"), this.over(x - 3.0F, y - 1.0F, w + 6.0F, h + 2.0F) && this.hitsOn && this.my > TOP + PAD, 18.0F);
      if (a > 0.01F) {
         this.rr(c, x - 3.0F, y - 1.0F, w + 6.0F, h + 2.0F, 4.0F, C_HOVER.a(a * 0.55F));
      }
   }

   private void checkbox(Ctx c, float x, float y, float a) {
      float sz = 9.0F;
      this.rr(c, x, y, sz, sz, 2.5F, C_FIELD);
      this.bd(c, x, y, sz, sz, 2.5F, C_BORDER.mix(C_ACCENT, a));
      if (a > 0.02F) {
         // fill pops in from the centre
         float fs = sz * (0.35F + 0.65F * a);
         this.rr(c, x + (sz - fs) / 2.0F, y + (sz - fs) / 2.0F, fs, fs, 2.5F * a, C_ACCENT.a(a));
         float ca = Mth.clamp((a - 0.45F) / 0.55F, 0.0F, 1.0F);
         if (ca > 0.01F) {
            this.rr(c, x + 2.2F, y + 4.4F, 2.2F, 1.1F, 0.5F, C_KNOB_ON.a(ca));
            this.rr(c, x + 3.6F, y + 3.6F, 3.4F, 1.1F, 0.5F, C_KNOB_ON.a(ca));
         }
      }
   }

   private float rowBoolean(Ctx c, Bool s, float x, float y, float w) {
      float h = this.labelBlock(null, s, x, y, w - 16.0F, fName());
      float rh = Math.max(h, NAME_H);
      if (c != null) {
         this.rowHover(c, s, x, y, w, rh);
         this.labelBlock(c, s, x, y, w - 16.0F, fName());
         float a = this.anim(s, s.value, 18.0F);
         this.checkbox(c, x + w - 9.0F, y + (NAME_H - 9.0F) / 2.0F, a);
         this.hit(c, true, x, y, w, rh, () -> {
            s.set(!s.value);
            this.sfx(s.value ? 5 : 6);
            this.invalidate();
         }, null);
      }

      return h + 5.0F;
   }

   private float rowSlider(Ctx c, Slider s, float x, float y, float w) {
      String value = s.text();
      float vw = fName().width(value);
      float h = this.labelBlock(null, s, x, y, w - vw - 6.0F, fName());
      float ty = y + h + 2.0F;
      if (c != null) {
         this.labelBlock(c, s, x, y, w - vw - 6.0F, fName());
         this.txt(c, fName(), value, x + w - vw, y + (NAME_H - fName().height()) / 2.0F, C_MUTED.mix(C_TEXT, this.rowOn * 0.6F));
         float range = s.max - s.min;
         float ratio = range <= 0.0F ? 0.0F : Mth.clamp((s.value - s.min) / range, 0.0F, 1.0F);
         float shown = Mth.clamp(this.smooth(new K(s, "v"), ratio, 24.0F), 0.0F, 1.0F);
         boolean hov = this.over(x - 2.0F, ty - 4.0F, w + 4.0F, 11.0F) && this.hitsOn && this.my > TOP + PAD;
         float grow = this.anim(new K(s, "k"), hov || this.dragging(s), 20.0F);
         this.rr(c, x, ty, w, 3.0F, 1.5F, C_OFF);
         if (shown > 0.001F) {
            this.rr(c, x, ty, Math.max(3.0F, w * shown), 3.0F, 1.5F, C_MUTED.mix(C_ACCENT, this.rowOn));
         }

         float ks = 6.0F + 2.0F * grow;
         float kx = x + (w - ks) * shown;
         this.rr(c, kx, ty + 1.5F - ks / 2.0F, ks, ks, ks / 2.0F, C_TEXT);
         this.hit(c, true, x - 2.0F, ty - 4.0F, w + 4.0F, 11.0F, () -> {
            this.dragX = x;
            this.dragW = w;
            this.dragSetting = s;
            this.drag = r -> this.applySlider(s, r);
            this.drag.apply(Mth.clamp((this.mx - x) / w, 0.0F, 1.0F));
         }, null);
      }

      return h + 2.0F + 7.0F + 5.0F;
   }

   private Object dragSetting;

   private boolean dragging(Object s) {
      return this.drag != null && this.dragSetting == s;
   }

   private void applySlider(Slider s, float ratio) {
      float min = s.min;
      float max = s.max;
      float step = s.step;
      float v = min + (max - min) * Mth.clamp(ratio, 0.0F, 1.0F);
      if (step > 0.0F) {
         v = min + Math.round((v - min) / step) * step;
      }

      v = Mth.clamp(v, min, max);
      if (Math.abs(v - s.value) > 1.0E-6F) {
         s.set(v);
         if (this.now - this.lastSliderSound > 45L) {
            this.lastSliderSound = this.now;
            this.sfx(9);
         }
      }
   }

   private float rowMode(Ctx c, Mode s, float x, float y, float w) {
      float h = this.labelBlock(null, s, x, y, w, fName());
      float by = y + h + 2.0F;
      float bh = 14.0F;
      String[] entries = s.modes;
      float listH = entries.length * 12.0F;
      boolean open = this.opened.contains(s);
      float t = this.anim(new K(s, "open"), open, 18.0F);
      float total = h + 2.0F + bh + (listH + 2.0F) * t;

      if (c != null) {
         this.labelBlock(c, s, x, y, w, fName());
         boolean hov = this.over(x, by, w, bh) && this.hitsOn && this.my > TOP + PAD;
         float hv = this.anim(new K(s, "bh"), hov, 18.0F);
         this.rr(c, x, by, w, bh, 4.0F, this.gl(C_FIELD.mix(C_HOVER, hv), 0.55F));
         this.bd(c, x, by, w, bh, 4.0F, C_BORDER.mix(C_MUTED, Math.max(t * 0.8F, hv * 0.4F)));
         String cur = s.get();
         String shown = cur == null ? "" : cur;
         this.txt(c, fName(), fName().clip(shown, w - 22.0F), x + 6.0F, by + (bh - fName().height()) / 2.0F, this.txtCol());

         // chevron: the "down" and "up" triangles cross-fade
         float ax = x + w - 11.0F;
         float ay = by + bh / 2.0F - 1.0F;
         float prevLocal = this.localAlpha;
         this.localAlpha = prevLocal * (1.0F - t);
         this.rr(c, ax, ay, 5.0F, 1.0F, 0.0F, C_MUTED);
         this.rr(c, ax + 1.0F, ay + 1.0F, 3.0F, 1.0F, 0.0F, C_MUTED);
         this.rr(c, ax + 2.0F, ay + 2.0F, 1.0F, 1.0F, 0.0F, C_MUTED);
         this.localAlpha = prevLocal * t;
         this.rr(c, ax, ay + 2.0F, 5.0F, 1.0F, 0.0F, C_TEXT);
         this.rr(c, ax + 1.0F, ay + 1.0F, 3.0F, 1.0F, 0.0F, C_TEXT);
         this.rr(c, ax + 2.0F, ay, 1.0F, 1.0F, 0.0F, C_TEXT);
         this.localAlpha = prevLocal;

         this.hit(c, true, x, by, w, bh, () -> {
            this.sfx(7);
            if (!this.opened.remove(s)) {
               this.opened.add(s);
            }

            this.invalidate();
         }, null);

         if (t > 0.002F) {
            boolean prevHits = this.hitsOn;
            this.hitsOn = prevHits && t > 0.98F;
            float ey = by + bh + 2.0F;
            this.clip(c, x - 1.0F, ey, w + 2.0F, listH * t);
            this.localAlpha = prevLocal * t;
            this.rr(c, x, ey, w, listH, 4.0F, this.gl(C_FIELD, 0.80F));
            this.bd(c, x, ey, w, listH, 4.0F, C_BORDER);
            for (int ei = 0; ei < entries.length; ei++) {
               final String e = entries[ei];
               boolean sel = e.equals(cur);
               float eh = this.anim(new K(s, "eh" + e), this.over(x, ey, w, 12.0F) && this.hitsOn, 20.0F);
               float es = this.anim(new K(s, "es" + e), sel, 18.0F);
               if (eh > 0.01F) {
                  this.rr(c, x + 1.5F, ey + 0.5F, w - 3.0F, 11.0F, 3.0F, C_HOVER.a(eh));
               }

               this.txt(c, fName(), fName().clip(e, w - 16.0F), x + 6.0F + es * 1.5F, ey + (12.0F - fName().height()) / 2.0F, C_MUTED.mix(C_TEXT, Math.max(es, eh * 0.7F)));
               if (es > 0.01F) {
                  float ds = 3.0F * es;
                  this.rr(c, x + w - 6.5F - ds / 2.0F, ey + 6.0F - ds / 2.0F, ds, ds, ds / 2.0F, C_ACCENT);
               }

               final int pick = ei;
               this.hit(c, true, x, ey, w, 12.0F, () -> {
                  s.select(pick);
                  this.sfx(7);
                  this.opened.remove(s);
                  this.invalidate();
               }, null);
               ey += 12.0F;
            }

            this.localAlpha = prevLocal;
            this.unclip(c);
            this.hitsOn = prevHits;
         }
      }

      return total + 5.0F;
   }

   private float rowMulti(Ctx c, Multi s, float x, float y, float w) {
      float h = this.labelBlock(null, s, x, y, w, fName());
      float yy = y + h + 1.0F;
      List<Setting> entries = s.children;
      if (c != null) {
         this.labelBlock(c, s, x, y, w, fName());
         for (Setting entry : entries) {
            if (!(entry instanceof Bool e)) {
               continue;
            }

            this.rowHover(c, e, x, yy, w, 13.0F);
            float a = this.anim(e, e.value, 18.0F);
            this.txt(c, fName(), fName().clip(e.name, w - 16.0F), x, yy + (13.0F - fName().height()) / 2.0F, C_DIM.mix(this.txtCol(), a));
            this.checkbox(c, x + w - 9.0F, yy + 2.0F, a);
            this.hit(c, true, x, yy, w, 13.0F, () -> {
               e.set(!e.value);
               this.sfx(e.value ? 5 : 6);
               this.invalidate();
            }, null);
            yy += 13.0F;
         }
      } else {
         yy += entries.size() * 13.0F;
      }

      return yy - y + 4.0F;
   }

   private float rowBind(Ctx c, BindValue s, float x, float y, float w) {
      boolean binding = this.bindSetting == s;
      String label = binding ? "..." : s.text();
      float cw = fName().width(label) + 12.0F;
      float h = this.labelBlock(null, s, x, y, w - cw - 6.0F, fName());
      if (c != null) {
         this.labelBlock(c, s, x, y, w - cw - 6.0F, fName());
         float cx = x + w - cw;
         float cy = y + (NAME_H - 12.0F) / 2.0F;
         float pulse = binding ? 0.55F + 0.45F * (float)Math.sin(this.now / 160.0D) : 0.0F;
         float hv = this.anim(new K(s, "bh"), this.over(cx, cy, cw, 12.0F) && this.hitsOn, 18.0F);
         this.rr(c, cx, cy, cw, 12.0F, 3.5F, this.gl(C_FIELD.mix(C_HOVER, hv), 0.55F));
         this.bd(c, cx, cy, cw, 12.0F, 3.5F, C_BORDER.mix(C_MUTED, Math.max(pulse, hv * 0.4F)));
         this.txt(c, fName(), label, cx + 6.0F, cy + (12.0F - fName().height()) / 2.0F, binding ? C_TEXT : C_MUTED);
         this.hit(c, true, cx, cy, cw, 12.0F, () -> {
            this.sfx(8);
            this.bindSetting = binding ? null : s;
            this.bindModule = null;
            this.editText = null;
         }, null);
      }

      return h + 5.0F;
   }

   private float rowButton(Ctx c, Button s, float x, float y, float w) {
      float bh = 15.0F;
      if (c != null) {
         boolean hov = this.over(x, y, w, bh) && this.hitsOn && this.my > TOP + PAD;
         float a = this.anim(new K(s, "b"), hov, 18.0F);
         float press = this.anim(new K(s, "p"), hov && this.mouseDown, 30.0F);
         float inset = press * 0.8F;
         this.rr(c, x + inset, y + inset, w - inset * 2.0F, bh - inset * 2.0F, 4.0F, this.gl(C_FIELD.mix(C_HOVER, a), 0.55F));
         this.bd(c, x + inset, y + inset, w - inset * 2.0F, bh - inset * 2.0F, 4.0F, C_BORDER.mix(C_MUTED, a * 0.5F));
         String label = fName().clip(s.name, w - 10.0F);
         this.txt(c, fName(), label, x + (w - fName().width(label)) / 2.0F, y + (bh - fName().height()) / 2.0F, C_MUTED.mix(C_TEXT, Math.max(this.rowOn * 0.7F, a)));
         this.hit(c, true, x, y, w, bh, () -> {
            this.sfx(7);
            s.press();
         }, null);
      }

      return bh + 5.0F;
   }

   private float rowColor(Ctx c, ColorValue s, float x, float y, float w) {
      float h = Math.max(this.labelBlock(null, s, x, y, w - 24.0F, fName()), NAME_H);
      boolean open = this.opened.contains(s);
      float t = this.anim(new K(s, "open"), open, 18.0F);
      float pickH = 3.0F * 11.0F;
      float total = h + (3.0F + pickH) * t;

      if (c != null) {
         this.labelBlock(c, s, x, y, w - 24.0F, fName());
         Color cur = s.value;
         Col solid = new Col(cur.getRed(), cur.getGreen(), cur.getBlue(), 255);
         float sx = x + w - 18.0F;
         float sy = y + (NAME_H - 9.0F) / 2.0F;
         float hv = this.anim(new K(s, "sw"), this.over(sx, sy, 18.0F, 9.0F) && this.hitsOn, 18.0F);
         this.rr(c, sx, sy, 18.0F, 9.0F, 3.0F, solid);
         this.bd(c, sx, sy, 18.0F, 9.0F, 3.0F, C_BORDER.mix(C_ACCENT, Math.max(t * 0.7F, hv * 0.5F)));
         this.hit(c, true, x, y, w, h, () -> {
            this.sfx(7);
            if (!this.opened.remove(s)) {
               this.opened.add(s);
            }

            this.invalidate();
         }, null);

         if (t > 0.002F) {
            boolean prevHits = this.hitsOn;
            this.hitsOn = prevHits && t > 0.98F;
            float prevLocal = this.localAlpha;
            float[] hsb = Color.RGBtoHSB(cur.getRed(), cur.getGreen(), cur.getBlue(), null);
            float by = y + h + 3.0F;
            this.clip(c, x - 1.0F, by, w + 2.0F, pickH * t);
            this.localAlpha = prevLocal * t;
            this.hsbBar(c, s, x, by, w, 0, hsb, cur.getAlpha());
            this.hsbBar(c, s, x, by + 11.0F, w, 1, hsb, cur.getAlpha());
            this.hsbBar(c, s, x, by + 22.0F, w, 2, hsb, cur.getAlpha());
            this.localAlpha = prevLocal;
            this.unclip(c);
            this.hitsOn = prevHits;
         }
      }

      return total + 5.0F;
   }

   private void hsbBar(Ctx c, ColorValue s, float x, float y, float w, int channel, float[] hsb, int alphaValue) {
      int segs = 22;
      float sw = w / segs;
      for (int i = 0; i < segs; i++) {
         float t = (i + 0.5F) / segs;
         float hh = channel == 0 ? t : hsb[0];
         float ss = channel == 1 ? t : hsb[1];
         float bb = channel == 2 ? t : hsb[2];
         int rgb = Color.HSBtoRGB(hh, ss, bb);
         this.rr(c, x + i * sw, y + 2.0F, sw + 0.4F, 5.0F, 0.0F, new Col((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 255));
      }

      float shown = this.smooth(new K(s, "hsb" + channel), hsb[channel], 26.0F);
      float kx = x + (w - 4.0F) * Mth.clamp(shown, 0.0F, 1.0F);
      this.rr(c, kx, y, 4.0F, 9.0F, 2.0F, C_TEXT);
      this.hit(c, true, x - 2.0F, y, w + 4.0F, 9.0F, () -> {
         this.dragX = x;
         this.dragW = w;
         this.dragSetting = s;
         this.drag = r -> this.applyHsb(s, channel, r, alphaValue);
         this.drag.apply(Mth.clamp((this.mx - x) / w, 0.0F, 1.0F));
      }, null);
   }

   private void applyHsb(ColorValue s, int channel, float ratio, int alphaValue) {
      Color cur = s.value;
      float[] hsb = Color.RGBtoHSB(cur.getRed(), cur.getGreen(), cur.getBlue(), null);
      hsb[channel] = Mth.clamp(ratio, 0.0F, 1.0F);
      int rgb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
      s.set(new Color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, alphaValue));
   }

   private float rowText(Ctx c, TextValue s, float x, float y, float w) {
      float h = this.labelBlock(null, s, x, y, w, fName());
      float fy = y + h + 2.0F;
      float fh = 14.0F;
      if (c != null) {
         this.labelBlock(c, s, x, y, w, fName());
         boolean editing = this.editText == s;
         float a = this.anim(new K(s, "f"), editing, 16.0F);
         this.rr(c, x, fy, w, fh, 4.0F, this.gl(C_FIELD, 0.55F));
         this.bd(c, x, fy, w, fh, 4.0F, C_BORDER.mix(C_MUTED, a));
         String v = s.text();
         String shown = fName().clip(v, w - 12.0F);
         this.txt(c, fName(), shown, x + 6.0F, fy + (fh - fName().height()) / 2.0F, this.txtCol());
         if (editing && (this.now / 500L) % 2L == 0L) {
            this.rr(c, x + 6.5F + fName().width(shown), fy + 3.5F, 0.6F, fh - 7.0F, 0.0F, C_TEXT);
         }

         this.hit(c, true, x, fy, w, fh, () -> {
            this.sfx(7);
            this.editText = s;
            this.bindModule = null;
            this.bindSetting = null;
            this.searchFocus = false;
         }, null);
      }

      return h + 2.0F + fh + 5.0F;
   }

   private float rowGroup(Ctx c, Group g, float x, float y, float w, int depth) {
      float h = this.labelBlock(null, g, x, y, w - 16.0F, fHead());
      float rh = Math.max(h, NAME_H);
      float t = this.anim(new K(g, "open"), g.open, 16.0F);

      float kids = 0.0F;
      float inner = x + 6.0F;
      List<Setting> children = visibleSettings(g.children);
      if (t > 0.002F) {
         float yy = y + h + 2.0F;
         for (Setting child : children) {
            yy += this.setting(null, child, inner, yy, w - 6.0F, depth + 1);
         }

         kids = yy - (y + h + 2.0F);
      }

      if (c != null) {
         this.rowHover(c, g, x, y, w, rh);
         this.labelBlock(c, g, x, y, w - 16.0F, fHead());
         this.checkbox(c, x + w - 9.0F, y + (NAME_H - 9.0F) / 2.0F, this.anim(new K(g, "cb"), g.open, 18.0F));
         this.hit(c, true, x, y, w, rh, () -> {
            g.open = !g.open;
            this.sfx(g.open ? 5 : 6);
            this.invalidate();
         }, null);

         if (t > 0.002F) {
            boolean prevHits = this.hitsOn;
            this.hitsOn = prevHits && t > 0.98F;
            float start = y + h + 2.0F;
            this.clip(c, x - 1.0F, start, w + 2.0F, kids * t);
            float yy = start;
            for (Setting child : children) {
               yy += this.setting(c, child, inner, yy, w - 6.0F, depth + 1);
            }

            if (yy > start) {
               this.rr(c, x + 1.0F, start, 0.6F, yy - start - 4.0F, 0.3F, C_BORDER);
            }

            this.unclip(c);
            this.hitsOn = prevHits;
         }
      }

      return h + (kids > 0.0F ? 2.0F + kids * t : 0.0F) + 5.0F;
   }

   // =====================================================================
   //  input
   // =====================================================================

   private void updateMouse(double x, double y) {
      this.mx = (float)((x - this.ox) / this.scale);
      this.my = (float)((y - this.oy) / this.scale);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      if (this.closing) {
         return true;
      }

      this.updateMouse(click.x(), click.y());
      int button = click.button();
      this.mouseDown = true;

      if ((this.bindModule != null || this.bindSetting != null) && button == 0) {
         // a left click cancels an active key capture
         this.bindModule = null;
         this.bindSetting = null;
         this.sfx(14);
         return true;
      }

      boolean inView = this.mx >= SB && this.mx <= W && this.my >= TOP + PAD && this.my <= H - PAD;
      for (int i = this.hits.size() - 1; i >= 0; i--) {
         Hit h = this.hits.get(i);
         if (!h.contains(this.mx, this.my) || h.content && !inView) {
            continue;
         }

         Runnable r = button == 0 ? h.left : (button == 1 ? h.right : (button == 2 ? h.middle : null));
         if (r == null) {
            continue;
         }

         this.searchFocus = false;
         this.editText = null;
         r.run();
         this.invalidate();
         return true;
      }

      this.searchFocus = false;
      this.editText = null;
      this.bindModule = null;
      this.bindSetting = null;
      return true;
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent click) {
      this.drag = null;
      this.dragSetting = null;
      this.mouseDown = false;
      return super.mouseReleased(click);
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
      if (this.drag != null) {
         this.updateMouse(click.x(), click.y());
         this.drag.apply(Mth.clamp((this.mx - this.dragX) / this.dragW, 0.0F, 1.0F));
         return true;
      }

      return super.mouseDragged(click, offsetX, offsetY);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      this.updateMouse(mouseX, mouseY);
      if (this.mx >= SB) {
         this.scrollTarget = Mth.clamp(this.scrollTarget - (float)verticalAmount * 26.0F, 0.0F, this.maxScroll);
         this.scrollAt = System.currentTimeMillis();
         return true;
      }

      return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   @Override
   public boolean keyPressed(KeyEvent input) {
      int key = input.key();

      if (this.bindModule != null || this.bindSetting != null) {
         if (key == 256) {
            this.sfx(14);
         } else {
            boolean clear = key == 261 || key == 259;
            if (this.bindModule != null) {
               this.bindModule.setBind(clear ? KeyBind.NONE : KeyBind.keyboard(key));
            } else {
               this.bindSetting.set(clear ? KeyBind.NONE : KeyBind.keyboard(key));
            }

            this.sfx(clear ? 12 : 11);
         }

         this.bindModule = null;
         this.bindSetting = null;
         this.invalidate();
         return true;
      }

      if (this.editText != null) {
         if (key == 259) {
            String v = this.editText.text();
            if (!v.isEmpty()) {
               this.editText.set(v.substring(0, v.length() - 1));
            }
         } else if (key == 257 || key == 335) {
            this.sfx(13);
            this.editText = null;
         } else if (key == 256) {
            this.sfx(14);
            this.editText = null;
         }

         return true;
      }

      boolean printable = key == 32 || key >= 48 && key <= 57 || key >= 65 && key <= 90;
      if (printable && this.editText == null) {
         this.pendingChar = key >= 65 && key <= 90 ? (char)(key + 32) : (char)key;
         this.pendingAt = System.currentTimeMillis();
      }

      if (this.searchFocus) {
         if (key == 259) {
            if (!this.search.isEmpty()) {
               this.search = this.search.substring(0, this.search.length() - 1);
               this.scrollTarget = 0.0F;
               this.invalidate();
            }
         } else if (key == 257 || key == 335 || key == 256) {
            this.searchFocus = false;
         }

         return true;
      }

      if (printable && this.bindModule == null && this.bindSetting == null) {
         // typing anywhere starts a search
         this.searchFocus = true;
         return true;
      }

      if (key == 258) {
         // TAB focuses the search field
         this.searchFocus = true;
         return true;
      }

      // NOTE: the menu key (RShift) is handled by ModuleManager -> MenuModule.toggle(),
      // MenuModule.onDisable() then calls requestClose(). Do not close here, otherwise the
      // same key press that opened the menu would close it again.
      return super.keyPressed(input);
   }

   private void typeChar(char ch) {
      if (this.editText != null) {
         String candidate = this.editText.text() + ch;
         if (candidate.length() <= 64) {
            this.editText.set(candidate);
         }

         return;
      }

      if (this.bindModule != null || this.bindSetting != null) {
         return;
      }

      this.searchFocus = true;
      if (this.search.length() < 32) {
         this.search += ch;
         this.scrollTarget = 0.0F;
         this.invalidate();
      }
   }

   @Override
   public boolean charTyped(CharacterEvent input) {
      char ch = (char)input.codepoint();
      if (Character.isISOControl(ch)) {
         return true;
      }

      this.pendingChar = 0;
      this.typeChar(ch);
      return true;
   }

   private static int iconFor(int category) {
      return switch (category) {
         case 0 -> Icons.COMBAT;
         case 1 -> Icons.MOVEMENT;
         case 2 -> Icons.RENDER;
         case 3 -> Icons.PLAYER;
         case 6 -> Icons.THEMES;
         case 7 -> Icons.ITEMS;
         default -> Icons.UTIL;
      };
   }

   // =====================================================================
   //  thin adapters: they let the original System GUI code run unchanged on 1.21.11
   // =====================================================================

   /** RGBA colour with the same helpers the original used (alpha multiply, mix). */
   private static final class Col {
      final int r;
      final int g;
      final int b;
      final int al;

      Col(int r, int g, int b, int a) {
         this.r = r;
         this.g = g;
         this.b = b;
         this.al = a;
      }

      Col a(float k) {
         return new Col(this.r, this.g, this.b, Math.round(Mth.clamp(this.al * k, 0.0F, 255.0F)));
      }

      Col mix(Col o, float t) {
         float u = Mth.clamp(t, 0.0F, 1.0F);
         return new Col(Math.round(this.r + (o.r - this.r) * u), Math.round(this.g + (o.g - this.g) * u),
            Math.round(this.b + (o.b - this.b) * u), Math.round(this.al + (o.al - this.al) * u));
      }

      int argb() {
         return this.al << 24 | this.r << 16 | this.g << 8 | this.b;
      }
   }

   /** A font of the MSDF atlas at a fixed size. */
   private static final class Fnt {
      private static final Map<String, Fnt> CACHE = new HashMap<>();
      final FontAtlas atlas;
      final float size;

      private Fnt(FontAtlas atlas, float size) {
         this.atlas = atlas;
         this.size = size;
      }

      static Fnt of(String name, float size) {
         return CACHE.computeIfAbsent(name + size, k -> {
            FontAtlas atlas = null;
            for (String path : new String[]{name, "msdf/" + name}) {
               try {
                  atlas = Fonts.get(path);
                  if (atlas != null) {
                     break;
                  }
               } catch (Throwable ignored) {
               }
            }

            if (atlas == null) {
               atlas = Fonts.regular();
            }

            return new Fnt(atlas, size);
         });
      }

      float height() {
         return this.atlas == null ? this.size : this.atlas.lineHeight * this.size;
      }

      float width(String s) {
         return s == null || s.isEmpty() ? 0.0F : MsdfText.width(this.atlas, s, this.size);
      }

      String clip(String s, float maxW) {
         if (s == null) {
            return "";
         }

         if (this.width(s) <= maxW) {
            return s;
         }

         int n = s.length();
         while (n > 0 && this.width(s.substring(0, n)) > maxW) {
            n--;
         }

         return s.substring(0, n);
      }
   }

   /** Draw context: matrix stack, scissor stack and the SDF/MSDF primitives. */
   private static final class Ctx {
      final float mouseX;
      final float mouseY;
      private Matrix3x2f m;
      private final ArrayDeque<Matrix3x2f> stack = new ArrayDeque<>();
      private final ArrayList<ScreenRectangle> scissors = new ArrayList<>();
      private final Vector2f tmp = new Vector2f();

      Ctx(GuiGraphics g, int mouseX, int mouseY) {
         this.mouseX = mouseX;
         this.mouseY = mouseY;
         this.m = new Matrix3x2f(g.pose());
      }

      Matrix3x2f pose() {
         return this.m;
      }

      void pushMatrix() {
         this.stack.push(new Matrix3x2f(this.m));
      }

      void popMatrix() {
         this.m = this.stack.pop();
      }

      void draw() {
      }

      void drawRoundedRect(float x, float y, float w, float h, float r, Col col) {
         if (col.al > 0 && w > 0.0F && h > 0.0F) {
            SdfRect.fill(this.m, x, y, w, h, r, col.argb());
         }
      }

      void drawRoundedBorder(float x, float y, float w, float h, float thickness, float r, Col col) {
         if (col.al > 0 && w > 0.0F && h > 0.0F) {
            SdfRect.border(this.m, x, y, w, h, r, thickness, col.argb());
         }
      }

      void drawText(Fnt f, String s, float x, float y, Col col) {
         if (col.al > 0 && f.atlas != null) {
            MsdfText.draw(this.m, f.atlas, s, x, y, f.size, (GuiStyle.glass() ? glassInk(col) : col).argb(), MsdfText.baseWeight);
         }
      }

      void icon(int cp, float x, float y, float size, Col col) {
         if (col.al > 0) {
            Txt.icon(this.m, cp, x, y, size, (GuiStyle.glass() ? glassInk(col) : col).argb());
         }
      }

      void enableScissor(float x1, float y1, float x2, float y2) {
         this.m.transformPosition(x1, y1, this.tmp);
         float ax = this.tmp.x;
         float ay = this.tmp.y;
         this.m.transformPosition(x2, y2, this.tmp);
         int l = (int)Math.floor(Math.min(ax, this.tmp.x));
         int t = (int)Math.floor(Math.min(ay, this.tmp.y));
         int r = (int)Math.ceil(Math.max(ax, this.tmp.x));
         int b = (int)Math.ceil(Math.max(ay, this.tmp.y));
         ScreenRectangle rect = new ScreenRectangle(l, t, Math.max(0, r - l), Math.max(0, b - t));
         if (!this.scissors.isEmpty()) {
            ScreenRectangle top = this.scissors.get(this.scissors.size() - 1);
            ScreenRectangle both = top.intersection(rect);
            rect = both == null ? new ScreenRectangle(0, 0, 0, 0) : both;
         }

         this.scissors.add(rect);
         Gfx.scissor = rect;
      }

      void disableScissor() {
         if (!this.scissors.isEmpty()) {
            this.scissors.remove(this.scissors.size() - 1);
         }

         Gfx.scissor = this.scissors.isEmpty() ? null : this.scissors.get(this.scissors.size() - 1);
      }
   }
}