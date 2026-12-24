package uwukozhurok.daamky.island;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ChatScreen;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.events.Subscriptions;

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
      Minecraft instance = Minecraft.getInstance();
      if (!dt() || instance.player == null) {
         return false;
      }

      if (instance.screen != null && !(instance.screen instanceof ChatScreen)) {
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
            .a(FeatureCategory.RENDER)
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
      Minecraft instance2 = Minecraft.getInstance();
      if (instance2.screen instanceof ShadeScreen shadeScreen) {
         shadeScreen.onClose();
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

   private static void ar(Minecraft client2) {
      if (ps > 0) {
         if (ps == 3) {
            el = client2.options.hideGui;
            client2.options.hideGui = true;
         }

         if (--ps <= 0) {
            try {
               Screenshot.grab(
                  client2.gameDirectory, client2.getMainRenderTarget(), text2 -> client2.execute(() -> client2.gui.getChat().addMessage(text2))
               );
            } finally {
               client2.options.hideGui = el;
            }

            NotificationQueue.a_method204(
               IslandNotification.a(
                  "mercury.photo",
                  50,
                  2.5F,
                  IslandNotification.Preset.COMPACT,
                  null,
                  Translations.y("qjangle.shade.photo_done"),
                  Translations.y("qjangle.shade.photo_where"),
                  IslandNotification.Mode.INFO
               )
            );
         }
      }
   }
}
