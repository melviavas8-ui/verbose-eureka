package uwukozhurok.daamky.loader;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.Objective;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

public final class QjangleHooks {
   public static volatile QjangleHooks.Hud hud = (context, tickCounter) -> {};
   public static volatile QjangleHooks.Stop stop = () -> {};
   public static volatile Runnable beforeGui = () -> {};
   public static final Runnable NO_FRAME = () -> {};
   public static volatile Runnable frame = NO_FRAME;
   public static final QjangleHooks.GuiDraw NO_GUI_DRAW = new QjangleHooks.GuiDraw() {
      @Override
      public void draw(RenderPipeline renderPipeline) {
      }

      @Override
      public void passEnd() {
      }
   };
   public static volatile QjangleHooks.GuiDraw guiDraw = NO_GUI_DRAW;
   public static volatile QjangleHooks.Handler a_recovered1 = (identifier, shaderType) -> null;
   public static volatile QjangleHooks.ScreenHook screen = (screen2, enabled) -> screen2;
   public static volatile Runnable leavingWorld = () -> {};
   public static volatile QjangleHooks.Tick tick = client2 -> {};
   public static volatile QjangleHooks.Key key = text2 -> {};
   public static volatile QjangleHooks.RawKey rawKey = (value, value2, value3) -> {};
   public static volatile boolean hideVanillaEffects;
   public static volatile QjangleHooks.@Nullable GuiPart hotbar;
   public static volatile QjangleHooks.@Nullable GuiPart itemName;
   public static volatile @Nullable Predicate<net.minecraft.world.entity.Entity> bodies;
   public static volatile int bossOffset;
   public static final QjangleHooks.Shift a_recovered2 = text3 -> null;
   public static volatile QjangleHooks.Shift shift = a_recovered2;
   public static volatile QjangleHooks.@Nullable Orbit orbit;
   public static final QjangleHooks.Look NO_LOOK = (amount, amount2) -> false;
   public static volatile QjangleHooks.@Nullable HeldItem heldItem;
   public static volatile int heldEntity = -1;
   public static volatile QjangleHooks.@Nullable Pose attackPose;
   public static volatile QjangleHooks.Look look = NO_LOOK;
   public static volatile QjangleHooks.@Nullable Board scoreboard;
   public static volatile QjangleHooks.@Nullable Bosses bossbar;
   public static volatile QjangleHooks.@Nullable Tab tab;
   public static volatile QjangleHooks.@Nullable Inventory inventory;
   public static volatile QjangleHooks.@Nullable Totem totem;
   public static volatile QjangleHooks.@Nullable Nametag nametag;
   public static volatile QjangleHooks.@Nullable MouseButton mouseButton;
   public static volatile QjangleHooks.@Nullable ItemPhysics itemPhysics;
   public static volatile boolean streamer;
   public static volatile QjangleHooks.@Nullable ChatMouse chatMouse;
   public static final QjangleHooks.Projection a_recovered3 = matrix4f -> matrix4f;
   public static volatile QjangleHooks.Projection projection = a_recovered3;
   public static volatile float stretchX = 1.0F;
   public static volatile float handStretch = 1.0F;
   public static final Runnable f = () -> {};
   public static volatile Runnable beforeHand = f;
   public static volatile QjangleHooks.@Nullable Pose pose;
   public static volatile QjangleHooks.@Nullable Cosmetics cosmetics;
   public static volatile QjangleHooks.@Nullable Models models;
   public static volatile QjangleHooks.@Nullable Skin skin;
   public static volatile QjangleHooks.@Nullable HandWear handWear;
   public static final Matrix4f handBase = new Matrix4f();
   public static final Matrix3f handBaseNormal = new Matrix3f();
   public static volatile float handSwing;
   public static volatile float handEquip;
   public static volatile QjangleHooks.@Nullable Weather weather;
   public static volatile QjangleHooks.@Nullable Optimize optimize;
   public static volatile Predicate<net.minecraft.client.input.KeyEvent> emoteKey = keyInput -> false;
   public static volatile Predicate<net.minecraft.client.input.KeyEvent> shadeKey = keyInput2 -> false;
   public static volatile QjangleHooks.@Nullable Chat chat;
   public static volatile boolean hideVanillaCrosshair;
   public static volatile boolean debugCrosshair;
   public static final QjangleHooks.EnvAttribute NO_ENV = (result, result2, result3) -> result3;
   public static volatile QjangleHooks.EnvAttribute environment = NO_ENV;
   public static volatile @Nullable LongUnaryOperator dayTime;
   public static final QjangleHooks.Light NO_LIGHT = (value4, amount3) -> amount3;
   public static volatile QjangleHooks.Light light = NO_LIGHT;
   public static final QjangleHooks.Fog NO_FOG = (amount4, amount5) -> amount4;
   public static volatile QjangleHooks.Fog fog = NO_FOG;
   public static final QjangleHooks.Fov NO_FOV = (amount6, enabled2) -> amount6;
   public static volatile QjangleHooks.Fov fov = NO_FOV;
   public static volatile double turnScale = 1.0;
   public static final QjangleHooks.Scroll NO_SCROLL = amount7 -> false;
   public static volatile QjangleHooks.Scroll scroll = NO_SCROLL;
   public static volatile BooleanSupplier zoomHeld = () -> false;
   public static volatile QjangleHooks.@Nullable Hands hands;
   public static volatile QjangleHooks.@Nullable HandSkin handSkin;
   public static volatile QjangleHooks.@Nullable Swing swing;
   public static volatile QjangleHooks.OverlayRender loadingOverlay = (splashOverlay, context2, value5, value6, amount8) -> false;
   public static boolean vanillaOverlay;
   public static volatile QjangleHooks.ScreenRender loadingScreen = (screen3, context3, value7, value8, amount9) -> false;
   public static volatile @Nullable ServerData connectTarget;
   public static volatile QjangleHooks.@Nullable NoRender noRender;
   public static volatile QjangleHooks.@Nullable Sprint sprint;
   public static volatile boolean volumeFog;
   public static final Vector4f fogColour = new Vector4f(0.75F, 0.85F, 1.0F, 1.0F);
   private static Map<String, Runnable> h;

   private QjangleHooks() {
   }

   public static void a(GuiGraphics context4, String text5) {
      context4.pose().pushMatrix();
      float[] values = shift.at(text5);
      if (values != null) {
         context4.pose().translate(values[0], values[1]);
      }
   }

   public static int d(int value10) {
      float amount10 = handStretch;
      return amount10 == 1.0F ? value10 : Math.max(1, Math.round(value10 / amount10));
   }

   static synchronized void go() {
      HashMap entries = new HashMap();

      for (Field field : QjangleHooks.class.getDeclaredFields()) {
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
      boolean render(GuiGraphics context5, Objective scoreboardObjective);
   }

   @FunctionalInterface
   public interface Bosses {
      boolean render(GuiGraphics context6);
   }

   public interface Chat {
      void before(GuiGraphics context7, List items, int value11, int value12, boolean enabled3);

      void after(GuiGraphics context8);

      float offset();

      float alpha(Line visible, float amount11);

      boolean fill(GuiGraphics context9, int value13, int value14, int value15, int value16, int value17);

      boolean tag(GuiGraphics context10, int value18, int value19, int value20, int value21, int value22);

      boolean input(GuiGraphics context11, int value23, int value24, int value25, int value26);

      int inputInset();

      Component incoming(Component text6, List items2, List items3);

      int history();
   }

   public interface ChatMouse {
      boolean mouse(int value27, double amount12, double amount13, int value28, int value29);

      void render(GuiGraphics context12, int value30, int value31);

      default void cancel() {}
   }

   public interface Cosmetics {
      void submit(PlayerModel playerEntityModel, PoseStack matrices, SubmitNodeCollector orderedRenderCommandQueue, int value32, AvatarRenderState playerEntityRenderState);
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
      boolean render(GuiGraphics context13, @Nullable DeltaTracker tickCounter2);
   }

   public interface HandSkin {
      @Nullable RenderType type(Identifier identifier2);

      int tint();
   }

   public interface HandWear {
      void arm(ModelPart modelPart, PoseStack matrices2, SubmitNodeCollector orderedRenderCommandQueue2, int value33, boolean enabled5);
   }

   @FunctionalInterface
   public interface Hands {
      void apply(PoseStack matrices3, boolean enabled6, boolean enabled7);
   }

   @FunctionalInterface
   public interface HeldItem {
      boolean render(ItemStack itemStack, ItemDisplayContext itemDisplayContext, PoseStack matrices4, SubmitNodeCollector orderedRenderCommandQueue3, int value34);
   }

   @FunctionalInterface
   public interface Hud {
      void render(GuiGraphics context14, DeltaTracker tickCounter3);
   }

   public interface Inventory {
      boolean background(GuiGraphics context15, Screen screen4);

      void begin(GuiGraphics context16, Screen screen5);

      void end(GuiGraphics context17, Screen screen6);

      boolean slot(GuiGraphics context18, Slot slot2, boolean enabled8);
   }

   @FunctionalInterface
   public interface ItemPhysics {
      boolean place(PoseStack matrices5, ItemEntityRenderState itemEntityRenderState, boolean enabled9, boolean enabled10);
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

      void draw(LivingEntityRenderState livingEntityRenderState2, EntityModel entityModel, PoseStack matrices6, SubmitNodeCollector orderedRenderCommandQueue4);

      boolean keeps(RenderLayer featureRenderer);

      boolean arm(ModelPart modelPart2, PoseStack matrices7, SubmitNodeCollector orderedRenderCommandQueue5, int value37, boolean enabled11);

      boolean armsTaken();
   }

   @FunctionalInterface
   public interface MouseButton {
      void button(int value38, int value39);
   }

   @FunctionalInterface
   public interface Nametag {
      boolean take(Entity entity2, Component text9, @Nullable Component text10, boolean enabled12);
   }

   @FunctionalInterface
   public interface Handler {
      String d(Identifier identifier3, ShaderType shaderType2);
   }

   public interface NoRender {
      boolean fire();

      boolean worn();

      boolean dropBlend(Holder registryEntry);

      boolean dropFog(Object result7);

      boolean clearFluidFog();
   }

   public interface Optimize {
      boolean entityHidden(Entity entity3, double amount20, double amount21, double amount22);

      boolean blockEntityHidden(BlockEntity blockEntity);

      boolean layer(Object result8, LivingEntityRenderState livingEntityRenderState3);

      boolean plainSkin(double amount23);

      int itemCopies(int value40, Entity entity4);

      double displayReach(Display displayEntity);

      void blockChanged(BlockPos blockPos, BlockState blockState, BlockState blockState2);
   }

   @FunctionalInterface
   public interface Orbit {
      float @Nullable [] at(float amount24, float amount25);
   }

   @FunctionalInterface
   public interface OverlayRender {
      boolean render(LoadingOverlay splashOverlay2, GuiGraphics context19, int value41, int value42, float amount26);
   }

   public interface Pose {
      void apply(PlayerModel playerEntityModel2, AvatarRenderState playerEntityRenderState2);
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
      boolean render(Screen screen8, GuiGraphics context20, int value46, int value47, float amount27);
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

      void draw(PlayerModel playerEntityModel3, PoseStack matrices8, SubmitNodeCollector orderedRenderCommandQueue6, int value48, AvatarRenderState playerEntityRenderState3);

      PlayerSkin skin(PlayerSkin skinTextures);

      boolean arm(ModelPart modelPart3, PoseStack matrices9, SubmitNodeCollector orderedRenderCommandQueue7, int value49, boolean enabled14, boolean enabled15, Identifier identifier4);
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
      boolean swing(PoseStack matrices10, float amount29, boolean enabled16);
   }

   @FunctionalInterface
   public interface Tab {
      boolean render(GuiGraphics context21);
   }

   @FunctionalInterface
   public interface Tick {
      void tick(Minecraft client3);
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
