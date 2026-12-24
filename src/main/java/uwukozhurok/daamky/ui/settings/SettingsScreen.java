package uwukozhurok.daamky.ui.settings;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import uwukozhurok.daamky.menu.SpaceBackground;
import uwukozhurok.daamky.menu.MainMenuFeature;
import uwukozhurok.daamky.menu.CharacterPreview;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.KeyNames;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.ui.common.TextureCache;
import uwukozhurok.daamky.ui.common.UiActions;
import uwukozhurok.daamky.ui.common.SelectionControl;
import uwukozhurok.daamky.ui.common.FeatureCardRenderer;
import uwukozhurok.daamky.hud.editor.HudEditorScreen;
import uwukozhurok.daamky.ui.controls.ToggleControl;
import uwukozhurok.daamky.ui.controls.PanelControl;
import uwukozhurok.daamky.ui.controls.SliderControl;
import uwukozhurok.daamky.ui.controls.ChoiceControl;
import uwukozhurok.daamky.ui.controls.ButtonControl;
import uwukozhurok.daamky.ui.controls.TextControl;
import uwukozhurok.daamky.ui.controls.KeybindControl;
import uwukozhurok.daamky.ui.controls.TextInputControl;
import uwukozhurok.daamky.ui.controls.ColorControl;
import uwukozhurok.daamky.ui.controls.ValueControl;
import uwukozhurok.daamky.ui.controls.SpacerControl;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.Setting;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.LogoTexture;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.render.geometry.ColorProvider;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.AnimatedSection;
import uwukozhurok.daamky.ui.layout.FlexLayout;
import uwukozhurok.daamky.ui.layout.UiInput;
import uwukozhurok.daamky.ui.layout.ScrollContainer;
import uwukozhurok.daamky.ui.layout.SplitLayout;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.ElementStyle;
import uwukozhurok.daamky.ui.layout.TextMetrics;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.ui.layout.FocusRing;
import uwukozhurok.daamky.ui.layout.GridLayout;
import uwukozhurok.daamky.ui.layout.SizeSpec;
import uwukozhurok.daamky.ui.layout.UiScreen;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;
import uwukozhurok.daamky.ui.layout.HitTest;
import uwukozhurok.daamky.ui.navigation.ScreenRouter;
import uwukozhurok.daamky.cosmetics.wardrobe.WardrobeScreen;
import uwukozhurok.daamky.performance.BudgetFeature;
import uwukozhurok.daamky.performance.QualitySettings;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.system.ThemeFeature;
import uwukozhurok.daamky.commands.CommandActions;
import uwukozhurok.daamky.commands.CommandParser;

public final class SettingsScreen extends UiScreen {
   private static final FontStyle a_recovered1 = new FontStyle(FontFace.UNBOUNDED_800, 16.0F, -0.010000001F, false);
   private static final FontStyle ax = FontStyle.a(FontFace.GOLOS_500, 14.0F);
   private static final FontStyle RAIL_LABEL = FontStyle.a(FontFace.GOLOS_500, 15.5F);
   private static final FontStyle RAIL_COUNT = FontStyle.a(FontFace.GOLOS_700, 12.0F);
   private static final float RAIL_ROW_HEIGHT = 53.0F;
   private static final FontStyle b_recovered1 = FontStyle.a(FontFace.GOLOS_700, 11.0F);
   private static final FontStyle el = new FontStyle(FontFace.UNBOUNDED_800, 22.0F, -0.010000001F, false);
   private static final FontStyle by = FontStyle.a(FontFace.GOLOS_400, 13.0F);
   private static final FontStyle s_recovered1 = FontStyle.a(FontFace.GOLOS_700, 15.0F);
   private static final FontStyle f = FontStyle.a(FontFace.GOLOS_400, 12.5F);
   private static final FontStyle dw = FontStyle.a(FontFace.GOLOS_500, 13.5F);
   private static final FontStyle bx = FontStyle.a(FontFace.GOLOS_400, 12.5F);
   private final @Nullable Screen d;
   private FeatureCategory e = FeatureCategory.MISC;
   private int qs;
   private static final Map o = new EnumMap<>(FeatureCategory.class);
   private static final Map<FeatureCategory, Integer> an = new EnumMap<>(FeatureCategory.class);
   private @Nullable Float a_recovered2;
   private final List<SettingsScreen.Entry2> h_recovered1 = new ArrayList();
   private Element g;
   private ScrollContainer b_recovered2;
   private @Nullable Element h_recovered2;
   private @Nullable TextInputControl a_recovered3;
   private String q = "";
   private boolean ae_recovered1;
   private @Nullable String ew_recovered1;
   private int xi;
   private CommandParser.@Nullable Data3 a_recovered4;
   private final List u = new ArrayList();
   private CommandActions.@Nullable Region a_recovered5;
   private @Nullable Element i_recovered1;
   private @Nullable String n;
   private @Nullable String dg;
   private boolean df;
   private static final float se = 0.25999996F;
   private @Nullable String a_recovered6;
   private boolean gh;
   private boolean bw;
   // Only explicitly expanded cards mount their settings controls.
   private static final Set<String> s_recovered3 = new HashSet<>();
   private final Map<String, List<Setting>> settingsByFeature = new HashMap<>();
   private final Map<String, Element> cardCache = new HashMap<>();
   private final Map<String, AnimatedSection> cachedSections = new HashMap<>();
   private final Map<FeatureCategory, Integer> totalByCategory = new EnumMap<>(FeatureCategory.class);
   private final Map<FeatureCategory, Integer> enabledByCategory = new EnumMap<>(FeatureCategory.class);
   private List<Feature> snapshot = List.of();
   private long nextCounts;
   private long categoryChangedAt;
   private final UiActions.Handler a_recovered7;
   private @Nullable String fg;
   private static final FontStyle af = FontStyle.a(FontFace.GOLOS_400, 14.0F);
   private static final FontStyle j = FontStyle.a(FontFace.GOLOS_500, 13.0F);
   private static final FontStyle i_recovered2 = new FontStyle(FontFace.MONO_500, 12.5F, -0.020000001F, true);
   private static final FontStyle cl = new FontStyle(FontFace.UNBOUNDED_800, 30.0F, -0.010000001F, false);
   private final Map ag = new HashMap();
   private static final FontStyle bt = FontStyle.a(FontFace.GOLOS_700, 17.0F);
   private long ex;
   private static final float gk = 0.15999998F;
   private static final FontStyle cs = new FontStyle(FontFace.MONO_700, 14.0F, 0.0F, false);
   private boolean da;
   private boolean i_recovered3;
   private long ae_recovered2;
   private long ew_recovered2;
   private long am;
   private static final FontStyle ap = FontStyle.a(FontFace.GOLOS_400, 13.0F);

   public SettingsScreen(@Nullable Screen screen2) {
      this(screen2, Minecraft.getInstance().level == null ? FeatureCategory.MISC : FeatureCategory.RENDER);
   }

   public SettingsScreen(@Nullable Screen screen3, FeatureCategory featureCategory) {
      super(Component.literal("Daamky"));
      this.a_recovered7 = new UiActions.Handler() {
         @Override
         public void bb() {
            SettingsScreen.this.fc();
         }

         @Override
         public void u(@Nullable String text2) {
            SettingsScreen.this.g(text2);
         }

         @Override
         public void af() {
            SettingsScreen.this.cy();
         }

         @Override
         public void an(@Nullable String text3) {
            SettingsScreen.this.ew_recovered1 = text3;
         }

         @Override
         public Screen a() {
            return SettingsScreen.this;
         }

         @Override
         public void a(FeatureCategory featureCategory2) {
            SettingsScreen.this.b(featureCategory2);
         }

         @Override
         public void c(Feature feature2) {
            SettingsScreen.this.b(feature2);
         }

         @Override
         public @Nullable String ae() {
            return SettingsScreen.this.ew_recovered1;
         }
      };
      this.ex = System.nanoTime();
      this.d = screen3;
      this.e = featureCategory;
   }

   @Override
   protected int bm() {
      return RenderBudget.fz;
   }

   public static SettingsScreen a(@Nullable Screen screen4, String text4) {
      Feature feature3 = ClientRuntime.a_method249().b(text4);
      s_recovered3.add(text4);
      SettingsScreen settingsScreen = new SettingsScreen(screen4, feature3 == null ? FeatureCategory.RENDER : feature3.descriptor().c);
      settingsScreen.n = text4;
      return settingsScreen;
   }

   public @Nullable Screen b() {
      return this.d;
   }

   public FeatureCategory a_method120() {
      return this.e;
   }

   public ScrollContainer a_method121() {
      return this.b_recovered2;
   }

   @Override
   protected Element g() {
      Element element = new Element().a(FlexLayout.a(16.0F)).setPadding(20.0F, 24.0F);
      Element element2 = element.c(new Element().a(FlexLayout.b(0.0F).a(ElementStyle.Alignment.CENTER).a(FlexLayout.Alignment.CENTER)));
      element2.c(this.i_method123());
      Element element3 = element.c(new Element().a(SizeSpec.b).b(SizeSpec.b));
      Element navigation = element3.c(this.categoryRail());
      Element content = element3.c(this.c());
      Element character = element3.c(new SettingsScreen.Entry8());
      element3.a(new AtelierLayout(navigation, content, character));
      Element element4 = element.c(new Element().a(FlexLayout.b(0.0F).a(ElementStyle.Alignment.CENTER)));
      element4.c(new Element().b(SizeSpec.a(0.0F)).b(1.0F));
      PanelControl panelControl = (PanelControl)element4.c(PanelControl.a(GlassStyle.b, 999.0F));
      panelControl.a(FlexLayout.b(0.0F)).setPadding(9.0F, 18.0F);
      panelControl.c(new SpacerControl(() -> Translations.y("qjangle.atelier.hint"), bx, ThemeColors.ua));
      Element element5 = element4.c(new Element().a(FlexLayout.b(0.0F).a(FlexLayout.Alignment.END)).b(SizeSpec.a(0.0F)).b(1.0F));
      element5.c(new SettingsScreen.Entry9());
      this.b(this.e);
      return element;
   }

   private Element i_method123() {
      PanelControl panelControl2 = PanelControl.a(GlassStyle.b, 999.0F).a(ThemeColors.w(46), 14.0F);
      panelControl2.a(FlexLayout.b(4.0F).a(ElementStyle.Alignment.CENTER)).setPadding(6.0F, 8.0F);
      Element element6 = panelControl2.c(new Element().a(FlexLayout.b(8.0F).a(ElementStyle.Alignment.CENTER)).setPadding(0.0F, 10.0F));
      element6.c(new SettingsScreen.Entry10(18.0F));
      element6.c(SpacerControl.a("Daamky", a_recovered1, -788999));
      panelControl2.c(new Element().setSize(1.0F, 22.0F));
      SettingsScreen.Entry6 entry6 = (SettingsScreen.Entry6)panelControl2.c(new SettingsScreen.Entry6());
      entry6.a(FlexLayout.b(0.0F));
      ((TextInputControl)entry6.c(this.a_method122())).b(SizeSpec.a(250.0F));
      panelControl2.c(new Element().setSize(1.0F, 22.0F));
      panelControl2.c(this.j());
      return panelControl2;
   }

   private Element categoryRail() {
      Element rail = new Element() {
         @Override
         protected void e(UiContext context) {
            float scale = context.gr;
            float x = this.bounds.tx * scale;
            float y = this.bounds.nt * scale;
            float width = this.bounds.qu * scale;
            float height = this.bounds.mj * scale;
            if (width <= 0.0F || height <= 0.0F) return;
            int accent = 0xFF000000 | ThemeColors.nh & 0xFFFFFF;
            int top = ThemeColors.a(0xF02E3E53, accent, 0.17F);
            int bottom = ThemeColors.a(0xF0182435, accent, 0.10F);
            context.a.a(x, y, width, height, 17.0F * scale, top, bottom, 0, false);
            context.a.a(x, y, width, height, 17.0F * scale, scale, ThemeColors.w(90));
            // A narrow light-catching lip gives the rail depth using one small primitive.
            float inset = Math.min(15.0F * scale, width * 0.25F);
            if (height > 18.0F * scale) {
               context.a.a(x + inset, y + 1.0F * scale, width - inset * 2.0F, 1.5F * scale,
                  0.75F * scale, ThemeColors.j(170), ThemeColors.w(66), 0, false);
            }
         }
      }.a(FlexLayout.a(0.0F)).setPadding(10.0F, 6.0F);

      Element items = new CategoryTrack().a(FlexLayout.a(7.0F)).setPadding(2.0F, 3.0F);
      this.h_recovered1.clear();
      for (FeatureCategory category : FeatureCategory.values()) {
         if (category == FeatureCategory.SETTINGS) {
            // In a tall window Settings is anchored below the navigation group; on short
            // windows this spacer becomes zero and the whole list remains scrollable.
            items.c(new Element().a(SizeSpec.b).b(1.0F));
            items.c(new Element() {
               @Override
               protected void e(UiContext context) {
                  float scale = context.gr;
                  float inset = Math.min(9.0F, this.bounds.qu * 0.20F);
                  context.a.a((this.bounds.tx + inset) * scale, this.bounds.nt * scale,
                     (this.bounds.qu - inset * 2.0F) * scale, scale, 0.5F * scale,
                     ThemeColors.w(68), ThemeColors.w(32), 0, false);
               }
            }.a(SizeSpec.a(1.0F)).b(SizeSpec.b));
         }
         SettingsScreen.Entry2 entry = (SettingsScreen.Entry2)items.c(new SettingsScreen.Entry2(category));
         this.h_recovered1.add(entry);
      }
      rail.c(new ScrollContainer(items) {
         private float previousWidth = -1.0F;
         private float previousHeight = -1.0F;

         @Override
         protected void r_method50() {
            super.r_method50();
            if (previousWidth != this.bounds.qu || previousHeight != this.bounds.mj) {
               previousWidth = this.bounds.qu;
               previousHeight = this.bounds.mj;
               revealCurrentCategory();
            }
         }
      }).a(SizeSpec.b).b(SizeSpec.b);
      return rail;
   }

   private void revealCurrentCategory() {
      if (this.e.ordinal() < this.h_recovered1.size()) {
         Entry2 entry = this.h_recovered1.get(this.e.ordinal());
         if (entry.bounds.mj > 0.0F) entry.ex();
      }
   }

   private static Icon categoryIcon(FeatureCategory category) {
      return switch (category) {
         case COMBAT -> Icon.SWORD;
         case MOVEMENT -> Icon.BARS;
         case RENDER -> Icon.GLOBE;
         case PLAYER -> Icon.USER;
         case MISC -> Icon.WINDOW;
         case HVH -> Icon.CROSSHAIR;
         case COSMETICS -> Icon.HAT;
         case SETTINGS -> Icon.GEAR;
      };
   }

   private TextInputControl a_method122() {
      TextInputControl textInputControl = new TextInputControl(() -> Translations.y("qjangle.search.placeholder"), Icon.SEARCH, text5 -> {
         this.q = text5;
         this.xi = 0;
         this.ew_recovered1 = null;
         this.a_recovered5 = null;
         this.fc();
         if (this.b_recovered2 != null) {
            this.b_recovered2.c(0.0F, true);
         }
      });
      this.a_recovered3 = textInputControl;
      textInputControl.a(result -> {
         this.ae_recovered1 = result;
         if (this.q.isBlank()) {
            this.bw = true;
         }
      });
      return textInputControl;
   }

   private Element j() {
      return new SliderControl(
            () -> Translations.y("qjangle.atelier.language"),
            List.<java.util.function.Supplier<String>>of(() -> "RU", () -> "EN"),
            () -> Translations.cl() ? 0 : 1,
            value -> this.c(value == 0 ? Translations.Mode.RU : Translations.Mode.EN)
         )
         .a();
   }

   private Element c() {
      SettingsSidebar settingsSidebar = new SettingsSidebar(SettingsSidebar.Mode.SHEET, 20.0F);
      settingsSidebar.a(FlexLayout.a(14.0F)).setPadding(22.0F, 6.0F).a(SizeSpec.b);
      settingsSidebar.b(1.0F);
      settingsSidebar.a_recovered2.mg = 420.0F;
      Element element7 = settingsSidebar.c(new Element().a(FlexLayout.b(14.0F).a(ElementStyle.Alignment.CENTER)));
      element7.setPadding(0.0F, 16.0F);
      element7.c(new SettingsScreen.Entry7());
      Element element8 = element7.c(new Element().a(FlexLayout.a(4.0F)).b(1.0F));
      element8.c(
         new SpacerControl(
            () -> this.ej() ? Translations.y("qjangle.search.title") : Translations.y("qjangle.category." + this.e.name().toLowerCase(Locale.ROOT)), el, -788999
         )
      );
      element8.c(new SpacerControl(() -> this.ej() ? this.ep() : Translations.a("qjangle.atelier.count", e_method125(this.e), a(this.e)), by, ThemeColors.ua));
      List<java.util.function.Supplier<String>> items = List.of(
         () -> Translations.y("qjangle.atelier.filter.all"), () -> Translations.y("qjangle.atelier.filter.on"), () -> Translations.y("qjangle.atelier.filter.off")
      );
      this.h_recovered2 = element7.c(new SliderControl(() -> Translations.y("qjangle.atelier.filter"), items, () -> this.qs, value2 -> {
         this.qs = value2;
         an.put(this.e, value2);
         this.fc();
      }).a());
      this.i_recovered1 = settingsSidebar.c(new Element().a(FlexLayout.b(0.0F)));
      this.i_recovered1.setPadding(0.0F, 16.0F);
      this.g = new Element() {
         @Override
         public void c(UiContext context) {
            float previous = Canvas.sa;
            float t = ClientSettings.bc || categoryChangedAt == 0L ? 1.0F : Math.max(0.0F, Math.min(1.0F, (System.nanoTime() - categoryChangedAt) / 170_000_000.0F));
            float eased = t * t * (3.0F - 2.0F * t);
            Canvas.sa = previous * (0.50F + 0.50F * eased);
            try {
               super.c(context);
            } finally {
               Canvas.sa = previous;
            }
         }
      }.a(GridLayout.b(340.0F, 12.0F).stableColumns());
      this.g.setPadding(14.0F, 16.0F);
      this.b_recovered2 = (ScrollContainer)settingsSidebar.c(new ScrollContainer(this.g));
      this.b_recovered2.a(SizeSpec.b).b(SizeSpec.b);
      return settingsSidebar;
   }

   private void c(FeatureCategory featureCategory4) {
      if (featureCategory4 == FeatureCategory.COSMETICS && this.minecraft != null && this.minecraft.level != null) {
         this.ee();
      } else {
         if (this.e == featureCategory4 && !this.ej()) return;
         if (this.ej()) this.cy();
         this.b(featureCategory4);
      }
   }

   private void ee() {
      this.minecraft.setScreen(new WardrobeScreen(this));
   }

   private void b(FeatureCategory featureCategory5) {
      if (this.e != featureCategory5) {
         daamky.ua.api.module.impl.misc.ClientSounds.playSwitchCategorySound();
         this.categoryChangedAt = System.nanoTime();
      }

      this.e = featureCategory5;
      this.revealCurrentCategory();
      ScreenRouter.d(featureCategory5);
      this.qs = an.getOrDefault(featureCategory5, 0);
      this.fc();
      if (this.b_recovered2 != null) {
         this.b_recovered2.c(0.0F, true);
      }

      Float result2 = (Float)o.get(featureCategory5);
      this.a_recovered2 = result2 != null && result2 > 0.0F && this.n == null ? result2 : null;
   }

   private void rebuildIndex() {
      snapshot = new ArrayList<>(ClientRuntime.a_method249().b());
      settingsByFeature.clear();
      totalByCategory.clear();
      for (Feature feature : snapshot) {
         totalByCategory.merge(feature.descriptor().c, 1, Integer::sum);
      }
      for (Setting setting : ClientRuntime.a_method244().a()) {
         int first = setting.ce.indexOf('.');
         int end = first < 0 ? -1 : setting.ce.indexOf('.', first + 1);
         if (end > 0 && !setting.ce.endsWith(".enabled") && !ThemeFeature.isSecretSetting(setting.ce)) {
            settingsByFeature.computeIfAbsent(setting.ce.substring(0, end), id -> new ArrayList<>()).add(setting);
         }
      }
      refreshEnabledCounts();
   }

   private void refreshEnabledCounts() {
      enabledByCategory.clear();
      FeatureRegistry registry = ClientRuntime.a_method249();
      for (Feature feature : snapshot) {
         if (registry.l(feature.featureId())) enabledByCategory.merge(feature.descriptor().c, 1, Integer::sum);
      }
      nextCounts = System.nanoTime() + 200_000_000L;
   }

   private int e_method125(FeatureCategory category) {
      return totalByCategory.getOrDefault(category, 0);
   }

   private int a(FeatureCategory category) {
      return enabledByCategory.getOrDefault(category, 0);
   }

   private void fc() {
      if (this.g != null) {
         this.rebuildIndex();
         this.g.cl();
         this.ag.clear();
         this.u.clear();
         if (this.ej()) {
            if (this.a_recovered5 != null) {
               this.a_method129(this.a_recovered5);
            } else {
               this.fm();
            }
         } else {
            if (this.h_recovered2 != null) {
               this.h_recovered2.a(this.e != FeatureCategory.SETTINGS);
            }

            this.g.a(this.e == FeatureCategory.SETTINGS ? FlexLayout.a(10.0F) : GridLayout.b(340.0F, 12.0F).stableColumns());
            if (this.e == FeatureCategory.SETTINGS) {
               this.ae();

               for (Feature feature6 : snapshot) {
                  if (feature6.descriptor().c == FeatureCategory.SETTINGS && !feature6.featureId().equals("system.budget") && !feature6.featureId().equals("system.theme")) {
                     Element element9 = this.a_method127(feature6);
                     this.ag.put(feature6.featureId(), element9);
                     this.g.c(element9);
                  }
               }

               // Daamky: the live performance page is heavy, build it only on request.
               Element performance = this.g.c(new Element().a(FlexLayout.a(10.0F)));
               boolean[] shownOnce = new boolean[1];
               performance.c(new ButtonControl(() -> "Показать нагрузку", ButtonControl.Mode.PRIMARY, () -> {
                  if (!shownOnce[0]) {
                     shownOnce[0] = true;
                     PerformancePage.e(performance);
                  }
               }));
            } else {
               FeatureRegistry featureRegistry = ClientRuntime.a_method249();
               this.ae();

                ArrayList<Feature> byName = new ArrayList<>();
               for (Feature feature : snapshot) if (feature.descriptor().c == this.e) byName.add(feature);
               byName.sort((first, second) -> Translations.y("qjangle.feature." + first.featureId())
                  .compareToIgnoreCase(Translations.y("qjangle.feature." + second.featureId())));

               for (Feature feature7 : byName) {
                  if (feature7.descriptor().c == this.e) {
                     boolean enabled2 = featureRegistry.l(feature7.featureId());
                     if ((this.qs != 1 || enabled2) && (this.qs != 2 || !enabled2)) {
                        Element element10 = this.a_method127(feature7);
                        this.ag.put(feature7.featureId(), element10);
                        this.g.c(element10);
                     }
                  }
               }

               if (this.g.children().isEmpty()) {
                  SpacerControl spacerControl = (SpacerControl)this.g.c(new SpacerControl(() -> Translations.y("qjangle.atelier.empty"), by, ThemeColors.na));
                  spacerControl.setPadding(8.0F, 4.0F);
               }
            }
         }
      }
   }

   private void ae() {
      Element i_recovered12 = this.i_recovered1;
      if (i_recovered12 != null) {
         i_recovered12.cl();
         boolean enabled3 = this.minecraft != null && this.minecraft.level != null;
         String text6 = !enabled3 ? null : (this.e == FeatureCategory.COSMETICS ? "wardrobe" : (this.e == FeatureCategory.RENDER ? "hudedit" : null));
         i_recovered12.a(text6 != null);
         if (text6 != null) {
            SettingsSidebar settingsSidebar2 = (SettingsSidebar)i_recovered12.c(new SettingsSidebar(SettingsSidebar.Mode.BANNER, 14.0F));
            settingsSidebar2.a(FlexLayout.b(16.0F).a(ElementStyle.Alignment.CENTER)).setPadding(12.0F, 14.0F);
            settingsSidebar2.b(1.0F);
            settingsSidebar2.c(new SettingsScreen.Entry4(text6.equals("wardrobe") ? Icon.HAT : Icon.MONITOR));
            Element element11 = settingsSidebar2.c(new Element().a(FlexLayout.a(3.0F)).b(1.0F));
            element11.a_recovered2.dc = 1.0F;
            element11.a_recovered2.mg = 0.0F;
            element11.c(new SpacerControl(() -> Translations.y("qjangle." + text6 + ".banner"), s_recovered1, -788999));
            element11.c(new TextControl(() -> Translations.y("qjangle." + text6 + ".atelier"), f, ThemeColors.ua).a(2));
            Runnable runnable = text6.equals("wardrobe") ? this::ee : () -> this.minecraft.setScreen(new HudEditorScreen(this));
            ((ButtonControl)settingsSidebar2.c(
                  new ButtonControl(() -> Translations.y("qjangle." + text6 + ".open"), ButtonControl.Mode.PRIMARY, runnable)
                     .a(text6.equals("wardrobe") ? Icon.SPARK : Icon.MOVE)
                     .a()
               ))
               .a(40.0F);
         }
      }
   }

   private Element a_method127(Feature feature8) {
      String text7 = feature8.featureId();
      Element cached = cardCache.get(text7);
      if (cached != null) {
         AnimatedSection section = cachedSections.get(text7);
         if (section != null && section.isOpen() != s_recovered3.contains(text7)) section.setOpen(s_recovered3.contains(text7));
         return cached;
      }
      SettingsSidebar settingsSidebar3 = new SettingsSidebar(SettingsSidebar.Mode.CARD, 14.0F);
      settingsSidebar3.a(FlexLayout.a(12.0F)).setPadding(15.0F, 17.0F);
      settingsSidebar3.j = () -> this.s(text7);
      if (TextureCache.b_method234(feature8)) {
         ((SettingsScreen.Entry3)settingsSidebar3.c(new SettingsScreen.Entry3(feature8))).a(SizeSpec.a(104.0F));
      }

      Element element12 = settingsSidebar3.c(new Element().a(FlexLayout.b(12.0F).a(ElementStyle.Alignment.CENTER)));
      Element element13 = element12.c(new Element().a(FlexLayout.a(4.0F)).b(1.0F));
      element13.a_recovered2.dc = 1.0F;
      element13.a_recovered2.mg = 0.0F;
      Supplier supplier = () -> Translations.y("qjangle.feature." + text7);
      element13.c(new SpacerControl(supplier, s_recovered1, -788999));
      element13.c(new TextControl(() -> Translations.y("qjangle.feature." + text7 + ".desc"), f, ThemeColors.ua).a(3));
      if (!text7.equals("system.configs")) {
         element12.c(new ToggleControl(supplier, () -> ClientRuntime.a_method249().l(text7), result3 -> {
            ClientRuntime.a_method249().g(text7, result3);
            CommandParser.ad(text7);
         }));
      }

      if (text7.equals("system.configs")) {
         ConfigProfilesPage.a(settingsSidebar3, () -> this.bw = true);
         return settingsSidebar3;
      }

      List<Setting> ownSettings = settingsByFeature.getOrDefault(text7, List.of());
      int value5 = 0;
      for (Setting setting : ownSettings) if (supportsSetting(setting)) value5++;
      if (value5 == 0) {
         cardCache.put(text7, settingsSidebar3);
         return settingsSidebar3;
      }

      Element controls = new Element().a(FlexLayout.a(12.0F));
      List<Object[]> visibility = new ArrayList<>();
      AnimatedSection section = new AnimatedSection(controls, () -> {
         Setting previewSetting = TextureCache.a_method237(feature8);
         for (Setting setting : ownSettings) {
            Element control = setting == previewSetting && setting instanceof SettingTypes.EnumSetting enumSetting
               ? new SelectionControl(enumSetting, 92.0F, 8.0F) : a(setting);
            if (control == null) continue;
            if (setting instanceof SettingTypes.ActionSetting) {
               control.a(ElementStyle.Alignment.STRETCH);
               controls.c(control);
               control.a(setting.bq());
               visibility.add(new Object[]{control, setting});
               continue;
            }
            Element row = controls.c(new Element().a(new SplitLayout(12.0F, 8.0F)));
            row.c(new SpacerControl(() -> Translations.y(e(setting)), dw, -554437127));
            row.c(control);
            row.a(setting.bq());
            visibility.add(new Object[]{row, setting});
            if (setting instanceof SettingTypes.ColorChoiceSetting colorChoice) {
               Element custom = controls.c(new ValueControl(colorChoice::f, colorChoice::d));
               BooleanSupplier visible = () -> setting.bq() && colorChoice.dn();
               custom.a(visible.getAsBoolean());
               visibility.add(new Object[]{custom, visible});
            }
         }
      }, () -> UiActions.b(visibility), s_recovered3.contains(text7));
      SettingsScreen.Entry11 header = (SettingsScreen.Entry11)settingsSidebar3.c(new SettingsScreen.Entry11(text7, value5, section));
      settingsSidebar3.c(section);
      settingsSidebar3.l = header::gr;
      cardCache.put(text7, settingsSidebar3);
      cachedSections.put(text7, section);

      return settingsSidebar3;
   }

   private void c(Translations.Mode mode) {
      if (Translations.a() != mode) {
         Translations.d(mode);
         MainMenuFeature.b(mode);
         UiInput uiInput = this.c;
         if (uiInput != null) {
            uiInput.b.io();
         }

         this.fc();
      }
   }

   private boolean ej() {
      return !this.q.isBlank() || this.ae_recovered1;
   }

   private String ep() {
      CommandParser.Data3 a_recovered42 = this.a_recovered4;
      if (this.q.isBlank()) {
         return Translations.y("qjangle.search.recent");
      }

      if (a_recovered42 == null) {
         return "";
      }

      String text8 = Translations.a("qjangle.search.found", a_recovered42.hits().size());
      return a_recovered42.corrected() != null ? text8 + " · " + Translations.a("qjangle.search.fixed", this.q.trim(), a_recovered42.corrected()) : text8;
   }

   public CommandParser.@Nullable Data3 a(@Nullable String text9) {
      TextInputControl a_recovered32 = this.a_recovered3;
      if (a_recovered32 != null && text9 != null) {
         a_recovered32.as(text9);
      }

      return this.ej() ? this.a_recovered4 : null;
   }

   private void fm() {
      if (this.h_recovered2 != null) {
         this.h_recovered2.a(false);
      }

      if (this.i_recovered1 != null) {
         this.i_recovered1.a(false);
      }

      this.g.a(FlexLayout.a(8.0F));
      CommandParser.Data3 data3 = this.q.isBlank() ? CommandParser.a() : CommandParser.b(this.q);
      this.a_recovered4 = data3;
      if (data3.hits().isEmpty()) {
         SpacerControl spacerControl2 = (SpacerControl)this.g.c(new SpacerControl(() -> Translations.y("qjangle.search.nothing"), by, ThemeColors.na));
         spacerControl2.setPadding(8.0F, 4.0F);
      } else {
         this.xi = Math.max(0, Math.min(this.xi, data3.hits().size() - 1));

         for (int index = 0; index < data3.hits().size(); index++) {
            this.g.c(this.a((CommandParser.Data2)data3.hits().get(index), index));
         }
      }
   }

   private Element a(CommandParser.Data2 data2, int value6) {
      SettingsSidebar settingsSidebar4 = new SettingsSidebar(SettingsSidebar.Mode.CARD, 14.0F);
      settingsSidebar4.a(FlexLayout.b(14.0F).a(ElementStyle.Alignment.CENTER)).setPadding(11.0F, 16.0F);
      settingsSidebar4.cm = value6 == this.xi;
      settingsSidebar4.i = () -> this.a(data2, true);
      this.u.add(settingsSidebar4);
      CommandParser.Mode mode2 = data2.kind();
      Feature feature9 = data2.feature();
      Element element18 = settingsSidebar4.c(new Element().a(FlexLayout.a(3.0F)).b(1.0F));
      element18.a_recovered2.dc = 1.0F;
      element18.a_recovered2.mg = 0.0F;
      switch (mode2) {
         case ACTION:
            boolean enabled5 = "tip".equals(data2.action());
            String text10 = data2.action() + ":" + data2.argument();
            element18.c(new SpacerControl(() -> enabled5 ? Translations.y("qjangle.search.tip") : data2.text(), s_recovered1, enabled5 ? ThemeColors.ws : -788999));
            element18.c(
               new SpacerControl(
                  () -> enabled5 ? data2.text() : (text10.equals(this.ew_recovered1) ? Translations.y("qjangle.search.confirm") : Translations.y("qjangle.search.enter")),
                  f,
                  enabled5 ? ThemeColors.ua : (text10.equals(this.ew_recovered1) ? ThemeColors.kn : ThemeColors.na)
               )
            );
            break;
         case FEATURE:
            element18.c(new SettingsScreen.Entry5(data2.text(), data2.marks(), s_recovered1));
            element18.c(new SpacerControl(() -> Translations.y("qjangle.feature." + feature9.featureId() + ".desc"), f, ThemeColors.ua));
            settingsSidebar4.c(new SpacerControl(() -> Translations.y("qjangle.category." + feature9.descriptor().c.name().toLowerCase(Locale.ROOT)), by, ThemeColors.na));
            if (!feature9.featureId().equals("system.configs")) {
               String text11 = feature9.featureId();
               settingsSidebar4.c(new ToggleControl(() -> data2.text(), () -> ClientRuntime.a_method249().l(text11), result4 -> {
                  ClientRuntime.a_method249().g(text11, result4);
                  CommandParser.ad(text11);
               }));
            }
            break;
         case HELP:
            CommandActions.Region region = CommandActions.a(data2.argument());
            element18.c(new SettingsScreen.Entry5(data2.text(), data2.marks(), s_recovered1));
            if (region != null) {
               element18.c(new SpacerControl(() -> am(region.dg()), f, ThemeColors.ua));
            }

            settingsSidebar4.c(new SpacerControl(() -> Translations.y("qjangle.search.help"), by, ThemeColors.na));
            break;
         case SETTING:
            String text12 = CommandParser.b(feature9) + " › ";
            boolean[] values2 = new boolean[text12.length() + data2.marks().length];
            System.arraycopy(data2.marks(), 0, values2, text12.length(), data2.marks().length);
            element18.c(new SettingsScreen.Entry5(text12 + data2.text(), values2, dw));
            Setting setting4 = data2.setting();
            Element element19 = setting4 == null ? null : a(setting4);
            if (element19 != null) {
               settingsSidebar4.c(element19);
            }
      }

      return settingsSidebar4;
   }

   private void a(CommandParser.Data2 data22, boolean enabled6) {
      UiActions.a(data22, enabled6, this.a_recovered7);
   }

   public static SettingsScreen a(@Nullable Screen screen5, String text13, String text14) {
      SettingsScreen settingsScreen2 = new SettingsScreen(screen5, FeatureCategory.SETTINGS);
      settingsScreen2.dg = text13;
      settingsScreen2.fg = text14;
      return settingsScreen2;
   }

   public void g(@Nullable String text15) {
      this.a_recovered5 = CommandActions.a(text15);
      if (this.a_recovered5 != null) {
         UiFeedback.a(UiFeedback.State.EXPAND);
         this.fc();
         if (this.b_recovered2 != null) {
            this.b_recovered2.c(0.0F, true);
         }
      }
   }

   public @Nullable String ek() {
      return this.a_recovered5 != null && this.ej() ? this.a_recovered5.id() : null;
   }

   private static String am(String text16) {
      return UiActions.k_method276(text16);
   }

   private void a_method129(CommandActions.Region region2) {
      if (this.h_recovered2 != null) {
         this.h_recovered2.a(false);
      }

      if (this.i_recovered1 != null) {
         this.i_recovered1.a(false);
      }

      this.g.a(FlexLayout.a(10.0F));
      SettingsSidebar settingsSidebar5 = (SettingsSidebar)this.g.c(new SettingsSidebar(SettingsSidebar.Mode.CARD, 14.0F));
      settingsSidebar5.a(FlexLayout.a(14.0F)).setPadding(20.0F, 22.0F);
      Element element20 = settingsSidebar5.c(new Element().a(FlexLayout.b(14.0F).a(ElementStyle.Alignment.CENTER)));
      element20.c(new SettingsScreen.Entry4(Icon.SEARCH));
      Element element21 = element20.c(new Element().a(FlexLayout.a(4.0F)).b(1.0F));
      element21.c(new SpacerControl(() -> Translations.y("qjangle.search.help"), by, ThemeColors.na));
      element21.c(new SpacerControl(region2::s, s_recovered1, -788999));
      settingsSidebar5.c(new TextControl(region2::dg, af, -420219399));
      Element element22 = settingsSidebar5.c(new Element().a(FlexLayout.b(10.0F).a(ElementStyle.Alignment.CENTER)));
      if (region2.action() != null && this.q_method131(region2.action())) {
         ((ButtonControl)element22.c(new ButtonControl(region2::bx, ButtonControl.Mode.PRIMARY, () -> this.z(region2.action())).a(Icon.ARROW_RIGHT).a())).a(38.0F);
      }

      ((ButtonControl)element22.c(new ButtonControl(() -> Translations.y("qjangle.search.back"), ButtonControl.Mode.GHOST, () -> {
         this.a_recovered5 = null;
         this.fc();
      }).a())).a(38.0F);
   }

   private boolean q_method131(String text17) {
      return UiActions.m(text17);
   }

   private void z(String text18) {
      UiActions.a(text18, this.a_recovered7);
   }

   private static void a(SettingTypes.ColorChoiceSetting colorChoiceSetting2, Enum result5) {
      colorChoiceSetting2.a(result5);
   }

   private void b(Feature feature10) {
      this.cy();
      if (feature10.descriptor().c == FeatureCategory.COSMETICS && this.minecraft != null && this.minecraft.level != null) {
         this.ee();
      } else {
         s_recovered3.add(feature10.featureId());
         this.b(feature10.descriptor().c);
         this.n = feature10.featureId();
      }
   }

   private void cy() {
      TextInputControl a_recovered33 = this.a_recovered3;
      this.q = "";
      this.a_recovered5 = null;
      if (a_recovered33 != null && !a_recovered33.d().isEmpty()) {
         a_recovered33.as("");
      }
   }

   public static String e(Setting setting5) {
      return setting5 instanceof SettingTypes.KeybindSetting && setting5.ce.endsWith(".key") ? "qjangle.setting.key" : "qjangle.setting." + setting5.ce;
   }

   public static boolean supportsSetting(Setting setting) {
      if (ThemeFeature.isSecretSetting(setting.ce)) return false;
      return setting instanceof SettingTypes.KeybindSetting || setting instanceof SettingTypes.BooleanSetting
         || setting instanceof SettingTypes.FloatSetting || setting instanceof SettingTypes.ColorChoiceSetting
         || setting instanceof SettingTypes.ListSetting || setting instanceof SettingTypes.EnumSetting
         || setting instanceof SettingTypes.ActionSetting;
   }

   public static @Nullable Element a(Setting setting6) {
      if (ThemeFeature.isSecretSetting(setting6.ce)) return null;
      Supplier supplier2 = () -> Translations.y(e(setting6));
      if (setting6 instanceof SettingTypes.ActionSetting actionSetting) {
         return new ButtonControl(supplier2, ButtonControl.Mode.PRIMARY, actionSetting::press).a(32.0F);
      } else if (setting6 instanceof SettingTypes.KeybindSetting keybindSetting) {
         return new KeybindControl(supplier2, keybindSetting::a, keybindSetting::a_method80, KeyNames::f, -1);
      } else if (setting6 instanceof SettingTypes.BooleanSetting booleanSetting) {
         return new ToggleControl(supplier2, booleanSetting::a, booleanSetting::a_method80);
      } else if (setting6 instanceof SettingTypes.FloatSetting floatSetting) {
         boolean enabled7 = floatSetting.ul == 0.0F && floatSetting.r == 1.0F;
         Consumer consumer = setting6.ce.equals("system.theme.hue") ? result6 -> {
            floatSetting.a_method80(result6);
            ThemeFeature.ev();
         } : floatSetting::a_method80;
         ColorControl colorControl = new ColorControl(
            supplier2,
            floatSetting.ul,
            floatSetting.r,
            floatSetting.bl,
            (Float)floatSetting.b_recovered1,
            floatSetting::a,
            consumer::accept,
            amount -> floatSetting.d(amount) != null ? floatSetting.d(amount) : (enabled7 ? Math.round(amount * 100.0F) + " %" : String.format(Locale.ROOT, "%.2f", amount))
         );
         colorControl.b(SizeSpec.a(190.0F));
         return colorControl;
      } else if (setting6.ce.equals("system.theme.preset") && setting6 instanceof SettingTypes.EnumSetting enumSetting2) {
         Enum[] values3 = enumSetting2.options();
         ArrayList<java.util.function.Supplier<String>> items2 = new ArrayList();

         for (Enum result7 : values3) {
            items2.add(() -> Translations.y("qjangle.setting." + setting6.ce + "." + result7.name().toLowerCase(Locale.ROOT)));
         }

         return new ChoiceControl(supplier2, items2, value7 -> p(value7), () -> ((Enum)enumSetting2.a()).ordinal(), value8 -> enumSetting2.a_method80(values3[value8]));
      } else if (setting6 instanceof SettingTypes.ColorChoiceSetting colorChoiceSetting3) {
         Enum[] values4 = colorChoiceSetting3.b();
         int length2 = values4.length;
         ArrayList<java.util.function.Supplier<String>> items3 = new ArrayList();

         for (Enum result8 : values4) {
            items3.add(() -> Translations.y("qjangle.setting." + setting6.ce + "." + result8.name().toLowerCase(Locale.ROOT)));
         }

         items3.add(() -> Translations.y("qjangle.colour.custom"));
         return new ChoiceControl(
               supplier2,
               items3,
               value9 -> value9 < length2 ? ((ColorProvider)values4[value9]).aa() : (colorChoiceSetting3.dn() ? colorChoiceSetting3.f() : 16743112),
               () -> colorChoiceSetting3.dn() ? length2 : (colorChoiceSetting3.selectedColor() != null ? colorChoiceSetting3.selectedColor().ordinal() : 0),
               value10 -> {
                  if (value10 < length2) {
                     a(colorChoiceSetting3, values4[value10]);
                  } else {
                     colorChoiceSetting3.d(colorChoiceSetting3.dn() ? colorChoiceSetting3.f() : 16743112);
                  }
               }
            )
            .a();
      } else if (setting6 instanceof SettingTypes.EnumSetting enumSetting3 && enumSetting3.options().length > 0 && enumSetting3.options()[0] instanceof ColorProvider) {
         Enum[] values5 = enumSetting3.options();
         ArrayList<java.util.function.Supplier<String>> items4 = new ArrayList();

         for (Enum result9 : values5) {
            items4.add(() -> Translations.y("qjangle.setting." + setting6.ce + "." + result9.name().toLowerCase(Locale.ROOT)));
         }

         return new ChoiceControl(supplier2, items4, value11 -> ((ColorProvider)values5[value11]).aa(), () -> ((Enum)enumSetting3.a()).ordinal(), value12 -> enumSetting3.a_method80(values5[value12]));
      } else if (setting6 instanceof SettingTypes.ListSetting listSetting) {
         ArrayList<java.util.function.Supplier<String>> listItems = new ArrayList<>();

         for (String option : listSetting.options) {
            listItems.add(() -> option);
         }

         SliderControl listControl = new SliderControl(
            supplier2, listItems, () -> Math.max(0, listSetting.options.indexOf(listSetting.a())), index -> listSetting.a_method80(listSetting.options.get(index))
         );
         listControl.a(ElementStyle.Alignment.STRETCH);
         return listControl;
      } else if (!(setting6 instanceof SettingTypes.EnumSetting enumSetting4)) {
         return null;
      } else {
         Enum[] values6 = enumSetting4.options();
         ArrayList<java.util.function.Supplier<String>> items5 = new ArrayList();

         for (Enum result10 : values6) {
            items5.add(() -> Translations.y("qjangle.setting." + setting6.ce + "." + result10.name().toLowerCase(Locale.ROOT)));
         }

         SliderControl sliderControl = new SliderControl(supplier2, items5, () -> ((Enum)enumSetting4.a()).ordinal(), value13 -> enumSetting4.a_method80(values6[value13]));
         sliderControl.a(ElementStyle.Alignment.STRETCH);
         return sliderControl;
      }
   }

   private static int p(int value14) {
      ThemeFeature.Mode3 mode3 = ThemeFeature.Mode3.values()[value14];
      if (mode3 != ThemeFeature.Mode3.CUSTOM) {
         return mode3.qk;
      }

      Setting setting7 = ClientRuntime.a_method244().b("system.theme.hue");
      float amount2 = setting7 != null && setting7.a() instanceof Float result11 ? result11 : 190.0F;
      return ThemeColors.a(amount2 / 360.0F, 0.5199999F, 1.0F) & 16777215;
   }

   @Override
   public boolean keyPressed(KeyEvent input) {
      if (this.am != 0L) {
         return true;
      }

      if (this.a_recovered6 != null) {
         this.s(input.key());
         return true;
      }

      int value15 = this.g(input.modifiers());
      boolean enabled8 = input.key() == 47 && (value15 & 2) == 0;
      boolean enabled9 = (value15 & 2) != 0 && (input.key() == 70 || input.key() == 75);
      UiInput uiInput2 = this.c;
      TextInputControl a_recovered34 = this.a_recovered3;
      if ((enabled8 || enabled9) && uiInput2 != null && a_recovered34 != null && uiInput2.d() != a_recovered34) {
         uiInput2.a(a_recovered34, true);
         if (enabled8) {
            String text19 = GLFW.glfwGetKeyName(47, 0);
            a_recovered34.l(text19 != null && !text19.isEmpty() ? text19.codePointAt(0) : 47);
         }

         return true;
      } else {
         if ((this.g(input.modifiers()) & 2) != 0 && input.key() >= 49 && input.key() <= 57) {
            int value16 = input.key() - 49;
            if (value16 < FeatureCategory.values().length) {
               this.c(FeatureCategory.values()[value16]);
               UiInput uiInput3 = this.c;
               if (uiInput3 != null) {
                  uiInput3.a((Element)this.h_recovered1.get(value16), true);
               }

               return true;
            }
         }

         return super.keyPressed(input);
      }
   }

   @Override
   public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      RenderBudget.a(RenderBudget.fz, ProfilingStage.GUI_EXTRACT);

      try {
         if (this.minecraft.level != null) {
            ThemeFeature.Mode2 mode22 = ThemeFeature.a();
            if (mode22 != ThemeFeature.Mode2.WORLD) {
               new Canvas(context).d(this.o(), mode22 == ThemeFeature.Mode2.GLOW);
            }

            // The menu owns the surface. Avoid redrawing the entire HUD behind its cards.
            // Keep the background and interactive layer in distinct render strata.
            context.nextStratum();
            return;
         }

         RenderTarget framebuffer = this.minecraft.getMainRenderTarget();
         SpaceBackground.a(
            framebuffer.getColorTextureView(),
            framebuffer.width,
            framebuffer.height,
            SpaceBackground.ch(),
            0.0F,
            0.0F,
            0.0F,
            1.0F,
            0.7799999F,
            0.62F,
            0.044999998F,
            1.0F,
            0.0F,
            0.0F
         );
      } finally {
         RenderBudget.ht();
      }
   }

   public void x() {
      this.b(FeatureCategory.SETTINGS);
      UiInput uiInput4 = this.c;
      if (uiInput4 != null) {
         uiInput4.a((Element)this.h_recovered1.get(FeatureCategory.SETTINGS.ordinal()), false);
      }
   }

   @Override
   protected void a(GuiGraphics context2, Canvas canvas2, float amount3) {
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void render(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      if (System.nanoTime() >= this.nextCounts) this.refreshEnabledCounts();
      UiInput uiInput5 = this.c;
      if (this.bw && (uiInput5 == null || uiInput5.e() == null)) {
         this.bw = false;
         this.fc();
      }

      float amount4 = this.o();
      if (this.am != 0L && amount4 <= 0.002F) {
         this.minecraft.setScreen(this.d);
      } else {
         Canvas.sa = amount4;
         // Animate opacity only: geometry, scissor bounds and pointer coordinates stay aligned.
         try {
            super.render(context, mouseX, mouseY, deltaTicks);
         } finally {
            Canvas.sa = 1.0F;
         }

         Element element23 = this.n == null ? null : (Element)this.ag.get(this.n);
         if (element23 != null && this.b_recovered2 != null && element23.bounds.mj > 0.0F) {
            this.b_recovered2.c(element23.bounds.nt, element23.bounds.mj);
            this.n = null;
         }

         ScrollContainer b_recovered22 = this.b_recovered2;
         if (b_recovered22 != null && this.g != null && this.g.bounds.mj > 0.0F && !this.ej() && this.a_recovered5 == null) {
            Float a_recovered22 = this.a_recovered2;
            if (a_recovered22 != null) {
               if (b_recovered22.aq() >= a_recovered22 || this.g.bounds.mj > 0.0F && System.nanoTime() - this.ex > 600000000L) {
                  b_recovered22.c(a_recovered22, true);
                  this.a_recovered2 = null;
               }
            } else {
               o.put(this.e, b_recovered22.ag());
            }
         }

         this.renderCategoryTooltip(context, amount4);
         this.c(context);
      }
   }

   private void renderCategoryTooltip(GuiGraphics context, float opacity) {
      // Render outside the rail's clipping area. The normal expanded navigation needs no tooltip.
      if (this.a_recovered6 != null || this.am != 0L || this.c == null || !(this.c.a() instanceof Entry2 entry)
         || !entry.needsTooltip() || !TextMetrics.a_method38(ax)) return;
      Canvas canvas = new Canvas(context);
      float scale = canvas.d(1.0F);
      float[] bounds = HitTest.a_method47(entry);
      String label = entry.cf();
      float width = canvas.b(ax, label) + 22.0F * scale;
      float height = 29.0F * scale;
      float x = Math.max(2.0F, Math.min((bounds[0] + bounds[2] + 8.0F) * scale, canvas.r() - width - 2.0F));
      float y = Math.max(2.0F, Math.min((bounds[1] + bounds[3] * 0.5F) * scale - height * 0.5F,
         canvas.e() - height - 2.0F));
      context.nextStratum();
      float previous = Canvas.sa;
      Canvas.sa = opacity;
      try {
         canvas.a(x, y, width, height, 8.0F * scale, 0xF5263043, 0xF5172030, 0, false);
         canvas.a(x, y, width, height, 8.0F * scale, scale, ThemeColors.w(85));
         canvas.a(ax, label, x + 11.0F * scale, canvas.a(ax, y + height * 0.5F), 0xFFF3F6FB);
      } finally {
         Canvas.sa = previous;
      }
   }

   @Override
   protected void init() {
      super.init();
      this.am = 0L;
      this.ex = System.nanoTime();
      if (!this.gh) {
         this.gh = true;
         this.ex = System.nanoTime();
         UiFeedback.a(UiFeedback.State.OPEN);
      }

      if (this.minecraft.level != null && !this.i_recovered3) {
         this.df = this.minecraft.options.hideGui;
         this.minecraft.options.hideGui = true;
         this.i_recovered3 = true;
      }

      TextInputControl a_recovered35 = this.a_recovered3;
      if (this.dg != null && a_recovered35 != null) {
         a_recovered35.as(this.dg);
         UiInput uiInput6 = this.c;
         if (uiInput6 != null) {
            uiInput6.a(a_recovered35, false);
         }

         this.dg = null;
      }

      if (this.fg != null) {
         this.g(this.fg);
         this.fg = null;
      }
   }

   @Override
   public void removed() {
      if (this.c != null) this.c.resetInteraction();
      this.a_recovered6 = null;
      Canvas.sa = 1.0F;
      if (this.i_recovered3) {
         this.minecraft.options.hideGui = this.df;
         this.i_recovered3 = false;
      }

      super.removed();
   }

   private float o() {
      if (ClientSettings.bc) return this.am == 0L ? 1.0F : 0.0F;
      long timestamp = System.nanoTime();
      if (this.am != 0L) {
         float amount8 = Math.min(1.0F, (float)(timestamp - this.am) / 1.0E9F / 0.15999998F);
         return 1.0F - amount8 * amount8;
      } else {
         float amount9 = Math.min(1.0F, (float)(timestamp - this.ex) / 1.0E9F / 0.25999996F);
         return 1.0F - (1.0F - amount9) * (1.0F - amount9) * (1.0F - amount9);
      }
   }

   @Override
   public void onClose() {
      if (this.am == 0L) {
         this.am = System.nanoTime();
         UiFeedback.a(UiFeedback.State.CLOSE);
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      if (this.a_recovered6 != null) {
         this.s(256);
         return true;
      } else {
         return this.am != 0L || super.mouseClicked(click, doubled);
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      return this.a_recovered6 != null || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   @Override
   public boolean charTyped(CharacterEvent input) {
      return this.a_recovered6 == null && System.nanoTime() >= this.ew_recovered2 ? super.charTyped(input) : true;
   }

   private void s(String text20) {
      this.a_recovered6 = text20;
      this.ae_recovered2 = System.nanoTime();
      this.da = ClientRuntime.a_method249().a_method253(text20) == null;
      UiFeedback.a(this.da ? UiFeedback.State.ERROR : UiFeedback.State.EXPAND);
      this.p(this.da ? Translations.y("qjangle.atelier.bind.none") : Translations.y("qjangle.atelier.bind.press") + ". " + Translations.y("qjangle.feature." + text20));
   }

   private void s(int value17) {
      String a_recovered62 = this.a_recovered6;
      this.a_recovered6 = null;
      this.ew_recovered2 = System.nanoTime() + 150000000L;
      if (a_recovered62 != null && !this.da) {
         SettingTypes.KeybindSetting keybindSetting2 = ClientRuntime.a_method249().a_method253(a_recovered62);
         if (keybindSetting2 != null && value17 != 256) {
            boolean enabled10 = value17 == 259 || value17 == 261;
            keybindSetting2.a_method80(enabled10 ? -1 : value17);
            UiFeedback.a(UiFeedback.State.SUCCESS);
            this.p(Translations.a("qjangle.atelier.bind.set", Translations.y("qjangle.feature." + a_recovered62), KeyNames.f((Integer)keybindSetting2.a())));
         } else {
            UiFeedback.a(UiFeedback.State.COLLAPSE);
         }
      }
   }

   private void p(String text21) {
      UiInput uiInput7 = this.c;
      if (uiInput7 != null) {
         uiInput7.av(text21);
      }
   }

   public void ap(String text22) {
      this.s(text22);
   }

   public float @Nullable [] d(String text23) {
      Element element24 = (Element)this.ag.get(text23);
      if (element24 != null && !(element24.bounds.mj <= 0.0F)) {
         float amount10 = 0.0F;

         for (Element index2 = element24.k(); index2 != null; index2 = index2.k()) {
            amount10 += index2.cj();
         }

         return new float[]{element24.bounds.tx + 24.0F, element24.bounds.nt + 24.0F - amount10};
      } else {
         return null;
      }
   }

   public float al() {
      return this.b_recovered2 == null ? 0.0F : this.b_recovered2.ag();
   }

   public void b(float amount11) {
      if (this.b_recovered2 != null) {
         this.b_recovered2.c(amount11, true);
      }
   }

   public void e_method126(FeatureCategory featureCategory8) {
      this.b(featureCategory8);
   }

   public void q_method132(String text24) {
      this.n = text24;
   }

   public static boolean u_method133(String text25) {
      return s_recovered3.contains(text25);
   }

   public @Nullable String ax() {
      return this.a_recovered6;
   }

   private void c(GuiGraphics context3) {
      String a_recovered63 = this.a_recovered6;
      if (a_recovered63 != null) {
         float amount12 = (float)(System.nanoTime() - this.ae_recovered2) / 1.0E9F;
         if (this.da && amount12 > 1.6F) {
            this.a_recovered6 = null;
         } else {
            float amount13 = Math.min(1.0F, amount12 / 0.18F);
            amount13 = 1.0F - (1.0F - amount13) * (1.0F - amount13) * (1.0F - amount13);
            Canvas canvas3 = new Canvas(context3);
            float amount14 = canvas3.d(1.0F);
            float amount15 = canvas3.r();
            float amount16 = canvas3.e();
            float amount17 = amount15 / 2.0F;
            float amount18 = amount16 * 0.45F;
            canvas3.a(0.0F, 0.0F, amount15, amount16, 0.0F, Canvas.a(-939194871, amount13), Canvas.a(-603650551, amount13), 0, false);
            canvas3.b(amount17 - 260.0F * amount14, amount18 - 70.0F * amount14, 520.0F * amount14, 160.0F * amount14, 80.0F * amount14, Canvas.a(ThemeColors.w(42), amount13), 40.0F);
            if (TextMetrics.a_method38(cl) && TextMetrics.a_method38(bt) && TextMetrics.a_method38(ap)) {
               String text26 = Translations.y(this.da ? "qjangle.atelier.bind.none" : "qjangle.atelier.bind.press");
               float amount19 = !this.da && !ClientSettings.bc ? 0.8F + 0.2F * (float)Math.sin(amount12 * 4.0) : 1.0F;
               canvas3.a(cl, text26, amount17 - canvas3.b(cl, text26) / 2.0F, canvas3.a(cl, amount18), Canvas.a(-788999, amount13 * amount19));
               String text27 = Translations.y("qjangle.feature." + a_recovered63);
               canvas3.a(bt, text27, amount17 - canvas3.b(bt, text27) / 2.0F, canvas3.a(bt, amount18 + 40.0F * amount14), Canvas.a(ThemeColors.nh, amount13));
               if (!this.da) {
                  SettingTypes.KeybindSetting keybindSetting3 = ClientRuntime.a_method249().a_method253(a_recovered63);
                  float amount20 = amount18 + 74.0F * amount14;
                  if (keybindSetting3 != null && (Integer)keybindSetting3.a() != -1 && TextMetrics.a_method38(cs)) {
                     String text28 = KeyNames.f((Integer)keybindSetting3.a());
                     String text29 = Translations.y("qjangle.atelier.bind.now") + "  ";
                     float amount21 = canvas3.b(ap, text29);
                     float amount22 = canvas3.b(cs, text28) + 20.0F * amount14;
                     float amount23 = amount17 - (amount21 + amount22) / 2.0F;
                     canvas3.a(ap, text29, amount23, canvas3.a(ap, amount20), Canvas.a(ThemeColors.ua, amount13));
                     canvas3.a(
                        amount23 + amount21, amount20 - 13.0F * amount14, amount22, 26.0F * amount14, 6.0F * amount14, Canvas.a(1090519039, amount13), Canvas.a(620756991, amount13), 40, false
                     );
                     canvas3.a(cs, text28, amount23 + amount21 + 10.0F * amount14, canvas3.a(cs, amount20), Canvas.a(-788999, amount13));
                     amount20 += 40.0F * amount14;
                  }

                  String text30 = Translations.y("qjangle.atelier.bind.hint");
                  canvas3.a(ap, text30, amount17 - canvas3.b(ap, text30) / 2.0F, canvas3.a(ap, amount20), Canvas.a(ThemeColors.na, amount13));
               }
            }
         }
      }
   }

   /** One shared selection tile, painted behind the rows in the scroll container. */
   private final class CategoryTrack extends Element {
      private final RailMotion motion = new RailMotion();
      private float lastX = Float.NaN;
      private float lastY = Float.NaN;
      private float lastWidth = Float.NaN;
      private float lastHeight = Float.NaN;

      private @Nullable Entry2 activeEntry() {
         int index = SettingsScreen.this.e.ordinal();
         if (index >= SettingsScreen.this.h_recovered1.size()) return null;
         Entry2 entry = SettingsScreen.this.h_recovered1.get(index);
         return entry.bounds.mj > 0.0F && entry.bounds.qu > 0.0F ? entry : null;
      }

      @Override
      protected void r_method50() {
         super.r_method50();
         boolean resized = lastX != this.bounds.tx || lastY != this.bounds.nt
            || lastWidth != this.bounds.qu || lastHeight != this.bounds.mj;
         lastX = this.bounds.tx;
         lastY = this.bounds.nt;
         lastWidth = this.bounds.qu;
         lastHeight = this.bounds.mj;
         Entry2 entry = activeEntry();
         if (entry != null) {
            // A live resize must not leave the highlight sliding toward stale geometry.
            motion.moveTo(entry.bounds.nt, resized || ClientSettings.bc);
         }
      }

      @Override
      public void p_method191(float delta) {
         Entry2 entry = activeEntry();
         if (entry != null) {
            motion.moveTo(entry.bounds.nt, ClientSettings.bc);
            motion.step(delta);
         }
         super.p_method191(delta);
      }

      @Override
      protected void e(UiContext context) {
         Entry2 entry = activeEntry();
         if (entry == null || !motion.ready) return;
         Canvas canvas = context.a;
         float scale = context.gr;
         float x = entry.bounds.tx;
         float y = motion.position;
         float width = entry.bounds.qu;
         float height = entry.bounds.mj;
         int accent = 0xFF000000 | ThemeColors.nh & 0xFFFFFF;

         // Draw the complete selection as a single moving shape. The inherited scroll
         // clipping and translation apply to this tile and the row contents together.
         canvas.a(x * scale, y * scale, width * scale, height * scale, 12.0F * scale,
            ThemeColors.a(0xF82C3B50, accent, 0.34F),
            ThemeColors.a(0xF8212E44, accent, 0.20F), 0, false);
         canvas.a(x * scale, y * scale, width * scale, height * scale, 12.0F * scale,
            scale, ThemeColors.j(148));
         canvas.a((x + 2.0F) * scale, (y + 10.0F) * scale, 3.0F * scale, (height - 20.0F) * scale,
            1.5F * scale, ThemeColors.j(255), ThemeColors.w(177), 0, false);
      }
   }

   /** Time-based, monotonic easing with retargeting from the current visible position. */
   private static final class RailMotion {
      private boolean ready;
      private float position;
      private float start;
      private float target;
      private float elapsed;
      private float duration;

      void moveTo(float next, boolean snap) {
         if (!ready || snap) {
            ready = true;
            position = start = target = next;
            elapsed = duration = 0.0F;
         } else if (target != next) {
            start = position;
            target = next;
            elapsed = 0.0F;
            float distance = Math.abs(target - start);
            duration = Math.min(0.34F, 0.18F + distance * 0.00023F);
         }
      }

      void step(float delta) {
         if (!ready || duration <= 0.0F) return;
         elapsed = Math.min(duration, elapsed + Math.max(0.0F, delta));
         float t = elapsed / duration;
         // Cubic ease-out: rapid response, a gentle stop and no overshoot.
         float eased = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
         position = start + (target - start) * eased;
         if (elapsed >= duration) {
            position = target;
            duration = 0.0F;
         }
      }
   }

   private final class Entry2 extends Element {
      private float hover;
      private float selected;
      private final FocusRing i = new FocusRing();
      final FeatureCategory b_recovered2;
      private final Icon icon;
      private final String labelKey;
      private int lastCount = -1;
      private String countLabel = "";
      private String measuredLabel = "";
      private String displayedLabel = "";
      private float measuredWidth = -1.0F;
      private float measuredFontSize = -1.0F;

      @Override
      public String ci() {
         return this.cf();
      }

      @Override
      public void p_method191(float amount32) {
         float speed = ClientSettings.bc ? 1.0F : 1.0F - (float)Math.exp(-amount32 * 18.0F);
         this.hover += ((this.bc_method55() ? 1.0F : 0.0F) - this.hover) * speed;
         this.selected += ((this.b_recovered2 == SettingsScreen.this.e ? 1.0F : 0.0F) - this.selected) * speed;
         this.i.b(amount32, this.ei());
         super.p_method191(amount32);
      }

      Entry2(FeatureCategory featureCategory9) {
         this.b_recovered2 = featureCategory9;
         this.icon = categoryIcon(featureCategory9);
         this.labelKey = "qjangle.category." + featureCategory9.name().toLowerCase(Locale.ROOT);
         this.selected = featureCategory9 == SettingsScreen.this.e ? 1.0F : 0.0F;
         this.c(true);
         this.a(SizeSpec.a(RAIL_ROW_HEIGHT)).b(SizeSpec.b);
      }

      @Override
      protected void e(UiContext context) {
         Canvas canvas = context.a;
         float scale = context.gr;
         float x = this.bounds.tx;
         float y = this.bounds.nt;
         float width = this.bounds.qu;
         float height = this.bounds.mj;
         boolean compact = width < 120.0F;
         float selected = this.selected;
         float hover = this.hover;
         float emphasis = Math.max(hover, selected);
         int accent = 0xFF000000 | ThemeColors.nh & 0xFFFFFF;
         float radius = 12.0F * scale;

         // Hover is independent of the shared sliding selection, so old rows never
         // retain a second selected background while the highlight travels.
         float hoverOnly = hover * (1.0F - selected);
         if (hoverOnly > 0.01F) {
            canvas.a(x * scale, y * scale, width * scale, height * scale, radius,
               Canvas.a(0x2CFFFFFF, hoverOnly), Canvas.a(0x13FFFFFF, hoverOnly), 0, false);
         }

         float tile = Math.max(0.0F, Math.min(34.0F, width - 8.0F));
         float iconSize = Math.min(23.0F, Math.max(0.0F, tile - 8.0F));
         float iconCenter = compact ? x + width * 0.5F : x + 24.0F;
         float tileX = (iconCenter - tile * 0.5F) * scale;
         float tileY = (y + (height - tile) * 0.5F) * scale;
         if (tile > 0.0F) {
            int tileTop = ThemeColors.a(0xAD35475F, ThemeColors.a(0xFF25354B, accent, 0.48F), selected);
            int tileBottom = ThemeColors.a(0xA6233247, ThemeColors.a(0xFF1F2D40, accent, 0.31F), selected);
            canvas.a(tileX, tileY, tile * scale, tile * scale, 9.0F * scale, tileTop, tileBottom, 0, false);
            if (selected > 0.01F) {
               canvas.a(tileX, tileY, tile * scale, tile * scale, 9.0F * scale,
                  scale, ThemeColors.j(Math.round(116.0F * selected)));
            }
         }
         if (iconSize > 0.0F) {
            int restingIcon = ThemeColors.a(0xFFD3DFEE, ThemeColors.ws, 0.30F);
            int iconColor = ThemeColors.a(restingIcon, 0xFFFFFFFF, emphasis);
            canvas.a(this.icon, (iconCenter - iconSize * 0.5F) * scale,
               (y + (height - iconSize) * 0.5F) * scale, iconSize * scale, iconColor);
         }

         if (!compact && TextMetrics.a_method38(RAIL_LABEL)) {
            int count = SettingsScreen.this.e_method125(this.b_recovered2);
            if (count != this.lastCount) {
               this.lastCount = count;
               this.countLabel = Integer.toString(count);
            }
            float textX = x + 48.0F;
            float labelEnd = x + width - 10.0F;
            float centerY = y + height * 0.5F;
            if (TextMetrics.a_method38(RAIL_COUNT)) {
               float textWidth = TextMetrics.a(RAIL_COUNT, this.countLabel);
               float chipWidth = Math.max(24.0F, textWidth + 10.0F);
               float chipX = x + width - chipWidth - 8.0F;
               labelEnd = chipX - 6.0F;
               canvas.a(chipX * scale, (centerY - 10.0F) * scale, chipWidth * scale, 20.0F * scale,
                  7.0F * scale, ThemeColors.a(0x88213345, ThemeColors.a(0xE5222D3C, accent, 0.18F), selected),
                  ThemeColors.a(0x88212D3D, ThemeColors.a(0xE51B2534, accent, 0.12F), selected), 0, false);
               canvas.a(RAIL_COUNT, this.countLabel, (chipX + (chipWidth - textWidth) * 0.5F) * scale,
                  canvas.a(RAIL_COUNT, centerY * scale), ThemeColors.a(0xFFD4E0EF, 0xFFF7FAFF, selected));
            }
            String label = this.cf();
            float available = Math.max(0.0F, labelEnd - textX);
            // Keep translated names clear of the counter even with increased font scaling.
            float fontSize = RAIL_LABEL.size();
            if (!label.equals(this.measuredLabel) || available != this.measuredWidth || fontSize != this.measuredFontSize) {
               this.measuredLabel = label;
               this.measuredWidth = available;
               this.measuredFontSize = fontSize;
               this.displayedLabel = fitCategoryLabel(label, available);
            }
            canvas.a(RAIL_LABEL, this.displayedLabel, textX * scale,
               canvas.a(RAIL_LABEL, centerY * scale), ThemeColors.a(0xFFD5E0F0, 0xFFFFFFFF, emphasis));
         }
      }

      private String cf() {
         return Translations.y(this.labelKey);
      }

      private boolean needsTooltip() {
         return this.bounds.qu < 120.0F || !this.measuredLabel.equals(this.displayedLabel);
      }

      private static String fitCategoryLabel(String label, float width) {
         if (TextMetrics.a(RAIL_LABEL, label) <= width) return label;
         String ellipsis = "…";
         if (TextMetrics.a(RAIL_LABEL, ellipsis) > width) return "";
         int end = label.length();
         while (end > 0) {
            end = label.offsetByCodePoints(end, -1);
            String shortened = label.substring(0, end) + ellipsis;
            if (TextMetrics.a(RAIL_LABEL, shortened) <= width) return shortened;
         }
         return ellipsis;
      }

      @Override
      protected void a(UiContext context) {
         this.i.a(context, this.bounds, 10.0F);
      }

      @Override
      public boolean e(int value20, int value21) {
         if (value20 != 257 && value20 != 335 && value20 != 32) {
            return false;
         }

         SettingsScreen.this.c(this.b_recovered2);
         return true;
      }

      @Override
      public void a(LayoutMetrics layoutMetrics, boolean enabled12) {
         if (enabled12) {
            SettingsScreen.this.c(this.b_recovered2);
         }
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics2) {
         return layoutMetrics2.ey == 0;
      }

      @Override
      protected void a(float availableWidth, float availableHeight, float[] size) {
         size[0] = 0.0F;
         size[1] = RAIL_ROW_HEIGHT;
      }
   }

   private static final class Entry3 extends Element {
      private final Feature b;

      Entry3(Feature feature11) {
         this.b = feature11;
      }

      @Override
      protected void e(UiContext uiContext4) {
         float amount40 = uiContext4.gr;
         boolean enabled13 = ClientRuntime.a_method249().l(this.b.featureId());
         FeatureCardRenderer.a(
            uiContext4.a,
            this.b,
            this.bounds.tx * amount40,
            this.bounds.nt * amount40,
            this.bounds.qu * amount40,
            this.bounds.mj * amount40,
            10.0F * amount40,
            0.0F,
            enabled13,
            1.0F
         );
      }
   }

   private static final class Entry4 extends Element {
      private final Icon e;

      Entry4(Icon icon) {
         this.e = icon;
         this.setSize(46.0F, 46.0F);
      }

      @Override
      protected void e(UiContext uiContext5) {
         Canvas canvas5 = uiContext5.a;
         float amount41 = uiContext5.gr;
         float amount42 = this.bounds.tx * amount41;
         float amount43 = this.bounds.nt * amount41;
         float amount44 = this.bounds.qu * amount41;
         float amount45 = 12.0F * amount41;
         canvas5.b(amount42, amount43, amount44, amount44, amount45, ThemeColors.w(85), 10.0F);
         canvas5.a(amount42, amount43, amount44, amount44, amount45, ThemeColors.a(-15067088, ThemeColors.nh, 0.32000002F), ThemeColors.a(-15922152, ThemeColors.z, 0.21999998F), 70, false);
         canvas5.a(amount42, amount43, amount44, amount44, amount45, 1.2F * amount41, ThemeColors.w(153));
         float amount46 = amount44 * 0.5199999F;
         canvas5.a(this.e, amount42 + (amount44 - amount46) / 2.0F, amount43 + (amount44 - amount46) / 2.0F, amount46, -790273);
      }
   }

   private static final class Entry5 extends Element {
      private final String cj;
      private final FontStyle de;
      private final boolean[] a;

      @Override
      protected void a(float amount47, float amount48, float[] values9) {
         values9[0] = TextMetrics.a(this.de, this.cj);
         values9[1] = this.de.size() * 1.3F;
      }

      Entry5(String text32, boolean[] values10, FontStyle fontStyle) {
         this.cj = text32;
         this.a = values10;
         this.de = fontStyle;
      }

      @Override
      protected void e(UiContext uiContext6) {
         if (TextMetrics.a_method38(this.de)) {
            Canvas canvas6 = uiContext6.a;
            float amount49 = uiContext6.gr;
            float amount50 = this.bounds.tx;
            float amount51 = canvas6.a(this.de, this.bounds.r() * amount49);
            int value23 = 0;

            while (value23 < this.cj.length()) {
               boolean enabled14 = value23 < this.a.length && this.a[value23];
               int value24 = value23 + 1;

               while (value24 < this.cj.length() && (value24 < this.a.length && this.a[value24]) == enabled14) {
                  value24++;
               }

               String text33 = this.cj.substring(value23, value24);
               canvas6.a(this.de, text33, amount50 * amount49, amount51, enabled14 ? ThemeColors.a(ThemeColors.nh, -1, 0.2F) : -788999);
               amount50 += TextMetrics.a(this.de, text33);
               value23 = value24;
            }
         }
      }
   }

   private final class Entry6 extends Element {
      @Override
      public boolean e(int value25, int value26) {
         CommandParser.Data3 a_recovered43 = SettingsScreen.this.a_recovered4;
         if (SettingsScreen.this.ej() && a_recovered43 != null && !a_recovered43.hits().isEmpty()) {
            int value27 = a_recovered43.hits().size();
            switch (value25) {
               case 257:
               case 335:
                  SettingsScreen.this.a((CommandParser.Data2)a_recovered43.hits().get(Math.min(SettingsScreen.this.xi, value27 - 1)), (value26 & 1) != 0);
                  return true;
               case 264:
               case 265:
                  SettingsScreen.this.xi = (SettingsScreen.this.xi + (value25 == 264 ? 1 : value27 - 1)) % value27;

                  for (int index3 = 0; index3 < SettingsScreen.this.u.size(); index3++) {
                     ((SettingsSidebar)SettingsScreen.this.u.get(index3)).cm = index3 == SettingsScreen.this.xi;
                  }

                  if (SettingsScreen.this.xi < SettingsScreen.this.u.size() && SettingsScreen.this.b_recovered2 != null) {
                     SettingsSidebar settingsSidebar6 = (SettingsSidebar)SettingsScreen.this.u.get(SettingsScreen.this.xi);
                     SettingsScreen.this.b_recovered2.c(settingsSidebar6.bounds.nt, settingsSidebar6.bounds.mj);
                  }

                  return true;
               default:
                  return false;
            }
         } else {
            return false;
         }
      }
   }

   private final class Entry7 extends Element {
      Entry7() {
         this.setSize(34.0F, 34.0F);
      }

      @Override
      protected void e(UiContext uiContext7) {
         float amount52 = uiContext7.gr;
         float amount53 = this.bounds.tx * amount52;
         float amount54 = this.bounds.nt * amount52;
         float amount55 = this.bounds.qu * amount52;
         Icon icon2 = SettingsScreen.this.ej() ? Icon.SEARCH : categoryIcon(SettingsScreen.this.e);
         Icon icon3 = icon2;
         uiContext7.a.b(amount53 + amount55 * 0.2F, amount54 + amount55 * 0.2F, amount55 * 0.6F, amount55 * 0.6F, amount55 * 0.3F, ThemeColors.w(64), 10.0F);
         uiContext7.a.a(icon3, amount53, amount54, amount55, ThemeColors.a(ThemeColors.nh, -1, 0.12F));
      }
   }

   private final class Entry8 extends Element {
      private final long cq = System.nanoTime();

      @Override
      protected void e(UiContext uiContext8) {
         Canvas canvas7 = uiContext8.a;
         float amount56 = uiContext8.gr;
         float amount57 = this.bounds.b();
         float amount58 = this.bounds.q();
         boolean enabled15 = ClientSettings.bc;
         float amount59 = enabled15 ? 0.0F : (float)(System.nanoTime() - this.cq) / 1.0E9F;
         Minecraft instance = Minecraft.getInstance();
         GuiGraphics context4 = canvas7.a_method108();
         float amount60 = Math.min(this.bounds.mj * 0.5F, this.bounds.qu * 1.1F);
         float amount61 = this.bounds.r() + amount60 * 0.5F;
         float amount62 = amount61 - amount60;
         float amount63 = amount60 * 0.32000002F;
         float[][] values11 = new float[][]{
            {amount61, amount63, amount63 * 0.21999998F, 0.0F, 0.0F},
            {amount61 - amount60 * 0.21999998F, amount60 * 0.3F, amount60 * 0.3F * 0.3F, 1.2F, 0.15F},
            {amount61 - amount60 * 0.5199999F, amount60 * 0.36000004F, amount60 * 0.36000004F * 0.25999996F, -0.90000004F, 0.6F}
         };

         for (float[] values12 : values11) {
            canvas7.a(amount57 * amount56, values12[0] * amount56, values12[1] * amount56, values12[2] * amount56, 2, enabled15 ? 0.0F : values12[3], values12[4], 1.0F);
         }

         this.a(canvas7, amount56, amount57, amount62, amount60, amount59, false);
         double scaledX = instance.mouseHandler.getScaledXPos(instance.getWindow());
         double scaledY = instance.mouseHandler.getScaledYPos(instance.getWindow());
         CharacterPreview.a(
            context4,
            instance.player != null ? instance.player.getSkin() : null,
            amount57 * amount56,
            amount61 * amount56,
            amount60 * amount56,
            (float)scaledX,
            (float)scaledY,
            context4.guiWidth(),
            context4.guiHeight(),
            ThemeColors.nh & 16777215
         );

         for (float[] values13 : values11) {
            canvas7.a(amount57 * amount56, values13[0] * amount56, values13[1] * amount56, values13[2] * amount56, 1, enabled15 ? 0.0F : values13[3], values13[4], 1.0F);
         }

         this.a(canvas7, amount56, amount57, amount62, amount60, amount59, true);
      }

      private void a(Canvas canvas8, float amount64, float amount65, float amount66, float amount67, float amount68, boolean enabled16) {
         float[][] values14 = new float[][]{
            {-0.39999998F, 0.14F, 9.0F, 0.0F},
            {0.36000004F, 0.25999996F, 7.0F, 1.3F},
            {-0.31999996F, 0.6F, 6.0F, 2.1F},
            {0.42F, 0.56000006F, 9.0F, 3.4F},
            {0.1F, -0.040000003F, 6.0F, 4.6F}
         };

         for (int index4 = 0; index4 < values14.length; index4++) {
            if (index4 % 2 == 0 == enabled16) {
               float[] values15 = values14[index4];
               float amount69 = amount65 + values15[0] * amount67;
               float amount70 = amount66 + values15[1] * amount67 + (float)Math.sin(amount68 * 1.1F + values15[3]) * 5.0F;
               float amount71 = values15[2];
               float amount72 = 45.0F + (float)Math.sin(amount68 * 0.6F + values15[3]) * 20.0F;
               canvas8.b((amount69 - amount71 * 0.5F) * amount64, (amount70 - amount71 * 0.5F) * amount64, amount71 * amount64, amount71 * amount64, 2.0F * amount64, ThemeColors.w(179), 10.0F);
               Matrix3x2fStack matrices2 = canvas8.a_method108().pose();
               matrices2.pushMatrix();

               try {
                  matrices2.translate(amount69 * amount64, amount70 * amount64);
                  matrices2.rotate((float)Math.toRadians(amount72));
                  canvas8.a(-amount71 / 2.0F * amount64, -amount71 / 2.0F * amount64, amount71 * amount64, amount71 * amount64, 1.6F * amount64, ThemeColors.a(ThemeColors.nh, -1, 0.4F), ThemeColors.z, 70, false);
               } finally {
                  matrices2.popMatrix();
               }
            }
         }
      }
   }

   private final class Entry9 extends Element {
      private final FocusRing h;
      private final SpringAnimation y = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);

      @Override
      protected void e(UiContext uiContext9) {
         Canvas canvas9 = uiContext9.a;
         float amount73 = uiContext9.gr;
         float amount74 = this.bounds.tx;
         float amount75 = this.bounds.nt;
         float amount76 = this.bounds.qu;
         float amount77 = this.bounds.mj;
         float amount78 = this.bounds.r();
         canvas9.a(amount74 * amount73, amount75 * amount73, amount76 * amount73, amount77 * amount73, amount77 * 0.5F * amount73, GlassStyle.b, 1.0F);
         if (this.y.eg > 0.01F) {
            canvas9.a(
               amount74 * amount73, amount75 * amount73, amount76 * amount73, amount77 * amount73, amount77 * 0.5F * amount73, Canvas.a(352321535, this.y.eg), Canvas.a(184549375, this.y.eg), 0, false
            );
         }

         if (TextMetrics.a_method38(SettingsScreen.j) && TextMetrics.a_method38(SettingsScreen.i_recovered2)) {
            canvas9.a(SettingsScreen.j, Translations.y("qjangle.budget.title"), (amount74 + 16.0F) * amount73, canvas9.a(SettingsScreen.j, amount78 * amount73), ThemeColors.ua);
            float amount79 = 0.0F;
            boolean enabled17 = RenderBudget.cq() && RenderBudget.c.dg();
            String text34;
            if (enabled17) {
               float amount80 = BudgetFeature.z();
               amount79 = PerformancePage.a.cd() / amount80;
               text34 = PerformancePage.h(PerformancePage.a.cd()) + "/" + PerformancePage.c_method95(amount80) + " " + Translations.y("qjangle.budget.ms");
            } else {
               text34 = "—";
            }

            float amount81 = TextMetrics.a(SettingsScreen.i_recovered2, text34);
            float amount82 = amount74 + amount76 - 16.0F - amount81;
            canvas9.a(SettingsScreen.i_recovered2, text34, amount82 * amount73, canvas9.a(SettingsScreen.i_recovered2, amount78 * amount73), -788999);
            int value28 = enabled17 ? Math.max(amount79 > 0.005F ? 1 : 0, Math.min(5, (int)Math.ceil(amount79 * 5.0F - 1.0E-4F))) : 0;
            int value29 = PerformancePage.c_method96(amount79);
            float amount83 = 9.0F;
            float amount84 = 3.0F;
            float amount85 = amount74 + 16.0F + TextMetrics.a(SettingsScreen.j, Translations.y("qjangle.budget.title")) + 12.0F;
            float[] values16 = new float[20];
            int[] values17 = new int[5];

            for (int index5 = 0; index5 < 5; index5++) {
               values16[index5 * 4] = (amount85 + index5 * (amount83 + amount84)) * amount73;
               values16[index5 * 4 + 1] = (amount78 - 5.0F) * amount73;
               values16[index5 * 4 + 2] = amount83 * amount73;
               values16[index5 * 4 + 3] = 10.0F * amount73;
               values17[index5] = index5 < value28 ? value29 : 654311423;
            }

            canvas9.a(values16, values17, 5, 2.0F * amount73);
         }
      }

      @Override
      public void p_method191(float amount86) {
         if (RenderBudget.cq()) {
            PerformancePage.a.a(ClientRuntime.a_method249());
         }

         this.y.c(!this.bc_method55() && !this.ei() ? 0.0F : 1.0F);
         this.y.s(amount86);
         this.h.b(amount86, this.ei());
         super.p_method191(amount86);
      }

      @Override
      public void a(LayoutMetrics layoutMetrics3, boolean enabled18) {
         if (enabled18) {
            SettingsScreen.this.x();
         }
      }

      Entry9() {
         this.h = new FocusRing();
         this.c(true);
         this.setSize(316.0F, 34.0F);
      }

      @Override
      protected void a(UiContext uiContext10) {
         this.h.a(uiContext10, this.bounds, this.bounds.mj * 0.5F);
         float amount87 = this.y.eg;
         if (!(amount87 <= 0.02F) && RenderBudget.cq() && TextMetrics.a_method38(SettingsScreen.j) && TextMetrics.a_method38(SettingsScreen.i_recovered2)) {
            Canvas canvas10 = uiContext10.a;
            canvas10.a_method108().nextStratum();
            float amount88 = uiContext10.gr;
            float amount89 = 300.0F;
            float amount90 = 22.0F;
            ArrayList<QualitySettings.Entry> items6 = new ArrayList();

            for (QualitySettings.Entry entry3 : PerformancePage.a.k()) {
               if (PerformancePage.a.a(entry3) && (!entry3.ae() || entry3.cp) && items6.size() < 5) {
                  items6.add(entry3);
               }
            }

            float amount91 = 40.0F + Math.max(1, items6.size()) * amount90;
            float amount92 = this.bounds.ba() - amount89;
            float amount93 = this.bounds.nt - 10.0F - amount91 + (1.0F - amount87) * 6.0F;
            canvas10.a(
               amount92 * amount88,
               amount93 * amount88,
               amount89 * amount88,
               amount91 * amount88,
               14.0F * amount88,
               Canvas.a(-183693548, amount87),
               Canvas.a(-183693548, amount87),
               Math.round(30.0F * amount87),
               true
            );
            canvas10.a(SettingsScreen.j, Translations.y("qjangle.budget.top"), (amount92 + 16.0F) * amount88, canvas10.a(SettingsScreen.j, (amount93 + 20.0F) * amount88), Canvas.a(ThemeColors.ua, amount87));
            float amount94 = amount93 + 32.0F;

            for (QualitySettings.Entry entry4 : items6) {
               float amount95 = amount94 + amount90 * 0.5F;
               canvas10.a((amount92 + 20.0F) * amount88, amount95 * amount88, 3.5F * amount88, Canvas.a(PerformancePage.q(entry4.vz), amount87), Canvas.a(PerformancePage.q(entry4.vz), amount87), 0);
               canvas10.a(SettingsScreen.j, PerformancePage.a(entry4), (amount92 + 32.0F) * amount88, canvas10.a(SettingsScreen.j, amount95 * amount88), Canvas.a(-788999, amount87));
               String text35 = PerformancePage.h(entry4.af()) + " " + Translations.y("qjangle.budget.ms");
               canvas10.a(
                  SettingsScreen.i_recovered2,
                  text35,
                  (amount92 + amount89 - 16.0F - TextMetrics.a(SettingsScreen.i_recovered2, text35)) * amount88,
                  canvas10.a(SettingsScreen.i_recovered2, amount95 * amount88),
                  Canvas.a(ThemeColors.ua, amount87)
               );
               amount94 += amount90;
            }
         }
      }

      @Override
      public boolean e(int value30, int value31) {
         if (value30 != 257 && value30 != 335 && value30 != 32) {
            return false;
         }

         SettingsScreen.this.x();
         return true;
      }

      @Override
      public String ci() {
         return Translations.y("qjangle.budget.title") + ": " + PerformancePage.h(PerformancePage.a.cd()) + " " + Translations.y("qjangle.budget.ms");
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics4) {
         return layoutMetrics4.ey == 0;
      }
   }

   private static final class Entry10 extends Element {
      private final float ds;

      Entry10(float amount96) {
         this.ds = amount96;
         this.setSize(amount96, amount96);
      }

      @Override
      protected void e(UiContext uiContext11) {
         float amount97 = uiContext11.gr;
         float amount98 = this.ds * 0.5F;
         float amount99 = this.bounds.b();
         float amount100 = this.bounds.r();
         LogoTexture.e(uiContext11.a, (amount99 - amount98) * amount97, (amount100 - amount98) * amount97, 2.0F * amount98 * amount97, 1.0F);
      }
   }

   private final class Entry11 extends Element {
      private final SpringAnimation ay = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      private final int dk;

      private final AnimatedSection n;
      private final String x;

      private boolean cm() {
         return this.n.isOpen();
      }

      @Override
      public void p_method191(float amount101) {
         this.ay.c(!this.bc_method55() && !this.ei() ? 0.0F : 1.0F);
         this.ay.s(amount101);
         super.p_method191(amount101);
      }

      @Override
      public boolean e(int value32, int value33) {
         if (value32 != 257 && value32 != 335 && value32 != 32) {
            return false;
         }

         this.gr();
         return true;
      }

      @Override
      protected void e(UiContext uiContext12) {
         Canvas canvas11 = uiContext12.a;
         float amount102 = uiContext12.gr;
         float amount103 = this.bounds.tx * amount102;
         float amount104 = this.bounds.nt * amount102;
         float amount105 = this.bounds.qu * amount102;
         float amount106 = this.bounds.mj * amount102;
         float amount107 = Math.max(0.0F, Math.min(1.0F, this.ay.eg));
         canvas11.a(amount103, amount104, amount105, Math.max(1.0F, amount102), 0.0F, 352321535, 352321535, 0, false);
         if (amount107 > 0.01F) {
            canvas11.a(
               amount103 - 6.0F * amount102,
               amount104 + 2.0F * amount102,
               amount105 + 12.0F * amount102,
               amount106 - 2.0F * amount102,
               8.0F * amount102,
               Canvas.a(318767103, amount107),
               Canvas.a(150994943, amount107),
               0,
               false
            );
         }

         if (TextMetrics.a_method38(SettingsScreen.dw)) {
            int value34 = ThemeColors.a(ThemeColors.ua, -788999, Math.max(amount107, this.n.fraction() * 0.6F));
            String text36 = Translations.y("qjangle.atelier.settings") + "  ·  " + this.dk;
            canvas11.a(SettingsScreen.dw, text36, amount103, canvas11.a(SettingsScreen.dw, amount104 + 2.0F * amount102 + (amount106 - 2.0F * amount102) * 0.5F), value34);
            float amount108 = 14.0F * amount102;
            float amount109 = amount103 + amount105 - amount108 - 2.0F * amount102;
            float amount110 = amount104 + 2.0F * amount102 + (amount106 - 2.0F * amount102 - amount108) * 0.5F;
            Matrix3x2fStack matrices3 = canvas11.a_method108().pose();
            matrices3.pushMatrix();
            matrices3.translate(amount109 + amount108 * 0.5F, amount110 + amount108 * 0.5F);
            matrices3.rotate((float)(this.n.fraction() * 3.1415926535897936 / 2.0));
            canvas11.a(Icon.CHEVRON_RIGHT, -amount108 * 0.5F, -amount108 * 0.5F, amount108, value34);
            matrices3.popMatrix();
         }
      }

      @Override
      public boolean a_method57(LayoutMetrics layoutMetrics5) {
         return layoutMetrics5.ey == 0;
      }

      @Override
      public void a(LayoutMetrics layoutMetrics6, boolean enabled19) {
         if (enabled19) {
            this.gr();
         }
      }

      @Override
      public String ci() {
         return Translations.y("qjangle.atelier.settings") + " " + this.dk;
      }

      private void gr() {
         boolean enabled20 = !this.cm();
         if (enabled20) {
            SettingsScreen.s_recovered3.add(this.x);
         } else {
            SettingsScreen.s_recovered3.remove(this.x);
         }

         this.n.setOpen(enabled20);
         UiFeedback.a(enabled20 ? UiFeedback.State.EXPAND : UiFeedback.State.COLLAPSE);
      }

      Entry11(String text37, int value35, AnimatedSection element25) {
         this.x = text37;
         this.dk = value35;
         this.n = element25;
         this.c(true);
         this.a(SizeSpec.a(26.0F));
      }
   }
}


