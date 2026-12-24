package uwukozhurok.daamky.hud.widgets;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.KeyNames;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;

public final class KeystrokesFeature extends Feature implements HudRenderer {
   public static final String bd = "hud.keystrokes";
   private static final float nm = 34.0F;
   private final float[] cd;
   private static final float sw = 4.0F;
   private SettingTypes.BooleanSetting a_recovered1;
   private SettingTypes.BooleanSetting e_recovered1;
   private int ia;
   private final boolean[] d_recovered1;
   public int fl;
   private final QjangleHooks.MouseButton a_recovered2;
   private VanillaHudLayout.Entry e_recovered2;
   private static final float ga = 17.0F;
   public int je;
   private static final float iw = 110.0F;
   private final HudText.Entry d_recovered2 = new HudText.Entry();
   private SettingTypes.EnumSetting bi;
   private static final FontStyle cy = FontStyle.a(FontFace.GOLOS_700, 13.0F);
   private final SpringAnimation[] a_recovered3 = new SpringAnimation[8];
   private final int[] aw;
   private static final FontStyle ei = new FontStyle(FontFace.MONO_500, 10.0F, -0.020000001F, true);
   private long co;
   private SettingTypes.BooleanSetting cr;
   private static final float mp = 16.0F;
   private final long[] e_recovered3 = new long[8];
   private SettingTypes.BooleanSetting v;
   private final long[][] b;

   public void f(int value) {
      this.f(value == 0 ? 0 : 1, 1);
   }

   private void a(Canvas canvas2, KeyMapping keyBinding, int value2, float amount, float amount2, float amount3, float amount4, String text2, float amount5) {
      float amount6 = Math.max(0.0F, Math.min(1.0F, this.a_recovered3[value2].eg));
      float amount7 = amount6 * 1.5F * amount5;
      float amount8 = Math.min(8.0F * amount5, amount4 / 2.0F);
      amount2 += amount7;
      boolean enabled = this.bi.a() == KeystrokesFeature.Mode.NEON;
      if (amount6 > 0.01F) {
         canvas2.b(amount, amount2, amount3, amount4, amount8, ThemeColors.w(Math.round(128.0F * amount6)), 10.0F);
      }

      if (enabled) {
         canvas2.a(amount, amount2, amount3, amount4, amount8, ThemeColors.a(-871690732, ThemeColors.nh, amount6 * 0.9F), ThemeColors.a(-871954163, ThemeColors.z, amount6 * 0.9F), 0, false);
         canvas2.a(amount, amount2, amount3, amount4, amount8, 1.3F * amount5, ThemeColors.w(Math.round(144.0F + 111.0F * amount6)));
      } else {
         canvas2.a(amount, amount2, amount3, amount4, amount8, GlassStyle.b, 1.0F);
         if (amount6 > 0.01F) {
            canvas2.a(amount, amount2, amount3, amount4, amount8, ThemeColors.w(Math.round(112.0F * amount6)), ThemeColors.c(Math.round(58.0F * amount6)), Math.round(50.0F * amount6), false);
         }
      }

      float amount9 = (float)(System.nanoTime() - this.e_recovered3[value2]) / 1.0E9F;
      if (this.e_recovered3[value2] != 0L && amount9 < 0.3F) {
         float amount10 = amount9 / 0.3F;
         float amount11 = Math.max(amount3, amount4) * 0.6F * (1.0F - (1.0F - amount10) * (1.0F - amount10));
         canvas2.b(amount, amount2, amount3, amount4);

         try {
            canvas2.a(amount + amount3 / 2.0F - amount11, amount2 + amount4 / 2.0F - amount11, 2.0F * amount11, 2.0F * amount11, amount11, 1.6F * amount5, Canvas.a(-1, 0.55F * (1.0F - amount10)));
         } finally {
            canvas2.bm();
         }
      }

      int value3 = enabled && amount6 > 0.5F ? ThemeColors.uy : ThemeColors.a(-638323207, -1, amount6);
      String text3 = a(keyBinding, value2);
      if (text2 != null && text2.isEmpty()) {
         float amount12 = amount3 * 0.32000002F;
         canvas2.a(amount + (amount3 - amount12) / 2.0F, amount2 + amount4 / 2.0F - 1.0F * amount5, amount12, 2.0F * amount5, 1.0F * amount5, value3, value3, 0, false);
      } else {
         if (text2 == null) {
            float amount13 = canvas2.b(cy, text3);
            canvas2.a(cy, text3, amount + (amount3 - amount13) / 2.0F, canvas2.a(cy, amount2 + amount4 / 2.0F), value3);
         } else {
            float amount14 = canvas2.b(cy, text3);
            float amount15 = canvas2.b(ei, text2);
            canvas2.a(cy, text3, amount + (amount3 - amount14) / 2.0F, canvas2.a(cy, amount2 + amount4 * 0.36000004F), value3);
            canvas2.a(ei, text2, amount + (amount3 - amount15) / 2.0F, canvas2.a(ei, amount2 + amount4 * 0.7200001F), enabled && amount6 > 0.5F ? value3 : ThemeColors.ua);
         }
      }
   }

   private void c(Canvas canvas3, float amount16, float amount17, float amount18, float amount19, float amount20) {
      canvas3.a(amount16, amount17, amount18, amount19, amount19 / 2.0F, GlassStyle.b, 1.0F);
      String text4 = Translations.a("qjangle.keystrokes.best", this.ia);
      float amount21 = canvas3.b(ei, text4);
      float amount22 = amount16 + 7.0F * amount20;
      float amount23 = amount18 - 16.0F * amount20 - amount21;
      float amount24 = 0.0F;

      for (float amount25 : this.cd) {
         amount24 = Math.max(amount24, amount25);
      }

      amount24 = Math.max(amount24, 4.0F);
      float amount26 = amount23 / this.cd.length;

      for (int index = 0; index < this.cd.length; index++) {
         float amount27 = Math.max(1.0F * amount20, (amount19 - 6.0F * amount20) * this.cd[index] / amount24);
         canvas3.a(
            amount22 + index * amount26,
            amount17 + amount19 - 3.0F * amount20 - amount27,
            Math.max(1.0F * amount20, amount26 - 1.0F * amount20),
            amount27,
            0.5F * amount20,
            ThemeColors.j(230),
            ThemeColors.w(153),
            0,
            false
         );
      }

      canvas3.a(ei, text4, amount16 + amount18 - 7.0F * amount20 - amount21, canvas3.a(ei, amount17 + amount19 / 2.0F), ThemeColors.ua);
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.bi = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", KeystrokesFeature.Mode.class, KeystrokesFeature.Mode.GLASS));
      this.a_recovered1 = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".mouse", true));
      this.v = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".space", true));
      this.cr = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".shift", false));
      this.e_recovered1 = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".graph", true));
      this.e_recovered2 = VanillaHudLayout.a(
         configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 110.0F, 131.0F, (amount28, amount29, amount30) -> new float[]{amount28 - 124.0F * amount30, amount29 * 0.64000005F}
      );
   }

   @Override
   public void a(Canvas canvas4, DeltaTracker tickCounter) {
      this.d_recovered2.bg();
      Minecraft instance = Minecraft.getInstance();
      if (instance.player != null) {
         Options options2 = instance.options;
         KeyMapping[] values = new KeyMapping[]{
            options2.keyUp, options2.keyLeft, options2.keyDown, options2.keyRight, options2.keyJump, options2.keyShift, options2.keyAttack, options2.keyUse
         };
         long timestamp = System.nanoTime();

         for (int index2 = 0; index2 < values.length; index2++) {
            boolean enabled2 = values[index2].isDown();
            if (enabled2 && !this.d_recovered1[index2]) {
               this.e_recovered3[index2] = timestamp;
            }

            this.d_recovered1[index2] = enabled2;
            this.a_recovered3[index2].c(enabled2 ? 1.0F : 0.0F);
         }

         if (timestamp - this.co > 250000000L) {
            this.co = timestamp;
            System.arraycopy(this.cd, 1, this.cd, 0, this.cd.length - 1);
            int value4 = this.t(0);
            this.cd[this.cd.length - 1] = value4;
            this.ia = Math.max(this.ia, value4);
         }

         float amount31 = canvas4.d(1.0F);
         boolean enabled3 = (Boolean)this.a_recovered1.a();
         boolean enabled4 = (Boolean)this.v.a();
         boolean enabled5 = (Boolean)this.cr.a();
         boolean enabled6 = (Boolean)this.e_recovered1.a() && enabled3;
         float amount32 = 76.0F + (enabled3 ? 38.0F : 0.0F) + (enabled4 ? 21.0F : 0.0F) + (enabled5 ? 21.0F : 0.0F) + (enabled6 ? 20.0F : 0.0F) - 4.0F;
         float[] values2 = this.e_recovered2.c(canvas4.r(), canvas4.e(), amount31);
         float amount33 = VanillaHudLayout.o(values2[0] + this.e_recovered2.aj() * amount31, 110.0F * amount31, canvas4.r());
         float amount34 = VanillaHudLayout.o(values2[1] + this.e_recovered2.bl() * amount31, amount32 * amount31, canvas4.e());
         VanillaHudLayout.a(this.featureId(), amount33, amount34, 110.0F * amount31, amount32 * amount31);
         float amount35 = amount34;
         this.a(canvas4, values[0], 0, amount33 + 38.0F * amount31, amount35, 34.0F * amount31, 34.0F * amount31, null, amount31);
         amount35 += 38.0F * amount31;

         for (int index3 = 1; index3 <= 3; index3++) {
            this.a(canvas4, values[index3], index3, amount33 + (index3 - 1) * 38.0F * amount31, amount35, 34.0F * amount31, 34.0F * amount31, null, amount31);
         }

         amount35 += 38.0F * amount31;
         if (enabled3) {
            float amount36 = 53.0F;
            this.a(canvas4, values[6], 6, amount33, amount35, amount36 * amount31, 34.0F * amount31, this.t(0) + " CPS", amount31);
            this.a(canvas4, values[7], 7, amount33 + (amount36 + 4.0F) * amount31, amount35, amount36 * amount31, 34.0F * amount31, this.t(1) + " CPS", amount31);
            amount35 += 38.0F * amount31;
         }

         if (enabled4) {
            this.a(canvas4, values[4], 4, amount33, amount35, 110.0F * amount31, 17.0F * amount31, "", amount31);
            amount35 += 21.0F * amount31;
         }

         if (enabled5) {
            this.a(canvas4, values[5], 5, amount33, amount35, 110.0F * amount31, 17.0F * amount31, null, amount31);
            amount35 += 21.0F * amount31;
         }

         if (enabled6) {
            this.c(canvas4, amount33, amount35, 110.0F * amount31, 16.0F * amount31, amount31);
         }

         this.fl++;
      }
   }

   private static String a(KeyMapping keyBinding2, int value5) {
      if (value5 == 6) {
         return Translations.y("qjangle.keystrokes.lmb");
      } else if (value5 == 7) {
         return Translations.y("qjangle.keystrokes.rmb");
      } else {
         Key key = InputConstants.getKey(keyBinding2.saveString());
         if (key.getType() == Type.MOUSE) {
            return "M" + (key.getValue() + 1);
         } else {
            String text5 = KeyNames.f(key.getValue());
            if (text5.toLowerCase(Locale.ROOT).contains("shift")) {
               return "Shift";
            } else if (text5.toLowerCase(Locale.ROOT).contains("control")) {
               return "Ctrl";
            } else {
               return value5 >= 4 ? text5 : (text5.length() > 5 ? text5.substring(0, 5) : text5);
            }
         }
      }
   }

   public KeystrokesFeature() {
      super(FeatureDescriptor.b("hud.keystrokes").a(FeatureCategory.RENDER).a("grid").a(0, 0).c("keystrokes", "keys", "cps", "клавиатура", "клавиши", "кпс", "клики").a());
      this.d_recovered1 = new boolean[8];
      this.b = new long[2][64];
      this.aw = new int[2];
      this.cd = new float[24];
      this.a_recovered2 = this::f;

      for (int index4 = 0; index4 < this.a_recovered3.length; index4++) {
         this.a_recovered3[index4] = this.d_recovered2.a(0.0F, SpringPreset.SNAPPY);
      }
   }

   public int t(int value6) {
      long timestamp2 = System.nanoTime();
      int value7 = 0;

      for (long time : this.b[value6]) {
         if (time != 0L && timestamp2 - time < 1000000000L) {
            value7++;
         }
      }

      return value7;
   }

   private void f(int value8, int value9) {
      if (value9 == 1 && Minecraft.getInstance().screen == null) {
         int value10 = value8 == 0 ? 0 : (value8 == 1 ? 1 : -1);
         if (value10 >= 0) {
            this.b[value10][this.aw[value10]++ % this.b[value10].length] = System.nanoTime();
            this.je++;
         }
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.d_recovered2.br();
      QjangleHooks.mouseButton = this.a_recovered2;
   }

   @Override
   protected void ah() {
      if (QjangleHooks.mouseButton == this.a_recovered2) {
         QjangleHooks.mouseButton = null;
      }
   }

   public enum Mode {
      GLASS,
      NEON;
   }
}
