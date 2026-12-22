package ru.morevisuals.island;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.events.Subscriptions;

public final class QuickPanelFeature extends Feature {
   private static int ps;
   private SettingTypes.StringSetting b;
   public static final String ga = "hud.quick_panel";
   static final float[] aw = new float[4];
   static boolean gg;
   static float gj;
   private static boolean el;

   public static boolean cv() {
      return IslandFeature.dr();
   }

   public static float @Nullable [] i() {
      return IslandFeature.d();
   }

   static void gx() {
      ps = 3;
   }

   public static boolean ch() {
      return a(false);
   }

   private static boolean a(boolean enabled) {
      MinecraftClient instance = MinecraftClient.getInstance();
      if (!dt() || instance.player == null) {
         return false;
      }

      if (instance.currentScreen != null && !(instance.currentScreen instanceof ChatScreen)) {
         return false;
      }

      instance.setScreen(new ShadeScreen(enabled));
      return true;
   }

   private static QuickPanelFeature a() {
      return ClientRuntime.a_method249().b("hud.quick_panel") instanceof QuickPanelFeature quickPanelFeature ? quickPanelFeature : null;
   }

   public static float be() {
      return gj;
   }

   public QuickPanelFeature() {
      super(
         FeatureDescriptor.b("hud.quick_panel")
            .a(FeatureCategory.HUD)
            .a("grid")
            .a(0, 1)
            .c("шторка", "быстрая панель", "пункт управления", "быстрые действия", "quick panel", "control center", "quick settings")
            .a(true)
            .a()
      );
   }

   public static int an() {
      int value = 0;

      for (NotificationQueue.Data data : NotificationQueue.u()) {
         if (data.missed()) {
            value++;
         }
      }

      return value;
   }

   public static List h() {
      return q();
   }

   static List q() {
      QuickPanelFeature quickPanelFeature2 = a();
      return QuickPanelActions.a_method193(
         quickPanelFeature2 == null ? "world.brightness,system.streamer,@hide_hud,@cinematic,system.ui_sounds,@dnd,hud.coords,hud.keystrokes" : (String)quickPanelFeature2.b.a()
      );
   }

   @Override
   protected void ah() {
      gj = 0.0F;
      MinecraftClient instance2 = MinecraftClient.getInstance();
      if (instance2.currentScreen instanceof ShadeScreen shadeScreen) {
         shadeScreen.close();
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.b = (SettingTypes.StringSetting)configManager.a_method105(
         new SettingTypes.StringSetting(this.featureId() + ".tiles", "world.brightness,system.streamer,@hide_hud,@cinematic,system.ui_sounds,@dnd,hud.coords,hud.keystrokes", 600)
      );
   }

   public static boolean dt() {
      return ClientRuntime.a_method249().c("hud.quick_panel");
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      gj = 0.0F;
      subscriptions.a(ClientTickChannel.a, QuickPanelFeature::ar);
   }

   static void e(List items) {
      QuickPanelFeature quickPanelFeature3 = a();
      if (quickPanelFeature3 != null) {
         quickPanelFeature3.b.a_method80(QuickPanelActions.a_method196(items));
      }
   }

   public static boolean dv() {
      return a(true);
   }

   public static int ab() {
      return NotificationQueue.u().size();
   }

   private static void ar(MinecraftClient client2) {
      if (ps > 0) {
         if (ps == 3) {
            el = client2.options.hudHidden;
            client2.options.hudHidden = true;
         }

         if (--ps <= 0) {
            try {
               ScreenshotRecorder.saveScreenshot(
                  client2.runDirectory, client2.getFramebuffer(), text2 -> client2.execute(() -> client2.inGameHud.getChatHud().addMessage(text2))
               );
            } finally {
               client2.options.hudHidden = el;
            }

            NotificationQueue.a_method204(
               IslandNotification.a(
                  "mercury.photo",
                  50,
                  2.5F,
                  IslandNotification.Preset.COMPACT,
                  null,
                  Translations.y("morevisuals.shade.photo_done"),
                  Translations.y("morevisuals.shade.photo_where"),
                  IslandNotification.Mode.INFO
               )
            );
         }
      }
   }
}
