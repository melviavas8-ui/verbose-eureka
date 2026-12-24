package uwukozhurok.daamky.island;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.DaamkyClient;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.ui.controls.ButtonControl;
import uwukozhurok.daamky.ui.controls.SpacerControl;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.FlexLayout;
import uwukozhurok.daamky.ui.layout.UiInput;
import uwukozhurok.daamky.ui.layout.Bounds;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.ElementStyle;
import uwukozhurok.daamky.ui.layout.TextMetrics;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.ui.layout.FocusRing;
import uwukozhurok.daamky.ui.layout.SizeSpec;
import uwukozhurok.daamky.ui.layout.UiScreen;
import uwukozhurok.daamky.ui.layout.Layout;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.ui.navigation.ScreenRouter;
import uwukozhurok.daamky.system.ProfileManager;
import uwukozhurok.daamky.ui.settings.ConfigProfilesPage;

public final class ShadeScreen extends UiScreen {
   static final float em_recovered1 = 560.0F;
   static final float lq = 16.0F;
   static final float cb_recovered1 = 22.0F;
   static final float jx = 10.0F;
   static final float jn = 58.0F;
   static final float te = 76.0F;
   static final float uj = 46.0F;
   static final float jy = 46.0F;
   static final float fj = 158.0F;
   static final float et = 24.0F;
   static final float cd = 8.0F;
   static final float rg = 6.0F;
   private static final int fe = 3;
   private static final float nc_recovered1 = 0.42F;
   private static final float ld = 0.23999998F;
   private static final float ew = 0.4F;
   private static final FontStyle r_recovered1 = new FontStyle(FontFace.UNBOUNDED_800, 15.0F, -0.010000001F, false);
   private static final FontStyle as = new FontStyle(FontFace.MONO_500, 13.0F, -0.020000001F, true);
   private static final FontStyle au = FontStyle.a(FontFace.GOLOS_500, 10.5F);
   private static final FontStyle av = FontStyle.a(FontFace.GOLOS_700, 12.0F);
   private static final FontStyle cz = FontStyle.a(FontFace.GOLOS_500, 12.0F);
   private static final FontStyle cb_recovered2 = FontStyle.a(FontFace.GOLOS_500, 12.0F);
   private static final FontStyle em_recovered2 = FontStyle.a(FontFace.GOLOS_400, 12.0F);
   private static final FontStyle bm = new FontStyle(FontFace.MONO_500, 11.0F, -0.020000001F, true);
   private static final FontStyle dl = FontStyle.a(FontFace.GOLOS_700, 13.0F);
   private float rd;
   private final boolean dy;
   private static final FontStyle aa = FontStyle.a(FontFace.GOLOS_400, 11.5F);
   private final long w = System.nanoTime();
   private Element a;
   private boolean u;
   private float ho = 1.0F;
   public static int hc;
   private long ea;
   private String dd;
   private Element r_recovered2;
   private static final int ig = -267776748;
   public static int yg;
   private @Nullable ButtonControl c;
   private int nc_recovered2 = -1;
   private boolean bf;
   private static final FontStyle en = FontStyle.a(FontFace.GOLOS_700, 11.0F);
   private Element k;
   private static final FontStyle aj = FontStyle.a(FontFace.GOLOS_400, 11.5F);
   private List<String> l;
   private Element p = new Element();
   private @Nullable ButtonControl b;
   private float @Nullable [] g;

   ShadeScreen(boolean enabled) {
      super(Component.translatable("qjangle.shade.title"));
      this.a = new Element();
      this.k = new Element();
      this.r_recovered2 = new Element();
      this.l = List.of();
      this.dd = "";
      this.rd = -1.0F;
      this.dy = enabled;
   }

   public boolean df() {
      return this.bf;
   }

   public void h(boolean enabled2) {
      if (this.bf != enabled2) {
         this.hg();
      }
   }

   public List d() {
      return this.l;
   }

   public float[] h() {
      return new float[]{this.p.bounds.tx, this.p.bounds.nt, this.p.bounds.qu, this.p.bounds.mj};
   }

   public void m(float amount) {
      this.rd = amount;
   }

   public float v() {
      if (this.rd >= 0.0F) {
         return this.rd;
      } else {
         long timestamp = System.nanoTime();
         if (this.ea != 0L) {
            float amount2 = k((float)(timestamp - this.ea) / 1.0E9F / 0.23999998F);
            return this.ho * (1.0F - amount2 * amount2);
         } else {
            float amount3 = k((float)(timestamp - this.w) / 1.0E9F / 0.42F);
            return 1.0F - (1.0F - amount3) * (1.0F - amount3) * (1.0F - amount3);
         }
      }
   }

   public boolean v(String text2) {
      for (Element element : this.a.children()) {
         if (element instanceof ShadeScreen.Entry11 entry11 && entry11.t.equals(text2)) {
            entry11.cs();
            return true;
         }
      }

      return false;
   }

   public void y(String text3) {
      ArrayList<String> items = new ArrayList(this.l);
      if (items.remove(text3)) {
         this.a(items);
      }
   }

   public void b(String text4) {
      if (this.l.size() < 8 && !this.l.contains(text4) && QuickPanelActions.a_method192(text4) != null) {
         ArrayList<String> items2 = new ArrayList(this.l);
         items2.add(text4);
         this.a(items2);
      }
   }

   public void e(String text5, String text6) {
      int value = this.l.indexOf(text5);
      int value2 = this.l.indexOf(text6);
      if (value >= 0 && value2 >= 0 && value != value2) {
         ArrayList items3 = new ArrayList(this.l);
         items3.set(value, text6);
         items3.set(value2, text5);
         this.a(items3);
      }
   }

   public void ga() {
      this.ho();
   }

   public void ae(int value3) {
      IslandFeature.a(value3 * 60000L, "");
      UiFeedback.a(UiFeedback.State.SUCCESS);
   }

   @Override
   protected Element g() {
      ShadeScreen.Entry10 entry10 = new ShadeScreen.Entry10();
      entry10.a(new ShadeScreen.Entry3());
      this.p = entry10.c(new ShadeScreen.Entry6());
      this.p.a(FlexLayout.a(12.0F)).setPadding(16.0F);
      this.p.b(SizeSpec.a(560.0F));
      Element element2 = this.p.c(new Element().a(FlexLayout.b(10.0F).a(ElementStyle.Alignment.CENTER)));
      element2.c(new ShadeScreen.Entry5(16.0F));
      element2.c(new SpacerControl(() -> Translations.y("qjangle.shade.title"), r_recovered1, -788999));
      element2.c(new Element().b(SizeSpec.a(0.0F)).b(1.0F));
      element2.c(new SpacerControl(ShadeScreen::bl, as, ThemeColors.ua));
      element2.c(new ShadeScreen.Entry2(Icon.CAMERA, () -> Translations.y("qjangle.shade.photo"), this::ho));
      this.c = (ButtonControl)element2.c(
         new ButtonControl(() -> Translations.y(this.bf ? "qjangle.shade.done" : "qjangle.shade.edit"), ButtonControl.Mode.GHOST, this::hg).a(Icon.PENCIL).a()
      );
      this.c.a(30.0F);
      Element element3 = this.p.c(new Element().a(FlexLayout.b(12.0F)));
      element3.a(SizeSpec.a(158.0F));
      this.a = element3.c(new Element().a(new ShadeScreen.Entry9()));
      this.a.setSize(256.0F, 158.0F);
      Element element4 = element3.c(new Element().a(FlexLayout.b(8.0F)));
      ((ShadeScreen.Entry12)element4.c(
            new ShadeScreen.Entry12(Icon.SUN, () -> Translations.y("qjangle.shade.brightness"), ShadeScreen::a_method206, ShadeScreen::c, () -> {}, ShadeScreen::ds_method208)
         ))
         .setSize(46.0F, 158.0F);
      ((ShadeScreen.Entry12)element4.c(
            new ShadeScreen.Entry12(Icon.SPEAKER, () -> Translations.y("qjangle.shade.volume"), ShadeScreen::b, ShadeScreen::a, () -> this.minecraft.options.save(), () -> true)
         ))
         .setSize(46.0F, 158.0F);
      Element element5 = element3.c(new ShadeScreen.Entry13());
      element5.a(SizeSpec.a(158.0F)).b(SizeSpec.a(0.0F)).b(1.0F);
      this.k = this.p.c(new Element().a(FlexLayout.a(10.0F)));
      this.k.b(SizeSpec.b);
      Element element6 = this.k.c(new Element().a(FlexLayout.b(12.0F).a(ElementStyle.Alignment.CENTER)));
      element6.b(SizeSpec.b);
      element6.c(new ShadeScreen.Entry4(Icon.USER, () -> Translations.y("qjangle.shade.profile"), this::m));
      element6.c(new Element().b(SizeSpec.a(0.0F)).b(1.0F));
      element6.c(new ShadeScreen.Entry4(Icon.TIMER, () -> Translations.y("qjangle.shade.timer"), this::n));
      Element element7 = this.k.c(new Element().a(FlexLayout.b(8.0F).a(ElementStyle.Alignment.CENTER)));
      element7.b(SizeSpec.b);
      element7.c(new SpacerControl(() -> Translations.y("qjangle.shade.history"), av, ThemeColors.ua));
      element7.c(new SpacerControl(() -> {
         int value4 = NotificationQueue.u().size();
         return value4 == 0 ? "" : Integer.toString(value4);
      }, av, ThemeColors.na));
      element7.c(new Element().b(SizeSpec.a(0.0F)).b(1.0F));
      this.b = (ButtonControl)element7.c(new ButtonControl(() -> Translations.y("qjangle.shade.clear"), ButtonControl.Mode.GHOST, NotificationQueue::em).a());
      this.b.a(24.0F);
      Element element8 = this.k.c(new ShadeScreen.Entry7());
      element8.b(SizeSpec.b).a(SizeSpec.a(72.0F));
      this.r_recovered2 = this.p.c(new Element().a(FlexLayout.a(8.0F)));
      this.r_recovered2.b(SizeSpec.b);
      this.r_recovered2.a(false);
      this.r_recovered2.c(new SpacerControl(() -> Translations.y(this.l.size() >= 8 ? "qjangle.shade.full" : "qjangle.shade.add"), av, ThemeColors.ua));
      Element element9 = this.r_recovered2.c(new ShadeScreen.Entry8());
      element9.b(SizeSpec.b).a(SizeSpec.a(124.0F));
      this.r_recovered2.c(new SpacerControl(() -> Translations.y("qjangle.shade.edit_hint"), aj, ThemeColors.na));
      this.l = QuickPanelFeature.q();
      this.dd = QuickPanelActions.a_method196(this.l);
      this.gv();
      return entry10;
   }

   private void gv() {
      this.a.cl();

      for (String text7 : this.l) {
         QuickPanelActions.Action action2 = QuickPanelActions.a_method192(text7);
         if (action2 != null) {
            this.a.c(new ShadeScreen.Entry11(action2, this.a.children().size()));
         }
      }

      if (this.bf && this.l.size() < 8) {
         this.a.c(new ShadeScreen.Entry());
      }

      this.a.io();
   }

   private void a(List items4) {
      this.l = List.copyOf(items4);
      this.dd = QuickPanelActions.a_method196(this.l);
      QuickPanelFeature.e(this.l);
      this.gv();
   }

   private void hg() {
      this.bf = !this.bf;
      this.k.a(!this.bf);
      this.r_recovered2.a(this.bf);
      if (this.c != null) {
         this.c.a(this.bf ? Icon.CHECK : Icon.PENCIL);
      }

      this.gv();
      this.p.io();
      UiFeedback.a(this.bf ? UiFeedback.State.EXPAND : UiFeedback.State.COLLAPSE);
   }

   private void ho() {
      hc++;
      QuickPanelFeature.gx();
      this.minecraft.setScreen(null);
   }

   private static String bl() {
      LocalTime localTime = LocalTime.now();
      return String.format(Locale.ROOT, "%d:%02d", localTime.getHour(), localTime.getMinute());
   }

   private static SettingTypes.@Nullable FloatSetting a_method205() {
      return ClientRuntime.a_method244().b("world.brightness.strength") instanceof SettingTypes.FloatSetting floatSetting ? floatSetting : null;
   }

   private static double a_method206() {
      SettingTypes.FloatSetting floatSetting2 = a_method205();
      return floatSetting2 == null ? 0.0 : ((Float)floatSetting2.a() - floatSetting2.ul) / Math.max(1.0E-6F, floatSetting2.r - floatSetting2.ul);
   }

   private static void c(double amount4) {
      SettingTypes.FloatSetting floatSetting3 = a_method205();
      if (floatSetting3 != null) {
         float amount5 = floatSetting3.ul + (floatSetting3.r - floatSetting3.ul) * (float)amount4;
         floatSetting3.a_method80(Math.round(amount5 / floatSetting3.bl) * floatSetting3.bl);
         if (!ClientRuntime.a_method249().l("world.brightness") && amount4 > 0.01) {
            ClientRuntime.a_method249().g("world.brightness", true);
         }
      }
   }

   private static boolean ds_method208() {
      return ClientRuntime.a_method249().a_method255("world.brightness") != FeatureRegistry.Mode.POLICY;
   }

   private static double b() {
      return Minecraft.getInstance().options.getSoundSourceOptionInstance(SoundSource.MASTER).get();
   }

   private static void a(double amount6) {
      Minecraft.getInstance().options.getSoundSourceOptionInstance(SoundSource.MASTER).set(Math.round(amount6 * 100.0) / 100.0);
   }

   private List m() {
      ArrayList items5 = new ArrayList();
      String text8 = DaamkyClient.cq();

      for (String text9 : ProfileManager.aj) {
         items5.add(new ShadeScreen.Data(ConfigProfilesPage.a(text9), text9.equals(text8), () -> ax(text9)));
      }

      if (!ProfileManager.aj.contains(text8)) {
         items5.add(new ShadeScreen.Data(ConfigProfilesPage.a(text8), true, () -> {}));
      }

      return items5;
   }

   private static void ax(String text10) {
      if (!text10.equals(DaamkyClient.cq())) {
         Path path = ClientRuntime.a_method247().c();
         boolean enabled3 = Files.exists(path.resolve("profiles").resolve(text10 + ".json"));
         DaamkyClient.a(text10, enabled3 ? null : ProfileManager.a(text10, ClientRuntime.a_method244().d()));
      }
   }

   private List n() {
      ArrayList items6 = new ArrayList();
      if (IslandFeature.ek()) {
         long time2 = Math.max(0L, IslandFeature.f_method212());
         items6.add(new ShadeScreen.Data(IslandFeature.g(time2), true, () -> {}));
         items6.add(new ShadeScreen.Data(Translations.y("qjangle.shade.timer_stop"), false, () -> {
            IslandFeature.es();
            UiFeedback.a(UiFeedback.State.COLLAPSE);
         }));
         return items6;
      }

      for (int value5 : new int[]{1, 3, 5, 10}) {
         items6.add(new ShadeScreen.Data(Translations.a("qjangle.shade.timer_min", value5), false, () -> this.ae(value5)));
      }

      return items6;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
   }

   @Override
   protected void init() {
      super.init();
      this.g = null;
      if (!this.u) {
         this.u = true;
         yg++;
         UiFeedback.a(UiFeedback.State.OPEN);
      }
   }

   @Override
   public void render(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      float amount7 = this.v();
      if (this.ea != 0L && amount7 <= 0.002F) {
         QuickPanelFeature.gj = 0.0F;
         this.minecraft.setScreen(null);
      } else {
         String text11 = QuickPanelActions.a_method196(QuickPanelFeature.q());
         if (!text11.equals(this.dd)) {
            this.l = QuickPanelFeature.q();
            this.dd = text11;
            this.gv();
         }

         ButtonControl buttonControl = this.b;
         if (buttonControl != null && buttonControl.isVisible() == NotificationQueue.u().isEmpty()) {
            buttonControl.a(!NotificationQueue.u().isEmpty());
         }

         super.render(context, mouseX, mouseY, deltaTicks);
         float amount8 = Canvas.j();
         QuickPanelFeature.gj = amount7;
         QuickPanelFeature.aw[0] = this.p.bounds.tx * amount8;
         QuickPanelFeature.aw[1] = this.p.bounds.nt * amount8;
         QuickPanelFeature.aw[2] = this.p.bounds.qu * amount8;
         QuickPanelFeature.aw[3] = this.p.bounds.mj * amount8;
      }
   }

   @Override
   public void tick() {
      super.tick();
      LocalPlayer player2 = this.minecraft.player;
      if (player2 == null) {
         this.onClose();
      } else {
         int hurtTime2 = player2.hurtTime;
         if (this.nc_recovered2 >= 0 && hurtTime2 > this.nc_recovered2) {
            this.onClose();
         }

         this.nc_recovered2 = hurtTime2;
      }
   }

   @Override
   public boolean keyPressed(KeyEvent input) {
      if (this.ea != 0L) {
         return true;
      } else if (QjangleHooks.shadeKey.test(input)) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(input);
      }
   }

   @Override
   public boolean keyReleased(KeyEvent input) {
      if (this.dy && this.ea == 0L && QjangleHooks.shadeKey.test(input) && (float)(System.nanoTime() - this.w) / 1.0E9F > 0.4F) {
         this.onClose();
         return true;
      } else {
         return super.keyReleased(input);
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      return this.ea != 0L || super.mouseClicked(click, doubled);
   }

   @Override
   public void onClose() {
      if (this.ea == 0L) {
         this.ho = this.v();
         this.ea = System.nanoTime();
         UiFeedback.a(UiFeedback.State.CLOSE);
      }
   }

   @Override
   public void removed() {
      QuickPanelFeature.gj = 0.0F;
      super.removed();
   }

   static float k(float amount9) {
      return Math.max(0.0F, Math.min(1.0F, amount9));
   }

   private static float c(float amount10, float amount11, float amount12) {
      float amount13 = k((amount12 - amount10) / (amount11 - amount10));
      return amount13 * amount13 * (3.0F - 2.0F * amount13);
   }

   private float u() {
      float amount14 = this.v();
      boolean enabled4 = this.g != null && this.g[4] > 0.5F;
      return enabled4 ? c(0.64000005F, 0.92F, amount14) : c(0.0F, 0.6F, amount14);
   }

   private float bd() {
      return c(0.76000005F, 1.0F, this.v());
   }

   public @Nullable UiInput a_method207() {
      return super.input();
   }

   private static String d(Canvas canvas2, FontStyle fontStyle, String text12, float amount15) {
      if (canvas2.b(fontStyle, text12) <= amount15) {
         return text12;
      }

      int value6 = text12.length();

      while (value6 > 1 && canvas2.b(fontStyle, text12.substring(0, value6) + "…") > amount15) {
         value6--;
      }

      return text12.substring(0, value6).stripTrailing() + "…";
   }

   private static final class Entry extends Element {
      @Override
      protected void e(UiContext uiContext) {
         float amount16 = uiContext.gr;
         float amount17 = this.bounds.b();
         float amount18 = this.bounds.nt + 2.0F + 23.0F;
         float amount19 = 23.0F;
         uiContext.a.a((amount17 - amount19) * amount16, (amount18 - amount19) * amount16, 2.0F * amount19 * amount16, 2.0F * amount19 * amount16, amount19 * amount16, 1.4F * amount16, 1308622847);
         float amount20 = 18.0F * amount16;
         uiContext.a.a(Icon.PLUS, amount17 * amount16 - amount20 / 2.0F, amount18 * amount16 - amount20 / 2.0F, amount20, -1711276033);
      }

      @Override
      protected void a(float amount21, float amount22, float[] values) {
         values[0] = 58.0F;
         values[1] = 76.0F;
      }
   }

   private static final class Entry2 extends Element {
      private final Icon c_recovered1;
      private final FocusRing c_recovered2;
      private final SpringAnimation aw;
      private final SpringAnimation an = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      private final Supplier m;
      private final Runnable g;

      @Override
      protected void a(UiContext uiContext2) {
         this.c_recovered2.a(uiContext2, this.bounds, 15.0F);
      }

      @Override
      public boolean e(int value7, int value8) {
         if (value7 != 32 && value7 != 257 && value7 != 335) {
            return false;
         }

         this.g.run();
         return true;
      }

      @Override
      public String ci() {
         return (String)this.m.get();
      }

      @Override
      public void p_method191(float amount23) {
         this.an.c(this.bc_method55() ? 1.0F : 0.0F);
         this.aw.c(this.j() ? 1.0F : 0.0F);
         this.an.s(amount23);
         this.aw.s(amount23);
         this.c_recovered2.b(amount23, this.ei());
         super.p_method191(amount23);
      }

      Entry2(Icon icon2, Supplier supplier, Runnable runnable) {
         this.aw = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
         this.c_recovered2 = new FocusRing();
         this.c_recovered1 = icon2;
         this.m = supplier;
         this.g = runnable;
         this.setSize(30.0F, 30.0F);
         this.c(true);
      }

      @Override
      public void a(LayoutMetrics layoutMetrics, boolean enabled5) {
         if (enabled5) {
            UiFeedback.a(UiFeedback.State.PRESS);
            this.g.run();
         }
      }

      @Override
      protected void e(UiContext uiContext3) {
         float amount24 = uiContext3.gr;
         float amount25 = ShadeScreen.k(this.an.eg);
         float amount26 = 15.0F * (1.0F - 0.059999995F * ShadeScreen.k(this.aw.eg));
         float amount27 = this.bounds.b() * amount24;
         float amount28 = this.bounds.r() * amount24;
         uiContext3.a.a(amount27, amount28, amount26 * amount24, ThemeColors.a(654311423, 1040187391, amount25), ThemeColors.a(318767103, 620756991, amount25), 40);
         float amount29 = 16.0F * amount24;
         uiContext3.a.a(this.c_recovered1, amount27 - amount29 / 2.0F, amount28 - amount29 / 2.0F, amount29, ThemeColors.a(-638323207, -1, amount25));
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics2) {
         return layoutMetrics2.ey == 0;
      }
   }

   private final class Entry3 implements Layout {
      @Override
      public void a_method44(Element element10, float amount30, float amount31, float amount32, float amount33) {
         ShadeScreen.this.p.e(Math.min(560.0F, amount32 - 16.0F), amount33 - 16.0F);
         float amount34 = Math.min(560.0F, amount32 - 16.0F);
         float amount35 = Math.min(ShadeScreen.this.p.ae(), amount33 - 16.0F);
         if (ShadeScreen.this.g == null) {
            float amount36 = Canvas.j();
            float[] values2 = IslandFeature.j();
            ShadeScreen.this.g = values2 == null
               ? new float[]{amount32 / 2.0F, 10.0F, 66.0F, 0.0F, 0.0F}
               : new float[]{values2[0] / amount36, values2[1] / amount36, values2[2] / amount36, values2[3], 1.0F};
         }

         boolean enabled6 = ShadeScreen.this.g[3] > 0.5F;
         float amount37 = Math.max(8.0F, Math.min(amount32 - amount34 - 8.0F, ShadeScreen.this.g[0] - amount34 / 2.0F));
         float amount38 = enabled6 ? ShadeScreen.this.g[1] - 10.0F - amount35 : ShadeScreen.this.g[2] + 10.0F;
         amount38 = Math.max(8.0F, Math.min(amount33 - amount35 - 8.0F, amount38));
         QuickPanelFeature.gg = enabled6;
         ShadeScreen.this.p.c(amount30 + amount37, amount31 + amount38, amount34, amount35);
      }

      @Override
      public void a(Element element11, float amount39, float amount40, float[] values3) {
         values3[0] = Float.isInfinite(amount39) ? 560.0F : amount39;
         values3[1] = Float.isInfinite(amount40) ? 400.0F : amount40;
      }
   }

   private static final class Entry4 extends Element {
      private final Icon g;
      private List<ShadeScreen.Data> i = List.of();
      private int vl;
      private final Supplier f;
      private final Bounds a;
      private float[] ce;
      private final FocusRing n;
      private String al = "";
      private final Supplier o;
      private float[] ak;

      @Override
      protected void e(UiContext uiContext4) {
         Canvas canvas3 = uiContext4.a;
         float amount41 = uiContext4.gr;
         float amount42 = this.bounds.r();
         float amount43 = 16.0F * amount41;
         canvas3.a(this.g, this.bounds.tx * amount41, amount42 * amount41 - amount43 / 2.0F, amount43, ThemeColors.na);
         float amount44 = this.ai();

         for (int index = 0; index < this.i.size() && index < this.ce.length; index++) {
            ShadeScreen.Data data = (ShadeScreen.Data)this.i.get(index);
            float amount45 = (this.bounds.tx + this.ce[index]) * amount41;
            float amount46 = this.ak[index] * amount41;
            float amount47 = 26.0F * amount41;
            float amount48 = amount42 * amount41 - amount47 / 2.0F;
            boolean enabled7 = this.bc_method55() && amount44 >= this.bounds.tx + this.ce[index] && amount44 <= this.bounds.tx + this.ce[index] + this.ak[index];
            if (data.on()) {
               canvas3.b(amount45, amount48, amount46, amount47, amount47 / 2.0F, ThemeColors.w(64), 8.0F);
               canvas3.a(amount45, amount48, amount46, amount47, amount47 / 2.0F, ThemeColors.ws, ThemeColors.jh, 60, false);
            } else {
               canvas3.a(amount45, amount48, amount46, amount47, amount47 / 2.0F, enabled7 ? 1040187391 : 620756991, enabled7 ? 654311423 : 318767103, 34, false);
            }

            float amount49 = canvas3.b(ShadeScreen.cz, data.label());
            canvas3.a(ShadeScreen.cz, data.label(), amount45 + (amount46 - amount49) / 2.0F, canvas3.a(ShadeScreen.cz, amount42 * amount41), data.on() ? -267776748 : -788999);
            if (index == this.vl) {
               this.a.a_method36(this.bounds.tx + this.ce[index], amount42 - 13.0F, this.ak[index], 26.0F);
            }
         }
      }

      Entry4(Icon icon3, Supplier supplier2, Supplier supplier3) {
         this.ce = new float[0];
         this.ak = new float[0];
         this.n = new FocusRing();
         this.a = new Bounds();
         this.g = icon3;
         this.o = supplier2;
         this.f = supplier3;
         this.c(true);
      }

      @Override
      protected void a(UiContext uiContext5) {
         this.n.a(uiContext5, this.a, 13.0F);
      }

      @Override
      public void p_method191(float amount50) {
         List<ShadeScreen.Data> items7 = (List)this.f.get();
         StringBuilder stringBuilder = new StringBuilder();

         for (ShadeScreen.Data data2 : items7) {
            stringBuilder.append(data2.label()).append((char)(data2.on() ? '+' : '-')).append('|');
         }

         if (!stringBuilder.toString().equals(this.al)) {
            this.al = stringBuilder.toString();
            this.io();
         }

         this.i = items7;
         this.n.b(amount50, this.ei());
         super.p_method191(amount50);
      }

      @Override
      public boolean e(int value9, int value10) {
         if (this.i.isEmpty()) {
            return false;
         }

         if (value9 == 263 || value9 == 262) {
            this.vl = Math.floorMod(this.vl + (value9 == 262 ? 1 : -1), this.i.size());
            return true;
         }

         if (value9 != 32 && value9 != 257 && value9 != 335) {
            return false;
         }

         ((ShadeScreen.Data)this.i.get(Math.min(this.vl, this.i.size() - 1))).action().run();
         return true;
      }

      @Override
      protected void a(float amount51, float amount52, float[] values4) {
         this.i = (List)this.f.get();
         this.ce = new float[this.i.size()];
         this.ak = new float[this.i.size()];
         float amount53 = 24.0F;

         for (int index2 = 0; index2 < this.i.size(); index2++) {
            this.ak[index2] = TextMetrics.a(ShadeScreen.cz, ((ShadeScreen.Data)this.i.get(index2)).label()) + 18.0F;
            this.ce[index2] = amount53;
            amount53 += this.ak[index2] + 4.0F;
         }

         values4[0] = Math.max(24.0F, amount53 - 4.0F);
         values4[1] = 28.0F;
      }

      @Override
      public String ci() {
         StringBuilder stringBuilder2 = new StringBuilder((String)this.o.get());

         for (ShadeScreen.Data data3 : this.i) {
            if (data3.on()) {
               stringBuilder2.append(" — ").append(data3.label());
            }
         }

         return stringBuilder2.toString();
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics3) {
         return layoutMetrics3.ey == 0 && this.e(layoutMetrics3.bm) >= 0;
      }

      private int e(float amount54) {
         for (int index3 = 0; index3 < this.ce.length; index3++) {
            if (amount54 >= this.bounds.tx + this.ce[index3] && amount54 <= this.bounds.tx + this.ce[index3] + this.ak[index3]) {
               return index3;
            }
         }

         return -1;
      }

      @Override
      public void a(LayoutMetrics layoutMetrics4, boolean enabled8) {
         int value11 = this.e(layoutMetrics4.bm);
         if (enabled8 && value11 >= 0 && value11 < this.i.size()) {
            UiFeedback.a(UiFeedback.State.PRESS);
            ((ShadeScreen.Data)this.i.get(value11)).action().run();
         }
      }
   }

   private static final class Entry5 extends Element {
      private final float fi;

      Entry5(float amount55) {
         this.fi = amount55;
         this.setSize(amount55, amount55);
      }

      @Override
      protected void e(UiContext uiContext6) {
         float amount56 = uiContext6.gr;
         float amount57 = this.fi * 0.5F;
         float amount58 = this.bounds.b();
         float amount59 = this.bounds.r();
         uiContext6.a.b((amount58 - amount57) * amount56, (amount59 - amount57) * amount56, 2.0F * amount57 * amount56, 2.0F * amount57 * amount56, amount57 * amount56, ThemeColors.w(140), 9.0F);
         uiContext6.a.a(amount58 * amount56, amount59 * amount56, amount57 * amount56, -1, -7950396, 110);
         uiContext6.a.a((amount58 - amount57 * 0.32000002F) * amount56, (amount59 - amount57 * 0.36000004F) * amount56, amount57 * 0.33999997F * amount56, -637534209, 16777215, 0);
      }
   }

   private final class Entry6 extends Element {
      private void d(UiContext uiContext7) {
         if (!(Canvas.sa <= 0.004F)) {
            Canvas canvas4 = uiContext7.a;
            float amount60 = uiContext7.gr;
            float amount61 = this.bounds.tx * amount60;
            float amount62 = this.bounds.nt * amount60;
            float amount63 = this.bounds.qu * amount60;
            float amount64 = this.bounds.mj * amount60;
            float amount65 = 22.0F * amount60;
            canvas4.b(amount61, amount62, amount63, amount64, amount65, ThemeColors.w(36), 18.0F);
            canvas4.a(amount61, amount62, amount63, amount64, amount65, GlassStyle.b, 1.0F);
            canvas4.a(amount61 + amount65, amount62 + 1.0F * amount60, amount63 - 2.0F * amount65, 1.0F * amount60, 16777215, 16777215);
            float[] values5 = IslandFeature.d();
            if (values5 != null) {
               float amount66 = Math.max(amount61 + amount65, Math.min(amount61 + amount63 - amount65, values5[0] + values5[2] / 2.0F));
               float amount67 = QuickPanelFeature.gg ? amount62 + amount64 : amount62;
               canvas4.b(amount66 - 34.0F * amount60, amount67 - 6.0F * amount60, 68.0F * amount60, 12.0F * amount60, 6.0F * amount60, ThemeColors.w(77), 12.0F);
            }
         }
      }

      @Override
      public void c(UiContext uiContext8) {
         float amount68 = Canvas.sa;

         try {
            Canvas.sa = amount68 * ShadeScreen.this.u();
            this.d(uiContext8);
            Canvas.sa = amount68 * ShadeScreen.this.bd();
            if (Canvas.sa > 0.004F) {
               float amount69 = (1.0F - ShadeScreen.this.bd()) * 8.0F * (QuickPanelFeature.gg ? 1.0F : -1.0F) * uiContext8.gr;
               Matrix3x2fStack matrices = uiContext8.a.a_method108().pose();
               matrices.pushMatrix();

               try {
                  matrices.translate(0.0F, amount69);
                  super.c(uiContext8);
               } finally {
                  matrices.popMatrix();
               }
            }
         } finally {
            Canvas.sa = amount68;
         }
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics5) {
         return true;
      }
   }

   record Data(String label, boolean on, Runnable action) {
   }

   private static final class Entry7 extends Element {
      private float qs;
      private List z = List.of();

      @Override
      protected void e(UiContext uiContext9) {
         Canvas canvas5 = uiContext9.a;
         float amount70 = uiContext9.gr;
         float amount71 = this.bounds.tx * amount70;
         float amount72 = this.bounds.nt * amount70;
         float amount73 = this.bounds.qu * amount70;
         float amount74 = this.bounds.mj * amount70;
         if (this.z.isEmpty()) {
            canvas5.a(amount71, amount72, amount73, amount74, 12.0F * amount70, 268435455, 150994943, 20, false);
            String text13 = Translations.y("qjangle.shade.empty");
            String text14 = Translations.y("qjangle.shade.empty_hint");
            canvas5.a(
               ShadeScreen.cb_recovered2,
               text13,
               amount71 + amount73 / 2.0F - canvas5.b(ShadeScreen.cb_recovered2, text13) / 2.0F,
               canvas5.a(ShadeScreen.cb_recovered2, amount72 + amount74 / 2.0F - 8.0F * amount70),
               ThemeColors.ua
            );
            canvas5.a(ShadeScreen.aj, text14, amount71 + amount73 / 2.0F - canvas5.b(ShadeScreen.aj, text14) / 2.0F, canvas5.a(ShadeScreen.aj, amount72 + amount74 / 2.0F + 9.0F * amount70), ThemeColors.na);
         } else {
            long timestamp2 = System.currentTimeMillis();
            canvas5.b(amount71, amount72, amount73, amount74);

            try {
               for (int index4 = 0; index4 < this.z.size(); index4++) {
                  float amount75 = amount72 + (index4 * 24.0F - this.qs) * amount70;
                  float amount76 = 24.0F * amount70;
                  float amount77 = amount75 + amount76 / 2.0F;
                  if (!(amount75 + amount76 < amount72) && !(amount75 > amount72 + amount74)) {
                     NotificationQueue.Data data4 = (NotificationQueue.Data)this.z.get(index4);
                     if (index4 % 2 == 0) {
                        canvas5.a(amount71, amount75 + 1.0F * amount70, amount73, amount76 - 2.0F * amount70, 8.0F * amount70, 184549375, 117440511, 0, false);
                     }

                     String text15 = LocalTime.ofInstant(Instant.ofEpochMilli(data4.at()), ZoneId.systemDefault()).toString().substring(0, 5);
                     float amount78 = amount71 + 8.0F * amount70;
                     canvas5.a(ShadeScreen.bm, text15, amount78, canvas5.a(ShadeScreen.bm, amount77), ThemeColors.na);
                     amount78 += canvas5.b(ShadeScreen.bm, "00:00") + 10.0F * amount70;
                     float amount79 = 3.4F * amount70;

                     int value12 = switch (data4.glyph()) {
                        case SWITCH_ON -> ThemeColors.nh;
                        case SWITCH_OFF -> -2131495431;
                        case MENTION -> ThemeColors.ws;
                        case INFO -> ThemeColors.a(ThemeColors.nh, -1, 0.3F);
                     };
                     if (data4.missed()) {
                        canvas5.a(amount78, amount77 - amount79, 2.0F * amount79, 2.0F * amount79, amount79, 1.2F * amount70, value12);
                     } else {
                        canvas5.a(amount78 + amount79, amount77, amount79, value12, value12, 0);
                     }

                     amount78 += 2.0F * amount79 + 9.0F * amount70;
                     float amount80 = amount71 + amount73 - 8.0F * amount70;
                     if (data4.missed()) {
                        String text16 = Translations.y("qjangle.shade.missed");
                        amount80 -= canvas5.b(ShadeScreen.aj, text16);
                        canvas5.a(ShadeScreen.aj, text16, amount80, canvas5.a(ShadeScreen.aj, amount77), ThemeColors.na);
                        amount80 -= 10.0F * amount70;
                     }

                     String text17 = ShadeScreen.d(canvas5, ShadeScreen.cb_recovered2, data4.title(), amount80 - amount78);
                     amount78 = canvas5.a(ShadeScreen.cb_recovered2, text17, amount78, canvas5.a(ShadeScreen.cb_recovered2, amount77), -788999);
                     if (data4.subtitle() != null && !data4.subtitle().isEmpty() && amount80 - amount78 > 30.0F * amount70) {
                        canvas5.a(
                           ShadeScreen.em_recovered2,
                           ShadeScreen.d(canvas5, ShadeScreen.em_recovered2, "  " + data4.subtitle(), amount80 - amount78),
                           amount78,
                           canvas5.a(ShadeScreen.em_recovered2, amount77),
                           ThemeColors.ua
                        );
                     }
                  }
               }
            } finally {
               canvas5.bm();
            }

            float amount81 = this.z.size() * 24.0F;
            if (amount81 > this.bounds.mj + 0.5F) {
               float amount82 = amount74 * this.bounds.mj / amount81;
               float amount83 = amount72 + (amount74 - amount82) * (this.qs / (amount81 - this.bounds.mj));
               canvas5.a(amount71 + amount73 - 3.0F * amount70, amount83, 2.0F * amount70, amount82, 1.0F * amount70, 1090519039, 1090519039, 0, false);
            }
         }
      }

      @Override
      public void p_method191(float amount84) {
         this.z = NotificationQueue.u();
         float amount85 = Math.max(0.0F, this.z.size() * 24.0F - this.bounds.mj);
         if (this.qs > amount85) {
            this.qs = amount85;
         }

         super.p_method191(amount84);
      }

      @Override
      public boolean a(LayoutMetrics layoutMetrics6, float amount86) {
         float amount87 = Math.max(0.0F, this.z.size() * 24.0F - this.bounds.mj);
         this.qs = Math.max(0.0F, Math.min(amount87, this.qs - amount86 * 24.0F));
         return amount87 > 0.0F;
      }

      @Override
      protected void a(float amount88, float amount89, float[] values6) {
         values6[0] = 200.0F;
         values6[1] = 72.0F;
      }
   }

   private final class Entry8 extends Element {
      private final List<String> y = new ArrayList();
      private float ot;
      private String ef;
      private final List ba = new ArrayList();
      private float nl;

      private void k(float amount90) {
         String text18 = QuickPanelActions.a_method196(ShadeScreen.this.l) + "|" + amount90;
         if (!text18.equals(this.ef)) {
            this.ef = text18;
            this.y.clear();
            this.ba.clear();
            this.y.addAll(QuickPanelActions.a_method197(ShadeScreen.this.l));
            float amount91 = 0.0F;
            float amount92 = 0.0F;
            float amount93 = 28.0F;
            float amount94 = 6.0F;

            for (String text19 : this.y) {
               QuickPanelActions.Action action3 = QuickPanelActions.a_method192(text19);
               String text20 = action3 == null ? text19 : (String)action3.name().get();
               float amount95 = 22.0F + TextMetrics.a(ShadeScreen.cz, text20) + 24.0F;
               if (amount91 > 0.0F && amount91 + amount95 > amount90) {
                  amount91 = 0.0F;
                  amount92 += amount93 + amount94;
               }

               this.ba.add(new float[]{amount91, amount92, amount95, amount93});
               amount91 += amount95 + amount94;
            }

            this.ot = amount92 + amount93;
         }
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics7) {
         return layoutMetrics7.ey == 0;
      }

      private int d(float amount96, float amount97) {
         for (int index5 = 0; index5 < this.ba.size(); index5++) {
            float[] values7 = (float[])this.ba.get(index5);
            float amount98 = this.bounds.tx + values7[0];
            float amount99 = this.bounds.nt + values7[1] - this.nl;
            if (amount96 >= amount98 && amount96 <= amount98 + values7[2] && amount97 >= amount99 && amount97 <= amount99 + values7[3]) {
               return index5;
            }
         }

         return -1;
      }

      private Entry8() {
         this.ef = "?";
      }

      @Override
      protected void a(float amount100, float amount101, float[] values8) {
         values8[0] = 200.0F;
         values8[1] = 124.0F;
      }

      @Override
      public void a(LayoutMetrics layoutMetrics8, boolean enabled9) {
         int value13 = this.d(layoutMetrics8.bm, layoutMetrics8.po);
         if (enabled9 && value13 >= 0 && value13 < this.y.size()) {
            if (ShadeScreen.this.l.size() >= 8) {
               UiFeedback.a(UiFeedback.State.ERROR);
            } else {
               UiFeedback.a(UiFeedback.State.SNAP);
               ShadeScreen.this.b((String)this.y.get(value13));
            }
         }
      }

      @Override
      public boolean a(LayoutMetrics layoutMetrics9, float amount102) {
         float amount103 = Math.max(0.0F, this.ot - this.bounds.mj);
         this.nl = Math.max(0.0F, Math.min(amount103, this.nl - amount102 * 34.0F));
         return amount103 > 0.0F;
      }

      @Override
      protected void e(UiContext uiContext10) {
         this.k(this.bounds.qu);
         Canvas canvas6 = uiContext10.a;
         float amount104 = uiContext10.gr;
         float amount105 = this.bounds.tx * amount104;
         float amount106 = this.bounds.nt * amount104;
         float amount107 = this.bounds.qu * amount104;
         float amount108 = this.bounds.mj * amount104;
         boolean enabled10 = ShadeScreen.this.l.size() >= 8;
         float amount109 = this.ai();
         float amount110 = this.ab();
         canvas6.b(amount105, amount106, amount107, amount108);

         try {
            for (int index6 = 0; index6 < this.y.size(); index6++) {
               float[] values9 = (float[])this.ba.get(index6);
               float amount111 = (this.bounds.tx + values9[0]) * amount104;
               float amount112 = (this.bounds.nt + values9[1] - this.nl) * amount104;
               float amount113 = values9[2] * amount104;
               float amount114 = values9[3] * amount104;
               if (!(amount112 + amount114 < amount106) && !(amount112 > amount106 + amount108)) {
                  QuickPanelActions.Action action4 = QuickPanelActions.a_method192((String)this.y.get(index6));
                  if (action4 != null) {
                     boolean enabled11 = this.bc_method55()
                        && !enabled10
                        && amount109 >= this.bounds.tx + values9[0]
                        && amount109 <= this.bounds.tx + values9[0] + values9[2]
                        && amount110 >= this.bounds.nt + values9[1] - this.nl
                        && amount110 <= this.bounds.nt + values9[1] - this.nl + values9[3];
                     float amount115 = enabled10 ? 0.45F : 1.0F;
                     canvas6.a(
                        amount111,
                        amount112,
                        amount113,
                        amount114,
                        amount114 / 2.0F,
                        Canvas.a(enabled11 ? 1040187391 : 536870911, amount115),
                        Canvas.a(enabled11 ? 620756991 : 268435455, amount115),
                        30,
                        false
                     );
                     float amount116 = 16.0F * amount104;
                     canvas6.a(action4.icon(), amount111 + 9.0F * amount104, amount112 + (amount114 - amount116) / 2.0F, amount116, Canvas.a(ThemeColors.ws, amount115));
                     float amount117 = amount111 + 9.0F * amount104 + amount116 + 6.0F * amount104;
                     float amount118 = canvas6.a(ShadeScreen.cz, (String)action4.name().get(), amount117, canvas6.a(ShadeScreen.cz, amount112 + amount114 / 2.0F), Canvas.a(-788999, amount115));
                     if (enabled11) {
                        canvas6.a(Icon.PLUS, amount118 + 4.0F * amount104, amount112 + (amount114 - 12.0F * amount104) / 2.0F, 12.0F * amount104, ThemeColors.ws);
                     }
                  }
               }
            }
         } finally {
            canvas6.bm();
         }
      }
   }

   private static final class Entry9 implements Layout {
      @Override
      public void a(Element element12, float amount119, float amount120, float[] values10) {
         values10[0] = 256.0F;
         values10[1] = 158.0F;
      }

      @Override
      public void a_method44(Element element13, float amount121, float amount122, float amount123, float amount124) {
         int value14 = 0;
         float amount125 = amount122 + Math.max(0.0F, (amount124 - 158.0F) / 2.0F);

         for (Element element14 : element13.children()) {
            if (element14.isVisible()) {
               int value15 = value14 % 4;
               int value16 = value14 / 4;
               element14.e(58.0F, 76.0F);
               element14.c(amount121 + value15 * 66.0F, amount125 + value16 * 82.0F, 58.0F, 76.0F);
               value14++;
            }
         }
      }
   }

   private final class Entry10 extends Element {
      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics10) {
         if (!ShadeScreen.this.p.bounds.b(layoutMetrics10.bm, layoutMetrics10.po)) {
            ShadeScreen.this.onClose();
            return true;
         } else {
            return false;
         }
      }
   }

   private final class Entry11 extends Element {
      private final SpringAnimation v;
      private float pc;
      private final SpringAnimation ar;
      private float mq;
      private final Bounds b;
      final String t;
      private final SpringAnimation z;
      private boolean dx;
      private final QuickPanelActions.Action a;
      private final int sf;
      private boolean bh;
      private boolean p;
      private float ea;
      private final FocusRing e;
      private float ix;
      private final SpringAnimation as = SpringAnimation.b(0.0F, SpringPreset.SOFT);

      @Override
      public void p_method191(float amount126) {
         float amount127 = this.a.on().getAsBoolean() ? 1.0F : 0.0F;
         if (!this.dx) {
            this.dx = true;
            this.as.a_method1(amount127);
         }

         this.as.c(amount127);
         this.z.c(this.bc_method55() ? 1.0F : 0.0F);
         this.ar.c(this.j() && !this.p ? 1.0F : 0.0F);
         this.v.c(this.p ? 1.0F : 0.0F);
         this.as.s(amount126);
         this.z.s(amount126);
         this.ar.s(amount126);
         this.v.s(amount126);
         this.e.b(amount126, this.ei());
         super.p_method191(amount126);
      }

      private float bn() {
         return this.bounds.nt + 2.0F + 6.4399996F;
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics11) {
         if (layoutMetrics11.ey == 1 && !ShadeScreen.this.bf) {
            if (this.a.cb()) {
               ShadeScreen.this.minecraft.setScreen(ScreenRouter.a(null, this.t));
            }

            return true;
         } else {
            if (layoutMetrics11.ey != 0) {
               return false;
            }

            if (ShadeScreen.this.bf) {
               float amount128 = this.e();
               float amount129 = this.bn();
               this.bh = (layoutMetrics11.bm - amount128) * (layoutMetrics11.bm - amount128) + (layoutMetrics11.po - amount129) * (layoutMetrics11.po - amount129) <= 121.0F;
               this.p = !this.bh;
               this.ea = layoutMetrics11.u;
               this.ix = layoutMetrics11.qj;
               this.mq = this.pc = 0.0F;
            }

            return true;
         }
      }

      private void a(Canvas canvas7, String text21, float amount130, float amount131, float amount132, int value17) {
         float amount133 = 12.5F * Canvas.j();
         if (canvas7.b(ShadeScreen.au, text21) <= amount132) {
            canvas7.a(ShadeScreen.au, text21, amount130 - canvas7.b(ShadeScreen.au, text21) / 2.0F, canvas7.a(ShadeScreen.au, amount131), value17);
         } else {
            int value18 = -1;

            for (int index7 = 0; index7 < text21.length(); index7++) {
               if (text21.charAt(index7) == ' ' && canvas7.b(ShadeScreen.au, text21.substring(0, index7)) <= amount132) {
                  value18 = index7;
               }
            }

            String text22 = value18 > 0 ? text21.substring(0, value18) : ShadeScreen.d(canvas7, ShadeScreen.au, text21, amount132);
            String text23 = value18 > 0 ? ShadeScreen.d(canvas7, ShadeScreen.au, text21.substring(value18 + 1), amount132) : "";
            canvas7.a(ShadeScreen.au, text22, amount130 - canvas7.b(ShadeScreen.au, text22) / 2.0F, canvas7.a(ShadeScreen.au, amount131), value17);
            if (!text23.isEmpty()) {
               canvas7.a(ShadeScreen.au, text23, amount130 - canvas7.b(ShadeScreen.au, text23) / 2.0F, canvas7.a(ShadeScreen.au, amount131 + amount133), value17);
            }
         }
      }

      @Override
      public void c(UiContext uiContext11) {
         if (this.mq == 0.0F && this.pc == 0.0F) {
            super.c(uiContext11);
         } else {
            Matrix3x2fStack matrices2 = uiContext11.a.a_method108().pose();
            matrices2.pushMatrix();

            try {
               matrices2.translate(this.mq * uiContext11.gr, this.pc * uiContext11.gr);
               super.c(uiContext11);
            } finally {
               matrices2.popMatrix();
            }
         }
      }

      @Override
      public void a_method58(LayoutMetrics layoutMetrics12) {
         if (this.p) {
            this.mq = layoutMetrics12.u - this.ea;
            this.pc = layoutMetrics12.qj - this.ix;
         }
      }

      private float e() {
         return this.bounds.b() + 16.56F;
      }

      @Override
      protected void a(float amount134, float amount135, float[] values11) {
         values11[0] = 58.0F;
         values11[1] = 76.0F;
      }

      @Override
      public String ci() {
         return (String)this.a.name().get() + " — " + Translations.y(this.a.on().getAsBoolean() ? "qjangle.optic.on" : "qjangle.optic.off");
      }

      void cs() {
         if (!this.a.allowed().getAsBoolean()) {
            UiFeedback.a(UiFeedback.State.ERROR);
         } else {
            boolean enabled12 = !this.a.on().getAsBoolean();
            this.a.set().accept(enabled12);
            UiFeedback.a(enabled12 ? UiFeedback.State.TOGGLE_ON : UiFeedback.State.TOGGLE_OFF);
         }
      }

      @Override
      protected void e(UiContext uiContext12) {
         Canvas canvas8 = uiContext12.a;
         float amount136 = uiContext12.gr;
         float amount137 = this.a.allowed().getAsBoolean() ? 1.0F : 0.42F;
         float amount138 = ShadeScreen.k(this.z.eg);
         float amount139 = ShadeScreen.k(this.as.eg);
         float amount140 = ShadeScreen.k(this.ar.eg);
         float amount141 = ShadeScreen.k(this.v.eg);
         float amount142 = 23.0F * (1.0F + 0.040000003F * amount138 + 0.08F * amount141 - 0.06999999F * amount140);
         float amount143 = this.bounds.b();
         float amount144 = this.bounds.nt + 2.0F + 23.0F;
         this.b.a_method36(amount143 - 23.0F, amount144 - 23.0F, 46.0F, 46.0F);
         Matrix3x2fStack matrices3 = canvas8.a_method108().pose();
         boolean enabled13 = ShadeScreen.this.bf && !this.p;
         if (enabled13) {
            matrices3.pushMatrix();
            float amount145 = (float)Math.sin(System.nanoTime() / 1.0E9 * 13.0 + this.sf * 1.6999999999999997) * 0.044999998F;
            matrices3.translate(amount143 * amount136, amount144 * amount136);
            matrices3.rotate(amount145);
            matrices3.translate(-amount143 * amount136, -amount144 * amount136);
         }

         try {
            float amount146 = amount137;
            if (amount141 > 0.01F) {
               canvas8.b(
                  (amount143 - amount142) * amount136, (amount144 - amount142 + 6.0F) * amount136, 2.0F * amount142 * amount136, 2.0F * amount142 * amount136, amount142 * amount136, Canvas.a(1711276032, amount141), 14.0F
               );
            }

            canvas8.a(
               amount143 * amount136,
               amount144 * amount136,
               amount142 * amount136,
               Canvas.a(ThemeColors.a(738197503, 1124073471, amount138), amount146),
               Canvas.a(ThemeColors.a(285212671, 536870911, amount138), amount146),
               44
            );
            if (amount139 > 0.01F) {
               float amount147 = amount142 * (0.35F + 0.6499999F * amount139);
               canvas8.b(
                  (amount143 - amount147) * amount136,
                  (amount144 - amount147) * amount136,
                  2.0F * amount147 * amount136,
                  2.0F * amount147 * amount136,
                  amount147 * amount136,
                  ThemeColors.w(Math.round(140.0F * amount139 * amount146)),
                  12.0F
               );
               canvas8.a(amount143 * amount136, amount144 * amount136, amount147 * amount136, Canvas.a(ThemeColors.ws, amount139 * amount146), Canvas.a(ThemeColors.jh, amount139 * amount146), 70);
            }

            canvas8.a((amount143 - amount142 * 0.32000002F) * amount136, (amount144 - amount142 * 0.4F) * amount136, amount142 * 0.38000003F * amount136, Canvas.a(788529151, amount146), 16777215, 0);
            float amount148 = 20.0F * amount136;
            int value19 = ThemeColors.a(-252447239, -267776748, amount139);
            canvas8.a(this.a.icon(), amount143 * amount136 - amount148 / 2.0F, amount144 * amount136 - amount148 / 2.0F, amount148, Canvas.a(value19, amount146));
            if (ShadeScreen.this.bf) {
               float amount149 = this.e();
               float amount150 = this.bn();
               float amount151 = 8.5F;
               canvas8.a(amount149 * amount136, amount150 * amount136, amount151 * amount136, -14012614, -15328734, 60);
               canvas8.a(Icon.MINUS, (amount149 - 6.0F) * amount136, (amount150 - 6.0F) * amount136, 12.0F * amount136, -30059);
            }
         } finally {
            if (enabled13) {
               matrices3.popMatrix();
            }
         }

         String text24 = this.a.allowed().getAsBoolean() ? (String)this.a.name().get() : (String)this.a.why().get();
         int value20 = Canvas.a(amount139 > 0.5F ? -788999 : ThemeColors.ua, Math.max(0.55F, amount137));
         this.a(canvas8, text24, amount143 * amount136, (this.bounds.nt + 46.0F + 12.0F) * amount136, 72.0F * amount136, value20);
      }

      @Override
      protected void a(UiContext uiContext13) {
         this.e.a(uiContext13, this.b, 23.0F);
      }

      Entry11(QuickPanelActions.Action action5, int value21) {
         this.z = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
         this.ar = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
         this.v = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
         this.e = new FocusRing();
         this.b = new Bounds();
         this.t = action5.id();
         this.a = action5;
         this.sf = value21;
         this.c(true);
      }

      @Override
      public boolean e(int value22, int value23) {
         if (value22 != 32 && value22 != 257 && value22 != 335) {
            return false;
         }

         if (ShadeScreen.this.bf) {
            ShadeScreen.this.y(this.t);
         } else {
            this.cs();
         }

         return true;
      }

      @Override
      public void a(LayoutMetrics layoutMetrics13, boolean enabled14) {
         if (!ShadeScreen.this.bf) {
            if (enabled14) {
               this.cs();
            }
         } else {
            if (this.bh && enabled14) {
               UiFeedback.a(UiFeedback.State.COLLAPSE);
               ShadeScreen.this.y(this.t);
            } else if (this.p && (Math.abs(this.mq) > 4.0F || Math.abs(this.pc) > 4.0F)) {
               float amount152 = this.bounds.b() + this.mq;
               float amount153 = this.bounds.r() + this.pc;

               for (Element element15 : ShadeScreen.this.a.children()) {
                  if (element15 instanceof ShadeScreen.Entry11 entry112 && entry112 != this && entry112.bounds.b(amount152, amount153)) {
                     UiFeedback.a(UiFeedback.State.SNAP);
                     ShadeScreen.this.e(this.t, entry112.t);
                     break;
                  }
               }
            }

            this.p = this.bh = false;
            this.mq = this.pc = 0.0F;
         }
      }
   }

   private static final class Entry12 extends Element {
      private final SpringAnimation h = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      private final DoubleConsumer a_recovered1;
      private boolean gv;
      private final SpringAnimation c_recovered1 = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      private boolean ba;
      private final BooleanSupplier a_recovered2;
      private final FocusRing a_recovered3 = new FocusRing();
      private final DoubleSupplier a_recovered4;
      private final Runnable c_recovered2;
      private final Icon b;
      private final Supplier a_recovered5;

      Entry12(Icon icon4, Supplier supplier4, DoubleSupplier doubleSupplier, DoubleConsumer doubleConsumer, Runnable runnable2, BooleanSupplier booleanSupplier) {
         this.b = icon4;
         this.a_recovered5 = supplier4;
         this.a_recovered4 = doubleSupplier;
         this.a_recovered1 = doubleConsumer;
         this.c_recovered2 = runnable2;
         this.a_recovered2 = booleanSupplier;
         this.c(true);
      }

      @Override
      public void a_method58(LayoutMetrics layoutMetrics14) {
         if (this.gv) {
            this.c(layoutMetrics14.po);
         }
      }

      @Override
      public boolean a(LayoutMetrics layoutMetrics15, float amount154) {
         this.f(amount154 > 0.0F ? 0.05F : -0.050000004F);
         return true;
      }

      private void c(float amount155) {
         float amount156 = 1.0F - (amount155 - this.bounds.nt - 8.0F) / Math.max(1.0F, this.bounds.mj - 16.0F);
         this.a_recovered1.accept(ShadeScreen.k(amount156));
      }

      @Override
      protected void e(UiContext uiContext14) {
         Canvas canvas9 = uiContext14.a;
         float amount157 = uiContext14.gr;
         float amount158 = this.a_recovered2.getAsBoolean() ? 1.0F : 0.4F;
         float amount159 = ShadeScreen.k(this.c_recovered1.eg);
         float amount160 = this.bounds.tx * amount157;
         float amount161 = this.bounds.nt * amount157;
         float amount162 = this.bounds.qu * amount157;
         float amount163 = this.bounds.mj * amount157;
         float amount164 = amount162 / 2.0F;
         canvas9.a(
            amount160, amount161, amount162, amount163, amount164, Canvas.a(ThemeColors.a(620756991, 872415231, amount159), amount158), Canvas.a(ThemeColors.a(268435455, 452984831, amount159), amount158), 36, false
         );
         float amount165 = Math.max(0.0F, Math.min(1.0199999F, this.h.eg));
         float amount166 = amount163 * amount165;
         if (amount166 > 0.5F) {
            canvas9.b(amount160, amount161 + amount163 - amount166, amount162, amount166, amount164, ThemeColors.w(Math.round(89.0F * amount158)), 10.0F);
            canvas9.b(amount160, amount161 + amount163 - amount166, amount162, amount166);

            try {
               canvas9.a(amount160, amount161, amount162, amount163, amount164, Canvas.a(ThemeColors.ws, amount158), Canvas.a(ThemeColors.jh, amount158), 60, false);
            } finally {
               canvas9.bm();
            }

            float amount167 = amount161 + amount163 - amount166;
            float amount168 = Math.max(
               4.0F * amount157,
               amount164
                  - (float)Math.sqrt(
                     Math.max(
                        0.0F, amount164 * amount164 - Math.max(0.0F, amount164 - Math.min(amount166, amount163 - amount166)) * Math.max(0.0F, amount164 - Math.min(amount166, amount163 - amount166))
                     )
                  )
            );
            if (amount166 > 3.0F * amount157 && amount166 < amount163 - 2.0F * amount157) {
               canvas9.a(
                  amount160 + amount168,
                  amount167,
                  Math.max(1.0F, amount162 - 2.0F * amount168),
                  1.6F * amount157,
                  0.8F * amount157,
                  Canvas.a(-855638017, amount158),
                  Canvas.a(1728053247, amount158),
                  0,
                  false
               );
            }
         }

         float amount169 = 18.0F * amount157;
         float amount170 = amount161 + amount163 - 14.0F * amount157 - amount169;
         boolean enabled15 = amount166 > amount161 + amount163 - (amount170 + amount169 * 0.5F);
         canvas9.a(this.b, amount160 + amount162 / 2.0F - amount169 / 2.0F, amount170, amount169, Canvas.a(enabled15 ? -267776748 : -420219399, amount158));
         if (amount159 > 0.02F) {
            String text25 = Math.round(this.a_recovered4.getAsDouble() * 100.0) + "%";
            float amount171 = amount161 + 14.0F * amount157;
            float amount172 = canvas9.b(ShadeScreen.en, text25);
            boolean enabled16 = amount166 > amount163 - 22.0F * amount157;
            canvas9.a(ShadeScreen.en, text25, amount160 + amount162 / 2.0F - amount172 / 2.0F, canvas9.a(ShadeScreen.en, amount171), Canvas.a(enabled16 ? -267776748 : -788999, amount159 * amount158));
         }
      }

      private void f(float amount173) {
         if (this.a_recovered2.getAsBoolean()) {
            this.a_recovered1.accept(ShadeScreen.k((float)this.a_recovered4.getAsDouble() + amount173));
            UiFeedback.a(UiFeedback.State.SLIDER_TICK);
            this.c_recovered2.run();
         }
      }

      @Override
      protected void a(UiContext uiContext15) {
         this.a_recovered3.a(uiContext15, this.bounds, 23.0F);
      }

      @Override
      public void a(LayoutMetrics layoutMetrics16, boolean enabled17) {
         this.gv = false;
         this.c_recovered2.run();
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics17) {
         if (layoutMetrics17.ey == 0 && this.a_recovered2.getAsBoolean()) {
            this.gv = true;
            this.c(layoutMetrics17.po);
            UiFeedback.a(UiFeedback.State.SLIDER_TICK);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public String ci() {
         return (String)this.a_recovered5.get() + " — " + Math.round(this.a_recovered4.getAsDouble() * 100.0) + " %";
      }

      @Override
      public boolean e(int value24, int value25) {
         if (value24 != 265 && value24 != 262) {
            if (value24 != 264 && value24 != 263) {
               return false;
            }

            this.f(-0.050000004F);
         } else {
            this.f(0.05F);
         }

         return true;
      }

      @Override
      protected void a(float amount174, float amount175, float[] values12) {
         values12[0] = 46.0F;
         values12[1] = 158.0F;
      }

      @Override
      public void p_method191(float amount176) {
         float amount177 = (float)this.a_recovered4.getAsDouble();
         if (!this.ba) {
            this.ba = true;
            this.h.a_method1(amount177);
         }

         this.h.c(amount177);
         this.c_recovered1.c(!this.bc_method55() && !this.gv && !this.m_method54() ? 0.0F : 1.0F);
         this.h.s(amount176);
         this.c_recovered1.s(amount176);
         this.a_recovered3.b(amount176, this.ei());
         super.p_method191(amount176);
      }
   }

   private static final class Entry13 extends Element {
      private float[] j;
      private float[] n;
      private float[] ae;
      private float[] bt;
      private final float[] cn = new float[4];
      private int tz;

      @Override
      public void a(LayoutMetrics layoutMetrics18, boolean enabled18) {
         if (enabled18) {
            float amount178 = layoutMetrics18.bm * Canvas.j();
            float amount179 = layoutMetrics18.po * Canvas.j();
            if (a(this.bt, amount178, amount179)) {
               MediaSession.x("P");
            } else if (a(this.j, amount178, amount179)) {
               MediaSession.x("N");
            } else if (a(this.ae, amount178, amount179)) {
               MediaSession.x("B");
            } else {
               if (this.n == null
                  || this.tz <= 0
                  || !(amount178 >= this.n[0])
                  || !(amount178 <= this.n[0] + this.n[2])
                  || !(Math.abs(amount179 - (this.n[1] + this.n[3] / 2.0F)) < 8.0F * Canvas.j())) {
                  return;
               }

               float amount180 = ShadeScreen.k((amount178 - this.n[0]) / this.n[2]);
               MediaSession.x("S " + Math.round(amount180 * this.tz));
            }

            UiFeedback.a(UiFeedback.State.PRESS);
         }
      }

      private static boolean a(float @Nullable [] values13, float amount181, float amount182) {
         return values13 != null && amount181 >= values13[0] && amount181 <= values13[0] + values13[2] && amount182 >= values13[1] && amount182 <= values13[1] + values13[3];
      }

      @Override
      protected void e(UiContext uiContext16) {
         Canvas canvas10 = uiContext16.a;
         float amount183 = uiContext16.gr;
         float amount184 = this.bounds.tx * amount183;
         float amount185 = this.bounds.nt * amount183;
         float amount186 = this.bounds.qu * amount183;
         float amount187 = this.bounds.mj * amount183;
         float amount188 = Canvas.sa;
         MediaSession.Data data5 = IslandFeature.b();
         int[] values14 = data5 == null ? null : AlbumCover.a_method199(data5.bj());
         int value26 = values14 != null ? values14[0] : ThemeColors.nh;
         canvas10.a(
            amount184,
            amount185,
            amount186,
            amount187,
            16.0F * amount183,
            Canvas.a(ThemeColors.a(486539263, value26 & 16777215 | 469762048, values14 != null ? 0.6F : 0.0F), 1.0F),
            184549375,
            30,
            false
         );
         this.ae = this.bt = this.j = this.n = null;
         if (data5 == null) {
            int value27 = IslandFeature.bb();
            String text26 = Translations.y(value27 == 1 ? "qjangle.shade.player_off" : (value27 == 2 ? "qjangle.shade.hidden" : "qjangle.shade.nothing"));
            String text27 = Translations.y(
               value27 == 1 ? "qjangle.shade.player_off_hint" : (value27 == 2 ? "qjangle.shade.hidden_hint" : "qjangle.shade.nothing_hint")
            );
            float amount189 = 26.0F * amount183;
            float amount190 = amount184 + amount186 / 2.0F;
            float amount191 = amount185 + amount187 * 0.33999997F;
            canvas10.b(amount190 - amount189, amount191 - amount189, 2.0F * amount189, 2.0F * amount189, amount189, ThemeColors.w(38), 12.0F);
            canvas10.a(Icon.NOTE, amount190 - amount189 / 2.0F, amount191 - amount189 / 2.0F, amount189, -1712065031);
            String text28 = ShadeScreen.d(canvas10, ShadeScreen.cb_recovered2, text26, amount186 - 20.0F * amount183);
            canvas10.a(ShadeScreen.cb_recovered2, text28, amount190 - canvas10.b(ShadeScreen.cb_recovered2, text28) / 2.0F, canvas10.a(ShadeScreen.cb_recovered2, amount185 + amount187 * 0.6F), -788999);
            a(canvas10, text27, amount190, amount185 + amount187 * 0.6F + 17.0F * amount183, amount186 - 22.0F * amount183);
         } else {
            float amount192 = 12.0F * amount183;
            float amount193 = 52.0F * amount183;
            float amount194 = amount184 + amount192 + amount193 / 2.0F;
            float amount195 = amount185 + amount192 + amount193 / 2.0F;
            canvas10.b(
               amount184 + amount192 + 4.0F * amount183,
               amount185 + amount192 + 4.0F * amount183,
               amount193 - 8.0F * amount183,
               amount193 - 8.0F * amount183,
               amount193 * 0.3F,
               Canvas.a(value26 & 16777215 | 1929379840, amount188),
               12.0F
            );
            TextureSetup textureSetup = AlbumCover.a_method198(data5.bj());
            if (textureSetup != null) {
               IslandFeature.a(canvas10, textureSetup, amount194, amount195, amount193 / 2.0F, amount188, data5.playing());
            } else {
               canvas10.a(amount194, amount195, amount193 / 2.0F, ThemeColors.a(value26, -1, 0.25F), ThemeColors.a(value26, -16118766, 0.45F), 70);
               float amount196 = amount193 * 0.42F;
               canvas10.a(Icon.NOTE, amount194 - amount196 / 2.0F, amount195 - amount196 / 2.0F, amount196, -419430401);
            }

            double amount197 = System.nanoTime() / 1.0E9;
            float amount198 = amount184 + amount192 + amount193 + 10.0F * amount183;
            float amount199 = 4.0F * amount183;
            float amount200 = 4.0F * amount183;

            for (int index8 = 0; index8 < this.cn.length; index8++) {
               float amount201 = data5.playing()
                  ? 0.2F
                     + 0.8F
                        * (float)Math.abs(
                           Math.sin(amount197 * (2.0 + index8 * 0.6999999999999998) + index8 * 1.8999999999999997)
                              * Math.sin(amount197 * (0.7999999999999999 + index8 * 0.33000000000000007))
                        )
                  : 0.12F;
               this.cn[index8] = this.cn[index8] + (amount201 - this.cn[index8]) * 0.2F;
               float amount202 = (6.0F + 30.0F * this.cn[index8]) * amount183;
               float amount203 = amount198 + index8 * (amount199 + amount200);
               if (amount203 + amount199 > amount184 + amount186 - amount192) {
                  break;
               }

               int value28 = values14 != null ? values14[index8 % values14.length] : ThemeColors.ws;
               canvas10.a(amount203, amount195 + 18.0F * amount183 - amount202, amount199, amount202, amount199 / 2.0F, value28, ThemeColors.a(value28, -16777216, 0.3F), 0, false);
            }

            float amount204 = amount184 + amount192;
            float amount205 = amount186 - 2.0F * amount192;
            canvas10.a(ShadeScreen.dl, ShadeScreen.d(canvas10, ShadeScreen.dl, data5.title(), amount205), amount204, canvas10.a(ShadeScreen.dl, amount185 + 78.0F * amount183), -788999);
            if (!data5.artist().isEmpty()) {
               canvas10.a(ShadeScreen.aa, ShadeScreen.d(canvas10, ShadeScreen.aa, data5.artist(), amount205), amount204, canvas10.a(ShadeScreen.aa, amount185 + 94.0F * amount183), ThemeColors.ua);
            }

            int value29 = data5.length();
            float amount206 = data5.position() + (data5.playing() ? (float)(System.nanoTime() - data5.seenAt()) / 1.0E9F : 0.0F);
            if (value29 > 0) {
               amount206 = Math.min(amount206, value29);
            }

            float amount207 = amount185 + 109.0F * amount183;
            float amount208 = 3.5F * amount183;
            float amount209 = amount204;
            float amount210 = amount205;
            canvas10.a(amount209, amount207 - amount208 / 2.0F, amount210, amount208, amount208 / 2.0F, 704643071, 536870911, 0, false);
            float amount211 = value29 > 0 ? ShadeScreen.k(amount206 / value29) : 0.0F;
            if (amount211 > 0.0F) {
               canvas10.a(amount209, amount207 - amount208 / 2.0F, Math.max(amount208, amount210 * amount211), amount208, amount208 / 2.0F, ThemeColors.a(value26, -1, 0.25F), value26, 0, false);
               canvas10.a(amount209 + amount210 * amount211, amount207, 4.0F * amount183, -1, -1643276, 40);
            }

            this.n = new float[]{amount209, amount207 - amount208 / 2.0F, amount210, amount208};
            this.tz = value29;
            String text29 = IslandFeature.g((long)(amount206 * 1000.0F) - 999L);
            String text30 = value29 > 0 ? IslandFeature.g(value29 * 1000L - 999L) : "—";
            float amount212 = amount207 + 11.0F * amount183;
            canvas10.a(ShadeScreen.bm, text29, amount209, canvas10.a(ShadeScreen.bm, amount212), -1712065031);
            canvas10.a(ShadeScreen.bm, text30, amount209 + amount210 - canvas10.b(ShadeScreen.bm, text30), canvas10.a(ShadeScreen.bm, amount212), -1712065031);
            float amount213 = amount185 + amount187 - 18.0F * amount183;
            float amount214 = 11.0F * amount183;
            float amount215 = amount184 + amount186 / 2.0F;
            this.ae = IslandFeature.a(canvas10, amount215 - 2.0F * amount214 - 10.0F * amount183, amount213, amount214, 0, false, amount188, amount183, value26);
            this.bt = IslandFeature.a(canvas10, amount215, amount213, amount214 + 2.0F * amount183, data5.playing() ? 2 : 1, true, amount188, amount183, value26);
            this.j = IslandFeature.a(canvas10, amount215 + 2.0F * amount214 + 10.0F * amount183, amount213, amount214, 3, false, amount188, amount183, value26);
         }
      }

      @Override
      protected void a(float amount216, float amount217, float[] values15) {
         values15[0] = 140.0F;
         values15[1] = 158.0F;
      }

      private static void a(Canvas canvas11, String text31, float amount218, float amount219, float amount220) {
         if (canvas11.b(ShadeScreen.aj, text31) <= amount220) {
            canvas11.a(ShadeScreen.aj, text31, amount218 - canvas11.b(ShadeScreen.aj, text31) / 2.0F, canvas11.a(ShadeScreen.aj, amount219), ThemeColors.na);
         } else {
            int value30 = -1;

            for (int index9 = 0; index9 < text31.length(); index9++) {
               if (text31.charAt(index9) == ' ' && canvas11.b(ShadeScreen.aj, text31.substring(0, index9)) <= amount220) {
                  value30 = index9;
               }
            }

            String text32 = value30 > 0 ? text31.substring(0, value30) : ShadeScreen.d(canvas11, ShadeScreen.aj, text31, amount220);
            String text33 = value30 > 0 ? ShadeScreen.d(canvas11, ShadeScreen.aj, text31.substring(value30 + 1), amount220) : "";
            canvas11.a(ShadeScreen.aj, text32, amount218 - canvas11.b(ShadeScreen.aj, text32) / 2.0F, canvas11.a(ShadeScreen.aj, amount219), ThemeColors.na);
            if (!text33.isEmpty()) {
               canvas11.a(ShadeScreen.aj, text33, amount218 - canvas11.b(ShadeScreen.aj, text33) / 2.0F, canvas11.a(ShadeScreen.aj, amount219 + 14.0F * Canvas.j()), ThemeColors.na);
            }
         }
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics19) {
         return layoutMetrics19.ey == 0;
      }
   }
}
