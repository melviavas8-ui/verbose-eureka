package uwukozhurok.daamky.hud.widgets;

import java.time.LocalTime;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.Setting;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.LogoTexture;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.animation.ExponentialAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.system.StreamerFeature;

public final class WatermarkFeature extends Feature implements HudRenderer {
   private static final float ks = 17.0F;
   private final ExponentialAnimation a;
   private static final float uc = 8.0F;
   public static final FontFace[] d = new FontFace[]{FontFace.UNBOUNDED_800, FontFace.GOLOS_500, FontFace.MONO_500};
   static final FontStyle cx = new FontStyle(FontFace.UNBOUNDED_800, 11.0F, 0.02F, false);
   private long cc;
   private static final float qg = 3.5F;
   private static final float ba = 11.0F;
   static final FontStyle cg = FontStyle.a(FontFace.GOLOS_500, 13.0F);
   static final FontStyle ca = new FontStyle(FontFace.MONO_500, 12.5F, -0.020000001F, true);
   private VanillaHudLayout.Entry b;
   private static final float gd = 19.0F;
   private final SpringAnimation i = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   private static final int ti = -521934609;
   static final FontStyle ec = new FontStyle(FontFace.GOLOS_500, 11.0F, 0.02F, false);
   private static final float az = 7.0F;
   private static final float tk = 30.0F;
   private static final int fc = 1207959551;
   private final SpringAnimation o = SpringAnimation.b(0.0F, SpringPreset.SOFT);
   private static final int qy = -1714037788;
   private static final float oc = 3.0F;
   private SettingTypes.BooleanSetting cf;
   private static final int hk = -657414;

   private static int e(int value, float amount) {
      return Canvas.a(value, amount);
   }

   public static float a(Canvas canvas2, WatermarkFeature.Data data) {
      float amount2 = canvas2.d(1.0F);
      return 24.0F * amount2
         + canvas2.b(cx, "Daamky")
         + (data.stream() ? 19.0F * amount2 + 10.0F * amount2 + canvas2.b(cg, Translations.y("qjangle.streamer.badge")) : 0.0F)
         + (data.nick() != null ? 19.0F * amount2 + canvas2.b(cg, data.nick()) : 0.0F)
         + 19.0F * amount2
         + canvas2.b(ca, data.fps())
         + 3.5F * amount2
         + canvas2.b(ec, "FPS")
         + 19.0F * amount2
         + canvas2.b(ca, Integer.toString(data.ping()))
         + 3.5F * amount2
         + canvas2.b(ec, "мс")
         + 19.0F * amount2
         + canvas2.b(ca, data.time());
   }

   public WatermarkFeature() {
      super(FeatureDescriptor.b("hud.watermark").a(FeatureCategory.RENDER).a("window").a(0, 0).c("watermark", "вотермарк", "ватермарк", "подпись").a(true).a());
      this.a = new ExponentialAnimation(120, 0.1F);
   }

   private static int a(Minecraft client2) {
      if (client2.getConnection() != null && client2.player != null) {
         PlayerInfo playerListEntry = client2.getConnection().getPlayerInfo(client2.player.getUUID());
         return playerListEntry == null ? 0 : playerListEntry.getLatency();
      } else {
         return 0;
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.o.a_method1(0.0F).c(1.0F);
      this.i.a_method1(0.0F);
      this.cc = 0L;
   }

   private static boolean aw() {
      Setting setting = ClientRuntime.a_method244().b("hud.island.top");
      return setting != null && "BOTH".equals(String.valueOf(setting.a()));
   }

   public static WatermarkFeature.Data a(Minecraft client3, boolean enabled) {
      LocalTime localTime = LocalTime.now();
      return new WatermarkFeature.Data(
         enabled && client3.player != null ? StreamerFeature.a(client3.player.getUUID(), client3.player.getGameProfile().name()) : null,
         Integer.toString(client3.getFps()),
         a(client3),
         String.format(Locale.ROOT, "%d:%02d", localTime.getHour(), localTime.getMinute()),
         StreamerFeature.ab()
      );
   }

   public static void a(Canvas canvas3, WatermarkFeature.Data data2, float amount3, float amount4, float amount5) {
      float amount6 = canvas3.d(1.0F);
      LogoTexture.e(canvas3, amount3, amount4 - 8.5F * amount6, 17.0F * amount6, amount5);
      float amount7 = canvas3.a(cg, amount4);
      float amount8 = amount3 + 24.0F * amount6;
      amount8 = canvas3.a(cx, "Daamky", amount8, amount7, e(-657414, amount5));
      if (data2.stream()) {
         amount8 = a(canvas3, amount8, amount4, amount6, amount5);
         float amount9 = 0.7F + 0.3F * (float)Math.sin(System.nanoTime() / 1.0E9 * 3.1415926535897936 * 1.6000000000000003);
         canvas3.b(amount8, amount4 - 4.0F * amount6, 8.0F * amount6, 8.0F * amount6, 4.0F * amount6, e(-1711321762, amount5 * amount9), 6.0F);
         canvas3.a(amount8 + 4.0F * amount6, amount4, 3.5F * amount6, e(-38022, amount5), e(-1951154, amount5), 0);
         amount8 = canvas3.a(cg, Translations.y("qjangle.streamer.badge"), amount8 + 10.0F * amount6, amount7, e(-25947, amount5));
      }

      if (data2.nick() != null) {
         amount8 = a(canvas3, amount8, amount4, amount6, amount5);
         amount8 = canvas3.a(cg, data2.nick(), amount8, amount7, e(-521934609, amount5));
      }

      amount8 = a(canvas3, amount8, amount4, amount6, amount5);
      amount8 = canvas3.a(ca, data2.fps(), amount8, amount7, e(-657414, amount5));
      amount8 = canvas3.a(ec, "FPS", amount8 + 3.5F * amount6, amount7, e(-1714037788, amount5));
      amount8 = a(canvas3, amount8, amount4, amount6, amount5);
      amount8 = canvas3.a(ca, Integer.toString(data2.ping()), amount8, amount7, e(i(data2.ping()), amount5));
      amount8 = canvas3.a(ec, "мс", amount8 + 3.5F * amount6, amount7, e(-1714037788, amount5));
      amount8 = a(canvas3, amount8, amount4, amount6, amount5);
      canvas3.a(ca, data2.time(), amount8, amount7, e(-521934609, amount5));
   }

   private static float a(Canvas canvas4, float amount10, float amount11, float amount12, float amount13) {
      canvas4.a(amount10 + 9.5F * amount12, amount11, 1.5F * amount12, e(1207959551, amount13), e(1207959551, amount13), 0);
      return amount10 + 19.0F * amount12;
   }

   static int i(int value2) {
      return value2 <= 60 ? ThemeColors.ju : (value2 <= 150 ? ThemeColors.rn_recovered2 : ThemeColors.ek);
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.cf = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".nick", true));
      this.b = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 330.0F, 30.0F, (amount14, amount15, amount16) -> new float[]{(amount14 - 330.0F * amount16) / 2.0F, 0.0F})
         .a(() -> !ClientRuntime.a_method249().c("hud.island") || aw());
   }

   @Override
   public void a(Canvas canvas5, DeltaTracker tickCounter) {
      Minecraft instance = Minecraft.getInstance();
      long timestamp = System.nanoTime();
      float amount17 = this.cc == 0L ? 0.0F : (float)(timestamp - this.cc) / 1.0E9F;
      this.cc = timestamp;

      for (int index = this.a.j(amount17); index > 0; index--) {
         this.i.s(this.a.bo());
         this.o.s(this.a.bo());
      }

      boolean enabled2 = ClientRuntime.a_method249().c("hud.island");
      if (!enabled2 || aw()) {
         WatermarkFeature.Data data3 = a(instance, (Boolean)this.cf.a());
         float amount18 = canvas5.d(1.0F);
         float amount19 = 22.0F + a(canvas5, data3) / amount18;
         if (this.i.eg == 0.0F) {
            this.i.a_method1(amount19);
         }

         this.i.c(amount19);
         float amount20 = Math.max(0.0F, Math.min(1.0F, this.o.eg));
         if (!(amount20 < 0.01F)) {
            float amount21 = this.i.eg * amount18;
            float amount22 = 30.0F * amount18;
            float amount23 = canvas5.b(VanillaHudLayout.o((enabled2 ? 0.0F : (canvas5.r() - amount21) / 2.0F) + this.b.aj() * amount18, amount21, canvas5.r()));
            float amount24 = canvas5.b(VanillaHudLayout.o(this.b.bl() * amount18, 30.0F * amount18, canvas5.e()));
            float amount25 = amount24 + amount22 / 2.0F;
            VanillaHudLayout.a(this.featureId(), amount23, amount24, amount21, amount22);
            canvas5.b(amount23, amount24, amount21, amount22, amount22 / 2.0F, GlassStyle.b, amount20, enabled2 ? 16 : 48);
            if (!enabled2) {
               float amount26 = (float)Math.sin(System.nanoTime() / 1.0E9 * 1.6000000000000003);
               float amount27 = (3.2F + 0.45F * amount26) * amount18;
               float amount28 = amount23 + amount21 / 2.0F;
               canvas5.a(
                  amount28 - 0.9F * amount18,
                  amount24 + amount22 - 1.0F * amount18,
                  1.8F * amount18,
                  4.2000003F * amount18,
                  0.9F * amount18,
                  e(ThemeColors.j(204), amount20),
                  e(ThemeColors.w(153), amount20),
                  0,
                  false
               );
               canvas5.a(amount28, amount24 + amount22 + 3.0F * amount18 + amount27, amount27, e(-1508353, amount20), e(ThemeColors.jh, amount20), Math.round(90.0F * amount20));
            }

            a(canvas5, data3, amount23 + 11.0F * amount18, amount25, amount20);
         }
      }
   }

   public record Data(String nick, String fps, int ping, String time, boolean stream) {
   }
}
