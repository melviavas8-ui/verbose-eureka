package uwukozhurok.daamky.menu;

import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.realmsclient.RealmsMainScreen;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerData.State;
import net.minecraft.client.multiplayer.ServerData.Type;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.loading.LoadingOverlayRenderer;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontManager;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.render.canvas.LogoTexture;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.animation.ExponentialAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.cosmetics.wardrobe.WardrobeScreen;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public final class MainMenuScreen extends Screen {
   private static final float ud = 64.0F;
   private static final float aj = 400.0F;
   private static final float tp = 0.7200001F;
   private static final float qz = 0.5799999F;
   private static boolean cc;
   private final ServerListModel a_recovered1 = new ServerListModel();
   private final ExponentialAnimation b_recovered1 = new ExponentialAnimation(120, 0.1F);
   private @Nullable CharacterModel a_recovered3;
   private @Nullable ServerPing a_recovered4;
   private long aa;
   private float er;
   private float hy = -1.0F;
   private boolean gi;
   private float ce;
   private float gv;
   private float dl;
   private float tu;
   private float tc;
   private final SpringAnimation bl;
   private float th;
   private float qt;
   private float ua;
   private float jo;
   private float mx;
   private float su;
   private float ei;
   private float gz;
   private float ee;
   private float kn;
   private float nf;
   private @Nullable PlayerSkin d;
   private @Nullable ServerData b_recovered2;
   private @Nullable String k_recovered1;
   private boolean ex;
   private float hw;
   private @Nullable Runnable e;
   private final SpringAnimation ax;
   private float ad;
   private int nk;
   private final boolean gr;
   private final SpringAnimation am;
   private float ia;
   private static final int kx = RenderBudget.b("ui.main_menu");
   private final Runnable k_recovered2;
   private PanoramaLocation.@Nullable Data a_recovered5;
   private boolean gw;
   private @Nullable Identifier b_recovered4;
   private float ii;
   private @Nullable DynamicTexture b_recovered5;
   private Icon f;
   private float br;
   private static final int lx = RenderBudget.b("ui.accounts");
   private float io;

   public MainMenuScreen() {
      super(Component.translatable("narrator.screen.title"));
      this.gi = cc;
      this.tu = 0.7799999F;
      this.tc = 0.62F;
      this.bl = SpringAnimation.b(0.7200001F, SpringPreset.SOFT);
      this.th = 0.7200001F;
      this.qt = -0.42000002F;
      this.ei = 8.0F;
      this.gz = -1.0F;
      this.kn = 1.0F;
      this.nf = 9.0F;
      this.ax = SpringAnimation.b(Translations.cl() ? 0.0F : 1.0F, SpringPreset.SNAPPY);
      this.am = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      this.f = Icon.CHECK;
      this.nk = -10754917;
      this.br = 99.0F;
      this.hw = -1.0F;
      this.ia = 1.0F;
      this.k_recovered2 = () -> this.ia = 0.0F;
      this.gr = LoadingOverlayRenderer.ax();
   }

   public static float[] d(float amount, float amount2) {
      float amount3 = amount2 * (amount / amount2 < 1.5F ? 0.38000003F : 0.46000004F);
      float amount4 = amount * 0.7200001F;
      float amount5 = amount2 * 0.7900001F;
      return new float[]{amount4 + amount3 * 0.1F, amount5 - amount3 * 0.8F};
   }

   @Override
   protected void init() {
      if (this.a_recovered3 == null) {
         this.a_recovered3 = new CharacterModel();
      }

      if (this.a_recovered4 == null) {
         this.a_recovered4 = new ServerPing(this.minecraft);
      }

      FontManager.a(MenuTypography.c);
      PanoramaCapture.a(this.minecraft);
      if (!this.gw) {
         this.gw = true;
         PanoramaLocation.a_method141(this.minecraft).thenAcceptAsync(this::a, this.minecraft);
      }

      Translations.e(this.k_recovered2);
   }

   @Override
   public void removed() {
      if (this.a_recovered4 != null) {
         this.a_recovered4.close();
         this.a_recovered4 = null;
      }

      this.dv();

      this.gw = false;
      Translations.c(this.k_recovered2);
      if (!(this.minecraft.screen instanceof MainMenuScreen)) {
         SpaceBackground.ci();
         CharacterHalo.ib();
      }
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void tick() {
      if (this.a_recovered4 != null) {
         this.a_recovered4.ab();
      }
   }

   @Override
   public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      RenderBudget.a(kx, ProfilingStage.GUI_EXTRACT);

      try {
         this.a(context, deltaTicks);
      } finally {
         RenderBudget.ht();
      }
   }

   private void a(GuiGraphics context2, float amount6) {
      float amount7 = MainMenuFeature.au();
      float amount8 = this.hw < 0.0F ? 0.0F : ab(this.hw / 0.25F);
      switch (MainMenuFeature.a()) {
         case SPACE:
            DaamkyNightBackground.draw(context2, this.width, this.height, this.er, this.gv * amount7, this.dl * amount7);
            return;
         case LAST_FRAME:
            float amount9 = 1.0F + 0.034999996F * (float)Math.sin(this.er * 0.9F);
            if (PanoramaRenderer.a(this.minecraft, this.ce + this.gv * 1.5F * amount7, 3.0F + this.dl * 1.5F * amount7, 70.0F - 15.0F * amount8, this.er, amount9, 0.55F, 0.6F, 1.0F)) {
               return;
            }
         default:
            PanoramaRenderer.k(() -> this.renderPanorama(context2, amount6));
      }
   }

   @Override
   public void render(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      RenderBudget.a(kx, ProfilingStage.GUI_EXTRACT);

      try {
         this.a(context, mouseX, mouseY, deltaTicks);

      } finally {
         RenderBudget.ht();
      }
   }

   private void a(GuiGraphics context3, int value, int value2, float amount10) {
      long timestamp = System.nanoTime();
      float amount11 = this.aa == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.aa) / 1.0E9F);
      this.aa = timestamp;
      this.er += amount11;
      boolean enabled = bw_method152();
      if (enabled && this.hy < 0.0F) {
         this.hy = this.gi ? 10.0F : 0.0F;
      }

      if (this.hy >= 0.0F) {
         this.hy += amount11;
      }

      for (int index = this.b_recovered1.j(amount11); index > 0; index--) {
         this.a(this.b_recovered1.bo(), value);
      }

      Canvas canvas2 = new Canvas(context3);
      float amount12 = canvas2.d(1.0F);
      float width2 = this.width;
      float height2 = this.height;
      this.a_recovered1.l = value;
      this.a_recovered1.c = value2;
      this.a_recovered1.y();
      float amount13 = this.gr && MainMenuFeature.a() == MainMenuFeature.Mode.SPACE ? 1.0F : (this.hy < 0.0F ? 0.0F : ab(this.hy / 0.4F));
      float amount14 = this.hw < 0.0F ? 1.0F : 1.0F - ab(this.hw / 0.25F);
      this.h(canvas2, width2, height2, amount13);

      if (this.hy >= 0.0F) {
         this.i(canvas2, amount12, width2, amount14 * this.c(0));
         this.d(canvas2, amount12, amount14);
         float amount15 = this.b(canvas2, amount12, 252.0F * amount12, amount14 * this.c(2));
         amount15 = this.a(canvas2, amount12, amount15 + 16.0F * amount12, amount14);
         this.f(canvas2, amount12, amount15 + 14.0F * amount12, amount14 * this.c(6));
         this.e(canvas2, amount12, height2, amount14 * this.c(7));
         this.i(canvas2, amount12, width2, height2, amount14 * this.c(8));
         this.b(canvas2, amount12, width2, height2, amount14 * ab((this.hy - 0.35F) / 0.5F));
         context3.nextStratum();
         this.a(canvas2, amount12, amount14);
         RenderBudget.a(lx, ProfilingStage.GUI_EXTRACT);

         try {

         } finally {
            RenderBudget.ht();
         }

         this.g(canvas2, amount12, width2, height2);
         if (false) {
            context3.nextStratum();
            RenderBudget.a(lx, ProfilingStage.GUI_EXTRACT);

            try {

            } finally {
               RenderBudget.ht();
            }
         }
      }

      if (amount13 < 1.0F) {
         canvas2.a(0.0F, 0.0F, width2, height2, 0.0F, Canvas.a(-16447733, 1.0F - amount13), Canvas.a(-16447733, 1.0F - amount13), 0, false);
      }

      if (training != null) {
         context3.nextStratum();
         drawTraining(canvas2, amount11);
      }
      if (Welcome.active()) {
         this.a_recovered1.ia();
         if (this.hy >= 0 && Minecraft.getInstance().getOverlay() == null)
            Welcome.draw(canvas2, this.a_recovered1);
      }
      this.a_recovered1.ds();
      this.a_recovered1.j(amount11);
      if (this.hw >= 0.0F) {
         this.hw += amount11;
         if (this.hw >= 0.25F && this.e != null) {
            Runnable runnable = this.e;
            this.e = null;
            runnable.run();
         }
      }
   }

   private void a(float amount16, int value3) {
      this.ce = (this.ce + 2.0F * amount16) % 360.0F;
      float amount17 = this.width > 0 ? (float)(this.a_recovered1.l / this.width - 0.5) * 2.0F : 0.0F;
      float amount18 = this.height > 0 ? (float)(this.a_recovered1.c / this.height - 0.5) * 2.0F : 0.0F;
      this.gv = this.gv + (Math.max(-1.0F, Math.min(1.0F, amount17)) - this.gv) * Math.min(1.0F, amount16 * 2.5F);
      this.dl = this.dl + (Math.max(-1.0F, Math.min(1.0F, amount18)) - this.dl) * Math.min(1.0F, amount16 * 2.5F);

      this.ax.c(Translations.cl() ? 0.0F : 1.0F);
      this.ax.s(amount16);
      this.am.c(this.ex ? 1.0F : 0.0F);
      this.am.s(amount16);
      this.ia = Math.min(1.0F, this.ia + amount16 / 0.35F);
      this.br += amount16;
      this.th = this.bl.eg;
      this.bl.c(false ? 0.5799999F : 0.7200001F);
      this.bl.s(amount16);
      float amount19 = Math.abs(this.bl.eg - this.th) / Math.max(amount16, 1.0E-4F);
      float amount20 = Math.min(1.0F, amount19 * 6.0F);
      this.mx = this.mx + (amount20 - this.mx) * Math.min(1.0F, amount16 * 10.0F);
      this.su = this.su + amount16 * 9.0F * this.mx;
      float amount21 = this.bl.eg * this.width;
      float amount22 = Math.max(-1.0F, Math.min(1.0F, (float)((amount21 - this.a_recovered1.l) / (this.width * 0.35999999999999993)))) * 0.62F;
      float amount23 = false ? 0.5F : -0.42000002F;
      float amount24 = this.mx > 0.3F ? (this.bl.bo < this.bl.eg ? -1.3500001F : 1.3500001F) : amount23 + (amount22 - amount23) * 0.21999998F;
      this.qt = this.qt + (amount24 - this.qt) * Math.min(1.0F, amount16 * (this.mx > 0.3F ? 9.0F : 4.0F));
      float amount25 = this.mx > 0.3F ? 0.0F : Math.max(-0.61999995F, Math.min(0.62F, amount22 - this.qt));
      this.ua = this.ua + (amount25 - this.ua) * Math.min(1.0F, amount16 * 6.0F);
      float amount26 = this.mx > 0.3F
         ? 0.0F
         : Math.max(-1.0F, Math.min(1.0F, (float)((this.a_recovered1.c - this.height * 0.38000000000000006) / (this.height * 0.5)))) * 0.35F;
      this.jo = this.jo + (amount26 - this.jo) * Math.min(1.0F, amount16 * 6.0F);
      this.ei -= amount16;
      if (this.ei <= 0.0F && this.gz < 0.0F && this.mx < 0.1F) {
         this.gz = 0.0F;
         this.ei = 20.0F + ThreadLocalRandom.current().nextFloat() * 20.0F;
      }

      if (this.gz >= 0.0F) {
         this.gz += amount16 / 1.8F;
         if (this.gz > 1.0F) {
            this.gz = -1.0F;
         }
      }

      this.ee = Math.max(0.0F, this.ee - amount16 / 0.5F);
      this.ad = Math.max(0.0F, this.ad - amount16 / 0.35F);
      this.kn = Math.min(1.0F, this.kn + amount16 / 0.5F);
      this.nf = Math.min(9.0F, this.nf + amount16 / 0.6499999F);
   }

   private void h(Canvas canvas3, float amount27, float amount28, float amount29) {
      // The forest is already dark: keep the original image visible behind the controls.
      float amount30 = MainMenuFeature.a() == MainMenuFeature.Mode.SPACE ? 0.24F : 1.0F;
      canvas3.a(0.0F, 0.0F, amount27 * 0.5F, amount28, Canvas.a(-1509488112, amount29 * amount30), Canvas.a(461328, amount29));
      canvas3.a(0.0F, amount28 * 0.62F, amount27, amount28 * 0.38000003F, 0.0F, Canvas.a(461328, amount29), Canvas.a(-1727591920, amount29 * amount30), 0, false);
      canvas3.a(0.0F, 0.0F, amount27, amount28 * 0.15999998F, 0.0F, Canvas.a(1711737360, amount29 * amount30), Canvas.a(461328, amount29), 0, false);
      canvas3.a(amount27 * 0.7200001F, 0.0F, amount27 * 0.27999997F, amount28, Canvas.a(461328, amount29), Canvas.a(1493633552, amount29 * amount30));
   }

   private void i(Canvas canvas5, float amount48, float amount49, float amount50) {
      if (!(amount50 <= 0.01F)) {
         float amount51 = 24.0F * amount48;
         float amount52 = 44.0F * amount48;
         boolean enabled2 = true;
         String text2 = Translations.y(enabled2 ? "qjangle.porog.tier.dev" : "qjangle.porog.tier.active");
         float amount53 = canvas5.b(MenuTypography.z, "Daamky");
         float amount54 = canvas5.b(MenuTypography.bi, text2) + 14.0F * amount48;
         float amount55 = 14.0F * amount48 + 22.0F * amount48 + 10.0F * amount48 + amount53 + 10.0F * amount48 + amount54 + 12.0F * amount48;
         float amount56 = 40.0F * amount48;
         canvas5.a(amount56, amount51, amount55, amount52, amount52 / 2.0F, GlassStyle.b, amount50);
         a(canvas5, amount56 + 14.0F * amount48 + 11.0F * amount48, amount51 + amount52 / 2.0F, 11.0F * amount48, amount50);
         float amount57 = canvas5.a(MenuTypography.z, "Daamky", amount56 + 46.0F * amount48, canvas5.a(MenuTypography.z, amount51 + amount52 / 2.0F), Canvas.a(-788999, amount50));
         int value4 = enabled2 ? -14249 : ThemeColors.nh;
         canvas5.a(
            amount57 + 10.0F * amount48,
            amount51 + amount52 / 2.0F - 8.5F * amount48,
            amount54,
            17.0F * amount48,
            8.5F * amount48,
            Canvas.a(MenuDrawing.f(value4, 46), amount50),
            Canvas.a(MenuDrawing.f(value4, 36), amount50),
            0,
            false
         );
         canvas5.a(MenuTypography.bi, text2, amount57 + 17.0F * amount48, canvas5.a(MenuTypography.bi, amount51 + amount52 / 2.0F), Canvas.a(value4, amount50));
         float amount58 = amount49 - 40.0F * amount48 - amount52;
         MenuDrawing.b(canvas5, this.a_recovered1, "top.quit", amount58, amount51, amount52, Icon.POWER, 18.0F * amount48, amount50, () -> this.minecraft.stop());
         amount58 -= 10.0F * amount48 + amount52;
         MenuDrawing.b(
            canvas5,
            this.a_recovered1,
            "top.options",
            amount58,
            amount51,
            amount52,
            Icon.GEAR,
            19.0F * amount48,
            amount50,
            () -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options))
         );
         float amount59 = 128.0F * amount48;
         amount58 -= 10.0F * amount48 + amount59;
         this.a(canvas5, amount48, amount58, amount51, amount59, amount52, amount50);
      }
   }

   private void a(Canvas canvas6, float amount60, float amount61, float amount62, float amount63, float amount64, float amount65) {
      canvas6.a(amount61, amount62, amount63, amount64, amount64 / 2.0F, GlassStyle.b, amount65);
      float amount66 = amount63 / 2.0F;
      float amount67 = amount66 - 10.0F * amount60;
      float amount68 = amount64 - 10.0F * amount60;
      float amount69 = amount61 + 5.0F * amount60 + this.ax.eg * amount66;
      canvas6.a(amount69, amount62 + 5.0F * amount60, amount67, amount68, amount68 / 2.0F, Canvas.a(-134217729, amount65), Canvas.a(-3614748, amount65), Math.round(70.0F * amount65), true);
      String[] values = new String[]{"RU", "EN"};
      Translations.Mode[] values2 = new Translations.Mode[]{Translations.Mode.RU, Translations.Mode.EN};

      for (int index3 = 0; index3 < 2; index3++) {
         float amount70 = amount61 + index3 * amount66;
         Translations.Mode mode2 = values2[index3];
         this.a_recovered1.a("lang." + values[index3], amount70, amount62, amount66, amount64, () -> this.a(mode2));
         float amount71 = 1.0F - Math.abs(this.ax.eg - index3);
         int value5 = MenuDrawing.d(MenuDrawing.d(-790830100, -788999, this.a_recovered1.a_method146("lang." + values[index3])), ThemeColors.uy, Math.max(0.0F, amount71));
         float amount72 = canvas6.b(MenuTypography.e, values[index3]);
         canvas6.a(MenuTypography.e, values[index3], amount70 + (amount66 - amount72) / 2.0F, canvas6.a(MenuTypography.e, amount62 + amount64 / 2.0F), Canvas.a(value5, amount65));
      }
   }

   private void d(Canvas canvas7, float amount73, float amount74) {
      float amount75 = amount74 * this.c(1);
      float amount76 = (1.0F - this.c(1)) * -24.0F * amount73;
      float amount77 = 64.0F * amount73 + amount76;
      float amount78 = 172.0F * amount73;
      a(canvas7, amount77 + 18.0F * amount73, amount78, 18.0F * amount73, amount75);
      canvas7.a(MenuTypography.bu, "Daamky", amount77 + 50.0F * amount73, canvas7.a(MenuTypography.bu, amount78), Canvas.a(-788999, amount75));
      float amount79 = amount74 * this.c(1) * this.j(0);
      canvas7.a(MenuTypography.bw, Translations.cl() ? "Твой мир. Твой стиль." : "Your world. Your style.", amount77 + 2.0F * amount73, canvas7.a(MenuTypography.bw, amount78 + 44.0F * amount73), Canvas.a(-790830100, amount79));
   }

   private static void a(Canvas canvas8, float amount80, float amount81, float amount82, float amount83) {
      LogoTexture.e(canvas8, amount80 - amount82, amount81 - amount82, 2.0F * amount82, amount83);
   }

   private float b(Canvas canvas9, float amount84, float amount85, float amount86) {
      float amount87 = 64.0F * amount84 + (1.0F - this.c(2)) * -24.0F * amount84;
      float amount88 = 400.0F * amount84;
      float amount89 = 104.0F * amount84;
      if (amount86 <= 0.01F) {
         return amount85 + amount89;
      }

      MenuDrawing.a(canvas9, this.a_recovered1, "continue", amount87, amount85, amount88, amount89, 20.0F * amount84, amount86, this::bw_method151);
      float amount90 = amount87 + 16.0F * amount84;
      float amount91 = amount85 + 16.0F * amount84;
      float amount92 = 128.0F * amount84;
      float amount93 = 72.0F * amount84;
      Identifier identifier = this.b();
      if (identifier != null) {
         canvas9.a(MenuTextures.a(identifier, false), amount90, amount91, amount92, amount93, 10.0F * amount84, Canvas.a(-1, amount86), 0.0F, 0.21999998F, 1.0F, 0.7799999F);
      } else {
         canvas9.a(amount90, amount91, amount92, amount93, 10.0F * amount84, Canvas.a(ThemeColors.w(64), amount86), Canvas.a(ThemeColors.w(31), amount86), 30, false);
         canvas9.a(
            this.a_recovered5 == null ? Icon.PLUS : (this.a_recovered5.kind() == PanoramaLocation.Mode.SERVER ? Icon.SERVER : Icon.IMAGE),
            amount90 + amount92 / 2.0F - 14.0F * amount84,
            amount91 + amount93 / 2.0F - 14.0F * amount84,
            28.0F * amount84,
            Canvas.a(-790830100, amount86)
         );
      }

      float amount94 = 40.0F * amount84;
      float amount95 = amount90 + amount92 + 16.0F * amount84;
      float amount96 = amount88 - (amount95 - amount87) - 14.0F * amount84 - amount94 - 10.0F * amount84;
      int value6 = -1716010546;
      String text3;
      String text4;
      String text5;
      if (this.a_recovered5 == null) {
         text3 = Translations.y("qjangle.porog.continue");
         text4 = Translations.y("qjangle.porog.create_world");
         text5 = Translations.y("qjangle.porog.create_world_sub");
      } else {
         text3 = Translations.y("qjangle.porog.continue");
         text4 = this.a_recovered5.name();
         text5 = this.ch();
         if (this.a_recovered5.kind() == PanoramaLocation.Mode.SERVER && this.b_recovered2 != null && this.b_recovered2.state() == State.SUCCESSFUL) {
            value6 = -790830100;
         }
      }

      float amount97 = amount86 * this.j(1);
      canvas9.a(MenuTypography.ek, text3.toUpperCase(Locale.ROOT), amount95, canvas9.a(MenuTypography.ek, amount85 + 30.0F * amount84), Canvas.a(ThemeColors.nh, amount97));
      canvas9.a(MenuTypography.ch, MenuDrawing.a_method149(canvas9, MenuTypography.ch, text4, amount96), amount95, canvas9.a(MenuTypography.ch, amount85 + 52.0F * amount84), Canvas.a(-788999, amount86));
      float amount98 = amount95;
      if (this.a_recovered5 != null
         && this.a_recovered5.kind() == PanoramaLocation.Mode.SERVER
         && this.b_recovered2 != null
         && this.b_recovered2.state() == State.SUCCESSFUL) {
         canvas9.a(amount98 + 4.0F * amount84, amount85 + 74.0F * amount84, 3.5F * amount84, Canvas.a(-10754917, amount86), Canvas.a(-10754917, amount86), 0);
         amount98 += 14.0F * amount84;
      }

      float amount99 = amount96 - (amount98 - amount95);
      if (this.a_recovered5 != null && this.a_recovered5.kind() == PanoramaLocation.Mode.WORLD && canvas9.b(MenuTypography.be, text5) > amount99) {
         text5 = Translations.b(this.a_recovered5.at(), System.currentTimeMillis());
      }

      canvas9.a(MenuTypography.be, MenuDrawing.a_method149(canvas9, MenuTypography.be, text5, amount99), amount98, canvas9.a(MenuTypography.be, amount85 + 74.0F * amount84), Canvas.a(value6, amount97));
      float amount100 = amount87 + amount88 - 14.0F * amount84 - amount94;
      float amount101 = amount85 + (amount89 - amount94) / 2.0F;
      float amount102 = this.a_recovered1.a_method146("continue");
      canvas9.a(
         amount100 + amount94 / 2.0F,
         amount101 + amount94 / 2.0F,
         amount94 / 2.0F,
         Canvas.a(MenuDrawing.b(ThemeColors.nh, 0.15F * amount102), amount86),
         Canvas.a(-10694673, amount86),
         Math.round(40.0F * amount86)
      );
      canvas9.a(Icon.PLAY, amount100 + 11.0F * amount84 + 2.0F * amount84 * amount102, amount101 + 11.0F * amount84, 18.0F * amount84, Canvas.a(ThemeColors.uy, amount86));
      return amount85 + amount89;
   }

   private @Nullable Identifier b() {
      PanoramaCapture.Data2 data2 = PanoramaCapture.a_method187();
      Identifier identifier2 = PanoramaCapture.a_method185();
      PanoramaLocation.Data a_recovered52 = this.a_recovered5;
      return a_recovered52 != null && data2 != null && identifier2 != null && data2.id().equals(a_recovered52.id()) && data2.kind().equals(a_recovered52.kind().name().toLowerCase(Locale.ROOT))
         ? identifier2
         : this.b_recovered4;
   }

   private String ch() {
      PanoramaLocation.Data a_recovered53 = this.a_recovered5;
      if (a_recovered53 == null) {
         return "";
      }

      long timestamp2 = System.currentTimeMillis();
      if (a_recovered53.kind() == PanoramaLocation.Mode.WORLD) {
         String text6 = a_recovered53.hardcore()
            ? Translations.y("qjangle.porog.mode.hardcore")
            : (Translations.e("qjangle.porog.mode." + a_recovered53.mode()) ? Translations.y("qjangle.porog.mode." + a_recovered53.mode()) : a_recovered53.mode());
         return (text6.isEmpty() ? "" : text6 + " · ") + Translations.b(a_recovered53.at(), timestamp2);
      }

      ServerData b_recovered22 = this.b_recovered2;
      if (b_recovered22 == null || b_recovered22.state() == State.INITIAL || b_recovered22.state() == State.PINGING) {
         return Translations.y("qjangle.porog.server_pinging");
      }

      if (b_recovered22.state() == State.UNREACHABLE) {
         return Translations.y("qjangle.porog.server_offline");
      }

      String text7 = b_recovered22.players != null ? Translations.f(b_recovered22.players.online()) : "";
      return Translations.a("qjangle.porog.server_ping", Long.toString(b_recovered22.ping), text7);
   }

   private float a(Canvas canvas10, float amount103, float amount104, float amount105) {
      boolean enabled3 = this.minecraft.allowsMultiplayer();
      String[] values3 = new String[]{"singleplayer", "multiplayer", "account", "training"};
      Icon[] values4 = new Icon[]{Icon.HOME, Icon.GLOBE, Icon.USER, Icon.SWORD};
      Runnable[] values5 = new Runnable[]{() -> this.minecraft.setScreen(new SelectWorldScreen(this)), () -> {
         if (!enabled3) {
            this.a(Translations.y("qjangle.porog.multiplayer_off"), Icon.WARNING, -14249);
         } else {
            this.minecraft.setScreen(this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this));
         }
      }, () -> this.minecraft.setScreen(new daamky.qjangle.NickScreen(this)),
         () -> { this.ex = false; trainingTime = 0; training = new daamky.training.TrainingScreen(); }};
      float amount106 = 400.0F * amount103;
      float amount107 = 48.0F * amount103;

      for (int index4 = 0; index4 < values3.length; index4++) {
         float amount108 = this.c(3 + index4);
         float amount109 = amount105 * amount108;
         float amount110 = 64.0F * amount103 + (1.0F - amount108) * -24.0F * amount103;
         String text8 = "btn." + values3[index4];
         MenuDrawing.a(canvas10, this.a_recovered1, text8, amount110, amount104, amount106, amount107, 16.0F * amount103, amount109, values5[index4]);
         float amount111 = this.a_recovered1.a_method146(text8);
         boolean enabled4 = index4 == 3;
         if (enabled4) {
            canvas10.a(amount110, amount104, amount106, amount107, 16.0F * amount103, 1.4F * amount103, Canvas.a(MenuDrawing.f(ThemeColors.nh, 140 + Math.round(64.0F * amount111)), amount109));
         }

         boolean enabled5 = index4 == 1 && !enabled3;
         int value7 = enabled5 ? -1716010546 : (enabled4 ? ThemeColors.nh : -788999);
         canvas10.a(values4[index4], amount110 + 18.0F * amount103 + 2.0F * amount103 * amount111, amount104 + amount107 / 2.0F - 10.0F * amount103, 20.0F * amount103, Canvas.a(value7, amount109));
         canvas10.a(
            MenuTypography.ea,
            index4 == 3 ? "Тренировка" : index4 == 2 ? (Translations.cl() ? "Аккаунт" : "Account") : Translations.y("qjangle.porog." + values3[index4]),
            amount110 + 52.0F * amount103,
            canvas10.a(MenuTypography.ea, amount104 + amount107 / 2.0F),
            Canvas.a(enabled4 ? -788999 : value7, amount109 * this.j(2 + index4))
         );
         canvas10.a(
            Icon.CHEVRON_RIGHT,
            amount110 + amount106 - 32.0F * amount103 + 2.0F * amount103 * amount111,
            amount104 + amount107 / 2.0F - 7.0F * amount103,
            14.0F * amount103,
            Canvas.a(1723318734, amount109 * amount111)
         );
         amount104 += amount107 + 10.0F * amount103;
      }

      return amount104 - 10.0F * amount103;
   }

   private void f(Canvas canvas11, float amount112, float amount113, float amount114) {
      if (!(amount114 <= 0.01F)) {
         boolean enabled6 = FabricLoader.getInstance().isModLoaded("modmenu");
         List<String> items = enabled6 ? List.of("options", "mods", "more", "quit") : List.of("options", "more", "quit");
         float amount115 = 8.0F * amount112;
         float amount116 = (400.0F * amount112 - amount115 * (items.size() - 1)) / items.size();
         float amount117 = 54.0F * amount112;
         float amount118 = 64.0F * amount112 + (1.0F - this.c(6)) * -24.0F * amount112;

         for (String text9 : items) {
            String text10 = "small." + text9;

            Icon icon2 = switch (text9) {
               case "options" -> Icon.GEAR;
               case "mods" -> Icon.GRID;
               case "more" -> Icon.DOTS;
               default -> Icon.POWER;
            };

            Runnable runnable2 = switch (text9) {
               case "options" -> () -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
               case "mods" -> this::eh;
               case "more" -> () -> this.ex = !this.ex;
               default -> () -> this.minecraft.stop();
            };
            MenuDrawing.a(canvas11, this.a_recovered1, text10, amount118, amount113, amount116, amount117, 14.0F * amount112, amount114, runnable2);
            float amount119 = this.a_recovered1.a_method146(text10);
            canvas11.a(
               icon2,
               amount118 + amount116 / 2.0F - 9.0F * amount112,
               amount113 + 10.0F * amount112 - 1.5F * amount112 * amount119,
               18.0F * amount112,
               Canvas.a(MenuDrawing.d(-790830100, -788999, amount119), amount114)
            );
            String text11 = Translations.y("qjangle.porog." + text9);
            float amount120 = canvas11.b(MenuTypography.eb, text11);
            canvas11.a(MenuTypography.eb, text11, amount118 + (amount116 - amount120) / 2.0F, canvas11.a(MenuTypography.eb, amount113 + 40.0F * amount112), Canvas.a(-790830100, amount114 * this.j(6)));
            if (text9.equals("more")) {
               this.io = amount118 + amount116 / 2.0F;
            }

            this.ii = amount113;
            amount118 += amount116 + amount115;
         }
      }
   }

   private void a(Canvas canvas12, float amount121, float amount122) {
      float amount123 = amount122 * Math.max(0.0F, Math.min(1.0F, this.am.eg));
      if (!(amount123 <= 0.01F)) {
         String[] values6 = new String[]{"realms", "language", "accessibility", "credits", "classic"};
         Icon[] values7 = new Icon[]{Icon.SERVER, Icon.GLOBE, Icon.USER, Icon.IMAGE, Icon.GRID};
         Runnable[] values8 = new Runnable[]{
            () -> this.minecraft.setScreen(new RealmsMainScreen(this)),
            () -> this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager())),
            () -> this.minecraft.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options)),
            () -> this.minecraft.setScreen(new CreditsAndAttributionScreen(this)),
            () -> {
               MainMenuFeature.bi = true;
               this.minecraft.setScreen(new TitleScreen());
            }
         };
         float amount124 = 270.0F * amount121;
         float amount125 = 40.0F * amount121;
         float amount126 = values6.length * amount125 + 12.0F * amount121;
         float amount127 = Math.max(8.0F * amount121, this.io - amount124 / 2.0F);
         float amount128 = this.ii - amount126 - 10.0F * amount121 + (1.0F - amount123) * 8.0F * amount121;
         this.a_recovered1.b("more.box", amount127, amount128, amount124, amount126);
         canvas12.a(amount127, amount128, amount124, amount126, 18.0F * amount121, GlassStyle.c, amount123);

         for (int index5 = 0; index5 < values6.length; index5++) {
            float amount129 = amount128 + 6.0F * amount121 + index5 * amount125;
            String text12 = "more." + values6[index5];
            Runnable runnable3 = values8[index5];
            this.a_recovered1.a(text12, amount127 + 6.0F * amount121, amount129, amount124 - 12.0F * amount121, amount125, () -> {
               this.ex = false;
               runnable3.run();
            });
            float amount130 = this.a_recovered1.a_method146(text12);
            if (amount130 > 0.01F) {
               canvas12.a(
                  amount127 + 6.0F * amount121,
                  amount129,
                  amount124 - 12.0F * amount121,
                  amount125,
                  12.0F * amount121,
                  Canvas.a(536870911, amount130 * amount123),
                  Canvas.a(352321535, amount130 * amount123),
                  0,
                  false
               );
            }

            canvas12.a(values7[index5], amount127 + 18.0F * amount121, amount129 + amount125 / 2.0F - 8.0F * amount121, 16.0F * amount121, Canvas.a(-790830100, amount123));
            canvas12.a(
               MenuTypography.z, Translations.y("qjangle.porog.more." + values6[index5]), amount127 + 44.0F * amount121, canvas12.a(MenuTypography.z, amount129 + amount125 / 2.0F), Canvas.a(-788999, amount123)
            );
         }
      }
   }

   private void e(Canvas canvas13, float amount131, float amount132, float amount133) {
      if (!(amount133 <= 0.01F) && this.a_recovered4 != null) {
         float amount134 = 40.0F * amount131;
         float amount135 = amount132 - 128.0F * amount131;
         canvas13.a(
            MenuTypography.ek,
            Translations.y("qjangle.porog.quick_join").toUpperCase(Locale.ROOT),
            amount134 + 2.0F * amount131,
            canvas13.a(MenuTypography.ek, amount135 - 14.0F * amount131),
            Canvas.a(-1716010546, amount133 * this.j(7))
         );
         List items2 = this.a_recovered4.g();
         float amount136 = 200.0F * amount131;
         float amount137 = 56.0F * amount131;
         if (items2.isEmpty()) {
            String text13 = Translations.y("qjangle.porog.no_servers");
            float amount138 = canvas13.b(MenuTypography.z, text13) + 36.0F * amount131;
            MenuDrawing.a(canvas13, this.a_recovered1, "quick.add", amount134, amount135, amount138, amount137, 16.0F * amount131, text13, MenuTypography.z, -790830100, amount133, this::ek);
         } else {
            for (int index6 = 0; index6 < items2.size(); index6++) {
               ServerData serverInfo = (ServerData)items2.get(index6);
               String text14 = "quick." + index6;
               MenuDrawing.a(canvas13, this.a_recovered1, text14, amount134, amount135, amount136, amount137, 16.0F * amount131, amount133, () -> this.d(serverInfo));
               Identifier identifier3 = this.a_recovered4.a(serverInfo);
               if (identifier3 != null) {
                  canvas13.a(MenuTextures.a(identifier3, false), amount134 + 12.0F * amount131, amount135 + 12.0F * amount131, 32.0F * amount131, 32.0F * amount131, 8.0F * amount131, Canvas.a(-1, amount133));
               } else {
                  canvas13.a(
                     amount134 + 12.0F * amount131,
                     amount135 + 12.0F * amount131,
                     32.0F * amount131,
                     32.0F * amount131,
                     8.0F * amount131,
                     Canvas.a(ThemeColors.w(51), amount133),
                     Canvas.a(ThemeColors.w(26), amount133),
                     0,
                     false
                  );
                  canvas13.a(Icon.SERVER, amount134 + 19.0F * amount131, amount135 + 19.0F * amount131, 18.0F * amount131, Canvas.a(-790830100, amount133));
               }

               float amount139 = amount134 + 54.0F * amount131;
               float amount140 = amount136 - 64.0F * amount131;
               canvas13.a(MenuTypography.eb, MenuDrawing.a_method149(canvas13, MenuTypography.eb, serverInfo.name, amount140), amount139, canvas13.a(MenuTypography.eb, amount135 + 21.0F * amount131), Canvas.a(-788999, amount133));
               a(canvas13, amount131, amount139, amount135 + 38.0F * amount131, serverInfo, amount133);
               String text15 = serverInfo.state() == State.SUCCESSFUL && serverInfo.players != null
                  ? Translations.b(serverInfo.players.online())
                  : (serverInfo.state() == State.UNREACHABLE ? "—" : "…");
               canvas13.a(MenuTypography.be, text15, amount139 + 22.0F * amount131, canvas13.a(MenuTypography.be, amount135 + 38.0F * amount131), Canvas.a(-1716010546, amount133));
               amount134 += amount136 + 10.0F * amount131;
            }

            String text16 = Translations.y("qjangle.porog.all_servers");
            float amount141 = canvas13.b(MenuTypography.eb, text16) + 24.0F * amount131;
            this.a_recovered1.a("quick.all", amount134, amount135, amount141, amount137, this::ek);
            float amount142 = this.a_recovered1.a_method146("quick.all");
            canvas13.a(MenuTypography.eb, text16, amount134 + 12.0F * amount131, canvas13.a(MenuTypography.eb, amount135 + amount137 / 2.0F), Canvas.a(MenuDrawing.d(-1716010546, -788999, amount142), amount133));
         }
      }
   }

   private static void a(Canvas canvas14, float amount143, float amount144, float amount145, ServerData serverInfo2, float amount146) {
      byte value8 = 0;
      int value9 = 1723318734;
      if (serverInfo2.state() == State.SUCCESSFUL) {
         value8 = (byte)(serverInfo2.ping < 150L ? 4 : (serverInfo2.ping < 300L ? 3 : (serverInfo2.ping < 600L ? 2 : 1)));
         value9 = serverInfo2.ping < 150L ? -10754917 : (serverInfo2.ping < 300L ? -14249 : -38022);
      } else if (serverInfo2.state() == State.UNREACHABLE || serverInfo2.state() == State.INCOMPATIBLE) {
         value9 = -38022;
      }

      for (int index7 = 0; index7 < 4; index7++) {
         float amount147 = (3.0F + index7 * 2.2F) * amount143;
         float amount148 = amount144 + index7 * 4 * amount143;
         int value10 = index7 < value8 ? value9 : 872415231;
         canvas14.a(amount148, amount145 + 5.0F * amount143 - amount147, 2.6F * amount143, amount147, 1.2F * amount143, Canvas.a(value10, amount146), Canvas.a(value10, amount146), 0, false);
      }
   }

   private void i(Canvas canvas15, float amount149, float amount150, float amount151, float amount152) {
      if (!(amount152 <= 0.01F)) {
         String text17 = "0.1.0";
         String text18 = Translations.a("qjangle.porog.footer", text17, SharedConstants.getCurrentVersion().name())
            + Translations.y(true ? "qjangle.porog.dev_build" : "qjangle.porog.genuine");
         float amount153 = canvas15.a(MenuTypography.m, amount151 - 20.0F * amount149);
         canvas15.a(MenuTypography.m, text18, 40.0F * amount149, amount153, Canvas.a(1723318734, amount152));
         String string = Component.translatable("title.credits").getString();
         float amount154 = canvas15.b(MenuTypography.m, string);
         float amount155 = amount150 - 40.0F * amount149 - amount154;
         this.a_recovered1
            .a(
               "footer.credits",
               amount155 - 6.0F * amount149,
               amount151 - 34.0F * amount149,
               amount154 + 12.0F * amount149,
               28.0F * amount149,
               () -> this.minecraft.setScreen(new CreditsAndAttributionScreen(this))
            );
         canvas15.a(MenuTypography.m, string, amount155, amount153, Canvas.a(MenuDrawing.d(1723318734, -790830100, this.a_recovered1.a_method146("footer.credits")), amount152));
      }
   }

   private void b(Canvas canvas16, float amount156, float amount157, float amount158, float amount159) {
      if (!(amount159 <= 0.01F) && this.a_recovered3 != null) {
         float amount160 = amount158 * (amount157 / amount158 < 1.5F ? 0.38000003F : 0.46000004F);
         float amount161 = amount157 * this.bl.eg;
         float amount162 = amount158 * 0.7900001F - (1.0F - amount159) * 8.0F * amount156;
         this.tu = (amount161 + amount160 * 0.1F) / amount157;
         this.tc = 1.0F - (amount162 - amount160 * 0.8F) / amount158;
         float amount163 = amount160 * 0.33000004F;
         float amount164 = amount163 * 0.26999998F;
         canvas16.a_method108().pose().pushMatrix();

         try {
            canvas16.a_method108().pose().translate(amount161, amount162 + 2.0F * amount156);
            canvas16.a_method108().pose().scale(1.0F, amount164 / amount163);
            canvas16.a(-amount163, -amount163, 2.0F * amount163, 2.0F * amount163, amount163, GlassStyle.b, amount159);
            canvas16.a(0.0F, -amount163 * 0.15F, amount163 * 0.8600001F, Canvas.a(352321535, amount159), Canvas.a(16777215, amount159), 0);
            float amount165 = 0.85F + 0.15F * (float)Math.sin(this.er * 1.3F);
            canvas16.a(0.0F, 0.0F, amount163 * 0.92F, Canvas.a(ThemeColors.w(24), amount159 * amount165), Canvas.a(ThemeColors.w(10), amount159 * amount165), 0);
            canvas16.a(0.0F, 0.0F, amount163 * 0.62F, Canvas.a(ThemeColors.w(36), amount159 * amount165), Canvas.a(ThemeColors.w(20), amount159 * amount165), 0);
            canvas16.a(0.0F, 0.0F, amount163 * 0.33999997F, Canvas.a(783675903, amount159 * amount165), Canvas.a(ThemeColors.w(31), amount159 * amount165), 0);
            canvas16.a(0.0F, -amount163 * 0.03F, amount163 * 0.25999996F, Canvas.a(805306368, amount159), Canvas.a(805306368, amount159), 0);
            canvas16.a(-amount163, -amount163, 2.0F * amount163, 2.0F * amount163, amount163, 2.6F * amount156, Canvas.a(ThemeColors.w(179), amount159 * amount165));
            canvas16.a(
               -amount163 - 4.0F * amount156,
               -amount163 - 4.0F * amount156,
               2.0F * amount163 + 8.0F * amount156,
               2.0F * amount163 + 8.0F * amount156,
               amount163 + 4.0F * amount156,
               7.0F * amount156,
               Canvas.a(ThemeColors.w(46), amount159 * amount165)
            );
            if (this.nf < 1.0F) {
               float amount166 = amount163 * (0.25F + 0.9F * this.nf);
               canvas16.a(-amount166, -amount166, 2.0F * amount166, 2.0F * amount166, amount166, 2.5F * amount156 / (amount164 / amount163), Canvas.a(-421923073, amount159 * (1.0F - this.nf)));
            }
         } finally {
            canvas16.a_method108().pose().popMatrix();
         }

         {
            CharacterModel a_recovered32 = this.a_recovered3;
            a_recovered32.de = this.qt;
            a_recovered32.ry = this.ua;
            a_recovered32.kd = this.jo;
            a_recovered32.gt = this.mx;
            a_recovered32.jz = this.su;
            a_recovered32.a_recovered1 = this.gz;
            a_recovered32.md = Math.max(this.ee, this.ad * 0.45F);
            a_recovered32.ih = this.kn;
            a_recovered32.dk = this.er;
            this.a_recovered1
               .a(
                  "character",
                  amount161 - amount160 * 0.21999998F,
                  amount162 - amount160 * 1.18F,
                  amount160 * 0.44000003F,
                  amount160 * 1.20F,
                  () -> this.minecraft.setScreen(new WardrobeScreen(this))
               );
            a_recovered32.a(canvas16.a_method108(), CharacterPreview.MENU_SKIN, true, amount161, amount162, amount160, amount159);
            String wardrobe = Translations.cl() ? "Нажми для косметики" : "Click for cosmetics";
            float labelWidth = canvas16.b(MenuTypography.m, wardrobe);
            canvas16.a(MenuTypography.m, wardrobe, amount161 - labelWidth / 2F,
               canvas16.a(MenuTypography.m, amount162 + 35F * amount156),
               Canvas.a(MenuDrawing.d(0xFF9BB8DF, 0xFFE9F4FF, this.a_recovered1.a_method146("character")), amount159));
         }
      }
   }



   private void g(Canvas canvas18, float amount178, float amount179, float amount180) {
      if (this.k_recovered1 != null && !(this.br > 3.2F)) {
         float amount181 = Math.min(1.0F, this.br / 0.18F) * Math.min(1.0F, (3.2F - this.br) / 0.3F);
         float amount182 = canvas18.b(MenuTypography.z, this.k_recovered1);
         float amount183 = 42.0F * amount178;
         float amount184 = amount182 + 62.0F * amount178;
         float amount185 = (amount179 - amount184) / 2.0F;
         float amount186 = amount180 - 96.0F * amount178 + (1.0F - Math.min(1.0F, this.br / 0.18F)) * 10.0F * amount178;
         canvas18.a(amount185, amount186, amount184, amount183, amount183 / 2.0F, GlassStyle.c, amount181);
         canvas18.a(this.f, amount185 + 18.0F * amount178, amount186 + amount183 / 2.0F - 8.0F * amount178, 16.0F * amount178, Canvas.a(this.nk, amount181));
         canvas18.a(MenuTypography.z, this.k_recovered1, amount185 + 44.0F * amount178, canvas18.a(MenuTypography.z, amount186 + amount183 / 2.0F), Canvas.a(-788999, amount181));
      }
   }

   public void a(String text19, Icon icon3, int value11) {
      this.k_recovered1 = text19;
      this.f = icon3;
      this.nk = value11;
      this.br = 0.0F;
   }





   private void bw_method151() {
      PanoramaLocation.Data a_recovered54 = this.a_recovered5;
      if (a_recovered54 == null) {
         CreateWorldScreen.openFresh(this.minecraft, () -> this.minecraft.setScreen(this));
      } else {
         if (a_recovered54.kind() == PanoramaLocation.Mode.WORLD) {
            this.l(() -> this.minecraft.createWorldOpenFlows().openWorld(a_recovered54.id(), () -> this.minecraft.setScreen(this)));
         } else {
            ServerData serverInfo3 = this.b_recovered2 != null ? this.b_recovered2 : new ServerData(a_recovered54.name(), a_recovered54.id(), Type.OTHER);
            this.d(serverInfo3);
         }
      }
   }

   private void d(ServerData serverInfo4) {
      if (!this.minecraft.allowsMultiplayer()) {
         this.a(Translations.y("qjangle.porog.multiplayer_off"), Icon.WARNING, -14249);
      } else {
         this.l(() -> ConnectScreen.startConnecting(this, this.minecraft, ServerAddress.parseString(serverInfo4.ip), serverInfo4, false, null));
      }
   }

   private void l(Runnable runnable4) {
      if (!(this.hw >= 0.0F)) {

         this.ex = false;
         this.hw = 0.0F;
         this.e = () -> {
            this.hw = -1.0F;
            runnable4.run();
         };
      }
   }

   private void ek() {
      if (!this.minecraft.allowsMultiplayer()) {
         this.a(Translations.y("qjangle.porog.multiplayer_off"), Icon.WARNING, -14249);
      } else {
         this.minecraft.setScreen(this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this));
      }
   }

   private void eh() {
      try {
         Class class2 = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
         this.minecraft.setScreen((Screen)class2.getConstructor(Screen.class).newInstance(this));
      } catch (ReflectiveOperationException | LinkageError exception) {
         this.a(Translations.y("qjangle.porog.mods"), Icon.WARNING, -14249);
      }
   }

   private void a(Translations.Mode mode3) {
      if (Translations.a() != mode3) {
         Translations.d(mode3);
         MainMenuFeature.b(mode3);
      }
   }

   private void a(PanoramaLocation.@Nullable Data data) {
      this.a_recovered5 = data;
      this.dv();
      if (data != null) {
         try {
            if (data.kind() == PanoramaLocation.Mode.WORLD) {
               Path path = this.minecraft.getLevelSource().getLevelPath(data.id()).resolve("icon.png");
               if (Files.isRegularFile(path)) {
                  try (InputStream inputStream = Files.newInputStream(path)) {
                     this.a(NativeImage.read(inputStream));
                  }
               }
            } else if (this.a_recovered4 != null) {
               this.b_recovered2 = this.a_recovered4.a(data.id(), data.name());
               byte[] favicon = this.b_recovered2.getIconBytes();
               if (favicon != null) {
                  this.a(NativeImage.read(favicon));
               }
            }
         } catch (Exception exception2) {
            this.dv();
         }
      }
   }

   private void a(NativeImage nativeImage) {
      this.b_recovered4 = Identifier.fromNamespaceAndPath("qjangle", "porog/continue");
      this.b_recovered5 = new DynamicTexture(() -> "Daamky continue", nativeImage);
      this.minecraft.getTextureManager().register(this.b_recovered4, this.b_recovered5);
   }

   private void dv() {
      if (this.b_recovered4 != null) {
         this.minecraft.getTextureManager().release(this.b_recovered4);
      }

      this.b_recovered4 = null;
      this.b_recovered5 = null;
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      this.cd();
      if (this.hw >= 0.0F) {
         return true;
      }

      if (click.button() != 0) {
         return true;
      }

      this.a_recovered1.f(click.x(), click.y());
      return true;
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent click) {
      if (!(this.hw >= 0.0F) && click.button() == 0) {
         ServerListModel.Region region = this.a_recovered1.a(click.x(), click.y());
         String text20 = region == null ? "" : region.id();
         if (this.ex && !text20.startsWith("more.") && !text20.equals("small.more")) {
            this.ex = false;
         }

         if (false && !false && !text20.startsWith("acc.") && !text20.equals("plate")) {

         }

         this.a_recovered1.b(click.x(), click.y());
         return true;
      } else {
         return true;
      }
   }

   @Override
   public void mouseMoved(double mouseX, double mouseY) {
      if (Math.abs(mouseX - this.a_recovered1.l) + Math.abs(mouseY - this.a_recovered1.c) > 0.5) {

      }

      this.a_recovered1.l = mouseX;
      this.a_recovered1.c = mouseY;
   }

   @Override
   public boolean keyPressed(KeyEvent input) {
      if (Welcome.active()) {
         Welcome.key(input.key());
         return true;
      }
      if (training != null) {
         if (!training.loading) {
            switch (input.key()) {
               case 256 -> training = null;
               case 257, 335 -> training.start(this);
               case 263 -> training.select((training.selected()+2)%3);
               case 262 -> training.select((training.selected()+1)%3);
            }
         }
         return true;
      }
      if (this.hy >= 0.0F && this.hy < 1.2F) {
         this.cd();
         return true;
      }

      if (false) {
         return true;
      }

      if (input.key() == 256) {
         if (this.ex) {
            this.ex = false;
         }

         return true;
      } else if ((input.key() == 257 || input.key() == 335) && !false) {
         this.bw_method151();
         return true;
      } else {
         return super.keyPressed(input);
      }
   }

   @Override
   public boolean charTyped(CharacterEvent input) {
      return false || super.charTyped(input);
   }

   private void cd() {
      if (this.hy >= 0.0F && this.hy < 10.0F) {
         this.hy = 10.0F;
      }

      this.gi = true;
      cc = true;
   }

   private float c(int value12) {
      if (this.hy < 0.0F) {
         return 0.0F;
      }

      if (this.hy >= 1.5F) {
         this.gi = true;
         cc = true;
      }

      return ab((this.hy - 0.3F - value12 * 0.040000003F) / 0.45F);
   }

   private float j(int value13) {
      return ab((this.ia * 0.35F - value13 * 0.015000001F) / 0.2F);
   }

   private static float ab(float amount187) {
      amount187 = Math.max(0.0F, Math.min(1.0F, amount187));
      return 1.0F - (1.0F - amount187) * (1.0F - amount187) * (1.0F - amount187);
   }

   private static boolean bw_method152() {
      for (FontFace fontFace : MenuTypography.c) {
         if (!FontManager.a_method111(fontFace)) {
            return false;
         }
      }

      return true;
   }

   public void ik() {

   }

   public void az() {

   }

   public void ef() {

   }

   public boolean cu() {
      return false;
   }
   private daamky.training.TrainingScreen training;
   private float trainingTime;

   private void drawTraining(Canvas c, float dt) {
      var t = training;
      var hit = this.a_recovered1;
      hit.ia();
      trainingTime = Math.min(1, trainingTime + dt * 5);
      float fade = ab(trainingTime);
      float s = c.d(1);
      float x = width / 2f - 215*s, y = height / 2f - 166*s + (1-fade)*14*s;
      int accent = ThemeColors.nh;
      c.a(0, 0, width, height, 0, Canvas.a(0xB0080C18, fade), Canvas.a(0xD0070B15, fade), 0, false);
      c.a(x,y,430*s,332*s,24*s,Canvas.a(0xFA192338,fade),Canvas.a(0xFD0D1321,fade),30,false);
      c.a(x,y,430*s,332*s,24*s,s,Canvas.a(0x42B2CFFF,fade));
      c.a(Icon.SWORD,x+24*s,y+22*s,23*s,Canvas.a(accent,fade));
      c.a(MenuTypography.bn,"Тренировка",x+58*s,c.a(MenuTypography.bn,y+33*s),Canvas.a(-788999,fade));
      String tag = "DAAMKY  /  1V1";
      c.a(MenuTypography.ek,tag,x+406*s-c.b(MenuTypography.ek,tag),c.a(MenuTypography.ek,y+33*s),Canvas.a(ThemeColors.ws,fade));
      c.a(MenuTypography.eb,"Сложность соперника",x+24*s,c.a(MenuTypography.eb,y+70*s),Canvas.a(0xFFADBBD3,fade));
      for (int i=0;i<3;i++) {
         int n=i;
         trainingButton(c,"tier"+i,t.label(i),x+(24+130*i)*s,y+86*s,122*s,40*s,fade,t.selected()==i,()->t.select(n));
      }
      MenuDrawing.a(c,hit,"regen",x+25*s,y+141*s,s,t.regeneration,"Регенерация II",180*s,fade,()->t.regeneration=!t.regeneration);
      MenuDrawing.a(c,hit,"power",x+221*s,y+141*s,s,t.strength,"Сила II",170*s,fade,()->t.strength=!t.strength);
      c.a(MenuTypography.eb,"Усиления бота действуют и после тотема",x+25*s,c.a(MenuTypography.eb,y+188*s),Canvas.a(0xFF96A8C4,fade));
      c.a(x+24*s,y+210*s,382*s,s,0,Canvas.a(0x26FFFFFF,fade),Canvas.a(0x26FFFFFF,fade),0,false);
      String info=t.status.isEmpty() ? "Незерит IV   /   Острота V   /   33 тотема" : t.status;
      c.a(MenuTypography.z,info,x+25*s,c.a(MenuTypography.z,y+235*s),Canvas.a(t.status.isEmpty()||t.loading ? 0xFFD9E5FA : 0xFFFF9999,fade));
      trainingButton(c,"back","Назад",x+24*s,y+264*s,122*s,44*s,fade,false,()->training=null);
      trainingButton(c,"confirm","Подтвердить",x+154*s,y+264*s,252*s,44*s,fade,t.available(),()->t.start(this));
      if (t.loading) hit.ia();
   }

   private void trainingButton(Canvas c,String id,String text,float x,float y,float w,float h,float alpha,boolean selected,Runnable action) {
      float s=c.d(1);
      MenuDrawing.a(c,a_recovered1,"training."+id,x,y,w,h,13*s,alpha,action);
      if (selected) {
         c.a(x,y,w,h,13*s,Canvas.a(MenuDrawing.f(ThemeColors.nh,108),alpha),Canvas.a(MenuDrawing.f(ThemeColors.nh,52),alpha),0,false);
         c.a(x,y,w,h,13*s,s,Canvas.a(ThemeColors.nh,alpha));
      }
      c.a(MenuTypography.ea,text,x+(w-c.b(MenuTypography.ea,text))/2,c.a(MenuTypography.ea,y+h/2),Canvas.a(-788999,alpha));
   }

}
