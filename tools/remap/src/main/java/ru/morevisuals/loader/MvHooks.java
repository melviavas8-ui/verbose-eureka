package ru.morevisuals.loader;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.ShaderType;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import java.util.function.LongUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

public final class MvHooks {
   public static volatile MvHooks.Hud hud = (context, tickCounter) -> {};
   public static volatile MvHooks.Stop stop = () -> {};
   public static volatile Runnable beforeGui = () -> {};
   public static final Runnable NO_FRAME = () -> {};
   public static volatile Runnable frame = NO_FRAME;
   public static final MvHooks.GuiDraw NO_GUI_DRAW = new MvHooks.GuiDraw() {
      @Override
      public void draw(RenderPipeline renderPipeline) {
      }

      @Override
      public void passEnd() {
      }
   };
   public static volatile MvHooks.GuiDraw guiDraw = NO_GUI_DRAW;
   public static volatile MvHooks.Handler a_recovered1 = (identifier, shaderType) -> null;
   public static volatile MvHooks.ScreenHook screen = (screen2, enabled) -> screen2;
   public static volatile Runnable leavingWorld = () -> {};
   public static volatile MvHooks.Tick tick = client2 -> {};
   public static volatile MvHooks.Key key = text2 -> {};
   public static volatile MvHooks.RawKey rawKey = (value, value2, value3) -> {};
   public static volatile boolean hideVanillaEffects;
   public static volatile MvHooks.@Nullable GuiPart hotbar;
   public static volatile MvHooks.@Nullable GuiPart itemName;
   public static volatile @Nullable Predicate<net.minecraft.entity.Entity> bodies;
   public static volatile int bossOffset;
   public static final MvHooks.Shift a_recovered2 = text3 -> null;
   public static volatile MvHooks.Shift shift = a_recovered2;
   public static volatile MvHooks.@Nullable Orbit orbit;
   public static final MvHooks.Look NO_LOOK = (amount, amount2) -> false;
   public static volatile MvHooks.@Nullable HeldItem heldItem;
   public static volatile int heldEntity = -1;
   public static volatile MvHooks.@Nullable Pose attackPose;
   public static volatile MvHooks.Look look = NO_LOOK;
   public static volatile MvHooks.@Nullable Board scoreboard;
   public static volatile MvHooks.@Nullable Bosses bossbar;
   public static volatile MvHooks.@Nullable Tab tab;
   public static volatile MvHooks.@Nullable Inventory inventory;
   public static volatile MvHooks.@Nullable Totem totem;
   public static volatile MvHooks.@Nullable Nametag nametag;
   public static volatile MvHooks.@Nullable MouseButton mouseButton;
   public static volatile MvHooks.@Nullable ItemPhysics itemPhysics;
   public static volatile boolean streamer;
   public static volatile MvHooks.@Nullable ChatMouse chatMouse;
   public static final MvHooks.Projection a_recovered3 = matrix4f -> matrix4f;
   public static volatile MvHooks.Projection projection = a_recovered3;
   public static volatile float stretchX = 1.0F;
   public static volatile float handStretch = 1.0F;
   public static final Runnable f = () -> {};
   public static volatile Runnable beforeHand = f;
   public static volatile MvHooks.@Nullable Pose pose;
   public static volatile MvHooks.@Nullable Cosmetics cosmetics;
   public static volatile MvHooks.@Nullable Models models;
   public static volatile MvHooks.@Nullable Skin skin;
   public static volatile MvHooks.@Nullable HandWear handWear;
   public static final Matrix4f handBase = new Matrix4f();
   public static final Matrix3f handBaseNormal = new Matrix3f();
   public static volatile float handSwing;
   public static volatile float handEquip;
   public static volatile MvHooks.@Nullable Weather weather;
   public static volatile MvHooks.@Nullable Optimize optimize;
   public static volatile Predicate<net.minecraft.client.input.KeyInput> emoteKey = keyInput -> false;
   public static volatile Predicate<net.minecraft.client.input.KeyInput> shadeKey = keyInput2 -> false;
   public static volatile MvHooks.@Nullable Chat chat;
   public static volatile boolean hideVanillaCrosshair;
   public static volatile boolean debugCrosshair;
   public static final MvHooks.EnvAttribute NO_ENV = (result, result2, result3) -> result3;
   public static volatile MvHooks.EnvAttribute environment = NO_ENV;
   public static volatile @Nullable LongUnaryOperator dayTime;
   public static final MvHooks.Light NO_LIGHT = (value4, amount3) -> amount3;
   public static volatile MvHooks.Light light = NO_LIGHT;
   public static final MvHooks.Fog NO_FOG = (amount4, amount5) -> amount4;
   public static volatile MvHooks.Fog fog = NO_FOG;
   public static final MvHooks.Fov NO_FOV = (amount6, enabled2) -> amount6;
   public static volatile MvHooks.Fov fov = NO_FOV;
   public static volatile double turnScale = 1.0;
   public static final MvHooks.Scroll NO_SCROLL = amount7 -> false;
   public static volatile MvHooks.Scroll scroll = NO_SCROLL;
   public static volatile BooleanSupplier zoomHeld = () -> false;
   public static volatile MvHooks.@Nullable Hands hands;
   public static volatile MvHooks.@Nullable HandSkin handSkin;
   public static volatile MvHooks.@Nullable Swing swing;
   public static volatile MvHooks.OverlayRender loadingOverlay = (splashOverlay, context2, value5, value6, amount8) -> false;
   public static boolean vanillaOverlay;
   public static volatile MvHooks.ScreenRender loadingScreen = (screen3, context3, value7, value8, amount9) -> false;
   public static volatile @Nullable ServerInfo connectTarget;
   public static volatile MvHooks.@Nullable NoRender noRender;
   public static volatile MvHooks.@Nullable Sprint sprint;
   public static volatile boolean volumeFog;
   public static final Vector4f fogColour = new Vector4f(0.75F, 0.85F, 1.0F, 1.0F);
   private static Map<String, Runnable> h;

   private MvHooks() {
   }

   public static void a(DrawContext context4, String text5) {
      context4.getMatrices().pushMatrix();
      float[] values = shift.at(text5);
      if (values != null) {
         context4.getMatrices().translate(values[0], values[1]);
      }
   }

   public static int d(int value10) {
      float amount10 = handStretch;
      return amount10 == 1.0F ? value10 : Math.max(1, Math.round(value10 / amount10));
   }

   static synchronized void go() {
      HashMap entries = new HashMap();

      for (Field field : MvHooks.class.getDeclaredFields()) {
         int modifiers = field.getModifiers();
         if (Modifier.isStatic(modifiers) && !Modifier.isFinal(modifiers) && !Modifier.isPrivate(modifiers)) {
            try {
               entries.put(field, field.get(null));
            } catch (IllegalAccessException illegalAccessException) {
               throw new IllegalStateException(illegalAccessException);
            }
         }
      }

      h = entries;
   }

   static synchronized boolean br() {
      if (h == null) {
         return false;
      }

      for (Entry entry2 : h.entrySet()) {
         try {
            ((Field)entry2.getKey()).set(null, entry2.getValue());
         } catch (IllegalAccessException illegalAccessException2) {
            throw new IllegalStateException(illegalAccessException2);
         }
      }

      return true;
   }

   @FunctionalInterface
   public interface Board {
      boolean render(DrawContext context5, ScoreboardObjective scoreboardObjective);
   }

   @FunctionalInterface
   public interface Bosses {
      boolean render(DrawContext context6);
   }

   public interface Chat {
      void before(DrawContext context7, List items, int value11, int value12, boolean enabled3);

      void after(DrawContext context8);

      float offset();

      float alpha(Visible visible, float amount11);

      boolean fill(DrawContext context9, int value13, int value14, int value15, int value16, int value17);

      boolean tag(DrawContext context10, int value18, int value19, int value20, int value21, int value22);

      boolean input(DrawContext context11, int value23, int value24, int value25, int value26);

      int inputInset();

      Text incoming(Text text6, List items2, List items3);

      int history();
   }

   public interface ChatMouse {
      boolean mouse(int value27, double amount12, double amount13, int value28, int value29);

      void render(DrawContext context12, int value30, int value31);
   }

   public interface Cosmetics {
      void submit(PlayerEntityModel playerEntityModel, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int value32, PlayerEntityRenderState playerEntityRenderState);
   }

   @FunctionalInterface
   public interface EnvAttribute {
      Object adjust(Object result4, Object result5, Object result6);
   }

   @FunctionalInterface
   public interface Fog {
      float renderStart(float amount14, float amount15);
   }

   @FunctionalInterface
   public interface Fov {
      float adjust(float amount16, boolean enabled4);
   }

   public interface GuiDraw {
      void draw(RenderPipeline renderPipeline2);

      void passEnd();
   }

   @FunctionalInterface
   public interface GuiPart {
      boolean render(DrawContext context13, @Nullable RenderTickCounter tickCounter2);
   }

   public interface HandSkin {
      @Nullable RenderLayer type(Identifier identifier2);

      int tint();
   }

   public interface HandWear {
      void arm(ModelPart modelPart, MatrixStack matrices2, OrderedRenderCommandQueue orderedRenderCommandQueue2, int value33, boolean enabled5);
   }

   @FunctionalInterface
   public interface Hands {
      void apply(MatrixStack matrices3, boolean enabled6, boolean enabled7);
   }

   @FunctionalInterface
   public interface HeldItem {
      boolean render(ItemStack itemStack, ItemDisplayContext itemDisplayContext, MatrixStack matrices4, OrderedRenderCommandQueue orderedRenderCommandQueue3, int value34);
   }

   @FunctionalInterface
   public interface Hud {
      void render(DrawContext context14, RenderTickCounter tickCounter3);
   }

   public interface Inventory {
      boolean background(DrawContext context15, Screen screen4);

      void begin(DrawContext context16, Screen screen5);

      void end(DrawContext context17, Screen screen6);

      boolean slot(DrawContext context18, Slot slot2, boolean enabled8);
   }

   @FunctionalInterface
   public interface ItemPhysics {
      boolean place(MatrixStack matrices5, ItemEntityRenderState itemEntityRenderState, boolean enabled9, boolean enabled10);
   }

   @FunctionalInterface
   public interface Key {
      void pressed(String text7);
   }

   @FunctionalInterface
   public interface Light {
      float adjust(int value36, float amount17);
   }

   @FunctionalInterface
   public interface Look {
      boolean turn(double amount18, double amount19);
   }

   public interface Models {
      boolean wants(LivingEntityRenderState livingEntityRenderState);

      void draw(LivingEntityRenderState livingEntityRenderState2, EntityModel entityModel, MatrixStack matrices6, OrderedRenderCommandQueue orderedRenderCommandQueue4);

      boolean keeps(FeatureRenderer featureRenderer);

      boolean arm(ModelPart modelPart2, MatrixStack matrices7, OrderedRenderCommandQueue orderedRenderCommandQueue5, int value37, boolean enabled11);

      boolean armsTaken();
   }

   @FunctionalInterface
   public interface MouseButton {
      void button(int value38, int value39);
   }

   @FunctionalInterface
   public interface Nametag {
      boolean take(Entity entity2, Text text9, @Nullable Text text10, boolean enabled12);
   }

   @FunctionalInterface
   public interface Handler {
      String d(Identifier identifier3, ShaderType shaderType2);
   }

   public interface NoRender {
      boolean fire();

      boolean worn();

      boolean dropBlend(RegistryEntry registryEntry);

      boolean dropFog(Object result7);

      boolean clearFluidFog();
   }

   public interface Optimize {
      boolean entityHidden(Entity entity3, double amount20, double amount21, double amount22);

      boolean blockEntityHidden(BlockEntity blockEntity);

      boolean layer(Object result8, LivingEntityRenderState livingEntityRenderState3);

      boolean plainSkin(double amount23);

      int itemCopies(int value40, Entity entity4);

      double displayReach(DisplayEntity displayEntity);

      void blockChanged(BlockPos blockPos, BlockState blockState, BlockState blockState2);
   }

   @FunctionalInterface
   public interface Orbit {
      float @Nullable [] at(float amount24, float amount25);
   }

   @FunctionalInterface
   public interface OverlayRender {
      boolean render(SplashOverlay splashOverlay2, DrawContext context19, int value41, int value42, float amount26);
   }

   public interface Pose {
      void apply(PlayerEntityModel playerEntityModel2, PlayerEntityRenderState playerEntityRenderState2);
   }

   public interface Projection {
      Matrix4f adjust(Matrix4f matrix4f2);
   }

   @FunctionalInterface
   public interface RawKey {
      void key(int value43, int value44, int value45);
   }

   @FunctionalInterface
   public interface ScreenHook {
      Screen replace(@Nullable Screen screen7, boolean enabled13);
   }

   @FunctionalInterface
   public interface ScreenRender {
      boolean render(Screen screen8, DrawContext context20, int value46, int value47, float amount27);
   }

   @FunctionalInterface
   public interface Scroll {
      boolean consume(double amount28);
   }

   @FunctionalInterface
   public interface Shift {
      float @Nullable [] at(String text11);
   }

   public interface Skin {
      boolean takes(LivingEntityRenderState livingEntityRenderState4);

      void draw(PlayerEntityModel playerEntityModel3, MatrixStack matrices8, OrderedRenderCommandQueue orderedRenderCommandQueue6, int value48, PlayerEntityRenderState playerEntityRenderState3);

      SkinTextures skin(SkinTextures skinTextures);

      boolean arm(ModelPart modelPart3, MatrixStack matrices9, OrderedRenderCommandQueue orderedRenderCommandQueue7, int value49, boolean enabled14, boolean enabled15, Identifier identifier4);
   }

   public interface Sprint {
      boolean hold();

      boolean forward();
   }

   @FunctionalInterface
   public interface Stop {
      void stopping();
   }

   @FunctionalInterface
   public interface Swing {
      boolean swing(MatrixStack matrices10, float amount29, boolean enabled16);
   }

   @FunctionalInterface
   public interface Tab {
      boolean render(DrawContext context21);
   }

   @FunctionalInterface
   public interface Tick {
      void tick(MinecraftClient client3);
   }

   public interface Totem {
      void used(Entity entity5);

      boolean replacesParticles();
   }

   public interface Weather {
      float rain(float amount30);

      float thunder(float amount31);

      boolean ownPrecipitation();

      boolean ownClouds();

      void fog(Vector4f vector4f);

      default boolean coversFootDust(double amount32, double amount33, double amount34) {
         return false;
      }
   }
}
