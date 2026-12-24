package uwukozhurok.daamky.cosmetics.wardrobe;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.ui.common.UiActions;
import uwukozhurok.daamky.ui.controls.ButtonControl;
import uwukozhurok.daamky.ui.controls.SpacerControl;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.Setting;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.FlexLayout;
import uwukozhurok.daamky.ui.layout.UiInput;
import uwukozhurok.daamky.ui.layout.ScrollContainer;
import uwukozhurok.daamky.ui.layout.ElementStyle;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.ui.layout.SizeSpec;
import uwukozhurok.daamky.ui.settings.SettingsSidebar;

final class WardrobeDetails {
   private final List<Object[]> ag_recovered1;
   private static final FontStyle az = new FontStyle(FontFace.MONO_500, 11.0F, 0.18F, false);
   private int pq = -1;
   private static final FontStyle bc = FontStyle.a(FontFace.GOLOS_700, 17.0F);
   private float ne;
   static int yi;
   private long i;
   static final float ac = 24.0F;
   private static final FontStyle ay = FontStyle.a(FontFace.GOLOS_500, 13.5F);
   private @Nullable UiInput a_recovered1;
   private static final FontStyle ck = FontStyle.a(FontFace.GOLOS_400, 12.0F);
   private final SpringAnimation ag_recovered2;
   static final float op = 392.0F;
   private float pw;
   private @Nullable String d;
   private boolean dl;
   private @Nullable SettingsSidebar a_recovered2;

   WardrobeDetails() {
      this.ag_recovered1 = new ArrayList();
      this.ag_recovered2 = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      this.pw = -1.0F;
      this.ne = -1.0F;
   }

   boolean cw() {
      return this.a_recovered1 != null && !this.dl;
   }

   int ac() {
      return this.cw() ? this.pq : -1;
   }

   float @Nullable [] d(float amount) {
      SettingsSidebar a_recovered22 = this.a_recovered2;
      return this.a_recovered1 != null && a_recovered22 != null && !this.dl
         ? new float[]{a_recovered22.bounds.tx * amount, a_recovered22.bounds.nt * amount, a_recovered22.bounds.qu * amount, a_recovered22.bounds.mj * amount}
         : null;
   }

   boolean b(double amount2, double amount3, float amount4, int value, int value2) {
      UiInput a_recovered12 = this.a_recovered1;
      return a_recovered12 != null && a_recovered12.a((float)(amount2 / amount4), (float)(amount3 / amount4), value, value2);
   }

   int ap() {
      int value3 = 0;

      for (Object[] values : this.ag_recovered1) {
         if (values[1] instanceof Setting) {
            value3++;
         }
      }

      return value3;
   }

   boolean a(double amount5, double amount6, float amount7) {
      float[] values2 = this.d(amount7);
      return values2 != null && amount5 >= values2[0] && amount5 <= values2[0] + values2[2] && amount6 >= values2[1] && amount6 <= values2[1] + values2[3];
   }

   boolean cn() {
      return this.a_recovered1 != null && !this.dl && this.a_recovered1.d() != null;
   }

   void hz() {
      if (this.a_recovered1 != null && !this.dl) {
         this.dl = true;
         this.ag_recovered2.c(0.0F);
         UiFeedback.a(UiFeedback.State.COLLAPSE);
      }
   }

   void a(int value4, String text2, String text3, Set items) {
      Feature feature2 = ClientRuntime.a_method249().b(text2);
      if (feature2 != null) {
         boolean enabled = this.cw();
         this.pq = value4;
         this.d = text2;
         this.dl = false;
         this.ag_recovered1.clear();
         Element element = new Element().a(FlexLayout.b(0.0F).a(ElementStyle.Alignment.CENTER));
         SettingsSidebar settingsSidebar = (SettingsSidebar)element.c(new SettingsSidebar(SettingsSidebar.Mode.CARD, 14.0F));
         settingsSidebar.a(FlexLayout.a(12.0F)).setPadding(16.0F, 18.0F);
         settingsSidebar.b(SizeSpec.a(392.0F));
         Element element2 = settingsSidebar.c(new Element().a(FlexLayout.b(10.0F).a(ElementStyle.Alignment.CENTER)));
         element2.a_recovered2.dc = 0.0F;
         Element element3 = element2.c(new Element().a(FlexLayout.a(4.0F)).b(1.0F));
         element3.a_recovered2.dc = 1.0F;
         element3.a_recovered2.mg = 0.0F;
         element3.c(new SpacerControl(() -> Translations.y(text3).toUpperCase(Locale.ROOT) + "  ·  " + Translations.y("qjangle.wardrobe.tune.overline"), az, ThemeColors.nh));
         element3.c(new SpacerControl(() -> Translations.y("qjangle.feature." + text2), bc, -788999));
         element2.c(new ButtonControl(() -> "", ButtonControl.Mode.GHOST, this::hz).a(Icon.CLOSE).a(30.0F));
         Element element4 = new Element().a(FlexLayout.a(12.0F));
         UiActions.a(element4, feature2, this.ag_recovered1, ay, -554437127, setting -> items.contains(setting.ce), () -> {});
         if (element4.children().isEmpty()) {
            element4.c(new SpacerControl(() -> Translations.y("qjangle.wardrobe.tune.empty"), ay, ThemeColors.ua));
         }

         ScrollContainer scrollContainer = (ScrollContainer)settingsSidebar.c(new ScrollContainer(element4));
         scrollContainer.a_recovered2.dc = 1.0F;
         Element element5 = settingsSidebar.c(new SpacerControl(() -> Translations.y("qjangle.wardrobe.tune.hint"), ck, ThemeColors.na));
         element5.a_recovered2.dc = 0.0F;
         this.a_recovered1 = new UiInput(element);
         this.a_recovered2 = settingsSidebar;
         this.pw = -1.0F;
         this.ne = -1.0F;
         if (!enabled) {
            this.ag_recovered2.a_method1(0.0F);
         }

         this.ag_recovered2.c(1.0F);
         yi++;
         UiFeedback.a(UiFeedback.State.EXPAND);
      }
   }

   boolean bu() {
      return this.a_recovered1 != null && this.a_recovered1.e() != null;
   }

   void a(Canvas canvas2, float amount8, float amount9, float amount10, float amount11, float amount12) {
      UiInput a_recovered13 = this.a_recovered1;
      if (a_recovered13 != null) {
         long timestamp = System.nanoTime();
         float amount13 = this.i == 0L ? 0.0F : Math.min(0.05F, (float)(timestamp - this.i) / 1.0E9F);
         this.i = timestamp;
         this.ag_recovered2.s(amount13);
         if (this.dl && this.ag_recovered2.eg <= 0.01F) {
            this.dz();
         } else {
            float amount14 = amount9 / amount8;
            float amount15 = amount10 / amount8;
            float amount16 = amount15 - 48.0F;
            Element element6 = a_recovered13.b;
            if (amount11 != this.pw) {
               this.pw = amount11;
               element6.a_recovered2.a_recovered1.jg = amount11;
               element6.io();
            }

            SettingsSidebar a_recovered23 = this.a_recovered2;
            if (a_recovered23 != null && amount16 != this.ne) {
               this.ne = amount16;
               a_recovered23.a_recovered2.kx = amount16;
               a_recovered23.io();
            }

            UiActions.b(this.ag_recovered1);
            a_recovered13.a(amount14, amount15);
            a_recovered13.h(amount13);
            float amount17 = Math.max(0.0F, Math.min(1.0F, this.ag_recovered2.eg));
            float amount18 = Canvas.sa;
            Matrix3x2fStack matrices = canvas2.a_method108().pose();
            matrices.pushMatrix();

            try {
               Canvas.sa = amount18 * amount17;
               matrices.translate(-(1.0F - amount17) * 14.0F * amount8, 0.0F);
               a_recovered13.c(canvas2, amount8, amount12);
            } finally {
               matrices.popMatrix();
               Canvas.sa = amount18;
            }
         }
      }
   }

   @Nullable String dr() {
      return this.cw() ? this.d : null;
   }

   void a(double amount19, double amount20, float amount21, int value5) {
      UiInput a_recovered14 = this.a_recovered1;
      if (a_recovered14 != null) {
         a_recovered14.q(value5);
         a_recovered14.d_method61((float)(amount19 / amount21), (float)(amount20 / amount21));
      }
   }

   boolean a(double amount22, double amount23, float amount24, double amount25) {
      UiInput a_recovered15 = this.a_recovered1;
      return a_recovered15 != null && !this.dl && a_recovered15.a((float)(amount22 / amount24), (float)(amount23 / amount24), (float)amount25);
   }

   boolean c(int value6, int value7) {
      UiInput a_recovered16 = this.a_recovered1;
      return a_recovered16 != null && !this.dl && a_recovered16.a(value6, value7);
   }

   boolean b(int value8) {
      UiInput a_recovered17 = this.a_recovered1;
      return a_recovered17 != null && !this.dl && a_recovered17.h(value8);
   }

   void dz() {
      this.a_recovered1 = null;
      this.a_recovered2 = null;
      this.dl = false;
      this.ag_recovered2.a_method1(0.0F);
   }

   boolean a(double amount26, double amount27, float amount28, int value9, int value10) {
      UiInput a_recovered18 = this.a_recovered1;
      return a_recovered18 != null && !this.dl && a_recovered18.b((float)(amount26 / amount28), (float)(amount27 / amount28), value9, value10);
   }
}
