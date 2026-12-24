package uwukozhurok.daamky.system;

import java.util.Set;
import net.minecraft.client.Minecraft;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.combat.HitColorFeature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.Setting;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.island.IslandNotification;
import uwukozhurok.daamky.island.NotificationQueue;

public final class AccessibilityFeature extends Feature {
   public static int pc;
   private long r_recovered1;
   static final Set d;
   private static boolean gp;
   private SettingTypes.EnumSetting ay;
   private SettingTypes.FloatSetting q;
   private SettingTypes.BooleanSetting u;
   private SettingTypes.BooleanSetting ce;
   private SettingTypes.FloatSetting r_recovered2;
   public static final String dp;
   private SettingTypes.BooleanSetting ch;
   private SettingTypes.BooleanSetting cm;
   private long k;
   private SettingTypes.BooleanSetting bl;

   @Override
   protected void ah() {
      boolean enabled = ClientSettings.db != 1.0F || ((ClientSettings.tw != 1.0F));
      ClientSettings.hb();
      ThemeColors.a(false, ClientSettings.Mode.NORMAL);
      HitColorFeature.fw();
      if (enabled) {
         aq();
      }
   }

   private static void aq() {
      Minecraft instance = Minecraft.getInstance();
      instance.execute(() -> {
         if (instance.screen != null) {
            {
               instance.screen.resize(instance.getWindow().getGuiScaledWidth(), instance.getWindow().getGuiScaledHeight());
            }
         }
      });
   }

   private static void a(Feature feature) {
      if (d.contains(feature.featureId()) && ClientRuntime.a_method249().c(feature.featureId())) {
         Feature feature2 = ClientRuntime.a_method249().b("system.accessibility");
         if (feature2 instanceof AccessibilityFeature) {
            AccessibilityFeature accessibilityFeature;
            {
               accessibilityFeature = (AccessibilityFeature)feature2;
               if (!ClientRuntime.a_method249().c("system.accessibility")) {
                  return;
               }
            }

            if (System.nanoTime() >= accessibilityFeature.r_recovered1 && !(Boolean)accessibilityFeature.ce.a() && !ClientSettings.em) {
               accessibilityFeature.ce.a_method80(true);
               pc++;
               NotificationQueue.a_method204(
                  IslandNotification.a(
                     "system.accessibility.flashes",
                     75,
                     6.0F,
                     IslandNotification.Preset.REGULAR,
                     null,
                     Translations.y("qjangle.accessibility.flash_warning"),
                     Translations.y("qjangle.accessibility.flash_hint"),
                     IslandNotification.Mode.INFO
                  )
               );
            }
         }
      }
   }

   public AccessibilityFeature() {
      super(
         FeatureDescriptor.b("system.accessibility")
            .a(FeatureCategory.SETTINGS)
            .a("eye")
            .a(0, 0)
            .b(false)
            .a(true)
            .c(
               "accessibility",
               "доступность",
               "контраст",
               "contrast",
               "дальтонизм",
               "colour blind",
               "вспышки",
               "flashes",
               "движение",
               "motion",
               "масштаб",
               "scale",
               "размер текста",
               "диктор",
               "narrator"
            )
            .a()
      );
   }

   private void dp() {
      if (this.k != 0L
         && ((System.nanoTime() >= this.k))) {
         this.k = 0L;
         this.l(true);
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      {
         this.q = (SettingTypes.FloatSetting)configManager.a_method105(
            new SettingTypes.FloatSetting(this.featureId() + ".ui_scale", 50.0F, 200.0F, 100.0F, 5.0F).a(result -> Math.round(result) + " %")
         );
         this.r_recovered2 = (SettingTypes.FloatSetting)configManager.a_method105(
            new SettingTypes.FloatSetting(this.featureId() + ".text_scale", 80.0F, 150.0F, 100.0F, 5.0F).a(result2 -> Math.round(result2) + " %")
         );
         this.u = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".contrast", false));
         this.ay = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".palette", ClientSettings.Mode.class, ClientSettings.Mode.NORMAL));
         this.cm = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".no_flash", false));
         this.bl = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".less_motion", false));
         this.ch = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".narrate", false));
         this.ce = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".warned", false));
         this.ce.a(() -> false);
      }
   }

   static {
      {
         dp = "system.accessibility";
         d = Set.of("combat.totem", "combat.hit_color", "world.weather", "player.hand_shader");
      }
   }

   public static void cw() {
      if (ClientRuntime.a_method249().b("system.accessibility") instanceof AccessibilityFeature accessibilityFeature2) {
         accessibilityFeature2.ce.a_method80(false);
         accessibilityFeature2.r_recovered1 = 0L;
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.l(true);
      this.r_recovered1 = System.nanoTime() + 3000000000L;
      subscriptions.a(ClientTickChannel.a, client2 -> this.dp());
      if (!gp) {
         {
            gp = true;
            ClientRuntime.a_method244().c(AccessibilityFeature::d);
            ClientRuntime.a_method249().onToggle(AccessibilityFeature::a);
         }
      }
   }

   private static void d(Setting setting) {
      if (setting.ce.startsWith("system.accessibility.")
         && ClientRuntime.a_method249().b("system.accessibility") instanceof AccessibilityFeature accessibilityFeature3
         && ClientRuntime.a_method249().c("system.accessibility")) {
         if (!setting.ce.endsWith(".ui_scale") && !setting.ce.endsWith(".text_scale")) {
            accessibilityFeature3.l(false);
         } else {
            accessibilityFeature3.k = System.nanoTime() + 600000000L;
         }
      }
   }

   private void l(boolean enabled2) {
      boolean enabled3 = ClientSettings.em;
      ClientSettings.ca = (Boolean)this.u.a();
      ClientSettings.a = (ClientSettings.Mode)this.ay.a();
      ClientSettings.em = (Boolean)this.cm.a();
      ClientSettings.bc = (Boolean)this.bl.a();
      ClientSettings.t = (Boolean)this.ch.a();
      ThemeColors.a(ClientSettings.ca, ClientSettings.a);
      if (enabled3 != ClientSettings.em) {
         HitColorFeature.fw();
      }

      if (enabled2) {
         float amount = (Float)this.q.a() / 100.0F;
         float amount2 = (Float)this.r_recovered2.a() / 100.0F;
         if (amount != ClientSettings.db || amount2 != ClientSettings.tw) {
            ClientSettings.db = amount;
            ClientSettings.tw = amount2;
            aq();
         }
      }
   }
}
