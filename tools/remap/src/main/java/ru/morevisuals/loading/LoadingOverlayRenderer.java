package ru.morevisuals.loading;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen.WorldEntryReason;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ChunkLoadProgress.Stage;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.font.FontManager;
import ru.morevisuals.text.Translations;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public final class LoadingOverlayRenderer {
   private static boolean cj;
   private static final float qf = 0.5F;
   private static LoadingOverlayRenderer.@Nullable Entry a;
   private static final FontStyle ee = FontStyle.a(FontFace.GOLOS_500, 15.0F);
   private static final int hm = RenderBudget.b("ui.loading");
   private static final float hu = 0.35F;
   private static final Map e = new WeakHashMap();
   private static final Map bc = new WeakHashMap();

   private static void a(ConnectScreen connectScreen, DrawContext context, int value, int value2) {
      ButtonWidget buttonWidget = null;

      for (Element element : connectScreen.children()) {
         if (element instanceof ButtonWidget buttonWidget2) {
            buttonWidget = buttonWidget2;
            break;
         }
      }

      if (buttonWidget != null) {
         Canvas canvas2 = new Canvas(context);
         float amount = canvas2.d(1.0F);
         float amount2 = canvas2.r();
         float amount3 = canvas2.e();
         float amount4 = 168.0F * amount;
         float amount5 = 38.0F * amount;
         float amount6 = amount2 / 2.0F - amount4 / 2.0F;
         float amount7 = amount3 * 0.42F + 46.0F * amount + 168.0F * amount;
         buttonWidget.setX(Math.round(amount6));
         buttonWidget.setY(Math.round(amount7));
         buttonWidget.setWidth(Math.round(amount4));
         buttonWidget.setHeight(Math.round(amount5));
         boolean enabled = buttonWidget.isSelected();
         float amount8 = a().g();
         float amount9 = f((amount8 - 0.6F) / 0.5F);
         if (!(amount9 <= 0.01F)) {
            canvas2.a(
               amount6,
               amount7,
               amount4,
               amount5,
               amount5 / 2.0F,
               Canvas.a(enabled ? 1040187391 : 620756991, amount9),
               Canvas.a(enabled ? 738197503 : 352321535, amount9),
               Math.round(70.0F * amount9),
               false
            );
            if (FontManager.a_method111(ee.face())) {
               String text2 = Translations.y("morevisuals.loading.cancel");
               float amount10 = canvas2.b(ee, text2);
               canvas2.a(ee, text2, amount6 + (amount4 - amount10) / 2.0F, canvas2.a(ee, amount7 + amount5 / 2.0F), Canvas.a(enabled ? -788999 : -790830100, amount9));
            }
         }
      }
   }

   private static LoadingTips.Data2 a(
      LoadingOverlayRenderer.Entry entry, float amount11, float amount12, float amount13, float amount14, float amount15, String text3, String text4, @Nullable List items
   ) {
      float amount16 = entry.g();
      int value3 = -1;
      float amount17 = 0.0F;
      if (amount16 > 1.5F) {
         float amount18 = amount16 - 1.5F;
         int value4 = (int)(amount18 / 7.0F);
         float amount19 = amount18 - value4 * 7.0F;
         value3 = (entry.ue + value4) % 8;
         amount17 = Math.min(1.0F, Math.min(amount19 / 0.6F, (7.0F - amount19) / 0.6F));
      }

      return new LoadingTips.Data2(amount11, amount12, amount13, amount14, amount16, amount15, text3, text4, items, value3, amount17);
   }

   private static String a(@Nullable ServerInfo serverInfo) {
      if (serverInfo == null) {
         return "";
      }

      String text5 = serverInfo.name == null ? "" : serverInfo.name.strip();
      return !text5.isEmpty() && !text5.equals(serverInfo.address) && !text5.equals(Text.translatable("selectServer.defaultName").getString())
         ? text5 + " · " + serverInfo.address
         : serverInfo.address;
   }

   public static boolean a(@Nullable Screen screen2) {
      return screen2 instanceof LevelLoadingScreen levelLoadingScreen
         ? levelLoadingScreen.reason == WorldEntryReason.OTHER
         : screen2 instanceof ConnectScreen || screen2 instanceof MessageScreen || screen2 instanceof ProgressScreen;
   }

   private static String a(@Nullable Stage stage2) {
      if (stage2 == null) {
         return Translations.y("morevisuals.loading.world.terrain");
      }

      return Translations.y(switch (stage2) {
         case START_SERVER -> "morevisuals.loading.world.start";
         case PREPARE_GLOBAL_SPAWN -> "morevisuals.loading.world.spawn";
         case LOAD_INITIAL_CHUNKS -> "morevisuals.loading.world.chunks";
         case LOAD_PLAYER_CHUNKS -> "morevisuals.loading.world.terrain";
      });
   }

   private static float f(float amount20) {
      return Math.max(0.0F, Math.min(1.0F, amount20));
   }

   private static boolean a(SplashOverlay splashOverlay) {
      if (cj) {
         cj = false;
         return true;
      } else {
         return !splashOverlay.reloading ? false : splashOverlay.reloadStartTime != -1L && splashOverlay.reloadStartTime < LoadingFeature.g();
      }
   }

   private static boolean b(Screen screen3, DrawContext context2, int value5, int value6, float amount21) {
      MinecraftClient instance = MinecraftClient.getInstance();
      if (screen3 instanceof ConnectScreen connectScreen2) {
         LoadingOverlayRenderer.Entry entry2 = a();
         LoadingTips.a(context2, a(entry2, -1.0F, entry2.f(a(entry2), 2.0F), 1.0F, 1.0F, 0.0F, b(connectScreen2.status), a(MvHooks.connectTarget), null), value5, value6);
         a(connectScreen2, context2, value5, value6);
         return true;
      } else if (screen3 instanceof LevelLoadingScreen levelLoadingScreen2) {
         if (levelLoadingScreen2.reason != WorldEntryReason.OTHER) {
            return false;
         }

         LoadingOverlayRenderer.Entry entry3 = a();
         boolean enabled2 = levelLoadingScreen2.chunkLoadProgress.hasProgress();
         float amount22 = enabled2 ? f(levelLoadingScreen2.loadProgress) : -1.0F;
         float amount23 = entry3.f(enabled2 ? Math.max(amount22, entry3.hq) : a(entry3), 3.0F);
         LoadingTips.a(context2, a(entry3, amount22, amount23, 1.0F, 1.0F, 0.0F, a(levelLoadingScreen2.chunkLoadProgress.stage), b(instance), null), value5, value6);
         return true;
      } else if (screen3 instanceof ProgressScreen progressScreen) {
         if (progressScreen.done) {
            if (progressScreen.closeAfterFinished) {
               instance.setScreen(null);
            }

            return true;
         } else {
            LoadingOverlayRenderer.Entry entry4 = a();
            float amount24 = progressScreen.progress > 0 ? f(progressScreen.progress / 100.0F) : -1.0F;
            String text6 = progressScreen.title != null ? progressScreen.title.getString() : Translations.y("morevisuals.loading.working");
            String text7 = progressScreen.task != null ? progressScreen.task.getString() : "";
            LoadingTips.a(context2, a(entry4, amount24, entry4.f(amount24 >= 0.0F ? amount24 : a(entry4), 3.0F), 1.0F, 1.0F, 0.0F, text6, text7, null), value5, value6);
            return true;
         }
      } else if (screen3 instanceof MessageScreen) {
         LoadingOverlayRenderer.Entry entry5 = a();
         LoadingTips.a(context2, a(entry5, -1.0F, entry5.f(a(entry5), 2.0F), 1.0F, 1.0F, 0.0F, a(screen3.getTitle()), "", null), value5, value6);
         return true;
      } else {
         return false;
      }
   }

   private static String b(MinecraftClient client2) {
      IntegratedServer server2 = client2.getServer();
      return server2 != null
         ? server2.getSaveProperties().getLevelName()
         : a(client2.getCurrentServerEntry() != null ? client2.getCurrentServerEntry() : MvHooks.connectTarget);
   }

   private LoadingOverlayRenderer() {
   }

   private static String a(Text text8) {
      if (text8.getContent() instanceof TranslatableTextContent translatableTextContent) {
         String text9 = switch (translatableTextContent.getKey()) {
            case "menu.savingLevel", "menu.savingChunks" -> "morevisuals.loading.saving";
            case "selectWorld.data_read" -> "morevisuals.loading.reading";
            case "gui.loadingMinecraft" -> "morevisuals.loading.starting";
            default -> null;
         };
         if (text9 != null) {
            return Translations.y(text9);
         }
      }

      return text8.getString();
   }

   static boolean a(Screen screen4, DrawContext context3, int value7, int value8, float amount25) {
      RenderBudget.a(hm, ProfilingStage.GUI_EXTRACT);

      try {
         return b(screen4, context3, value7, value8, amount25);
      } finally {
         RenderBudget.ht();
      }
   }

   static boolean d(SplashOverlay splashOverlay2, DrawContext context4, int value9, int value10, float amount26) {
      RenderBudget.a(hm, ProfilingStage.GUI_EXTRACT);

      try {
         return a(splashOverlay2, context4, value9, value10, amount26);
      } finally {
         RenderBudget.ht();
      }
   }

   public static boolean ax() {
      return Util.getMeasuringTimeMs() - LoadingTips.c() < 400L;
   }

   public static void t() {
      cj = true;
   }

   private static float a(LoadingOverlayRenderer.Entry entry6) {
      return 0.35F + 0.55F * (1.0F - (float)Math.exp(-entry6.g() / 7.0F));
   }

   private static boolean a(SplashOverlay splashOverlay3, DrawContext context5, int value11, int value12, float amount27) {
      MinecraftClient instance2 = MinecraftClient.getInstance();
      long measuringTimeMs = Util.getMeasuringTimeMs();
      Long result = (Long)e.get(splashOverlay3);
      if (result == null) {
         result = measuringTimeMs;
         e.put(splashOverlay3, result);
         if (a(splashOverlay3)) {
            bc.put(splashOverlay3, Boolean.TRUE);
         }
      }

      float amount28 = bc.containsKey(splashOverlay3) ? f((float)(measuringTimeMs - result) / 500.0F) : 1.0F;
      if (amount28 < 1.0F) {
         MvHooks.vanillaOverlay = true;

         try {
            splashOverlay3.render(context5, value11, value12, amount27);
         } finally {
            MvHooks.vanillaOverlay = false;
         }

         if (instance2.getOverlay() != splashOverlay3) {
            return true;
         }

         context5.createNewRootLayer();
      }

      if (splashOverlay3.reloading && splashOverlay3.reloadStartTime == -1L) {
         splashOverlay3.reloadStartTime = measuringTimeMs;
      }

      float amount29 = splashOverlay3.reloadCompleteTime > -1L ? (float)(measuringTimeMs - splashOverlay3.reloadCompleteTime) / 1000.0F : -1.0F;
      float amount30 = splashOverlay3.reloadStartTime > -1L ? (float)(measuringTimeMs - splashOverlay3.reloadStartTime) / 500.0F : -1.0F;
      splashOverlay3.progress = MathHelper.clamp(splashOverlay3.progress * 0.95F + splashOverlay3.reload.getProgress() * 0.05000001F, 0.0F, 1.0F);
      boolean enabled3 = a(instance2.currentScreen);
      boolean enabled4 = !splashOverlay3.reloading;
      float amount31 = 1.0F;
      float amount32 = 1.0F;
      if (amount29 >= 0.35F && enabled3) {
         instance2.currentScreen.renderWithTooltip(context5, value11, value12, amount27);
         instance2.setOverlay(null);
         return true;
      }

      if (amount29 >= 0.35F) {
         if (instance2.currentScreen != null) {
            instance2.currentScreen.renderWithTooltip(context5, 0, 0, amount27);
         } else {
            instance2.inGameHud.renderDeferredSubtitles();
         }

         context5.createNewRootLayer();
         amount31 = 1.0F - f((amount29 - 0.35F) / 0.5F);
         amount32 = 0.0F;
      } else if (splashOverlay3.reloading && !enabled3) {
         if (instance2.currentScreen != null && amount30 < 1.0F) {
            instance2.currentScreen.renderWithTooltip(context5, value11, value12, amount27);
         } else {
            instance2.inGameHud.renderDeferredSubtitles();
         }

         context5.createNewRootLayer();
         amount31 = Math.max(0.15F, f(amount30));
         amount32 = f(amount30) * (amount29 >= 0.0F ? 1.0F - f(amount29 / 0.35F) : 1.0F);
      } else {
         amount32 = amount29 >= 0.0F ? 1.0F - f(amount29 / 0.35F) : 1.0F;
      }

      LoadingOverlayRenderer.Entry entry7 = a();
      float progress2 = splashOverlay3.progress;
      float amount33 = 0.0F;
      if (amount29 >= 0.0F) {
         progress2 += (1.0F - progress2) * f(amount29 / 0.15F);
         amount33 = f(amount29 / 0.35F);
      }

      float amount34 = entry7.f(amount29 >= 0.0F ? 1.0F : progress2, amount29 >= 0.0F ? 14.0F : 4.0F);
      int value13 = Math.round(progress2 * 100.0F);
      String text10 = Translations.y(enabled4 ? "morevisuals.loading.starting" : "morevisuals.loading.resources");
      String text11 = enabled4 ? "" : a(instance2);
      ArrayList items2 = null;
      if (enabled4) {
         items2 = new ArrayList(3);
         boolean enabled5 = true;
         items2.add(new LoadingTips.Data(Translations.y(enabled5 ? "morevisuals.loading.check.dev" : "morevisuals.loading.check.licence"), true));
         items2.add(new LoadingTips.Data(Translations.y("morevisuals.loading.check.module"), true));
         items2.add(new LoadingTips.Data(Translations.a("morevisuals.loading.check.resources", value13), amount29 >= 0.0F));
      }

      LoadingTips.a(context5, a(entry7, progress2, amount34, amount31 * amount28, amount32, amount33, text10, text11, items2), value11, value12);
      if (amount29 >= 0.85F) {
         instance2.setOverlay(null);
      }

      return true;
   }

   private static LoadingOverlayRenderer.Entry a() {
      long measuringTimeMs2 = Util.getMeasuringTimeMs();
      LoadingOverlayRenderer.Entry entry8 = a;
      if (entry8 == null || measuringTimeMs2 - entry8.dk > 600L) {
         entry8 = new LoadingOverlayRenderer.Entry();
         a = entry8;
      }

      return entry8;
   }

   private static String a(MinecraftClient client3) {
      ArrayList items3 = new ArrayList();

      try {
         for (ResourcePackProfile resourcePackProfile : client3.getResourcePackManager().getEnabledProfiles()) {
            String id = resourcePackProfile.getId();
            if (id.startsWith("file/") || id.startsWith("server")) {
               String text12 = Formatting.strip(resourcePackProfile.getDisplayName().getString());
               if (text12 != null && !text12.isBlank()) {
                  items3.add(text12.strip());
               }
            }
         }
      } catch (RuntimeException exception) {
      }

      if (items3.isEmpty()) {
         return "";
      } else {
         return items3.size() > 2
            ? (String)items3.get(0) + " · " + (String)items3.get(1) + " · " + Translations.a("morevisuals.loading.more", items3.size() - 2)
            : String.join(" · ", items3);
      }
   }

   private static String b(@Nullable Text text13) {
      if (text13 != null && text13.getContent() instanceof TranslatableTextContent translatableTextContent2) {
         String text14 = switch (translatableTextContent2.getKey()) {
            case "connect.connecting" -> "connecting";
            case "connect.authorizing" -> "authorizing";
            case "connect.encrypting" -> "encrypting";
            case "connect.negotiating" -> "negotiating";
            case "connect.joining" -> "joining";
            case "connect.reconfiguring", "connect.reconfiging" -> "reconfiguring";
            case "connect.transferring" -> "transferring";
            default -> null;
         };
         if (text14 != null) {
            return Translations.y("morevisuals.loading.connect." + text14);
         }
      }

      return text13 != null ? text13.getString() : Translations.y("morevisuals.loading.connect.connecting");
   }

   private static final class Entry {
      final long bd = Util.getMeasuringTimeMs();
      final int ue = ThreadLocalRandom.current().nextInt(8);
      float hq;
      long dk = this.bd;

      float g() {
         return (float)(Util.getMeasuringTimeMs() - this.bd) / 1000.0F;
      }

      float f(float amount35, float amount36) {
         long measuringTimeMs3 = Util.getMeasuringTimeMs();
         float amount37 = Math.min(0.1F, (float)(measuringTimeMs3 - this.dk) / 1000.0F);
         this.dk = measuringTimeMs3;
         float amount38 = this.hq + (amount35 - this.hq) * (1.0F - (float)Math.exp(-amount37 * amount36));
         this.hq = Math.max(this.hq, Math.min(1.0F, amount38));
         return this.hq;
      }
   }
}
