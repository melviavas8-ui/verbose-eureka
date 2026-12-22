package ru.morevisuals.menu;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import ru.morevisuals.render.ModRenderPipelines;
import ru.morevisuals.loader.gui.MvPictureState;
import ru.morevisuals.performance.CpuTimer;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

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
   private static final Map<Identifier, RenderLayer> x = new HashMap();
   static final float dm = 0.8F;
   private final PlayerEntityModel a_recovered2;
   private final PlayerEntityModel b;
   float ih;
   float dk;
   private static final Map<Identifier, RenderLayer> d = new HashMap();

   CharacterModel() {
      MinecraftClient instance = MinecraftClient.getInstance();
      this.a_recovered2 = new PlayerEntityModel(instance.getLoadedEntityModels().getModelPart(EntityModelLayers.PLAYER), false);
      this.b = new PlayerEntityModel(instance.getLoadedEntityModels().getModelPart(new net.minecraft.client.render.entity.model.EntityModelLayer(Identifier.ofVanilla("player_slim"), "main")), true);
   }

   private static RenderLayer d(Identifier identifier) {
      return x.computeIfAbsent(
         identifier,
         identifier2 -> RenderLayer.of(
            "morevisuals_character", RenderSetup.builder(ModRenderPipelines.u).texture("Sampler0", identifier2).useLightmap().useOverlay().translucent().build()
         )
      );
   }

   private static void a(MatrixStack matrices, float amount, float amount2) {
      float amount3 = (float)Math.sin(3.1415926535897936 * amount);
      matrices.scale(1.0F + 0.06999999F * amount3, 1.0F - 0.12F * amount3, 1.0F + 0.06999999F * amount3);
      matrices.translate(0.0F, -1.0F, 0.0F);
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(8.0F));
      matrices.translate(0.0F, 1.0F, 0.0F);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-amount2));
      matrices.translate(0.0F, -1.5009999F, 0.0F);
   }

   void a(DrawContext context, SkinTextures skinTextures, float amount4, float amount5, float amount6, float amount7) {
      if (!(amount7 <= 0.01F)) {
         PlayerEntityModel playerEntityModel = skinTextures.model() == PlayerSkinType.SLIM ? this.b : this.a_recovered2;
         Identifier identifier3 = skinTextures.body().texturePath();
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
         RenderLayer renderLayer = value5 != 0 ? c(identifier3) : d(identifier3);
         float amount19 = (amount4 + amount6 * 0.1F - value) / (value2 - value);
         float amount20 = (value4 - (amount5 - amount6 * 0.8F)) / (value4 - value3);
         int value7 = RenderBudget.bs();
         MvPictureState mvPictureState = new MvPictureState((matrices2, immediate) -> {
            RenderBudget.a(value7, ProfilingStage.GUI_RENDER);

            try {
               a(playerEntityModel, amount10, amount11, amount12, amount13, a_recovered12, amount16);
               int value8 = OverlayTexture.packUv(OverlayTexture.getU(Math.max(0.0F, Math.min(1.0F, amount14))), OverlayTexture.getV(false));
               matrices2.translate(0.0F, -amount17, 0.0F);
               a(matrices2, amount15, amount9);
               playerEntityModel.render(matrices2, immediate.getBuffer(renderLayer), 15728880, value8, value6);
               n.hr();
               immediate.draw();
               n.bi();
               CharacterHalo.b(amount19, amount20, amount18, value5 & 16777215);
            } finally {
               RenderBudget.ht();
            }
         }, value, value3, value2, value4, amount8, null);
         context.state.addSpecialElement(mvPictureState);
      }
   }

   private static void a(PlayerEntityModel playerEntityModel2, float amount21, float amount22, float amount23, float amount24, float amount25, float amount26) {
      for (ModelPart modelPart : playerEntityModel2.getRootPart().traverse()) {
         modelPart.resetTransform();
      }

      playerEntityModel2.head.yaw = amount21;
      playerEntityModel2.head.pitch = amount22;
      float amount27 = (float)Math.sin(amount26 * 1.1F) * 0.03F;
      float amount28 = (float)Math.sin(amount24) * 0.75F * amount23;
      playerEntityModel2.rightArm.pitch = amount28 + 0.05F * (float)Math.sin(amount26 * 0.7F) * (1.0F - amount23);
      playerEntityModel2.leftArm.pitch = -amount28 - 0.05F * (float)Math.sin(amount26 * 0.7F) * (1.0F - amount23);
      playerEntityModel2.rightArm.roll = 0.06999999F + amount27;
      playerEntityModel2.leftArm.roll = -0.07000001F - amount27;
      playerEntityModel2.rightLeg.pitch = -amount28;
      playerEntityModel2.leftLeg.pitch = amount28;
      if (amount25 >= 0.0F && amount25 <= 1.0F) {
         float amount29 = (float)Math.sin(Math.min(1.0F, amount25 * 3.0F) * 3.1415926535897936 / 2.0) * (amount25 > 0.8F ? (1.0F - amount25) / 0.2F : 1.0F);
         playerEntityModel2.rightArm.roll = 0.06999999F + amount29 * 2.5500002F - (float)Math.sin(amount25 * 26.0F) * 0.21999998F * amount29;
         playerEntityModel2.rightArm.pitch = -0.14999999F * amount29;
      }
   }

   private static RenderLayer c(Identifier identifier4) {
      return d.computeIfAbsent(
         identifier4,
         identifier5 -> RenderLayer.of(
            "morevisuals_character_stage", RenderSetup.builder(ModRenderPipelines.a).texture("Sampler0", identifier5).useLightmap().useOverlay().translucent().build()
         )
      );
   }
}
