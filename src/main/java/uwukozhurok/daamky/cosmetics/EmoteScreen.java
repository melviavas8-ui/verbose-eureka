package uwukozhurok.daamky.cosmetics;

import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.loader.QjangleHooks;

public final class EmoteScreen extends Screen {
   private float hd;
   private static final FontStyle ci = FontStyle.a(FontFace.GOLOS_700, 13.0F);
   private long m;
   private static final float np = 150.0F;
   private final SpringAnimation a = SpringAnimation.b(0.0F, SpringPreset.SOFT);
   private static final float gn = 50.0F;
   private static final FontStyle dm = FontStyle.a(FontFace.GOLOS_500, 11.0F);
   private static final float ef = 104.0F;
   private final float[] am;
   private static final FontStyle ad = FontStyle.a(FontFace.GOLOS_400, 11.5F);
   private static final FontStyle eh = new FontStyle(FontFace.UNBOUNDED_800, 15.0F, -0.010000001F, false);
   private int bd;
   private final SpringAnimation be = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);

   @Override
   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      if (click.button() == 0) {
         this.ay();
         return true;
      } else {
         return super.mouseClicked(click, doubled);
      }
   }

   @Override
   protected void init() {
      UiFeedback.a(UiFeedback.State.EXPAND);
   }

   @Override
   public void onClose() {
      UiFeedback.a(UiFeedback.State.COLLAPSE);
      super.onClose();
   }

   private void ay() {
      int value = this.bd;
      this.onClose();
      if (value >= 0) {
         EmotesFeature.a(AnimationPose.values()[value]);
      }
   }

   private static void a(Canvas canvas2, AnimationPose animationPose, float amount, float amount2, float amount3, int value2) {
      float amount4 = amount3 * 0.15999998F;
      float amount5 = amount;
      float amount6 = amount2 - amount3 * 0.62F;
      float amount7 = amount3 * 0.2F;
      float amount8 = amount;
      float amount9 = amount2 - amount3 * 0.33999997F;
      float amount10 = amount;
      float amount11 = amount2 + amount3 * 0.18F;
      if (animationPose == AnimationPose.GG) {
         float amount12 = canvas2.b(eh, "GG");
         canvas2.a(eh, "GG", amount - amount12 / 2.0F, canvas2.a(eh, amount2), value2);
      } else {
         if (animationPose == AnimationPose.FACEPALM) {
            amount5 += amount3 * 0.05F;
         }

         canvas2.a(amount5, amount6, amount7, value2, value2, 0);
         float amount13 = animationPose == AnimationPose.DANCE ? 0.12F : 0.0F;
         if (animationPose == AnimationPose.SIT) {
            amount11 = amount2 + amount3 * 0.3F;
            amount9 = amount2 - amount3 * 0.18F;
            a(canvas2, amount8, amount9 - amount3 * 0.12F, amount10, amount11, amount4, value2);
            a(canvas2, amount10, amount11, amount + amount3 * 0.42F, amount11, amount4, value2);
            a(canvas2, amount + amount3 * 0.42F, amount11, amount + amount3 * 0.44000003F, amount2 + amount3 * 0.74000007F, amount4, value2);
            a(canvas2, amount8, amount9, amount + amount3 * 0.33999997F, amount11 - amount3 * 0.059999995F, amount4, value2);
         } else {
            a(canvas2, amount8, amount9 - amount3 * 0.08F, amount10 + amount13 * amount3, amount11, amount4, value2);
            if (animationPose == AnimationPose.DANCE) {
               a(canvas2, amount10 + amount13 * amount3, amount11, amount - amount3 * 0.3F, amount2 + amount3 * 0.5799999F, amount4, value2);
               a(canvas2, amount - amount3 * 0.3F, amount2 + amount3 * 0.5799999F, amount - amount3 * 0.2F, amount2 + amount3 * 0.8F, amount4, value2);
               a(canvas2, amount10 + amount13 * amount3, amount11, amount + amount3 * 0.27999997F, amount2 + amount3 * 0.7799999F, amount4, value2);
            } else {
               a(canvas2, amount10, amount11, amount - amount3 * 0.2F, amount2 + amount3 * 0.7799999F, amount4, value2);
               a(canvas2, amount10, amount11, amount + amount3 * 0.2F, amount2 + amount3 * 0.7799999F, amount4, value2);
            }

            switch (animationPose) {
               case WAVE:
                  a(canvas2, amount8, amount9, amount - amount3 * 0.36000004F, amount2 - amount3 * 0.62F, amount4, value2);
                  a(canvas2, amount - amount3 * 0.36000004F, amount2 - amount3 * 0.62F, amount - amount3 * 0.5F, amount2 - amount3 * 0.92F, amount4, value2);
                  a(canvas2, amount8, amount9, amount + amount3 * 0.23999998F, amount2 + amount3 * 0.12F, amount4, value2);
                  canvas2.a(
                     amount - amount3 * 0.82000005F,
                     amount2 - amount3 * 1.0199999F,
                     amount3 * 0.21999998F,
                     amount3 * 0.21999998F,
                     amount3 * 0.10999999F,
                     amount4 * 0.5F,
                     value2 & -2130706433
                  );
                  break;
               case SALUTE:
                  a(canvas2, amount8, amount9, amount - amount3 * 0.33999997F, amount2 - amount3 * 0.46000004F, amount4, value2);
                  a(canvas2, amount - amount3 * 0.33999997F, amount2 - amount3 * 0.46000004F, amount - amount3 * 0.12F, amount2 - amount3 * 0.7F, amount4, value2);
                  a(canvas2, amount8, amount9, amount + amount3 * 0.23999998F, amount2 + amount3 * 0.12F, amount4, value2);
                  break;
               case DANCE:
                  a(canvas2, amount8, amount9, amount - amount3 * 0.48000002F, amount2 - amount3 * 0.7F, amount4, value2);
                  a(canvas2, amount8, amount9, amount + amount3 * 0.42F, amount2 - amount3 * 0.059999995F, amount4, value2);
                  a(canvas2, amount + amount3 * 0.42F, amount2 - amount3 * 0.059999995F, amount + amount3 * 0.56000006F, amount2 - amount3 * 0.33999997F, amount4, value2);
                  break;
               case CLAP:
                  a(canvas2, amount8, amount9, amount - amount3 * 0.25999996F, amount2 - amount3 * 0.1F, amount4, value2);
                  a(canvas2, amount - amount3 * 0.25999996F, amount2 - amount3 * 0.1F, amount - amount3 * 0.02F, amount2 - amount3 * 0.25999996F, amount4, value2);
                  a(canvas2, amount8, amount9, amount + amount3 * 0.25999996F, amount2 - amount3 * 0.1F, amount4, value2);
                  a(canvas2, amount + amount3 * 0.25999996F, amount2 - amount3 * 0.1F, amount + amount3 * 0.02F, amount2 - amount3 * 0.25999996F, amount4, value2);
                  a(canvas2, amount - amount3 * 0.059999995F, amount2 - amount3 * 0.5F, amount - amount3 * 0.12F, amount2 - amount3 * 0.6F, amount4 * 0.5F, value2 & -1711276033);
                  a(canvas2, amount + amount3 * 0.08F, amount2 - amount3 * 0.5F, amount + amount3 * 0.14F, amount2 - amount3 * 0.6F, amount4 * 0.5F, value2 & -1711276033);
                  break;
               case FACEPALM:
                  a(canvas2, amount8, amount9, amount - amount3 * 0.21999998F, amount2 - amount3 * 0.21999998F, amount4, value2);
                  a(canvas2, amount - amount3 * 0.21999998F, amount2 - amount3 * 0.21999998F, amount5, amount6 + amount3 * 0.040000003F, amount4, value2);
                  a(canvas2, amount8, amount9, amount + amount3 * 0.23999998F, amount2 + amount3 * 0.12F, amount4, value2);
                  break;
               default:
                  a(canvas2, amount8, amount9, amount - amount3 * 0.18F, amount2 - amount3 * 0.96000004F, amount4, value2);
                  canvas2.a(amount - amount3 * 0.18F, amount2 - amount3 * 1.0F, amount4 * 0.95F, value2, value2, 0);
                  a(canvas2, amount8, amount9, amount + amount3 * 0.4F, amount2 + amount3 * 0.059999995F, amount4, value2);
            }
         }
      }
   }

   EmoteScreen() {
      super(Component.translatable("qjangle.feature.cosmetic.emotes"));
      this.am = new float[8];
      this.bd = -1;
   }

   @Override
   public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
   }

   @Override
   public boolean keyReleased(KeyEvent input) {
      if (QjangleHooks.emoteKey.test(input)) {
         this.ay();
         return true;
      } else {
         return super.keyReleased(input);
      }
   }

   private static void a(Canvas canvas3, float amount14, float amount15, float amount16, float amount17, float amount18, int value3) {
      float amount19 = amount16 - amount14;
      float amount20 = amount17 - amount15;
      float amount21 = (float)Math.hypot(amount19, amount20);
      Matrix3x2fStack matrices = canvas3.a_method108().pose();
      matrices.pushMatrix();

      try {
         matrices.translate(amount14, amount15);
         matrices.rotate((float)Math.atan2(amount20, amount19));
         canvas3.a(-amount18 / 2.0F, -amount18 / 2.0F, amount21 + amount18, amount18, amount18 / 2.0F, value3, value3, 0, false);
      } finally {
         matrices.popMatrix();
      }
   }

   @Override
   public void render(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      long timestamp = System.nanoTime();
      float amount22 = this.m == 0L ? 0.0F : Math.min(0.05F, (float)(timestamp - this.m) / 1.0E9F);
      this.m = timestamp;
      Canvas canvas4 = new Canvas(context);
      float amount23 = canvas4.d(1.0F);
      float amount24 = canvas4.r() / 2.0F;
      float amount25 = canvas4.e() / 2.0F;
      float amount26 = mouseX - amount24;
      float amount27 = mouseY - amount25;
      int value4 = this.bd;
      this.bd = Math.hypot(amount26, amount27) < 40.0F * amount23 ? -1 : Math.floorMod(Math.round((float)Math.atan2(amount26, -amount27) / 0.7853981F), 8);
      if (this.bd != value4 && this.bd >= 0) {
         UiFeedback.a(UiFeedback.State.HOVER);
      }

      this.a.c(1.0F);
      this.a.s(amount22);
      this.be.c(this.bd >= 0 ? 1.0F : 0.0F);
      this.be.s(amount22);
      if (this.bd >= 0) {
         float amount28 = this.bd * 0.7853981F;
         float amount29 = (float)Math.atan2(Math.sin(amount28 - this.hd), Math.cos(amount28 - this.hd));
         this.hd = this.hd + amount29 * Math.min(1.0F, amount22 * 14.0F);
      }

      for (int index = 0; index < 8; index++) {
         this.am[index] = this.am[index] + ((index == this.bd ? 1.0F : 0.0F) - this.am[index]) * Math.min(1.0F, amount22 * 12.0F);
      }

      float amount30 = Math.max(0.0F, Math.min(1.0F, this.a.eg));
      float amount31 = 0.8600001F + 0.14F * amount30;
      Matrix3x2fStack matrices2 = canvas4.a_method108().pose();
      matrices2.pushMatrix();

      try {
         matrices2.translate(amount24, amount25);
         matrices2.scale(amount31, amount31);
         float amount32 = Canvas.sa;
         Canvas.sa = amount32 * amount30;

         try {
            this.a(canvas4, amount23);
         } finally {
            Canvas.sa = amount32;
         }
      } finally {
         matrices2.popMatrix();
      }
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private void a(Canvas canvas5, float amount33) {
      float amount34 = 150.0F * amount33;
      float amount35 = 50.0F * amount33;
      canvas5.b(-amount34, -amount34, 2.0F * amount34, 2.0F * amount34, amount34, ThemeColors.w(38), 22.0F);
      canvas5.a(-amount34, -amount34, 2.0F * amount34, 2.0F * amount34, amount34, GlassStyle.b, 1.0F);

      for (int index2 = 0; index2 < 8; index2++) {
         double amount36 = (index2 + 0.5) * 3.1415926535897936 / 4.0;
         float amount37 = (float)Math.sin(amount36);
         float amount38 = (float)(-Math.cos(amount36));
         a(canvas5, amount37 * (amount35 + 10.0F * amount33), amount38 * (amount35 + 10.0F * amount33), amount37 * (amount34 - 14.0F * amount33), amount38 * (amount34 - 14.0F * amount33), 1.2F * amount33, 536870911);
      }

      for (int index3 = 0; index3 < 8; index3++) {
         if (!(this.am[index3] < 0.02F)) {
            double amount39 = index3 * 3.1415926535897936 / 4.0;
            float amount40 = (float)Math.sin(amount39) * 104.0F * amount33;
            float amount41 = (float)(-Math.cos(amount39)) * 104.0F * amount33;
            float amount42 = 38.0F * amount33 * (0.8F + 0.2F * this.am[index3]);
            canvas5.b(amount40 - amount42, amount41 - amount42, 2.0F * amount42, 2.0F * amount42, amount42, ThemeColors.w(Math.round(140.0F * this.am[index3])), 14.0F);
            canvas5.a(amount40, amount41, amount42, Canvas.a(ThemeColors.ws, this.am[index3] * 0.9F), Canvas.a(ThemeColors.jh, this.am[index3] * 0.9F), 60);
         }
      }

      AnimationPose[] values2 = AnimationPose.values();

      for (int index4 = 0; index4 < 8; index4++) {
         double amount43 = index4 * 3.1415926535897936 / 4.0;
         float amount44 = (float)Math.sin(amount43) * 104.0F * amount33;
         float amount45 = (float)(-Math.cos(amount43)) * 104.0F * amount33;
         int value5 = ThemeColors.a(-420219399, -267776748, this.am[index4]);
         a(canvas5, values2[index4], amount44, amount45 - 6.0F * amount33, 17.0F * amount33, value5);
         String text2 = Translations.y("qjangle.emote." + values2[index4].name().toLowerCase(Locale.ROOT));
         float amount46 = canvas5.b(dm, text2);
         canvas5.a(dm, text2, amount44 - amount46 / 2.0F, canvas5.a(dm, amount45 + 24.0F * amount33), ThemeColors.a(ThemeColors.ua, -267776748, this.am[index4]));
      }

      float amount47 = Math.max(0.0F, Math.min(1.0F, this.be.eg));
      if (amount47 > 0.02F) {
         float amount48 = (amount35 + 4.0F * amount33) * amount47;
         float amount49 = 7.0F * amount33 * (0.6F + 0.4F * amount47);
         float amount50 = (float)Math.sin(this.hd) * amount48;
         float amount51 = (float)(-Math.cos(this.hd)) * amount48;
         a(canvas5, 0.0F, 0.0F, amount50, amount51, amount49 * 1.1F, ThemeColors.nh);
         canvas5.a(amount50, amount51, amount49, ThemeColors.ws, ThemeColors.jh, 70);
      }

      canvas5.a(0.0F, 0.0F, amount35, -267053024, -267777008, 50);
      canvas5.a(-amount35, -amount35, 2.0F * amount35, 2.0F * amount35, amount35, 1.4F * amount33, 872415231);
      String text3 = this.bd >= 0
         ? Translations.y("qjangle.emote." + values2[this.bd].name().toLowerCase(Locale.ROOT))
         : Translations.y("qjangle.feature.cosmetic.emotes");
      float amount52 = canvas5.b(ci, text3);
      canvas5.a(ci, text3, -amount52 / 2.0F, canvas5.a(ci, -4.0F * amount33), this.bd >= 0 ? ThemeColors.ws : -788999);
      String text4 = Translations.y("qjangle.emotes.hint");
      float amount53 = canvas5.b(ad, text4);
      canvas5.a(ad, text4, -amount53 / 2.0F, canvas5.a(ad, 14.0F * amount33), ThemeColors.na);
   }

   public int bj() {
      return this.bd;
   }
}
