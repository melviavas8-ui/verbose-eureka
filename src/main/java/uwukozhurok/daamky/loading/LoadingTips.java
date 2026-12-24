package uwukozhurok.daamky.loading;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.menu.SpaceBackground;
import uwukozhurok.daamky.menu.MainMenuFeature;
import uwukozhurok.daamky.menu.MainMenuScreen;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.font.FontManager;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.gui.QjangleBackdropState;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

final class LoadingTips {
   private static float mu;
   private static final int vu = -1716010546;
   static final float qi = 4.5F;
   private static float ja;
   private static long du;
   static final int wr = 8;
   static final float av = 0.42F;
   private static final FontStyle p = new FontStyle(FontFace.UNBOUNDED_800, 34.0F, -0.010000001F, false);
   private static final FontStyle ef = FontStyle.a(FontFace.MONO_700, 26.0F).a();
   private static long dd;
   private static final FontStyle x = FontStyle.a(FontFace.GOLOS_500, 14.0F);
   private static final FontStyle cc = FontStyle.a(FontFace.GOLOS_500, 16.0F);
   private static final FontStyle ct = FontStyle.a(FontFace.GOLOS_400, 14.0F);
   private static final int ok = -790830100;
   private static final FontStyle aq = FontStyle.a(FontFace.GOLOS_500, 13.0F);
   private static final FontStyle ep = new FontStyle(FontFace.GOLOS_700, 11.0F, 0.12F, false);
   static final float qd = 46.0F;
   private static final FontStyle u = FontStyle.a(FontFace.GOLOS_400, 15.0F);

   private static void a(Canvas canvas2, float amount, float amount2, float amount3, List items, float amount4, float amount5) {
      if (b(aq)) {
         float amount6 = 14.0F * amount;
         float amount7 = 6.0F * amount;
         float amount8 = 22.0F * amount;
         float amount9 = 0.0F;
         float[] values = new float[items.size()];

         for (int index = 0; index < items.size(); index++) {
            values[index] = canvas2.b(aq, ((LoadingTips.Data)items.get(index)).label());
            amount9 += amount6 + amount7 + values[index] + (index > 0 ? amount8 : 0.0F);
         }

         float amount10 = amount2 - amount9 / 2.0F;
         float amount11 = canvas2.a(aq, amount3);

         for (int index2 = 0; index2 < items.size(); index2++) {
            LoadingTips.Data data = (LoadingTips.Data)items.get(index2);
            if (index2 > 0) {
               amount10 += amount8;
            }

            if (data.done()) {
               canvas2.a(Icon.CHECK, amount10, amount3 - amount6 / 2.0F, amount6, Canvas.a(ThemeColors.nh, amount4));
            } else {
               float amount12 = 0.55F + 0.45F * (float)Math.sin(amount5 * 5.0F);
               canvas2.a(amount10 + amount6 / 2.0F, amount3, 3.2F * amount, Canvas.a(ThemeColors.nh, amount4 * amount12), Canvas.a(ThemeColors.nh, amount4 * amount12), 0);
            }

            amount10 += amount6 + amount7;
            canvas2.a(aq, data.label(), amount10, amount11, Canvas.a(-790830100, amount4));
            amount10 += values[index2];
         }
      }
   }

   private static boolean b(FontStyle fontStyle) {
      return FontManager.a_method111(fontStyle.face());
   }

   private LoadingTips() {
   }

   static long c() {
      return dd;
   }

   private static void a(Canvas canvas3, float amount13, float amount14, float amount15, int value, float amount16) {
      if (b(u) && b(ep)) {
         String text2 = Translations.y("qjangle.loading.tip").toUpperCase(Locale.ROOT);
         String text3 = Translations.y("qjangle.loading.tips." + value);
         float amount17 = canvas3.b(ep, text2);
         float amount18 = canvas3.b(u, text3);
         canvas3.a(ep, text2, amount14 - amount17 / 2.0F, amount15 - 62.0F * amount13, Canvas.a(ThemeColors.nh, amount16));
         canvas3.a(u, text3, amount14 - amount18 / 2.0F, amount15 - 38.0F * amount13, Canvas.a(-790830100, amount16));
      }
   }

   private static void a(int value2, int value3, float amount19, float amount20, long time) {
      float amount21 = amount19 > 0.0F ? (value2 / amount19 - 0.5F) * 2.0F : 0.0F;
      float amount22 = amount20 > 0.0F ? (value3 / amount20 - 0.5F) * 2.0F : 0.0F;
      float amount23 = du == 0L ? 1.0F : 1.0F - (float)Math.exp((float)(-(time - du)) / 1000.0F * 3.0F);
      du = time;
      float amount24 = MainMenuFeature.l();
      ja = ja + (amount21 * amount24 - ja) * amount23;
      mu = mu + (amount22 * amount24 - mu) * amount23;
   }

   private static float c(float amount25) {
      amount25 = Math.max(0.0F, Math.min(1.0F, amount25));
      return 1.0F - (1.0F - amount25) * (1.0F - amount25) * (1.0F - amount25);
   }

   static void a(GuiGraphics context, LoadingTips.Data2 data2, int value4, int value5) {
      Minecraft instance = Minecraft.getInstance();
      long measuringTimeMs = Util.getMillis();
      dd = measuringTimeMs;
      Canvas canvas4 = new Canvas(context);
      float amount26 = canvas4.d(1.0F);
      float amount27 = canvas4.r();
      float amount28 = canvas4.e();
      float scaleFactor = instance.getWindow().getGuiScale();
      float amount29 = amount27 / 2.0F;
      float amount30 = amount28 * 0.42F;
      float amount31 = 46.0F * amount26;
      float amount32 = 4.5F * amount26;
      float amount33 = amount27 + 1.0F;
      float amount34 = amount28 + 1.0F;
      float[] values2 = MainMenuScreen.d(amount27, amount28);
      float amount35 = values2[0] / amount33;
      float amount36 = 1.0F - values2[1] / amount34;
      float amount37 = amount33 / amount34;
      float amount38 = (amount29 / amount33 - 0.5F) * amount37;
      float amount39 = 0.5F - amount30 / amount34;
      a(value4, value5, amount27, amount28, measuringTimeMs);
      float amount40 = ja;
      float amount41 = mu;
      float amount42 = SpaceBackground.ch();
      float amount43 = data2.progress();
      float amount44 = Math.min(1.0F, data2.age() / 0.75F);
      float amount45 = data2.flash();
      float amount46 = data2.build();
      float amount47 = data2.content();
      float amount48 = data2.age();
      int value6 = RenderBudget.bs();
      context.guiRenderState.submitPicturesInPictureState(QjangleBackdropState.fullScreen((matrices, immediate) -> {
         GpuTextureView outputColorTextureOverride2 = RenderSystem.outputColorTextureOverride;
         if (outputColorTextureOverride2 != null) {
            int width = outputColorTextureOverride2.getWidth(0);
            int height = outputColorTextureOverride2.getHeight(0);
            RenderBudget.a(value6, ProfilingStage.GUI_RENDER);

            try {
               SpaceBackground.a(outputColorTextureOverride2, width, height, amount42, amount40, amount41, 0.0F, 1.0F, amount35, amount36, 0.044999998F, amount46, amount38, amount39);
               LoadingRingRenderer.a(outputColorTextureOverride2, width, height, amount29 * scaleFactor, amount30 * scaleFactor, amount31 * scaleFactor, amount32 * scaleFactor, amount43, amount44, amount48, amount47, amount45);
            } finally {
               RenderBudget.ht();
            }
         }
      }, (int)amount27, (int)amount28, data2.scene()));
      context.nextStratum();
      float amount49 = data2.scene() * data2.content();
      if (!(amount49 <= 0.01F)) {
         if (amount43 >= 0.0F && amount44 > 0.6F && b(ef) && b(x)) {
            float amount50 = amount49 * Math.min(1.0F, (amount44 - 0.6F) / 0.4F);
            String text4 = Integer.toString(Math.round(Math.min(1.0F, amount43) * 100.0F));
            float amount51 = canvas4.b(ef, text4);
            float amount52 = canvas4.b(x, "%");
            float amount53 = amount29 - (amount51 + 2.0F * amount26 + amount52) / 2.0F;
            float amount54 = canvas4.a(ef, amount30);
            canvas4.a(ef, text4, amount53, amount54, Canvas.a(-788999, amount50));
            canvas4.a(x, "%", amount53 + amount51 + 2.0F * amount26, amount54, Canvas.a(-1716010546, amount50));
         }

         float amount55 = c((amount48 - 0.2F) / 0.7F);
         if (b(p) && amount55 > 0.0F) {
            float amount56 = canvas4.b(p, "Daamky");
            float amount57 = amount48 % 3.6F / 3.6F;
            float amount58 = amount57 * 1.6F - 0.3F;
            canvas4.a(p, "Daamky", amount29 - amount56 / 2.0F, amount30 + amount31 + 64.0F * amount26 + (1.0F - amount55) * 10.0F * amount26, amount49 * amount55, amount58, 0.55F);
         }

         float amount59 = amount30 + amount31 + 100.0F * amount26;
         if (!data2.status().isEmpty() && b(cc)) {
            float amount60 = canvas4.b(cc, data2.status());
            canvas4.a(cc, data2.status(), amount29 - amount60 / 2.0F, amount59, Canvas.a(-790830100, amount49 * amount55));
         }

         amount59 += 24.0F * amount26;
         if (!data2.detail().isEmpty() && b(ct)) {
            float amount61 = canvas4.b(ct, data2.detail());
            canvas4.a(ct, data2.detail(), amount29 - amount61 / 2.0F, amount59, Canvas.a(-1716010546, amount49 * amount55));
         }

         if (data2.checks() != null) {
            a(canvas4, amount26, amount29, amount59 + 34.0F * amount26, data2.checks(), amount49 * amount55, amount48);
         }

         if (data2.tip() >= 0 && data2.tipAlpha() > 0.01F) {
            a(canvas4, amount26, amount29, amount28, data2.tip(), amount49 * data2.tipAlpha());
         }
      }
   }

   record Data(String label, boolean done) {
   }

   record Data2(
      float progress,
      float build,
      float scene,
      float content,
      float age,
      float flash,
      String status,
      String detail,
      @Nullable List checks,
      int tip,
      float tipAlpha
   ) {
   }
}
