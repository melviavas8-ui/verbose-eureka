package uwukozhurok.daamky.performance;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndExtraction;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.weather.WeatherFeature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.island.IslandNotification;
import uwukozhurok.daamky.island.NotificationQueue;

public final class AutoQualityFeature extends Feature {
   private static final long c = 2000000000L;
   private SettingTypes.EnumSetting v;
   private static int bg;
   private static int oj;
   public static final String bw = "system.auto_quality";
   private static long dr;
   private final SettingTypes.BooleanSetting[] a_recovered2 = new SettingTypes.BooleanSetting[AutoQualityFeature.Mode2.values().length];
   private static boolean fk;
   public static boolean di;
   private static final float[] a_recovered1 = new float[2048];
   private static long el;
   private static final int vv = 5;
   public static float ae;
   private static final List<AutoQualityFeature.Mode2> ac = new ArrayList();
   private static Object a_recovered3;
   private static long z;
   private static final long bk = 10000000000L;
   private static final Set t = new HashSet();

   private static void a(AutoQualityFeature.Mode2 mode2, boolean enabled) {
      String text2 = mode2.af() + (enabled ? "-" : "+");
      if (t.add(text2)) {
         String text3 = Translations.y("qjangle.auto_quality.step." + mode2.af());
         NotificationQueue.a_method204(
            IslandNotification.a(
               "mercury.auto_quality",
               30,
               3.0F,
               IslandNotification.Preset.REGULAR,
               "auto_quality",
               Translations.y("qjangle.auto_quality.title"),
               Translations.a(enabled ? "qjangle.auto_quality.down" : "qjangle.auto_quality.up", text3),
               IslandNotification.Mode.INFO
            )
         );
      }
   }

   private void gu() {
      if (!ac.isEmpty()) {
         AutoQualityFeature.Mode2 mode22 = (AutoQualityFeature.Mode2)ac.removeLast();
         mode22.bx();
         a(mode22, false);
      }
   }

   public static void b(float amount, int value) {
      for (int index = 0; index < value; index++) {
         o(amount);
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      bg = 0;
      oj = 0;
      z = 0L;
      el = 0L;
      subscriptions.a(ClientTickChannel.a, client2 -> this.as(client2));
      if (!fk) {
         fk = true;
         WorldRenderEvents.END_EXTRACTION.register((EndExtraction)worldExtractionContext -> {
            if (!di && ClientRuntime.a_method249().c("system.auto_quality") && s_method167()) {
               long timestamp = System.nanoTime();
               if (el != 0L) {
                  o((float)(timestamp - el) / 1000000.0F);
               }

               el = timestamp;
            }
         });
      }
   }

   public AutoQualityFeature() {
      super(
         FeatureDescriptor.b("system.auto_quality")
            .a(FeatureCategory.SETTINGS)
            .a("bars")
            .a(0, 0)
            .a(true)
            .c("auto quality", "fps", "лаги", "тормозит", "авто-качество", "качество", "производительность")
            .a()
      );
   }

   @Override
   protected void ah() {
      while (!ac.isEmpty()) {
         ((AutoQualityFeature.Mode2)ac.removeLast()).bx();
      }

      bg = 0;
   }

   public static List s_method166() {
      ArrayList items = new ArrayList();

      for (AutoQualityFeature.Mode2 mode23 : ac) {
         items.add(mode23.af());
      }

      return items;
   }

   private int b(Minecraft client3) {
      int value2 = Math.max(30, client3.getWindow().getRefreshRate());

      int value3 = switch ((AutoQualityFeature.Mode)this.v.a()) {
         case FPS_60 -> 60;
         case FPS_120 -> 120;
         case FPS_144 -> 144;
         case MONITOR -> value2;
      };
      int value4 = client3.options.framerateLimit().get();
      if (value4 < 260) {
         value3 = Math.min(value3, value4);
      }

      if (client3.options.enableVsync().get()) {
         value3 = Math.min(value3, value2);
      }

      return Math.max(20, value3);
   }

   public static void ch() {
      if (ClientRuntime.a_method249().b("system.auto_quality") instanceof AutoQualityFeature autoQualityFeature && ClientRuntime.a_method249().c("system.auto_quality")) {
         autoQualityFeature.a(Minecraft.getInstance());
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.v = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".target", AutoQualityFeature.Mode.class, AutoQualityFeature.Mode.FPS_60));

      for (AutoQualityFeature.Mode2 mode24 : AutoQualityFeature.Mode2.values()) {
         this.a_recovered2[mode24.ordinal()] = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".allow_" + mode24.af(), true));
      }
   }

   private static void o(float amount2) {
      if (bg < a_recovered1.length) {
         a_recovered1[bg++] = amount2;
      }
   }

   private static boolean s_method167() {
      return di || !FabricLoader.getInstance().isDevelopmentEnvironment() && !Boolean.getBoolean("qjangle.dev");
   }

   private void ip() {
      for (AutoQualityFeature.Mode2 mode25 : AutoQualityFeature.Mode2.values()) {
         if (!ac.contains(mode25) && (Boolean)this.a_recovered2[mode25.ordinal()].a() && mode25.ef()) {
            mode25.n();
            ac.add(mode25);
            a(mode25, true);
            return;
         }
      }
   }

   private void a(Minecraft client4) {
      if (bg < 20) {
         bg = 0;
      } else {
         float[] values2 = Arrays.copyOf(a_recovered1, bg);
         bg = 0;
         Arrays.sort(values2);
         float amount3 = values2[Math.min(values2.length - 1, (int)Math.floor(values2.length * 0.8999999999999999))];
         ae = amount3;
         float amount4 = 1000.0F / this.b(client4);
         boolean enabled2 = client4.player != null
            && (client4.player.hurtTime > 0 || client4.player.getLastHurtByMobTimestamp() > 0 && client4.player.tickCount - client4.player.getLastHurtByMobTimestamp() < 100);
         if (amount3 > amount4 * (enabled2 ? 1.0F : 1.08F)) {
            oj = 0;
            if (s_method167()) {
               this.ip();
            }
         } else if (amount3 < amount4 / 1.2F && !enabled2) {
            if (++oj >= 5) {
               oj = 0;
               if (s_method167()) {
                  this.gu();
               }
            }
         } else {
            oj = 0;
         }
      }
   }

   private void as(Minecraft client5) {
      long timestamp2 = System.nanoTime();
      if (client5.level != a_recovered3) {
         a_recovered3 = client5.level;
         dr = timestamp2;
         bg = 0;
      }

      if (di || client5.level != null && !client5.isPaused() && client5.isWindowActive() && client5.screen == null && timestamp2 - dr >= 10000000000L) {
         if (z == 0L) {
            z = timestamp2;
         }

         if (timestamp2 - z >= 2000000000L && !di) {
            z = timestamp2;
            this.a(client5);
         }
      } else {
         bg = 0;
         z = timestamp2;
         el = 0L;
      }
   }

   public enum Mode {
      FPS_60,
      FPS_120,
      FPS_144,
      MONITOR;
   }

   private enum Mode2 {
      MOTION_BLUR("player.motion_blur"),
      WEATHER_LITE(),
      LIVING_GLASS(),
      REFRACTION(),
      PARTICLES("world.particles"),
      TRAILS("player.trail", "player.aura", "player.jump_circles"),
      HIT_FX("combat.hit_particles", "combat.kill_effect"),
      HAND_SHADER("player.hand_shader");

      final String[] b;

      void bx() {
         switch (this) {
            case HIT_FX:
               WeatherFeature.gt = false;
               break;
            case MOTION_BLUR:
               Canvas.x = true;
               break;
            case WEATHER_LITE:
               Canvas.bv = true;
               break;
            default:
               for (String text4 : this.b) {
                  ClientRuntime.a_method249().h(text4, false);
               }
         }
      }

      String af() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      Mode2(String... values3) {
         this.b = values3;
      }


      boolean ef() {
         return switch (this) {
            case HIT_FX -> WeatherFeature.dz() && !WeatherFeature.gt;
            case MOTION_BLUR -> Canvas.x;
            case WEATHER_LITE -> Canvas.bv;
            default -> {
               for (String featureId : this.b) {
                  if (ClientRuntime.a_method249().l(featureId)) {
                     yield true;
                  }
               }
               yield false;
            }
         };
      }

      void n() {
         switch (this) {
            case HIT_FX:
               WeatherFeature.gt = true;
               break;
            case MOTION_BLUR:
               Canvas.x = false;
               break;
            case WEATHER_LITE:
               Canvas.bv = false;
               break;
            default:
               for (String text5 : this.b) {
                  ClientRuntime.a_method249().h(text5, true);
               }
         }
      }
   }
}
