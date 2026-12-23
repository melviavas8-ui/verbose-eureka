package ru.morevisuals;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.morevisuals.menu.PanoramaCapture;
import ru.morevisuals.menu.PanoramaLocation;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.TaskExecutors;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.StartupTracker;
import ru.morevisuals.core.FeatureRegistry;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.KeyNames;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontManager;
import ru.morevisuals.blur.BlurPyramid;
import ru.morevisuals.core.registry.FeatureBootstrap;
import ru.morevisuals.cosmetics.EmotesFeature;
import ru.morevisuals.hud.widgets.WatermarkFeature;
import ru.morevisuals.hud.editor.HudEditorScreen;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigFiles;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.EventBus;
import ru.morevisuals.hud.HudManager;
import ru.morevisuals.hud.HudElement;
import ru.morevisuals.hud.VanillaHudLayout;
import ru.morevisuals.ui.navigation.ScreenRouter;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;
import ru.morevisuals.system.ProfileManager;
import ru.morevisuals.island.IslandNotification;
import ru.morevisuals.island.QuickPanelFeature;
import ru.morevisuals.island.IslandFeature;
import ru.morevisuals.island.NotificationQueue;
import ru.morevisuals.policy.PolicyManager;

public final class MoreVisualsClient {
   private static boolean ab;
   private static final Logger c_recovered1 = LoggerFactory.getLogger("MoreVisuals");
   private static final long cj = 500L;
   private static long t;
   private static boolean ay;
   private static boolean e;
   private static boolean ft;
   private static long dp;
   private static final Pattern c_recovered2 = Pattern.compile("[a-z0-9_-]{1,32}");
   private static String gd = "standard";
   private static String dt = "";

   private MoreVisualsClient() {
   }

   public static synchronized void bootstrap() {
      if (!ClientRuntime.u()) {
         long timestamp = System.nanoTime();
         Path path = FabricLoader.getInstance().getConfigDir().resolve("morevisuals");
         StartupTracker startupTracker = StartupTracker.a(path);
         ConfigFiles configFiles = new ConfigFiles(path, result -> c_recovered1.warn("MoreVisuals: {}", result));
         ConfigManager configManager = new ConfigManager();
         EventBus eventBus = new EventBus();
         PolicyManager policyManager = new PolicyManager();
         FeatureRegistry featureRegistry = new FeatureRegistry(configManager, eventBus, policyManager, FabricLoader.getInstance()::isModLoaded);
         featureRegistry.a((feature2, exception) -> c_recovered1.error("MoreVisuals: feature {} failed and was switched off", feature2.featureId(), exception));
         ClientRuntime.a(new ClientRuntime.Data(configFiles, configManager, eventBus, policyManager, featureRegistry, startupTracker));
         FeatureBootstrap.c(featureRegistry);
         VanillaHudLayout.b(configManager);
         FontManager.a(WatermarkFeature.d);
         FontManager.a(FontFace.GOLOS_400, FontFace.GOLOS_700, FontFace.UNBOUNDED_800, FontFace.MONO_700);
         SettingTypes.BooleanSetting daamkyReset = (SettingTypes.BooleanSetting)configManager.a_method105(
            new SettingTypes.BooleanSetting("system.daamky_defaults_v1", false)
         );
         gd = b(configFiles.c("settings.json"));
         configManager.a(configFiles.c(dv()));
         dt = configManager.d().toString();
         if (startupTracker.ea()) {
            c_recovered1.warn("MoreVisuals: the last {} starts did not end cleanly, safe mode is on: enable features one by one", 2);
            featureRegistry.c(true);
         }

         featureRegistry.fr();
         configManager.c(setting -> {
            ay = true;
            t = System.currentTimeMillis();
         });
         if (!(Boolean)daamkyReset.a()) {
            featureRegistry.daamkyDefaults();
            daamkyReset.a_method80(true);
         }

         daamky.mv.MvBridge.install(featureRegistry, configManager);

         HudManager hudManager = new HudManager(featureRegistry);
         MvHooks.hud = hudManager::d;
         MvHooks.tick = MoreVisualsClient::j;
         MvHooks.key = MoreVisualsClient::ah;
         MvHooks.rawKey = new KeyNames(featureRegistry)::b;
         MvHooks.shift = text2 -> {
            VanillaHudLayout.Entry entry = VanillaHudLayout.a_method232(text2);
            if (entry != null && entry.dc()) {
               return new float[]{entry.aj(), entry.bl()};
            } else {
               return text2.equals("game.bossbar") && MvHooks.bossOffset > 0 ? new float[]{0.0F, MvHooks.bossOffset} : null;
            }
         };
         final HudElement hudElement = new HudElement(
            HudElement.Mode.CHAT, text3 -> Minecraft.getInstance().setScreen(ScreenRouter.a(Minecraft.getInstance().screen, text3))
         );
         hudElement.a(text4 -> {
            if (text4.equals("hud.island")) {
               QuickPanelFeature.ch();
            }
         });
         MvHooks.chatMouse = new MvHooks.ChatMouse() {
            @Override
            public void render(GuiGraphics context, int value, int value2) {
               hudElement.a(context, value, value2);
            }

            @Override
            public boolean mouse(int value3, double amount, double amount2, int value4, int value5) {
               return switch (value3) {
                  case 0 -> value4 == 0 && IslandFeature.h(amount, amount2) || hudElement.a(amount, amount2, value4, value5);
                  case 1 -> hudElement.a(amount, amount2, value5);
                  default -> hudElement.da();
               };
            }
         };
         MvHooks.stop = MoreVisualsClient::dd;

         MvHooks.beforeGui = () -> {
            ThemeColors.z();
            BlurPyramid.a_recovered3.ei();
         };
         ClientCommandRegistrationCallback.EVENT
            .register(
               (ClientCommandRegistrationCallback)(commandDispatcher, commandRegistryAccess) -> commandDispatcher.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("mvis")
                           .executes(var0xx -> c((FeatureCategory)null)))
                        .then(ClientCommandManager.literal("perf").executes(var0xx -> c(FeatureCategory.SETTINGS))))
                     .then(ClientCommandManager.literal("hud").executes(var0xx -> bi()))
               )
            );
         ClientPlayConnectionEvents.JOIN.register((Join)(clientPlayNetworkHandler, packetSender, client2) -> {
            if (ClientRuntime.a_method249().c("ui.main_menu")) {
               PanoramaLocation.af(client2);
            }
         });
         ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(clientPlayNetworkHandler2, client3) -> {
            if (ClientRuntime.a_method249().c("ui.main_menu")) {
               PanoramaLocation.af(client3);
            }
         });
         MvHooks.leavingWorld = () -> {
            if (ClientRuntime.a_method249().c("ui.main_menu")) {
               Minecraft instance = Minecraft.getInstance();

               try {
                  PanoramaLocation.af(instance);
                  PanoramaCapture.aq(instance);
               } catch (RuntimeException exception2) {
                  c_recovered1.warn("MoreVisuals: last frame skipped: {}", exception2.toString());
               }
            }
         };
         dp = System.currentTimeMillis();
         c_recovered1.info("MoreVisuals: {} features, profile '{}', started in {} ms", new Object[]{featureRegistry.b().size(), gd, (System.nanoTime() - timestamp) / 1000000L});
      }
   }

   private static int bi() {
      Minecraft instance2 = Minecraft.getInstance();
      instance2.schedule(() -> instance2.setScreen(new HudEditorScreen(null)));
      return 1;
   }

   private static int c(FeatureCategory featureCategory) {
      Minecraft instance3 = Minecraft.getInstance();
      instance3.schedule(() -> instance3.setScreen(featureCategory == null ? ScreenRouter.a(null) : ScreenRouter.a(null, featureCategory)));
      return 1;
   }

   private static void j(Minecraft client4) {
      RenderBudget.a(0, ProfilingStage.TICK);

      try {
         ao(client4);
      } finally {
         RenderBudget.ht();
      }
   }

   private static void ao(Minecraft client5) {
      try {
         if (!ab) {
            k(client5);
         }

         FontManager.ct();
         ClientRuntime.a_method246().a(ClientTickChannel.a, client5);
         long timestamp2 = System.currentTimeMillis();
         if (!e && timestamp2 - dp >= 120000L) {
            e = true;
            StartupTracker startupTracker2 = ClientRuntime.a_method245();
            TaskExecutors.a_method242().execute(startupTracker2::bz);
         }

         if (ay && timestamp2 - t >= 500L) {
            da();
         }
      } catch (RuntimeException exception3) {
         if (!ft) {
            c_recovered1.error("MoreVisuals: tick failed, the game continues", exception3);
         }

         ft = true;
      }
   }

   private static void k(Minecraft client6) {
      ab = true;
      JsonObject jsonObject = ClientRuntime.a_method247().c("settings.json");
      JsonElement jsonElement = jsonObject.get("language");
      Translations.d(jsonElement != null && jsonElement.isJsonPrimitive() ? Translations.Mode.a(jsonElement.getAsString()) : Translations.b(client6.options.languageCode));

   }

   private static void ah(String text5) {
      Minecraft instance4 = Minecraft.getInstance();
      if ("atelier".equals(text5)) {
         if (instance4.screen == null) {
            instance4.setScreen(ScreenRouter.a(null));
         }
      } else if ("emotes".equals(text5)) {
         EmotesFeature.cx();
      } else {
         if ("shade".equals(text5) && !QuickPanelFeature.dv() && !QuickPanelFeature.dt()) {
            instance4.gui.setOverlayMessage(Component.literal(Translations.y("morevisuals.shade.disabled")), false);
         }
      }
   }



   private static void dd() {
      if (ay) {
         da();
      }

      StartupTracker startupTracker3 = ClientRuntime.a_method245();

      try {
         TaskExecutors.a_method242().submit(startupTracker3::bz).get(3L, TimeUnit.SECONDS);
      } catch (Exception exception4) {
         c_recovered1.warn("MoreVisuals: could not finish writing settings on exit: {}", exception4.toString());
      }

      ClientRuntime.a_method249().ac();
   }

   private static void da() {
      ay = false;
      JsonObject jsonObject2 = ClientRuntime.a_method244().d();
      String text8 = jsonObject2.toString();
      if (!text8.equals(dt)) {
         dt = text8;
         String text9 = dv();
         ConfigFiles configFiles2 = ClientRuntime.a_method247();
         TaskExecutors.a_method242().execute(() -> {
            try {
               configFiles2.a(text9, jsonObject2);
            } catch (IOException exception5) {
               c_recovered1.warn("MoreVisuals: could not save {}: {}", text9, exception5.toString());
            }
         });
      }
   }

   private static String dv() {
      return "profiles/" + gd + ".json";
   }

   static String b(JsonObject jsonObject3) {
      JsonElement jsonElement2 = jsonObject3.get("profile");
      if (jsonElement2 != null && jsonElement2.isJsonPrimitive()) {
         String asString = jsonElement2.getAsString();
         if (c_recovered2.matcher(asString).matches()) {
            return asString;
         }
      }

      return "standard";
   }

   public static void a(String text10, @Nullable JsonObject jsonObject4) {
      if (!c_recovered2.matcher(text10).matches()) {
         throw new IllegalArgumentException("profile id " + text10);
      }

      if (ay) {
         da();
      }

      ConfigFiles configFiles3 = ClientRuntime.a_method247();
      gd = text10;
      JsonObject jsonObject5 = jsonObject4 != null ? jsonObject4 : configFiles3.c(dv());
      ClientRuntime.a_method244().a(jsonObject5);
      ay = false;
      dt = "";
      da();
      TaskExecutors.a_method242().execute(() -> {
         try {
            JsonObject jsonObject6 = configFiles3.c("settings.json");
            jsonObject6.addProperty("profile", text10);
            configFiles3.a("settings.json", jsonObject6);
         } catch (IOException exception6) {
            c_recovered1.warn("MoreVisuals: could not remember the profile: {}", exception6.toString());
         }
      });
   }

   public static boolean o(String text11) {
      if (!text11.equals(gd) && !ProfileManager.aj.contains(text11) && c_recovered2.matcher(text11).matches()) {
         Path path2 = ClientRuntime.a_method247().c().resolve("profiles");
         TaskExecutors.a_method242().execute(() -> {
            try (Stream stream2 = Files.list(path2)) {
               for (Path path3 : (Iterable<Path>)stream2::iterator) {
                  if (path3.getFileName().toString().startsWith(text11 + ".json")) {
                     Files.deleteIfExists(path3);
                  }
               }
            } catch (IOException exception7) {
               c_recovered1.warn("MoreVisuals: could not delete profile {}: {}", text11, exception7.toString());
            }
         });
         return true;
      } else {
         return false;
      }
   }

   public static String cq() {
      return gd;
   }
}
