package uwukozhurok.daamky.render.canvas;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.render.UiScale;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.font.FontAtlas;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.font.GlyphRasterizer;
import uwukozhurok.daamky.font.FontManager;
import uwukozhurok.daamky.blur.BlurPyramid;
import uwukozhurok.daamky.icons.IconAtlas;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.render.gui.RoundedRectState;
import uwukozhurok.daamky.render.gui.ColoredQuadBatch;
import uwukozhurok.daamky.render.gui.GradientRectState;
import uwukozhurok.daamky.render.gui.RectBatchState;
import uwukozhurok.daamky.render.gui.RingRenderState;
import uwukozhurok.daamky.render.gui.QuadBatchState;
import uwukozhurok.daamky.render.gui.TexturedRectState;
import uwukozhurok.daamky.render.gui.GlassRectState;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.performance.RenderBudget;

public final class Canvas {
   public static final int vs = 16;
   static final float cv = 8.0F;
   public static boolean x = true;
   public static final int mm = 4;
   public static boolean bv = true;
   private final float z;
   private static final long dl = System.nanoTime();
   private final GuiGraphics a_recovered1;
   static final float pg = 1.5F;
   private final float fx;
   public static final int ht = 0;
   private static final float be = 7.0F;
   public static final int df = 5;
   public static final int ld = 1;
   public static final int rx = 128;
   private final Font a_recovered2;
   public static final int mx = 2;
   private final float ti;
   private static final int bw = 8;
   public static final int ij = 32;
   public static final int pf = 64;
   public static float sa = 1.0F;

   public Canvas(GuiGraphics context) {
      this.a_recovered1 = context;
      Minecraft instance = Minecraft.getInstance();
      this.a_recovered2 = instance.font;
      Window window = instance.getWindow();
      this.fx = Math.max(1, window.getGuiScale());
      this.ti = UiScale.a(window.getWidth(), window.getHeight(), 1.0F);
      this.z = this.ti / this.fx;
   }

   public GuiGraphics a_method108() {
      return this.a_recovered1;
   }

   public static float j() {
      Window window2 = Minecraft.getInstance().getWindow();
      return UiScale.a(window2.getWidth(), window2.getHeight(), 1.0F) / Math.max(1, window2.getGuiScale());
   }

   public int r() {
      return this.a_recovered1.guiWidth();
   }

   public int e() {
      return this.a_recovered1.guiHeight();
   }

   public float i() {
      return this.ti;
   }

   public float d(float amount) {
      return amount * this.z;
   }

   public float b(float amount2) {
      return Math.round(amount2 * this.fx) / this.fx;
   }

   public void a(float amount3, float amount4, float amount5, float amount6, float amount7, int value, int value2, int value3, boolean enabled) {
      this.a(amount3, amount4, amount5, amount6, amount7, value, value2, value3, enabled, 0);
   }

   public void a(float amount8, float amount9, float amount10, float amount11, float amount12, int value4, int value5, int value6, boolean enabled2, int value7) {
      value4 = f(value4);
      value5 = f(value5);
      int value8 = (value6 > 0 ? 1 : 0) | (enabled2 ? 2 : 0) | value7 & 240;
      float amount13 = (enabled2 ? 8.0F : 1.5F) * this.z;
      Matrix3x2f matrix3x2f = new Matrix3x2f(this.a_recovered1.pose());
      ScreenRectangle screenRect = new ScreenRectangle(
            (int)Math.floor(amount8 - amount13), (int)Math.floor(amount9 - amount13), (int)Math.ceil(amount10 + 2.0F * amount13) + 1, (int)Math.ceil(amount11 + 2.0F * amount13) + 1
         )
         .transformMaxBounds(matrix3x2f);
      ScreenRectangle screenRect2 = this.a_method109();
      ScreenRectangle screenRect3 = a(screenRect2, screenRect);
      if (screenRect3 != null) {
         this.a(screenRect3, enabled2 ? 1.6F : 1.0F);
         this.a_recovered1
            .guiRenderState
            .submitGuiElement(
               new RoundedRectState(ModRenderPipelines.v, TextureSetup.noTexture(), matrix3x2f, amount8, amount9, amount10, amount11, amount12, 1.0F / this.z, value4, value5, value8, value6, amount13, screenRect2, screenRect3)
            );
      }
   }

   public void b(float amount14, float amount15, float amount16, float amount17, float amount18, int value9, float amount19) {
      value9 = f(value9);
      float amount20 = ThemeColors.mb;
      if (!(amount20 <= 0.01F) && value9 >>> 24 != 0) {
         int value10 = a(value9, Math.min(1.0F, amount20));
         float amount21 = Math.max(1.0F, Math.min(31.0F, amount19 * (0.6F + 0.4F * Math.min(1.5F, amount20))));
         float amount22 = amount21 * 3.4F * this.z;
         int value11 = Math.max(1, Math.min(127, Math.round(amount21 * 4.0F)));
         Matrix3x2f matrix3x2f2 = new Matrix3x2f(this.a_recovered1.pose());
         ScreenRectangle screenRect4 = new ScreenRectangle(
               (int)Math.floor(amount14 - amount22), (int)Math.floor(amount15 - amount22), (int)Math.ceil(amount16 + 2.0F * amount22) + 1, (int)Math.ceil(amount17 + 2.0F * amount22) + 1
            )
            .transformMaxBounds(matrix3x2f2);
         ScreenRectangle screenRect5 = this.a_method109();
         ScreenRectangle screenRect6 = a(screenRect5, screenRect4);
         if (screenRect6 != null) {
            this.a(screenRect6, 1.2F);
            this.a_recovered1
               .guiRenderState
               .submitGuiElement(
                  new RoundedRectState(ModRenderPipelines.v, TextureSetup.noTexture(), matrix3x2f2, amount14, amount15, amount16, amount17, amount18, 1.0F / this.z, value10, value10, 12, value11, amount22, screenRect5, screenRect6)
               );
         }
      }
   }

   public void a(float amount23, float amount24, float amount25, int value12, int value13, int value14) {
      this.a(amount23 - amount25, amount24 - amount25, 2.0F * amount25, 2.0F * amount25, amount25, value12, value13, value14, false);
   }

   public void a(float amount26, float amount27, float amount28, float amount29, float amount30, float amount31, int value15) {
      value15 = f(value15);
      float amount32 = 1.5F * this.z;
      int value16 = Math.max(1, Math.min(127, Math.round(amount31 / this.z * 16.0F)));
      Matrix3x2f matrix3x2f3 = new Matrix3x2f(this.a_recovered1.pose());
      ScreenRectangle screenRect7 = new ScreenRectangle(
            (int)Math.floor(amount26 - amount32), (int)Math.floor(amount27 - amount32), (int)Math.ceil(amount28 + 2.0F * amount32) + 1, (int)Math.ceil(amount29 + 2.0F * amount32) + 1
         )
         .transformMaxBounds(matrix3x2f3);
      ScreenRectangle screenRect8 = this.a_method109();
      ScreenRectangle screenRect9 = a(screenRect8, screenRect7);
      if (screenRect9 != null) {
         this.a(screenRect9, 1.0F);
         this.a_recovered1
            .guiRenderState
            .submitGuiElement(
               new RoundedRectState(ModRenderPipelines.v, TextureSetup.noTexture(), matrix3x2f3, amount26, amount27, amount28, amount29, amount30, 1.0F / this.z, value15, value15, 4, value16, amount32, screenRect8, screenRect9)
            );
      }
   }

   public void a(float amount33, float amount34, float amount35, float amount36, float amount37, GlassStyle glassStyle, float amount38) {
      this.b(amount33, amount34, amount35, amount36, amount37, glassStyle, amount38, 0);
   }

   public void c(float amount39, float amount40, float amount41, float amount42, float amount43) {
      int value17 = ThemeColors.db;
      if (value17 != 0 && !(sa < 0.05F) && !(amount41 < 2.0F * this.z) && !(amount42 < 2.0F * this.z)) {
         this.a(amount39, amount40, amount41, amount42, amount43, 2.0F * this.z, value17);
      }
   }

   public void b(float amount44, float amount45, float amount46, float amount47, float amount48, GlassStyle glassStyle2, float amount49, int value18) {
      amount49 *= sa;
      this.a(amount44, amount45, amount46, amount47, amount48, glassStyle2, amount49, value18);
      if (amount49 > 0.4F) {
         this.c(amount44, amount45, amount46, amount47, amount48);
      }
   }

   private void a(float amount50, float amount51, float amount52, float amount53, float amount54, GlassStyle glassStyle3, float amount55, int value19) {
      TextureSetup textureSetup = BlurPyramid.a_recovered3.c();
      if (textureSetup == null) {
         this.a(
            amount50,
            amount51,
            amount52,
            amount53,
            amount54,
            a(glassStyle3.fallbackTop(), amount55),
            a(glassStyle3.fallbackBottom(), amount55),
            Math.round(glassStyle3.rim() * amount55),
            glassStyle3.shadow() > 0.0F,
            value19
         );
      } else {
         RenderBudget.j(RenderBudget.np);
         float amount56 = (glassStyle3.shadow() > 0.0F ? 8.0F : 1.5F) * this.z;
         Matrix3x2f matrix3x2f4 = new Matrix3x2f(this.a_recovered1.pose());
         ScreenRectangle screenRect10 = new ScreenRectangle(
               (int)Math.floor(amount50 - amount56), (int)Math.floor(amount51 - amount56), (int)Math.ceil(amount52 + 2.0F * amount56) + 1, (int)Math.ceil(amount53 + 2.0F * amount56) + 1
            )
            .transformMaxBounds(matrix3x2f4);
         ScreenRectangle screenRect11 = this.a_method109();
         ScreenRectangle screenRect12 = a(screenRect11, screenRect10);
         if (screenRect12 != null) {
            this.a(screenRect12, 6.0F);
            this.a_recovered1
               .guiRenderState
               .submitGuiElement(
                  new GradientRectState(
                     ModRenderPipelines.y,
                     textureSetup,
                     matrix3x2f4,
                     amount50,
                     amount51,
                     amount52,
                     amount53,
                     amount54,
                     1.0F / this.z,
                     glassStyle3 == GlassStyle.b ? ThemeColors.ye : glassStyle3.tint(),
                     (glassStyle3.rim() > 0 ? 1 : 0) | (glassStyle3 == GlassStyle.b && x ? 8 : 0) | value19 & 240,
                     glassStyle3.rim(),
                     amount56,
                     amount55,
                     glassStyle3.shadow(),
                     bv ? glassStyle3.refraction() : 0.0F,
                     ad(),
                     screenRect11,
                     screenRect12
                  )
               );
         }
      }
   }

   public static float ad() {
      return (float)((System.nanoTime() - dl) / 1.0E9 % 600.0);
   }

   public void c(float amount57, float amount58, float amount59, float amount60, float amount61, int value20, float amount62) {
      this.a(amount57, amount58, amount59, amount60, amount61, value20, amount62);
      if (value20 != 4) {
         this.c(amount57, amount58, amount59, amount60, amount61);
      }
   }

   private void a(float amount63, float amount64, float amount65, float amount66, float amount67, int value21, float amount68) {
      TextureSetup textureSetup2 = BlurPyramid.a_recovered3.c();
      if (textureSetup2 == null) {
         if (value21 == 0) {
            this.a(amount63, amount64, amount65, amount66, amount67, -267382240, -133690862, 40, true);
         } else {
            this.a(amount63, amount64, amount65, amount66, amount67, 587202559, 285212671, 40, false);
         }
      } else {
         RenderBudget.j(RenderBudget.np);
         float amount69 = (value21 == 0 ? 30.0F : 18.0F) * this.z;
         Matrix3x2f matrix3x2f5 = new Matrix3x2f(this.a_recovered1.pose());
         ScreenRectangle screenRect13 = new ScreenRectangle(
               (int)Math.floor(amount63 - amount69), (int)Math.floor(amount64 - amount69), (int)Math.ceil(amount65 + 2.0F * amount69) + 1, (int)Math.ceil(amount66 + 2.0F * amount69) + 1
            )
            .transformMaxBounds(matrix3x2f5);
         ScreenRectangle screenRect14 = this.a_method109();
         ScreenRectangle screenRect15 = a(screenRect14, screenRect13);
         if (screenRect15 != null) {
            this.a(screenRect15, value21 == 0 ? 8.0F : 2.0F);
            this.a_recovered1
               .guiRenderState
               .submitGuiElement(
                  new TexturedRectState(ModRenderPipelines.k, textureSetup2, matrix3x2f5, amount63, amount64, amount65, amount66, amount67, 1.0F / this.z, ThemeColors.nh, value21, amount69, sa, amount68, 0.0F, ad(), screenRect14, screenRect15)
               );
         }
      }
   }

   public void d(float amount70, boolean enabled3) {
      TextureSetup textureSetup3 = BlurPyramid.a_recovered3.c();
      if (textureSetup3 != null && !(amount70 <= 0.01F)) {
         RenderBudget.j(RenderBudget.np);
         float amount71 = this.r();
         float amount72 = this.e();
         Matrix3x2f matrix3x2f6 = new Matrix3x2f(this.a_recovered1.pose());
         ScreenRectangle screenRect16 = new ScreenRectangle(0, 0, (int)Math.ceil(amount71) + 1, (int)Math.ceil(amount72) + 1).transformMaxBounds(matrix3x2f6);
         ScreenRectangle screenRect17 = this.a_method109();
         ScreenRectangle screenRect18 = a(screenRect17, screenRect16);
         if (screenRect18 != null) {
            this.a(screenRect18, 2.0F);
            this.a_recovered1
               .guiRenderState
               .submitGuiElement(
                  new TexturedRectState(
                     ModRenderPipelines.k, textureSetup3, matrix3x2f6, 0.0F, 0.0F, amount71, amount72, 0.0F, 1.0F / this.z, ThemeColors.nh, 4, 0.0F, amount70, enabled3 ? 1.0F : 0.0F, 0.0F, ad(), screenRect17, screenRect18
                  )
               );
         }
      }
   }

   public void d(float amount73, float amount74, float amount75, float amount76, float amount77) {
      TextureSetup textureSetup4 = BlurPyramid.a_recovered3.c();
      if (textureSetup4 != null && !(amount77 <= 0.01F)) {
         RenderBudget.j(RenderBudget.np);
         float amount78 = this.r();
         float amount79 = this.e();
         float amount80 = Math.max(amount73, amount78 - amount73) + 2.0F;
         float amount81 = Math.max(amount74, amount79 - amount74) + 2.0F;
         Matrix3x2f matrix3x2f7 = new Matrix3x2f(this.a_recovered1.pose());
         ScreenRectangle screenRect19 = new ScreenRectangle(0, 0, (int)Math.ceil(amount78) + 1, (int)Math.ceil(amount79) + 1).transformMaxBounds(matrix3x2f7);
         ScreenRectangle screenRect20 = this.a_method109();
         ScreenRectangle screenRect21 = a(screenRect20, screenRect19);
         if (screenRect21 != null) {
            this.a(screenRect21, 2.0F);
            this.a_recovered1
               .guiRenderState
               .submitGuiElement(
                  new TexturedRectState(
                     ModRenderPipelines.k,
                     textureSetup4,
                     matrix3x2f7,
                     amount73 - amount80,
                     amount74 - amount81,
                     2.0F * amount80,
                     2.0F * amount81,
                     0.0F,
                     1.0F / this.z,
                     ThemeColors.nh,
                     5,
                     0.0F,
                     amount77,
                     Math.min(1.0F, amount76 / amount81),
                     Math.min(1.0F, amount75 / amount80),
                     ad(),
                     screenRect20,
                     screenRect21
                  )
               );
         }
      }
   }

   public void a(float amount82, float amount83, float amount84, float amount85, int value22, float amount86, float amount87, float amount88) {
      amount88 *= sa;
      TextureSetup textureSetup5 = BlurPyramid.a_recovered3.c();
      if (textureSetup5 != null) {
         float amount89 = 18.0F * this.z;
         Matrix3x2f matrix3x2f8 = new Matrix3x2f(this.a_recovered1.pose());
         float amount90 = amount82 - amount84;
         float amount91 = amount83 - amount85;
         float amount92 = 2.0F * amount84;
         float amount93 = 2.0F * amount85;
         ScreenRectangle screenRect22 = new ScreenRectangle(
               (int)Math.floor(amount90 - amount89),
               (int)Math.floor(amount91 - amount89),
               (int)Math.ceil(amount92 + 2.0F * amount89) + 1,
               (int)Math.ceil(amount93 + 2.0F * amount89) + 1
            )
            .transformMaxBounds(matrix3x2f8);
         ScreenRectangle screenRect23 = this.a_method109();
         ScreenRectangle screenRect24 = a(screenRect23, screenRect22);
         if (screenRect24 != null) {
            this.a(screenRect24, 1.0F);
            int value23 = 3 | (value22 == 1 ? 8 : (value22 == 2 ? 16 : 0));
            this.a_recovered1
               .guiRenderState
               .submitGuiElement(
                  new TexturedRectState(
                     ModRenderPipelines.k,
                     textureSetup5,
                     matrix3x2f8,
                     amount90,
                     amount91,
                     amount92,
                     amount93,
                     0.0F,
                     1.0F / this.z,
                     ThemeColors.nh,
                     value23,
                     amount89,
                     amount88,
                     amount86 / 4.0F,
                     amount87 - (float)Math.floor(amount87),
                     ad(),
                     screenRect23,
                     screenRect24
                  )
               );
         }
      }
   }

   public void a(float[] values, int[] values2, int value24, float amount94) {
      if (value24 > 0) {
         float amount95 = Float.MAX_VALUE;
         float amount96 = Float.MAX_VALUE;
         float amount97 = -Float.MAX_VALUE;
         float amount98 = -Float.MAX_VALUE;

         for (int index = 0; index < value24; index++) {
            int value25 = index * 4;
            amount95 = Math.min(amount95, values[value25]);
            amount96 = Math.min(amount96, values[value25 + 1]);
            amount97 = Math.max(amount97, values[value25] + values[value25 + 2]);
            amount98 = Math.max(amount98, values[value25 + 1] + values[value25 + 3]);
         }

         float amount99 = 1.5F * this.z;
         Matrix3x2f matrix3x2f9 = new Matrix3x2f(this.a_recovered1.pose());
         ScreenRectangle screenRect25 = new ScreenRectangle(
               (int)Math.floor(amount95 - amount99),
               (int)Math.floor(amount96 - amount99),
               (int)Math.ceil(amount97 - amount95 + 2.0F * amount99) + 1,
               (int)Math.ceil(amount98 - amount96 + 2.0F * amount99) + 1
            )
            .transformMaxBounds(matrix3x2f9);
         ScreenRectangle screenRect26 = this.a_method109();
         ScreenRectangle screenRect27 = a(screenRect26, screenRect25);
         if (screenRect27 != null) {
            this.a(screenRect27, 0.4F);
            this.a_recovered1
               .guiRenderState
               .submitGuiElement(new RectBatchState(ModRenderPipelines.v, TextureSetup.noTexture(), matrix3x2f9, values, values2, value24, 1.0F / this.z, amount94, amount99, screenRect26, screenRect27));
         }
      }
   }

   public void a(Identifier identifier, float amount100, float amount101, float amount102, int value26) {
      value26 = f(value26);
      this.a_recovered1.pose().pushMatrix();

      try {
         this.a_recovered1.pose().translate(this.b(amount100), this.b(amount101));
         this.a_recovered1.pose().scale(amount102 / 18.0F);
         this.a_recovered1.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, 0, 0, 18, 18, value26);
      } finally {
         this.a_recovered1.pose().popMatrix();
      }
   }

   public void a(float amount103, float amount104, float amount105, float amount106, float amount107, int value27) {
      value27 = f(value27);
      if (!(amount107 <= 0.0F) && !(amount105 <= 0.0F) && value27 >>> 24 != 0) {
         float amount108 = 1.5F * this.z;
         float amount109 = amount105 + amount108;
         Matrix3x2f matrix3x2f10 = new Matrix3x2f(this.a_recovered1.pose());
         ScreenRectangle screenRect28 = new ScreenRectangle(
               (int)Math.floor(amount103 - amount109), (int)Math.floor(amount104 - amount109), (int)Math.ceil(2.0F * amount109) + 1, (int)Math.ceil(2.0F * amount109) + 1
            )
            .transformMaxBounds(matrix3x2f10);
         ScreenRectangle screenRect29 = this.a_method109();
         ScreenRectangle screenRect30 = a(screenRect29, screenRect28);
         if (screenRect30 != null) {
            this.a(screenRect30, 0.5F);
            this.a_recovered1
               .guiRenderState
               .submitGuiElement(
                  new RingRenderState(ModRenderPipelines.v, TextureSetup.noTexture(), matrix3x2f10, amount103, amount104, amount105, amount106, Math.min(1.0F, amount107), 1.0F / this.z, value27, amount108, screenRect29, screenRect30)
               );
         }
      }
   }

   public float b(FontStyle fontStyle, String text) {
      return this.a(fontStyle, text, 0.0F, 0.0F, 0, false);
   }

   private float a(String text2, float amount110, float amount111, float amount112, float amount113, int value28, boolean enabled4) {
      float amount114 = amount113 * amount112 / 7.0F;
      if (enabled4) {
         this.a_recovered1.pose().pushMatrix();

         try {
            this.a_recovered1.pose().translate(amount110, amount111 - 7.0F * amount114);
            this.a_recovered1.pose().scale(amount114, amount114);
            this.a_recovered1.drawString(this.a_recovered2, text2, 0, 0, value28, false);
         } finally {
            this.a_recovered1.pose().popMatrix();
         }
      }

      return this.a_recovered2.width(text2) * amount114;
   }

   public void bm() {
      this.a_recovered1.disableScissor();
   }

   private static @Nullable ScreenRectangle a(@Nullable ScreenRectangle screenRect31, ScreenRectangle screenRect32) {
      return screenRect31 == null ? screenRect32 : screenRect31.intersection(screenRect32);
   }

   public static int a(int value29, float amount115) {
      int value30 = Math.round((value29 >>> 24) * Math.max(0.0F, Math.min(1.0F, amount115)));
      return value30 << 24 | value29 & 16777215;
   }

   public void b(float amount116, float amount117, float amount118, float amount119) {
      this.a_recovered1.enableScissor((int)Math.floor(amount116), (int)Math.floor(amount117), (int)Math.ceil(amount116 + amount118), (int)Math.ceil(amount117 + amount119));
   }

   public void a(ItemStack itemStack, float amount120, float amount121, float amount122) {
      if (itemStack != null && !itemStack.isEmpty()) {
         this.a_recovered1.pose().pushMatrix();

         try {
            this.a_recovered1.pose().translate(this.b(amount120), this.b(amount121));
            this.a_recovered1.pose().scale(amount122 / 16.0F);
            this.a_recovered1.renderItem(itemStack, 0, 0);
         } finally {
            this.a_recovered1.pose().popMatrix();
         }
      }
   }

   public float a(FontStyle fontStyle2, float amount123) {
      FontAtlas fontAtlas = FontManager.b(fontStyle2.face());
      return this.b(amount123 + (fontAtlas != null ? fontAtlas.mz : 0.7F) * this.d(fontStyle2.size()) * 0.5F);
   }

   public void a(float amount124, float amount125, float amount126, float amount127, int value31, int value32) {
      value31 = f(value31);
      value32 = f(value32);
      this.a_recovered1.pose().pushMatrix();

      try {
         this.a_recovered1.pose().translate(amount124 + amount126 / 2.0F, amount125 + amount127 / 2.0F);
         this.a_recovered1.pose().rotate(-1.5707963F);
         this.a(-amount127 / 2.0F, -amount126 / 2.0F, amount127, amount126, 0.0F, value31, value32, 0, false);
      } finally {
         this.a_recovered1.pose().popMatrix();
      }
   }

   public void a(TextureSetup textureSetup6, float amount128, float amount129, float amount130, float amount131, float amount132, int value33) {
      this.a(textureSetup6, amount128, amount129, amount130, amount131, amount132, value33, 0.0F, 0.0F, 1.0F, 1.0F);
   }

   private void a(ScreenRectangle screenRect33, float amount133) {
      if (RenderBudget.cq()) {
         RenderBudget.l((float)screenRect33.width() * screenRect33.height() * this.fx * this.fx * amount133);
      }
   }

   public float a(FontStyle fontStyle3, String text3, float amount134, float amount135, int value34) {
      value34 = f(value34);
      float amount136 = this.b(amount134);
      return amount136 + this.a(fontStyle3, text3, amount136, this.b(amount135), value34, true);
   }

   private float a(FontStyle fontStyle4, String text4, float amount137, float amount138, int value35, boolean enabled5) {
      float amount139 = this.d(fontStyle4.size());
      FontAtlas fontAtlas2 = FontManager.b(fontStyle4.face());
      if (fontAtlas2 == null) {
         return this.a(text4, amount137, amount138, amount139, 0.7F, value35, enabled5);
      }

      float amount140 = amount137;
      float amount141 = fontStyle4.tracking() * amount139;
      float[] values3 = enabled5 ? new float[text4.length() * 8] : null;
      int value36 = 0;
      int value37 = -1;
      boolean enabled6 = false;
      int value38 = 0;

      while (value38 < text4.length()) {
         int value39 = text4.codePointAt(value38);
         value38 += Character.charCount(value39);
         enabled6 = true;
         GlyphRasterizer.Data2 data2 = fontAtlas2.a(value39);
         if (data2 == null) {
            if (Character.isSpaceChar(value39)) {
               amount140 += (value39 == 8239 ? 0.5F : 1.0F) * fontAtlas2.nh * amount139 + amount141;
            } else {
               if (enabled5 && value36 > 0) {
                  this.a(fontAtlas2, values3, value36, value35);
                  values3 = new float[text4.length() * 8];
                  value36 = 0;
               }

               amount140 += this.a(new String(Character.toChars(value39)), amount140, amount138, amount139, fontAtlas2.mz, value35, enabled5) + amount141;
            }

            value37 = -1;
         } else {
            if (value37 >= 0) {
               amount140 += fontAtlas2.a(value37, data2.glyphId()) * amount139;
            }

            float amount142 = data2.advance();
            float amount143 = 0.0F;
            if (fontStyle4.tabular() && value39 >= 48 && value39 <= 57) {
               amount143 = (fontAtlas2.fp - amount142) * 0.5F;
               amount142 = fontAtlas2.fp;
            }

            if (enabled5 && data2.visible()) {
               int value40 = value36++ * 8;
               values3[value40] = amount140 + (data2.x0() + amount143) * amount139;
               values3[value40 + 1] = amount138 + data2.y0() * amount139;
               values3[value40 + 2] = amount140 + (data2.x1() + amount143) * amount139;
               values3[value40 + 3] = amount138 + data2.y1() * amount139;
               values3[value40 + 4] = data2.u0();
               values3[value40 + 5] = data2.v0();
               values3[value40 + 6] = data2.u1();
               values3[value40 + 7] = data2.v1();
            }

            amount140 += amount142 * amount139 + amount141;
            value37 = data2.glyphId();
         }
      }

      if (enabled5 && value36 > 0) {
         this.a(fontAtlas2, values3, value36, value35);
      }

      return amount140 - amount137 - (enabled6 ? amount141 : 0.0F);
   }

   public void a(Icon icon, float amount144, float amount145, float amount146, int value41) {
      value41 = f(value41);
      IconAtlas iconAtlas = IconAtlas.a();
      float amount147 = amount146 * 4.0F / 24.0F;
      float[] values4 = new float[]{amount144 - amount147, amount145 - amount147, amount144 + amount146 + amount147, amount145 + amount146 + amount147, iconAtlas.a(icon), iconAtlas.d(icon), iconAtlas.c(icon), iconAtlas.b(icon)};
      Matrix3x2f matrix3x2f11 = new Matrix3x2f(this.a_recovered1.pose());
      ScreenRectangle screenRect34 = new ScreenRectangle(
            (int)Math.floor(amount144 - amount147), (int)Math.floor(amount145 - amount147), (int)Math.ceil(amount146 + 2.0F * amount147) + 2, (int)Math.ceil(amount146 + 2.0F * amount147) + 2
         )
         .transformMaxBounds(matrix3x2f11);
      ScreenRectangle screenRect35 = this.a_method109();
      ScreenRectangle screenRect36 = a(screenRect35, screenRect34);
      if (screenRect36 != null) {
         this.a(screenRect36, 0.6F);
         this.a_recovered1.guiRenderState.submitGuiElement(new QuadBatchState(ModRenderPipelines.j, iconAtlas.b(), matrix3x2f11, values4, 1, value41, screenRect35, screenRect36));
      }
   }

   public void a(
      TextureSetup textureSetup7, float amount148, float amount149, float amount150, float amount151, float amount152, int value42, float amount153, float amount154, float amount155, float amount156, float amount157
   ) {
      value42 = f(value42);
      Matrix3x2f matrix3x2f12 = new Matrix3x2f(this.a_recovered1.pose());
      ScreenRectangle screenRect37 = new ScreenRectangle((int)Math.floor(amount148), (int)Math.floor(amount149), (int)Math.ceil(amount150) + 2, (int)Math.ceil(amount151) + 2)
         .transformMaxBounds(matrix3x2f12);
      ScreenRectangle screenRect38 = this.a_method109();
      ScreenRectangle screenRect39 = a(screenRect38, screenRect37);
      if (screenRect39 != null) {
         this.a(screenRect39, 0.8F);
         this.a_recovered1
            .guiRenderState
            .submitGuiElement(
               new GlassRectState(
                  ModRenderPipelines.h,
                  textureSetup7,
                  matrix3x2f12,
                  amount148,
                  amount149,
                  amount150,
                  amount151,
                  amount152,
                  value42,
                  amount153,
                  amount154,
                  amount155,
                  amount156,
                  Math.round(Math.max(0.0F, Math.min(1.0F, amount157)) * 1000.0F),
                  screenRect38,
                  screenRect39
               )
            );
      }
   }

   public float a(float amount158, int value43) {
      float amount159 = amount158 * this.fx;
      float amount160 = Math.max(1.0F, Math.round(amount159 / value43));
      return amount160 * value43 / this.fx;
   }

   public float a(FontStyle fontStyle5, String text5, float amount161, float amount162, float amount163, float amount164, float amount165) {
      amount163 *= sa;
      FontAtlas fontAtlas3 = FontManager.b(fontStyle5.face());
      if (fontAtlas3 != null && !(amount163 <= 0.003F)) {
         float amount166 = this.d(fontStyle5.size());
         float amount167 = fontStyle5.tracking() * amount166;
         float amount168 = this.b(amount161);
         float amount169 = this.b(amount162);
         float[] values5 = new float[text5.length() * 8];
         int value44 = 0;
         int value45 = -1;
         float amount170 = amount168;
         int value46 = 0;

         while (value46 < text5.length()) {
            int value47 = text5.codePointAt(value46);
            value46 += Character.charCount(value47);
            GlyphRasterizer.Data2 data22 = fontAtlas3.a(value47);
            if (data22 == null) {
               amount170 += fontAtlas3.nh * amount166 + amount167;
               value45 = -1;
            } else {
               if (value45 >= 0) {
                  amount170 += fontAtlas3.a(value45, data22.glyphId()) * amount166;
               }

               if (data22.visible()) {
                  int value48 = value44++ * 8;
                  values5[value48] = amount170 + data22.x0() * amount166;
                  values5[value48 + 1] = amount169 + data22.y0() * amount166;
                  values5[value48 + 2] = amount170 + data22.x1() * amount166;
                  values5[value48 + 3] = amount169 + data22.y1() * amount166;
                  values5[value48 + 4] = data22.u0();
                  values5[value48 + 5] = data22.v0();
                  values5[value48 + 6] = data22.u1();
                  values5[value48 + 7] = data22.v1();
               }

               amount170 += data22.advance() * amount166 + amount167;
               value45 = data22.glyphId();
            }
         }

         float amount171 = amount170 - amount168 - (text5.isEmpty() ? 0.0F : amount167);
         if (value44 == 0) {
            return amount171;
         }

         float amount172 = Float.MAX_VALUE;
         float amount173 = Float.MAX_VALUE;
         float amount174 = -Float.MAX_VALUE;
         float amount175 = -Float.MAX_VALUE;
         int value49 = 0;

         for (int index2 = 0; value49 < value44; index2 += 8) {
            amount172 = Math.min(amount172, values5[index2]);
            amount173 = Math.min(amount173, values5[index2 + 1]);
            amount174 = Math.max(amount174, values5[index2 + 2]);
            amount175 = Math.max(amount175, values5[index2 + 3]);
            value49++;
         }

         Matrix3x2f matrix3x2f13 = new Matrix3x2f(this.a_recovered1.pose());
         ScreenRectangle screenRect40 = new ScreenRectangle((int)Math.floor(amount172), (int)Math.floor(amount173), (int)Math.ceil(amount174 - amount172) + 2, (int)Math.ceil(amount175 - amount173) + 2)
            .transformMaxBounds(matrix3x2f13);
         int value50 = Math.round(Math.max(0.0F, Math.min(1.0F, amount163)) * 255.0F);
         float amount176 = amount169 - fontAtlas3.mz * amount166;
         ScreenRectangle screenRect41 = this.a_method109();
         ScreenRectangle screenRect42 = a(screenRect41, screenRect40);
         if (screenRect42 == null) {
            return amount171;
         }

         this.a(screenRect42, 2.0F);
         this.a_recovered1
            .guiRenderState
            .submitGuiElement(
               new ColoredQuadBatch(
                  ModRenderPipelines.i,
                  fontAtlas3.a(),
                  matrix3x2f13,
                  values5,
                  value44,
                  value50 << 24 | 16777215,
                  amount168,
                  amount176,
                  Math.max(amount171, 0.001F),
                  fontAtlas3.mz * amount166,
                  amount164,
                  amount165,
                  screenRect41,
                  screenRect42
               )
            );
         return amount171;
      } else {
         return 0.0F;
      }
   }

   private void a(FontAtlas fontAtlas4, float[] values6, int value51, int value52) {
      float amount177 = Float.MAX_VALUE;
      float amount178 = Float.MAX_VALUE;
      float amount179 = -Float.MAX_VALUE;
      float amount180 = -Float.MAX_VALUE;
      int value53 = 0;

      for (int index3 = 0; value53 < value51; index3 += 8) {
         amount177 = Math.min(amount177, values6[index3]);
         amount178 = Math.min(amount178, values6[index3 + 1]);
         amount179 = Math.max(amount179, values6[index3 + 2]);
         amount180 = Math.max(amount180, values6[index3 + 3]);
         value53++;
      }

      Matrix3x2f matrix3x2f14 = new Matrix3x2f(this.a_recovered1.pose());
      ScreenRectangle screenRect43 = new ScreenRectangle((int)Math.floor(amount177), (int)Math.floor(amount178), (int)Math.ceil(amount179 - amount177) + 2, (int)Math.ceil(amount180 - amount178) + 2)
         .transformMaxBounds(matrix3x2f14);
      ScreenRectangle screenRect44 = this.a_method109();
      ScreenRectangle screenRect45 = a(screenRect44, screenRect43);
      if (screenRect45 != null) {
         this.a(screenRect45, 0.6F);
         this.a_recovered1.guiRenderState.submitGuiElement(new QuadBatchState(ModRenderPipelines.j, fontAtlas4.a(), matrix3x2f14, values6, value51, value52, screenRect44, screenRect45));
      }
   }

   public void a(TextureSetup textureSetup8, float amount181, float amount182, float amount183, float amount184, float amount185, int value54, float amount186, float amount187, float amount188, float amount189) {
      this.a(textureSetup8, amount181, amount182, amount183, amount184, amount185, value54, amount186, amount187, amount188, amount189, 0.0F);
   }

   private static int f(int value55) {
      return sa >= 0.999F ? value55 : a(value55, sa);
   }

   private @Nullable ScreenRectangle a_method109() {
      return this.a_recovered1.scissorStack.peek();
   }
}
