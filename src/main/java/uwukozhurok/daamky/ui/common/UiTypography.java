package uwukozhurok.daamky.ui.common;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.ui.layout.TextMetrics;
import uwukozhurok.daamky.ui.layout.ThemeColors;

public final class UiTypography {
   public static final FontStyle da = new FontStyle(FontFace.UNBOUNDED_800, 18.0F, -0.010000001F, false);
   public static final FontStyle eg = FontStyle.a(FontFace.GOLOS_500, 12.5F);
   public static final FontStyle ac = new FontStyle(FontFace.UNBOUNDED_800, 40.0F, -0.010000001F, false);
   public static final FontStyle dy = new FontStyle(FontFace.UNBOUNDED_800, 26.0F, -0.010000001F, false);
   public static final FontStyle bb = new FontStyle(FontFace.UNBOUNDED_800, 22.0F, -0.010000001F, false);
   public static final FontStyle cn = new FontStyle(FontFace.UNBOUNDED_800, 19.0F, -0.010000001F, false);
   public static final FontStyle n = FontStyle.a(FontFace.GOLOS_700, 16.0F);
   public static final FontStyle bq = FontStyle.a(FontFace.GOLOS_700, 13.5F);
   public static final FontStyle dd = FontStyle.a(FontFace.GOLOS_700, 14.0F);
   public static final FontStyle eq = new FontStyle(FontFace.UNBOUNDED_800, 22.0F, 0.0F, true);
   public static final FontStyle ag = FontStyle.a(FontFace.GOLOS_400, 14.0F);
   public static final FontStyle bk = FontStyle.a(FontFace.GOLOS_400, 13.0F);
   public static final FontStyle cq = FontStyle.a(FontFace.GOLOS_400, 12.0F);
   public static final FontStyle cw = FontStyle.a(FontFace.GOLOS_500, 15.0F);
   public static final FontStyle t = FontStyle.a(FontFace.GOLOS_500, 13.5F);
   public static final FontStyle eo = FontStyle.a(FontFace.GOLOS_700, 12.0F);
   public static final FontStyle dk = new FontStyle(FontFace.GOLOS_700, 11.0F, 0.040000003F, false);
   public static final FontStyle cf = FontStyle.a(FontFace.MONO_700, 12.5F);
   private static final Map/* @Nullable */ l = new HashMap();

   public static void a(Canvas canvas2, Icon icon, float amount, float amount2, float amount3, boolean enabled, float amount4) {
      float amount5 = amount3 * 0.5F;
      if (enabled) {
         canvas2.b(amount - amount5, amount2 - amount5, amount3, amount3, amount5, Canvas.a(ThemeColors.w(128), amount4), amount3 * 0.21999998F / Math.max(0.01F, canvas2.d(1.0F)));
      }

      int value = enabled ? ThemeColors.a(ThemeColors.ws, -1, 0.1F) : -10854802;
      int value2 = enabled ? ThemeColors.z : -13749952;
      canvas2.a(amount, amount2, amount5, Canvas.a(value, amount4), Canvas.a(value2, amount4), 90);
      canvas2.a(amount - amount5 * 0.27999997F, amount2 - amount5 * 0.33999997F, amount5 * 0.42F, Canvas.a(1442840575, amount4), 16777215, 0);
      float amount6 = amount3 * 0.5199999F;
      canvas2.a(icon, amount - amount6 * 0.5F, amount2 - amount6 * 0.5F, amount6, Canvas.a(enabled ? -1 : -858400282, amount4));
   }

   public static float b(Canvas canvas3, float amount7, float amount8, String text, float amount9, float amount10) {
      if (!TextMetrics.a_method38(dk)) {
         return 0.0F;
      }

      float amount11 = (TextMetrics.a(dk, text) + 20.0F) * amount9;
      float amount12 = 22.0F * amount9;
      canvas3.b(amount7, amount8, amount11, amount12, amount12 * 0.5F, Canvas.a(ThemeColors.w(153), amount10), 8.0F);
      canvas3.a(amount7, amount8, amount11, amount12, amount12 * 0.5F, Canvas.a(ThemeColors.ws, amount10), Canvas.a(ThemeColors.z, amount10), 40, false);
      canvas3.a(dk, text, amount7 + 10.0F * amount9, canvas3.a(dk, amount8 + amount12 * 0.5F), Canvas.a(ThemeColors.uy, amount10));
      return amount11;
   }

   public static float c(Canvas canvas4, float amount13, float amount14, String text2, float amount15, float amount16) {
      if (!TextMetrics.a_method38(eo)) {
         return 0.0F;
      }

      float amount17 = (TextMetrics.a(eo, text2) + 22.0F) * amount15;
      float amount18 = 24.0F * amount15;
      canvas4.a(amount13, amount14, amount17, amount18, amount18 * 0.5F, Canvas.a(-1945827828, amount16), Canvas.a(-1945827828, amount16), 0, false);
      canvas4.a(eo, text2, amount13 + 11.0F * amount15, canvas4.a(eo, amount14 + amount18 * 0.5F), Canvas.a(-788999, amount16));
      return amount17;
   }

   public static void a(Canvas canvas5, FeatureCategory featureCategory, float amount19, float amount20, float amount21, boolean enabled2, float amount22) {
      TextureSetup textureSetup = a(featureCategory, amount21 > 96.0F * canvas5.d(1.0F), enabled2);
      if (textureSetup != null) {
         canvas5.a(textureSetup, amount19, amount20, amount21, amount21, 0.0F, Canvas.a(-1, amount22));
      } else {
         canvas5.a(a(featureCategory), amount19 + amount21 * 0.12F, amount20 + amount21 * 0.12F, amount21 * 0.76000005F, Canvas.a(enabled2 ? -1 : ThemeColors.ws, amount22));
      }
   }

   private UiTypography() {
   }

   public static Icon a(Feature feature) {
      return switch (feature.descriptor().f_recovered2) {
         case "drop", "ring" -> Icon.DROP;
         case "sun", "mountain" -> Icon.SUN;
         case "crosshair", "target" -> Icon.CROSSHAIR;
         case "sword" -> Icon.SWORD;
         case "hat", "wings", "paw" -> Icon.HAT;
         case "eye" -> Icon.EYE;
         case "search" -> Icon.SEARCH;
         case "monitor" -> Icon.MONITOR;
         case "home" -> Icon.HOME;
         case "globe" -> Icon.GLOBE;
         case "bars", "gauge" -> Icon.BARS;
         case "spark", "sparkles" -> Icon.SPARK;
         case "grid", "cube" -> Icon.GRID;
         case "user", "hand" -> Icon.USER;
         case "chat" -> Icon.NOTE;
         case "wave" -> Icon.SPEAKER;
         default -> a(feature.descriptor().c);
      };
   }

   public static void a(Canvas canvas6, float amount23, float amount24, float amount25, int value3) {
      canvas6.a(amount23 - amount25 * 0.15999998F, amount24 - amount25, amount25 * 0.32000002F, amount25 * 2.0F, amount25 * 0.15999998F, value3, value3, 0, false);
      canvas6.a(amount23 - amount25, amount24 - amount25 * 0.15999998F, amount25 * 2.0F, amount25 * 0.32000002F, amount25 * 0.15999998F, value3, value3, 0, false);
      canvas6.a(amount23, amount24, amount25 * 0.3F, value3, value3, 0);
   }

   public static List a(FontStyle fontStyle, String text3, float amount26, int value4) {
      ArrayList items = new ArrayList();
      String text4 = "";

      for (String text5 : text3.strip().split(" +")) {
         if (!text5.isEmpty()) {
            String text6 = text4.isEmpty() ? text5 : text4 + " " + text5;
            if (!text4.isEmpty() && TextMetrics.a(fontStyle, text6) > amount26) {
               items.add(text4);
               text4 = text5;
            } else {
               text4 = text6;
            }
         }
      }

      if (!text4.isEmpty()) {
         items.add(text4);
      }

      if (value4 > 0 && items.size() > value4) {
         String text7 = (String)items.get(value4 - 1);

         while (text7.length() > 1 && TextMetrics.a(fontStyle, text7 + "…") > amount26) {
            text7 = text7.substring(0, text7.length() - 1).stripTrailing();
         }

         while (text7.length() > 1 && ",;:—–-".indexOf(text7.charAt(text7.length() - 1)) >= 0) {
            text7 = text7.substring(0, text7.length() - 1).stripTrailing();
         }

         items = new ArrayList(items.subList(0, value4 - 1));
         items.add(text7 + "…");
      }

      return items;
   }

   public static void b(Canvas canvas7, float amount27, float amount28, float amount29, float amount30, float amount31) {
      canvas7.b(amount27, amount28, amount29, amount30, amount30 * 0.5F, Canvas.a(ThemeColors.w(140), amount31), 12.0F);
      canvas7.a(amount27, amount28, amount29, amount30, amount30 * 0.5F, Canvas.a(ThemeColors.a(ThemeColors.ws, ThemeColors.nh, 0.35F), amount31), Canvas.a(ThemeColors.z, amount31), 70, false);
   }

   public static Icon a(FeatureCategory featureCategory2) {
      return switch (featureCategory2) {
         case COMBAT -> Icon.SWORD;
         case MOVEMENT -> Icon.BARS;
         case RENDER -> Icon.GLOBE;
         case PLAYER -> Icon.USER;
         case MISC -> Icon.WINDOW;
         case HVH -> Icon.CROSSHAIR;
         case COSMETICS -> Icon.HAT;
         case SETTINGS -> Icon.GEAR;
      };
   }

   public static @Nullable TextureSetup a(FeatureCategory featureCategory3, boolean enabled3, boolean enabled4) {
      String text8 = featureCategory3.name().toLowerCase(Locale.ROOT) + (enabled4 ? "_white" : "") + (enabled3 ? "_256" : "_64");
      if (l.containsKey(text8)) {
         return (TextureSetup)l.get(text8);
      }

      Identifier identifier = Identifier.fromNamespaceAndPath("qjangle", "textures/gui/menu/section/" + text8 + ".png");
      TextureSetup textureSetup2 = null;
      Minecraft instance = Minecraft.getInstance();
      if (instance.getResourceManager().getResource(identifier).isPresent()) {
         textureSetup2 = TextureSetup.singleTexture(instance.getTextureManager().getTexture(identifier).getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
      }

      l.put(text8, textureSetup2);
      return textureSetup2;
   }

   public static float a(Canvas canvas8, float amount32, float amount33, String text9, float amount34, float amount35) {
      if (!TextMetrics.a_method38(cf)) {
         return 0.0F;
      }

      float amount36 = Math.max(28.0F, TextMetrics.a(cf, text9) + 18.0F) * amount34;
      float amount37 = 26.0F * amount34;
      canvas8.a(amount32, amount33 + 2.0F * amount34, amount36, amount37, 7.0F * amount34, Canvas.a(1711276032, amount35), Canvas.a(1711276032, amount35), 0, false);
      canvas8.a(amount32, amount33, amount36, amount37, 7.0F * amount34, Canvas.a(-11643280, amount35), Canvas.a(-13354416, amount35), 50, false);
      canvas8.a(cf, text9, amount32 + (amount36 - TextMetrics.a(cf, text9) * amount34) * 0.5F, canvas8.a(cf, amount33 + amount37 * 0.5F), Canvas.a(-788999, amount35));
      return amount36;
   }

   public static int bo() {
      return ThemeColors.a(ThemeColors.ua, -788999, 0.35F);
   }
}
