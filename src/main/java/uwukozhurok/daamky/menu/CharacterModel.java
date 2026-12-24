package uwukozhurok.daamky.menu;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import uwukozhurok.daamky.render.ModRenderPipelines;
import uwukozhurok.daamky.loader.gui.QjanglePictureState;
import uwukozhurok.daamky.performance.CpuTimer;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

final class CharacterModel {
   float gt;
   float md;
   float a_recovered1 = -1.0F;
   static final float tb = 0.1F;
   int jx;
   float kd;
   private static final CpuTimer n = new CpuTimer("character", -1, null);
   static final float al = 8.0F;
   float jz;
   float ry;
   float de;
   private static final Map<Identifier, RenderType> x = new HashMap();
   static final float dm = 0.8F;
   private final PlayerModel a_recovered2;
   private final PlayerModel b;
   float ih;
   float dk;
   private static final Map<Identifier, RenderType> d = new HashMap();

   CharacterModel() {
      Minecraft instance = Minecraft.getInstance();
      this.a_recovered2 = new PlayerModel(instance.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
      this.b = new PlayerModel(instance.getEntityModels().bakeLayer(new net.minecraft.client.model.geom.ModelLayerLocation(Identifier.withDefaultNamespace("player_slim"), "main")), true);
   }

   private static RenderType d(Identifier identifier) {
      return x.computeIfAbsent(
         identifier,
         identifier2 -> RenderType.create(
            "qjangle_character", RenderSetup.builder(ModRenderPipelines.u).withTexture("Sampler0", identifier2).useLightmap().useOverlay().sortOnUpload().createRenderSetup()
         )
      );
   }

   private static void a(PoseStack matrices, float amount, float amount2) {
      float amount3 = (float)Math.sin(3.1415926535897936 * amount);
      matrices.scale(1.0F + 0.06999999F * amount3, 1.0F - 0.12F * amount3, 1.0F + 0.06999999F * amount3);
      matrices.translate(0.0F, -1.0F, 0.0F);
      matrices.mulPose(Axis.XP.rotationDegrees(8.0F));
      matrices.translate(0.0F, 1.0F, 0.0F);
      matrices.mulPose(Axis.YP.rotationDegrees(-amount2));
      matrices.translate(0.0F, -1.5009999F, 0.0F);
   }

   void a(GuiGraphics context, PlayerSkin skinTextures, float amount4, float amount5, float amount6, float amount7) {
      a(context, skinTextures.body().texturePath(), skinTextures.model() == PlayerModelType.SLIM, amount4, amount5, amount6, amount7);
   }

   void a(GuiGraphics context, Identifier identifier3, boolean slim, float amount4, float amount5, float amount6, float amount7) {
      if (!(amount7 <= 0.01F)) {
         PlayerModel playerEntityModel = slim ? this.b : this.a_recovered2;
         float amount8 = amount6 / 2.0F;
         int value = Math.round(amount4 - amount6 * 0.55F);
         int value2 = Math.round(amount4 + amount6 * 0.55F);
         int value3 = Math.round(amount5 - amount6 * 1.2799999F);
         int value4 = Math.round(amount5 + amount6 * 0.08F);
         float amount9 = (float)Math.toDegrees(this.de);
         float amount10 = this.ry;
         float amount11 = this.kd;
         float amount12 = this.gt;
         float amount13 = this.jz;
         float a_recovered12 = this.a_recovered1;
         float amount14 = this.md;
         float amount15 = this.ih;
         float amount16 = this.dk;
         float amount17 = (value4 - amount5) / amount8;
         float amount18 = Math.max(0.0F, Math.min(1.0F, amount7));
         int value5 = this.jx;
         int value6 = Math.round(amount18 * 255.0F) << 24 | (value5 != 0 ? value5 & 16777215 : 16777215);
         RenderType renderLayer = value5 != 0 ? c(identifier3) : d(identifier3);
         float amount19 = (amount4 + amount6 * 0.1F - value) / (value2 - value);
         float amount20 = (value4 - (amount5 - amount6 * 0.8F)) / (value4 - value3);
         int value7 = RenderBudget.bs();
         QjanglePictureState qjanglePictureState = new QjanglePictureState((matrices2, immediate) -> {
            RenderBudget.a(value7, ProfilingStage.GUI_RENDER);

            try {
               a(playerEntityModel, amount10, amount11, amount12, amount13, a_recovered12, amount16);
               int value8 = OverlayTexture.pack(OverlayTexture.u(Math.max(0.0F, Math.min(1.0F, amount14))), OverlayTexture.v(false));
               matrices2.translate(0.0F, -amount17, 0.0F);
               a(matrices2, amount15, amount9);
               playerEntityModel.renderToBuffer(matrices2, immediate.getBuffer(renderLayer), 15728880, value8, value6);
               n.hr();
               immediate.endBatch();
               n.bi();
               CharacterHalo.b(amount19, amount20, amount18, value5 & 16777215);
            } finally {
               RenderBudget.ht();
            }
         }, value, value3, value2, value4, amount8, null);
         context.guiRenderState.submitPicturesInPictureState(qjanglePictureState);
      }
   }

   private static void a(PlayerModel playerEntityModel2, float amount21, float amount22, float amount23, float amount24, float amount25, float amount26) {
      for (ModelPart modelPart : playerEntityModel2.root().getAllParts()) {
         modelPart.resetPose();
      }

      playerEntityModel2.head.yRot = amount21;
      playerEntityModel2.head.xRot = amount22;
      float amount27 = (float)Math.sin(amount26 * 1.1F) * 0.03F;
      float amount28 = (float)Math.sin(amount24) * 0.75F * amount23;
      playerEntityModel2.rightArm.xRot = amount28 + 0.05F * (float)Math.sin(amount26 * 0.7F) * (1.0F - amount23);
      playerEntityModel2.leftArm.xRot = -amount28 - 0.05F * (float)Math.sin(amount26 * 0.7F) * (1.0F - amount23);
      playerEntityModel2.rightArm.zRot = 0.06999999F + amount27;
      playerEntityModel2.leftArm.zRot = -0.07000001F - amount27;
      playerEntityModel2.rightLeg.xRot = -amount28;
      playerEntityModel2.leftLeg.xRot = amount28;
      if (amount25 >= 0.0F && amount25 <= 1.0F) {
         float amount29 = (float)Math.sin(Math.min(1.0F, amount25 * 3.0F) * 3.1415926535897936 / 2.0) * (amount25 > 0.8F ? (1.0F - amount25) / 0.2F : 1.0F);
         playerEntityModel2.rightArm.zRot = 0.06999999F + amount29 * 2.5500002F - (float)Math.sin(amount25 * 26.0F) * 0.21999998F * amount29;
         playerEntityModel2.rightArm.xRot = -0.14999999F * amount29;
      }
   }

   private static RenderType c(Identifier identifier4) {
      return d.computeIfAbsent(
         identifier4,
         identifier5 -> RenderType.create(
            "qjangle_character_stage", RenderSetup.builder(ModRenderPipelines.a).withTexture("Sampler0", identifier5).useLightmap().useOverlay().sortOnUpload().createRenderSetup()
         )
      );
   }
}
