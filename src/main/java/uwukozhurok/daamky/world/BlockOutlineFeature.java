package uwukozhurok.daamky.world;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.BeforeBlockOutline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.render.world.EffectRenderLayers;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.geometry.ColorProvider;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.player.HandShaderFeature;

public final class BlockOutlineFeature extends Feature {
   public static final String eu = "world.block_outline";
   private SettingTypes.FloatSetting bn;
   public int me;
   private SettingTypes.ColorChoiceSetting j;
   private static boolean dk;
   private SettingTypes.BooleanSetting cd;
   private SettingTypes.EnumSetting af;
   private static final RenderPipeline[] b = new RenderPipeline[HandShaderFeature.Mode.values().length];
   private static final RenderType[] a = new RenderType[b.length];
   private SettingTypes.FloatSetting x;
   public int c;
   private SettingTypes.EnumSetting au;
   private SettingTypes.BooleanSetting al;

   private void a(WorldRenderContext worldRenderContext, BlockPos blockPos, double amount, double amount2, double amount3, float amount4) {
      Minecraft instance = Minecraft.getInstance();
      if (instance.level != null) {
         BlockOutlineFeature.Mode2 mode2 = (BlockOutlineFeature.Mode2)this.au.a();
         int value = mode2.ordinal() - 1;
         RenderType renderLayer = a[value];
         if (renderLayer == null) {
            renderLayer = RenderType.create(
               "qjangle_block_" + mode2.name().toLowerCase(Locale.ROOT),
               RenderSetup.builder(b[value]).withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS).useLightmap().useOverlay().createRenderSetup()
            );
            a[value] = renderLayer;
         }

         BlockState blockState = instance.level.getBlockState(blockPos);
         int value2 = this.j.f();
         boolean enabled = this.j.selectedColor() == BlockOutlineFeature.Preset.RAINBOW;
         boolean enabled2 = ClientSettings.em;
         int value3 = Math.round(Math.max(0.0F, Math.min(1.0F, 1.0F - (Float)this.bn.a())) * 63.0F);
         int value4 = value3 << 2 | (enabled ? 1 : 0) | (enabled2 ? 2 : 0);
         float amount5 = (value2 >> 16 & 0xFF) / 255.0F;
         float amount6 = (value2 >> 8 & 0xFF) / 255.0F;
         float amount7 = (value2 & 0xFF) / 255.0F;
         float amount8 = (value4 + 0.5F) / 255.0F;
         int lightmapCoordinates = LevelRenderer.getLightColor(instance.level, blockPos.above());
         int value5 = OverlayTexture.NO_OVERLAY;
         PoseStack matrices2 = worldRenderContext.matrices();
         matrices2.pushPose();

         try {
            matrices2.translate(amount + 0.5, amount2 + 0.5, amount3 + 0.5);
            matrices2.scale(1.0020001F, 1.0020001F, 1.0020001F);
            matrices2.translate(-0.5, -0.5, -0.5);
            Pose entry = matrices2.last();
            VertexConsumer buffer = worldRenderContext.consumers().getBuffer(renderLayer);
            int value6 = 0;
            BlockStateModel model2 = instance.getBlockRenderer().getBlockModel(blockState);

            for (BlockModelPart blockModelPart : model2.collectParts(RandomSource.create(blockState.getSeed(blockPos)))) {
               for (Direction direction : Direction.values()) {
                  for (BakedQuad bakedQuad : blockModelPart.getQuads(direction)) {
                     buffer.putBulkData(entry, bakedQuad, amount5, amount6, amount7, amount8, lightmapCoordinates, value5);
                     value6++;
                  }
               }

               for (BakedQuad bakedQuad2 : blockModelPart.getQuads(null)) {
                  buffer.putBulkData(entry, bakedQuad2, amount5, amount6, amount7, amount8, lightmapCoordinates, value5);
                  value6++;
               }
            }

            if (value6 == 0) {
               a(entry, buffer, blockState, blockPos, model2, amount5, amount6, amount7, amount8, lightmapCoordinates, value5);
            }

            this.c++;
         } finally {
            matrices2.popPose();
         }
      }
   }

   private static void a(
      Pose entry2,
      VertexConsumer vertexConsumer,
      int value7,
      int value8,
      int value9,
      float amount9,
      float amount10,
      float amount11,
      float amount12,
      float amount13,
      float amount14,
      float amount15,
      float... values2
   ) {
      float[] values3 = new float[]{amount9, amount9, amount11, amount11};
      float[] values4 = new float[]{amount10, amount12, amount12, amount10};

      for (int index = 0; index < 4; index++) {
         vertexConsumer.addVertex(entry2, values2[index * 3], values2[index * 3 + 1], values2[index * 3 + 2])
            .setColor(value7)
            .setUv(values3[index], values4[index])
            .setOverlay(value9)
            .setLight(value8)
            .setNormal(entry2, amount13, amount14, amount15);
      }
   }

   private static void a(
      Pose entry3,
      VertexConsumer vertexConsumer2,
      BlockState blockState2,
      BlockPos blockPos2,
      BlockStateModel blockStateModel,
      float amount16,
      float amount17,
      float amount18,
      float amount19,
      int value10,
      int value11
   ) {
      Minecraft instance2 = Minecraft.getInstance();
      TextureAtlasSprite sprite = blockStateModel.particleIcon();
      float minU = sprite.getU0();
      float maxU = sprite.getU1();
      float minV = sprite.getV0();
      float maxV = sprite.getV1();
      int value12 = Math.round(amount19 * 255.0F - 0.5F) << 24 | Math.round(amount16 * 255.0F) << 16 | Math.round(amount17 * 255.0F) << 8 | Math.round(amount18 * 255.0F);
      VoxelShape outlineShape = blockState2.getShape(instance2.level, blockPos2);
      if (!outlineShape.isEmpty()) {
         for (AABB box : outlineShape.toAabbs()) {
            float amount20 = (float)box.minX;
            float amount21 = (float)box.minY;
            float amount22 = (float)box.minZ;
            float amount23 = (float)box.maxX;
            float amount24 = (float)box.maxY;
            float amount25 = (float)box.maxZ;
            a(
               entry3,
               vertexConsumer2,
               value12,
               value10,
               value11,
               minU,
               minV,
               maxU,
               maxV,
               0.0F,
               -1.0F,
               0.0F,
               amount20,
               amount21,
               amount22,
               amount23,
               amount21,
               amount22,
               amount23,
               amount21,
               amount25,
               amount20,
               amount21,
               amount25
            );
            a(
               entry3,
               vertexConsumer2,
               value12,
               value10,
               value11,
               minU,
               minV,
               maxU,
               maxV,
               0.0F,
               1.0F,
               0.0F,
               amount20,
               amount24,
               amount25,
               amount23,
               amount24,
               amount25,
               amount23,
               amount24,
               amount22,
               amount20,
               amount24,
               amount22
            );
            a(
               entry3,
               vertexConsumer2,
               value12,
               value10,
               value11,
               minU,
               minV,
               maxU,
               maxV,
               0.0F,
               0.0F,
               -1.0F,
               amount23,
               amount24,
               amount22,
               amount23,
               amount21,
               amount22,
               amount20,
               amount21,
               amount22,
               amount20,
               amount24,
               amount22
            );
            a(
               entry3,
               vertexConsumer2,
               value12,
               value10,
               value11,
               minU,
               minV,
               maxU,
               maxV,
               0.0F,
               0.0F,
               1.0F,
               amount20,
               amount24,
               amount25,
               amount20,
               amount21,
               amount25,
               amount23,
               amount21,
               amount25,
               amount23,
               amount24,
               amount25
            );
            a(
               entry3,
               vertexConsumer2,
               value12,
               value10,
               value11,
               minU,
               minV,
               maxU,
               maxV,
               -1.0F,
               0.0F,
               0.0F,
               amount20,
               amount24,
               amount22,
               amount20,
               amount21,
               amount22,
               amount20,
               amount21,
               amount25,
               amount20,
               amount24,
               amount25
            );
            a(
               entry3,
               vertexConsumer2,
               value12,
               value10,
               value11,
               minU,
               minV,
               maxU,
               maxV,
               1.0F,
               0.0F,
               0.0F,
               amount23,
               amount24,
               amount25,
               amount23,
               amount21,
               amount25,
               amount23,
               amount21,
               amount22,
               amount23,
               amount24,
               amount22
            );
         }
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      if (!dk) {
         dk = true;
         WorldRenderEvents.BEFORE_BLOCK_OUTLINE
            .register(
               (BeforeBlockOutline)(worldRenderContext2, outlineRenderState) -> !(
                  ClientRuntime.a_method249().b("world.block_outline") instanceof BlockOutlineFeature blockOutlineFeature && ClientRuntime.a_method249().c("world.block_outline") && !blockOutlineFeature.b(worldRenderContext2, outlineRenderState)
               )
            );
      }
   }

   static {
      for (HandShaderFeature.Mode mode : HandShaderFeature.Mode.values()) {
         String text = mode.name().toLowerCase(Locale.ROOT);
         b[mode.ordinal()] = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET, RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(ModRenderPipelines.a("pipeline/block_fx_" + text))
            .withVertexShader(Identifier.withDefaultNamespace("core/entity"))
            .withFragmentShader(ModRenderPipelines.a("core/hand_fx"))
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withShaderDefine("MV_STYLE", mode.ordinal() + 1)
            .withShaderDefine("MV_BLOCK")
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withSampler("Sampler2")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthWrite(false)
            .withDepthBias(-1.0F, -10.0F)
            .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS)
            .build();
      }
   }

   private static void a(Pose entry4, VertexConsumer vertexConsumer3, AABB box2, int value13, float amount26, float amount27) {
      float amount28 = (float)box2.minX;
      float amount29 = (float)box2.minY;
      float amount30 = (float)box2.minZ;
      float amount31 = (float)box2.maxX;
      float amount32 = (float)box2.maxY;
      float amount33 = (float)box2.maxZ;
      float amount34 = amount31 - amount28;
      float amount35 = amount32 - amount29;
      float amount36 = amount33 - amount30;
      EffectRenderLayers.a(entry4, vertexConsumer3, amount28, amount29, amount30, amount34, 0.0F, 0.0F, 0.0F, 0.0F, amount36, value13, 31, amount26, amount34 / 4.0F, amount36 / 4.0F, amount27);
      EffectRenderLayers.a(entry4, vertexConsumer3, amount28, amount32, amount30, amount34, 0.0F, 0.0F, 0.0F, 0.0F, amount36, value13, 31, amount26, amount34 / 4.0F, amount36 / 4.0F, amount27);
      EffectRenderLayers.a(entry4, vertexConsumer3, amount28, amount29, amount30, amount34, 0.0F, 0.0F, 0.0F, amount35, 0.0F, value13, 31, amount26, amount34 / 4.0F, amount35 / 4.0F, amount27);
      EffectRenderLayers.a(entry4, vertexConsumer3, amount28, amount29, amount33, amount34, 0.0F, 0.0F, 0.0F, amount35, 0.0F, value13, 31, amount26, amount34 / 4.0F, amount35 / 4.0F, amount27);
      EffectRenderLayers.a(entry4, vertexConsumer3, amount28, amount29, amount30, 0.0F, 0.0F, amount36, 0.0F, amount35, 0.0F, value13, 31, amount26, amount36 / 4.0F, amount35 / 4.0F, amount27);
      EffectRenderLayers.a(entry4, vertexConsumer3, amount31, amount29, amount30, 0.0F, 0.0F, amount36, 0.0F, amount35, 0.0F, value13, 31, amount26, amount36 / 4.0F, amount35 / 4.0F, amount27);
   }

   private boolean b(WorldRenderContext worldRenderContext3, BlockOutlineRenderState outlineRenderState2) {
      if (outlineRenderState2.highContrast()) {
         return true;
      }

      RenderBudget.a(RenderBudget.b("world.block_outline"), ProfilingStage.WORLD);

      try {
         Vec3 vec3d = worldRenderContext3.worldState().cameraRenderState.pos;
         BlockPos blockPos3 = outlineRenderState2.pos();
         double amount37 = blockPos3.getX() - vec3d.x;
         double amount38 = blockPos3.getY() - vec3d.y;
         double amount39 = blockPos3.getZ() - vec3d.z;
         Pose entry5 = worldRenderContext3.matrices().last();
         float amount40 = (float)(System.nanoTime() % 600000000000L) / 1.0E9F;
         float amount41 = this.cd.a() ? 0.8F + 0.2F * (float)Math.sin(amount40 * 2.4F) : 1.0F;
         float amount42 = this.al.a() ? amount40 * 0.25F % 1.0F : 0.0F;
         int value14 = EffectRenderLayers.c(this.j.f(), amount41);
         float amount43 = (this.af.a() == BlockOutlineFeature.Mode.CORNERS ? 0.5F : 0.0F) + Math.min(0.45F, (Float)this.x.a());
         if (this.au.a() != BlockOutlineFeature.Mode2.NONE) {
            this.a(worldRenderContext3, blockPos3, amount37, amount38, amount39, amount40);
         }

         VoxelShape voxelShape = outlineRenderState2.shape();
         VertexConsumer buffer2 = worldRenderContext3.consumers().getBuffer(EffectRenderLayers.a);
         if (voxelShape.isEmpty()) {
            a(entry5, buffer2, new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0).inflate(0.0029999999999999996).move(amount37, amount38, amount39), value14, amount42, amount43);
         } else {
            for (AABB box3 : voxelShape.toAabbs()) {
               a(entry5, buffer2, box3.inflate(0.0029999999999999996).move(amount37, amount38, amount39), value14, amount42, amount43);
            }
         }

         this.me++;
         return false;
      } finally {
         RenderBudget.ht();
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.af = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", BlockOutlineFeature.Mode.class, BlockOutlineFeature.Mode.FRAME));
      this.j = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", BlockOutlineFeature.Preset.class, BlockOutlineFeature.Preset.ICE));
      this.x = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".fill", 0.0F, 0.4F, 0.1F, 0.02F).a(result -> Math.round(result * 100.0F) + " %"));
      this.cd = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".breathe", true));
      this.al = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".sheen", true));
      this.au = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".shader", BlockOutlineFeature.Mode2.class, BlockOutlineFeature.Mode2.FLOW));
      this.bn = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".clear", 0.0F, 0.9F, 0.5F, 0.05F).a(result2 -> Math.round(result2 * 100.0F) + " %")
      );
      this.bn.a(() -> this.au.a() != BlockOutlineFeature.Mode2.NONE);
   }

   public BlockOutlineFeature() {
      super(
         FeatureDescriptor.b("world.block_outline")
            .a(FeatureCategory.RENDER)
            .a("cube")
            .a(0, 0)
            .c("block overlay", "block outline", "outline", "контур", "обводка блока")
            .a(true)
            .a()
      );
   }

   public enum Mode {
      FRAME,
      CORNERS;
   }

   public enum Preset implements ColorProvider {
      ICE(8381439),
      WHITE(15988217),
      GOLD(16767083),
      MINT(6022299),
      THEME(-1),
      RAINBOW(-2);

      final int ys;

      Preset(int value15) {
         this.ys = value15;
      }

      @Override
      public int aa() {
         return this == THEME
            ? ThemeColors.nh & 16777215
            : (this == RAINBOW ? ThemeColors.a((float)(System.nanoTime() / 1.0E9 * 0.07999999999999999 % 1.0), 0.6F, 1.0F) & 16777215 : this.ys);
      }
   }

   public enum Mode2 {
      NONE,
      CHROME,
      NEON,
      HOLO,
      FLOW,
      GALAXY,
      LAVA,
      CRYSTAL,
      GOLD,
      CODE,
      PLASMA;
   }
}
