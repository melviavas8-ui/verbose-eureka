package uwukozhurok.daamky.ui.common;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.DaamkyClient;
import uwukozhurok.daamky.menu.MainMenuFeature;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.hud.editor.HudEditorScreen;
import uwukozhurok.daamky.ui.controls.ValueControl;
import uwukozhurok.daamky.ui.controls.SpacerControl;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.Setting;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.SplitLayout;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.cosmetics.wardrobe.WardrobeScreen;
import uwukozhurok.daamky.system.ThemeFeature;
import uwukozhurok.daamky.system.ProfileManager;
import uwukozhurok.daamky.island.IslandFeature;
import uwukozhurok.daamky.commands.CommandParser;
import uwukozhurok.daamky.ui.settings.ConfigProfilesPage;
import uwukozhurok.daamky.ui.settings.CompatibilityPage;
import uwukozhurok.daamky.ui.settings.SettingsScreen;

public final class UiActions {
   public static boolean cy() {
      return Minecraft.getInstance().level != null;
   }

   private UiActions() {
   }

   public static void a(String text2, UiActions.Handler handler) {
      Minecraft instance = Minecraft.getInstance();
      switch (text2) {
         case "hudedit":
            instance.setScreen(new HudEditorScreen(handler.a()));
            break;
         case "wardrobe":
            instance.setScreen(new WardrobeScreen(handler.a()));
            break;
         case "configs":
            Feature feature2 = ClientRuntime.a_method249().b("system.configs");
            if (feature2 != null) {
               handler.c(feature2);
            }
            break;
         case "budget":
            handler.af();
            handler.a(FeatureCategory.SETTINGS);
            break;
         default:
            if (text2.startsWith("open:")) {
               Feature feature3 = ClientRuntime.a_method249().b(text2.substring(5));
               if (feature3 != null) {
                  handler.c(feature3);
               }
            }
      }
   }

   public static void k_method275(String text3) {
      c("reset", text3);
   }

   public static boolean a(String text4) {
      return ClientRuntime.a_method249().l(text4);
   }

   private static void a(SettingTypes.EnumSetting enumSetting, String text5) {
      for (Enum result : enumSetting.options()) {
         if (result.name().equals(text5)) {
            enumSetting.a_method80(result);
         }
      }
   }

   public static void a(CommandParser.Data2 data2, boolean enabled2, UiActions.Handler handler2) {
      Feature feature4 = data2.feature();
      switch (data2.kind()) {
         case ACTION:
            String text6 = data2.action();
            String text7 = data2.argument();
            if (!"on".equals(text6) && !"off".equals(text6)) {
               if ("theme".equals(text6) && text7 != null) {
                  if (ClientRuntime.a_method244().b("system.theme.preset") instanceof SettingTypes.EnumSetting enumSetting2) {
                     a(enumSetting2, text7);
                  }
               } else if ("light".equals(text6)) {
                  Path path = ClientRuntime.a_method247().c();
                  boolean enabled3 = Files.exists(path.resolve("profiles").resolve("light.json"));
                  DaamkyClient.a("light", enabled3 ? null : ProfileManager.a("light", ClientRuntime.a_method244().d()));
               } else {
                  if ("lags".equals(text6)) {
                     handler2.af();
                     handler2.a(FeatureCategory.SETTINGS);
                     return;
                  }

                  if ("tip".equals(text6)) {
                     return;
                  }

                  if (text6 != null && text6.startsWith("reset")) {
                     String text8 = text6 + ":" + text7;
                     if (!text8.equals(handler2.ae())) {
                        handler2.an(text8);
                        UiFeedback.a(UiFeedback.State.PRESS);
                        handler2.bb();
                        return;
                     }

                     handler2.an(null);
                     c(text6, text7);
                  } else if ("timer".equals(text6) && text7 != null) {
                     int value = text7.indexOf(124);
                     IslandFeature.a(Long.parseLong(text7.substring(0, value)), text7.substring(value + 1));
                  } else if ("timer_stop".equals(text6)) {
                     IslandFeature.es();
                  } else if ("code".equals(text6)) {
                     ConfigProfilesPage.a(ClientRuntime.a_method247().c(), Minecraft.getInstance().keyboardHandler.getClipboard());
                  } else if ("profile".equals(text6) && text7 != null) {
                     Path path2 = ClientRuntime.a_method247().c();
                     boolean enabled4 = Files.exists(path2.resolve("profiles").resolve(text7 + ".json"));
                     boolean enabled5 = ProfileManager.aj.contains(text7);
                     DaamkyClient.a(text7, !enabled4 && enabled5 ? ProfileManager.a(text7, ClientRuntime.a_method244().d()) : null);
                  } else if ("accent".equals(text6) && text7 != null) {
                     float amount = ThemeColors.a(Integer.parseInt(text7, 16))[0] * 360.0F;
                     if (ClientRuntime.a_method244().b("system.theme.hue") instanceof SettingTypes.FloatSetting floatSetting) {
                        floatSetting.a_method80(amount);
                     }

                     ThemeFeature.ev();
                  }
               }
            } else if (text7 != null) {
               ClientRuntime.a_method249().g(text7, "on".equals(text6));
            }

            handler2.af();
            break;
         case FEATURE:
            if (feature4 == null) {
               return;
            }

            CommandParser.ad(feature4.featureId());
            if (!enabled2) {
               ClientRuntime.a_method249().g(feature4.featureId(), !ClientRuntime.a_method249().l(feature4.featureId()));
               return;
            }

            handler2.c(feature4);
            break;
         case SETTING:
            if (feature4 != null) {
               handler2.c(feature4);
            }
            break;
         case HELP:
            handler2.u(data2.argument());
      }
   }

   public static List<Setting> a_method277(Feature feature5) {
      ArrayList items = new ArrayList();

      for (Setting setting : ClientRuntime.a_method244().a()) {
         if (setting.ce.startsWith(feature5.featureId() + ".") && !setting.ce.endsWith(".enabled")) {
            items.add(setting);
         }
      }

      return items;
   }

   public static void b(List<Object[]> items2) {
      for (Object[] values : items2) {
         ((Element)values[0]).a(values[1] instanceof Setting setting2 ? setting2.bq() : ((BooleanSupplier)values[1]).getAsBoolean());
      }
   }

   public static boolean m(String text9) {
      return !text9.equals("hudedit") && !text9.equals("wardrobe") || cy();
   }

   public static int d(FeatureCategory featureCategory) {
      return a(featureCategory, 1).size();
   }

   public static String f(Feature feature6) {
      return Translations.y("qjangle.feature." + feature6.featureId() + ".desc");
   }

   public static List a(FeatureCategory featureCategory2, int value2) {
      ArrayList items3 = new ArrayList();
      FeatureRegistry featureRegistry = ClientRuntime.a_method249();

      for (Feature feature7 : featureRegistry.b()) {
         if (feature7.descriptor().c == featureCategory2 && !feature7.featureId().equals("system.budget")) {
            boolean enabled6 = featureRegistry.l(feature7.featureId());
            if ((value2 != 1 || enabled6) && (value2 != 2 || !enabled6)) {
               items3.add(feature7);
            }
         }
      }

      return items3;
   }

   public static void c(String text10, @Nullable String text11) {
      switch (text10) {
         case "reset":
            if (text11 == null) {
               return;
            }

            for (Setting setting3 : ClientRuntime.a_method244().a()) {
               if (setting3.ce.startsWith(text11 + ".") && !setting3.ce.endsWith(".enabled")) {
                  setting3.fg();
               }
            }
            break;
         case "reset_hud":
            for (VanillaHudLayout.Entry entry : VanillaHudLayout.a()) {
               entry.gp();
            }
            break;
         default:
            for (Setting setting4 : ClientRuntime.a_method244().a()) {
               setting4.fg();
            }
      }

      UiFeedback.a(UiFeedback.State.SUCCESS);
   }

   public static boolean a_method278(Feature feature8) {
      return !feature8.featureId().equals("system.configs")
         && !feature8.featureId().equals("system.compat")
         && !feature8.featureId().equals("system.policy")
         && !feature8.featureId().equals("system.license");
   }

   public static int b(FeatureCategory featureCategory3) {
      return a(featureCategory3, 0).size();
   }

   public static String a(FeatureCategory featureCategory4) {
      return "qjangle.category." + featureCategory4.name().toLowerCase(Locale.ROOT);
   }

   public static int a_method279(Feature feature9) {
      int value3 = 0;

      for (Setting setting5 : a_method277(feature9)) {
         if (SettingsScreen.supportsSetting(setting5)) {
            value3++;
         }
      }

      return value3;
   }

   public static void e(String text12, boolean enabled7) {
      ClientRuntime.a_method249().g(text12, enabled7);
      CommandParser.ad(text12);
   }

   public static String k_method276(String text13) {
      String text14 = text13.replace('\n', ' ');
      int value4 = text14.indexOf(". ");
      return value4 > 0 ? text14.substring(0, value4 + 1) : text14;
   }

   public static void e(Translations.Mode mode) {
      if (Translations.a() != mode) {
         Translations.d(mode);
         MainMenuFeature.b(mode);
      }
   }

   public static String c(Feature feature10) {
      return Translations.y("qjangle.feature." + feature10.featureId());
   }

   public static void a(Element element, Feature feature11, List items4, FontStyle fontStyle, int value5, @Nullable Predicate<Setting> predicate, Runnable runnable) {
      if (feature11.featureId().equals("system.configs")) {
         ConfigProfilesPage.a(element, runnable);
      } else if (feature11.featureId().equals("system.compat")) {
         CompatibilityPage.c(element);
      } else if (feature11.featureId().equals("system.policy")) {
      } else if (feature11.featureId().equals("system.license")) {
      }

      for (Setting setting6 : a_method277(feature11)) {
         if (predicate == null || !predicate.test(setting6)) {
            Element element2 = SettingsScreen.a(setting6);
            if (element2 != null) {
               Element element3 = element.c(new Element().a(new SplitLayout(12.0F, 8.0F)));
               element3.c(new SpacerControl(() -> Translations.y(SettingsScreen.e(setting6)), fontStyle, value5));
               element3.c(element2);
               element3.a(setting6.bq());
               items4.add(new Object[]{element3, setting6});
               if (setting6 instanceof SettingTypes.ColorChoiceSetting colorChoiceSetting) {
                  Element element4 = element.c(new ValueControl(colorChoiceSetting::f, colorChoiceSetting::d));
                  BooleanSupplier booleanSupplier = () -> setting6.bq() && colorChoiceSetting.dn();
                  element4.a(booleanSupplier.getAsBoolean());
                  items4.add(new Object[]{element4, booleanSupplier});
               }
            }
         }
      }
   }

   public interface Handler {
      void a(FeatureCategory featureCategory5);

      void c(Feature feature12);

      void an(@Nullable String text15);

      Screen a();

      void bb();

      void u(@Nullable String text16);

      @Nullable String ae();

      void af();
   }
}
