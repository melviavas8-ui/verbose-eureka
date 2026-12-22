package ru.morevisuals.menu;

import com.google.gson.JsonObject;
import java.io.IOException;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.TaskExecutors;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientSettings;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigFiles;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;

public final class MainMenuFeature extends Feature {
   public static final String p = "ui.main_menu";
   private static SettingTypes.@Nullable FloatSetting g;
   private static @Nullable Screen f_recovered2;
   static volatile boolean bi;
   private static final Logger f_recovered1 = LoggerFactory.getLogger("MoreVisuals");
   private static boolean n;
   private static SettingTypes.@Nullable EnumSetting i;

   public static MainMenuFeature.Mode a() {
      SettingTypes.EnumSetting enumSetting = i;
      return enumSetting == null ? MainMenuFeature.Mode.SPACE : (MainMenuFeature.Mode)enumSetting.a();
   }

   @Override
   protected void ah() {
      MvHooks.screen = (screen2, enabled) -> screen2;
      MinecraftClient instance = MinecraftClient.getInstance();
      instance.execute(() -> {
         if (instance.currentScreen instanceof MainMenuScreen) {
            instance.setScreen(new TitleScreen());
         }
      });
   }

   public static void b(Translations.Mode mode) {
      ConfigFiles configFiles = ClientRuntime.a_method247();
      TaskExecutors.a_method242().execute(() -> {
         try {
            JsonObject jsonObject = configFiles.c("settings.json");
            jsonObject.addProperty("language", mode.aw);
            configFiles.a("settings.json", jsonObject);
         } catch (IOException | RuntimeException exception) {
            f_recovered1.warn("MoreVisuals: could not save the language: {}", exception.toString());
         }
      });
   }

   @Override
   protected void a(ConfigManager configManager) {
      i = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".backdrop", MainMenuFeature.Mode.class, MainMenuFeature.Mode.SPACE));
      g = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".parallax", 0.0F, 1.0F, 1.0F, 0.05F));
   }

   private static void en() {
      if (!n) {
         n = true;
         ScreenEvents.AFTER_INIT.register((AfterInit)(client2, screen3, value, value2) -> {
            if (screen3 == f_recovered2 && ClientRuntime.a_method249().c("ui.main_menu")) {
               ButtonWidget buttonWidget = ButtonWidget.builder(Text.literal(Translations.y("morevisuals.porog.back")), buttonWidget2 -> {
                  f_recovered2 = null;
                  client2.setScreen(new MainMenuScreen());
               }).dimensions(6, 6, 150, 20).build();
               Screens.getButtons(screen3).add(buttonWidget);
            }
         });
      }
   }

   public static float l() {
      return au();
   }

   public static void a(MainMenuFeature.Mode mode2) {
      SettingTypes.EnumSetting enumSetting2 = i;
      if (enumSetting2 != null) {
         enumSetting2.a_method80(mode2);
      }
   }

   static float au() {
      if (ClientSettings.bc) {
         return 0.0F;
      }

      SettingTypes.FloatSetting floatSetting = g;
      return floatSetting == null ? 1.0F : (Float)floatSetting.a();
   }

   static Screen c(@Nullable Screen screen4, boolean enabled2) {
      if (screen4 instanceof TitleScreen) {
         if (bi) {
            bi = false;
            f_recovered2 = screen4;
            return screen4;
         } else {
            return screen4 == f_recovered2 ? screen4 : new MainMenuScreen();
         }
      } else if (screen4 == null && enabled2) {
         f_recovered2 = null;
         return new MainMenuScreen();
      } else {
         return screen4;
      }
   }

   public MainMenuFeature() {
      super(FeatureDescriptor.b("ui.main_menu").a(FeatureCategory.INTERFACE).a("home").a(0, 1).b(false).c("главное меню", "title screen", "menu", "порог", "меню").a(true).a());
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      MvHooks.screen = MainMenuFeature::c;
      en();
      MinecraftClient instance2 = MinecraftClient.getInstance();
      instance2.execute(() -> {
         if (instance2.currentScreen instanceof TitleScreen && instance2.currentScreen != f_recovered2) {
            instance2.setScreen(new MainMenuScreen());
         }
      });
   }

   public enum Mode {
      SPACE,
      LAST_FRAME,
      VANILLA;
   }
}
