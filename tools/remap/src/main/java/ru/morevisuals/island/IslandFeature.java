package ru.morevisuals.island;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.time.LocalTime;
import java.util.Locale;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.util.Window;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.KeyNames;
import ru.morevisuals.core.Feature;
import ru.morevisuals.render.ModRenderPipelines;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.blur.BlurPyramid;
import ru.morevisuals.icons.Icon;
import ru.morevisuals.hud.widgets.WatermarkFeature;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.Setting;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.animation.SpringPreset;
import ru.morevisuals.animation.SpringAnimation;
import ru.morevisuals.animation.ExponentialAnimation;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.ui.layout.UiFeedback;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.hud.HudRenderer;
import ru.morevisuals.hud.VanillaHudLayout;
import ru.morevisuals.cosmetics.wardrobe.WardrobeScreen;
import ru.morevisuals.system.StreamerFeature;
import ru.morevisuals.ui.settings.SettingsScreen;

public final class IslandFeature extends Feature implements HudRenderer {
   public static final String y = "hud.island";
   private static final FontStyle ej = FontStyle.a(FontFace.GOLOS_500, 13.5F);
   private static final FontStyle at = FontStyle.a(FontFace.GOLOS_400, 12.5F);
   private static final FontStyle q_recovered1 = FontStyle.a(FontFace.GOLOS_700, 11.0F);
   private static final FontStyle an_recovered1 = FontStyle.a(FontFace.GOLOS_500, 13.0F);
   private static final FontStyle dh = new FontStyle(FontFace.MONO_500, 13.0F, -0.020000001F, true);
   private static final float ml = 10.0F;
   private static final float gi = 28.0F;
   private static final float cu = 14.0F;
   private static final float kb = 28.0F;
   private static final float mt = 36.0F;
   private static final float nr = 56.0F;
   private static final float ou = 12.0F;
   private static final float ij = 380.0F;
   private static final float ek = 96.0F;
   private static final FontStyle v = FontStyle.a(FontFace.GOLOS_700, 14.5F);
   private static final FontStyle bg = FontStyle.a(FontFace.GOLOS_400, 12.5F);
   private static final FontStyle du = new FontStyle(FontFace.MONO_500, 11.5F, -0.020000001F, true);
   private static boolean dd;
   private SettingTypes.EnumSetting n_recovered1;
   private SettingTypes.EnumSetting u_recovered1;
   private SettingTypes.EnumSetting ae;
   private SettingTypes.BooleanSetting aa;
   private SettingTypes.BooleanSetting x;
   private SettingTypes.BooleanSetting q_recovered2;
   private SettingTypes.BooleanSetting ci;
   private SettingTypes.BooleanSetting d;
   private SettingTypes.FloatSetting aj;
   private final ExponentialAnimation c = new ExponentialAnimation(120, 0.1F);
   private final SpringAnimation bn = SpringAnimation.b(28.0F, SpringPreset.BOUNCY);
   private final SpringAnimation f = SpringAnimation.b(14.0F, SpringPreset.BOUNCY);
   private final SpringAnimation ab = SpringAnimation.b(0.0F, SpringPreset.SOFT);
   private final SpringAnimation e = SpringAnimation.b(0.0F, SpringPreset.BOUNCY);
   private float ll = 0.3F;
   private float pt;
   private float ed = 99.0F;
   private float pj;
   private float ji;
   private float gy = 1.0F;
   private float dp = Float.NaN;
   private float mh;
   private long fc;
   private boolean bm;
   private @Nullable IslandNotification a_recovered1;
   private MediaSession.@Nullable Data b;
   private String da = "";
   private long bj;
   private final float[] s;
   public int hp;
   private static String ck = "";
   private long l;
   public int bc;
   private final float[] bk;
   private static long n_recovered2;
   private int ip;
   private String an_recovered2;
   public static int iz;
   private float qk;
   private static float @Nullable [] ao;
   private static float @Nullable [] ag;
   private boolean fj;
   private VanillaHudLayout.Entry a_recovered2;
   private static float @Nullable [] bp;
   private long ch;
   private float fv;
   private static long dv;
   private static float @Nullable [] u_recovered2;
   private int iq;
   private static int xl;
   private long dg;
   private final SpringAnimation af = SpringAnimation.b(0.0F, SpringPreset.SOFT);

   public static void a(long time2, String text2) {
      dv = Math.max(1000L, time2);
      n_recovered2 = System.currentTimeMillis() + dv;
      ck = text2;
   }

   public static void es() {
      n_recovered2 = 0L;
   }

   public static boolean ek() {
      return n_recovered2 > 0L;
   }

   static long f_method212() {
      return n_recovered2 - System.currentTimeMillis();
   }

   static String g(long time3) {
      long time4 = (time3 + 999L) / 1000L;
      return time4 >= 3600L
         ? String.format(Locale.ROOT, "%d:%02d:%02d", time4 / 3600L, time4 / 60L % 60L, time4 % 60L)
         : String.format(Locale.ROOT, "%d:%02d", time4 / 60L, time4 % 60L);
   }

   private void ir() {
      if (n_recovered2 > 0L && System.currentTimeMillis() >= n_recovered2) {
         n_recovered2 = 0L;
         iz++;
         String text3 = ck.isEmpty() ? Translations.y("morevisuals.island.timer_default") : "«" + ck + "» — " + Translations.y("morevisuals.island.timer_time");
         NotificationQueue.a_method204(
            IslandNotification.a("mercury.timer", 85, 6.0F, IslandNotification.Preset.REGULAR, null, Translations.y("morevisuals.island.timer_done"), text3, IslandNotification.Mode.INFO)
         );
         UiFeedback.a(UiFeedback.State.SUCCESS);
      }
   }

   public IslandFeature() {
      super(FeatureDescriptor.b("hud.island").a(FeatureCategory.HUD).a("drop").a(0, 1).c("island", "остров", "ртуть", "dynamic island", "уведомления").a(true).a());
      this.ip = -8395777;
      this.s = new float[4];
      this.bk = new float[4];
      this.an_recovered2 = "";
      this.l = System.nanoTime();
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.n_recovered1 = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".top", IslandFeature.Mode3.class, IslandFeature.Mode3.ISLAND));
      this.u_recovered1 = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".rest", IslandFeature.Mode.class, IslandFeature.Mode.WATERMARK));
      this.ae = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".material", IslandFeature.Mode2.class, IslandFeature.Mode2.MERCURY));
      this.aa = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".toggles", true));
      this.x = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".mentions", true));
      this.q_recovered2 = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".player", true));
      this.ci = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".vinyl", true));
      this.ci.a(this.q_recovered2::a);
      this.d = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".dnd", false));
      this.aj = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".size", 0.8F, 1.4F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %"));
      this.a_recovered2 = VanillaHudLayout.a(
         configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 300.0F, 28.0F, (amount, amount2, amount3) -> new float[]{(amount - 300.0F * amount3) / 2.0F, 10.0F * amount3}
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.bm = false;
      this.fc = 0L;
      this.dp = Float.NaN;
      this.a_recovered1 = null;
      NotificationQueue.hq();
      NotificationQueue.i = result2 -> this.a(1.2F);
      if (!dd) {
         dd = true;
         KeyNames.a_recovered2 = (text4, result3) -> {
            if (ClientRuntime.a_method249().b("hud.island") instanceof IslandFeature islandFeature && ClientRuntime.a_method249().c("hud.island") && (Boolean)islandFeature.aa.a()) {
               String text5 = Translations.y("morevisuals.feature." + text4);
               NotificationQueue.a_method204(
                  IslandNotification.a(
                     "mercury.toggle",
                     40,
                     1.6F,
                     IslandNotification.Preset.COMPACT,
                     "toggle",
                     text5,
                     Translations.y(result3 ? "morevisuals.island.on" : "morevisuals.island.off"),
                     result3 ? IslandNotification.Mode.SWITCH_ON : IslandNotification.Mode.SWITCH_OFF
                  )
               );
            }
         };
      }
   }

   @Override
   protected void ah() {
      NotificationQueue.hq();
      MediaSession.hl();
      AlbumCover.ft();
      MvHooks.bossOffset = 0;
   }

   public static void t(String text6) {
      if (ClientRuntime.a_method249().b("hud.island") instanceof IslandFeature islandFeature2 && ClientRuntime.a_method249().c("hud.island") && (Boolean)islandFeature2.x.a()) {
         NotificationQueue.a_method204(
            IslandNotification.a("mercury.mention", 65, 4.0F, IslandNotification.Preset.REGULAR, null, Translations.y("morevisuals.island.mention"), text6.strip(), IslandNotification.Mode.MENTION)
         );
      }
   }

   private void a(float amount4) {
      this.ll = Math.max(this.ll, amount4);
   }

   private static @Nullable IslandFeature a_method214() {
      return ClientRuntime.a_method249().b("hud.island") instanceof IslandFeature islandFeature3 ? islandFeature3 : null;
   }

   static boolean dr() {
      IslandFeature islandFeature4 = a_method214();
      return islandFeature4 != null ? (Boolean)islandFeature4.d.a() : NotificationQueue.dv;
   }

   static void g(boolean enabled) {
      IslandFeature islandFeature5 = a_method214();
      if (islandFeature5 != null) {
         islandFeature5.d.a_method80(enabled);
      }

      e(enabled);
   }

   private static void e(boolean enabled2) {
      if (NotificationQueue.dv != enabled2) {
         NotificationQueue.dv = enabled2;
         if (!enabled2 && NotificationQueue.ba > 0) {
            int value = NotificationQueue.ba;
            NotificationQueue.ba = 0;
            NotificationQueue.a_method204(
               IslandNotification.a(
                  "mercury.dnd",
                  60,
                  3.5F,
                  IslandNotification.Preset.REGULAR,
                  null,
                  Translations.y("morevisuals.island.dnd_off"),
                  Translations.a("morevisuals.island.dnd_missed", value),
                  IslandNotification.Mode.INFO
               )
            );
         }

         if (enabled2) {
            NotificationQueue.ba = 0;
         }
      }
   }

   static float @Nullable [] d() {
      IslandFeature islandFeature6 = a_method214();
      return islandFeature6 != null && ClientRuntime.a_method249().c("hud.island") && !(islandFeature6.s[2] <= 0.0F) && !MinecraftClient.getInstance().options.hudHidden
         ? (float[])islandFeature6.s.clone()
         : null;
   }

   static float @Nullable [] j() {
      IslandFeature islandFeature7 = a_method214();
      float[] values = d();
      if (islandFeature7 != null && values != null) {
         float amount5 = (Float)islandFeature7.aj.a();
         float amount6 = Canvas.j();
         float scaledHeight = MinecraftClient.getInstance().getWindow().getScaledHeight();
         return new float[]{values[0] + values[2] / 2.0F, values[1], values[1] + 56.0F * amount5 * amount6, values[1] + values[3] / 2.0F > scaledHeight * 0.55F ? 1.0F : 0.0F};
      } else {
         return null;
      }
   }

   static MediaSession.@Nullable Data b() {
      IslandFeature islandFeature8 = a_method214();
      if (islandFeature8 != null && ClientRuntime.a_method249().c("hud.island") && (Boolean)islandFeature8.q_recovered2.a() && !StreamerFeature.ba()) {
         MediaSession.Data data = MediaSession.a();
         return data != null && !data.title().isEmpty() ? data : null;
      } else {
         return null;
      }
   }

   static int bb() {
      IslandFeature islandFeature9 = a_method214();
      if (islandFeature9 != null && ClientRuntime.a_method249().c("hud.island") && (Boolean)islandFeature9.q_recovered2.a() && MediaSession.af()) {
         return StreamerFeature.ba() ? 2 : 0;
      } else {
         return 1;
      }
   }

   static void a(Canvas canvas2, TextureSetup textureSetup, float amount7, float amount8, float amount9, float amount10, boolean enabled3) {
      IslandFeature islandFeature10 = a_method214();
      if (islandFeature10 != null) {
         islandFeature10.b(canvas2, textureSetup, amount7, amount8, amount9, amount10, enabled3);
      } else {
         canvas2.a(textureSetup, amount7 - amount9, amount8 - amount9, 2.0F * amount9, 2.0F * amount9, amount9 * 0.3F, Canvas.a(-1, amount10));
      }
   }

   @Override
   public void a(Canvas canvas3, RenderTickCounter tickCounter) {
      MinecraftClient instance = MinecraftClient.getInstance();
      this.ir();
      e((Boolean)this.d.a());
      if (!(instance.currentScreen instanceof SettingsScreen) && !(instance.currentScreen instanceof WardrobeScreen)) {
         long timestamp = System.nanoTime();
         float amount11 = this.fc == 0L ? 0.0F : (float)(timestamp - this.fc) / 1.0E9F;
         this.fc = timestamp;
         this.af.s(Math.min(0.05F, amount11));
         if ((Boolean)this.q_recovered2.a() && MediaSession.af()) {
            MediaSession.hc();
         } else {
            MediaSession.hl();
         }

         MediaSession.Data data2 = this.q_recovered2.a() && !StreamerFeature.ba() ? MediaSession.a() : null;
         if (data2 != null && data2.title().isEmpty()) {
            data2 = null;
         }

         boolean enabled4 = instance.currentScreen instanceof ChatScreen;
         if (data2 != null && !data2.playing()) {
            if (this.bj == 0L) {
               this.bj = timestamp;
            }

            if (timestamp - this.bj > 30000000000L && !enabled4) {
               data2 = null;
            }
         } else {
            this.bj = 0L;
         }

         if (data2 != null && !data2.bj().equals(this.da)) {
            this.da = data2.bj();
            this.ch = timestamp + 4000000000L;
         }

         this.b = data2;
         this.fj = data2 != null && (timestamp < this.ch || enabled4 && this.a(instance)) && QuickPanelFeature.gj <= 0.001F;
         int[] values2 = data2 == null ? null : AlbumCover.a_method199(data2.bj());
         this.af.c(values2 != null ? 1.0F : 0.0F);
         if (values2 != null) {
            this.ip = values2[0];
         }

         IslandNotification islandNotification = NotificationQueue.a();
         if (islandNotification != this.a_recovered1) {
            if (islandNotification != null) {
               this.dp = -26.0F;
               this.mh = 0.0F;
               this.bc++;
               UiFeedback.a(UiFeedback.State.DROP);
            }

            this.ab.a_method1(0.0F);
            if (islandNotification != null) {
               this.e.a_method1(islandNotification.a_recovered1 == IslandNotification.Mode.SWITCH_ON ? 0.0F : 1.0F);
            }

            this.a_recovered1 = islandNotification;
         }

         this.v(instance);
         float amount12 = (Float)this.aj.a();
         float amount13 = canvas3.d(1.0F);
         boolean enabled5 = !Float.isNaN(this.dp);
         float[] values3 = enabled5 ? new float[]{this.bn.bo, this.f.bo} : this.a(canvas3, islandNotification, amount13);
         if (!this.bm) {
            this.bm = true;
            this.bn.a_method1(values3[0]);
            this.f.a_method1(values3[1]);
         }

         this.bn.c(values3[0]);
         this.f.c(values3[1]);

         for (int index = this.c.j(amount11); index > 0; index--) {
            float amount14 = this.c.bo();
            this.bn.s(amount14);
            this.f.s(amount14);
            boolean enabled6 = Math.abs(this.bn.eg - this.bn.bo) < 6.0F && Math.abs(this.f.eg - this.f.bo) < 3.0F;
            this.ab.c(Float.isNaN(this.dp) && enabled6 ? 1.0F : 0.0F);
            this.ab.s(amount14);
            if (islandNotification != null && (islandNotification.a_recovered1 == IslandNotification.Mode.SWITCH_ON || islandNotification.a_recovered1 == IslandNotification.Mode.SWITCH_OFF) && this.ab.eg > 0.3F) {
               this.e.c(islandNotification.a_recovered1 == IslandNotification.Mode.SWITCH_ON ? 1.0F : 0.0F);
            }

            this.e.s(amount14);
            this.ll = this.ll + (0.3F - this.ll) * (1.0F - (float)Math.exp(-amount14 * 2.6F));
            this.pt += amount14 * 7.0F;
            this.ed += amount14;
            if (!Float.isNaN(this.dp)) {
               this.mh += 900.0F * amount14;
               this.dp = this.dp + this.mh * amount14;
               if (this.dp >= this.f.eg / 2.0F) {
                  this.dp = Float.NaN;
                  this.a(1.6F);
               }
            }
         }

         float amount15 = Math.min(0.15999998F, Math.abs(this.bn.jt) / 900.0F);
         float amount16 = this.bn.eg * amount12 * amount13;
         float amount17 = this.f.eg * (1.0F - amount15) * amount12 * amount13;
         float amount18 = canvas3.r() / 2.0F + this.a_recovered2.aj() * amount13;
         float amount19 = (10.0F + this.f.eg / 2.0F) * amount12 * amount13 + this.a_recovered2.bl() * amount13;
         amount18 = Math.max(amount16 / 2.0F + 2.0F, Math.min(canvas3.r() - amount16 / 2.0F - 2.0F, amount18));
         amount19 = Math.max(amount17 / 2.0F + 2.0F, Math.min(canvas3.e() - amount17 / 2.0F - 2.0F, amount19));
         VanillaHudLayout.a(this.featureId(), amount18 - amount16 / 2.0F, amount19 - amount17 / 2.0F, amount16, amount17);
         this.s[0] = amount18 - amount16 / 2.0F;
         this.s[1] = amount19 - amount17 / 2.0F;
         this.s[2] = amount16;
         this.s[3] = amount17;
         boolean enabled7 = amount19 - amount17 / 2.0F < 36.0F && Math.abs(amount18 - canvas3.r() / 2.0F) < 91.0F + amount16 / 2.0F;
         MvHooks.bossOffset = enabled7 ? Math.round(amount19 + amount17 / 2.0F + 4.0F * amount13) : 0;
         this.fv = amount19 - amount17 / 2.0F;
         this.b(canvas3, amount18, amount19, amount16, amount17, amount12, amount13);
         this.hp++;
         float amount20 = Math.max(0.0F, Math.min(1.0F, this.ab.eg));
         ao = null;
         u_recovered2 = null;
         bp = null;
         ag = null;
         if (amount20 > 0.02F) {
            this.a(canvas3, islandNotification, amount18, amount19, amount16, amount17, amount20, amount12, amount13);
         }

         if (StreamerFeature.ab()) {
            float amount21 = 0.6499999F + 0.35F * (float)Math.sin(System.nanoTime() / 1.0E9 * 3.1415926535897936 * 1.6000000000000003);
            float amount22 = amount18 + amount16 / 2.0F + 7.0F * amount12 * amount13;
            float amount23 = amount19 - amount17 / 2.0F + 4.0F * amount12 * amount13;
            float amount24 = 3.6F * amount12 * amount13;
            canvas3.b(amount22 - amount24 * 2.0F, amount23 - amount24 * 2.0F, amount24 * 4.0F, amount24 * 4.0F, amount24 * 2.0F, Canvas.a(-1711321762, amount21), 8.0F);
            canvas3.a(amount22, amount23, amount24, -38022, -1951154, 0);
         }

         if ((Boolean)this.d.a()) {
            float amount25 = 12.0F * amount12 * amount13;
            float amount26 = amount18 - amount16 / 2.0F - 8.0F * amount12 * amount13;
            float amount27 = amount19 - amount17 / 2.0F + 4.0F * amount12 * amount13;
            canvas3.b(amount26 - amount25 * 0.55F, amount27 - amount25 * 0.55F, amount25 * 1.1F, amount25 * 1.1F, amount25 * 0.55F, ThemeColors.w(89), 7.0F);
            canvas3.a(Icon.MOON, amount26 - amount25 / 2.0F, amount27 - amount25 / 2.0F, amount25, ThemeColors.ws);
         }
      } else {
         MvHooks.bossOffset = 0;
      }
   }

   private boolean a(MinecraftClient client2) {
      Window window = client2.getWindow();
      double amount28 = client2.mouse.getX() * window.getScaledWidth() / Math.max(1, window.getWidth());
      double amount29 = client2.mouse.getY() * window.getScaledHeight() / Math.max(1, window.getHeight());
      return this.s[2] > 0.0F
         && amount28 >= this.s[0] - 6.0F
         && amount28 <= this.s[0] + this.s[2] + 6.0F
         && amount29 >= this.s[1] - 6.0F
         && amount29 <= this.s[1] + this.s[3] + 6.0F;
   }

   public static boolean h(double amount30, double amount31) {
      if (a(bp, amount30, amount31)) {
         return MediaSession.x("P");
      } else if (a(u_recovered2, amount30, amount31)) {
         return MediaSession.x("N");
      } else if (a(ag, amount30, amount31)) {
         return MediaSession.x("B");
      } else {
         float[] values4 = ao;
         if (values4 != null && xl > 0 && amount30 >= values4[0] && amount30 <= values4[0] + values4[2] && amount31 >= values4[1] - 6.0F && amount31 <= values4[1] + values4[3] + 6.0F) {
            double amount32 = Math.max(0.0, Math.min(1.0, (amount30 - values4[0]) / values4[2]));
            return MediaSession.x("S " + Math.round(amount32 * xl));
         } else {
            return false;
         }
      }
   }

   private static boolean a(float @Nullable [] values5, double amount33, double amount34) {
      return values5 != null && amount33 >= values5[0] && amount33 <= values5[0] + values5[2] && amount34 >= values5[1] && amount34 <= values5[1] + values5[3];
   }

   private float[] a(Canvas canvas4, @Nullable IslandNotification islandNotification2, float amount35) {
      if (islandNotification2 == null && n_recovered2 > 0L) {
         float amount36 = (ck.isEmpty() ? 0.0F : canvas4.b(an_recovered1, ck) + 8.0F * amount35) + canvas4.b(dh, g(n_recovered2 - System.currentTimeMillis()));
         return new float[]{Math.max(120.0F, Math.min(300.0F, 38.0F + amount36 / amount35 + 12.0F + 2.0F)), 28.0F};
      }

      if (islandNotification2 == null && this.b != null && this.fj) {
         return new float[]{380.0F, 96.0F};
      }

      if (islandNotification2 == null && this.b != null) {
         float amount37 = canvas4.b(an_recovered1, a(this.b)) / amount35;
         return new float[]{Math.max(170.0F, Math.min(270.0F, 39.0F + amount37 + 10.0F + 18.0F + 12.0F)), 28.0F};
      }

      if (islandNotification2 == null) {
         return switch ((IslandFeature.Mode)this.u_recovered1.a()) {
            case WATERMARK -> new float[]{24.0F + WatermarkFeature.a(canvas4, this.a_method215()) / amount35, 28.0F};
            case CLOCK -> new float[]{30.0F + canvas4.b(dh, g()) / amount35, 28.0F};
            case DROP -> new float[]{28.0F, 14.0F};
         };
      } else if (islandNotification2.a_recovered2 == IslandNotification.Preset.COMPACT) {
         float amount38 = (canvas4.b(ej, a(islandNotification2)) + canvas4.b(at, "  " + islandNotification2.ch)) / amount35;
         return new float[]{Math.max(220.0F, Math.min(360.0F, 52.0F + amount38 + 12.0F + 4.0F)), 36.0F};
      } else {
         return new float[]{320.0F, 56.0F};
      }
   }

   private WatermarkFeature.Data a_method215() {
      Setting setting = ClientRuntime.a_method244().b("hud.watermark.nick");
      return WatermarkFeature.a(MinecraftClient.getInstance(), setting == null || Boolean.TRUE.equals(setting.a()));
   }

   private static String g() {
      LocalTime localTime = LocalTime.now();
      return String.format(Locale.ROOT, "%d:%02d", localTime.getHour(), localTime.getMinute());
   }

   private static String a(IslandNotification islandNotification3) {
      return islandNotification3.nx > 1 && islandNotification3.et.equals("mercury.toggle") ? Translations.a("morevisuals.island.toggled_many", islandNotification3.nx) : islandNotification3.c;
   }

   private void v(MinecraftClient client3) {
      ClientPlayerEntity player2 = client3.player;
      int value2 = player2 == null ? 0 : player2.hurtTime;
      if (player2 != null && value2 > this.iq) {
         float amount39 = (float)Math.toRadians(player2.getDamageTiltYaw());
         this.ji = (float)Math.sin(amount39);
         this.gy = 0.6F;
         float amount40 = (float)Math.sqrt(this.ji * this.ji + this.gy * this.gy);
         this.ji /= amount40;
         this.gy /= amount40;
         this.ed = 0.0F;
         this.pj = 2.2F;
         this.a(1.4F);
      }

      this.iq = value2;
   }

   private void b(Canvas canvas5, float amount41, float amount42, float amount43, float amount44, float amount45, float amount46) {
      MinecraftClient instance2 = MinecraftClient.getInstance();
      TextureSetup textureSetup2 = BlurPyramid.a_recovered3.c();
      if (textureSetup2 != null && textureSetup2.texure0() != null && textureSetup2.texure1() != null) {
         Framebuffer framebuffer = instance2.getFramebuffer();
         float scaleFactor = instance2.getWindow().getScaleFactor();
         float amount47 = amount45 * amount46 * scaleFactor;
         float amount48 = amount41 * scaleFactor;
         float amount49 = amount42 * scaleFactor;
         float amount50 = amount43 / 2.0F * scaleFactor;
         float amount51 = amount44 / 2.0F * scaleFactor;
         boolean enabled8 = !Float.isNaN(this.dp);
         float amount52 = 5.0F * amount47;
         float amount53 = enabled8 ? this.fv * scaleFactor + this.dp * amount47 : 0.0F;
         float amount54 = 11.0F * amount47;
         int value3 = ThemeColors.a(ThemeColors.nh, this.ip, Math.max(0.0F, Math.min(1.0F, this.af.eg)) * (this.b != null ? 1.0F : 0.0F));
         float amount55 = enabled8 ? amount48 : 0.0F;
         float amount56 = amount53;
         float amount57 = enabled8 ? amount52 : 0.0F;
         float amount58 = enabled8 ? amount52 : 0.0F;
         float amount59 = amount52;
         float amount60 = 0.0F;
         float amount61 = 0.0F;
         float amount62 = 0.0F;
         float amount63 = 0.0F;
         float amount64 = 0.0F;
         float amount65 = QuickPanelFeature.gj;
         float amount66 = 0.0F;
         float amount67 = 0.0F;
         float amount68 = 0.0F;
         float amount69 = 0.0F;
         if (amount65 > 0.001F) {
            float[] values6 = QuickPanelFeature.aw;
            float amount70 = values6[0] * scaleFactor;
            float amount71 = values6[1] * scaleFactor;
            float amount72 = values6[2] * scaleFactor;
            float amount73 = values6[3] * scaleFactor;
            boolean enabled9 = QuickPanelFeature.gg;
            float amount74 = o(Math.min(1.0F, amount65 / 0.4F));
            float amount75 = Math.max(0.0F, Math.min(1.0F, (amount65 - 0.3F) / 0.5F));
            float amount76 = o((float)Math.pow(amount75, 1.5));
            float amount77 = Math.max(4.0F * amount47, Math.min(amount50 * 0.3F, 7.0F * amount47));
            amount54 = (11.0F + 9.0F * amount74) * amount47;
            float amount78 = Math.max(amount70 + 30.0F * amount47, Math.min(amount70 + amount72 - 30.0F * amount47, amount48));
            float amount79 = enabled9 ? amount49 - amount51 * 0.2F : amount49 + amount51 * 0.2F;
            float amount80 = enabled9 ? amount71 + amount73 - 16.0F * amount47 : amount71 + 16.0F * amount47;
            float amount81 = amount79 + (amount80 - amount79) * amount74;
            amount55 = amount78;
            amount56 = (amount79 + amount81) / 2.0F;
            amount57 = amount77 * (0.7F + 0.3F * amount74);
            amount58 = Math.abs(amount81 - amount79) / 2.0F + amount77 * 0.5F;
            amount59 = amount77;
            if (amount74 > 0.7F) {
               float amount82 = 1.5F * amount47 * amount76;
               float amount83 = Math.min(1.0F, (amount74 - 0.7F) / 0.3F);
               amount60 = d(amount78, amount70 + amount72 / 2.0F, amount76);
               amount61 = d(amount80, amount71 + amount73 / 2.0F, amount76);
               amount62 = d(amount77 * (1.2F + amount83), amount72 / 2.0F - amount82, amount76);
               amount63 = d(amount77 * (1.1F + 0.9F * amount83), amount73 / 2.0F - amount82, amount76);
               amount64 = d(Math.min(amount62, amount63), 22.0F * amount47, amount76 * amount76);
            }

            amount66 = Math.min(amount55 - amount57, amount62 > 0.0F ? amount60 - amount62 : amount55 - amount57);
            amount68 = Math.max(amount55 + amount57, amount62 > 0.0F ? amount60 + amount62 : amount55 + amount57);
            amount67 = Math.min(amount56 - amount58, amount63 > 0.0F ? amount61 - amount63 : amount56 - amount58);
            amount69 = Math.max(amount56 + amount58, amount63 > 0.0F ? amount61 + amount63 : amount56 + amount58);
         }

         Matrix4f matrix4f = new Matrix4f(amount48, amount49, amount50, amount51, amount55, amount56, amount57, amount58, amount60, amount61, amount62, amount63, amount51, amount59, amount64, amount54);
         Matrix4f matrix4f2 = new Matrix4f(
            0.92F,
            7.0F * amount47,
            this.ll * amount47,
            this.pt,
            this.ji,
            this.gy,
            this.pj * amount47,
            this.ed,
            (value3 >> 16 & 0xFF) / 255.0F,
            (value3 >> 8 & 0xFF) / 255.0F,
            (value3 & 0xFF) / 255.0F,
            this.ae.a() == IslandFeature.Mode2.INK ? 1.0F : 0.35F,
            this.ae.a() == IslandFeature.Mode2.INK ? 1.0F : 0.0F,
            1.0F,
            amount47,
            0.0F
         );
         float amount84 = 20.0F * amount47;
         float amount85 = Math.min(amount49 - amount51, enabled8 ? amount53 - amount52 : amount49 - amount51) - amount84;
         Vector4f vector4f = new Vector4f(amount48 - amount50 - amount84, Math.max(0.0F, amount85), amount48 + amount50 + amount84, amount49 + amount51 + amount84);
         if (amount65 > 0.001F) {
            vector4f.x = Math.max(0.0F, Math.min(vector4f.x, amount66 - amount84));
            vector4f.y = Math.max(0.0F, Math.min(vector4f.y, amount67 - amount84));
            vector4f.z = Math.max(vector4f.z, amount68 + amount84);
            vector4f.w = Math.max(vector4f.w, amount69 + amount84);
         }

         GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
            .write(matrix4f, vector4f, new Vector3f(framebuffer.textureWidth, framebuffer.textureHeight, (float)(System.nanoTime() % 3600000000000L / 1.0E9)), matrix4f2);
         CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

         try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "MoreVisuals mercury", framebuffer.getColorAttachmentView(), OptionalInt.empty())) {
            renderPass.setPipeline(ModRenderPipelines.e);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.bindTexture("Sampler0", textureSetup2.texure0(), textureSetup2.sampler0());
            renderPass.bindTexture("Sampler1", textureSetup2.texure1(), textureSetup2.sampler1());
            renderPass.draw(0, 6);
         }
      } else {
         canvas5.a(amount41 - amount43 / 2.0F, amount42 - amount44 / 2.0F, amount43, amount44, amount44 / 2.0F, -267053024, -267777008, 60, true);
      }
   }

   public @Nullable String aj() {
      return this.b == null ? null : this.b.title();
   }

   private void b(Canvas canvas6, MediaSession.Data data3, float amount86, float amount87, float amount88, float amount89, float amount90) {
      float amount91 = amount86 - amount88 / 2.0F + 12.0F * amount90;
      float amount92 = amount86 + amount88 / 2.0F - 12.0F * amount90;
      float amount93 = 9.0F * amount90;
      float amount94 = amount91 + amount93;
      double amount95 = System.nanoTime() / 1.0E9;
      TextureSetup textureSetup3 = AlbumCover.a_method198(data3.bj());
      if (textureSetup3 != null) {
         this.b(canvas6, textureSetup3, amount94, amount87, amount93, amount89, data3.playing());
      } else {
         canvas6.a(amount94, amount87, amount93, Canvas.a(ThemeColors.ws, amount89), Canvas.a(ThemeColors.jh, amount89), 70);
         canvas6.a(amount94, amount87, amount93 * 0.62F, Canvas.a(1073741824, amount89), Canvas.a(1073741824, amount89), 0);
         canvas6.a(amount94, amount87, amount93 * 0.3F, Canvas.a(-788999, amount89), Canvas.a(-2497812, amount89), 0);
         float amount96 = (float)(amount95 * 3.1415926535897936 * 2.0 / 6.0);
         canvas6.a(
            amount94 + (float)Math.cos(amount96) * amount93 * 0.7F,
            amount87 + (float)Math.sin(amount96) * amount93 * 0.7F,
            amount93 * 0.15999998F,
            Canvas.a(-855638017, amount89),
            Canvas.a(16777215, amount89),
            0
         );
      }

      int[] values7 = AlbumCover.a_method199(data3.bj());
      float amount97 = 10.400001F * amount90 + 6.0F * amount90;
      float amount98 = amount92 - amount97;

      for (int index2 = 0; index2 < this.bk.length; index2++) {
         float amount99 = 0.25F
            + 0.75F
               * (float)Math.abs(
                  Math.sin(amount95 * (2.0999999999999996 + index2 * 0.7299999999999999) + index2 * 1.8999999999999997)
                     * Math.sin(amount95 * (0.8999999999999999 + index2 * 0.30999999999999994))
               );
         this.bk[index2] = this.bk[index2] + (amount99 - this.bk[index2]) * 0.25F;
         float amount100 = (3.0F + 10.0F * this.bk[index2]) * amount90;
         float amount101 = amount98 + index2 * 4.6F * amount90;
         int value4 = values7 != null ? values7[index2 % 3] : ThemeColors.ws;
         int value5 = values7 != null ? ThemeColors.a(values7[index2 % 3], -16777216, 0.25F) : ThemeColors.nh;
         if (!data3.playing()) {
            this.bk[index2] = this.bk[index2] + (0.15F - this.bk[index2]) * 0.3F;
         }

         canvas6.a(amount101, amount87 - amount100 / 2.0F, 2.6F * amount90, amount100, 1.3F * amount90, Canvas.a(value4, amount89), Canvas.a(value5, amount89), 0, false);
      }

      String text7 = a(data3);
      if (!text7.equals(this.an_recovered2)) {
         this.an_recovered2 = text7;
         this.dg = System.nanoTime();
      }

      float amount102 = amount94 + amount93 + 9.0F * amount90;
      float amount103 = amount98 - 10.0F * amount90 - amount102;
      float amount104 = canvas6.b(an_recovered1, text7);
      float amount105 = canvas6.a(an_recovered1, amount87);
      if (amount104 <= amount103) {
         canvas6.a(an_recovered1, text7, amount102, amount105, Canvas.a(-788999, amount89));
      } else {
         float amount106 = amount104 - amount103;
         float amount107 = 28.0F * amount90;
         float amount108 = amount106 / amount107;
         float amount109 = 1.5F;
         float amount110 = 2.0F * (amount108 + amount109);
         float amount111 = (float)((System.nanoTime() - this.dg) / 1.0E9 % amount110);
         float amount112 = amount111 < amount109
            ? 0.0F
            : (amount111 < amount109 + amount108 ? (amount111 - amount109) * amount107 : (amount111 < 2.0F * amount109 + amount108 ? amount106 : amount106 - (amount111 - 2.0F * amount109 - amount108) * amount107));
         canvas6.b(amount102, amount87 - 10.0F * amount90, amount103, 20.0F * amount90);

         try {
            canvas6.a(an_recovered1, text7, amount102 - amount112, amount105, Canvas.a(-788999, amount89));
         } finally {
            canvas6.bm();
         }
      }
   }

   public static float @Nullable [] f_method213() {
      return bp;
   }

   public boolean h() {
      return this.fj;
   }

   static float[] a(Canvas canvas7, float amount113, float amount114, float amount115, int value6, boolean enabled10, float amount116, float amount117, int value7) {
      if (enabled10) {
         canvas7.b(amount113 - amount115, amount114 - amount115, 2.0F * amount115, 2.0F * amount115, amount115, Canvas.a(value7 & 16777215 | 1929379840, amount116), 10.0F);
         canvas7.a(amount113, amount114, amount115, Canvas.a(ThemeColors.a(value7, -1, 0.35F), amount116), Canvas.a(value7, amount116), 70);
      } else {
         canvas7.a(amount113, amount114, amount115, Canvas.a(654311423, amount116), Canvas.a(352321535, amount116), 40);
      }

      int value8 = enabled10 ? Canvas.a(-267776748, amount116) : Canvas.a(-420219399, amount116);
      float amount118 = amount115 * 0.95F;
      switch (value6) {
         case 1:
            canvas7.a(Icon.PLAY, amount113 - amount118 / 2.0F + amount115 * 0.08F, amount114 - amount118 / 2.0F, amount118, value8);
            break;
         case 2:
            float amount119 = amount115 * 0.21999998F;
            float amount120 = amount115 * 0.9F;
            canvas7.a(amount113 - amount119 * 1.6F, amount114 - amount120 / 2.0F, amount119, amount120, amount119 / 2.0F, value8, value8, 0, false);
            canvas7.a(amount113 + amount119 * 0.6F, amount114 - amount120 / 2.0F, amount119, amount120, amount119 / 2.0F, value8, value8, 0, false);
            break;
         default:
            Matrix3x2fStack matrices = canvas7.a_method108().getMatrices();
            matrices.pushMatrix();

            try {
               matrices.translate(amount113, amount114);
               if (value6 == 0) {
                  matrices.scale(-1.0F, 1.0F);
               }

               float amount121 = amount115 * 0.8F;
               canvas7.a(Icon.PLAY, -amount121 / 2.0F - amount115 * 0.12F, -amount121 / 2.0F, amount121, value8);
               canvas7.a(amount115 * 0.25999996F, -amount121 * 0.36000004F, amount115 * 0.15999998F, amount121 * 0.7200001F, amount115 * 0.08F, value8, value8, 0, false);
            } finally {
               matrices.popMatrix();
            }
      }

      return new float[]{amount113 - amount115, amount114 - amount115, 2.0F * amount115, 2.0F * amount115};
   }

   private static String a(MediaSession.Data data4) {
      return data4.artist().isEmpty() ? data4.title() : data4.title() + "  ·  " + data4.artist();
   }

   private void b(Canvas canvas8, TextureSetup textureSetup4, float amount122, float amount123, float amount124, float amount125, boolean enabled11) {
      if (!(Boolean)this.ci.a()) {
         canvas8.a(textureSetup4, amount122 - amount124, amount123 - amount124, 2.0F * amount124, 2.0F * amount124, amount124 * 0.3F, Canvas.a(-1, amount125));
         canvas8.a(amount122 - amount124, amount123 - amount124, 2.0F * amount124, 2.0F * amount124, amount124 * 0.3F, Math.max(1.0F, amount124 * 0.040000003F), Canvas.a(872415231, amount125));
      } else {
         if (enabled11) {
            this.qk = (float)((this.qk + (System.nanoTime() - this.l) / 1.0E9 * 3.1415926535897936 * 2.0 / 6.0) % 6.283185307179585);
         }

         this.l = System.nanoTime();
         Matrix3x2fStack matrices2 = canvas8.a_method108().getMatrices();
         matrices2.pushMatrix();

         try {
            matrices2.translate(amount122, amount123);
            matrices2.rotate(this.qk);
            matrices2.translate(-amount122, -amount123);
            canvas8.a(textureSetup4, amount122 - amount124, amount123 - amount124, 2.0F * amount124, 2.0F * amount124, amount124, Canvas.a(-1, amount125));
         } finally {
            matrices2.popMatrix();
         }

         canvas8.a(
            amount122 - amount124 * 0.7200001F,
            amount123 - amount124 * 0.7200001F,
            amount124 * 1.4400002F,
            amount124 * 1.4400002F,
            amount124 * 0.7200001F,
            Math.max(0.6F, amount124 * 0.02F),
            Canvas.a(536870911, amount125)
         );
         canvas8.a(amount122 - amount124 * 0.5F, amount123 - amount124 * 0.5F, amount124, amount124, amount124 * 0.5F, Math.max(0.6F, amount124 * 0.02F), Canvas.a(452984831, amount125));
         canvas8.a(amount122, amount123, amount124 * 0.15999998F, Canvas.a(-16052716, amount125), Canvas.a(-15328476, amount125), 50);
         canvas8.a(amount122 - amount124 * 0.38000003F, amount123 - amount124 * 0.42F, amount124 * 0.25999996F, Canvas.a(1090519039, amount125), Canvas.a(16777215, amount125), 0);
         canvas8.a(amount122 - amount124, amount123 - amount124, 2.0F * amount124, 2.0F * amount124, amount124, Math.max(1.0F, amount124 * 0.040000003F), Canvas.a(1090519039, amount125));
      }
   }

   public static void a(String text8, String text9, int[] values8) {
      NativeImage nativeImage = new NativeImage(64, 64, false);

      for (int index3 = 0; index3 < 64; index3++) {
         for (int index4 = 0; index4 < 64; index4++) {
            nativeImage.setColorArgb(index4, index3, values8[Math.min(values8.length - 1, index3 * values8.length / 64)]);
         }
      }

      AlbumCover.a("test|" + text8 + "|" + text9, nativeImage);
   }

   private static float d(float amount126, float amount127, float amount128) {
      return amount126 + (amount127 - amount126) * amount128;
   }

   public static void a(@Nullable String text10, String text11) {
      MediaSession.a_recovered4 = text10 == null ? null : new MediaSession.Data("test", text10, text11, true, 84, 205, System.nanoTime());
   }

   public static int bu() {
      return MediaSession.e;
   }

   private void d(Canvas canvas9, float amount129, float amount130, float amount131, float amount132, float amount133) {
      long time5 = Math.max(0L, n_recovered2 - System.currentTimeMillis());
      float amount134 = dv <= 0L ? 0.0F : (float)time5 / (float)dv;
      float amount135 = amount129 - amount131 / 2.0F + 12.0F * amount133;
      float amount136 = 8.5F * amount133;
      float amount137 = amount135 + amount136;
      canvas9.a(amount137, amount130, amount136, 2.6F * amount133, 1.0F, Canvas.a(872415231, amount132));
      canvas9.a(amount137, amount130, amount136, 2.6F * amount133, Math.max(0.001F, amount134), Canvas.a(ThemeColors.nh, amount132));
      float amount138 = amount137 + amount136 + 9.0F * amount133;
      float amount139 = canvas9.a(an_recovered1, amount130);
      if (!ck.isEmpty()) {
         amount138 = canvas9.a(an_recovered1, ck, amount138, amount139, Canvas.a(-788999, amount132)) + 8.0F * amount133;
      }

      canvas9.a(dh, g(time5), amount138, canvas9.a(dh, amount130), Canvas.a(ThemeColors.ws, amount132));
   }

   private static String b(Canvas canvas10, FontStyle fontStyle, String text12, float amount140) {
      if (canvas10.b(fontStyle, text12) <= amount140) {
         return text12;
      }

      int value9 = text12.length();

      while (value9 > 1 && canvas10.b(fontStyle, text12.substring(0, value9) + "…") > amount140) {
         value9--;
      }

      return text12.substring(0, value9).stripTrailing() + "…";
   }

   private static float o(float amount141) {
      return amount141 * amount141 * (3.0F - 2.0F * amount141);
   }

   private void a(Canvas canvas11, MediaSession.Data data5, float amount142, float amount143, float amount144, float amount145, float amount146) {
      float amount147 = amount142 - amount144 / 2.0F + 14.0F * amount146;
      float amount148 = amount142 + amount144 / 2.0F - 16.0F * amount146;
      float amount149 = 70.0F * amount146;
      TextureSetup textureSetup5 = AlbumCover.a_method198(data5.bj());
      int[] values9 = AlbumCover.a_method199(data5.bj());
      int value10 = values9 != null ? values9[0] : ThemeColors.nh;
      float amount150 = amount147 + amount149 / 2.0F;
      canvas11.b(
         amount147 + 6.0F * amount146,
         amount143 - amount149 / 2.0F + 6.0F * amount146,
         amount149 - 12.0F * amount146,
         amount149 - 12.0F * amount146,
         amount149 * 0.3F,
         Canvas.a(value10 & 16777215 | 1711276032, amount145),
         12.0F
      );
      if (textureSetup5 != null) {
         this.b(canvas11, textureSetup5, amount150, amount143, amount149 / 2.0F, amount145, data5.playing());
      } else {
         canvas11.a(
            amount147,
            amount143 - amount149 / 2.0F,
            amount149,
            amount149,
            amount149 * (this.ci.a() ? 0.5F : 0.2F),
            Canvas.a(ThemeColors.a(value10, -15065302, 0.35F), amount145),
            Canvas.a(ThemeColors.a(value10, -16118766, 0.6499999F), amount145),
            70,
            false
         );
         float amount151 = amount149 * 0.38000003F;
         canvas11.a(Icon.PLAY, amount150 - amount151 / 2.0F, amount143 - amount151 / 2.0F, amount151, Canvas.a(-419430401, amount145));
      }

      float amount152 = amount147 + amount149 + 14.0F * amount146;
      float amount153 = 13.0F * amount146;
      float amount154 = 6.0F * amount146;
      float amount155 = amount148 - amount153;
      float amount156 = amount155 - 2.0F * amount153 - amount154;
      float amount157 = amount156 - 2.0F * amount153 - amount154;
      float amount158 = amount143 - 16.0F * amount146;
      ag = a(canvas11, amount157, amount158, amount153, 0, false, amount145, amount146, value10);
      bp = a(canvas11, amount156, amount158, amount153 + 1.5F * amount146, data5.playing() ? 2 : 1, true, amount145, amount146, value10);
      u_recovered2 = a(canvas11, amount155, amount158, amount153, 3, false, amount145, amount146, value10);
      float amount159 = amount157 - amount153 - 10.0F * amount146 - amount152;
      canvas11.a(v, b(canvas11, v, data5.title(), amount159), amount152, canvas11.a(v, amount143 - 24.0F * amount146), Canvas.a(-788999, amount145));
      if (!data5.artist().isEmpty()) {
         canvas11.a(bg, b(canvas11, bg, data5.artist(), amount159), amount152, canvas11.a(bg, amount143 - 7.0F * amount146), Canvas.a(-1275857415, amount145));
      }

      int value11 = data5.length();
      float amount160 = data5.position() + (data5.playing() ? (float)(System.nanoTime() - data5.seenAt()) / 1.0E9F : 0.0F);
      if (value11 > 0) {
         amount160 = Math.min(amount160, value11);
      }

      String text13 = g((long)(amount160 * 1000.0F) - 999L);
      String text14 = value11 > 0 ? g(value11 * 1000L - 999L) : "—";
      float amount161 = amount143 + 22.0F * amount146;
      float amount162 = canvas11.b(du, text13);
      float amount163 = canvas11.b(du, text14);
      canvas11.a(du, text13, amount152, canvas11.a(du, amount161), Canvas.a(-1712065031, amount145));
      canvas11.a(du, text14, amount148 - amount163, canvas11.a(du, amount161), Canvas.a(-1712065031, amount145));
      float amount164 = amount152 + amount162 + 9.0F * amount146;
      float amount165 = Math.max(10.0F, amount148 - amount163 - 9.0F * amount146 - amount164);
      float amount166 = 4.0F * amount146;
      canvas11.a(amount164, amount161 - amount166 / 2.0F, amount165, amount166, amount166 / 2.0F, Canvas.a(704643071, amount145), Canvas.a(536870911, amount145), 0, false);
      float amount167 = value11 > 0 ? Math.max(0.0F, Math.min(1.0F, amount160 / value11)) : 0.0F;
      if (amount167 > 0.0F) {
         int value12 = values9 != null ? ThemeColors.a(value10, -1, 0.25F) : ThemeColors.ws;
         canvas11.b(amount164, amount161 - amount166 / 2.0F, amount165 * amount167, amount166, amount166 / 2.0F, Canvas.a(value10 & 16777215 | -2147483648, amount145), 6.0F);
         canvas11.a(amount164, amount161 - amount166 / 2.0F, Math.max(amount166, amount165 * amount167), amount166, amount166 / 2.0F, Canvas.a(value12, amount145), Canvas.a(value10, amount145), 0, false);
         canvas11.a(amount164 + amount165 * amount167, amount161, 4.5F * amount146, Canvas.a(-1, amount145), Canvas.a(-1643276, amount145), 40);
      }

      ao = new float[]{amount164, amount161 - amount166 / 2.0F, amount165, amount166};
      xl = value11;
   }

   public static int c() {
      return AlbumCover.a_recovered2;
   }

   public static int k() {
      return MediaSession.fb;
   }

   private void a(Canvas canvas12, @Nullable IslandNotification islandNotification4, float amount168, float amount169, float amount170, float amount171, float amount172, float amount173, float amount174) {
      float amount175 = amount173 * amount174;
      if (islandNotification4 == null && n_recovered2 > 0L) {
         this.d(canvas12, amount168, amount169, amount170, amount172, amount175);
      } else if (islandNotification4 == null && this.b != null) {
         if (this.fj && amount171 > 70.0F * amount175) {
            this.a(canvas12, this.b, amount168, amount169, amount170, amount172, amount175);
         } else {
            this.b(canvas12, this.b, amount168, amount169, amount170, amount172, amount175);
         }
      } else if (islandNotification4 == null) {
         switch ((IslandFeature.Mode)this.u_recovered1.a()) {
            case WATERMARK:
               WatermarkFeature.Data data6 = this.a_method215();
               float amount176 = WatermarkFeature.a(canvas12, data6);
               WatermarkFeature.a(canvas12, data6, amount168 - amount176 / 2.0F, amount169, amount172);
               break;
            case CLOCK:
               String text15 = g();
               canvas12.a(dh, text15, amount168 - canvas12.b(dh, text15) / 2.0F, canvas12.a(dh, amount169), Canvas.a(-788999, amount172));
            case DROP:
         }
      } else {
         float amount177 = amount168 - amount170 / 2.0F + 12.0F * amount175;
         switch (islandNotification4.a_recovered1) {
            case SWITCH_ON:
            case SWITCH_OFF:
               float amount178 = 30.0F * amount175;
               float amount179 = 16.0F * amount175;
               float amount180 = amount169 - amount179 / 2.0F;
               float amount181 = Math.max(0.0F, Math.min(1.0F, this.e.eg));
               int value13 = ThemeColors.a(872415231, ThemeColors.nh, amount181);
               canvas12.a(amount177, amount180, amount178, amount179, amount179 / 2.0F, Canvas.a(value13, amount172), Canvas.a(ThemeColors.a(value13, -16777216, 0.15F), amount172), 40, false);
               float amount182 = amount179 / 2.0F - 2.0F * amount175;
               float amount183 = amount177 + amount179 / 2.0F + (amount178 - amount179) * amount181;
               float amount184 = Math.min(1.0F, Math.abs(this.e.jt) * 0.08F) * 4.0F * amount175;
               canvas12.a(
                  amount183 - amount182 - amount184 / 2.0F, amount169 - amount182, 2.0F * amount182 + amount184, 2.0F * amount182, amount182, Canvas.a(-1, amount172), Canvas.a(-2497812, amount172), 80, false
               );
               float amount185 = amount177 + amount178 + 10.0F * amount175;
               float amount186 = canvas12.a(ej, amount169);
               float amount187 = canvas12.a(ej, b(canvas12, ej, a(islandNotification4), amount168 + amount170 / 2.0F - 12.0F * amount175 - amount185 - 70.0F * amount175), amount185, amount186, Canvas.a(-788999, amount172));
               canvas12.a(at, "  " + islandNotification4.ch, amount187, amount186, Canvas.a(islandNotification4.a_recovered1 == IslandNotification.Mode.SWITCH_ON ? ThemeColors.ws : -1460406791, amount172));
               break;
            case MENTION:
            case INFO:
               float amount188 = 9.0F * amount175;
               float amount189 = amount177 + amount188;
               canvas12.a(amount189, amount169, amount188, Canvas.a(ThemeColors.ws, amount172), Canvas.a(ThemeColors.jh, amount172), 90);
               canvas12.a(amount189 - amount188 * 0.3F, amount169 - amount188 * 0.35F, amount188 * 0.32000002F, Canvas.a(-855638017, amount172), Canvas.a(16777215, amount172), 0);
               float amount190 = amount189 + amount188 + 10.0F * amount175;
               float amount191 = amount168 + amount170 / 2.0F - 12.0F * amount175;
               canvas12.a(q_recovered1, islandNotification4.c.toUpperCase(Locale.ROOT), amount190, canvas12.a(q_recovered1, amount169 - 8.0F * amount175), Canvas.a(ThemeColors.ws, amount172));
               String text16 = islandNotification4.ch == null ? "" : islandNotification4.ch;
               canvas12.a(an_recovered1, b(canvas12, an_recovered1, text16, amount191 - amount190), amount190, canvas12.a(an_recovered1, amount169 + 8.0F * amount175), Canvas.a(-788999, amount172));
         }
      }
   }

   public enum Mode {
      WATERMARK,
      CLOCK,
      DROP;
   }

   public enum Mode2 {
      MERCURY,
      INK;
   }

   public enum Mode3 {
      ISLAND,
      BOTH;
   }
}
