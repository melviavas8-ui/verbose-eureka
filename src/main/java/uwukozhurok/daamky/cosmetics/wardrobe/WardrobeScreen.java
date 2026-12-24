package uwukozhurok.daamky.cosmetics.wardrobe;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.menu.TextInput;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.render.world.EffectRenderLayers;
import uwukozhurok.daamky.render.world.EffectGeometry;
import uwukozhurok.daamky.cosmetics.AccessoriesFeature;
import uwukozhurok.daamky.cosmetics.ModelsFeature;
import uwukozhurok.daamky.cosmetics.WingsFeature;
import uwukozhurok.daamky.cosmetics.CosmeticRenderer;
import uwukozhurok.daamky.cosmetics.SwordsFeature;
import uwukozhurok.daamky.cosmetics.HatFeature;
import uwukozhurok.daamky.cosmetics.SkinFeature;
import uwukozhurok.daamky.cosmetics.PetsFeature;
import uwukozhurok.daamky.render.model.WorldModelRenderer;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.Setting;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.geometry.ColorProvider;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.loader.NarratorDuck;
import uwukozhurok.daamky.loader.gui.QjanglePictureState;
import uwukozhurok.daamky.ui.navigation.ScreenRouter;
import uwukozhurok.daamky.performance.CpuTimer;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.menu.CharacterPreview;

public final class WardrobeScreen extends Screen {
   private static final FontStyle ah = new FontStyle(FontFace.MONO_500, 11.0F, 0.18F, false);
   private static final FontStyle ce = new FontStyle(FontFace.UNBOUNDED_800, 28.0F, -0.010000001F, false);
   private static final FontStyle ae = FontStyle.a(FontFace.GOLOS_400, 12.5F);
   private static final FontStyle dv = new FontStyle(FontFace.MONO_500, 11.0F, 0.040000003F, true);
   private static final FontStyle aw = new FontStyle(FontFace.UNBOUNDED_800, 12.5F, 0.05F, false);
   private static final FontStyle ar = new FontStyle(FontFace.UNBOUNDED_800, 15.5F, 0.03F, false);
   private static final FontStyle cj_recovered1 = new FontStyle(FontFace.MONO_500, 11.0F, 0.0F, true);
   private static final FontStyle bf = new FontStyle(FontFace.UNBOUNDED_800, 20.0F, -0.0049999994F, false);
   private static final FontStyle cv = new FontStyle(FontFace.UNBOUNDED_800, 15.0F, 0.0F, false);
   private static final FontStyle l = FontStyle.a(FontFace.GOLOS_500, 13.0F);
   private static final FontStyle dc = new FontStyle(FontFace.MONO_500, 11.0F, 0.08F, true);
   private static final FontStyle ak = FontStyle.a(FontFace.GOLOS_500, 12.5F);
   private static final FontStyle bh = FontStyle.a(FontFace.GOLOS_400, 12.0F);
   private static final FontStyle br = FontStyle.a(FontFace.GOLOS_500, 13.5F);
   private static final int hy = 0;
   private static final int ms = 1;
   private static final int sw = 2;
   private static final int bk = 3;
   private static final int xu = 4;
   private static final int lm = 5;
   private static final int bm = 6;
   private static final int xj = 7;
   private static final int rr = 8;
   private static final int vd = 9;
   private static final WardrobeScreen.Data[] a_recovered1 = new WardrobeScreen.Data[]{
      new WardrobeScreen.Data("cosmetic.hat", "cosmetic.hat.style", "cosmetic.hat.color", "qjangle.wardrobe.slot.hat"),
      new WardrobeScreen.Data("cosmetic.wings", "cosmetic.wings.style", "cosmetic.wings.color", "qjangle.wardrobe.slot.wings"),
      new WardrobeScreen.Data("cosmetic.pets", "cosmetic.pets.form", "cosmetic.pets.color", "qjangle.wardrobe.slot.pets"),
      new WardrobeScreen.Data("cosmetic.swords", "cosmetic.swords.style", "cosmetic.swords.color", "qjangle.wardrobe.slot.swords"),
      new WardrobeScreen.Data("cosmetic.accessories", "cosmetic.accessories.face", "cosmetic.accessories.color", "qjangle.wardrobe.slot.face"),
      new WardrobeScreen.Data("cosmetic.accessories", "cosmetic.accessories.back", "cosmetic.accessories.color", "qjangle.wardrobe.slot.back"),
      new WardrobeScreen.Data("cosmetic.accessories", "cosmetic.accessories.hands", "cosmetic.accessories.color", "qjangle.wardrobe.slot.hands"),
      new WardrobeScreen.Data("cosmetic.accessories", "cosmetic.accessories.feet", "cosmetic.accessories.color", "qjangle.wardrobe.slot.feet"),
      new WardrobeScreen.Data("cosmetic.models", "cosmetic.models.form", "cosmetic.models.color", "qjangle.wardrobe.slot.models"),
      new WardrobeScreen.Data("cosmetic.skin", "cosmetic.skin.style", "", "qjangle.wardrobe.slot.skin"),
      new WardrobeScreen.Data("cosmetic.daamky_head", "cosmetic.daamky_head.style", "", "qjangle.wardrobe.slot.daamky_head"),
      new WardrobeScreen.Data("cosmetic.daamky_cape", "cosmetic.daamky_cape.style", "", "qjangle.wardrobe.slot.daamky_cape"),
      new WardrobeScreen.Data("cosmetic.daamky_back", "cosmetic.daamky_back.style", "", "qjangle.wardrobe.slot.daamky_back"),
      new WardrobeScreen.Data("cosmetic.daamky_pet", "cosmetic.daamky_pet.style", "", "qjangle.wardrobe.slot.daamky_pet"),
      new WardrobeScreen.Data("cosmetic.daamky_body", "cosmetic.daamky_body.style", "", "qjangle.wardrobe.slot.daamky_body"),
      new WardrobeScreen.Data("cosmetic.daamky_legs", "cosmetic.daamky_legs.style", "", "qjangle.wardrobe.slot.daamky_legs"),
      new WardrobeScreen.Data("cosmetic.daamky_weapon", "cosmetic.daamky_weapon.style", "", "qjangle.wardrobe.slot.daamky_weapon"),
      new WardrobeScreen.Data("cosmetic.daamky_character", "cosmetic.daamky_character.style", "", "qjangle.wardrobe.slot.daamky_character")
   };
   private static final int[] ad = new int[]{10, 11, 12, 13, 14, 15, 16, 17, 9, 8, 0, 4, 5, 1, 6, 7, 2, 3};
   private static final float ic = 1.5F;
   private static final float ig = (float)Math.toRadians(25.0);
   private static final float cj_recovered2 = (float)Math.toRadians(80.0);
   private static final float lw = (float)Math.toRadians(-15.0);
   private static final float lc = (float)Math.toRadians(17.0);
   private static final float jd = 0.4F;
   private static final CpuTimer a_recovered2 = new CpuTimer("wardrobe", -1, null);
   private static final Map ay = new HashMap();
   private final @Nullable Screen b;
   private static int ga = 0;
   private int al_recovered1 = ga;
   private int aj;
   private final SpringAnimation bj = SpringAnimation.b(0.0F, SpringPreset.SOFT);
   private final SpringAnimation aa = SpringAnimation.b(0.0F, SpringPreset.BOUNCY);
   private boolean gu;
   private float oe = 0.0F;
   private float uf = 8.0F;
   private boolean gq;
   private double t;
   private double i;
   private final TextInput a_recovered3;
   private float @Nullable [] ab;
   private long al_recovered2;
   public int eq;
   private float[][] c;
   private static boolean az;
   private final float[][] j;
   private static boolean dh;
   private int kb;
   private int nj;
   private float @Nullable [] ci;
   private int k;
   public static int vn;
   private @Nullable CameraType a_recovered4;
   private final WardrobeDetails a_recovered5;
   private float @Nullable [] bg;
   public int pn;
   private boolean ej;
   private static final Set e = new HashSet();
   private int ul;
   private QjangleHooks.Fov a_recovered6 = QjangleHooks.NO_FOV;
   private float fz;
   private boolean initialized;
   private float[][] g;
   private float @Nullable [] o;

   public WardrobeScreen(@Nullable Screen screen2) {
      super(Component.literal("Daamky"));
      this.k = -2;
      this.ul = -1;
      this.kb = -1;
      this.j = new float[ad.length][];
      this.g = new float[0][];
      this.c = new float[0][];
      this.a_recovered3 = new TextInput(16);
      this.a_recovered5 = new WardrobeDetails();
      this.nj = -1;
      this.b = screen2;
   }

   public void aa(int value) {
      this.d(Math.max(0, Math.min(a_recovered1.length - 1, value)), false);
      this.oe = this.al_recovered1 == 5 ? 165.0F : 0.0F;
   }

   public void a(String text2, boolean enabled2) {
      this.a_recovered3.cv = true;
      this.a_recovered3.af(text2);
      if (enabled2) {
         this.he();
      }
   }

   public int ae() {
      return this.aj;
   }

   @Override
   protected void init() {
      if (!this.initialized) {
         this.initialized = true;
         Minecraft instance = Minecraft.getInstance();
         if (instance.level != null && instance.player != null) {
            this.a_recovered4 = instance.options.getCameraType();
            this.ej = instance.options.hideGui;
            instance.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            instance.options.hideGui = true;
            QjangleHooks.orbit = (amount, amount2) -> new float[]{amount + 180.0F + this.oe, this.uf};
            this.a_recovered6 = QjangleHooks.fov;
            QjangleHooks.Fov a_recovered62 = this.a_recovered6;
            QjangleHooks.fov = (amount3, enabled3) -> a_recovered62.adjust(amount3, enabled3) * (enabled3 ? 0.7799999F : 1.0F);
         }
         UiFeedback.a(UiFeedback.State.OPEN);
         CosmeticRenderer.iq();
         if (this.al_recovered1 == 5) {
            this.oe = 165.0F;
         }

         this.d(this.al_recovered1, false);
         gh();
      }
   }

   private static void a(Pose entry, VertexConsumer vertexConsumer, float amount4, float amount5, float amount6, float amount7, float amount8, int value2, float amount9, float amount10) {
      byte value3 = 48;

      for (int index = 0; index < value3; index++) {
         float amount11 = (float)(6.283185307179585 * index / value3);
         float amount12 = (float)(6.283185307179585 * (index + 1) / value3);
         float amount13 = (float)Math.cos(amount11);
         float amount14 = (float)Math.sin(amount11);
         float amount15 = (float)Math.cos(amount12);
         float amount16 = (float)Math.sin(amount12);
         EffectRenderLayers.a(
            entry,
            vertexConsumer,
            amount4 + amount13 * amount7,
            amount5,
            amount6 + amount14 * amount7,
            amount13 * amount8,
            0.0F,
            amount14 * amount8,
            amount4 + amount15 * amount7,
            amount5,
            amount6 + amount16 * amount7,
            amount15 * amount8,
            0.0F,
            amount16 * amount8,
            (float)index / value3,
            (float)(index + 1) / value3,
            value2,
            amount9,
            amount9,
            amount10,
            9
         );
      }
   }

   private static void gh() {
      if (!dh) {
         dh = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext -> {
            Minecraft instance2 = Minecraft.getInstance();
            if (instance2.screen instanceof WardrobeScreen && instance2.player != null) {
               float tickProgress = instance2.getDeltaTracker().getGameTimeDeltaPartialTick(false);
               Vec3 lerpedPos = instance2.player.getPosition(tickProgress);
               Vec3 vec3d = worldRenderContext.worldState().cameraRenderState.pos;
               float amount17 = (float)(lerpedPos.x - vec3d.x);
               float amount18 = (float)(lerpedPos.y - vec3d.y) + 0.03F;
               float amount19 = (float)(lerpedPos.z - vec3d.z);
               float amount20 = Canvas.ad();
               VertexConsumer buffer = worldRenderContext.consumers().getBuffer(EffectRenderLayers.a);
               Pose entry2 = worldRenderContext.matrices().last();
               int value4 = ThemeColors.nh & 16777215;
               a(entry2, buffer, amount17, amount18, amount19, 0.76000005F, 0.044999998F, value4, 0.95F, amount20 * 0.25F);
               a(entry2, buffer, amount17, amount18, amount19, 0.8F, 0.2F, value4, 0.27999997F, amount20 * 0.18F);
               vn++;
            }
         });
      }
   }

   @Override
   public void removed() {
      Minecraft instance3 = Minecraft.getInstance();
      this.a_recovered5.dz();
      ClientRuntime.a_method244().fu();
      if (this.a_recovered4 != null) {
         QjangleHooks.orbit = null;
         QjangleHooks.fov = this.a_recovered6;
         instance3.options.setCameraType(this.a_recovered4);
         instance3.options.hideGui = this.ej;
      }
      this.a_recovered4 = null;
      this.initialized = false;
      super.removed();
   }

   @Override
   public void onClose() {
      this.dl();
   }

   public void dl() {
      if (this.a_recovered5.cw()) {
         this.a_recovered5.hz();
      } else {
         this.at();
      }
   }

   public int o() {
      return this.al_recovered1;
   }

   public void at() {
      UiFeedback.a(UiFeedback.State.CLOSE);
      this.minecraft.setScreen(this.b != null ? this.b : ScreenRouter.b(null));
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      if (this.minecraft.level == null) {
         uwukozhurok.daamky.menu.DaamkyNightBackground.draw(context, this.width, this.height, ah(), 0, 0);
      }
   }

   private static @Nullable Setting a_method157(String text3) {
      return ClientRuntime.a_method244().b(text3);
   }

   private static @Nullable Object a_method158(String text4) {
      Setting setting2 = a_method157(text4);
      return setting2 == null ? null : ClientRuntime.a_method244().a_method106(setting2);
   }

   private static Enum[] a_method159(WardrobeScreen.Data data) {
      if (a_method157(data.look()) instanceof SettingTypes.EnumSetting enumSetting) {
         ArrayList<Enum> items = new ArrayList();

         for (Enum result : enumSetting.options()) {
            if (!result.name().equals("NONE")) {
               items.add(result);
            }
         }

         return items.toArray(new Enum[0]);
      } else {
         return new Enum[0];
      }
   }

   private static @Nullable Enum a_method160(WardrobeScreen.Data data2) {
      if (a_method157(data2.look()) instanceof SettingTypes.EnumSetting enumSetting2) {
         for (Enum result2 : enumSetting2.options()) {
            if (result2.name().equals("NONE")) {
               return result2;
            }
         }
      }

      return null;
   }

   private static int b(WardrobeScreen.Data data3) {
      if (!Boolean.TRUE.equals(a_method158(data3.feature() + ".enabled"))) {
         return 0;
      }

      Object result3 = a_method158(data3.look());
      if (result3 != null && result3 != a_method160(data3)) {
         Enum[] values = a_method159(data3);

         for (int index2 = 0; index2 < values.length; index2++) {
            if (values[index2] == result3) {
               return index2 + 1;
            }
         }

         return 0;
      } else {
         return 0;
      }
   }

   private static void a(String text5, Object result4, boolean enabled4) {
      Setting setting3 = a_method157(text5);
      if (setting3 != null) {
         if (enabled4) {
            setting3.a_method80(result4);
         } else {
            ClientRuntime.a_method244().a(setting3, result4);
         }
      }
   }

   private void ac(int value5) {
      if (value5 != this.k) {
         this.k = value5;
         ClientRuntime.a_method244().fu();
         WardrobeScreen.Data data4 = a_recovered1[this.al_recovered1];
         if (value5 >= 0 && value5 != b(data4)) {
            if (value5 == 0) {
               Enum result5 = a_method160(data4);
               if (result5 != null) {
                  a(data4.look(), result5, false);
               } else {
                  a(data4.feature() + ".enabled", false, false);
               }
            } else {
               a(data4.feature() + ".enabled", true, false);
               a(data4.look(), a_method159(data4)[value5 - 1], false);
            }
         }
      }
   }

   private static int a_method161(WardrobeScreen.Data data5) {
      return a_method157(data5.colour()) instanceof SettingTypes.ColorChoiceSetting colorChoiceSetting ? colorChoiceSetting.f() : ThemeColors.nh & 16777215;
   }

   private static String a(WardrobeScreen.Data data6, int value6) {
      Enum[] values2 = a_method159(data6);
      return value6 > 0 && value6 <= values2.length
         ? Translations.y("qjangle.setting." + data6.look() + "." + values2[value6 - 1].name().toLowerCase(Locale.ROOT))
         : Translations.y("qjangle.wardrobe.none");
   }

   private void d(int value7, boolean enabled5) {
      if (enabled5 && value7 != this.al_recovered1) {
         UiFeedback.a(UiFeedback.State.PRESS);
      }

      if (value7 == 5 && this.al_recovered1 != 5) {
         this.oe = 165.0F;
      } else if (this.al_recovered1 == 5 && value7 != 5) {
         this.oe = 0.0F;
      }

      this.al_recovered1 = value7;
      ga = value7;
      this.a_recovered3.cv = false;
      if (this.a_recovered5.cw() && this.a_recovered5.ac() != value7) {
         this.a_recovered5.a(value7, a_recovered1[value7].feature(), a_recovered1[value7].name(), e);
      }

      ClientRuntime.a_method244().fu();
      this.k = -2;
      this.aj = b(a_recovered1[value7]);
      this.bj.a_method1(ClientSettings.bc ? this.aj : this.aj + 1.6F).c(this.aj);
   }

   private void t(int value8) {
      int value9 = 0;

      for (int index3 = 0; index3 < ad.length; index3++) {
         if (ad[index3] == this.al_recovered1) {
            value9 = index3;
         }
      }

      this.d(ad[(value9 + value8 + ad.length) % ad.length], true);
   }

   private void b(int value10) {
      int value11 = a_method159(a_recovered1[this.al_recovered1]).length + 1;
      int value12 = Math.max(0, Math.min(value11 - 1, value10));
      if (value12 != this.aj) {
         this.aj = value12;
         this.bj.c(value12);
         UiFeedback.a(UiFeedback.State.SLIDER_TICK);
      }
   }

   public void c(int value13) {
      WardrobeScreen.Data data7 = a_recovered1[this.al_recovered1];
      Enum[] values3 = a_method159(data7);
      value13 = Math.max(0, Math.min(values3.length, value13));
      ClientRuntime.a_method244().fu();
      this.k = -2;
      if (value13 == 0) {
         Enum result6 = a_method160(data7);
         if (result6 != null) {
            a(data7.look(), result6, true);
         } else {
            ClientRuntime.a_method249().g(data7.feature(), false);
         }

         UiFeedback.a(UiFeedback.State.TOGGLE_OFF);
      } else {
         a(data7.look(), values3[value13 - 1], true);
         ClientRuntime.a_method249().g(data7.feature(), true);
         UiFeedback.a(UiFeedback.State.TOGGLE_ON);
      }

      this.aj = value13;
      this.bj.c(value13);
   }

   public void n(float amount21) {
      this.oe += amount21;
   }

   private static float ah() {
      return (float)(System.nanoTime() % 576000000000L / 1.0E9);
   }

   private void an() {
      long timestamp = System.nanoTime();
      float amount22 = this.al_recovered2 == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.al_recovered2) / 1.0E9F);
      this.al_recovered2 = timestamp;

      for (float index4 = amount22; index4 > 1.0E-5F; index4 -= 0.008333333F) {
         float amount23 = Math.min(index4, 0.008333333F);
         this.bj.s(amount23);
         this.aa.s(amount23);
      }
   }

   @Override
   public void render(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      super.render(context, mouseX, mouseY, deltaTicks);
      Canvas canvas2 = new Canvas(context);
      float amount24 = canvas2.d(1.0F);
      float amount25 = canvas2.r();
      float amount26 = canvas2.e();
      this.an();
      if (this.minecraft.level == null) {
         CharacterPreview.menuSkin(context, amount25 * 0.5F, amount26 * 0.76F, amount26 * 0.40F, mouseX, mouseY, ah(), this.oe);
      }
      this.pn++;
      WardrobeScreen.Data data8 = a_recovered1[this.al_recovered1];
      Enum[] values4 = a_method159(data8);
      this.aj = Math.max(0, Math.min(values4.length, this.aj));
      float amount27 = ah();
      canvas2.d(amount25 * 0.5F, amount26 * 0.64000005F, amount26 * 0.17000002F, amount26 * 0.31000003F, 1.0F);
      canvas2.a(0.0F, 0.0F, amount25 * 0.42F, amount26, -704313847, 329225);
      canvas2.a(amount25 * 0.5F, 0.0F, amount25 * 0.5F + 1.0F, amount26, 329225, -1073412599);
      float amount28 = this.fz / amount24 + 16.0F;
      float amount29 = (amount25 * 0.5F - amount26 * 0.17000002F) / amount24 - 12.0F;
      if (amount28 + 392.0F > amount29) {
         amount28 = 24.0F;
      }

      boolean enabled6 = this.a_recovered5.cw() && amount28 * amount24 < this.fz;
      float amount30 = Canvas.sa;
      if (enabled6) {
         Canvas.sa = amount30 * 0.18F;
      }

      try {
         this.a(canvas2, amount24, amount25, amount26, mouseX, mouseY, amount27);
      } finally {
         Canvas.sa = amount30;
      }

      this.a(canvas2, context, amount24, amount25, amount26, mouseX, mouseY, data8, values4, amount27);
      String text6 = Translations.y("qjangle.wardrobe.hint");
      canvas2.a(bh, text6, (amount25 - canvas2.b(bh, text6)) / 2.0F, amount26 - 16.0F * amount24, ThemeColors.na);
      this.a_recovered5.a(canvas2, amount24, amount25, amount26, amount28, this.minecraft.getWindow().getGuiScale());
      if (this.nj >= 0 && !this.a_recovered5.cw() && !this.gq) {
         this.a(canvas2, amount24, mouseX, mouseY);
      }

      this.ac(this.aj);
      this.hm();
   }

   private float a(Canvas canvas3, float amount31, float amount32, float amount33, boolean enabled7, boolean enabled8, float amount34) {
      String text7 = Translations.y("qjangle.wardrobe.tune.chip");
      float amount35 = 26.0F * amount31;
      float amount36 = 8.0F * amount31 + 12.0F * amount31 + 8.0F * amount31 + canvas3.b(ak, text7) + 12.0F * amount31;
      float amount37 = amount33 - amount35 / 2.0F;
      if (enabled8) {
         float amount38 = ClientSettings.bc ? 0.6F : 0.45F + 0.35F * (float)Math.sin(amount34 * 3.2F);
         canvas3.b(amount32, amount37, amount36, amount35, amount35 / 2.0F, ThemeColors.w(Math.round(70.0F * amount38)), 16.0F);
      }

      canvas3.a(amount32, amount37, amount36, amount35, amount35 / 2.0F, enabled7 ? 889192447 : 587202559, enabled7 ? 486539263 : 285212671, 0, false);
      canvas3.a(amount32, amount37, amount36, amount35, amount35 / 2.0F, 1.0F * amount31, !enabled8 && !enabled7 ? 822083583 : ThemeColors.w(153));
      b(canvas3, amount31, amount32 + 9.0F * amount31, amount33);
      canvas3.a(ak, text7, amount32 + 28.0F * amount31, canvas3.a(ak, amount33), enabled7 ? -788999 : ThemeColors.ua);
      return amount36;
   }

   private static void b(Canvas canvas4, float amount39, float amount40, float amount41) {
      float amount42 = 11.0F * amount39;
      float amount43 = 16.0F * amount39;
      float amount44 = amount41 - amount43 / 2.0F;
      float amount45 = amount43 * 0.44000003F;
      canvas4.a(amount40, amount44, amount42, amount43, amount42 / 2.0F, 1.3F * amount39, ThemeColors.ua);
      canvas4.a(
         amount40 + amount42 / 2.0F + 0.5F * amount39,
         amount44 + 1.2F * amount39,
         amount42 / 2.0F - 1.7F * amount39,
         amount45 - 1.2F * amount39,
         amount42 / 2.0F - 1.2F * amount39,
         ThemeColors.ws,
         ThemeColors.nh,
         0,
         false,
         32
      );
      canvas4.a(amount40 + amount42 / 2.0F - 0.5F * amount39, amount44 + 1.0F * amount39, 1.0F * amount39, amount45 - 1.0F * amount39, 0.0F, ThemeColors.ua, ThemeColors.ua, 0, false);
      canvas4.a(amount40 + 1.2F * amount39, amount44 + amount45 - 0.5F * amount39, amount42 - 2.4F * amount39, 1.0F * amount39, 0.0F, -2130706433, -2130706433, 0, false);
   }

   private void a(Canvas canvas5, float amount46, int value14, int value15) {
      String text8 = Translations.y("qjangle.wardrobe.tune.chip");
      float amount47 = 24.0F * amount46;
      float amount48 = 26.0F * amount46 + canvas5.b(bh, text8) + 10.0F * amount46;
      float amount49 = value14 + 14.0F * amount46;
      float amount50 = value15 + 12.0F * amount46;
      if (amount49 + amount48 > canvas5.r() - 6.0F * amount46) {
         amount49 = value14 - 14.0F * amount46 - amount48;
      }

      canvas5.a(amount49, amount50, amount48, amount47, amount47 / 2.0F, -535817704, -536212720, 0, false);
      canvas5.a(amount49, amount50, amount48, amount47, amount47 / 2.0F, 1.0F * amount46, ThemeColors.w(128));
      b(canvas5, amount46, amount49 + 8.0F * amount46, amount50 + amount47 / 2.0F);
      canvas5.a(bh, text8, amount49 + 25.0F * amount46, canvas5.a(bh, amount50 + amount47 / 2.0F), -788999);
   }

   private void a(Canvas canvas6, float amount51, float amount52, float amount53, int value16, int value17, float amount54) {
      float amount55 = 40.0F * amount51;
      float amount56 = 252.0F * amount51;
      float amount57 = Math.min(38.0F * amount51, (amount53 - 190.0F * amount51) / ad.length);
      boolean enabled9 = a_method157(a_recovered1[this.al_recovered1].colour()) instanceof SettingTypes.ColorChoiceSetting;
      float amount58 = 96.0F * amount51 + ad.length * amount57 + (enabled9 ? 64.0F * amount51 : (this.al_recovered1 == 9 ? 92.0F * amount51 : 0.0F));
      float amount59 = Math.max(22.0F * amount51, (amount53 - amount58) / 2.0F);
      this.fz = amount55 + amount56 + 12.0F * amount51;
      canvas6.a(ah, Translations.y("qjangle.wardrobe.overline").toUpperCase(Locale.ROOT), amount55, amount59 + 10.0F * amount51, ThemeColors.nh);
      String text9 = Translations.y("qjangle.wardrobe.title");
      float amount60 = ClientSettings.bc ? -1.0F : amount54 * 0.10999999F % 1.6F - 0.3F;
      canvas6.a(ce, text9, amount55 - 1.0F * amount51, amount59 + 46.0F * amount51, 1.0F, amount60, 0.35F);
      canvas6.a(ae, Translations.y("qjangle.wardrobe.sub"), amount55, amount59 + 68.0F * amount51, ThemeColors.ua);
      float amount61 = amount59 + 96.0F * amount51;
      float amount62 = amount55 + 4.0F * amount51;
      float amount63 = amount61 + amount57 / 2.0F;
      float amount64 = amount61 + (ad.length - 0.5F) * amount57;
      canvas6.a(amount62 - 0.6F * amount51, amount63, 1.2F * amount51, amount64 - amount63, 0.6F * amount51, 822083583, 352321535, 0, false);
      int value18 = 0;

      for (int index5 = 0; index5 < ad.length; index5++) {
         if (ad[index5] == this.al_recovered1) {
            value18 = index5;
         }

         canvas6.a(amount62, amount61 + (index5 + 0.5F) * amount57, 1.7F * amount51, 1392508927, 956301311, 0);
      }

      float amount65 = amount61 + (value18 + 0.5F) * amount57;
      if (!this.gu) {
         this.gu = true;
         this.aa.a_method1(amount65);
      }

      this.aa.c(amount65);

      for (int index6 = 0; index6 < ad.length; index6++) {
         int value19 = ad[index6];
         WardrobeScreen.Data data9 = a_recovered1[value19];
         float amount66 = amount61 + index6 * amount57;
         float amount67 = amount66 + amount57 / 2.0F;
         this.j[index6] = new float[]{amount55 - 8.0F * amount51, amount66, amount56 + 16.0F * amount51, amount57};
         boolean enabled10 = value19 == this.al_recovered1;
         boolean enabled11 = !enabled10 && d(this.j[index6], value16, value17);
         if (enabled10) {
            canvas6.b(amount55 + 30.0F * amount51, amount67 - 10.0F * amount51, amount56 - 40.0F * amount51, 20.0F * amount51, 10.0F * amount51, ThemeColors.w(28), 18.0F);
         }

         canvas6.a(dv, String.format(Locale.ROOT, "%02d", index6 + 1), amount55 + 16.0F * amount51, canvas6.a(dv, amount67), enabled10 ? ThemeColors.nh : ThemeColors.na);
         String text10 = Translations.y(data9.name()).toUpperCase(Locale.ROOT);
         FontStyle fontStyle = enabled10 ? ar : aw;
         float amount68 = amount55 + 46.0F * amount51 + (enabled11 ? 3.0F * amount51 : 0.0F);
         float amount69 = canvas6.a(fontStyle, text10, amount68, canvas6.a(fontStyle, amount67), !enabled10 && !enabled11 ? ThemeColors.ua : -788999);
         String text11 = Integer.toString(a_method159(data9).length);
         float amount70 = canvas6.b(cj_recovered1, text11);
         canvas6.a(cj_recovered1, text11, amount55 + amount56 - amount70, canvas6.a(cj_recovered1, amount67), ThemeColors.na);
         if (b(data9) > 0) {
            canvas6.a(amount69 + 8.0F * amount51, amount67, 2.6F * amount51, ThemeColors.ws, ThemeColors.nh, 0);
         }
      }

      float amount71 = this.aa.eg;
      canvas6.b(amount62 - 5.0F * amount51, amount71 - 12.0F * amount51, 10.0F * amount51, 24.0F * amount51, 5.0F * amount51, ThemeColors.w(153), 10.0F);
      canvas6.a(amount62 - 4.0F * amount51, amount71 - 11.0F * amount51, 8.0F * amount51, 22.0F * amount51, 4.0F * amount51, ThemeColors.ws, ThemeColors.jh, 70, false, 96);
      canvas6.a(amount62 - 2.4F * amount51, amount71 - 8.5F * amount51, 2.2F * amount51, 7.0F * amount51, 1.1F * amount51, -922746881, 16777215, 0, false);
      this.c = new float[0][];
      this.ci = null;
      this.bg = null;
      if (this.al_recovered1 == 9) {
         this.a(canvas6, amount51, amount55, amount56, amount61 + ad.length * amount57 + 26.0F * amount51, value16, value17);
      } else if (a_method157(a_recovered1[this.al_recovered1].colour()) instanceof SettingTypes.ColorChoiceSetting colorChoiceSetting2) {
         float amount72 = amount61 + ad.length * amount57 + 26.0F * amount51;
         canvas6.a(ah, Translations.y("qjangle.wardrobe.colour").toUpperCase(Locale.ROOT), amount55 + 16.0F * amount51, amount72 + 4.0F * amount51, ThemeColors.na);
         Enum[] values5 = colorChoiceSetting2.b();
         float amount73 = 18.0F * amount51;
         float amount74 = 8.0F * amount51;
         float amount75 = amount55 + 16.0F * amount51;
         float amount76 = amount72 + 16.0F * amount51;
         this.c = new float[values5.length][];
         Enum result7 = colorChoiceSetting2.selectedColor();

         for (int index7 = 0; index7 < values5.length; index7++) {
            float amount77 = amount75 + index7 * (amount73 + amount74);
            this.c[index7] = new float[]{amount77, amount76, amount73, amount73};
            boolean enabled12 = d(this.c[index7], value16, value17);
            float amount78 = amount76 - (enabled12 ? 2.0F * amount51 : 0.0F);
            int value20 = values5[index7] instanceof ColorProvider colorProvider ? 0xFF000000 | colorProvider.aa() : -1;
            if (values5[index7] == result7) {
               canvas6.b(amount77, amount78, amount73, amount73, amount73 / 2.0F, value20 & 16777215 | -1728053248, 10.0F);
               canvas6.a(
                  amount77 - 4.0F * amount51,
                  amount78 - 4.0F * amount51,
                  amount73 + 8.0F * amount51,
                  amount73 + 8.0F * amount51,
                  amount73 / 2.0F + 4.0F * amount51,
                  1.5F * amount51,
                  ThemeColors.a(value20, -1, 0.45F)
               );
            }

            canvas6.a(amount77 + amount73 / 2.0F, amount78 + amount73 / 2.0F, amount73 / 2.0F, ThemeColors.a(value20, -1, 0.3F), ThemeColors.a(value20, -16777216, 0.32000002F), 60);
            canvas6.a(amount77 + amount73 / 2.0F - amount73 * 0.14F, amount78 + amount73 / 2.0F - amount73 * 0.17000002F, amount73 * 0.15F, -1056964609, 16777215, 0);
         }
      }
   }

   private static @Nullable SkinFeature a_method162() {
      return ClientRuntime.a_method249().b("cosmetic.skin") instanceof SkinFeature skinFeature ? skinFeature : null;
   }

   private void a(Canvas canvas7, float amount79, float amount80, float amount81, float amount82, int value21, int value22) {
      float amount83 = amount80 + 16.0F * amount79;
      float amount84 = amount81 - 16.0F * amount79;
      float amount85 = 34.0F * amount79;
      float amount86 = amount82 + 16.0F * amount79;
      canvas7.a(ah, Translations.y("qjangle.wardrobe.nick").toUpperCase(Locale.ROOT), amount83, amount82 + 4.0F * amount79, ThemeColors.na);
      this.ci = new float[]{amount83, amount86, amount84, amount85};
      boolean enabled13 = d(this.ci, value21, value22);
      canvas7.a(
         amount83,
         amount86,
         amount84,
         amount85,
         amount85 / 2.0F,
         this.a_recovered3.cv ? 822083583 : (enabled13 ? 721420287 : 486539263),
         this.a_recovered3.cv ? 486539263 : 285212671,
         30,
         false
      );
      canvas7.a(amount83, amount86, amount84, amount85, amount85 / 2.0F, 1.2F * amount79, this.a_recovered3.cv ? ThemeColors.w(153) : (enabled13 ? 1090519039 : 620756991));
      SkinFeature skinFeature2 = a_method162();
      String text12 = skinFeature2 == null ? "" : skinFeature2.cp();
      String text13 = this.a_recovered3.cv ? this.a_recovered3.as() : text12;
      float amount87 = amount83 + 14.0F * amount79;
      float amount88 = canvas7.a(br, amount86 + amount85 / 2.0F);
      float amount89 = amount87;
      if (text13.isEmpty()) {
         canvas7.a(br, Translations.y("qjangle.wardrobe.nick.placeholder"), amount87, amount88, ThemeColors.na);
      } else {
         amount89 = canvas7.a(br, text13, amount87, amount88, -788999);
      }

      if (this.a_recovered3.aj()) {
         canvas7.a(amount89 + 1.5F * amount79, amount86 + 9.0F * amount79, 1.6F * amount79, amount85 - 18.0F * amount79, 0.0F, ThemeColors.nh, ThemeColors.nh, 0, false);
      }

      if (!text12.isEmpty() && !this.a_recovered3.cv) {
         float amount90 = 11.0F * amount79;
         float amount91 = amount83 + amount84 - 14.0F * amount79 - amount90;
         this.bg = new float[]{amount91 - 8.0F * amount79, amount86, amount90 + 16.0F * amount79, amount85};
         canvas7.a(Icon.CLOSE, amount91, amount86 + (amount85 - amount90) / 2.0F, amount90, d(this.bg, value21, value22) ? -788999 : ThemeColors.na);
      }

      String text14 = "";
      int value23 = ThemeColors.na;
      if (this.a_recovered3.cv) {
         text14 = Translations.y("qjangle.wardrobe.nick.hint");
      } else {
         SkinFeature.Mode2 mode2 = skinFeature2 == null ? SkinFeature.Mode2.NONE : skinFeature2.a_method19();
         switch (mode2) {
            case LOADING:
               text14 = Translations.a("qjangle.wardrobe.nick.loading", text12);
               break;
            case READY:
               text14 = Translations.a("qjangle.wardrobe.nick.ready", text12);
               value23 = ThemeColors.ws;
               break;
            case NOT_FOUND:
               text14 = Translations.a("qjangle.wardrobe.nick.not_found", text12);
               value23 = -28775;
               break;
            case FAILED:
               text14 = Translations.y("qjangle.wardrobe.nick.failed");
               value23 = -28775;
               break;
            default:
               text14 = Translations.y("qjangle.wardrobe.nick.own");
         }
      }

      canvas7.a(bh, text14, amount83 + 4.0F * amount79, amount86 + amount85 + 17.0F * amount79, value23);
   }

   private void he() {
      this.a_recovered3.cv = false;
      SkinFeature skinFeature3 = a_method162();
      if (skinFeature3 != null) {
         String text15 = this.a_recovered3.as().trim();
         skinFeature3.c(text15);
         if (!text15.isEmpty()) {
            ClientRuntime.a_method249().g("cosmetic.skin", true);
         }

         UiFeedback.a(text15.isEmpty() ? UiFeedback.State.TOGGLE_OFF : UiFeedback.State.TOGGLE_ON);
      }
   }

   private void a(Canvas canvas8, GuiGraphics context2, float amount92, float amount93, float amount94, int value24, int value25, WardrobeScreen.Data data10, Enum[] values6, float amount95) {
      int value26 = values6.length + 1;
      int value27 = b(data10);
      float amount96 = amount94 / 4.4F;
      int value28 = Math.round(amount93 * 0.70500004F);
      int value29 = Math.round(amount96 * 1.08F);
      int value30 = value28 - value29;
      int value31 = value28 + value29;
      byte value32 = 0;
      int value33 = (int)Math.ceil(amount94);
      float amount97 = (value30 + value31) / 2.0F;
      float amount98 = value33;
      float amount99 = (float)Math.cos(lc);
      float amount100 = (float)Math.sin(lc);
      float amount101 = (amount98 - amount94 * 0.5F) / (amount96 * amount99);
      float amount102 = Math.max(0.36000004F, n(this.al_recovered1) * 0.5F);
      float amount103 = 0.5F * d(this.al_recovered1);
      ArrayList<float[]> items2 = new ArrayList();
      ArrayList<float[]> items3 = new ArrayList();

      for (int index8 = 0; index8 < value26; index8++) {
         float amount104 = (index8 - this.bj.eg) * ig;
         if (!(Math.abs(amount104) > cj_recovered2)) {
            float amount105 = (float)Math.cos(amount104);
            float amount106 = 1.5F * (amount105 - 1.0F);
            float amount107 = amount106 * (float)Math.sin(lw);
            float amount108 = amount101 + 1.5F * (float)Math.sin(amount104);
            float amount109 = amount106 * (float)Math.cos(lw);
            float amount110 = 0.46000004F + 0.53999996F * amount105;
            float amount111 = 0.42F + 0.5799999F * amount105 * amount105;
            float amount112 = amount103;
            if (index8 > 0 && index8 - 1 < values6.length) {
               float[] values7 = a(this.al_recovered1, values6[index8 - 1]);
               if (values7 != null && values7.length > 4) {
                  amount112 = 0.5F * values7[4] * values7[3];
               }
            }

            float amount113 = amount108 - (amount103 + 0.02F) * amount110 + 0.02F * amount110 + amount112 * amount110;
            float amount114 = amount97 + amount107 * amount96;
            float amount115 = amount98 - (amount113 * amount99 - amount109 * amount100) * amount96;
            items2.add(new float[]{index8, amount107, amount108, amount109, amount110, amount111, amount114, amount115, amount105});
            float amount116 = (amount102 + 0.040000003F) * amount110 * amount96;
            float amount117 = (amount112 + 0.08F) * amount110 * amount96;
            items3.add(new float[]{amount114 - amount116, amount115 - amount117, 2.0F * amount116, 2.0F * amount117, index8});
         }
      }

      this.g = items3.toArray(new float[0][]);
      this.nj = -1;

      for (float[] values8 : this.g) {
         if (d(values8, value24, value25)) {
            this.nj = (int)values8[4];
         }
      }

      this.ab = this.o;
      this.o = null;

      for (float[] values9 : items2) {
         if ((int)values9[0] == this.aj) {
            float amount118 = 0.62F * values9[4] * amount96;
            canvas8.b(values9[6] - amount118, values9[7] - amount118, 2.0F * amount118, 2.0F * amount118, amount118, ThemeColors.w(36), 28.0F);
         }
      }

      WardrobeScreen.Data2 data22 = new WardrobeScreen.Data2(
         this.al_recovered1, values6, items2.toArray(new float[0][]), this.aj, 0xFF000000 | a_method161(data10), ThemeColors.nh & 16777215, amount95, amount101, ClientSettings.bc
      );
      int value34 = RenderBudget.fz;
      context2.nextStratum();
      context2.guiRenderState.submitPicturesInPictureState(new QjanglePictureState((matrices2, immediate) -> {
         RenderBudget.a(value34, ProfilingStage.GUI_RENDER);

         try {
            a(matrices2, immediate, data22);
            this.eq++;
         } finally {
            RenderBudget.ht();
         }
      }, value30, value32, value31, value33, amount96, null));
      context2.nextStratum();

      for (float[] values10 : items2) {
         int value35 = (int)values10[0];
         float amount119 = values10[4];
         float amount120 = values10[6];
         float amount121 = values10[7];
         float amount122 = values10[8];
         float amount123 = amount120 + (amount102 + 0.06999999F) * amount119 * amount96 + 10.0F * amount92;
         String text16 = a(data10, value35);
         if (value35 == this.aj) {
            FontStyle fontStyle2 = amount123 + canvas8.b(bf, text16) > amount93 - 18.0F * amount92 ? cv : bf;
            canvas8.a(fontStyle2, text16, amount123, amount121 - 1.0F * amount92, -788999);
            canvas8.a(dc, String.format(Locale.ROOT, "%02d / %02d", value35, value26 - 1), amount123, amount121 + 17.0F * amount92, ThemeColors.na);
            if (value35 == value27) {
               canvas8.a(amount123 + 3.0F * amount92, amount121 + 31.0F * amount92, 3.0F * amount92, ThemeColors.ws, ThemeColors.nh, 0);
               canvas8.a(ak, Translations.y("qjangle.wardrobe.worn"), amount123 + 12.0F * amount92, canvas8.a(ak, amount121 + 31.0F * amount92), ThemeColors.ws);
            } else {
               canvas8.a(ak, Translations.y("qjangle.wardrobe.wear"), amount123, canvas8.a(ak, amount121 + 31.0F * amount92), ThemeColors.ua);
            }

            float amount124 = amount121 + 56.0F * amount92;
            float amount125 = 26.0F * amount92;
            boolean enabled14 = this.ab != null && d(this.ab, value24, value25);
            float amount126 = this.a(canvas8, amount92, amount123, amount124, enabled14 || this.a_recovered5.ac() == this.al_recovered1, !az && !this.a_recovered5.cw(), amount95);
            this.o = new float[]{amount123, amount124 - amount125 / 2.0F, amount126, amount125};
         } else {
            float amount127 = Math.max(0.0F, Math.min(1.0F, (amount122 - 0.25F) / 0.75F));
            if (!(amount127 <= 0.02F)) {
               boolean enabled15 = false;

               for (float[] values11 : this.g) {
                  if ((int)values11[4] == value35 && d(values11, value24, value25)) {
                     enabled15 = true;
                  }
               }

               int value36 = value35 == value27 ? ThemeColors.ws : (enabled15 ? -788999 : ThemeColors.ua);
               canvas8.a(l, text16, amount123, canvas8.a(l, amount121), Canvas.a(value36, amount127));
            }
         }
      }
   }

   private static void a(PoseStack matrices3, BufferSource immediate2, WardrobeScreen.Data2 data23) {
      Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
      modelViewStack.pushMatrix();

      try {
         modelViewStack.mul(new Matrix4f(matrices3.last().pose()).rotateX(3.1415925F).scale(1.0F, 1.0F, 0.4F).rotateX(lc));
         PoseStack matrices4 = new PoseStack();
         EffectGeometry effectGeometry = EffectGeometry.a(0.0F, (float)Math.sin(lc), (float)Math.cos(lc));
         CosmeticRenderer.Entry2 entry22 = new CosmeticRenderer.Entry2();
         CosmeticRenderer.Entry2 entry23 = new CosmeticRenderer.Entry2();
         VertexConsumer buffer2 = immediate2.getBuffer(WorldModelRenderer.b_recovered2);
         float amount128 = 0.5F * d(data23.slot());

         for (float[] values12 : data23.entries()) {
            int value37 = (int)values12[0];
            float amount129 = values12[1];
            float amount130 = values12[2];
            float amount131 = values12[3];
            float amount132 = values12[4];
            float amount133 = values12[5];
            boolean enabled16 = value37 == data23.front();
            matrices4.pushPose();
            matrices4.translate(amount129, amount130 - (amount128 + 0.02F) * amount132, amount131);
            matrices4.scale(amount132, amount132, amount132);
            WorldModelRenderer worldModelRenderer = new WorldModelRenderer(matrices4, buffer2, amount133);
            worldModelRenderer.b(data23.time());
            a(worldModelRenderer, effectGeometry, m(data23.slot()), enabled16, data23.accent(), data23.time());
            float amount134 = data23.still()
               ? -0.5F
               : (f(data23.slot()) ? -0.29999998F + 0.42F * (float)Math.sin(data23.time() * 0.7F + value37 * 1.3F) : data23.time() * 0.55F + value37 * 1.1F);
            if (value37 == 0) {
               matrices4.pushPose();
               matrices4.translate(0.0F, amount128, 0.0F);
               matrices4.mulPose(Axis.YP.rotation(data23.still() ? -0.39999998F : 0.45F * (float)Math.sin(data23.time() * 0.8F)));
               a(new WorldModelRenderer(matrices4, buffer2, amount133), effectGeometry, enabled16);
               matrices4.popPose();
            } else if (value37 - 1 < data23.looks().length) {
               Enum result8 = data23.looks()[value37 - 1];
               float[] values13 = a(data23.slot(), result8);
               if (values13 != null) {
                  matrices4.pushPose();
                  matrices4.translate(0.0F, 0.02F, 0.0F);
                  matrices4.mulPose(Axis.YP.rotation(amount134));
                  matrices4.scale(values13[3], values13[3], values13[3]);
                  matrices4.translate(-values13[0], -values13[1], -values13[2]);
                  a(data23.slot(), matrices4);
                  WorldModelRenderer worldModelRenderer2 = new WorldModelRenderer(matrices4, buffer2, amount133);
                  worldModelRenderer2.b(data23.time());
                  a(data23.slot(), result8, worldModelRenderer2, entry22, entry23, effectGeometry, data23.rgb(), data23.time(), amount133);
                  matrices4.popPose();
               }
            }

            matrices4.popPose();
         }

         a(effectGeometry, data23);
         a_recovered2.hr();
         if (!entry22.dk()) {
            entry22.b(immediate2.getBuffer(CosmeticRenderer.d_recovered2));
         }

         if (!entry23.dk()) {
            entry23.b(immediate2.getBuffer(SkinFeature.a_method21()));
         }

         if (!effectGeometry.az()) {
            effectGeometry.c(immediate2.getBuffer(EffectRenderLayers.a));
         }

         immediate2.endBatch();
         a_recovered2.bi();
      } finally {
         modelViewStack.popMatrix();
      }
   }

   private static float n(int value38) {
      return value38 != 1 && value38 != 3 ? (value38 != 8 && value38 != 9 ? 0.56000006F : 0.5F) : 1.1500001F;
   }

   private static float d(int value39) {
      return value39 == 1 ? 0.7200001F : (value39 == 3 ? 0.4F : (value39 != 8 && value39 != 9 ? 0.56000006F : 0.5F));
   }

   private static boolean f(int value40) {
      return value40 == 1 || value40 == 3;
   }

   private static float m(int value41) {
      return value41 != 1 && value41 != 3 ? 0.3F : 0.4F;
   }

   private static void a(int value42, PoseStack matrices5) {
      if (value42 == 5 || value42 == 1) {
         matrices5.mulPose(Axis.YP.rotation(3.1415925F));
      } else if (value42 == 3) {
         matrices5.mulPose(Axis.ZP.rotation(-1.5707963F));
      }
   }

   private static void a(int value43, Enum result9, WorldModelRenderer worldModelRenderer3, CosmeticRenderer.Entry2 entry24, CosmeticRenderer.Entry2 entry25, EffectGeometry effectGeometry2, int value44, float amount135, float amount136) {
      switch (value43) {
         case 0:
            CosmeticRenderer cosmeticRenderer = HatFeature.a((HatFeature.Mode)result9);
            if (cosmeticRenderer != null) {
               cosmeticRenderer.a(worldModelRenderer3.a_method286(), entry24, value44 & 16777215, new CosmeticRenderer.Data(HatFeature.a(), amount135, 0.0F, 0.0F, amount136), effectGeometry2);
            } else {
               HatFeature.a((HatFeature.Mode)result9, worldModelRenderer3, effectGeometry2, value44, amount135, HatFeature.a());
            }
            break;
         case 1:
            CosmeticRenderer cosmeticRenderer2 = WingsFeature.a_method25((WingsFeature.Mode)result9);
            if (cosmeticRenderer2 != null) {
               cosmeticRenderer2.a(
                  worldModelRenderer3.a_method286(), entry24, value44 & 16777215, new CosmeticRenderer.Data(HatFeature.a(), amount135, 0.75F, (float)Math.sin(amount135 * 1.7F) * 0.25F, amount136), effectGeometry2
               );
            } else if (ClientRuntime.a_method249().b("cosmetic.wings") instanceof WingsFeature wingsFeature) {
               wingsFeature.a((WingsFeature.Mode)result9, worldModelRenderer3, effectGeometry2, value44, amount135);
            }
            break;
         case 2:
            CosmeticRenderer cosmeticRenderer3 = PetsFeature.a_method11((PetsFeature.Mode2)result9);
            if (cosmeticRenderer3 != null) {
               cosmeticRenderer3.a(worldModelRenderer3.a_method286(), entry24, value44 & 16777215, new CosmeticRenderer.Data(HatFeature.a(), amount135, 0.6F, 0.0F, amount136), effectGeometry2);
            } else {
               PetsFeature.a((PetsFeature.Mode2)result9, worldModelRenderer3, effectGeometry2, value44, amount135);
            }
            break;
         case 3:
            CosmeticRenderer cosmeticRenderer4 = SwordsFeature.a_method66((SwordsFeature.Mode)result9);
            if (cosmeticRenderer4 != null) {
               cosmeticRenderer4.a(worldModelRenderer3.a_method286(), entry24, value44 & 16777215, new CosmeticRenderer.Data(HatFeature.a(), amount135, 0.0F, 0.0F, amount136), effectGeometry2);
            } else {
               SwordsFeature.a(worldModelRenderer3, (SwordsFeature.Mode)result9, value44, amount135);
            }
            break;
         case 4:
         case 5:
         case 6:
         case 7:
            String text17 = value43 == 4 ? "face" : (value43 == 5 ? "back" : (value43 == 6 ? "hands" : "feet"));
            CosmeticRenderer cosmeticRenderer5 = AccessoriesFeature.a(text17, result9);
            if (cosmeticRenderer5 != null) {
               cosmeticRenderer5.a(worldModelRenderer3.a_method286(), entry24, value44 & 16777215, new CosmeticRenderer.Data(HatFeature.a(), amount135, 0.0F, 0.0F, amount136), effectGeometry2);
            } else if (value43 == 4) {
               AccessoriesFeature.a((AccessoriesFeature.Mode3)result9, worldModelRenderer3, effectGeometry2, value44, amount135, HatFeature.a());
            } else if (value43 == 5) {
               AccessoriesFeature.a((AccessoriesFeature.Mode2)result9, worldModelRenderer3, effectGeometry2, value44, amount135, HatFeature.a());
            } else if (value43 == 6) {
               AccessoriesFeature.a((AccessoriesFeature.Mode)result9, worldModelRenderer3, effectGeometry2, value44, amount135, HatFeature.a(), 1, false);
            } else {
               AccessoriesFeature.a((AccessoriesFeature.Mode4)result9, worldModelRenderer3, effectGeometry2, value44, amount135, HatFeature.a(), 1);
            }
            break;
         case 8:
            ModelsFeature.a((ModelsFeature.Mode)result9, worldModelRenderer3.a_method286(), entry24, value44 & 16777215, new CosmeticRenderer.Data(HatFeature.a(), amount135, 0.0F, 0.0F, amount136), effectGeometry2);
            break;
         case 9:
            SkinFeature.a((SkinFeature.Mode)result9, worldModelRenderer3.a_method286(), entry25, amount136);
      }
   }

   private static float @Nullable [] a(int value45, Enum result10) {
      if (value45 >= 10) {
         return null;
      }

      String text18 = value45 + ":" + result10.name();
      float[] values14 = (float[])ay.get(text18);
      if (values14 != null) {
         return values14.length == 0 ? null : values14;
      }

      Object result11 = null;

      try {
         PoseStack matrices6 = new PoseStack();
         a(value45, matrices6);
         WorldModelRenderer worldModelRenderer4 = WorldModelRenderer.a(matrices6, 1.0F);
         CosmeticRenderer.Entry2 entry26 = new CosmeticRenderer.Entry2();
         CosmeticRenderer.Entry2 entry27 = new CosmeticRenderer.Entry2();
         a(value45, result10, worldModelRenderer4, entry26, entry27, new EffectGeometry(), -1, 0.0F, 1.0F);
         result11 = a(a(worldModelRenderer4.a_method285(), entry26.e()), entry27.e());
      } catch (RuntimeException exception) {
         ay.put(text18, new float[0]);
         return null;
      }

      if (result11 == null && value45 == 9) {
         return null;
      }

      if (result11 == null) {
         Enum result12 = ((Enum[])result10.getDeclaringClass().getEnumConstants())[0];
         if (result12 != result10 && (!result12.name().equals("NONE") || result10.ordinal() != 1)) {
            Enum result13 = result12.name().equals("NONE") ? ((Enum[])result10.getDeclaringClass().getEnumConstants())[1] : result12;
            values14 = a(value45, result13);
            if (values14 == null) {
               values14 = new float[]{0.0F, 0.0F, 0.0F, 1.0F};
            }
         } else {
            values14 = new float[]{0.0F, 0.0F, 0.0F, 1.0F};
         }
      } else {
         float amount137 = (float)(((float[])result11)[3] - ((float[])result11)[0]);
         float amount138 = (float)(((float[])result11)[5] - ((float[])result11)[2]);
         float amount139 = f(value45) ? amount137 : (float)Math.sqrt(amount137 * amount137 + amount138 * amount138);
         float amount140 = Math.min(
            Math.min(n(value45) / Math.max(amount139, 0.001F), d(value45) / Math.max((float)(((float[])result11)[4] - ((float[])result11)[1]), 0.001F)), 3.2F
         );
         values14 = new float[]{
            (((float[])result11)[0] + ((float[])result11)[3]) / 2.0F,
            (float)((float[])result11)[1],
            (((float[])result11)[2] + ((float[])result11)[5]) / 2.0F,
            amount140,
            (float)(((float[])result11)[4] - ((float[])result11)[1])
         };
      }

      ay.put(text18, values14);
      return values14;
   }

   private static float @Nullable [] a(float @Nullable [] values15, float @Nullable [] values16) {
      if (values15 == null) {
         return values16;
      } else {
         return values16 == null
            ? values15
            : new float[]{
               Math.min(values15[0], values16[0]),
               Math.min(values15[1], values16[1]),
               Math.min(values15[2], values16[2]),
               Math.max(values15[3], values16[3]),
               Math.max(values15[4], values16[4]),
               Math.max(values15[5], values16[5])
            };
      }
   }

   private static void a(WorldModelRenderer worldModelRenderer5, EffectGeometry effectGeometry3, float amount141, boolean enabled17, int value46, float amount142) {
      PoseStack matrices7 = worldModelRenderer5.a_method286();
      float[][] values17 = new float[][]{
         {0.0F, 0.0F},
         {amount141 * 0.9F, 0.0F},
         {amount141 * 0.9850001F, -0.008000001F},
         {amount141, -0.020000001F},
         {amount141, -0.045999996F},
         {amount141 * 0.9700001F, -0.058000002F},
         {amount141 * 0.9F, -0.06400001F},
         {amount141 * 0.6F, -0.06400001F}
      };
      worldModelRenderer5.a(1, WorldModelRenderer.f(-1117449, 0xFF000000 | value46, 0.1F));
      worldModelRenderer5.a(values17, 48);
      float[][] values18 = new float[][]{{amount141 * 0.6F, -0.06400001F}, {amount141 * 0.56000006F, -0.08399999F}, {amount141 * 0.5F, -0.10000001F}, {0.0F, -0.10000001F}};
      worldModelRenderer5.a(1, -11906724);
      worldModelRenderer5.a(values18, 36);
      matrices7.pushPose();
      matrices7.translate(0.0F, -0.031999998F, 0.0F);
      worldModelRenderer5.a(3, WorldModelRenderer.f(0xFF000000 | value46, -1, enabled17 ? 0.25F : 0.0F));
      worldModelRenderer5.a(amount141 + 0.0015F, enabled17 ? 0.0055000004F : 0.0038000003F, 56, 6);
      matrices7.popPose();
      if (enabled17) {
         effectGeometry3.a(matrices7.last(), EffectGeometry.b(amount141 + 0.011999999F, -0.031999998F, 48), true, 0.03F, 0.03F, value46, 0.5F, 0.5F, amount142 * 0.15F, 9);
         effectGeometry3.a(matrices7.last(), 0.0F, 0.32000002F, -0.25F, 0.8F, EffectRenderLayers.c(value46, 0.1F), 0, 0.0F);
      }
   }

   private static void a(EffectGeometry effectGeometry4, WardrobeScreen.Data2 data24) {
      if (data24.entries().length != 0) {
         float amount143 = data24.cy();
         byte value47 = 25;
         float[][] values19 = new float[value47][];
         float[][] values20 = new float[value47][];

         for (int index9 = 0; index9 < value47; index9++) {
            float amount144 = cj_recovered2 * index9 / (value47 - 1.0F);
            values19[index9] = c(amount143, amount144);
            values20[index9] = c(amount143, -amount144);
         }

         Pose entry3 = new PoseStack().last();
         float amount145 = data24.still() ? 0.0F : data24.time() * 0.1F;
         effectGeometry4.a(entry3, values19, false, 0.010999999F, 0.004F, data24.accent(), 0.38000003F, 0.0F, amount145, 9);
         effectGeometry4.a(entry3, values20, false, 0.010999999F, 0.004F, data24.accent(), 0.38000003F, 0.0F, amount145, 9);
      }
   }

   public void a(double amount146, double amount147) {
      this.a_recovered3.cv = false;

      for (int index10 = 0; index10 < ad.length; index10++) {
         if (d(this.j[index10], amount146, amount147)) {
            if (ad[index10] != this.al_recovered1) {
               this.d(ad[index10], true);
            }

            this.gl();
            return;
         }
      }

      for (float[] values21 : this.g) {
         if (d(values21, amount146, amount147)) {
            this.b((int)values21[4]);
            break;
         }
      }

      this.gl();
   }

   private int v(int value48) {
      int value49 = value48;
      if (this.minecraft != null) {
         if (this.minecraft.hasShiftDown()) {
            value49 |= 1;
         }

         if (this.minecraft.hasControlDown()) {
            value49 |= 2;
         }

         if (this.minecraft.hasAltDown()) {
            value49 |= 4;
         }
      }

      return value49;
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      float amount148 = Canvas.j();
      if (this.a_recovered5.cw() && this.a_recovered5.a(click.x(), click.y(), amount148)) {
         this.a_recovered3.cv = false;
         this.a_recovered5.a(click.x(), click.y(), amount148, click.button(), this.v(click.modifiers()));
         return true;
      }

      if (click.button() == 1) {
         this.a(click.x(), click.y());
         return true;
      }

      if (click.button() != 0) {
         return super.mouseClicked(click, doubled);
      }

      double amount149 = click.x();
      double amount150 = click.y();
      if (d(this.o, amount149, amount150)) {
         this.a_recovered3.cv = false;
         this.cv();
         return true;
      }

      if (this.al_recovered1 == 9) {
         if (d(this.bg, amount149, amount150)) {
            this.a_recovered3.b();
            this.he();
            return true;
         }

         if (d(this.ci, amount149, amount150)) {
            if (!this.a_recovered3.cv) {
               SkinFeature skinFeature4 = a_method162();
               this.a_recovered3.af(skinFeature4 == null ? "" : skinFeature4.cp());
               this.a_recovered3.cv = true;
               UiFeedback.a(UiFeedback.State.PRESS);
            }

            return true;
         }

         this.a_recovered3.cv = false;
      }

      for (int index11 = 0; index11 < ad.length; index11++) {
         if (d(this.j[index11], amount149, amount150)) {
            this.d(ad[index11], true);
            return true;
         }
      }

      for (float[] values22 : this.g) {
         if (d(values22, amount149, amount150)) {
            int value50 = (int)values22[4];
            if (value50 == this.aj) {
               this.c(value50);
            } else {
               this.b(value50);
            }

            return true;
         }
      }

      if (a_method157(a_recovered1[this.al_recovered1].colour()) instanceof SettingTypes.ColorChoiceSetting colorChoiceSetting3) {
         for (int index12 = 0; index12 < this.c.length && index12 < colorChoiceSetting3.b().length; index12++) {
            if (d(this.c[index12], amount149, amount150)) {
               a(a_recovered1[this.al_recovered1].colour(), colorChoiceSetting3.b()[index12], true);
               UiFeedback.a(UiFeedback.State.PRESS);
               return true;
            }
         }
      }

      this.gq = true;
      this.t = amount149;
      this.i = amount150;
      return true;
   }

   private static void a(WorldModelRenderer worldModelRenderer6, EffectGeometry effectGeometry5, boolean enabled18) {
      PoseStack matrices8 = worldModelRenderer6.a_method286();
      worldModelRenderer6.a(1, -2301206);
      matrices8.pushPose();
      matrices8.mulPose(Axis.XP.rotationDegrees(90.0F));
      worldModelRenderer6.a(0.15F, 0.0139999995F, 44, 10);
      matrices8.popPose();
      matrices8.pushPose();
      matrices8.mulPose(Axis.ZP.rotationDegrees(-45.0F));
      worldModelRenderer6.a(-0.16500002F, -0.011999999F, -0.011999999F, 0.16500002F, 0.011999999F, 0.011999999F);
      matrices8.popPose();
      if (enabled18) {
         effectGeometry5.a(matrices8.last(), 0.0F, 0.0F, -0.050000004F, 0.36000004F, EffectRenderLayers.c(16777215, 0.06999999F), 0, 0.0F);
      }
   }

   public double @Nullable [] a_method163() {
      for (float[] values23 : this.g) {
         if ((int)values23[4] == this.aj) {
            return new double[]{values23[0] + values23[2] / 2.0, values23[1] + values23[3] / 2.0};
         }
      }

      return null;
   }

   static {
      for (WardrobeScreen.Data data11 : a_recovered1) {
         e.add(data11.look());
      }
   }

   @Override
   public boolean charTyped(CharacterEvent input) {
      return this.a_recovered5.cn() && this.a_recovered5.b(input.codepoint()) ? true : this.a_recovered3.b(input) || super.charTyped(input);
   }

   private void cv() {
      if (this.a_recovered5.ac() == this.al_recovered1) {
         this.a_recovered5.hz();
      } else {
         this.gl();
      }
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent click) {
      this.gq = false;
      if (!this.a_recovered5.bu() && (!this.a_recovered5.cw() || !this.a_recovered5.a(click.x(), click.y(), Canvas.j()))) {
         return super.mouseReleased(click);
      }

      this.a_recovered5.b(click.x(), click.y(), Canvas.j(), click.button(), this.v(click.modifiers()));
      return true;
   }

   private static float[] c(float amount151, float amount152) {
      float amount153 = 1.5F * ((float)Math.cos(amount152) - 1.0F) - 0.3F;
      return new float[]{amount153 * (float)Math.sin(lw), amount151 + 1.5F * (float)Math.sin(amount152), amount153 * (float)Math.cos(lw)};
   }

   public int s() {
      return this.a_recovered5.ap();
   }

   public @Nullable String dt() {
      return this.a_recovered5.dr();
   }

   private void hm() {
      if (ClientSettings.t && (this.aj != this.ul || this.al_recovered1 != this.kb) && !(Math.abs(this.bj.eg - this.aj) > 0.05F)) {
         this.ul = this.aj;
         this.kb = this.al_recovered1;
         WardrobeScreen.Data data12 = a_recovered1[this.al_recovered1];
         String text19 = Translations.a("qjangle.wardrobe.narrate", Translations.y(data12.name()), a(data12, this.aj), this.aj, a_method159(data12).length);
         if (this.minecraft != null) {
            ClientSettings.lh++;
            if (!(this.minecraft.getNarrator() instanceof NarratorDuck narratorDuck && narratorDuck.qjangle$speak(text19))) {
               this.minecraft.getNarrator().saySystemNow(Component.literal(text19));
            }
         }
      }
   }

   @Override
   public void mouseMoved(double mouseX, double mouseY) {
      this.a_recovered5.a(mouseX, mouseY, Canvas.j(), this.v(0));
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
      if (this.a_recovered5.bu()) {
         this.a_recovered5.a(click.x(), click.y(), Canvas.j(), this.v(click.modifiers()));
         return true;
      }

      if (!this.gq) {
         return super.mouseDragged(click, offsetX, offsetY);
      }

      double amount154 = 0.44999999999999996;
      this.oe = this.oe + (float)((click.x() - this.t) * amount154);
      this.uf = Math.max(-15.0F, Math.min(45.0F, this.uf + (float)((click.y() - this.i) * amount154 * 0.6000000000000001)));
      this.t = click.x();
      this.i = click.y();
      return true;
   }

   private static boolean d(float @Nullable [] values24, double amount155, double amount156) {
      return values24 != null && amount155 >= values24[0] && amount155 <= values24[0] + values24[2] && amount156 >= values24[1] && amount156 <= values24[1] + values24[3];
   }

   public void gl() {
      az = true;
      if (this.a_recovered5.ac() != this.al_recovered1) {
         this.a_recovered5.a(this.al_recovered1, a_recovered1[this.al_recovered1].feature(), a_recovered1[this.al_recovered1].name(), e);
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (verticalAmount == 0.0) {
         return false;
      }

      float amount157 = Canvas.j();
      if (this.a_recovered5.cw() && this.a_recovered5.a(mouseX, mouseY, amount157)) {
         this.a_recovered5.a(mouseX, mouseY, amount157, verticalAmount);
         return true;
      }

      int value51 = verticalAmount > 0.0 ? -1 : 1;
      if (mouseX < this.fz) {
         this.t(value51);
      } else {
         this.b(this.aj + value51);
      }

      return true;
   }

   @Override
   public boolean keyPressed(KeyEvent input) {
      int value52 = input.key();
      if (this.a_recovered3.cv) {
         if (value52 == 257 || value52 == 335) {
            this.he();
         } else if (value52 == 256) {
            this.a_recovered3.cv = false;
         } else {
            this.a_recovered3.a(input);
         }

         return true;
      } else {
         if (this.a_recovered5.cw()) {
            if (this.a_recovered5.cn() && this.a_recovered5.c(value52, this.v(input.modifiers()))) {
               return true;
            }

            if (value52 == 256) {
               this.a_recovered5.hz();
               return true;
            }
         }

         if (value52 == 265) {
            this.b(this.aj - 1);
         } else if (value52 == 264) {
            this.b(this.aj + 1);
         } else if (value52 == 263) {
            this.t(-1);
         } else if (value52 == 262 || value52 == 258) {
            this.t(1);
         } else if (value52 != 257 && value52 != 335 && value52 != 32) {
            if (value52 != 259) {
               return super.keyPressed(input);
            }

            this.at();
         } else {
            this.c(this.aj);
         }

         return true;
      }
   }

   private record Data(String feature, String look, String colour, String name) {
   }

   private record Data2(int slot, Enum[] looks, float[][] entries, int front, int rgb, int accent, float time, float cy, boolean still) {
   }
}
