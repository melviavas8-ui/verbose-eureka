package ru.morevisuals.ui.settings;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.ui.controls.ToggleControl;
import ru.morevisuals.ui.controls.PanelControl;
import ru.morevisuals.ui.controls.SliderControl;
import ru.morevisuals.ui.controls.ButtonControl;
import ru.morevisuals.ui.controls.ColorControl;
import ru.morevisuals.ui.controls.SpacerControl;
import ru.morevisuals.text.Translations;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.ui.layout.Element;
import ru.morevisuals.ui.layout.FlexLayout;
import ru.morevisuals.ui.layout.UiContext;
import ru.morevisuals.ui.layout.ElementStyle;
import ru.morevisuals.ui.layout.TextMetrics;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.ui.layout.SizeSpec;
import ru.morevisuals.performance.BudgetFeature;
import ru.morevisuals.performance.FrameProfiler;
import ru.morevisuals.performance.QualitySettings;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;
import ru.morevisuals.performance.GpuTimer;

public final class PerformancePage {
   static final QualitySettings a = new QualitySettings(RenderBudget.c);
   private static final FontStyle dp = FontStyle.a(FontFace.GOLOS_700, 15.0F);
   private static final FontStyle c = FontStyle.a(FontFace.GOLOS_400, 12.5F);
   private static final FontStyle bz = FontStyle.a(FontFace.GOLOS_500, 11.5F);
   private static final FontStyle dz = FontStyle.a(FontFace.GOLOS_500, 13.0F);
   private static final FontStyle dj = new FontStyle(FontFace.MONO_500, 12.5F, -0.020000001F, true);
   private static final FontStyle co = new FontStyle(FontFace.UNBOUNDED_800, 26.0F, -0.010000001F, false);
   private static final FontStyle cr = new FontStyle(FontFace.MONO_700, 11.5F, 0.0F, true);
   private static final int[] ae = new int[]{-8395777, -9508937, -14249, -30080, -3885571, -7092739, -415532, -3550237};

   private PerformancePage() {
   }

   static int q(int value) {
      return ae[value % ae.length];
   }

   static String h(float amount) {
      if (amount < 0.0F) {
         return "—";
      }

      String text2 = amount > 0.0F && amount < 0.005F ? "<0.01" : String.format(Locale.ROOT, "%.2f", amount);
      return Translations.cl() ? text2.replace('.', ',') : text2;
   }

   static String c_method95(float amount2) {
      String text3 = String.format(Locale.ROOT, "%.1f", amount2);
      return Translations.cl() ? text3.replace('.', ',') : text3;
   }

   static int c_method96(float amount3) {
      return amount3 <= 0.7F ? ThemeColors.ei : (amount3 <= 1.0F ? ThemeColors.jk : ThemeColors.kn);
   }

   static String a(QualitySettings.Entry entry) {
      return entry.ae() ? Translations.y("morevisuals.feature." + entry.dr) : Translations.y("morevisuals.budget.row." + entry.dr);
   }

   public static void e(Element element) {
      element.c(a(new PerformancePage.Entry3()));
      element.c(a(new PerformancePage.Entry5()));
      PanelControl panelControl = a((Element)null);
      panelControl.c(new SpacerControl(() -> Translations.y("morevisuals.budget.table"), dp, -788999));
      List<java.util.function.Supplier<String>> items = List.of(() -> Translations.y("morevisuals.budget.sort.cost"), () -> Translations.y("morevisuals.budget.sort.order"));
      panelControl.c(
         new SliderControl(() -> Translations.y("morevisuals.budget.sort"), items, () -> a.a_method174().ordinal(), value2 -> a.a(QualitySettings.Mode.values()[value2])).b(SizeSpec.b)
      );
      panelControl.c(new PerformancePage.Entry4());
      element.c(panelControl);
      element.c(b());
      PanelControl panelControl2 = a((Element)null);
      panelControl2.c(new SpacerControl(() -> Translations.y("morevisuals.budget.stages"), dp, -788999));
      panelControl2.c(new PerformancePage.Entry());
      element.c(panelControl2);
      element.c(h_method97());
   }

   private static Element b() {
      PanelControl panelControl3 = a((Element)null);
      panelControl3.c(new SpacerControl(() -> Translations.y("morevisuals.budget.advice"), dp, -788999));
      panelControl3.c(new PerformancePage.Entry2(PerformancePage::bg, c, ThemeColors.ua));
      final ButtonControl buttonControl = new ButtonControl(() -> {
         QualitySettings.Entry entry2 = a.a_method175();
         return entry2 == null ? "" : Translations.a("morevisuals.budget.switch_off", a(entry2));
      }, ButtonControl.Mode.SECONDARY, () -> {
         QualitySettings.Entry entry3 = a.a_method175();
         if (entry3 != null) {
            ClientRuntime.a_method249().g(entry3.dr, false);
         }
      });
      Element element2 = new Element() {
         @Override
         public void p_method191(float amount4) {
            boolean enabled = RenderBudget.cq() && PerformancePage.a.a_method175() != null && PerformancePage.a.ax() >= 0.02F;
            if (buttonControl.isVisible() != enabled) {
               buttonControl.a(enabled);
            }

            super.p_method191(amount4);
         }
      };
      element2.a(FlexLayout.b(0.0F));
      element2.c(buttonControl);
      panelControl3.c(element2);
      return panelControl3;
   }

   private static Element h_method97() {
      PanelControl panelControl4 = a((Element)null);
      panelControl4.c(new SpacerControl(() -> Translations.y("morevisuals.budget.settings"), dp, -788999));
      Element element3 = panelControl4.c(new Element().a(FlexLayout.b(12.0F).a(ElementStyle.Alignment.CENTER)));
      Supplier supplier = () -> Translations.y("morevisuals.budget.measure");
      ((SpacerControl)element3.c(new SpacerControl(supplier, dz, ThemeColors.ua))).b(1.0F);
      element3.c(new ToggleControl(supplier, () -> ClientRuntime.a_method249().l("system.budget"), result -> ClientRuntime.a_method249().g("system.budget", result)));
      Element element4 = panelControl4.c(new Element().a(FlexLayout.b(12.0F).a(ElementStyle.Alignment.CENTER)));
      Supplier supplier2 = () -> Translations.y("morevisuals.setting.system.budget.limit");
      ((SpacerControl)element4.c(new SpacerControl(supplier2, dz, ThemeColors.ua))).b(1.0F);
      ColorControl colorControl = new ColorControl(
         supplier2, 1.0F, 8.0F, 0.5F, 3.0F, BudgetFeature::z, amount5 -> BudgetFeature.b().a_method80(amount5), amount6 -> c_method95(amount6) + " " + Translations.y("morevisuals.budget.ms")
      );
      colorControl.b(SizeSpec.a(190.0F));
      element4.c(colorControl);
      panelControl4.c(new PerformancePage.Entry2(() -> Translations.y("morevisuals.budget.note"), c, ThemeColors.na));
      return panelControl4;
   }

   private static PanelControl a(Element element5) {
      PanelControl panelControl5 = PanelControl.a(486539263, 285212671, 14.0F, 36);
      panelControl5.a(FlexLayout.a(12.0F)).setPadding(14.0F, 16.0F);
      if (element5 != null) {
         panelControl5.c(element5);
      }

      return panelControl5;
   }

   private static void a(Canvas canvas2, FontStyle fontStyle, String text4, float amount7, float amount8, float amount9, int value3) {
      canvas2.a(fontStyle, text4, (amount7 - TextMetrics.a(fontStyle, text4)) * amount9, canvas2.a(fontStyle, amount8 * amount9), value3);
   }

   private static String bg() {
      if (!RenderBudget.cq()) {
         return Translations.y("morevisuals.budget.off");
      }

      if (!RenderBudget.c.dg()) {
         return Translations.y("morevisuals.budget.measuring");
      }

      QualitySettings.Entry entry4 = a.a_method175();
      float amount10 = BudgetFeature.z();
      float amount11 = a.cd();
      String text5 = Translations.a(amount11 <= amount10 ? "morevisuals.budget.advice.ok" : "morevisuals.budget.advice.over", h(amount11), c_method95(amount10));
      if (entry4 != null && !(a.ax() < 0.02F)) {
         String text6 = Translations.a("morevisuals.budget.advice.saves", a(entry4), h(a.ax()));
         if (a.cg()) {
            text6 = text6 + " " + Translations.y("morevisuals.budget.advice.glass");
         }

         return text5 + " " + text6;
      } else {
         return text5 + " " + Translations.y("morevisuals.budget.advice.nothing");
      }
   }

   private static final class Entry extends Element {
      private static final float cq = 24.0F;

      @Override
      protected void e(UiContext uiContext) {
         Canvas canvas3 = uiContext.a;
         float amount12 = uiContext.gr;
         float amount13 = this.bounds.tx;
         float amount14 = this.bounds.nt;
         float amount15 = this.bounds.qu;
         if (TextMetrics.a_method38(PerformancePage.cr) && TextMetrics.a_method38(PerformancePage.dz) && TextMetrics.a_method38(PerformancePage.dj)) {
            FrameProfiler frameProfiler = RenderBudget.c;

            for (ProfilingStage profilingStage : ProfilingStage.b) {
               float amount16 = amount14 + profilingStage.ordinal() * 24.0F + 12.0F;
               float amount17 = frameProfiler.b(profilingStage);
               float amount18 = frameProfiler.a(profilingStage);
               boolean enabled2 = !RenderBudget.cq() || amount17 <= 0.0F && amount18 <= 0.0F;
               canvas3.a(PerformancePage.cr, profilingStage.fa, amount13 * amount12, canvas3.a(PerformancePage.cr, amount16 * amount12), ThemeColors.na);
               canvas3.a(
                  PerformancePage.dz, Translations.y("morevisuals.budget.stage." + profilingStage.es), (amount13 + 30.0F) * amount12, canvas3.a(PerformancePage.dz, amount16 * amount12), enabled2 ? ThemeColors.na : -788999
               );
               String text7 = enabled2
                  ? Translations.y("morevisuals.budget.skipped")
                  : Translations.a("morevisuals.budget.stage_value", PerformancePage.h(amount17), amount18 < 0.0F ? "—" : PerformancePage.h(amount18));
               PerformancePage.a(canvas3, enabled2 ? PerformancePage.bz : PerformancePage.dj, text7, amount13 + amount15, amount16, amount12, enabled2 ? ThemeColors.na : ThemeColors.ua);
            }
         }
      }

      Entry() {
         this.b(SizeSpec.b);
      }

      @Override
      protected void a(float amount19, float amount20, float[] values2) {
         values2[0] = 300.0F;
         values2[1] = ProfilingStage.md * 24.0F;
      }
   }

   static final class Entry2 extends Element {
      private final int ii;
      private boolean gs;
      private final Supplier n;
      private final List af = new ArrayList();
      private final FontStyle bl;
      private String bc = "";
      private float q = -1.0F;

      @Override
      public void p_method191(float amount21) {
         String text8 = (String)this.n.get();
         if (!text8.equals(this.bc) || this.gs != TextMetrics.a_method38(this.bl)) {
            int value4 = this.af.size();
            this.a(text8, this.q);
            if (this.af.size() != value4) {
               this.io();
            }
         }

         super.p_method191(amount21);
      }

      Entry2(Supplier supplier3, FontStyle fontStyle2, int value5) {
         this.n = supplier3;
         this.bl = fontStyle2;
         this.ii = value5;
         this.b(SizeSpec.b);
      }

      private float br() {
         return this.bl.size() * 1.4499999F;
      }

      @Override
      protected void e(UiContext uiContext2) {
         if (this.gs) {
            float amount22 = uiContext2.gr;
            float amount23 = this.br();

            for (int index = 0; index < this.af.size(); index++) {
               uiContext2.a
                  .a(
                     this.bl,
                     (String)this.af.get(index),
                     this.bounds.tx * amount22,
                     uiContext2.a.a(this.bl, (this.bounds.nt + amount23 * (index + 0.5F)) * amount22),
                     this.ii
                  );
            }
         }
      }

      @Override
      protected void a(float amount24, float amount25, float[] values3) {
         this.a((String)this.n.get(), amount24);
         values3[0] = Math.min(amount24, 200.0F);
         values3[1] = Math.max(1, this.af.size()) * this.br();
      }

      private void a(String text9, float amount26) {
         this.bc = text9;
         this.q = amount26;
         this.af.clear();
         this.gs = TextMetrics.a_method38(this.bl);
         if (this.gs && !(amount26 <= 0.0F)) {
            StringBuilder stringBuilder = new StringBuilder();

            for (String text10 : text9.split(" ")) {
               String text11 = stringBuilder.isEmpty() ? text10 : stringBuilder + " " + text10;
               if (!stringBuilder.isEmpty() && TextMetrics.a(this.bl, text11) > amount26) {
                  this.af.add(stringBuilder.toString());
                  stringBuilder.setLength(0);
                  stringBuilder.append(text10);
               } else {
                  stringBuilder.setLength(0);
                  stringBuilder.append(text11);
               }
            }

            if (!stringBuilder.isEmpty()) {
               this.af.add(stringBuilder.toString());
            }
         } else {
            this.af.add(text9);
         }
      }

      @Override
      protected void r_method50() {
         if (Math.abs(this.bounds.qu - this.q) > 0.5F) {
            int value6 = this.af.size();
            this.a((String)this.n.get(), this.bounds.qu);
            if (this.af.size() != value6) {
               this.io();
            }
         }
      }
   }

   private static final class Entry3 extends Element {
      Entry3() {
         this.b(SizeSpec.b);
      }

      @Override
      public void p_method191(float amount27) {
         if (RenderBudget.cq()) {
            PerformancePage.a.a(ClientRuntime.a_method249());
            GpuTimer.a_recovered1.a_method170(System.nanoTime());
         }

         super.p_method191(amount27);
      }

      @Override
      protected void a(float amount28, float amount29, float[] values4) {
         values4[0] = 300.0F;
         values4[1] = 118.0F;
      }

      @Override
      protected void e(UiContext uiContext3) {
         Canvas canvas4 = uiContext3.a;
         float amount30 = uiContext3.gr;
         float amount31 = this.bounds.tx;
         float amount32 = this.bounds.nt;
         float amount33 = this.bounds.qu;
         if (TextMetrics.a_method38(PerformancePage.co) && TextMetrics.a_method38(PerformancePage.c)) {
            canvas4.a(PerformancePage.c, Translations.y("morevisuals.budget.in_game"), amount31 * amount30, canvas4.a(PerformancePage.c, (amount32 + 8.0F) * amount30), ThemeColors.ua);
            if (!RenderBudget.cq()) {
               canvas4.a(PerformancePage.dp, Translations.y("morevisuals.budget.off"), amount31 * amount30, canvas4.a(PerformancePage.dp, (amount32 + 46.0F) * amount30), ThemeColors.na);
            } else if (!RenderBudget.c.dg()) {
               canvas4.a(PerformancePage.dp, Translations.y("morevisuals.budget.measuring"), amount31 * amount30, canvas4.a(PerformancePage.dp, (amount32 + 46.0F) * amount30), ThemeColors.ua);
            } else {
               float amount34 = BudgetFeature.z();
               float amount35 = PerformancePage.a.cd();
               float amount36 = amount35 / amount34;
               int value7 = PerformancePage.c_method96(amount36);
               String text12 = Translations.y(
                  amount36 <= 0.7F ? "morevisuals.budget.status.ok" : (amount36 <= 1.0F ? "morevisuals.budget.status.near" : "morevisuals.budget.status.over")
               );
               float amount37 = TextMetrics.a(PerformancePage.bz, text12) + 26.0F;
               float amount38 = amount31 + amount33 - amount37;
               canvas4.a(amount38 * amount30, amount32 * amount30, amount37 * amount30, 20.0F * amount30, 10.0F * amount30, Canvas.a(value7, 0.15999998F), Canvas.a(value7, 0.1F), 0, false);
               canvas4.a((amount38 + 11.0F) * amount30, (amount32 + 10.0F) * amount30, 3.5F * amount30, value7, value7, 0);
               canvas4.a(PerformancePage.bz, text12, (amount38 + 19.0F) * amount30, canvas4.a(PerformancePage.bz, (amount32 + 10.0F) * amount30), -788999);
               String text13 = PerformancePage.h(amount35) + " " + Translations.y("morevisuals.budget.ms");
               float amount39 = canvas4.a(PerformancePage.co, text13, amount31 * amount30, (amount32 + 58.0F) * amount30, -788999);
               canvas4.a(PerformancePage.c, " " + Translations.a("morevisuals.budget.of", PerformancePage.c_method95(amount34)), amount39, (amount32 + 58.0F) * amount30, ThemeColors.ua);
               float amount40 = amount32 + 70.0F;
               float amount41 = 10.0F;
               canvas4.a(amount31 * amount30, amount40 * amount30, amount33 * amount30, amount41 * amount30, 5.0F * amount30, 452984831, 318767103, 0, false);
               List<QualitySettings.Entry> items2 = PerformancePage.a.k();
               int value8 = 0;
               float[] values5 = new float[items2.size() * 4];
               int[] values6 = new int[items2.size()];
               float amount42 = amount31;
               float amount43 = amount31 + amount33;

               for (QualitySettings.Entry entry5 : items2) {
                  if (PerformancePage.a.a(entry5)) {
                     float amount44 = entry5.af() / amount34 * amount33;
                     if (!(amount44 < 0.6F) && !(amount42 >= amount43)) {
                        amount44 = Math.min(amount44, amount43 - amount42);
                        values5[value8 * 4] = amount42 * amount30;
                        values5[value8 * 4 + 1] = amount40 * amount30;
                        values5[value8 * 4 + 2] = Math.max(0.5F, amount44 - 1.5F) * amount30;
                        values5[value8 * 4 + 3] = amount41 * amount30;
                        values6[value8++] = PerformancePage.q(entry5.vz);
                        amount42 += amount44;
                     }
                  }
               }

               canvas4.a(values5, values6, value8, 2.5F * amount30);
               if (amount36 > 1.0F) {
                  canvas4.a((amount43 - 4.0F) * amount30, (amount40 - 3.0F) * amount30, 4.0F * amount30, (amount41 + 6.0F) * amount30, 2.0F * amount30, ThemeColors.kn, ThemeColors.kn, 0, false);
               }

               String text14 = Translations.a("morevisuals.budget.split", PerformancePage.h(PerformancePage.a.ar()), PerformancePage.a.de() ? PerformancePage.h(PerformancePage.a.cb()) : "—", PerformancePage.h(PerformancePage.a.c()));
               canvas4.a(PerformancePage.c, text14, amount31 * amount30, canvas4.a(PerformancePage.c, (amount32 + 96.0F) * amount30), ThemeColors.na);
               if (GpuTimer.a_recovered1.b(System.nanoTime())) {
                  canvas4.a(PerformancePage.c, Translations.y("morevisuals.budget.gpu_busy"), amount31 * amount30, canvas4.a(PerformancePage.c, (amount32 + 113.0F) * amount30), ThemeColors.jk);
               }
            }
         }
      }
   }

   private static final class Entry4 extends Element {
      private int rp;
      private static final float ag = 28.0F;
      private float hv;
      private static final float il = 64.0F;
      private static final float pr = 10.0F;
      private Translations.Mode b;
      private final float[] i = new float[40];
      private static final float nb = 22.0F;
      private final Map<Integer, String[]> ak;
      private int mc;
      private static final float ci = 54.0F;

      @Override
      protected void e(UiContext uiContext4) {
         Canvas canvas5 = uiContext4.a;
         float amount45 = uiContext4.gr;
         float amount46 = this.bounds.tx;
         float amount47 = this.bounds.nt;
         float amount48 = this.bounds.qu;
         if (TextMetrics.a_method38(PerformancePage.dz) && TextMetrics.a_method38(PerformancePage.dj) && TextMetrics.a_method38(PerformancePage.bz)) {
            float amount49 = amount46 + amount48 - 64.0F;
            float amount50 = amount49 - 10.0F;
            float amount51 = amount50 - 54.0F - 10.0F;
            float amount52 = amount51 - 54.0F - 10.0F - amount46 - 16.0F;
            canvas5.a(PerformancePage.bz, Translations.y("morevisuals.budget.col.name"), amount46 * amount45, canvas5.a(PerformancePage.bz, (amount47 + 9.0F) * amount45), ThemeColors.na);
            PerformancePage.a(canvas5, PerformancePage.bz, Translations.y("morevisuals.budget.col.cpu"), amount51, amount47 + 9.0F, amount45, ThemeColors.na);
            PerformancePage.a(canvas5, PerformancePage.bz, Translations.y("morevisuals.budget.col.gpu"), amount50, amount47 + 9.0F, amount45, ThemeColors.na);
            canvas5.a(PerformancePage.bz, Translations.y("morevisuals.budget.col.graph"), amount49 * amount45, canvas5.a(PerformancePage.bz, (amount47 + 9.0F) * amount45), ThemeColors.na);
            List<QualitySettings.Entry> items3 = PerformancePage.a.k();
            if (PerformancePage.a.at() != this.mc || amount52 != this.hv || Translations.a() != this.b) {
               this.ak.clear();
               this.mc = PerformancePage.a.at();
               this.hv = amount52;
               this.b = Translations.a();
            }

            float amount53 = 0.1F;

            for (QualitySettings.Entry entry6 : items3) {
               int value9 = RenderBudget.c.a(entry6.vz, this.i);

               for (int index2 = 0; index2 < value9; index2++) {
                  amount53 = Math.max(amount53, this.i[index2]);
               }
            }

            float[] values7 = new float[items3.size() * 20 * 4];
            int[] values8 = new int[items3.size() * 20];
            int value10 = 0;
            float amount54 = amount47 + 22.0F;

            for (QualitySettings.Entry entry7 : items3) {
               float amount55 = amount54 + 14.0F;
               if (!uiContext4.c(amount54, amount54 + 28.0F)) {
                  amount54 += 28.0F;
               } else {
                  boolean enabled3 = entry7.ae() && !entry7.cp;
                  int value11 = enabled3 ? ThemeColors.na : -788999;
                  canvas5.a((amount46 + 4.0F) * amount45, amount55 * amount45, 3.5F * amount45, enabled3 ? 1090519039 : PerformancePage.q(entry7.vz), enabled3 ? 1090519039 : PerformancePage.q(entry7.vz), 0);
                  String[] values9 = this.ak
                     .computeIfAbsent(
                        entry7.vz,
                        result2 -> new String[]{
                           a(PerformancePage.a(entry7), amount52),
                           enabled3 ? Translations.y("morevisuals.budget.off_short") : PerformancePage.h(entry7.ty),
                           enabled3 ? "" : (RenderBudget.cq() ? PerformancePage.h(entry7.c) : "—")
                        }
                     );
                  canvas5.a(PerformancePage.dz, values9[0], (amount46 + 16.0F) * amount45, canvas5.a(PerformancePage.dz, amount55 * amount45), value11);
                  if (enabled3) {
                     PerformancePage.a(canvas5, PerformancePage.bz, values9[1], amount51, amount55, amount45, ThemeColors.na);
                  } else {
                     PerformancePage.a(canvas5, PerformancePage.dj, values9[1], amount51, amount55, amount45, ThemeColors.ua);
                     PerformancePage.a(canvas5, PerformancePage.dj, values9[2], amount50, amount55, amount45, ThemeColors.ua);
                  }

                  int value12 = RenderBudget.c.a(entry7.vz, this.i);
                  int value13 = Math.min(20, value12 / 2);
                  float amount56 = 3.2F;

                  for (int index3 = 0; index3 < value13; index3++) {
                     float amount57 = Math.max(this.i[value12 - value13 * 2 + index3 * 2], this.i[value12 - value13 * 2 + index3 * 2 + 1]);
                     float amount58 = Math.max(1.0F, Math.min(1.0F, amount57 / amount53) * 16.0F);
                     values7[value10 * 4] = (amount49 + (20 - value13 + index3) * amount56) * amount45;
                     values7[value10 * 4 + 1] = (amount55 + 8.0F - amount58) * amount45;
                     values7[value10 * 4 + 2] = Math.max(1.0F, amount56 - 1.0F) * amount45;
                     values7[value10 * 4 + 3] = amount58 * amount45;
                     values8[value10++] = !enabled3 && !(amount57 <= 0.0F) ? Canvas.a(PerformancePage.q(entry7.vz), 0.85F) : 822083583;
                  }

                  amount54 += 28.0F;
               }
            }

            canvas5.a(values7, values8, value10, 0.8F * amount45);
         }
      }

      @Override
      protected void a(float amount59, float amount60, float[] values10) {
         this.rp = PerformancePage.a.k().size();
         values10[0] = 300.0F;
         values10[1] = 22.0F + Math.max(1, this.rp) * 28.0F;
      }

      Entry4() {
         this.rp = -1;
         this.ak = new HashMap();
         this.mc = -1;
         this.hv = -1.0F;
         this.b(SizeSpec.b);
      }

      private static String a(String text15, float amount61) {
         if (TextMetrics.a(PerformancePage.dz, text15) <= amount61) {
            return text15;
         }

         for (int index4 = text15.length() - 1; index4 > 1; index4--) {
            String text16 = text15.substring(0, index4).stripTrailing() + "…";
            if (TextMetrics.a(PerformancePage.dz, text16) <= amount61) {
               return text16;
            }
         }

         return "…";
      }

      @Override
      public void p_method191(float amount62) {
         if (PerformancePage.a.k().size() != this.rp) {
            this.io();
         }

         super.p_method191(amount62);
      }
   }

   private static final class Entry5 extends Element {
      private static final int dw = 240;
      private final float[] ax = new float[240];
      private static final int mw = 48;
      private final float[] v = new float[240];
      private static final int gq = 5;

      @Override
      protected void a(float amount63, float amount64, float[] values11) {
         values11[0] = 300.0F;
         values11[1] = 128.0F;
      }

      @Override
      protected void e(UiContext uiContext5) {
         Canvas canvas6 = uiContext5.a;
         float amount65 = uiContext5.gr;
         float amount66 = this.bounds.tx;
         float amount67 = this.bounds.nt;
         float amount68 = this.bounds.qu;
         if (TextMetrics.a_method38(PerformancePage.dp) && TextMetrics.a_method38(PerformancePage.dj)) {
            canvas6.a(PerformancePage.dp, Translations.y("morevisuals.budget.frame"), amount66 * amount65, canvas6.a(PerformancePage.dp, (amount67 + 9.0F) * amount65), -788999);
            FrameProfiler frameProfiler2 = RenderBudget.c;
            if (RenderBudget.cq()) {
               String text17 = Math.round(frameProfiler2.aw()) + " FPS";
               canvas6.a(PerformancePage.dj, text17, (amount66 + amount68 - TextMetrics.a(PerformancePage.dj, text17)) * amount65, canvas6.a(PerformancePage.dj, (amount67 + 9.0F) * amount65), ThemeColors.ua);
               int value14 = frameProfiler2.a(this.ax, this.v);
               float amount69 = amount67 + 26.0F;
               float amount70 = 70.0F;
               canvas6.a(amount66 * amount65, amount69 * amount65, amount68 * amount65, amount70 * amount65, 8.0F * amount65, 285212671, 150994943, 0, false);
               if (value14 >= 5) {
                  float amount71 = frameProfiler2.u(0.5F);
                  float amount72 = frameProfiler2.u(0.9F);
                  float amount73 = frameProfiler2.u(0.98999995F);
                  float amount74 = Math.max(20.0F, amount72 * 2.0F);
                  int value15 = value14 / 5;
                  int value16 = value14 - value15 * 5;
                  float amount75 = (amount68 - 8.0F) / 48.0F;
                  float amount76 = Math.max(1.0F, amount75 - 1.5F);
                  float[] values12 = new float[value15 * 8];
                  int[] values13 = new int[value15 * 2];
                  int value17 = 0;

                  for (int index5 = 0; index5 < value15; index5++) {
                     float amount77 = 0.0F;
                     float amount78 = 0.0F;

                     for (int index6 = 0; index6 < 5; index6++) {
                        amount77 = Math.max(amount77, this.ax[value16 + index5 * 5 + index6]);
                        amount78 += this.v[value16 + index5 * 5 + index6];
                     }

                     float amount79 = amount66 + 4.0F + (48 - value15 + index5) * amount75;
                     float amount80 = Math.min(1.0F, amount77 / amount74) * (amount70 - 8.0F);
                     int value18 = amount77 > amount74 ? ThemeColors.kn : (amount77 > 16.949152F ? ThemeColors.jk : ThemeColors.w(179));
                     values12[value17 * 4] = amount79 * amount65;
                     values12[value17 * 4 + 1] = (amount69 + amount70 - 4.0F - amount80) * amount65;
                     values12[value17 * 4 + 2] = amount76 * amount65;
                     values12[value17 * 4 + 3] = Math.max(1.0F, amount80) * amount65;
                     values13[value17++] = value18;
                     float amount81 = Math.min(amount80, amount78 / 5.0F / amount74 * (amount70 - 8.0F));
                     if (amount81 > 0.3F) {
                        values12[value17 * 4] = amount79 * amount65;
                        values12[value17 * 4 + 1] = (amount69 + amount70 - 4.0F - amount81) * amount65;
                        values12[value17 * 4 + 2] = amount76 * amount65;
                        values12[value17 * 4 + 3] = amount81 * amount65;
                        values13[value17++] = -3550237;
                     }
                  }

                  canvas6.a(values12, values13, value17, 1.0F * amount65);
                  float amount82 = 16.666668F;
                  if (amount82 < amount74) {
                     float amount83 = amount69 + amount70 - 4.0F - amount82 / amount74 * (amount70 - 8.0F);
                     canvas6.a((amount66 + 4.0F) * amount65, amount83 * amount65, (amount68 - 8.0F) * amount65, 1.0F * amount65, 0.0F, 1509949439, 1509949439, 0, false);
                     String text18 = "60 FPS";
                     float amount84 = TextMetrics.a(PerformancePage.bz, text18) + 10.0F;
                     float amount85 = amount66 + amount68 - 6.0F - amount84;
                     float amount86 = Math.max(amount69 + 2.0F, amount83 - 8.0F);
                     canvas6.a(amount85 * amount65, amount86 * amount65, amount84 * amount65, 16.0F * amount65, 8.0F * amount65, ThemeColors.pg, ThemeColors.pg, 0, false);
                     canvas6.a(PerformancePage.bz, text18, (amount85 + 5.0F) * amount65, canvas6.a(PerformancePage.bz, (amount86 + 8.0F) * amount65), ThemeColors.ua);
                  }

                  String text19 = Translations.a("morevisuals.budget.percentiles", PerformancePage.c_method95(amount71), PerformancePage.c_method95(amount72), PerformancePage.c_method95(amount73));
                  canvas6.a(PerformancePage.c, text19, amount66 * amount65, canvas6.a(PerformancePage.c, (amount67 + 108.0F) * amount65), ThemeColors.na);
                  String text20 = Translations.y("morevisuals.budget.legend");
                  canvas6.a(
                     (amount66 + amount68 - TextMetrics.a(PerformancePage.c, text20) - 14.0F) * amount65,
                     (amount67 + 104.0F) * amount65,
                     8.0F * amount65,
                     8.0F * amount65,
                     2.0F * amount65,
                     -3550237,
                     -3550237,
                     0,
                     false
                  );
                  canvas6.a(PerformancePage.c, text20, (amount66 + amount68 - TextMetrics.a(PerformancePage.c, text20)) * amount65, canvas6.a(PerformancePage.c, (amount67 + 108.0F) * amount65), ThemeColors.na);
               }
            }
         }
      }

      Entry5() {
         this.b(SizeSpec.b);
      }
   }
}
