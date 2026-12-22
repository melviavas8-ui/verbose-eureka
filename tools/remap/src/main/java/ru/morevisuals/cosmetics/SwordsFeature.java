package ru.morevisuals.cosmetics;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.render.world.EffectRenderLayers;
import ru.morevisuals.render.world.LightCache;
import ru.morevisuals.render.world.EffectGeometry;
import ru.morevisuals.render.model.WorldModelRenderer;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.render.geometry.EffectColor;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.player.HandRenderState;

public final class SwordsFeature extends Feature {
   public static final String fw = "cosmetic.swords";
   SettingTypes.EnumSetting ag;
   private SettingTypes.EnumSetting x;
   SettingTypes.ColorChoiceSetting h;
   SettingTypes.FloatSetting bi;
   private SettingTypes.BooleanSetting bk;
   private SettingTypes.BooleanSetting cs;
   private SettingTypes.BooleanSetting g;
   public int wu;
   public int am;
   private final List ai_recovered1 = new ArrayList();
   private boolean fq;
   private static boolean ak;
   private final SwordsFeature.Entry[] a_recovered1;
   private int ap = 1;
   private static final float[][] f = new float[12][];
   private static final float[][] i = new float[14][];
   private static final float[] ck = new float[12];
   private static final net.minecraft.client.util.math.MatrixStack.Entry d;
   static final float iu = 1.0F;
   static final float rh = 1.3500001F;
   private static final long bc = 150000000L;
   static final float co = 0.56000006F;
   private static final float qv = 0.12F;
   private static final int tl = 40;
   private static final float ar = 0.42F;
   private long bp;
   private static final float[][][] a_recovered2;
   private static final float[] at = new float[12];
   private static final float ej = -0.61999995F;
   private static final float[] au = new float[14];
   private final Random e = new Random();
   private static final float[] ai_recovered2 = new float[14];
   private int we;
   private static boolean gf;
   private long bt;

   public SwordsFeature() {
      super(
         FeatureDescriptor.b("cosmetic.swords")
            .a(FeatureCategory.COSMETICS)
            .a("sword")
            .a(0, 1)
            .c("swords", "sword skins", "мечи", "меч", "скины мечей", "катана", "коса", "секира", "клинок")
            .a()
      );
      this.a_recovered1 = new SwordsFeature.Entry[]{new SwordsFeature.Entry(), new SwordsFeature.Entry()};
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ag = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", SwordsFeature.Mode.class, SwordsFeature.Mode.LONGSWORD));
      this.x = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".attack", SwordsFeature.Mode2.class, SwordsFeature.Mode2.SLASH));
      this.h = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.bi = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".size", 0.7F, 1.5F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %"));
      this.g = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hd", true));
      this.bk = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".slash", true));
      this.cs = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hand", true));
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      df();
      MvHooks.attackPose = this::b;
      CosmeticRenderer.iq();
      subscriptions.a(ClientTickChannel.a, client2 -> CosmeticRenderer.iq());
      this.ai_recovered1.clear();
      subscriptions.a(ClientTickChannel.a, client3 -> {
         try {
            this.bm(client3);
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("cosmetic.swords", exception);
         }
      });
      if (!gf) {
         gf = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext -> {
            if (ClientRuntime.a_method249().b("cosmetic.swords") instanceof SwordsFeature swordsFeature && ClientRuntime.a_method249().c("cosmetic.swords")) {
               swordsFeature.x(worldRenderContext);
               swordsFeature.u(worldRenderContext);
            }
         });
      }
   }

   @Override
   protected void ah() {
      MvHooks.attackPose = null;
   }

   public static void df() {
      if (!ak) {
         ak = true;
         MvHooks.heldItem = (itemStack, itemDisplayContext, matrices2, orderedRenderCommandQueue, value) -> ClientRuntime.a_method249().b("cosmetic.swords") instanceof SwordsFeature swordsFeature2
            && swordsFeature2.a(itemStack, itemDisplayContext, matrices2, orderedRenderCommandQueue, value);
      }
   }

   private static @Nullable CosmeticState a() {
      MinecraftClient instance = MinecraftClient.getInstance();
      int heldEntity2 = MvHooks.heldEntity;
      if (heldEntity2 >= 0 && instance.world != null && instance.player != null && heldEntity2 != instance.player.getId()) {
         CosmeticState cosmeticState = CosmeticStateCache.a_method3(instance.world.getEntityById(heldEntity2));
         return cosmeticState != null && cosmeticState.sword() != null ? cosmeticState : null;
      } else {
         return null;
      }
   }

   private boolean a(ItemStack itemStack2, ItemDisplayContext itemDisplayContext2, MatrixStack matrices3, OrderedRenderCommandQueue orderedRenderCommandQueue2, int value2) {
      if (!itemStack2.isEmpty() && itemStack2.isIn(ItemTags.SWORDS)) {
         boolean enabled = itemDisplayContext2 == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || itemDisplayContext2 == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
         boolean enabled2 = itemDisplayContext2 == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || itemDisplayContext2 == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
         if (!enabled && !enabled2) {
            return false;
         }

         CosmeticState cosmeticState2 = enabled ? null : a();
         if (cosmeticState2 == null && !ClientRuntime.a_method249().c("cosmetic.swords")) {
            return false;
         }

         boolean enabled3 = itemDisplayContext2 == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || itemDisplayContext2 == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
         SwordsFeature.Mode mode = cosmeticState2 != null ? cosmeticState2.sword() : (SwordsFeature.Mode)this.ag.a();
         int value3 = cosmeticState2 != null ? cosmeticState2.swordTint().by() : this.h.f();
         float amount = cosmeticState2 != null ? cosmeticState2.swordSize() : (Float)this.bi.a();
         float amount2 = Math.max(LightmapTextureManager.getBlockLightCoordinates(value2), LightmapTextureManager.getSkyLightCoordinates(value2)) / 15.0F;
         float amount3 = Canvas.ad();
         if (!enabled) {
            CosmeticRenderer cosmeticRenderer = this.b_method68(mode);
            MinecraftClient instance2 = MinecraftClient.getInstance();
            boolean enabled4 = instance2.player != null && MvHooks.heldEntity == instance2.player.getId();
            SwordsFeature.Entry entry = this.a_recovered1[enabled3 ? 1 : 0];
            float amount4 = enabled4 && entry.ds != null ? AttackAnimations.a().a(entry.ds, entry.ly) : 0.0F;
            if (amount4 > 0.98F) {
               this.wu++;
               return true;
            }

            matrices3.push();

            try {
               a(matrices3, enabled3, 0.0F, 4.0F, 0.5F, 0.0F, -90.0F, 55.0F, 0.85F);
               matrices3.translate(-0.5F, -0.5F, -0.5F);
               matrices3.translate(0.26250002F, 0.26250002F, 0.5F);
               matrices3.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-45.0F));
               float amount5 = 1.0F * a(mode, cosmeticRenderer) * amount * (1.0F - amount4);
               matrices3.scale(amount5, amount5, amount5);
               if (enabled4 && entry.ds != null) {
                  matrices3.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((enabled3 ? -1.0F : 1.0F) * entry.bw[7]));
               }

               this.a(matrices3, orderedRenderCommandQueue2, mode, value3, amount2, amount3, true);
            } finally {
               matrices3.pop();
            }

            this.wu++;
            return true;
         } else {
            if (!this.a(enabled3, mode, value3, amount2, amount3, orderedRenderCommandQueue2, value2)) {
               return false;
            }

            this.wu++;
            return true;
         }
      } else {
         return false;
      }
   }

   private void a(MatrixStack matrices4, OrderedRenderCommandQueue orderedRenderCommandQueue3, SwordsFeature.Mode mode2, int value4, float amount6, float amount7, boolean enabled5) {
      float amount8 = HatFeature.s();
      CosmeticRenderer cosmeticRenderer2 = this.b_method68(mode2);
      if (cosmeticRenderer2 != null) {
         CosmeticRenderer.Entry2 entry2 = CosmeticRenderer.Entry2.a();
         EffectGeometry effectGeometry = new EffectGeometry();
         MatrixStack matrices5 = new MatrixStack();
         matrices5.peek().getPositionMatrix().set(matrices4.peek().getPositionMatrix());
         matrices5.peek().getNormalMatrix().set(matrices4.peek().getNormalMatrix());
         cosmeticRenderer2.a(matrices5, entry2, value4 & 16777215, new CosmeticRenderer.Data(HatFeature.a(), amount8, 0.0F, 0.0F, Math.max(0.45F, amount6)), effectGeometry);
         if (!entry2.dk()) {
            orderedRenderCommandQueue3.submitCustom(new MatrixStack(), CosmeticRenderer.d_recovered2, (entry3, vertexConsumer) -> entry2.b(vertexConsumer));
         }

         if (!effectGeometry.az()) {
            orderedRenderCommandQueue3.submitCustom(new MatrixStack(), EffectRenderLayers.a, (entry4, vertexConsumer2) -> effectGeometry.c(vertexConsumer2));
         }
      } else {
         orderedRenderCommandQueue3.submitCustom(matrices4, WorldModelRenderer.b_recovered2, (entry5, vertexConsumer3) -> {
            MatrixStack matrices6 = new MatrixStack();
            matrices6.peek().getPositionMatrix().set(entry5.getPositionMatrix());
            matrices6.peek().getNormalMatrix().set(entry5.getNormalMatrix());
            WorldModelRenderer worldModelRenderer = new WorldModelRenderer(matrices6, vertexConsumer3, Math.max(0.4F, amount6));
            worldModelRenderer.b(amount8);
            a(worldModelRenderer, mode2, value4, amount8);
         });
         orderedRenderCommandQueue3.submitCustom(matrices4, EffectRenderLayers.a, (entry6, vertexConsumer4) -> a(entry6, vertexConsumer4, mode2, value4, amount7));
      }

      if (enabled5) {
         this.a(matrices4, mode2, value4, amount8, cosmeticRenderer2);
      }
   }

   static boolean a_method65(SwordsFeature.Mode mode3) {
      return mode3.ordinal() <= SwordsFeature.Mode.BONE.ordinal();
   }

   @Nullable CosmeticRenderer b_method68(SwordsFeature.Mode mode4) {
      return a_method65(mode4) && !this.g.a() ? null : CosmeticRenderer.a_method27("sword/" + mode4.name().toLowerCase(Locale.ROOT));
   }

   public static @Nullable CosmeticRenderer a_method66(SwordsFeature.Mode mode5) {
      return ClientRuntime.a_method249().b("cosmetic.swords") instanceof SwordsFeature swordsFeature3
         ? swordsFeature3.b_method68(mode5)
         : CosmeticRenderer.a_method27("sword/" + mode5.name().toLowerCase(Locale.ROOT));
   }

   static float a(SwordsFeature.Mode mode6, @Nullable CosmeticRenderer cosmeticRenderer3) {
      float amount9 = cosmeticRenderer3 != null ? cosmeticRenderer3.ey - cosmeticRenderer3.sl : (a_method67(mode6) + 0.25F) * 16.0F;
      return Math.max(0.7F, Math.min(1.3F, (float)Math.pow(21.0F / Math.max(1.0F, amount9), 0.6000000238418578)));
   }

   static float b(SwordsFeature.Mode mode7, @Nullable CosmeticRenderer cosmeticRenderer4) {
      return cosmeticRenderer4 != null ? cosmeticRenderer4.ey / 16.0F : a_method67(mode7);
   }

   private void a(SwordsFeature.Entry entry7, float amount10, PlayerEntity player2) {
      boolean enabled6 = amount10 > 0.0F && (entry7.ph == 0.0F || amount10 < entry7.ph - 0.25F);
      entry7.ph = amount10;
      if (enabled6) {
         long timestamp = System.nanoTime();
         AttackAnimations attackAnimations = AttackAnimations.a();
         String text = ((SwordsFeature.Mode2)this.x.a()).de();
         String text2 = attackAnimations.b(text);
         entry7.gd = text2 != null && (entry7.ds != null || timestamp - entry7.ei < 700000000L) && !entry7.gd;
         if (entry7.gd) {
            text = text2;
         }

         System.arraycopy(entry7.bw, 0, entry7.al, 0, 9);
         System.arraycopy(entry7.ca, 0, entry7.r, 0, 9);
         entry7.da = timestamp;
         entry7.ds = attackAnimations.t(text) ? text : null;
         entry7.by = timestamp;
         entry7.ra = Math.max(0.3F, Math.min(1.2F, player2.getAttackCooldownProgressPerTick() / 20.0F));
      }
   }

   private static void a(SwordsFeature.Entry entry8, long time, float amount11) {
      AttackAnimations attackAnimations2 = AttackAnimations.a();
      if (entry8.ds != null) {
         entry8.ly = (float)(time - entry8.by) / 1.0E9F / entry8.ra;
         if (entry8.ly >= 1.0F) {
            entry8.ds = null;
            entry8.ei = time;
         } else {
            attackAnimations2.a(entry8.ds, entry8.ly, entry8.bw, entry8.ca);
         }
      }

      if (entry8.ds == null) {
         System.arraycopy(attackAnimations2.k, 0, entry8.bw, 0, 9);
         entry8.bw[1] = entry8.bw[1] + 0.004F * (float)Math.sin(amount11 * 1.6F);
         entry8.bw[3] = entry8.bw[3] + 1.2F * (float)Math.sin(amount11 * 1.3F);
         entry8.bw[4] = entry8.bw[4] + 0.7F * (float)Math.sin(amount11 * 0.9F);
         System.arraycopy(entry8.bw, 0, entry8.ca, 0, 9);
      }

      float amount12 = (float)(time - entry8.da) / 1.0E9F / 0.06999999F;
      if (amount12 < 1.0F) {
         amount12 = amount12 * amount12 * (3.0F - 2.0F * amount12);

         for (int index = 0; index < 9; index++) {
            boolean enabled7 = index >= 3 && index <= 7;
            float amount13 = entry8.bw[index] - entry8.al[index];
            float amount14 = entry8.ca[index] - entry8.r[index];
            entry8.bw[index] = entry8.al[index] + (enabled7 ? AttackAnimations.y(amount13) : amount13) * amount12;
            entry8.ca[index] = entry8.r[index] + (enabled7 ? AttackAnimations.y(amount14) : amount14) * amount12;
         }
      }
   }

   private static void a(MatrixStack matrices7, float[] values, float amount15, boolean enabled8, float amount16) {
      float amount17 = enabled8 ? -1.0F : 1.0F;
      matrices7.translate(values[0] * amount17, values[1] - 0.6F * amount16, values[2]);
      matrices7.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(values[5] * amount17));
      matrices7.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(values[4] * amount17));
      matrices7.multiply(RotationAxis.POSITIVE_X.rotationDegrees(values[3]));
      matrices7.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(values[6] * amount17));
      matrices7.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(values[7] * amount17));
      float amount18 = amount15 * Math.max(0.0F, values[8]);
      matrices7.scale(amount18, amount18, amount18);
   }

   private boolean a(boolean enabled9, SwordsFeature.Mode mode8, int value5, float amount19, float amount20, OrderedRenderCommandQueue orderedRenderCommandQueue4, int value6) {
      MinecraftClient instance3 = MinecraftClient.getInstance();
      ClientPlayerEntity player3 = instance3.player;
      if (player3 == null) {
         return false;
      }

      SwordsFeature.Entry entry9 = this.a_recovered1[enabled9 ? 1 : 0];
      this.a(entry9, MvHooks.handSwing, player3);
      long timestamp2 = System.nanoTime();
      a(entry9, timestamp2, amount20);
      float amount21 = entry9.ds != null ? 0.0F : MvHooks.handEquip;
      CosmeticRenderer cosmeticRenderer5 = this.b_method68(mode8);
      float amount22 = 0.56000006F * a(mode8, cosmeticRenderer5) * (Float)this.bi.a();
      if ((Boolean)this.cs.a() && !player3.isInvisible()) {
         this.a(player3, entry9.bw, enabled9, amount21, orderedRenderCommandQueue4, value6);
      }

      if (entry9.ca[8] > 0.01F) {
         MatrixStack matrices8 = b();
         a(matrices8, entry9.ca, amount22, enabled9, amount21);
         this.a(matrices8, orderedRenderCommandQueue4, mode8, value5, amount19, amount20, true);
      }

      this.a(entry9, mode8, cosmeticRenderer5, amount22, enabled9, amount21, value5, amount20, orderedRenderCommandQueue4, timestamp2);
      return true;
   }

   private static MatrixStack b() {
      MatrixStack matrices9 = new MatrixStack();
      matrices9.peek().getPositionMatrix().set(MvHooks.handBase);
      matrices9.peek().getNormalMatrix().set(MvHooks.handBaseNormal);
      return matrices9;
   }

   private void a(ClientPlayerEntity player4, float[] values2, boolean enabled10, float amount23, OrderedRenderCommandQueue orderedRenderCommandQueue5, int value7) {
      PlayerEntityRenderer playerRenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getPlayerRenderer(player4);
      ModelPart modelPart = enabled10 ? ((net.minecraft.client.render.entity.model.PlayerEntityModel)playerRenderer.getModel()).leftArm : ((net.minecraft.client.render.entity.model.PlayerEntityModel)playerRenderer.getModel()).rightArm;
      modelPart.resetTransform();
      float originX2 = modelPart.originX;
      float originY2 = modelPart.originY;
      float originZ2 = modelPart.originZ;
      float amount24 = enabled10 ? -1.0F : 1.0F;
      boolean enabled11 = player4.getSkin().model() == PlayerSkinType.SLIM;
      float amount25 = (enabled11 ? -0.5F : -1.0F) * amount24;
      float amount26 = 9.0F;
      float amount27 = 0.1F * amount24;
      float[] values3 = ModelsFeature.g();
      if (values3 != null) {
         amount25 = -values3[0] * amount24;
         amount26 = values3[1];
      }

      MatrixStack matrices10 = new MatrixStack();
      a(matrices10, values2, 1.0F, enabled10, amount23);
      Matrix4f positionMatrix = matrices10.peek().getPositionMatrix();
      Vector3f vector3f = positionMatrix.transformPosition(0.0F, 0.0F, 0.0F, new Vector3f());
      Vector3f vector3f2 = positionMatrix.transformDirection(0.0F, 1.0F, 0.0F, new Vector3f()).normalize();
      Vector3f vector3f3 = new Vector3f(0.42F * amount24, -0.61999995F - 0.6F * amount23, 0.12F).sub(vector3f);
      float amount28 = vector3f3.length();
      vector3f3.div(Math.max(amount28, 1.0E-4F));
      Vector3f vector3f4 = new Vector3f(vector3f2).sub(new Vector3f(vector3f3).mul(vector3f2.dot(vector3f3)));
      if (vector3f4.lengthSquared() < 1.0E-6F) {
         vector3f4.set(0.0F, 1.0F, 0.0F).sub(new Vector3f(vector3f3).mul(vector3f3.y));
      }

      vector3f4.normalize();
      Vector3f vector3f5 = new Vector3f(vector3f3).negate();
      Vector3f vector3f6 = new Vector3f(vector3f4).negate();
      Vector3f vector3f7 = new Vector3f(vector3f5).cross(vector3f6);
      float amount29 = Math.max(1.0F, amount28 / 0.38500002F);
      Matrix4f matrix4f = new Matrix4f()
         .translate(vector3f)
         .mul(new Matrix4f(vector3f7.x, vector3f7.y, vector3f7.z, 0.0F, vector3f5.x, vector3f5.y, vector3f5.z, 0.0F, vector3f6.x, vector3f6.y, vector3f6.z, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F))
         .scale(0.56000006F, 0.56000006F * amount29, 0.56000006F)
         .translate(-amount25 / 16.0F, -amount26 / 16.0F, 0.0F)
         .rotateZ(-amount27)
         .translate(-originX2 / 16.0F, -originY2 / 16.0F, -originZ2 / 16.0F);
      MatrixStack matrices11 = b();
      matrices11.peek().getPositionMatrix().mul(matrix4f);
      matrices11.peek().getNormalMatrix().set(new Matrix3f(matrices11.peek().getPositionMatrix()).invert().transpose());
      Identifier identifier = player4.getSkin().body().texturePath();
      if (enabled10) {
         playerRenderer.renderLeftArm(matrices11, orderedRenderCommandQueue5, value7, identifier, player4.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE));
      } else {
         playerRenderer.renderRightArm(matrices11, orderedRenderCommandQueue5, value7, identifier, player4.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE));
      }
   }

   private void a(
      SwordsFeature.Entry entry10,
      SwordsFeature.Mode mode9,
      @Nullable CosmeticRenderer cosmeticRenderer6,
      float amount30,
      boolean enabled12,
      float amount31,
      int value8,
      float amount32,
      OrderedRenderCommandQueue orderedRenderCommandQueue6,
      long time2
   ) {
      if (!(Boolean)this.bk.a()) {
         entry10.ep = 0;
      } else {
         if (entry10.ds != null && entry10.ca[8] > 0.2F) {
            MatrixStack matrices12 = new MatrixStack();
            a(matrices12, entry10.ca, amount30, enabled12, amount31);
            float amount33 = b(mode9, cosmeticRenderer6);
            Vector3f vector3f8 = matrices12.peek().getPositionMatrix().transformPosition(0.0F, amount33 * 0.45F, 0.0F, new Vector3f());
            Vector3f vector3f9 = matrices12.peek().getPositionMatrix().transformPosition(0.0F, amount33, 0.0F, new Vector3f());
            int value9 = entry10.bf;
            entry10.b[value9] = time2;
            entry10.e[value9][0] = vector3f8.x;
            entry10.e[value9][1] = vector3f8.y;
            entry10.e[value9][2] = vector3f8.z;
            entry10.e[value9][3] = vector3f9.x;
            entry10.e[value9][4] = vector3f9.y;
            entry10.e[value9][5] = vector3f9.z;
            entry10.bf = (value9 + 1) % 40;
            entry10.ep = Math.min(40, entry10.ep + 1);
         }

         if (entry10.ep >= 2) {
            int value10 = 0;
            int[] values4 = new int[entry10.ep];

            for (int index2 = 0; index2 < entry10.ep; index2++) {
               int value11 = Math.floorMod(entry10.bf - 1 - index2, 40);
               if (time2 - entry10.b[value11] > 150000000L) {
                  break;
               }

               values4[value10++] = value11;
            }

            if (value10 < 2) {
               if (value10 == 0) {
                  entry10.ep = 0;
               }
            } else {
               int[] values5 = Arrays.copyOf(values4, value10);
               int value12 = b(value8, 16777215, 0.25F);
               orderedRenderCommandQueue6.submitCustom(
                  b(),
                  EffectRenderLayers.a,
                  (entry11, vertexConsumer5) -> {
                     for (int index3 = 0; index3 + 1 < values5.length; index3++) {
                        int value13 = values5[index3];
                        int value14 = values5[index3 + 1];
                        float[] values6 = entry10.e[value13];
                        float[] values7 = entry10.e[value14];
                        float amount34 = (float)(time2 - entry10.b[value13]) / 1.5E8F;
                        float amount35 = (float)(time2 - entry10.b[value14]) / 1.5E8F;
                        float amount36 = Math.max(0.001F, (float)(entry10.b[value13] - entry10.b[value14]) / 1.0E9F);
                        float amount37 = values6[3] - values7[3];
                        float amount38 = values6[4] - values7[4];
                        float amount39 = values6[5] - values7[5];
                        float amount40 = (float)Math.sqrt(amount37 * amount37 + amount38 * amount38 + amount39 * amount39) / amount36;
                        float amount41 = Math.max(0.0F, Math.min(1.0F, (amount40 - 1.2F) / 5.0F));
                        float amount42 = 0.9F * amount41 * (1.0F - amount34);
                        float amount43 = 0.9F * amount41 * (1.0F - amount35);
                        if (!(amount42 <= 0.01F) || !(amount43 <= 0.01F)) {
                           EffectRenderLayers.a(
                              entry11,
                              vertexConsumer5,
                              (values6[0] + values6[3]) / 2.0F,
                              (values6[1] + values6[4]) / 2.0F,
                              (values6[2] + values6[5]) / 2.0F,
                              (values6[3] - values6[0]) / 2.0F,
                              (values6[4] - values6[1]) / 2.0F,
                              (values6[5] - values6[2]) / 2.0F,
                              (values7[0] + values7[3]) / 2.0F,
                              (values7[1] + values7[4]) / 2.0F,
                              (values7[2] + values7[5]) / 2.0F,
                              (values7[3] - values7[0]) / 2.0F,
                              (values7[4] - values7[1]) / 2.0F,
                              (values7[5] - values7[2]) / 2.0F,
                              amount34,
                              amount35,
                              value12,
                              amount42,
                              amount43,
                              amount32 * 0.5F,
                              9
                           );
                        }
                     }
                  }
               );
            }
         }
      }
   }

   private void b(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState) {
      MinecraftClient instance4 = MinecraftClient.getInstance();
      ClientPlayerEntity player5 = instance4.player;
      if (player5 != null && playerEntityRenderState.id == player5.getId() && player5.getMainHandStack().isIn(ItemTags.SWORDS)) {
         boolean enabled13 = playerEntityRenderState.preferredArm == Arm.LEFT;
         SwordsFeature.Entry entry12 = this.a_recovered1[enabled13 ? 1 : 0];
         if (!instance4.options.getPerspective().isFirstPerson()) {
            this.a(entry12, playerEntityRenderState.handSwingProgress, player5);
            a(entry12, System.nanoTime(), Canvas.ad());
            if (entry12.ds != null) {
               float amount44 = enabled13 ? -1.0F : 1.0F;
               Vector3f vector3f10 = new Vector3f(entry12.bw[0] * amount44 - 0.31000003F * amount44, entry12.bw[1] + 0.27999997F, entry12.bw[2]).normalize();
               Vector3f vector3f11 = new Vector3f(-vector3f10.x, -vector3f10.y, vector3f10.z);
               new Quaternionf().rotationYXZ(playerEntityModel.head.yaw, playerEntityModel.head.pitch, 0.0F).transform(vector3f11);
               float amount45 = -((float)Math.acos(Math.max(-1.0F, Math.min(1.0F, vector3f11.y))));
               float amount46 = (float)Math.sin(amount45);
               float amount47 = Math.abs(amount46) < 1.0E-4F ? 0.0F : (float)Math.atan2(vector3f11.x / amount46, vector3f11.z / amount46);
               float amount48 = entry12.ly;
               float amount49 = Math.min(1.0F, Math.min(amount48 / 0.08F, (1.0F - amount48) / 0.2F));
               amount49 = Math.max(0.0F, amount49);
               ModelPart modelPart2 = enabled13 ? playerEntityModel.leftArm : playerEntityModel.rightArm;
               modelPart2.pitch = modelPart2.pitch + (amount45 - modelPart2.pitch) * amount49;
               modelPart2.yaw = modelPart2.yaw + (amount47 - modelPart2.yaw) * amount49;
               modelPart2.roll = modelPart2.roll + (0.0F - modelPart2.roll) * amount49;
            }
         }
      }
   }

   private void u(WorldRenderContext worldRenderContext2) {
      MinecraftClient instance5 = MinecraftClient.getInstance();
      ClientPlayerEntity player6 = instance5.player;
      if (player6 != null && !instance5.options.getPerspective().isFirstPerson() && player6.getMainHandStack().isIn(ItemTags.SWORDS)) {
         for (int index4 = 0; index4 < 2; index4++) {
            SwordsFeature.Entry entry13 = this.a_recovered1[index4];
            if (entry13.ds != null) {
               float amount50 = AttackAnimations.a().a(entry13.ds, entry13.ly);
               if (!(amount50 < 0.05F) && !(entry13.ca[8] < 0.01F)) {
                  float tickProgress = instance5.getRenderTickCounter().getTickProgress(false);
                  Vec3d vec3d = worldRenderContext2.worldState().cameraRenderState.pos;
                  Vec3d cameraPosVec = player6.getCameraPosVec(tickProgress);
                  Vec3d rotationVec = player6.getRotationVec(tickProgress);
                  Vector3f vector3f12 = new Vector3f((float)rotationVec.x, (float)rotationVec.y, (float)rotationVec.z).normalize();
                  Vector3f vector3f13 = new Vector3f(vector3f12).cross(0.0F, 1.0F, 0.0F);
                  if (vector3f13.lengthSquared() < 1.0E-6F) {
                     vector3f13.set(1.0F, 0.0F, 0.0F);
                  }

                  vector3f13.normalize();
                  Vector3f vector3f14 = new Vector3f(vector3f13).cross(vector3f12).normalize();
                  MatrixStack matrices13 = new MatrixStack();
                  matrices13.peek().getPositionMatrix().set(worldRenderContext2.matrices().peek().getPositionMatrix());
                  matrices13.peek().getNormalMatrix().set(worldRenderContext2.matrices().peek().getNormalMatrix());
                  matrices13.translate((float)(cameraPosVec.x - vec3d.x), (float)(cameraPosVec.y - vec3d.y), (float)(cameraPosVec.z - vec3d.z));
                  Matrix4f matrix4f2 = new Matrix4f(
                     vector3f13.x, vector3f13.y, vector3f13.z, 0.0F, vector3f14.x, vector3f14.y, vector3f14.z, 0.0F, -vector3f12.x, -vector3f12.y, -vector3f12.z, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F
                  );
                  matrices13.peek().getPositionMatrix().mul(matrix4f2);
                  matrices13.peek().getNormalMatrix().mul(new Matrix3f(matrix4f2));
                  SwordsFeature.Mode mode10 = (SwordsFeature.Mode)this.ag.a();
                  CosmeticRenderer cosmeticRenderer7 = this.b_method68(mode10);
                  a(matrices13, entry13.ca, 1.0F * a(mode10, cosmeticRenderer7) * (Float)this.bi.a() * 0.8F, index4 == 1, 0.0F);
                  int value15 = this.h.f();
                  VertexConsumerProvider vertexConsumerProvider = worldRenderContext2.consumers();
                  if (cosmeticRenderer7 != null) {
                     CosmeticRenderer.Entry2 entry22 = CosmeticRenderer.Entry2.a();
                     EffectGeometry effectGeometry2 = new EffectGeometry();
                     cosmeticRenderer7.a(matrices13, entry22, value15 & 16777215, new CosmeticRenderer.Data(HatFeature.a(), HatFeature.s(), 0.0F, 0.0F, 1.0F), effectGeometry2);
                     entry22.b(vertexConsumerProvider.getBuffer(CosmeticRenderer.d_recovered2));
                     if (!effectGeometry2.az()) {
                        effectGeometry2.c(vertexConsumerProvider.getBuffer(EffectRenderLayers.a));
                     }
                  } else {
                     WorldModelRenderer worldModelRenderer2 = new WorldModelRenderer(matrices13, vertexConsumerProvider.getBuffer(WorldModelRenderer.b_recovered2), 1.0F);
                     worldModelRenderer2.b(HatFeature.s());
                     a(worldModelRenderer2, mode10, value15, HatFeature.s());
                  }
               }
            }
         }
      }
   }

   private static float a_method67(SwordsFeature.Mode mode11) {
      return switch (mode11) {
         case SCYTHE -> 1.3F;
         case AXE -> 1.2599999F;
         default -> 1.05F;
         case NEON, PLASMA -> 1.2F;
         case KATANA -> 1.3500001F;
         case BLOODY, INFERNO, STORM, RUNE -> 1.2F;
         case LONGSWORD -> 1.3400002F;
         case RAPIER -> 1.4F;
         case CLEAVER -> 1.3800001F;
         case FROST, VOID -> 1.2199999F;
         case BONE -> 1.1199999F;
         case TRIDENT -> 2.0500002F;
         case HAMMER -> 1.1500001F;
         case CHAINSWORD -> 1.5199999F;
         case KHOPESH -> 1.4F;
         case FLAMBERGE -> 1.9800001F;
      };
   }

   private void a(MatrixStack matrices14, SwordsFeature.Mode mode12, int value16, float amount51, @Nullable CosmeticRenderer cosmeticRenderer8) {
      if (mode12 == SwordsFeature.Mode.BLOODY
         || mode12 == SwordsFeature.Mode.INFERNO
         || mode12 == SwordsFeature.Mode.FROST
         || mode12 == SwordsFeature.Mode.STORM
         || mode12 == SwordsFeature.Mode.VOID
         || mode12 == SwordsFeature.Mode.PLASMA) {
         if (RenderSystem.getProjectionType() != ProjectionType.ORTHOGRAPHIC) {
            long timestamp3 = System.nanoTime();
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            Vec3d vec3d2 = HandRenderState.k;
            float amount52 = b(mode12, cosmeticRenderer8);
            MinecraftClient instance6 = MinecraftClient.getInstance();
            MatrixStack matrices15 = matrices14;
            if (instance6.options.getPerspective().isFirstPerson()) {
               matrices15 = new MatrixStack();
               matrices15.peek().getPositionMatrix().rotation(instance6.gameRenderer.getCamera().getRotation()).mul(matrices14.peek().getPositionMatrix());
            }

            matrices14 = matrices15;
            if (mode12 == SwordsFeature.Mode.BLOODY) {
               float amount53 = amount51 % 1.3500001F;
               if (amount53 < 0.08F && timestamp3 - this.bp > 300000000L) {
                  this.bp = timestamp3;
                  Vector3f vector3f15 = matrices14.peek().getPositionMatrix().transformPosition(0.0F, amount52 + 0.005F, 0.0F, new Vector3f());
                  LightCache.a(
                     4,
                     vec3d2.x + vector3f15.x,
                     vec3d2.y + vector3f15.y,
                     vec3d2.z + vector3f15.z,
                     0.0,
                     -0.19999999999999998,
                     0.0,
                     0.027999999F,
                     1.6F,
                     b(9308692, value16, 0.12F),
                     14.0F,
                     0.98F,
                     1
                  );
               }
            } else if (timestamp3 - this.bt >= 55000000L) {
               this.bt = timestamp3;
               float amount54 = 0.25F + threadLocalRandom.nextFloat() * (amount52 - 0.3F);
               Vector3f vector3f16 = matrices14.peek().getPositionMatrix().transformPosition((threadLocalRandom.nextFloat() - 0.5F) * 0.12F, amount54, 0.0F, new Vector3f());
               double amount55 = vec3d2.x + vector3f16.x;
               double amount56 = vec3d2.y + vector3f16.y;
               double amount57 = vec3d2.z + vector3f16.z;
               switch (mode12) {
                  case PLASMA:
                     if (threadLocalRandom.nextFloat() < 0.3F) {
                        LightCache.a(
                           0,
                           amount55,
                           amount56,
                           amount57,
                           (threadLocalRandom.nextDouble() - 0.5) * 0.6000000000000001,
                           threadLocalRandom.nextDouble() * 0.5,
                           (threadLocalRandom.nextDouble() - 0.5) * 0.6000000000000001,
                           0.02F,
                           0.35F,
                           b(value16, 16777215, 0.4F),
                           1.0F,
                           0.5F,
                           0
                        );
                     }
                     break;
                  case INFERNO:
                     LightCache.a(
                        15,
                        amount55,
                        amount56,
                        amount57,
                        (threadLocalRandom.nextDouble() - 0.5) * 0.30000000000000004,
                        0.5 + threadLocalRandom.nextDouble() * 0.6000000000000001,
                        (threadLocalRandom.nextDouble() - 0.5) * 0.30000000000000004,
                        0.02F + threadLocalRandom.nextFloat() * 0.02F,
                        0.6F + threadLocalRandom.nextFloat() * 0.5F,
                        b(16738846, value16, 0.25F),
                        -0.79999995F,
                        0.5F,
                        8
                     );
                     break;
                  case FROST:
                     LightCache.a(
                        2,
                        amount55,
                        amount56,
                        amount57,
                        (threadLocalRandom.nextDouble() - 0.5) * 0.2,
                        -0.15000000000000002,
                        (threadLocalRandom.nextDouble() - 0.5) * 0.2,
                        0.02F + threadLocalRandom.nextFloat() * 0.015000001F,
                        1.1F + threadLocalRandom.nextFloat() * 0.6F,
                        b(14546175, value16, 0.2F),
                        0.4F,
                        0.6F,
                        20
                     );
                     break;
                  case STORM:
                     if (threadLocalRandom.nextFloat() < 0.45F) {
                        LightCache.a(
                           1,
                           amount55,
                           amount56,
                           amount57,
                           (threadLocalRandom.nextDouble() - 0.5) * 2.3999999999999995,
                           threadLocalRandom.nextDouble() * 1.6000000000000003,
                           (threadLocalRandom.nextDouble() - 0.5) * 2.3999999999999995,
                           0.03F,
                           0.25F,
                           b(13625087, value16, 0.3F),
                           6.0F,
                           0.4F,
                           0
                        );
                     }
                     break;
                  case VOID:
                     LightCache.a(
                        14,
                        amount55,
                        amount56,
                        amount57,
                        (threadLocalRandom.nextDouble() - 0.5) * 0.14999999999999997,
                        0.25 + threadLocalRandom.nextDouble() * 0.2,
                        (threadLocalRandom.nextDouble() - 0.5) * 0.14999999999999997,
                        0.025000002F + threadLocalRandom.nextFloat() * 0.02F,
                        1.2F,
                        b(2756426, value16, 0.25F),
                        -0.10000001F,
                        0.6F,
                        24
                     );
               }
            }
         }
      }
   }

   private static void a(MatrixStack matrices16, boolean enabled14, float amount58, float amount59, float amount60, float amount61, float amount62, float amount63, float amount64) {
      if (enabled14) {
         amount62 = -amount62;
         amount63 = -amount63;
      }

      matrices16.translate((enabled14 ? -amount58 : amount58) / 16.0F, amount59 / 16.0F, amount60 / 16.0F);
      matrices16.multiply(new Quaternionf().rotationXYZ(amount61 * 3.1415925F / 180.0F, amount62 * 3.1415925F / 180.0F, amount63 * 3.1415925F / 180.0F));
      matrices16.scale(amount64, amount64, amount64);
   }

   public static void a(WorldModelRenderer worldModelRenderer3, SwordsFeature.Mode mode13, int value17, float amount65) {
      switch (mode13) {
         case MERCURY:
            a(worldModelRenderer3, value17);
            break;
         case SCYTHE:
            d(worldModelRenderer3, value17);
            break;
         case AXE:
            i(worldModelRenderer3, value17);
            break;
         case CRYSTAL:
            j(worldModelRenderer3, value17);
            break;
         case NEON:
            c(worldModelRenderer3, value17);
            break;
         case KATANA:
            e(worldModelRenderer3, value17);
            break;
         case FANG:
            l(worldModelRenderer3, value17);
            break;
         case BLOODY:
            c(worldModelRenderer3, value17, amount65);
            break;
         case LONGSWORD:
            h(worldModelRenderer3, value17);
            break;
         case RAPIER:
            f(worldModelRenderer3, value17);
            break;
         case CLEAVER:
            b(worldModelRenderer3, value17);
            break;
         case PLASMA:
            a(worldModelRenderer3, value17, amount65);
            break;
         case INFERNO:
            d(worldModelRenderer3, value17, amount65);
            break;
         case FROST:
            m(worldModelRenderer3, value17);
            break;
         case STORM:
            b(worldModelRenderer3, value17, amount65);
            break;
         case VOID:
            g(worldModelRenderer3, value17);
            break;
         case RUNE:
            e(worldModelRenderer3, value17, amount65);
            break;
         case BONE:
            k(worldModelRenderer3, value17);
      }
   }

   private static int b(int value18, int value19, float amount66) {
      return ThemeColors.a(0xFF000000 | value18, 0xFF000000 | value19, amount66) & 16777215;
   }

   private static void a(WorldModelRenderer worldModelRenderer4, float amount67, float amount68, float amount69, int value20, int value21, float... values8) {
      worldModelRenderer4.a(0, value20);
      worldModelRenderer4.a_method286().push();
      worldModelRenderer4.a_method286().translate(0.0F, amount67, 0.0F);
      worldModelRenderer4.a(0.0F, amount68 - amount67, amount69, amount69 * 1.0400001F, 14, true, true);
      worldModelRenderer4.a_method286().pop();
      worldModelRenderer4.a(1, value21);

      for (float amount70 : values8) {
         worldModelRenderer4.a_method286().push();
         worldModelRenderer4.a_method286().translate(0.0F, amount70, 0.0F);
         worldModelRenderer4.a(amount69 * 1.08F, amount69 * 0.23999998F, 18, 6);
         worldModelRenderer4.a_method286().pop();
      }
   }

   private static void a(WorldModelRenderer worldModelRenderer5, int value22) {
      int value23 = b(15331575, value22, 0.12F);
      int value24 = b(14542834, value22, 0.2F);
      worldModelRenderer5.a(1, value24);
      worldModelRenderer5.a(0.0F, -0.20000002F, 0.0F, 0.057999995F, 1.0F, 10, 16);
      worldModelRenderer5.a(3, b(value22, 16777215, 0.3F));
      worldModelRenderer5.a(0.0F, -0.25499997F, 0.0F, 0.023999998F, 1.0F, 8, 12);
      a(worldModelRenderer5, -0.15999998F, 0.15999998F, 0.036000002F, 1711655, value22, -0.11000001F, -0.020000001F, 0.06999999F);
      worldModelRenderer5.a(1, value24);
      worldModelRenderer5.a(-0.059999995F, 0.15999998F, -0.033999998F, 0.059999995F, 0.22499998F, 0.033999998F);

      for (int index5 = -1; index5 <= 1; index5 += 2) {
         float amount71 = index5;
         a(
            worldModelRenderer5,
            new float[][]{{amount71 * 0.054999996F, 0.19000001F}, {amount71 * 0.15F, 0.20500001F}, {amount71 * 0.22999999F, 0.25F}, {amount71 * 0.27999997F, 0.32000002F}},
            new float[]{0.06999999F, 0.059999995F, 0.044999998F, 0.02F},
            new float[]{0.05F, 0.042000003F, 0.031999998F, 0.02F},
            0.0F
         );
         worldModelRenderer5.a(amount71 * 0.28499997F, 0.33499998F, 0.0F, 0.022000002F, 1.0F, 8, 10);
      }

      worldModelRenderer5.a(3, b(value22, 16777215, 0.25F));
      worldModelRenderer5.a(0.0F, 0.19199999F, 0.036000002F, 0.020999998F, 1.0F, 8, 10);
      worldModelRenderer5.a(0.0F, 0.19199999F, -0.035999995F, 0.020999998F, 1.0F, 8, 10);
      worldModelRenderer5.a(4, value23);
      b(worldModelRenderer5, 0.22499998F, 0.5F, 0.23999998F, 0.25F, 0.052000005F, 0.05F, 0.0F, 3);
      b(worldModelRenderer5, 0.5F, 1.05F, 0.25F, 0.19000001F, 0.05F, 0.040000003F, 0.26999998F, 5);
      worldModelRenderer5.a(3, b(value22, 16777215, 0.4F));
      worldModelRenderer5.a(-0.016000003F, 0.26999998F, -0.026199998F, 0.015999999F, 1.0199999F, 0.026199998F);
   }

   private static void d(WorldModelRenderer worldModelRenderer6, int value25) {
      int value26 = 2761264;
      int value27 = b(13226716, value25, 0.12F);
      a(worldModelRenderer6, -0.61999995F, 1.3F, 0.03F, value26, b(12108496, value25, 0.3F), -0.56000006F, -0.120000005F, 0.25999996F, 0.8F, 1.2199999F);
      worldModelRenderer6.a(0, b(value25, 0, 0.35F));
      worldModelRenderer6.a_method286().push();
      worldModelRenderer6.a_method286().translate(0.0F, -0.120000005F, 0.0F);
      worldModelRenderer6.a(0.0F, 0.36000004F, 0.033999998F, 0.033999998F, 14, false, false);
      worldModelRenderer6.a_method286().pop();
      worldModelRenderer6.a(1, value27);
      worldModelRenderer6.a_method286().push();
      worldModelRenderer6.a_method286().translate(0.0F, -0.79999995F, 0.0F);
      worldModelRenderer6.a(0.0F, 0.18F, 0.0F, 0.031999998F, 12, false, true);
      worldModelRenderer6.a_method286().pop();
      worldModelRenderer6.a(1, b(3817292, value25, 0.15F));
      worldModelRenderer6.a(-0.054999996F, 1.2400001F, -0.044999998F, 0.054999996F, 1.3599999F, 0.044999998F);
      worldModelRenderer6.a(3, b(value25, 16777215, 0.3F));
      worldModelRenderer6.a(0.0F, 1.3F, 0.046999995F, 0.022000002F, 1.0F, 8, 10);
      worldModelRenderer6.a(0.0F, 1.3F, -0.047000002F, 0.022000002F, 1.0F, 8, 10);
      worldModelRenderer6.a(4, value27);
      float[][] values9 = f;
      float[] values10 = ck;
      float[] values11 = at;
      a(worldModelRenderer6, values9, values10, values11, -0.25F);
      worldModelRenderer6.a(3, b(value25, 16777215, 0.3F));
      a(worldModelRenderer6, values9, values10, values11, 1, 0.42F, 0.01F);
   }

   private static void i(WorldModelRenderer worldModelRenderer7, int value28) {
      int value29 = b(14542318, value28, 0.12F);
      a(worldModelRenderer7, -0.5F, 1.05F, 0.033000004F, 2892832, b(13215322, value28, 0.3F), -0.45000002F, -0.120000005F, 0.23999998F, 0.74000007F);
      worldModelRenderer7.a(1, b(13215322, value28, 0.3F));
      worldModelRenderer7.a(0.0F, -0.5199999F, 0.0F, 0.044999998F, 1.0F, 8, 12);
      worldModelRenderer7.a(1, b(3817292, value28, 0.12F));
      worldModelRenderer7.a(-0.052000005F, 0.76000005F, -0.050000004F, 0.052000005F, 1.0599998F, 0.05F);
      worldModelRenderer7.a(4, value29);
      worldModelRenderer7.a_method286().push();
      worldModelRenderer7.a_method286().translate(0.0F, 1.0599998F, 0.0F);
      worldModelRenderer7.a(0.0F, 0.2F, 0.033999998F, 0.0F, 12, false, false);
      worldModelRenderer7.a_method286().pop();

      for (int index6 = -1; index6 <= 1; index6 += 2) {
         a(worldModelRenderer7, index6, 0.0F, 0.90999997F, 0.05F, 0.4F, 58.0F, value28);
      }

      worldModelRenderer7.a(3, b(value28, 16777215, 0.35F));
      worldModelRenderer7.a(0.0F, 0.90999997F, 0.052000005F, 0.022000002F, 1.0F, 8, 10);
      worldModelRenderer7.a(0.0F, 0.90999997F, -0.052000005F, 0.022000002F, 1.0F, 8, 10);
   }

   private static void j(WorldModelRenderer worldModelRenderer8, int value30) {
      int value31 = b(13169407, value30, 0.45F);
      worldModelRenderer8.a(2, value31);
      b(worldModelRenderer8, -0.29999998F, -0.22000001F, 0.0F, 0.06999999F, 0.0F, 0.06999999F, 0.0F, 1);
      b(worldModelRenderer8, -0.22000001F, -0.16999999F, 0.06999999F, 0.044999998F, 0.06999999F, 0.044999998F, 0.0F, 1);
      a(worldModelRenderer8, -0.16999999F, 0.15999998F, 0.033999998F, 2501431, b(10135224, value30, 0.35F), -0.10000001F, 0.05F);
      worldModelRenderer8.a(1, b(10135224, value30, 0.3F));
      worldModelRenderer8.a(-0.13000001F, 0.15999998F, -0.033999998F, 0.12999998F, 0.21499999F, 0.033999998F);
      worldModelRenderer8.a(2, value31);
      b(worldModelRenderer8, 0.20999998F, 0.5F, 0.2F, 0.22999999F, 0.08F, 0.07500001F, 0.0F, 3);
      b(worldModelRenderer8, 0.5F, 1.0199999F, 0.22999999F, 0.15F, 0.07500001F, 0.05F, 0.3F, 5);
      float[][] values12 = new float[][]{
         {-0.10000001F, 0.21999998F, 40.0F, 0.18F},
         {0.1F, 0.21999998F, -40.0F, 0.18F},
         {-0.13000001F, 0.33999997F, 58.0F, 0.14F},
         {0.12999998F, 0.4F, -55.0F, 0.15F},
         {-0.120000005F, 0.55F, 62.0F, 0.10999999F},
         {0.10999999F, 0.65999997F, -60.0F, 0.1F},
         {-0.020000001F, 0.2F, 10.0F, 0.12F}
      };

      for (float[] values13 : values12) {
         worldModelRenderer8.a_method286().push();
         worldModelRenderer8.a_method286().translate(values13[0], values13[1], 0.0F);
         worldModelRenderer8.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(values13[2]));
         b(worldModelRenderer8, 0.0F, values13[3] * 0.55F, 0.05F, 0.040000003F, 0.044999998F, 0.034999996F, values13[3] * 0.45F, 1);
         worldModelRenderer8.a_method286().pop();
      }

      worldModelRenderer8.a(3, b(value31, 16777215, 0.55F));
      worldModelRenderer8.a(-0.0060000005F, 0.25999996F, -0.038500004F, 0.0060000005F, 0.98F, 0.038499996F);
   }

   private static void c(WorldModelRenderer worldModelRenderer9, int value32) {
      a(worldModelRenderer9, -0.20000002F, 0.17000002F, 0.038000003F, 2106414, 12108496, -0.14999999F, -0.040000003F, 0.06999999F);
      worldModelRenderer9.a(1, 2764604);
      worldModelRenderer9.a(-0.07000001F, 0.15F, -0.016000003F, 0.06999999F, 0.2F, 0.015999999F);
      worldModelRenderer9.a(-0.044999998F, 0.12999998F, -0.044999998F, 0.044999998F, 0.20999998F, 0.044999998F);
      worldModelRenderer9.a(3, value32);
      worldModelRenderer9.a_method286().push();
      worldModelRenderer9.a_method286().translate(0.0F, 0.20999998F, 0.0F);
      worldModelRenderer9.a(0.045999996F, 0.008999999F, 18, 6);
      worldModelRenderer9.a_method286().pop();
      worldModelRenderer9.a(0.0F, -0.22000001F, 0.0F, 0.03F, 1.0F, 8, 10);
      worldModelRenderer9.a(3, b(value32, 16777215, 0.62F));
      b(worldModelRenderer9, 0.21999998F, 1.1199999F, 0.1F, 0.08499999F, 0.059999995F, 0.05F, 0.1F, 5);
   }

   private static void e(WorldModelRenderer worldModelRenderer10, int value33) {
      int value34 = b(13215322, value33, 0.25F);
      worldModelRenderer10.a(1, value34);
      worldModelRenderer10.a_method286().push();
      worldModelRenderer10.a_method286().translate(0.0F, -0.27999997F, 0.0F);
      worldModelRenderer10.a(0.0F, 0.040000003F, 0.027999999F, 0.031000001F, 12, true, true);
      worldModelRenderer10.a_method286().pop();
      worldModelRenderer10.a(0, 1316121);
      worldModelRenderer10.a_method286().push();
      worldModelRenderer10.a_method286().translate(0.0F, -0.24000001F, 0.0F);
      worldModelRenderer10.a(0.0F, 0.44000003F, 0.03F, 0.031000001F, 12, false, false);
      worldModelRenderer10.a_method286().pop();
      worldModelRenderer10.a(0, b(value33, 0, 0.2F));

      for (int index7 = 0; index7 < 7; index7++) {
         float amount72 = -0.20999998F + index7 * 0.059999995F;

         for (int index8 = -1; index8 <= 1; index8 += 2) {
            worldModelRenderer10.a_method286().push();
            worldModelRenderer10.a_method286().translate(0.0F, amount72, 0.0F);
            worldModelRenderer10.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(index8 * 28.0F));
            worldModelRenderer10.a(-0.032999996F, -0.0069999998F, -0.032999996F, 0.033000004F, 0.0069999998F, 0.033000004F);
            worldModelRenderer10.a_method286().pop();
         }
      }

      worldModelRenderer10.a(1, b(3813926, value33, 0.2F));
      worldModelRenderer10.a_method286().push();
      worldModelRenderer10.a_method286().translate(0.0F, 0.2F, 0.0F);
      worldModelRenderer10.a(0.0F, 0.022000002F, 0.1F, 0.1F, 28, true, true);
      worldModelRenderer10.a_method286().pop();
      worldModelRenderer10.a(1, value34);
      worldModelRenderer10.a(-0.031999998F, 0.22199999F, -0.017999997F, 0.031999998F, 0.26999998F, 0.017999997F);
      worldModelRenderer10.a(4, 15660024);
      float[][] values14 = i;
      float[] values15 = au;
      float[] values16 = ai_recovered2;
      a(worldModelRenderer10, values14, values15, values16, 0.3F);
      worldModelRenderer10.a(3, b(16777215, value33, 0.3F));
      a(worldModelRenderer10, values14, values15, values16, -1, 0.32000002F, 0.0060000005F);
   }

   private static void l(WorldModelRenderer worldModelRenderer11, int value35) {
      int value36 = 2367534;
      worldModelRenderer11.a(1, value36);
      b(worldModelRenderer11, -0.29999998F, -0.17999999F, 0.0F, 0.059999995F, 0.0F, 0.05F, 0.0F, 1);
      a(worldModelRenderer11, -0.17999999F, 0.15999998F, 0.036000002F, 2760226, b(value35, 16734778, 0.4F), -0.120000005F, 0.0F, 0.1F);
      worldModelRenderer11.a(1, value36);

      for (int index9 = -1; index9 <= 1; index9 += 2) {
         worldModelRenderer11.a_method286().push();
         worldModelRenderer11.a_method286().translate(index9 * 0.040000003F, 0.19000001F, 0.0F);
         worldModelRenderer11.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index9 * 58.0F));
         worldModelRenderer11.a(0.0F, 0.21999998F, 0.033999998F, 0.0F, 12, true, false);
         worldModelRenderer11.a_method286().pop();
      }

      worldModelRenderer11.a(-0.06499999F, 0.15999998F, -0.033999998F, 0.065000005F, 0.22499998F, 0.033999998F);
      b(worldModelRenderer11, 0.22499998F, 0.55F, 0.21999998F, 0.23999998F, 0.05F, 0.045999996F, 0.0F, 3);
      b(worldModelRenderer11, 0.55F, 1.0F, 0.23999998F, 0.15F, 0.045999996F, 0.033999998F, 0.25F, 4);

      for (int index10 = 0; index10 < 7; index10++) {
         float amount73 = 0.26999998F + index10 * 0.1F;
         float amount74 = (0.235F - Math.max(0.0F, index10 - 3) * 0.022000002F) / 2.0F;

         for (int index11 = -1; index11 <= 1; index11 += 2) {
            float amount75 = index11 * amount74;
            float amount76 = index11 * (amount74 + 0.054999996F);
            worldModelRenderer11.a(amount75, amount73, 0.0139999995F, amount76, amount73 + 0.044999998F, 0.0F, amount76, amount73 + 0.044999998F, 0.0F, amount75, amount73 + 0.07500001F, 0.0139999995F);
            worldModelRenderer11.a(amount75, amount73, -0.014000001F, amount75, amount73 + 0.07500001F, -0.014000001F, amount76, amount73 + 0.044999998F, 0.0F, amount76, amount73 + 0.044999998F, 0.0F);
         }
      }

      worldModelRenderer11.a(3, b(value35, 16734778, 0.4F));
      float[] values17 = new float[]{0.0F, 0.034999996F, -0.029999997F, 0.03F, -0.020000001F, 0.01F, 0.0F};

      for (int index12 = 0; index12 + 1 < values17.length; index12++) {
         float amount77 = 0.26999998F + index12 * 0.12F;
         float amount78 = amount77 + 0.12F;

         for (int index13 = -1; index13 <= 1; index13 += 2) {
            float amount79 = index13 * 0.024500001F;
            worldModelRenderer11.a(
               values17[index12] - 0.0069999998F,
               amount77,
               amount79,
               values17[index12] + 0.0069999998F,
               amount77,
               amount79,
               values17[index12 + 1] + 0.0069999998F,
               amount78,
               amount79,
               values17[index12 + 1] - 0.0069999998F,
               amount78,
               amount79
            );
         }
      }
   }

   private static void a(WorldModelRenderer worldModelRenderer12, float amount80, float amount81, float amount82, int value37) {
      worldModelRenderer12.a(1, value37);
      worldModelRenderer12.a(
         new float[][]{
            {-amount81, amount80 - 0.02F, 0.0F}, {-amount81 * 0.5F, amount80 + 0.011999999F, 0.0F}, {amount81 * 0.5F, amount80 + 0.011999999F, 0.0F}, {amount81, amount80 - 0.02F, 0.0F}
         },
         amount82,
         8
      );
      worldModelRenderer12.a(-amount81, amount80 - 0.022000002F, 0.0F, amount82 * 1.5F, 1.0F, 6, 10);
      worldModelRenderer12.a(amount81, amount80 - 0.022000002F, 0.0F, amount82 * 1.5F, 1.0F, 6, 10);
      worldModelRenderer12.a(-0.034999996F, amount80 - 0.025000002F, -0.029999997F, 0.034999996F, amount80 + 0.03F, 0.03F);
   }

   private static float e(float amount83, float amount84, float amount85) {
      return amount85 / 2.0F * Math.max(0.0F, 1.0F - Math.abs(amount83) / (amount84 / 2.0F));
   }

   private static void c(WorldModelRenderer worldModelRenderer13, int value38, float amount86) {
      int value39 = 15002352;
      int value40 = b(5572365, value38, 0.1F);
      int value41 = b(11013918, value38, 0.12F);
      worldModelRenderer13.a(1, 6054252);
      worldModelRenderer13.a(0.0F, -0.20999998F, 0.0F, 0.042000003F, 1.0F, 8, 12);
      a(worldModelRenderer13, -0.17999999F, 0.15F, 0.031999998F, 2759188, 9080730, -0.11000001F, 0.0F, 0.1F);
      a(worldModelRenderer13, 0.17000002F, 0.17000002F, 0.015999999F, 9080730);
      worldModelRenderer13.a(4, value39);
      b(worldModelRenderer13, 0.2F, 1.0199999F, 0.12999998F, 0.1F, 0.036000002F, 0.025999999F, 0.18F, 5);
      worldModelRenderer13.a(4, b(value39, 0, 0.3F));
      worldModelRenderer13.a(-0.010999999F, 0.25F, -0.018600002F, 0.010999999F, 0.8600001F, 0.018599998F);
      float[][] values18 = new float[][]{
         {0.0F, 1.1600001F, 0.62F, 0.015999999F},
         {0.03F, 1.0199999F, 0.7799999F, 0.010999999F},
         {-0.031999998F, 1.0599998F, 0.7F, 0.011999999F},
         {0.015000001F, 0.9F, 0.5F, 0.008000001F},
         {-0.017999997F, 0.95F, 0.84000003F, 0.008999999F}
      };

      for (int index14 = -1; index14 <= 1; index14 += 2) {
         for (int index15 = 0; index15 < values18.length; index15++) {
            float[] values19 = values18[index15];
            worldModelRenderer13.a(11, index15 % 2 == 0 ? value41 : value40);
            byte value42 = 6;

            for (int index16 = 0; index16 < value42; index16++) {
               float amount87 = (float)index16 / value42;
               float amount88 = (float)(index16 + 1) / value42;
               float amount89 = values19[1] - (values19[1] - values19[2]) * amount87;
               float amount90 = values19[1] - (values19[1] - values19[2]) * amount88;
               float amount91 = values19[3] * (1.0F - 0.6F * amount87);
               float amount92 = values19[3] * (1.0F - 0.6F * amount88);
               float amount93 = values19[0] + 0.0060000005F * (float)Math.sin(amount87 * 9.0F + index15);
               float amount94 = values19[0] + 0.0060000005F * (float)Math.sin(amount88 * 9.0F + index15);
               float amount95 = 0.1F + 0.03F * (amount89 - 0.2F) / 0.82000005F;
               float amount96 = index14 * (e(amount93, 0.12F, 0.03F) + 0.0015999998F);
               float amount97 = index14 * (e(amount94, 0.12F, 0.03F) + 0.0015999998F);
               if (index14 > 0) {
                  worldModelRenderer13.a(amount93 - amount91, amount89, amount96, amount94 - amount92, amount90, amount97, amount94 + amount92, amount90, amount97, amount93 + amount91, amount89, amount96);
               } else {
                  worldModelRenderer13.a(amount93 - amount91, amount89, amount96, amount93 + amount91, amount89, amount96, amount94 + amount92, amount90, amount97, amount94 - amount92, amount90, amount97);
               }
            }

            worldModelRenderer13.a(values19[0], values19[2] - 0.004F, index14 * (e(values19[0], 0.12F, 0.03F) + 0.002F), values19[3] * 0.7F, 1.4F, 4, 8);
         }
      }

      float amount98 = amount86 % 1.3500001F / 1.3500001F;
      worldModelRenderer13.a(11, value41);
      worldModelRenderer13.a(0.0F, 1.1880002F - 0.02F * amount98, 0.0F, 0.0060000005F + 0.02F * amount98 * amount98, 1.25F, 6, 10);
   }

   private static void h(WorldModelRenderer worldModelRenderer14, int value43) {
      int value44 = b(15659766, value43, 0.05F);
      int value45 = b(7238782, value43, 0.15F);
      worldModelRenderer14.a(1, value45);
      worldModelRenderer14.a_method286().push();
      worldModelRenderer14.a_method286().translate(0.0F, -0.25F, 0.0F);
      worldModelRenderer14.a_method286().multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
      worldModelRenderer14.a(-0.017999997F, 0.017999997F, 0.05F, 0.05F, 24, true, true);
      worldModelRenderer14.a(0.05F, 0.008000001F, 24, 6);
      worldModelRenderer14.a_method286().pop();
      worldModelRenderer14.a(11, 3810328);
      worldModelRenderer14.a_method286().push();
      worldModelRenderer14.a_method286().translate(0.0F, -0.20000002F, 0.0F);
      worldModelRenderer14.a(0.0F, 0.33999997F, 0.031000001F, 0.027999999F, 14, false, false);
      worldModelRenderer14.a_method286().pop();
      worldModelRenderer14.a(11, 2758672);

      for (int index17 = 0; index17 < 9; index17++) {
         worldModelRenderer14.a_method286().push();
         worldModelRenderer14.a_method286().translate(0.0F, -0.17999999F + index17 * 0.036000002F, 0.0F);
         worldModelRenderer14.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(26.0F));
         worldModelRenderer14.a(-0.032999996F, -0.0049999994F, -0.032999996F, 0.033000004F, 0.005F, 0.033000004F);
         worldModelRenderer14.a_method286().pop();
      }

      worldModelRenderer14.a(1, value45);
      worldModelRenderer14.a(
         new float[][]{
            {-0.20999998F, 0.10999999F, 0.0F},
            {-0.120000005F, 0.15999998F, 0.0F},
            {0.0F, 0.17200002F, 0.0F},
            {0.12F, 0.15999998F, 0.0F},
            {0.20999998F, 0.10999999F, 0.0F}
         },
         0.015000001F,
         8
      );
      worldModelRenderer14.a(-0.21499999F, 0.105000004F, 0.0F, 0.02F, 1.0F, 6, 10);
      worldModelRenderer14.a(0.21499999F, 0.105000004F, 0.0F, 0.02F, 1.0F, 6, 10);
      worldModelRenderer14.a(-0.040000003F, 0.15F, -0.029999997F, 0.040000003F, 0.2F, 0.03F);
      worldModelRenderer14.a(4, value44);
      b(worldModelRenderer14, 0.2F, 1.1799998F, 0.12F, 0.08499999F, 0.031999998F, 0.022000002F, 0.15999998F, 6);
      worldModelRenderer14.a(4, b(value44, 0, 0.27999997F));
      worldModelRenderer14.a(-0.010000001F, 0.23999998F, -0.016600002F, 0.01F, 0.92F, 0.016600002F);
   }

   private static void f(WorldModelRenderer worldModelRenderer15, int value46) {
      int value47 = b(14266972, value46, 0.2F);
      int value48 = 15660024;
      worldModelRenderer15.a(1, value47);
      worldModelRenderer15.a(0.0F, -0.22999999F, 0.0F, 0.03F, 0.042000003F, 0.03F, 6, 12);
      worldModelRenderer15.a(1, b(value47, 0, 0.3F));

      for (int index18 = 0; index18 < 10; index18++) {
         worldModelRenderer15.a_method286().push();
         worldModelRenderer15.a_method286().translate(0.0F, -0.17999999F + index18 * 0.03F, 0.0F);
         worldModelRenderer15.a(0.025999999F, 0.0060000005F, 12, 4);
         worldModelRenderer15.a_method286().pop();
      }

      worldModelRenderer15.a(1, value47);
      worldModelRenderer15.a_method286().push();
      worldModelRenderer15.a_method286().translate(0.0F, 0.12F, 0.0F);
      worldModelRenderer15.a_method286().scale(1.0F, -1.0F, 1.0F);
      worldModelRenderer15.a(0.08499999F, 0.059999995F, 0.08499999F, 2.2F, 6, 24, 0.0, 6.283185307179585);
      worldModelRenderer15.a_method286().pop();

      for (int index19 = 0; index19 < 3; index19++) {
         float amount99 = (float)Math.toRadians(-40.0F + 40.0F * index19);
         float amount100 = (float)Math.cos(amount99);
         float amount101 = (float)Math.sin(amount99);
         worldModelRenderer15.a(
            new float[][]{
               {amount100 * 0.08F, 0.1F, amount101 * 0.08F}, {amount100 * 0.12F, 0.02F, amount101 * 0.12F}, {amount100 * 0.1F, -0.120000005F, amount101 * 0.1F}, {0.0F, -0.20999998F, 0.0F}
            },
            0.0069999998F,
            6
         );
      }

      worldModelRenderer15.a(new float[][]{{-0.20000002F, 0.12F, 0.0F}, {0.0F, 0.125F, 0.0F}, {0.2F, 0.12F, 0.0F}}, 0.008000001F, 6);
      worldModelRenderer15.a(-0.20000002F, 0.12F, 0.0F, 0.0139999995F, 1.0F, 5, 8);
      worldModelRenderer15.a(0.2F, 0.12F, 0.0F, 0.0139999995F, 1.0F, 5, 8);
      worldModelRenderer15.a(4, value48);
      b(worldModelRenderer15, 0.12999998F, 1.2799999F, 0.05F, 0.03F, 0.03F, 0.02F, 0.12F, 6);
   }

   private static void b(WorldModelRenderer worldModelRenderer16, int value49) {
      int value50 = b(9344674, value49, 0.08F);
      int value51 = 15922680;
      worldModelRenderer16.a(4, value50);
      worldModelRenderer16.a(-0.16999999F, 0.2F, -0.031999998F, 0.15F, 1.3F, 0.031999998F);
      worldModelRenderer16.a(4, value51);
      worldModelRenderer16.a(0.15F, 0.2F, 0.031999998F, 0.20999998F, 0.2F, 0.0F, 0.20999998F, 1.2400001F, 0.0F, 0.15F, 1.3F, 0.031999998F);
      worldModelRenderer16.a(0.15F, 0.2F, -0.031999998F, 0.15F, 1.3F, -0.031999998F, 0.20999998F, 1.2400001F, 0.0F, 0.20999998F, 0.2F, 0.0F);
      worldModelRenderer16.a(4, value50);
      worldModelRenderer16.a(-0.16999999F, 1.3F, 0.031999998F, 0.15F, 1.3F, 0.031999998F, 0.20999998F, 1.2400001F, 0.0F, -0.16999999F, 1.3800001F, 0.0F);
      worldModelRenderer16.a(-0.16999999F, 1.3F, -0.031999998F, -0.16999999F, 1.3800001F, 0.0F, 0.20999998F, 1.2400001F, 0.0F, 0.15F, 1.3F, -0.031999998F);
      worldModelRenderer16.a(11, 1053206);

      for (float amount102 : new float[]{0.55F, 0.85F}) {
         for (int index20 = -1; index20 <= 1; index20 += 2) {
            worldModelRenderer16.a_method286().push();
            worldModelRenderer16.a_method286().translate(-0.07000001F, amount102, index20 * 0.032499995F);
            worldModelRenderer16.a_method286().multiply(RotationAxis.POSITIVE_X.rotationDegrees(index20 * 90.0F));
            worldModelRenderer16.c(0.040000003F, 18);
            worldModelRenderer16.a_method286().pop();
         }
      }

      worldModelRenderer16.a(1, 12107464);

      for (int index21 = 0; index21 < 6; index21++) {
         float amount103 = 0.3F + index21 * 0.18F;
         worldModelRenderer16.a(-0.14999999F, amount103, 0.033999998F, 0.008999999F, 0.6F, 4, 8);
         worldModelRenderer16.a(-0.14999999F, amount103, -0.033999998F, 0.008999999F, 0.6F, 4, 8);
      }

      worldModelRenderer16.a(1, 3817290);
      worldModelRenderer16.a(-0.059999995F, 0.14F, -0.044999998F, 0.059999995F, 0.2F, 0.044999998F);
      worldModelRenderer16.a(0, 14209734);
      worldModelRenderer16.a_method286().push();
      worldModelRenderer16.a_method286().translate(0.0F, -0.45000002F, 0.0F);
      worldModelRenderer16.a(0.0F, 0.5899999F, 0.033999998F, 0.033999998F, 12, true, false);
      worldModelRenderer16.a_method286().pop();
      worldModelRenderer16.a(0, 12103842);

      for (int index22 = 0; index22 < 14; index22++) {
         worldModelRenderer16.a_method286().push();
         worldModelRenderer16.a_method286().translate(0.0F, -0.43000004F + index22 * 0.042000003F, 0.0F);
         worldModelRenderer16.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(22.0F));
         worldModelRenderer16.a(-0.035999995F, -0.0060000005F, -0.035999995F, 0.036000002F, 0.0060000005F, 0.036000002F);
         worldModelRenderer16.a_method286().pop();
      }

      worldModelRenderer16.a(7, b(value49, 2097152, 0.3F));
      worldModelRenderer16.a(new float[][]{{0.0F, -0.45999998F, 0.0F}, {0.02F, -0.54999995F, 0.01F}, {0.034999996F, -0.65999997F, 0.0F}}, 0.008000001F, 5);
   }

   private static void a(WorldModelRenderer worldModelRenderer17, int value52, float amount104) {
      a(worldModelRenderer17, -0.22000001F, 0.15F, 0.036000002F, 1843241, 12108496, -0.16999999F, -0.07000001F, 0.03F);
      worldModelRenderer17.a(1, 2764604);

      for (int index23 = 0; index23 < 4; index23++) {
         worldModelRenderer17.a_method286().push();
         worldModelRenderer17.a_method286().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F + index23 * 90.0F));
         worldModelRenderer17.a(0.03F, 0.0F, -0.0039999997F, 0.057999995F, 0.12F, 0.004F);
         worldModelRenderer17.a_method286().pop();
      }

      worldModelRenderer17.a(3, value52);
      worldModelRenderer17.a_method286().push();
      worldModelRenderer17.a_method286().translate(0.0F, 0.17000002F, 0.0F);
      worldModelRenderer17.a(0.040000003F, 0.008000001F, 18, 6);
      worldModelRenderer17.a_method286().pop();
      float amount105 = 0.92F + 0.08F * (float)Math.sin(amount104 * 37.0F);
      float[] values20 = new float[au.length];
      float[] values21 = new float[au.length];
      float[] values22 = new float[au.length];

      for (int index24 = 0; index24 < values20.length; index24++) {
         values20[index24] = au[index24] * 1.05F * amount105;
         values21[index24] = au[index24] * 0.42F;
         values22[index24] = 0.03F;
      }

      worldModelRenderer17.a(3, b(value52, 0, 0.05F));
      a(worldModelRenderer17, a(i, -0.07999999F), values20, values22, 0.0F);
      worldModelRenderer17.a(3, b(value52, 16777215, 0.8F));
      float[] values23 = new float[values22.length];
      Arrays.fill(values23, 0.036000002F);
      a(worldModelRenderer17, a(i, -0.07999999F), values21, values23, 0.0F);
   }

   private static float[][] a(float[][] values24, float amount106) {
      float[][] values25 = new float[values24.length][];

      for (int index25 = 0; index25 < values24.length; index25++) {
         values25[index25] = new float[]{values24[index25][0], values24[index25][1] + amount106};
      }

      return values25;
   }

   private static void d(WorldModelRenderer worldModelRenderer18, int value53, float amount107) {
      int value54 = b(16738846, value53, 0.3F);
      int value55 = b(16765562, value53, 0.15F);
      a(worldModelRenderer18, -0.17999999F, 0.15F, 0.033999998F, 1708052, b(9058848, value53, 0.3F), -0.10000001F, 0.05F);
      worldModelRenderer18.a(1, 2761252);

      for (int index26 = -1; index26 <= 1; index26 += 2) {
         worldModelRenderer18.a_method286().push();
         worldModelRenderer18.a_method286().translate(index26 * 0.05F, 0.18F, 0.0F);
         worldModelRenderer18.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index26 * 64.0F));
         worldModelRenderer18.a(0.0F, 0.15999998F, 0.03F, 0.0F, 10, true, false);
         worldModelRenderer18.a_method286().pop();
      }

      worldModelRenderer18.a(4, 3025452);
      b(worldModelRenderer18, 0.2F, 1.0199999F, 0.15F, 0.10999999F, 0.040000003F, 0.03F, 0.18F, 5);
      worldModelRenderer18.a(3, value54);
      worldModelRenderer18.a(-0.008000001F, 0.23999998F, -0.020499999F, 0.008000001F, 1.0F, 0.020499999F);

      for (int index27 = 0; index27 < 12; index27++) {
         float amount108 = 0.25999996F + index27 * 0.06800001F;
         float amount109 = (0.15F - 0.040000003F * (amount108 - 0.2F) / 0.82000005F) / 2.0F;

         for (int index28 = -1; index28 <= 1; index28 += 2) {
            float amount110 = (0.05F + 0.034999996F * (float)Math.sin(amount107 * (8.0F + index27) + index27 * 1.7F + index28)) * (1.0F - 0.3F * index27 / 12.0F);
            worldModelRenderer18.a_method286().push();
            worldModelRenderer18.a_method286().translate(index28 * amount109, amount108, 0.0F);
            worldModelRenderer18.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index28 * 32.0F));
            worldModelRenderer18.a(12, index27 % 2 == 0 ? value54 : value55);
            worldModelRenderer18.a(0.0F, Math.max(0.01F, amount110), 0.0139999995F, 0.0F, 6, false, false);
            worldModelRenderer18.a_method286().pop();
         }
      }
   }

   private static void m(WorldModelRenderer worldModelRenderer19, int value56) {
      int value57 = b(13628159, value56, 0.35F);
      int value58 = b(15265526, value56, 0.15F);
      a(worldModelRenderer19, -0.17999999F, 0.14F, 0.031999998F, 1975859, value58, -0.10000001F, 0.040000003F);
      worldModelRenderer19.a(1, value58);

      for (int index29 = 0; index29 < 6; index29++) {
         worldModelRenderer19.a_method286().push();
         worldModelRenderer19.a_method286().translate(0.0F, 0.17000002F, 0.0F);
         worldModelRenderer19.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(index29 * 60.0F));
         worldModelRenderer19.a(new float[][]{{0.0F, 0.0F, 0.0F}, {0.0F, 0.089999996F, 0.0F}}, 0.008000001F, 5);
         worldModelRenderer19.a(new float[][]{{0.0F, 0.054999996F, 0.0F}, {0.025000002F, 0.07500001F, 0.0F}}, 0.005F, 4);
         worldModelRenderer19.a(new float[][]{{0.0F, 0.054999996F, 0.0F}, {-0.025000002F, 0.07500001F, 0.0F}}, 0.005F, 4);
         worldModelRenderer19.a_method286().pop();
      }

      worldModelRenderer19.a(2, value57);
      b(worldModelRenderer19, 0.21999998F, 1.0400001F, 0.12F, 0.089999996F, 0.040000003F, 0.03F, 0.18F, 5);

      for (int index30 = 0; index30 < 10; index30++) {
         float amount111 = 0.27999997F + index30 * 0.08F;
         float amount112 = 0.059999995F - 0.015000001F * index30 / 10.0F;

         for (int index31 = -1; index31 <= 1; index31 += 2) {
            if ((index30 + (index31 > 0 ? 1 : 0)) % 2 != 0) {
               worldModelRenderer19.a_method286().push();
               worldModelRenderer19.a_method286().translate(index31 * amount112, amount111, 0.0F);
               worldModelRenderer19.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index31 * (50.0F + 10.0F * (index30 % 3))));
               worldModelRenderer19.a(2, b(value57, 16777215, 0.3F));
               worldModelRenderer19.a(0.0F, 0.05F, 0.011999999F, 0.0F, 6, true, false);
               worldModelRenderer19.a_method286().pop();
            }
         }
      }

      worldModelRenderer19.a(3, b(value57, 16777215, 0.55F));
      worldModelRenderer19.a(-0.0049999994F, 0.25999996F, -0.020499999F, 0.005F, 1.0F, 0.020499999F);
   }

   private static void b(WorldModelRenderer worldModelRenderer20, int value59, float amount113) {
      int value60 = b(14216447, value59, 0.3F);
      a(worldModelRenderer20, -0.17999999F, 0.15F, 0.033999998F, 1711656, b(12108496, value59, 0.3F), -0.120000005F, -0.020000001F, 0.08F);
      a(worldModelRenderer20, 0.17000002F, 0.15F, 0.0139999995F, b(10135224, value59, 0.3F));
      worldModelRenderer20.a(4, 14212838);
      b(worldModelRenderer20, 0.2F, 1.0199999F, 0.12999998F, 0.1F, 0.036000002F, 0.025999999F, 0.18F, 5);
      worldModelRenderer20.a(4, 3159102);
      worldModelRenderer20.a(-0.016000003F, 0.23999998F, -0.018600002F, 0.015999999F, 0.95F, 0.018599998F);
      int value61 = (int)(amount113 * 14.0F);
      worldModelRenderer20.a(3, value60);

      for (int index32 = -1; index32 <= 1; index32 += 2) {
         for (int index33 = 0; index33 < 2; index33++) {
            byte value62 = 9;
            float[][] values26 = new float[value62][];

            for (int index34 = 0; index34 < value62; index34++) {
               float amount114 = (float)index34 / (value62 - 1);
               float amount115 = 0.23999998F + 0.92F * amount114;
               float amount116 = (float)Math.sin(value61 * 13.700001F + index34 * 7.0999994F + index33 * 31.0F + index32 * 5.0F) * 0.034999996F * (1.0F - 0.5F * amount114);
               float amount117 = (index33 == 0 ? -0.020000001F : 0.02F) + amount116;
               values26[index34] = new float[]{amount117, amount115, index32 * (e(amount117, 0.12F, 0.03F) + 0.004F)};
            }

            worldModelRenderer20.a(values26, 0.0034999999F, 4);
         }
      }
   }

   private static void g(WorldModelRenderer worldModelRenderer21, int value63) {
      int value64 = b(10181887, value63, 0.4F);
      a(worldModelRenderer21, -0.17999999F, 0.15F, 0.033999998F, 789010, b(3811930, value63, 0.3F), -0.10000001F, 0.05F);
      worldModelRenderer21.a(6, b(2759242, value63, 0.2F));

      for (int index35 = -1; index35 <= 1; index35 += 2) {
         worldModelRenderer21.a_method286().push();
         worldModelRenderer21.a_method286().translate(index35 * 0.040000003F, 0.18F, 0.0F);
         worldModelRenderer21.a_method286().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-index35 * 40.0F));
         worldModelRenderer21.a(0.03F, 0.1F, 0.02F, 5);
         worldModelRenderer21.a_method286().pop();
      }

      worldModelRenderer21.a(11, 460300);
      b(worldModelRenderer21, 0.2F, 1.0400001F, 0.14F, 0.1F, 0.036000002F, 0.025999999F, 0.18F, 5);
      worldModelRenderer21.a(3, value64);

      for (int index36 = -1; index36 <= 1; index36 += 2) {
         float amount118 = index36;
         worldModelRenderer21.a(
            new float[][]{
               {amount118 * 0.06899999F, 0.20999998F, 0.0F}, {amount118 * 0.059999995F, 0.62F, 0.0F}, {amount118 * 0.05F, 1.0400001F, 0.0F}, {0.0F, 1.2199999F, 0.0F}
            },
            0.004F,
            4
         );
      }
   }

   private static void e(WorldModelRenderer worldModelRenderer22, int value65, float amount119) {
      int value66 = b(value65, 16777215, 0.25F);
      a(worldModelRenderer22, -0.17999999F, 0.15F, 0.033999998F, 2237998, b(8029332, value65, 0.2F), -0.120000005F, 0.0F, 0.1F);
      a(worldModelRenderer22, 0.17000002F, 0.15999998F, 0.015000001F, b(6976130, value65, 0.2F));
      worldModelRenderer22.a(4, 5133924);
      b(worldModelRenderer22, 0.2F, 1.0199999F, 0.12999998F, 0.1F, 0.036000002F, 0.025999999F, 0.18F, 5);
      float amount120 = amount119 * 0.8F % 1.6F;

      for (int index37 = 0; index37 < 6; index37++) {
         float amount121 = 0.3F + index37 * 0.12F;
         float amount122 = Math.max(0.0F, 1.0F - Math.abs(amount120 - index37 / 5.0F * 1.2F) * 3.0F);
         int value67 = b(b(value65, 0, 0.55F), value66, 0.25F + 0.75F * amount122);
         worldModelRenderer22.a(3, value67);

         for (int index38 = -1; index38 <= 1; index38 += 2) {
            float amount123 = index38 * 0.018599998F;
            float[][] values27 = a_recovered2[index37 % a_recovered2.length];

            for (float[] values28 : values27) {
               float amount124 = values28[0] * 0.03F;
               float amount125 = amount121 + values28[1] * 0.03F;
               float amount126 = values28[2] * 0.03F;
               float amount127 = amount121 + values28[3] * 0.03F;
               float amount128 = -(amount127 - amount125);
               float amount129 = amount126 - amount124;
               float amount130 = (float)Math.sqrt(amount128 * amount128 + amount129 * amount129) + 1.0E-6F;
               float amount131 = 0.0034999999F;
               amount128 = amount128 / amount130 * amount131;
               amount129 = amount129 / amount130 * amount131;
               if (index38 > 0) {
                  worldModelRenderer22.a(
                     amount124 - amount128,
                     amount125 - amount129,
                     amount123,
                     amount126 - amount128,
                     amount127 - amount129,
                     amount123,
                     amount126 + amount128,
                     amount127 + amount129,
                     amount123,
                     amount124 + amount128,
                     amount125 + amount129,
                     amount123
                  );
               } else {
                  worldModelRenderer22.a(
                     amount124 - amount128,
                     amount125 - amount129,
                     amount123,
                     amount124 + amount128,
                     amount125 + amount129,
                     amount123,
                     amount126 + amount128,
                     amount127 + amount129,
                     amount123,
                     amount126 - amount128,
                     amount127 - amount129,
                     amount123
                  );
               }
            }
         }
      }
   }

   private static void k(WorldModelRenderer worldModelRenderer23, int value68) {
      int value69 = 15129798;
      int value70 = 12563098;
      worldModelRenderer23.a(13, value70);
      worldModelRenderer23.a(0.0F, -0.22000001F, 0.0F, 0.05F, 0.040000003F, 0.044999998F, 6, 12);
      worldModelRenderer23.a(0, b(5913126, value68, 0.15F));
      worldModelRenderer23.a_method286().push();
      worldModelRenderer23.a_method286().translate(0.0F, -0.18999998F, 0.0F);
      worldModelRenderer23.a(0.0F, 0.33999997F, 0.033000004F, 0.031000001F, 12, false, false);
      worldModelRenderer23.a_method286().pop();
      worldModelRenderer23.a(7, b(value68, 1052688, 0.35F));

      for (int index39 = 0; index39 < 6; index39++) {
         worldModelRenderer23.a_method286().push();
         worldModelRenderer23.a_method286().translate(0.0F, -0.14999999F + index39 * 0.05F, 0.0F);
         worldModelRenderer23.a(0.034999996F, 0.0060000005F, 12, 4);
         worldModelRenderer23.a_method286().pop();
      }

      worldModelRenderer23.a(13, value69);
      worldModelRenderer23.a(0.0F, 0.18F, 0.0F, 0.06999999F, 0.05F, 0.05F, 6, 12);
      float[][] values29 = new float[12][];
      float[] values30 = new float[12];
      float[] values31 = new float[12];

      for (int index40 = 0; index40 < 12; index40++) {
         float amount132 = index40 / 11.0F;
         values29[index40] = new float[]{0.059999995F * amount132 * amount132 - 0.040000003F * amount132, 0.2F + 0.95F * amount132};
         values30[index40] = 0.15F * (1.0F - 0.75F * amount132 * amount132) + 0.0060000005F;
         values31[index40] = 0.05F * (1.0F - 0.6F * amount132);
      }

      a(worldModelRenderer23, values29, values30, values31, -0.25F);
      worldModelRenderer23.a(13, b(value69, 16777215, 0.2F));

      for (int index41 = 1; index41 < 10; index41++) {
         float[] values32 = a(values29, index41);
         float amount133 = values30[index41] / 2.0F;
         worldModelRenderer23.a_method286().push();
         worldModelRenderer23.a_method286().translate(values29[index41][0] - values32[0] * amount133, values29[index41][1] - values32[1] * amount133, 0.0F);
         worldModelRenderer23.a_method286().multiply(RotationAxis.POSITIVE_Z.rotation((float)Math.atan2(-values32[1], -values32[0]) - 1.5707963F));
         worldModelRenderer23.a(0.0F, 0.040000003F, 0.011999999F, 0.0F, 6, false, false);
         worldModelRenderer23.a_method286().pop();
      }
   }

   private static void a(net.minecraft.client.util.math.MatrixStack.Entry entry14, VertexConsumer vertexConsumer6, SwordsFeature.Mode mode14, int value71, float amount134) {
      int value72 = b(value71, 16777215, 0.3F);
      switch (mode14) {
         case MERCURY:
            for (int index42 = -1; index42 <= 1; index42 += 2) {
               float amount135 = index42;
               a(
                  entry14,
                  vertexConsumer6,
                  new float[][]{{amount135 * 0.12F, 0.22999999F}, {amount135 * 0.125F, 0.5F}, {amount135 * 0.095000006F, 1.05F}, {0.0F, 1.3199999F}},
                  0.027999999F,
                  0.011999999F,
                  value71,
                  0.7F,
                  amount134
               );
            }

            a(entry14, vertexConsumer6, new float[][]{{0.0F, 0.26999998F}, {0.0F, 1.0199999F}}, 0.05F, 0.03F, value72, 0.55F, amount134 * 0.7F);
            a(entry14, vertexConsumer6, 0.0F, -0.25499997F, 0.0F, 0.06999999F, value72, amount134);
            a(entry14, vertexConsumer6, 0.0F, 0.19199999F, 0.036000002F, 0.059999995F, value72, amount134);
            a(entry14, vertexConsumer6, 0.0F, 0.19199999F, -0.035999995F, 0.059999995F, value72, amount134);
            break;
         case SCYTHE:
            float[][] values33 = a(f, ck, 1, 0.92F);
            a(entry14, vertexConsumer6, values33, 0.044999998F, 0.01F, value71, 0.8F, amount134);
            a(entry14, vertexConsumer6, 0.0F, 1.3F, 0.046999995F, 0.06999999F, value72, amount134);
            a(entry14, vertexConsumer6, 0.0F, 1.3F, -0.047000002F, 0.06999999F, value72, amount134);
            break;
         case AXE:
            for (int index43 = -1; index43 <= 1; index43 += 2) {
               float[][] values34 = new float[13][];

               for (int index44 = 0; index44 <= 12; index44++) {
                  float amount136 = (float)Math.toRadians(-58.0F + 116.0F * index44 / 12.0F);
                  float amount137 = 1.0F + 0.12F * (float)Math.cos(amount136 / Math.toRadians(58.0) * 3.1415926535897936 / 2.0);
                  values34[index44] = new float[]{
                     (float)Math.cos(amount136) * index43 * 0.4F * amount137 * 0.9700001F, 0.90999997F + (float)Math.sin(amount136) * 0.4F * amount137 * 0.9700001F
                  };
               }

               a(entry14, vertexConsumer6, values34, 0.040000003F, 0.040000003F, value71, 0.75F, amount134);
            }

            a(entry14, vertexConsumer6, 0.0F, 0.90999997F, 0.052000005F, 0.06999999F, value72, amount134);
            a(entry14, vertexConsumer6, 0.0F, 0.90999997F, -0.052000005F, 0.06999999F, value72, amount134);
            break;
         case CRYSTAL:
            a(entry14, vertexConsumer6, new float[][]{{0.0F, 0.23999998F}, {0.0F, 0.6F}, {0.0F, 1.2799999F}}, 0.089999996F, 0.040000003F, value72, 0.55F, amount134 * 0.6F);

            for (int index45 = -1; index45 <= 1; index45 += 2) {
               float amount138 = index45;
               a(
                  entry14,
                  vertexConsumer6,
                  new float[][]{{amount138 * 0.1F, 0.21999998F}, {amount138 * 0.114999995F, 0.5F}, {amount138 * 0.07500001F, 1.0199999F}, {0.0F, 1.3199999F}},
                  0.022000002F,
                  0.01F,
                  value71,
                  0.45F,
                  amount134
               );
            }
            break;
         case NEON:
            a(entry14, vertexConsumer6, new float[][]{{0.0F, 0.20999998F}, {0.0F, 0.7F}, {0.0F, 1.2199999F}}, 0.17000002F, 0.12F, value71, 0.85F, amount134 * 0.5F);
            a(entry14, vertexConsumer6, new float[][]{{0.0F, 0.21999998F}, {0.0F, 1.2F}}, 0.059999995F, 0.05F, b(value71, 16777215, 0.7F), 0.9F, amount134 * 0.8F);
            a(entry14, vertexConsumer6, 0.0F, 0.20999998F, 0.0F, 0.089999996F, value72, amount134);
            break;
         case KATANA:
            a(entry14, vertexConsumer6, a(i, au, -1, 0.9F), 0.022000002F, 0.008000001F, b(value71, 16777215, 0.35F), 0.5F, amount134);
            break;
         case FANG:
            int value73 = b(value71, 16734778, 0.4F);
            float[] values35 = new float[]{0.0F, 0.034999996F, -0.029999997F, 0.03F, -0.020000001F, 0.01F, 0.0F};
            float[][] values36 = new float[values35.length][];

            for (int index46 = 0; index46 < values35.length; index46++) {
               values36[index46] = new float[]{values35[index46], 0.26999998F + index46 * 0.12F};
            }

            a(entry14, vertexConsumer6, values36, 0.05F, 0.03F, value73, 0.75F, amount134);
         case BLOODY:
         case CLEAVER:
         case BONE:
         default:
            break;
         case LONGSWORD:
         case RAPIER:
            a(entry14, vertexConsumer6, 0.0F, 0.17000002F, 0.03F, 0.05F, 16777215, amount134);
            break;
         case PLASMA:
            a(entry14, vertexConsumer6, a(i, -0.07999999F), 0.15999998F, 0.1F, value71, 0.85F, amount134 * 0.5F);
            a(entry14, vertexConsumer6, a(i, -0.07999999F), 0.05F, 0.034999996F, b(value71, 16777215, 0.75F), 0.9F, amount134 * 0.9F);
            a(entry14, vertexConsumer6, 0.0F, 0.17000002F, 0.0F, 0.089999996F, value72, amount134);
            break;
         case INFERNO:
            int value74 = b(16738846, value71, 0.3F);

            for (int index47 = -1; index47 <= 1; index47 += 2) {
               float amount139 = index47;
               a(
                  entry14,
                  vertexConsumer6,
                  new float[][]{{amount139 * 0.07500001F, 0.23999998F}, {amount139 * 0.065000005F, 0.62F}, {amount139 * 0.05F, 1.0199999F}, {0.0F, 1.2F}},
                  0.059999995F,
                  0.03F,
                  value74,
                  0.7F,
                  amount134
               );
            }

            a(entry14, vertexConsumer6, new float[][]{{0.0F, 0.23999998F}, {0.0F, 1.0F}}, 0.03F, 0.02F, b(value74, 16777215, 0.3F), 0.6F, amount134 * 0.7F);
            break;
         case FROST:
            a(entry14, vertexConsumer6, new float[][]{{0.0F, 0.23999998F}, {0.0F, 0.7F}, {0.0F, 1.2F}}, 0.06999999F, 0.03F, b(12577023, value71, 0.35F), 0.5F, amount134 * 0.6F);

            for (int index48 = 0; index48 < 4; index48++) {
               float amount140 = HatFeature.h(amount134 * 1.3F, index48 * 2.3F);
               if (amount140 > 0.05F) {
                  a(entry14, vertexConsumer6, index48 % 2 == 0 ? -0.050000004F : 0.05F, 0.35F + index48 * 0.2F, 0.02F, 0.05F * amount140, 16777215, amount134);
               }
            }
            break;
         case STORM:
            a(
               entry14,
               vertexConsumer6,
               new float[][]{{0.0F, 0.23999998F}, {0.0F, 0.7F}, {0.0F, 1.1600001F}},
               0.08F,
               0.05F,
               b(12572927, value71, 0.3F),
               0.35F + 0.25F * (float)Math.abs(Math.sin(amount134 * 23.0)),
               amount134
            );
            a(entry14, vertexConsumer6, 0.0F, 1.2F, 0.0F, 0.08F, value72, amount134);
            break;
         case VOID:
            int value75 = b(10181887, value71, 0.4F);

            for (int index49 = -1; index49 <= 1; index49 += 2) {
               float amount141 = index49;
               a(
                  entry14,
                  vertexConsumer6,
                  new float[][]{{amount141 * 0.06899999F, 0.20999998F}, {amount141 * 0.059999995F, 0.62F}, {amount141 * 0.05F, 1.0400001F}, {0.0F, 1.2199999F}},
                  0.03F,
                  0.011999999F,
                  value75,
                  0.6F,
                  amount134
               );
            }

            for (int index50 = 0; index50 < 9; index50++) {
               float amount142 = 0.27999997F + (index50 * 0.13700001F + amount134 * 0.03F) % 0.85F;
               float amount143 = 0.044999998F * (float)Math.sin(index50 * 2.7F + amount134 * 0.4F);
               a(entry14, vertexConsumer6, amount143, amount142, 0.02F, 0.02F + 0.015000001F * (float)Math.sin(amount134 * 3.0F + index50), b(16777215, value75, 0.3F), amount134);
            }
            break;
         case RUNE:
            a(entry14, vertexConsumer6, new float[][]{{0.0F, 0.27999997F}, {0.0F, 0.95F}}, 0.05F, 0.040000003F, b(value71, 16777215, 0.2F), 0.35F, amount134 * 0.8F);
      }
   }

   private static void a(net.minecraft.client.util.math.MatrixStack.Entry entry15, VertexConsumer vertexConsumer7, float[][] values37, float amount144, float amount145, int value76, float amount146, float amount147) {
      Matrix4f positionMatrix2 = entry15.getPositionMatrix();
      float amount148 = positionMatrix2.transformDirection(1.0F, 0.0F, 0.0F, new Vector3f()).length();
      int length2 = values37.length;
      int value77 = (length2 - 1) * 6;
      Vector3f vector3f17 = null;
      Vector3f vector3f18 = null;
      float amount149 = 0.0F;

      for (int index51 = 0; index51 <= value77; index51++) {
         float amount150 = (float)index51 / value77;
         float amount151 = amount150 * (length2 - 1);
         int value78 = Math.min(length2 - 2, (int)amount151);
         float amount152 = amount151 - value78;
         float amount153 = values37[value78][0] + (values37[value78 + 1][0] - values37[value78][0]) * amount152;
         float amount154 = values37[value78][1] + (values37[value78 + 1][1] - values37[value78][1]) * amount152;
         Vector3f vector3f19 = positionMatrix2.transformPosition(amount153, amount154, 0.0F, new Vector3f());
         float amount155 = values37[value78 + 1][0] - values37[value78][0];
         float amount156 = values37[value78 + 1][1] - values37[value78][1];
         Vector3f vector3f20 = positionMatrix2.transformDirection(amount155, amount156, 0.0F, new Vector3f());
         Vector3f vector3f21 = vector3f20.cross(new Vector3f(vector3f19).negate(), new Vector3f());
         if (!(vector3f21.lengthSquared() < 1.0E-14F)) {
            float amount157 = (amount144 + (amount145 - amount144) * amount150) * amount148;
            vector3f21.normalize().mul(amount157);
            if (vector3f17 != null) {
               EffectRenderLayers.a(
                  d,
                  vertexConsumer7,
                  vector3f17.x,
                  vector3f17.y,
                  vector3f17.z,
                  vector3f18.x,
                  vector3f18.y,
                  vector3f18.z,
                  vector3f19.x,
                  vector3f19.y,
                  vector3f19.z,
                  vector3f21.x,
                  vector3f21.y,
                  vector3f21.z,
                  amount149,
                  amount150,
                  value76,
                  amount146 * (1.0F - 0.25F * amount149),
                  amount146 * (1.0F - 0.25F * amount150),
                  amount147 * 0.35F,
                  9
               );
            }

            vector3f17 = vector3f19;
            vector3f18 = vector3f21;
            amount149 = amount150;
         }
      }
   }

   private static void a(net.minecraft.client.util.math.MatrixStack.Entry entry16, VertexConsumer vertexConsumer8, float amount158, float amount159, float amount160, float amount161, int value79, float amount162) {
      Matrix4f positionMatrix3 = entry16.getPositionMatrix();
      float amount163 = positionMatrix3.transformDirection(1.0F, 0.0F, 0.0F, new Vector3f()).length();
      Vector3f vector3f22 = positionMatrix3.transformPosition(amount158, amount159, amount160, new Vector3f());
      Vector3f vector3f23 = new Vector3f(vector3f22).negate().normalize();
      Vector3f vector3f24 = new Vector3f(0.0F, 1.0F, 0.0F).cross(vector3f23, new Vector3f());
      if (vector3f24.lengthSquared() < 1.0E-8F) {
         vector3f24.set(1.0F, 0.0F, 0.0F);
      }

      vector3f24.normalize();
      Vector3f vector3f25 = vector3f23.cross(vector3f24, new Vector3f()).normalize();
      float amount164 = 0.85F + 0.15F * (float)Math.sin(amount162 * 3.0999997F + amount158 * 9.0F + amount159 * 7.0F);
      EffectRenderLayers.a(d, vertexConsumer8, vector3f22.x, vector3f22.y, vector3f22.z, vector3f24, vector3f25, amount161 * amount163 * amount164, EffectRenderLayers.c(value79, 0.9F), 0, amount162, 0.0F, 0.0F, 0.0F);
   }

   private static float b_method69(SwordsFeature.Mode mode15) {
      return switch (mode15) {
         case SCYTHE -> 0.42F;
         case KATANA -> 0.25999996F;
         default -> 0.32000002F;
      };
   }

   static void a(WorldModelRenderer worldModelRenderer24, float[][] values38, float[] values39, float[] values40, int value80, float amount165, float amount166) {
      int length3 = values38.length;

      for (int index52 = 0; index52 + 1 < length3; index52++) {
         float[] values41 = a(values38, index52);
         float[] values42 = a(values38, index52 + 1);
         float amount167 = value80 * values39[index52] / 2.0F * (1.0F - amount165);
         float amount168 = value80 * values39[index52 + 1] / 2.0F * (1.0F - amount165);
         float amount169 = values38[index52][0] + values41[0] * amount167;
         float amount170 = values38[index52][1] + values41[1] * amount167;
         float amount171 = values38[index52 + 1][0] + values42[0] * amount168;
         float amount172 = values38[index52 + 1][1] + values42[1] * amount168;
         float amount173 = values40[index52] / 2.0F * amount165 * 0.55F + 0.0015F;
         float amount174 = values40[index52 + 1] / 2.0F * amount165 * 0.55F + 0.0015F;
         float amount175 = -value80 * values41[0] * amount166;
         float amount176 = -value80 * values41[1] * amount166;
         float amount177 = -value80 * values42[0] * amount166;
         float amount178 = -value80 * values42[1] * amount166;
         worldModelRenderer24.a(amount169, amount170, amount173, amount169 + amount175, amount170 + amount176, amount173, amount171 + amount177, amount172 + amount178, amount174, amount171, amount172, amount174);
         worldModelRenderer24.a(amount169, amount170, -amount173, amount171, amount172, -amount174, amount171 + amount177, amount172 + amount178, -amount174, amount169 + amount175, amount170 + amount176, -amount173);
      }
   }

   static void a(WorldModelRenderer worldModelRenderer25, float amount179, float amount180, float amount181, float amount182, float amount183, float amount184, float amount185, float amount186) {
      float amount187 = amount179 - amount181 / 2.0F;
      float amount188 = amount179 + amount181 / 2.0F;
      float amount189 = amount183 - amount185 / 2.0F;
      float amount190 = amount183 + amount185 / 2.0F;
      float amount191 = amount182 / 2.0F;
      float amount192 = amount186 / 2.0F;
      worldModelRenderer25.a(amount187, amount180, 0.0F, amount179, amount180, amount191, amount183, amount184, amount192, amount189, amount184, 0.0F);
      worldModelRenderer25.a(amount179, amount180, amount191, amount188, amount180, 0.0F, amount190, amount184, 0.0F, amount183, amount184, amount192);
      worldModelRenderer25.a(amount188, amount180, 0.0F, amount179, amount180, -amount191, amount183, amount184, -amount192, amount190, amount184, 0.0F);
      worldModelRenderer25.a(amount179, amount180, -amount191, amount187, amount180, 0.0F, amount189, amount184, 0.0F, amount183, amount184, -amount192);
   }

   private static float[] a(float[][] values43, int value81) {
      int value82 = Math.max(0, value81 - 1);
      int value83 = Math.min(values43.length - 1, value81 + 1);
      float amount193 = values43[value83][0] - values43[value82][0];
      float amount194 = values43[value83][1] - values43[value82][1];
      float amount195 = (float)Math.sqrt(amount193 * amount193 + amount194 * amount194);
      return amount195 < 1.0E-6F ? new float[]{1.0F, 0.0F} : new float[]{-amount194 / amount195, amount193 / amount195};
   }

   private void x(WorldRenderContext worldRenderContext3) {
      if (!this.ai_recovered1.isEmpty()) {
         MinecraftClient instance7 = MinecraftClient.getInstance();
         ClientPlayerEntity player7 = instance7.player;
         if (player7 == null) {
            this.ai_recovered1.clear();
         } else {
            float tickProgress2 = instance7.getRenderTickCounter().getTickProgress(false);
            Vec3d vec3d3 = worldRenderContext3.worldState().cameraRenderState.pos;
            Vec3d cameraPosVec2 = player7.getCameraPosVec(tickProgress2);
            VertexConsumer buffer = worldRenderContext3.consumers().getBuffer(EffectRenderLayers.a);
            net.minecraft.client.util.math.MatrixStack.Entry entry17 = worldRenderContext3.matrices().peek();
            long timestamp4 = System.nanoTime();
            float amount196 = Canvas.ad();
            Iterator iterator2 = this.ai_recovered1.iterator();

            while (iterator2.hasNext()) {
               SwordsFeature.Data data = (SwordsFeature.Data)iterator2.next();
               float amount197 = (float)(timestamp4 - data.start()) / 1.0E9F;
               float amount198 = b_method69(data.style());
               if (amount197 > amount198) {
                  iterator2.remove();
               } else {
                  float amount199 = amount197 / amount198;
                  switch (data.style()) {
                     case MERCURY:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, 36.0F * data.side(), 0.95F, 72.0F, 0.19000001F, amount196);
                        break;
                     case SCYTHE:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, 8.0F * data.side(), 1.25F, 78.0F, 0.23999998F, amount196);
                        break;
                     case AXE:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, 82.0F * data.side(), 0.85F, 62.0F, 0.21999998F, amount196);
                        break;
                     case CRYSTAL:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, 30.0F * data.side(), 0.9F, 70.0F, 0.17000002F, amount196);
                        break;
                     case NEON:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, -28.0F * data.side(), 0.95F, 72.0F, 0.2F, amount196);
                        break;
                     case KATANA:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, 32.0F, 0.95F, 70.0F, 0.1F, amount196);
                        if (amount199 > 0.18F) {
                           a(entry17, buffer, data, cameraPosVec2, vec3d3, (amount199 - 0.18F) / 0.82000005F, -36.0F, 0.9F, 70.0F, 0.089999996F, amount196);
                        }
                        break;
                     case FANG:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, -40.0F * data.side(), 0.9F, 70.0F, 0.2F, amount196);
                        break;
                     case BLOODY:
                     case LONGSWORD:
                     default:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, 34.0F * data.side(), 0.95F, 70.0F, 0.18F, amount196);
                        break;
                     case RAPIER:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, 8.0F * data.side(), 1.0F, 40.0F, 0.08F, amount196);
                        break;
                     case CLEAVER:
                        a(entry17, buffer, data, cameraPosVec2, vec3d3, amount199, 70.0F * data.side(), 1.0F, 80.0F, 0.3F, amount196);
                  }
               }
            }
         }
      }
   }

   private static float[][] a(float[][] values44, float[] values45, int value84, float amount200) {
      float[][] values46 = new float[values44.length][];

      for (int index53 = 0; index53 < values44.length; index53++) {
         float[] values47 = a(values44, index53);
         float amount201 = value84 * values45[index53] / 2.0F * amount200;
         values46[index53] = new float[]{values44[index53][0] + values47[0] * amount201, values44[index53][1] + values47[1] * amount201};
      }

      return values46;
   }

   private void bm(MinecraftClient client4) {
      ClientPlayerEntity player8 = client4.player;
      if (player8 != null) {
         boolean handSwinging2 = player8.handSwinging;
         int handSwingTicks2 = player8.handSwingTicks;
         boolean enabled15 = handSwinging2 && (!this.fq || handSwingTicks2 < this.we);
         this.fq = handSwinging2;
         this.we = handSwingTicks2;
         if (enabled15 && (Boolean)this.bk.a() && player8.getMainHandStack().isIn(ItemTags.SWORDS)) {
            SwordsFeature.Mode mode16 = (SwordsFeature.Mode)this.ag.a();
            int value85 = this.h.f();
            if (!client4.options.getPerspective().isFirstPerson()) {
               this.ai_recovered1.add(new SwordsFeature.Data(System.nanoTime(), mode16, value85, player8.getRotationVec(1.0F), this.ap));
            }

            this.ap = -this.ap;
            this.am++;
            if (mode16 == SwordsFeature.Mode.FANG || mode16 == SwordsFeature.Mode.CRYSTAL || mode16 == SwordsFeature.Mode.NEON || mode16 == SwordsFeature.Mode.AXE) {
               Vec3d eyePos = player8.getEyePos();
               Vec3d rotationVec2 = player8.getRotationVec(1.0F);
               int value86 = mode16 == SwordsFeature.Mode.CRYSTAL ? 3 : (mode16 == SwordsFeature.Mode.NEON ? 0 : 1);
               int value87 = mode16 == SwordsFeature.Mode.FANG ? b(value85, 16734778, 0.4F) : b(value85, 16777215, 0.3F);

               for (int index54 = 0; index54 < 14; index54++) {
                  double amount202 = 1.1 + this.e.nextDouble() * 0.5;
                  double amount203 = eyePos.x + rotationVec2.x * amount202 + (this.e.nextDouble() - 0.5) * 1.2000000000000002;
                  double amount204 = eyePos.y + rotationVec2.y * amount202 + (this.e.nextDouble() - 0.5) * 0.7999999999999999;
                  double amount205 = eyePos.z + rotationVec2.z * amount202 + (this.e.nextDouble() - 0.5) * 1.2000000000000002;
                  LightCache.a(
                     value86,
                     amount203,
                     amount204,
                     amount205,
                     (this.e.nextDouble() - 0.5) * 1.6000000000000003,
                     this.e.nextDouble() * 1.4000000000000001,
                     (this.e.nextDouble() - 0.5) * 1.6000000000000003,
                     0.05F + this.e.nextFloat() * 0.05F,
                     0.45F + this.e.nextFloat() * 0.35F,
                     value87,
                     4.0F,
                     2.0F,
                     8
                  );
               }
            }
         }
      }
   }

   static void a(WorldModelRenderer worldModelRenderer26, float[][] values48, float[] values49, float[] values50, float amount206) {
      int length4 = values48.length;
      float[][] values51 = new float[length4][];
      float[][] values52 = new float[length4][];
      float[][] values53 = new float[length4][];
      float[][] values54 = new float[length4][];

      for (int index55 = 0; index55 < length4; index55++) {
         float[] values55 = a(values48, index55);
         float amount207 = values48[index55][0];
         float amount208 = values48[index55][1];
         float amount209 = values49[index55] / 2.0F;
         float amount210 = values50[index55] / 2.0F;
         float amount211 = amount207 + values55[0] * amount209 * amount206 * 2.0F;
         float amount212 = amount208 + values55[1] * amount209 * amount206 * 2.0F;
         values51[index55] = new float[]{amount207 + values55[0] * amount209, amount208 + values55[1] * amount209};
         values52[index55] = new float[]{amount207 - values55[0] * amount209, amount208 - values55[1] * amount209};
         values53[index55] = new float[]{amount211, amount212, amount210};
         values54[index55] = new float[]{amount211, amount212, -amount210};
      }

      for (int index56 = 0; index56 + 1 < length4; index56++) {
         worldModelRenderer26.a(
            values51[index56][0],
            values51[index56][1],
            0.0F,
            values53[index56][0],
            values53[index56][1],
            values53[index56][2],
            values53[index56 + 1][0],
            values53[index56 + 1][1],
            values53[index56 + 1][2],
            values51[index56 + 1][0],
            values51[index56 + 1][1],
            0.0F
         );
         worldModelRenderer26.a(
            values53[index56][0],
            values53[index56][1],
            values53[index56][2],
            values52[index56][0],
            values52[index56][1],
            0.0F,
            values52[index56 + 1][0],
            values52[index56 + 1][1],
            0.0F,
            values53[index56 + 1][0],
            values53[index56 + 1][1],
            values53[index56 + 1][2]
         );
         worldModelRenderer26.a(
            values52[index56][0],
            values52[index56][1],
            0.0F,
            values54[index56][0],
            values54[index56][1],
            values54[index56][2],
            values54[index56 + 1][0],
            values54[index56 + 1][1],
            values54[index56 + 1][2],
            values52[index56 + 1][0],
            values52[index56 + 1][1],
            0.0F
         );
         worldModelRenderer26.a(
            values54[index56][0],
            values54[index56][1],
            values54[index56][2],
            values51[index56][0],
            values51[index56][1],
            0.0F,
            values51[index56 + 1][0],
            values51[index56 + 1][1],
            0.0F,
            values54[index56 + 1][0],
            values54[index56 + 1][1],
            values54[index56 + 1][2]
         );
      }
   }

   static {
      for (int index57 = 0; index57 < 12; index57++) {
         float amount213 = index57 / 11.0F;
         f[index57] = new float[]{
            -0.029999997F - 0.95F * amount213, 1.3299999F + 0.12F * (float)Math.sin(3.1415926535897936 * amount213 * 0.7999999999999999) - 0.42F * amount213 * amount213
         };
         ck[index57] = 0.2F * (1.0F - amount213 * amount213 * 0.92F);
         at[index57] = 0.044999998F * (1.0F - 0.7F * amount213);
      }

      ck[11] = 0.004F;

      for (int index58 = 0; index58 < 14; index58++) {
         float amount214 = index58 / 13.0F;
         i[index58] = new float[]{-0.089999996F * amount214 * amount214, 0.26999998F + 1.08F * amount214};
         au[index58] = 0.08499999F * (1.0F - 0.2F * amount214);
         ai_recovered2[index58] = 0.025999999F * (1.0F - 0.3F * amount214);
      }

      au[13] = 0.0060000005F;
      a_recovered2 = new float[][][]{
         {{0.0F, -1.0F, 0.0F, 1.0F}, {0.0F, 0.2F, 0.7F, 0.9F}, {0.0F, -0.29999998F, -0.6999999F, 0.4F}},
         {{-0.59999996F, -1.0F, -0.59999996F, 1.0F}, {-0.59999996F, 1.0F, 0.6F, 0.0F}, {0.6F, 0.0F, -0.59999996F, -1.0F}},
         {{0.0F, -1.0F, 0.0F, 1.0F}, {-0.6999999F, 0.6F, 0.7F, -0.20000002F}},
         {{-0.59999996F, 1.0F, 0.6F, -1.0F}, {0.6F, 1.0F, -0.59999996F, -1.0F}, {-0.59999996F, 0.0F, 0.6F, 0.0F}},
         {{0.0F, 1.0F, -0.6999999F, -1.0F}, {0.0F, 1.0F, 0.7F, -1.0F}, {-0.34999996F, -0.10000001F, 0.35F, -0.10000001F}},
         {{-0.59999996F, 1.0F, -0.59999996F, -1.0F}, {0.6F, 1.0F, 0.6F, -1.0F}, {-0.59999996F, 0.3F, 0.6F, -0.29999998F}}
      };
      d = new MatrixStack().peek();
   }

   private static void a(
      net.minecraft.client.util.math.MatrixStack.Entry entry18, VertexConsumer vertexConsumer9, SwordsFeature.Data data2, Vec3d vec3d4, Vec3d vec3d5, float amount215, float amount216, float amount217, float amount218, float amount219, float amount220
   ) {
      Vector3f vector3f26 = new Vector3f((float)data2.look().x, (float)data2.look().y, (float)data2.look().z).normalize();
      Vector3f vector3f27 = vector3f26.cross(new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f());
      if (vector3f27.lengthSquared() < 1.0E-6F) {
         vector3f27.set(1.0F, 0.0F, 0.0F);
      }

      vector3f27.normalize();
      Vector3f vector3f28 = vector3f27.cross(vector3f26, new Vector3f()).normalize();
      float amount221 = (float)Math.toRadians(amount216);
      float amount222 = (float)Math.cos(amount221);
      float amount223 = (float)Math.sin(amount221);
      Vector3f vector3f29 = new Vector3f(vector3f27).mul(amount222).add(new Vector3f(vector3f28).mul(amount223));
      Vector3f vector3f30 = new Vector3f(vector3f27).mul(-amount223).add(new Vector3f(vector3f28).mul(amount222));
      float amount224 = 1.1500001F + amount217 * 0.45F;
      Vector3f vector3f31 = new Vector3f(vector3f26)
         .mul(amount224)
         .sub(new Vector3f(vector3f30).mul(amount217 * 0.62F))
         .add((float)(vec3d4.x - vec3d5.x), (float)(vec3d4.y - vec3d5.y), (float)(vec3d4.z - vec3d5.z));
      float amount225 = (float)Math.toRadians(amount218);
      float amount226 = data2.side();
      float amount227 = Math.min(1.0F, amount215 * 1.7F);
      float amount228 = -amount225 + 2.0F * amount225 * (1.0F - (1.0F - amount227) * (1.0F - amount227));
      float amount229 = Math.max(-amount225, amount228 - 2.0F * amount225 * 0.8F);
      float amount230 = 1.0F - a(0.5F, 1.0F, amount215);
      int value88 = data2.style() == SwordsFeature.Mode.FANG ? b(data2.rgb(), 16734778, 0.4F) : data2.rgb();
      byte value89 = 26;
      Vector3f vector3f32 = null;
      Vector3f vector3f33 = null;
      float amount231 = 0.0F;

      for (int index59 = 0; index59 <= value89; index59++) {
         float amount232 = (float)index59 / value89;
         float amount233 = (amount229 + (amount228 - amount229) * amount232) * amount226;
         float amount234 = (float)Math.sin(amount233);
         float amount235 = (float)Math.cos(amount233);
         Vector3f vector3f34 = new Vector3f(vector3f31)
            .add(new Vector3f(vector3f29).mul(amount217 * amount234))
            .add(new Vector3f(vector3f30).mul(amount217 * amount235))
            .sub(new Vector3f(vector3f26).mul(0.21999998F * amount235));
         Vector3f vector3f35 = new Vector3f(vector3f29)
            .mul(amount235 * amount226)
            .sub(new Vector3f(vector3f30).mul(amount234 * amount226))
            .add(new Vector3f(vector3f26).mul(0.21999998F * amount234 * amount226));
         Vector3f vector3f36 = vector3f35.cross(new Vector3f(vector3f34).negate(), new Vector3f());
         if (!(vector3f36.lengthSquared() < 1.0E-12F)) {
            float amount236 = amount219 * (float)Math.pow(amount232, 0.7999999999999999) * (amount232 > 0.92F ? 1.0F - (amount232 - 0.92F) / 0.08F * 0.6F : 1.0F);
            vector3f36.normalize().mul(Math.max(0.003F, amount236));
            if (vector3f32 != null) {
               float amount237 = 0.95F * amount231 * amount230;
               float amount238 = 0.95F * amount232 * amount230;
               EffectRenderLayers.a(
                  entry18,
                  vertexConsumer9,
                  vector3f32.x,
                  vector3f32.y,
                  vector3f32.z,
                  vector3f33.x,
                  vector3f33.y,
                  vector3f33.z,
                  vector3f34.x,
                  vector3f34.y,
                  vector3f34.z,
                  vector3f36.x,
                  vector3f36.y,
                  vector3f36.z,
                  amount231,
                  amount232,
                  value88,
                  amount237,
                  amount238,
                  amount220 * 0.6F,
                  9
               );
            }

            vector3f32 = vector3f34;
            vector3f33 = vector3f36;
            amount231 = amount232;
         }
      }
   }

   private static float a(float amount239, float amount240, float amount241) {
      float amount242 = Math.max(0.0F, Math.min(1.0F, (amount241 - amount239) / (amount240 - amount239)));
      return amount242 * amount242 * (3.0F - 2.0F * amount242);
   }

   static void a(WorldModelRenderer worldModelRenderer27, int value90, float amount243, float amount244, float amount245, float amount246, float amount247, int value91) {
      byte value92 = 14;
      float[][] values56 = new float[value92 + 1][];
      float[][] values57 = new float[value92 + 1][];
      float[][] values58 = new float[value92 + 1][];
      float[][] values59 = new float[value92 + 1][];

      for (int index60 = 0; index60 <= value92; index60++) {
         float amount248 = (float)Math.toRadians(-amount247 + 2.0F * amount247 * index60 / value92);
         float amount249 = 1.0F + 0.12F * (float)Math.cos(amount248 / Math.toRadians(amount247) * 3.1415926535897936 / 2.0);
         float amount250 = (float)Math.cos(amount248) * value90;
         float amount251 = (float)Math.sin(amount248);
         float amount252 = amount246 * amount249;
         values56[index60] = new float[]{amount243 + amount250 * amount245, amount244 + amount251 * amount245 * 1.6F, 0.044999998F};
         values57[index60] = new float[]{amount243 + amount250 * amount245, amount244 + amount251 * amount245 * 1.6F, -0.044999998F};
         values58[index60] = new float[]{amount243 + amount250 * amount252, amount244 + amount251 * amount252, 0.0060000005F};
         values59[index60] = new float[]{amount243 + amount250 * amount252, amount244 + amount251 * amount252, -0.0060000005F};
      }

      for (int index61 = 0; index61 < value92; index61++) {
         worldModelRenderer27.a(
            values56[index61][0],
            values56[index61][1],
            values56[index61][2],
            values56[index61 + 1][0],
            values56[index61 + 1][1],
            values56[index61 + 1][2],
            values58[index61 + 1][0],
            values58[index61 + 1][1],
            values58[index61 + 1][2],
            values58[index61][0],
            values58[index61][1],
            values58[index61][2]
         );
         worldModelRenderer27.a(
            values57[index61][0],
            values57[index61][1],
            values57[index61][2],
            values59[index61][0],
            values59[index61][1],
            values59[index61][2],
            values59[index61 + 1][0],
            values59[index61 + 1][1],
            values59[index61 + 1][2],
            values57[index61 + 1][0],
            values57[index61 + 1][1],
            values57[index61 + 1][2]
         );
         worldModelRenderer27.a(
            values58[index61][0],
            values58[index61][1],
            values58[index61][2],
            values58[index61 + 1][0],
            values58[index61 + 1][1],
            values58[index61 + 1][2],
            values59[index61 + 1][0],
            values59[index61 + 1][1],
            values59[index61 + 1][2],
            values59[index61][0],
            values59[index61][1],
            values59[index61][2]
         );
      }

      for (int value93 : new int[]{0, value92}) {
         worldModelRenderer27.a(
            values56[value93][0],
            values56[value93][1],
            values56[value93][2],
            values58[value93][0],
            values58[value93][1],
            values58[value93][2],
            values59[value93][0],
            values59[value93][1],
            values59[value93][2],
            values57[value93][0],
            values57[value93][1],
            values57[value93][2]
         );
      }

      worldModelRenderer27.a(3, b(value91, 16777215, 0.3F));

      for (int index62 = 0; index62 < value92; index62++) {
         float amount253 = 0.9F;
         float[] values60 = values58[index62];
         float[] values61 = values58[index62 + 1];
         float amount254 = amount243 + (values60[0] - amount243) * amount253;
         float amount255 = amount244 + (values60[1] - amount244) * amount253;
         float amount256 = amount243 + (values61[0] - amount243) * amount253;
         float amount257 = amount244 + (values61[1] - amount244) * amount253;
         float amount258 = 0.0117999995F;
         worldModelRenderer27.a(amount254, amount255, amount258, values60[0], values60[1], amount258 * 0.62F, values61[0], values61[1], amount258 * 0.62F, amount256, amount257, amount258);
         worldModelRenderer27.a(amount254, amount255, -amount258, amount256, amount257, -amount258, values61[0], values61[1], -amount258 * 0.62F, values60[0], values60[1], -amount258 * 0.62F);
      }

      worldModelRenderer27.a(4, b(14542318, value91, 0.12F));
   }

   static void b(WorldModelRenderer worldModelRenderer28, float amount259, float amount260, float amount261, float amount262, float amount263, float amount264, float amount265, int value94) {
      for (int index63 = 0; index63 < value94; index63++) {
         float amount266 = (float)index63 / value94;
         float amount267 = (float)(index63 + 1) / value94;
         a(
            worldModelRenderer28,
            0.0F,
            amount259 + (amount260 - amount259) * amount266,
            amount261 + (amount262 - amount261) * amount266,
            amount263 + (amount264 - amount263) * amount266,
            0.0F,
            amount259 + (amount260 - amount259) * amount267,
            amount261 + (amount262 - amount261) * amount267,
            amount263 + (amount264 - amount263) * amount267
         );
      }

      if (!(amount265 <= 0.0F)) {
         float amount268 = amount262 / 2.0F;
         float amount269 = amount264 / 2.0F;
         float amount270 = amount260 + amount265;
         worldModelRenderer28.a(-amount268, amount260, 0.0F, 0.0F, amount260, amount269, 0.0F, amount270, 0.0F, 0.0F, amount270, 0.0F);
         worldModelRenderer28.a(0.0F, amount260, amount269, amount268, amount260, 0.0F, 0.0F, amount270, 0.0F, 0.0F, amount270, 0.0F);
         worldModelRenderer28.a(amount268, amount260, 0.0F, 0.0F, amount260, -amount269, 0.0F, amount270, 0.0F, 0.0F, amount270, 0.0F);
         worldModelRenderer28.a(0.0F, amount260, -amount269, -amount268, amount260, 0.0F, 0.0F, amount270, 0.0F, 0.0F, amount270, 0.0F);
      }
   }

   private record Data(long start, SwordsFeature.Mode style, int rgb, Vec3d look, int side) {
   }

   private static final class Entry {
      long ei;
      float ly;
      final long[] b;
      int bf;
      final float[] ca;
      boolean gd;
      final float[][] e;
      long by;
      float ra = 0.625F;
      float ph;
      final float[] r;
      int ep;
      @Nullable String ds;
      final float[] al;
      final float[] bw = new float[9];
      long da;

      private Entry() {
         this.ca = new float[9];
         this.al = new float[9];
         this.r = new float[9];
         this.b = new long[40];
         this.e = new float[40][6];
      }
   }

   public enum Mode {
      MERCURY,
      SCYTHE,
      AXE,
      CRYSTAL,
      NEON,
      KATANA,
      FANG,
      BLOODY,
      LONGSWORD,
      RAPIER,
      CLEAVER,
      PLASMA,
      INFERNO,
      FROST,
      STORM,
      VOID,
      RUNE,
      BONE,
      DAMASCUS,
      SAKURA,
      GREATSWORD,
      STAFF,
      WAND,
      ORB,
      TRIDENT,
      HAMMER,
      CHAINSWORD,
      KHOPESH,
      FLAMBERGE;
   }

   public enum Mode2 {
      SLASH,
      CHOP,
      SWEEP,
      THRUST,
      TWIRL,
      BOOMERANG,
      JAVELIN,
      JUGGLE,
      CROSS,
      RISING,
      SPINNER,
      SLAM,
      WINDMILL,
      FLURRY,
      TELEKINESIS;

      String de() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}
