package uwukozhurok.daamky.ui.common;

import net.minecraft.client.gui.render.TextureSetup;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.ui.layout.ThemeColors;

public final class FeatureCardRenderer {
   public static final float ql = 1.5F;

   public static void a(
      Canvas canvas2,
      @Nullable TextureSetup textureSetup,
      @Nullable Feature feature,
      Icon icon,
      float amount,
      float amount2,
      float amount3,
      float amount4,
      float amount5,
      float amount6,
      boolean enabled,
      float amount7
   ) {
      if (!(amount3 <= 1.0F) && !(amount4 <= 1.0F)) {
         if (textureSetup != null) {
            float amount8 = amount3 / amount4;
            float amount9 = 0.0F;
            float amount10 = 0.0F;
            float amount11 = 1.0F;
            float amount12 = 1.0F;
            if (amount8 > 1.5F) {
               float amount13 = 1.5F / amount8;
               amount10 = (1.0F - amount13) * 0.5F;
               amount12 = amount10 + amount13;
            } else {
               float amount14 = amount8 / 1.5F;
               amount9 = (1.0F - amount14) * 0.5F;
               amount11 = amount9 + amount14;
            }

            int value = enabled ? Canvas.a(-1, amount7) : Canvas.a(-8617840, amount7 * 0.85F);
            canvas2.a(textureSetup, amount, amount2, amount3, amount4, amount5, value, amount9, amount10, amount11, amount12, amount6);
         } else {
            int value2 = ThemeColors.a(-16052970, ThemeColors.z, enabled ? 0.42F : 0.12F);
            int value3 = ThemeColors.a(-16316402, ThemeColors.nh, enabled ? 0.15999998F : 0.05F);
            if (amount6 > 0.0F) {
               float amount15 = amount3 * amount6;
               canvas2.a(amount, amount2 + amount5 * 0.3F, amount15, amount4 - amount5 * 0.6F, Canvas.a(value2, 0.0F), Canvas.a(value2, amount7 * 0.9F));
               canvas2.a(amount + amount15 - 1.0F, amount2, amount3 - amount15 + 1.0F, amount4, amount5, Canvas.a(value2, amount7 * 0.9F), Canvas.a(value3, amount7 * 0.9F), 0, false, 144);
            } else {
               canvas2.a(amount, amount2, amount3, amount4, amount5, Canvas.a(value2, amount7 * 0.92F), Canvas.a(value3, amount7 * 0.92F), 30, false);
            }

            float amount16 = amount + amount3 * (amount6 > 0.0F ? 0.62F : 0.5F);
            float amount17 = amount2 + amount4 * 0.5F;
            float amount18 = Math.min(amount4 * 0.62F, amount3 * 0.5F);

            for (int index = 3; index >= 1; index--) {
               float amount19 = amount18 * (0.38000003F + index * 0.2F);
               canvas2.a(amount16 - amount19, amount17 - amount19, amount19 * 2.0F, amount19 * 2.0F, amount19, canvas2.d(1.2F), Canvas.a(ThemeColors.w(enabled ? 64 / index : 24 / index), amount7));
            }

            if (amount6 > 0.0F) {
               float amount20 = amount18 * 0.9F;
               canvas2.a(icon, amount16 - amount20 * 0.5F, amount17 - amount20 * 0.5F, amount20, Canvas.a(ThemeColors.w(enabled ? 89 : 38), amount7));
            } else {
               UiTypography.a(canvas2, icon, amount16, amount17, amount18 * 0.62F, enabled, amount7);
            }
         }
      }
   }

   public static void a(Canvas canvas3, Feature feature2, float amount21, float amount22, float amount23, float amount24, float amount25, float amount26, boolean enabled2, float amount27) {
      a(canvas3, TextureCache.b_method233(feature2), feature2, UiTypography.a(feature2), amount21, amount22, amount23, amount24, amount25, amount26, enabled2, amount27);
   }

   private FeatureCardRenderer() {
   }
}
