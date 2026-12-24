package uwukozhurok.daamky.system;

import java.util.Locale;
import daamky.ua.api.theme.ThemeManager;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.Setting;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;
import uwukozhurok.daamky.events.Subscriptions;

public final class ThemeFeature extends Feature {
   private SettingTypes.FloatSetting be_recovered1;
   public static final String co = "system.theme";
   private SettingTypes.EnumSetting be_recovered2;
   private SettingTypes.EnumSetting ac;
   private SettingTypes.EnumSetting k;
   private SettingTypes.BooleanSetting s;
   private SettingTypes.FloatSetting aq;
   private SettingTypes.FloatSetting ak;
   private SettingTypes.FloatSetting i;
   private static boolean fy;
   private SettingTypes.EnumSetting ax;

   @Override
   protected void a(ConfigManager configManager) {
      this.ac = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".preset", ThemeFeature.Mode3.class, ThemeFeature.Mode3.MIDNIGHT));
      this.aq = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".hue", 0.0F, 359.0F, 218.0F, 1.0F).a(result -> Math.round(result) + "°"));
      this.ax = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".shimmer", ThemeFeature.Preset.class, ThemeFeature.Preset.NONE));
      this.i = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".second", 0.0F, 359.0F, 270.0F, 1.0F).a(result2 -> Math.round(result2) + "°"));
      this.ak = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".speed", 2.0F, 20.0F, 6.0F, 0.5F).a(result3 -> String.format(Locale.ROOT, "%.1f с", result3).replace('.', ','))
      );
      this.be_recovered1 = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".glow", 0.0F, 1.5F, 1.0F, 0.05F).a(result4 -> Math.round(result4 * 100.0F) + " %")
      );
      this.be_recovered2 = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".glass", ThemeFeature.Mode.class, ThemeFeature.Mode.DARK));
      this.k = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".backdrop", ThemeFeature.Mode2.class, ThemeFeature.Mode2.GLOW));
      this.s = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".lit", true));
      // Old Exiled-only colors stay readable in profiles, but Appearance is authoritative.
      this.ac.a(() -> false);
      this.aq.a(() -> false);
      // Keep the old persisted keys for existing profiles, but do not expose secret controls.
      this.ax.a(() -> false);
      this.i.a(() -> false);
      this.ak.a(() -> false);
   }

   private void d(boolean enabled) {
      ThemeColors.b(this.ax(), enabled);
      ThemeColors.yh = ThemeColors.a((Float)this.i.a() / 360.0F, 0.55F, 1.0F);
      ThemeColors.yp = ((ThemeFeature.Preset)this.ax.a()).ordinal();
      ThemeColors.qx = (Float)this.ak.a();
      ThemeColors.mb = (Float)this.be_recovered1.a();

      ThemeColors.i(switch ((ThemeFeature.Mode)this.be_recovered2.a()) {
         case DARK -> -1944972003;
         case DEEP -> -1039528943;
         case TINTED -> -1644167168 | ThemeColors.a(-15592163, 0xFF000000 | this.ax(), 0.21999998F) & 16777215;
      });
   }

   public ThemeFeature() {
      super(FeatureDescriptor.b("system.theme").a(FeatureCategory.SETTINGS).a("drop").a(0, 0).b(false).a(true).c("theme", "тема", "цвет", "акцент", "accent", "colour").a());
   }

   public static boolean isHiddenSetting(String key) {
      return key.equals("system.theme.preset") || key.equals("system.theme.hue")
         || key.equals("system.theme.shimmer") || key.equals("system.theme.second") || key.equals("system.theme.speed");
   }

   // Existing UI/command callers use the old method name for hidden theme keys.
   public static boolean isSecretSetting(String key) {
      return isHiddenSetting(key);
   }

   /** Called by the shared Appearance palette, including changes made in Legacy/Darklayer. */
   public static void appearanceChanged() {
      if (ClientRuntime.u()
         && ClientRuntime.a_method249().b(co) instanceof ThemeFeature theme
         && theme.s != null && ClientRuntime.a_method249().c(co)) {
         // Applies tint, glow and the new base accent without changing the secret shimmer mode.
         theme.d(false);
      } else {
         ThemeColors.b(ThemeManager.current().accent().getRGB(), false);
      }
   }

   /** The old shimmer value is the source of truth, so old RGB profiles can be disabled. */
   public static boolean toggleRainbow() {
      if (!(ClientRuntime.a_method249().b(co) instanceof ThemeFeature theme) || theme.ax == null) {
         throw new IllegalStateException("Theme is not ready");
      }
      boolean enable = theme.ax.a() == Preset.NONE;
      theme.ax.a_method80(enable ? Preset.RAINBOW : Preset.NONE);
      if (enable && !ClientRuntime.a_method249().c(co)) {
         ClientRuntime.a_method249().g(co, true);
      }
      if (ClientRuntime.a_method249().c(co)) {
         theme.d(true);
         ThemeColors.z();
      } else {
         ThemeColors.yp = 0;
      }
      return enable;
   }

   public static void ev() {
      if (ClientRuntime.a_method249().b("system.theme") instanceof ThemeFeature themeFeature && themeFeature.ac.a() != ThemeFeature.Mode3.CUSTOM) {
         {
            themeFeature.ac.a_method80(ThemeFeature.Mode3.CUSTOM);
         }
      }
   }

   public static ThemeFeature.Mode2 a() {
      return ClientRuntime.a_method249().b("system.theme") instanceof ThemeFeature themeFeature2 && themeFeature2.k != null ? (ThemeFeature.Mode2)themeFeature2.k.a() : ThemeFeature.Mode2.GLOW;
   }

   public static void k(boolean enabled2) {
      if (ClientRuntime.a_method249().b("system.theme") instanceof ThemeFeature themeFeature3 && themeFeature3.s != null) {
         themeFeature3.s.a_method80(enabled2);
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.d(true);
      if (!fy) {
         {
            fy = true;
            ClientRuntime.a_method244().c(ThemeFeature::c);
         }
      }
   }

   public static boolean bb() {
      return !(ClientRuntime.a_method249().b("system.theme") instanceof ThemeFeature themeFeature4 && themeFeature4.s != null && !(Boolean)themeFeature4.s.a());
   }

   private static void c(Setting setting) {
      if (setting.ce.startsWith("system.theme.")) {
         Feature feature = ClientRuntime.a_method249().b("system.theme");
         if (feature instanceof ThemeFeature) {
            ThemeFeature themeFeature5;
            {
               themeFeature5 = (ThemeFeature)feature;
               if (!ClientRuntime.a_method249().c("system.theme")) {
                  return;
               }
            }

            themeFeature5.d(false);
            return;
         }
      }
   }

   @Override
   protected void ah() {
      ThemeColors.b(this.ax(), false);
      ThemeColors.yp = 0;
      ThemeColors.mb = 1.0F;
      ThemeColors.i(-1944972003);
   }

   public int ax() {
      return ThemeManager.current().accent().getRGB() & 16777215;
   }

   public enum Mode {
      DARK,
      DEEP,
      TINTED;
   }

   public enum Mode2 {
      WORLD,
      BLUR,
      GLOW;
   }

   public enum Preset {
      NONE,
      DUO,
      RAINBOW;

      
   }

   public enum Mode3 {
      MERCURY(8381439),
      DAWN(16757898),
      MIDNIGHT(0x6991FF),
      MINT(6219444),
      ROSE(16747962),
      EMBER(16748894),
      AMETHYST(10183679),
      CUSTOM(0);

      public final int qk;

      Mode3(int value) {
         this.qk = value;
      }
   }
}

