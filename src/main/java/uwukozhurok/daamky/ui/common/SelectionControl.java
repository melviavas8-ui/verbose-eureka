package uwukozhurok.daamky.ui.common;

import java.util.Locale;
import net.minecraft.client.gui.render.TextureSetup;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.Setting;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.TextMetrics;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.ui.layout.FocusRing;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;
import uwukozhurok.daamky.ui.settings.SettingsScreen;

public final class SelectionControl extends Element {
   private int of;
   private final SettingTypes.EnumSetting q;
   private float nk;
   private final float hj;
   private final SpringAnimation au = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   private float aw;
   private int pw;
   private final Enum[] a;
   private final float bf;
   private final FocusRing j = new FocusRing();

   @Override
   public void a(LayoutMetrics layoutMetrics, boolean enabled) {
      int value = this.b(layoutMetrics.bm, layoutMetrics.po);
      if (enabled && value >= 0) {
         this.v(value);
      }
   }

   private int bl() {
      return this.q.a() instanceof Enum result ? result.ordinal() : 0;
   }

   @Override
   protected void a(float amount, float amount2, float[] values) {
      float amount3 = Float.isInfinite(amount) ? 5.0F * this.bf + 4.0F * this.hj : amount;
      this.of = Math.max(1, (int)Math.floor((amount3 + this.hj) / (this.bf + this.hj)));
      this.aw = (amount3 - this.hj * (this.of - 1)) / this.of;
      this.nk = this.aw * 0.8600001F;
      int value2 = (this.a.length + this.of - 1) / this.of;
      values[0] = amount3;
      values[1] = value2 * this.nk + (value2 - 1) * this.hj;
   }

   public static boolean b(Setting setting2) {
      return setting2 instanceof SettingTypes.EnumSetting enumSetting && enumSetting.options().length >= 2 && TextureCache.a(setting2) * 2 >= enumSetting.options().length;
   }

   @Override
   protected void a(UiContext uiContext) {
      this.j.a(uiContext, this.bounds, 12.0F);
   }

   @Override
   public void p_method191(float amount4) {
      this.pw = this.bc_method55() ? this.b(this.ai(), this.ab()) : -1;
      this.au.c(this.pw >= 0 ? 1.0F : 0.0F);
      this.au.s(amount4);
      this.j.b(amount4, this.ei());
      super.p_method191(amount4);
   }

   private String d(int value3) {
      return Translations.y("qjangle.setting." + this.q.ce + "." + this.a[value3].name().toLowerCase(Locale.ROOT));
   }

   @Override
   public boolean e(int value4, int value5) {
      int value6 = this.bl();
      switch (value4) {
         case 32:
         case 257:
         case 335:
            return true;
         case 262:
            this.v(Math.min(this.a.length - 1, value6 + 1));
            break;
         case 263:
            this.v(Math.max(0, value6 - 1));
            break;
         case 264:
            this.v(Math.min(this.a.length - 1, value6 + this.of));
            break;
         case 265:
            this.v(Math.max(0, value6 - this.of));
            break;
         default:
            return false;
      }

      return true;
   }

   private void v(int value7) {
      if (value7 >= 0 && value7 < this.a.length && value7 != this.bl()) {
         this.q.a_method80(this.a[value7]);
         UiFeedback.a(UiFeedback.State.SNAP);
      }
   }

   @Override
   protected void e(UiContext uiContext2) {
      Canvas canvas2 = uiContext2.a;
      float amount5 = uiContext2.gr;
      int value8 = this.bl();

      for (int index = 0; index < this.a.length; index++) {
         int value9 = index % this.of;
         int value10 = index / this.of;
         float amount6 = this.bounds.tx + value9 * (this.aw + this.hj);
         float amount7 = this.bounds.nt + value10 * (this.nk + this.hj);
         float amount8 = amount6 * amount5;
         float amount9 = amount7 * amount5;
         float amount10 = this.aw * amount5;
         float amount11 = this.nk * amount5;
         float amount12 = 12.0F * amount5;
         boolean enabled2 = index == value8;
         boolean enabled3 = index == this.pw;
         if (enabled2) {
            canvas2.b(amount8, amount9, amount10, amount11, amount12, ThemeColors.w(153), 10.0F);
         }

         TextureSetup textureSetup = TextureCache.a_method236(this.q, this.a[index]);
         if (textureSetup != null) {
            FeatureCardRenderer.a(canvas2, textureSetup, null, Icon.SPARK, amount8, amount9, amount10, amount11, amount12, 0.0F, true, 1.0F);
         } else {
            canvas2.a(amount8, amount9, amount10, amount11, amount12, ThemeColors.a(-15460570, ThemeColors.z, 0.25F), -16118764, 30, false);
         }

         float amount13 = Math.min(amount11 * 0.5F, 26.0F * amount5);
         canvas2.a(amount8, amount9 + amount11 - amount13, amount10, amount13, amount12, 526870, -435680746, 0, false, 48);
         if (TextMetrics.a_method38(UiTypography.eo)) {
            String text2 = this.d(index);
            float amount14 = TextMetrics.a(UiTypography.eo, text2);
            float amount15 = this.aw - 8.0F;
            if (amount14 > amount15) {
               text2 = (String)UiTypography.a(UiTypography.eo, text2, amount15, 1).get(0);
            }

            amount14 = TextMetrics.a(UiTypography.eo, text2);
            canvas2.a(UiTypography.eo, text2, (amount6 + (this.aw - amount14) * 0.5F) * amount5, canvas2.a(UiTypography.eo, amount9 + amount11 - amount13 * 0.48000002F), -788999);
         }

         if (enabled2) {
            canvas2.a(amount8, amount9, amount10, amount11, amount12, canvas2.d(2.0F), ThemeColors.ws);
         } else {
            canvas2.a(amount8, amount9, amount10, amount11, amount12, canvas2.d(1.0F), enabled3 ? 1728053247 : 620756991);
         }
      }
   }

   public SelectionControl(SettingTypes.EnumSetting enumSetting2, float amount16, float amount17) {
      this.pw = -1;
      this.of = 1;
      this.q = enumSetting2;
      this.a = enumSetting2.options();
      this.bf = amount16;
      this.hj = amount17;
      this.c(true);
   }

   private int b(float amount18, float amount19) {
      float amount20 = amount18 - this.bounds.tx;
      float amount21 = amount19 - this.bounds.nt;
      if (!(amount20 < 0.0F) && !(amount21 < 0.0F)) {
         int value11 = (int)(amount20 / (this.aw + this.hj));
         int value12 = (int)(amount21 / (this.nk + this.hj));
         if (value11 < this.of && !(amount20 - value11 * (this.aw + this.hj) > this.aw) && !(amount21 - value12 * (this.nk + this.hj) > this.nk)) {
            int value13 = value12 * this.of + value11;
            return value13 < this.a.length ? value13 : -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   @Override
   protected void r_method50() {
      this.of = Math.max(1, (int)Math.floor((this.bounds.qu + this.hj) / (this.bf + this.hj)));
      this.aw = (this.bounds.qu - this.hj * (this.of - 1)) / this.of;
      this.nk = this.aw * 0.8600001F;
   }

   @Override
   public String ci() {
      return Translations.y(SettingsScreen.e(this.q)) + ": " + this.d(this.bl());
   }

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics2) {
      return this.b(layoutMetrics2.bm, layoutMetrics2.po) >= 0;
   }
}
