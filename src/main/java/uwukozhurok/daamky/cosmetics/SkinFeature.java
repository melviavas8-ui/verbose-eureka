package uwukozhurok.daamky.cosmetics;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public final class SkinFeature extends Feature implements QjangleHooks.Skin {
   private @Nullable PlayerSkin a_recovered1;
   private SettingTypes.EnumSetting bb;
   private SettingTypes.StringSetting a_recovered2;
   private volatile @Nullable PlayerSkin e;
   public static final String ac = "cosmetic.skin";
   private SettingTypes.BooleanSetting k_recovered1;
   private static final int vy = -19533;
   private SettingTypes.FloatSetting bo;
   private static final double k_recovered2 = 12.0;
   private final Map aq = new HashMap();
   private String ep = "";
   private volatile SkinFeature.Mode2 a_recovered3 = SkinFeature.Mode2.NONE;
   public static final RenderPipeline l = RenderPipeline.builder()
      .withLocation(ModRenderPipelines.a("pipeline/world_skin"))
      .withVertexShader(ModRenderPipelines.a("core/world_skin"))
      .withFragmentShader(ModRenderPipelines.a("core/world_skin"))
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withSampler("Sampler0")
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS)
      .build();
   private SettingTypes.BooleanSetting az;
   private @Nullable PlayerSkin c;
   private volatile int up;
   public int da;
   private static final int bq = -1;
   private @Nullable PlayerSkin b_recovered2;
   private static final Map ai = new HashMap();
   public int bv;
   private static final Logger b_recovered1 = LoggerFactory.getLogger("Daamky/skin");

   public SkinFeature() {
      super(
         FeatureDescriptor.b("cosmetic.skin")
            .a(FeatureCategory.COSMETICS)
            .a("user")
            .a(1, 1)
            .b("skinlayers3d")
            .c(
               "skin",
               "skins",
               "hd skin",
               "anime",
               "realistic",
               "comic",
               "nick",
               "скин",
               "скины",
               "hd скин",
               "улучшатель",
               "аниме",
               "реализм",
               "реалистичный",
               "комикс",
               "скин по нику",
               "ник",
               "второй слой"
            )
            .a()
      );
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.bb = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", SkinFeature.Mode.class, SkinFeature.Mode.ANIME));
      this.bo = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".round", 0.4F, 1.6F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %")
      );
      this.k_recovered1 = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".others", true));
      this.az = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hand", true));
      this.a_recovered2 = (SettingTypes.StringSetting)configManager.a_method105(new SettingTypes.StringSetting(this.featureId() + ".nick", "", 16));
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      QjangleHooks.skin = this;
      subscriptions.a(ClientTickChannel.a, client2 -> this.hi());
      this.hi();
   }

   @Override
   protected void ah() {
      if (QjangleHooks.skin == this) {
         QjangleHooks.skin = null;
      }
   }

   public static RenderType e(Identifier identifier) {
      RenderType renderLayer = (RenderType)ai.get(identifier);
      if (renderLayer != null) {
         return renderLayer;
      }

      if (ai.size() > 512) {
         ai.clear();
      }

      renderLayer = RenderType.create(
         "qjangle_skin", RenderSetup.builder(l).withTexture("Sampler0", identifier, () -> RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)).createRenderSetup()
      );
      ai.put(identifier, renderLayer);
      return renderLayer;
   }

   private CosmeticMesh a(boolean enabled, SkinFeature.Mode mode) {
      boolean enabled2 = mode == SkinFeature.Mode.MODEL;
      int value = enabled2 ? 0 : Math.round((Float)this.bo.a() * 100.0F);
      int value2 = (value << 1 | (enabled ? 1 : 0)) << 1 | (enabled2 ? 1 : 0);
      CosmeticMesh cosmeticMesh = (CosmeticMesh)this.aq.get(value2);
      if (cosmeticMesh == null) {
         if (this.aq.size() > 8) {
            this.aq.clear();
         }

         cosmeticMesh = enabled2 ? CosmeticMesh.a_method17(enabled) : CosmeticMesh.a(enabled, value / 100.0F, 2);
         this.aq.put(value2, cosmeticMesh);
      }

      return cosmeticMesh;
   }

   public SkinFeature.Mode2 a_method19() {
      return this.a_recovered3;
   }

   @Override
   public void draw(PlayerModel playerEntityModel, PoseStack matrices, SubmitNodeCollector orderedRenderCommandQueue, int value3, AvatarRenderState playerEntityRenderState) {
      RenderBudget.a(RenderBudget.b("cosmetic.skin"), ProfilingStage.WORLD);

      try {
         SkinFeature.Mode mode2 = (SkinFeature.Mode)this.bb.a();
         CosmeticMesh cosmeticMesh2 = this.a(playerEntityRenderState.skin.model() == PlayerModelType.SLIM, mode2);
         int value4 = Math.round(CosmeticLayers.k(value3) * 32767.0F) | mode2.ordinal() << 16;
         int value5 = playerEntityRenderState.hasRedOverlay ? -19533 : -1;
         CosmeticRenderer.Entry2 entry2 = CosmeticRenderer.Entry2.a();
         a(cosmeticMesh2, 0, playerEntityModel, playerEntityModel.head, playerEntityModel.hat.visible, matrices, entry2, value4, value5);
         a(cosmeticMesh2, 1, playerEntityModel, playerEntityModel.body, playerEntityModel.jacket.visible, matrices, entry2, value4, value5);
         a(cosmeticMesh2, 2, playerEntityModel, playerEntityModel.rightArm, playerEntityModel.rightSleeve.visible, matrices, entry2, value4, value5);
         a(cosmeticMesh2, 3, playerEntityModel, playerEntityModel.leftArm, playerEntityModel.leftSleeve.visible, matrices, entry2, value4, value5);
         a(cosmeticMesh2, 4, playerEntityModel, playerEntityModel.rightLeg, playerEntityModel.rightPants.visible, matrices, entry2, value4, value5);
         a(cosmeticMesh2, 5, playerEntityModel, playerEntityModel.leftLeg, playerEntityModel.leftPants.visible, matrices, entry2, value4, value5);
         if (cosmeticMesh2.pz > 0 && playerEntityModel.head.visible && playerEntityModel.body.visible) {
            a(cosmeticMesh2, playerEntityModel, matrices, entry2, value4, value5);
         }

         if (!entry2.dk()) {
            orderedRenderCommandQueue.submitCustomGeometry(new PoseStack(), e(playerEntityRenderState.skin.body().texturePath()), (entry, vertexConsumer) -> entry2.b(vertexConsumer));
         }

         this.da++;
      } catch (RuntimeException exception) {
         ClientRuntime.a_method249().a("cosmetic.skin", exception);
      } finally {
         RenderBudget.ht();
      }
   }

   public SkinFeature.Mode a_method20() {
      return (SkinFeature.Mode)this.bb.a();
   }

   static void a(CosmeticMesh cosmeticMesh3, int value6, boolean enabled3, Pose entry3, CosmeticRenderer.Handler handler, int value7, int value8) {
      int value9 = enabled3 ? cosmeticMesh3.y[value6] : cosmeticMesh3.d[value6];
      if (value9 > 0) {
         handler.z(value9 * 4);
         Matrix4f positionMatrix = entry3.pose();
         Matrix3f normalMatrix = entry3.normal();
         float amount = positionMatrix.m00();
         float amount2 = positionMatrix.m01();
         float amount3 = positionMatrix.m02();
         float amount4 = positionMatrix.m10();
         float amount5 = positionMatrix.m11();
         float amount6 = positionMatrix.m12();
         float amount7 = positionMatrix.m20();
         float amount8 = positionMatrix.m21();
         float amount9 = positionMatrix.m22();
         float amount10 = positionMatrix.m30();
         float amount11 = positionMatrix.m31();
         float amount12 = positionMatrix.m32();
         float amount13 = normalMatrix.m00();
         float amount14 = normalMatrix.m01();
         float amount15 = normalMatrix.m02();
         float amount16 = normalMatrix.m10();
         float amount17 = normalMatrix.m11();
         float amount18 = normalMatrix.m12();
         float amount19 = normalMatrix.m20();
         float amount20 = normalMatrix.m21();
         float amount21 = normalMatrix.m22();
         float[] values = cosmeticMesh3.a_recovered1[value6];
         int[] values2 = cosmeticMesh3.a_recovered2[value6];

         for (int index = 0; index < value9; index++) {
            int value10 = values2[index];

            for (int index2 = 0; index2 < 4; index2++) {
               int value11 = (index * 4 + index2) * 8;
               float amount22 = values[value11];
               float amount23 = values[value11 + 1];
               float amount24 = values[value11 + 2];
               float amount25 = values[value11 + 3];
               float amount26 = values[value11 + 4];
               float amount27 = values[value11 + 5];
               float amount28 = amount13 * amount25 + amount16 * amount26 + amount19 * amount27;
               float amount29 = amount14 * amount25 + amount17 * amount26 + amount20 * amount27;
               float amount30 = amount15 * amount25 + amount18 * amount26 + amount21 * amount27;
               float amount31 = (float)Math.sqrt(amount28 * amount28 + amount29 * amount29 + amount30 * amount30);
               if (amount31 > 1.0E-6F) {
                  amount28 /= amount31;
                  amount29 /= amount31;
                  amount30 /= amount31;
               }

               handler.a(
                  amount * amount22 + amount4 * amount23 + amount7 * amount24 + amount10,
                  amount2 * amount22 + amount5 * amount23 + amount8 * amount24 + amount11,
                  amount3 * amount22 + amount6 * amount23 + amount9 * amount24 + amount12,
                  amount28,
                  amount29,
                  amount30,
                  values[value11 + 6],
                  values[value11 + 7],
                  value8,
                  value10,
                  value7
               );
            }
         }
      }
   }

   public static RenderType a_method21() {
      return e(a_method22().body().texturePath());
   }

   @Override
   public boolean arm(ModelPart modelPart, PoseStack matrices2, SubmitNodeCollector orderedRenderCommandQueue2, int value12, boolean enabled4, boolean enabled5, Identifier identifier2) {
      if ((Boolean)this.az.a() && ClientRuntime.a_method249().c("cosmetic.skin")) {
         LocalPlayer player2 = Minecraft.getInstance().player;
         if (player2 == null) {
            return false;
         }

         PlayerSkin skin2 = player2.getSkin();
         if (!skin2.body().texturePath().equals(identifier2)) {
            return false;
         }

         RenderBudget.a(RenderBudget.b("cosmetic.skin"), ProfilingStage.WORLD);

         try {
            CosmeticMesh cosmeticMesh4 = this.a(skin2.model() == PlayerModelType.SLIM, (SkinFeature.Mode)this.bb.a());
            CosmeticRenderer.Entry2 entry22 = CosmeticRenderer.Entry2.a();
            matrices2.pushPose();
            modelPart.translateAndRotate(matrices2);
            matrices2.scale(0.0625F, 0.0625F, 0.0625F);
            a(cosmeticMesh4, enabled4 ? 2 : 3, enabled5, matrices2.last(), entry22, Math.round(CosmeticLayers.k(value12) * 32767.0F) | ((SkinFeature.Mode)this.bb.a()).ordinal() << 16, -1);
            matrices2.popPose();
            if (!entry22.dk()) {
               orderedRenderCommandQueue2.submitCustomGeometry(new PoseStack(), e(identifier2), (entry4, vertexConsumer2) -> entry22.b(vertexConsumer2));
            }

            this.bv++;
            return true;
         } catch (RuntimeException exception2) {
            ClientRuntime.a_method249().a("cosmetic.skin", exception2);
            return false;
         } finally {
            RenderBudget.ht();
         }
      } else {
         return false;
      }
   }

   public String cp() {
      return ((String)this.a_recovered2.a()).trim();
   }

   static void a(CosmeticMesh cosmeticMesh5, Matrix4f matrix4f, Matrix3f matrix3f, Matrix4f matrix4f2, Matrix3f matrix3f2, CosmeticRenderer.Handler handler2, int value13, int value14) {
      int value15 = cosmeticMesh5.pz;
      if (value15 > 0) {
         handler2.z(value15 * 4);
         float[] values3 = cosmeticMesh5.bx;
         Vector3f vector3f = new Vector3f();
         Vector3f vector3f2 = new Vector3f();
         Vector3f vector3f3 = new Vector3f();
         Vector3f vector3f4 = new Vector3f();

         for (int index3 = 0; index3 < value15; index3++) {
            int value16 = cosmeticMesh5.ar[index3];

            for (int index4 = 0; index4 < 4; index4++) {
               int value17 = (index3 * 4 + index4) * 8;
               float amount32 = cosmeticMesh5.c[index3 * 4 + index4];
               matrix4f.transformPosition(values3[value17], values3[value17 + 1], values3[value17 + 2], vector3f);
               matrix4f2.transformPosition(values3[value17], values3[value17 + 1], values3[value17 + 2], vector3f2);
               matrix3f.transform(values3[value17 + 3], values3[value17 + 4], values3[value17 + 5], vector3f3);
               matrix3f2.transform(values3[value17 + 3], values3[value17 + 4], values3[value17 + 5], vector3f4);
               float amount33 = vector3f3.x + (vector3f4.x - vector3f3.x) * amount32;
               float amount34 = vector3f3.y + (vector3f4.y - vector3f3.y) * amount32;
               float amount35 = vector3f3.z + (vector3f4.z - vector3f3.z) * amount32;
               float amount36 = (float)Math.sqrt(amount33 * amount33 + amount34 * amount34 + amount35 * amount35);
               if (amount36 > 1.0E-6F) {
                  amount33 /= amount36;
                  amount34 /= amount36;
                  amount35 /= amount36;
               }

               handler2.a(
                  vector3f.x + (vector3f2.x - vector3f.x) * amount32,
                  vector3f.y + (vector3f2.y - vector3f.y) * amount32,
                  vector3f.z + (vector3f2.z - vector3f.z) * amount32,
                  amount33,
                  amount34,
                  amount35,
                  values3[value17 + 6],
                  values3[value17 + 7],
                  value14,
                  value16,
                  value13
               );
            }
         }
      }
   }

   public static void a(SkinFeature.Mode mode3, PoseStack matrices3, CosmeticRenderer.Handler handler3, float amount37) {
      if (ClientRuntime.a_method249().b("cosmetic.skin") instanceof SkinFeature skinFeature) {
         CosmeticMesh cosmeticMesh6 = skinFeature.a(a_method22().model() == PlayerModelType.SLIM, mode3);
         float amount38 = 0.05859375F;
         int value18 = Math.round(Math.max(0.0F, Math.min(1.0F, amount37)) * 32767.0F) | mode3.ordinal() << 16;
         matrices3.pushPose();
         matrices3.translate(0.0F, 24.0F * amount38, 0.0F);
         matrices3.mulPose(Axis.XP.rotationDegrees(180.0F));
         matrices3.scale(amount38, amount38, amount38);
         float[][] values4 = new float[][]{{0.0F, 0.0F}, {0.0F, 0.0F}, {-5.0F, 2.0F}, {5.0F, 2.0F}, {-1.8999999F, 12.0F}, {1.9F, 12.0F}};

         for (int index5 = 0; index5 < 6; index5++) {
            matrices3.pushPose();
            matrices3.translate(values4[index5][0], values4[index5][1], 0.0F);
            a(cosmeticMesh6, index5, true, matrices3.last(), handler3, value18, -1);
            matrices3.popPose();
         }

         a(
            cosmeticMesh6,
            matrices3.last().pose(),
            matrices3.last().normal(),
            matrices3.last().pose(),
            matrices3.last().normal(),
            handler3,
            value18,
            -1
         );
         matrices3.popPose();
      }
   }

   private static void a(
      CosmeticMesh cosmeticMesh7, int value19, PlayerModel playerEntityModel2, ModelPart modelPart2, boolean enabled6, PoseStack matrices4, CosmeticRenderer.Handler handler4, int value20, int value21
   ) {
      if (modelPart2.visible) {
         matrices4.pushPose();
         playerEntityModel2.root().translateAndRotate(matrices4);
         modelPart2.translateAndRotate(matrices4);
         matrices4.scale(0.0625F, 0.0625F, 0.0625F);
         a(cosmeticMesh7, value19, enabled6, matrices4.last(), handler4, value20, value21);
         matrices4.popPose();
      }
   }

   private static void a(CosmeticMesh cosmeticMesh8, PlayerModel playerEntityModel3, PoseStack matrices5, CosmeticRenderer.Handler handler5, int value22, int value23) {
      matrices5.pushPose();
      playerEntityModel3.root().translateAndRotate(matrices5);
      matrices5.pushPose();
      playerEntityModel3.body.translateAndRotate(matrices5);
      matrices5.scale(0.0625F, 0.0625F, 0.0625F);
      Matrix4f matrix4f3 = new Matrix4f(matrices5.last().pose());
      Matrix3f matrix3f3 = new Matrix3f(matrices5.last().normal());
      matrices5.popPose();
      playerEntityModel3.head.translateAndRotate(matrices5);
      matrices5.scale(0.0625F, 0.0625F, 0.0625F);
      a(cosmeticMesh8, matrix4f3, matrix3f3, matrices5.last().pose(), matrices5.last().normal(), handler5, value22, value23);
      matrices5.popPose();
   }

   public void c(String text) {
      if (this.a_recovered3 == SkinFeature.Mode2.FAILED || this.a_recovered3 == SkinFeature.Mode2.NOT_FOUND) {
         this.ep = "\n";
      }

      this.a_recovered2.a_method80(text == null ? "" : text.trim());
      this.hi();
   }

   @Override
   public PlayerSkin skin(PlayerSkin skinTextures2) {
      PlayerSkin skinTextures3 = this.e;
      if (skinTextures3 == null) {
         return skinTextures2;
      }

      PlayerSkin a_recovered12 = this.a_recovered1;
      if (a_recovered12 != null && this.b_recovered2 == skinTextures2 && this.c == skinTextures3) {
         return a_recovered12;
      }

      a_recovered12 = new PlayerSkin(skinTextures3.body(), skinTextures2.cape(), skinTextures2.elytra(), skinTextures3.model(), skinTextures2.secure());
      this.b_recovered2 = skinTextures2;
      this.c = skinTextures3;
      this.a_recovered1 = a_recovered12;
      return a_recovered12;
   }

   @Override
   public boolean takes(LivingEntityRenderState livingEntityRenderState) {
      if (livingEntityRenderState instanceof AvatarRenderState playerEntityRenderState2 && !playerEntityRenderState2.isInvisible && !playerEntityRenderState2.isSpectator && !playerEntityRenderState2.appearsGlowing()) {
         Minecraft instance = Minecraft.getInstance();
         boolean enabled7 = instance.player != null && playerEntityRenderState2.id == instance.player.getId();
         return enabled7 || this.k_recovered1.a() && !(playerEntityRenderState2.distanceToCameraSq > 144.0) ? ClientRuntime.a_method249().c("cosmetic.skin") : false;
      } else {
         return false;
      }
   }

   private static PlayerSkin a_method22() {
      Minecraft instance2 = Minecraft.getInstance();
      return instance2.player != null ? instance2.player.getSkin() : DefaultPlayerSkin.getDefaultSkin();
   }

   private void hi() {
      String text2 = ((String)this.a_recovered2.a()).trim();
      if (!text2.equals(this.ep)) {
         this.ep = text2;
         int value24 = ++this.up;
         this.e = null;
         if (text2.isEmpty()) {
            this.a_recovered3 = SkinFeature.Mode2.NONE;
         } else if (!StringUtil.isValidPlayerName(text2)) {
            this.a_recovered3 = SkinFeature.Mode2.NOT_FOUND;
         } else {
            this.a_recovered3 = SkinFeature.Mode2.LOADING;
            Minecraft instance3 = Minecraft.getInstance();
            CompletableFuture.<Optional<GameProfile>>supplyAsync(
                  () -> instance3.services().profileResolver().fetchByName(text2), Util.nonCriticalIoPool()
               )
               .thenComposeAsync(
                  optional -> optional.isPresent() ? instance3.getSkinManager().get(optional.get()) : CompletableFuture.completedFuture(Optional.empty()),
                  instance3
               )
               .whenCompleteAsync((optional2, exception3) -> {
                  if (value24 == this.up) {
                     if (exception3 != null) {
                        b_recovered1.info("skin of {} not found: {}", text2, exception3.toString());
                        this.a_recovered3 = SkinFeature.Mode2.FAILED;
                     } else if (optional2 != null && !optional2.isEmpty()) {
                        this.e = optional2.get();
                        this.a_recovered3 = SkinFeature.Mode2.READY;
                     } else {
                        this.a_recovered3 = SkinFeature.Mode2.NOT_FOUND;
                     }
                  }
               }, instance3);
         }
      }
   }

   public enum Mode {
      ANIME,
      REALISTIC,
      COMIC,
      MODEL;
   }

   public enum Mode2 {
      NONE,
      LOADING,
      READY,
      NOT_FOUND,
      FAILED;
   }
}
