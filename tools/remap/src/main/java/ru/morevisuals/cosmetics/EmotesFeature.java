package ru.morevisuals.cosmetics;

import java.util.function.BiConsumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.world.NametagsFeature;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.render.geometry.WorldProjection;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.hud.HudRenderer;
import ru.morevisuals.island.IslandNotification;
import ru.morevisuals.island.NotificationQueue;

public final class EmotesFeature extends Feature implements HudRenderer {
   public static final String cv = "cosmetic.emotes";
   private static @Nullable AnimationPose a;
   public static int mk;
   public static int jg;
   private static long eh;
   private static final FontStyle g = new FontStyle(FontFace.UNBOUNDED_800, 26.0F, -0.010000001F, false);
   private static @Nullable Perspective b_recovered1;
   private static boolean aw;
   private SettingTypes.BooleanSetting bt;
   public static volatile @Nullable BiConsumer<AnimationPose, Boolean> b_recovered2;
   private static final float dj = 0.25F;
   private static boolean am;
   private static long fe;

   private static boolean a(ClientPlayerEntity player2) {
      int value = Math.max(player2.getLastAttackedTime(), player2.getLastAttackTime());
      return player2.hurtTime > 0 || value > 0 && player2.age - value < 100;
   }

   public EmotesFeature() {
      super(
         FeatureDescriptor.b("cosmetic.emotes")
            .a(FeatureCategory.COSMETICS)
            .a("user")
            .a(0, 0)
            .a(true)
            .c("emotes", "emote wheel", "эмоции", "жесты", "танец", "помахать", "сесть", "gg")
            .a()
      );
   }

   private static @Nullable EmotesFeature a_method8() {
      return ClientRuntime.a_method249().b("cosmetic.emotes") instanceof EmotesFeature emotesFeature && ClientRuntime.a_method249().c("cosmetic.emotes") ? emotesFeature : null;
   }

   private static float av() {
      long timestamp = System.nanoTime();
      float amount = Math.min(1.0F, (float)(timestamp - fe) / 1.0E9F / 0.25F);
      float amount2 = eh == 0L ? 1.0F : Math.max(0.0F, 1.0F - (float)(timestamp - eh) / 1.0E9F / 0.25F);
      float amount3 = Math.min(amount, amount2);
      return amount3 * amount3 * (3.0F - 2.0F * amount3);
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.bt = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".camera", true));
   }

   @Override
   protected void ah() {
      j();
   }

   public static void cx() {
      MinecraftClient instance = MinecraftClient.getInstance();
      if (a_method8() != null && instance.player != null && instance.currentScreen == null) {
         if (a(instance.player)) {
            ap();
         } else {
            instance.setScreen(new EmoteScreen());
         }
      }
   }

   private static void a(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState) {
      MinecraftClient instance2 = MinecraftClient.getInstance();
      ClientPlayerEntity player3 = instance2.player;
      if (player3 != null) {
         if (playerEntityRenderState.id == player3.getId()) {
            AnimationPose animationPose = a;
            if (animationPose != null && a_method8() != null) {
               animationPose.a(playerEntityModel, (float)(System.nanoTime() - fe) / 1.0E9F, av());
               AnimationPose.a(playerEntityModel);
            }
         } else if (instance2.world != null) {
            Entity entityById = instance2.world.getEntityById(playerEntityRenderState.id);
            if (entityById instanceof PlayerEntity || CosmeticStateCache.at && entityById instanceof PlayerLikeEntity) {
               CosmeticTextureCache.a(playerEntityModel, entityById);
            }
         }
      }
   }

   public static void co() {
      AnimationPose animationPose2 = a;
      if (animationPose2 != null && eh == 0L) {
         eh = System.nanoTime();
         a(animationPose2, false);
      }
   }

   public static void a(AnimationPose animationPose3) {
      EmotesFeature emotesFeature2 = a_method8();
      MinecraftClient instance3 = MinecraftClient.getInstance();
      if (emotesFeature2 != null && instance3.player != null) {
         if (a(instance3.player)) {
            ap();
         } else {
            a = animationPose3;
            fe = System.nanoTime();
            eh = 0L;
            jg++;
            a(animationPose3, true);
            if ((Boolean)emotesFeature2.bt.a() && !am) {
               b_recovered1 = instance3.options.getPerspective();
               instance3.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
               am = true;
            }
         }
      }
   }

   private static void av(MinecraftClient client2) {
      AnimationPose animationPose4 = a;
      ClientPlayerEntity player4 = client2.player;
      if (animationPose4 != null) {
         if (player4 == null) {
            j();
         } else {
            float amount4 = (float)(System.nanoTime() - fe) / 1.0E9F;
            PlayerInput playerInput2 = player4.input.playerInput;
            boolean enabled = playerInput2.forward() || playerInput2.backward() || playerInput2.left() || playerInput2.right() || playerInput2.jump();
            if (animationPose4.gb > 0.0F && amount4 >= animationPose4.gb - 0.25F || !animationPose4.fz && enabled || player4.handSwinging || player4.hurtTime > 0) {
               co();
            }

            if (eh != 0L && (float)(System.nanoTime() - eh) / 1.0E9F >= 0.25F) {
               j();
            }
         }
      }
   }

   @Override
   public void a(Canvas canvas2, RenderTickCounter tickCounter) {
      MinecraftClient instance4 = MinecraftClient.getInstance();
      ClientPlayerEntity player5 = instance4.player;
      if (player5 != null && instance4.world != null) {
         float tickProgress = tickCounter.getTickProgress(false);
         if (a == AnimationPose.GG) {
            a(canvas2, player5, (float)(System.nanoTime() - fe) / 1.0E9F, av(), tickProgress, false);
         }

         for (AbstractClientPlayerEntity abstractClientPlayerEntity : instance4.world.getPlayers()) {
            if (abstractClientPlayerEntity != player5 && CosmeticTextureCache.a_method5(abstractClientPlayerEntity.getUuid()) == AnimationPose.GG) {
               float[] values = CosmeticTextureCache.a_method6(abstractClientPlayerEntity.getUuid());
               if (values != null) {
                  a(canvas2, abstractClientPlayerEntity, values[0], values[1], tickProgress, true);
               }
            }
         }

         if (CosmeticStateCache.at) {
            for (Entity entity2 : instance4.world.getEntities()) {
               if (entity2 instanceof PlayerLikeEntity && !(entity2 instanceof PlayerEntity) && CosmeticTextureCache.a_method5(entity2.getUuid()) == AnimationPose.GG) {
                  float[] values2 = CosmeticTextureCache.a_method6(entity2.getUuid());
                  if (values2 != null) {
                     a(canvas2, entity2, values2[0], values2[1], tickProgress, true);
                  }
               }
            }
         }
      }
   }

   private static void a(AnimationPose animationPose5, boolean enabled2) {
      BiConsumer biConsumer = b_recovered2;
      if (biConsumer != null) {
         biConsumer.accept(animationPose5, enabled2);
      }
   }

   private static void a(Canvas canvas3, Entity entity3, float amount5, float amount6, float amount7, boolean enabled3) {
      if (!(amount6 <= 0.01F)) {
         Vec3d vec3d = entity3.getCameraPosVec(amount7).add(0.0, 0.6200000000000001 + 0.10000000000000002 * Math.min(1.0F, amount5 / 1.5F), 0.0);
         float[] values3 = WorldProjection.a(vec3d);
         if (values3 != null) {
            float amount8 = canvas3.d(1.0F);
            float amount9 = Math.max(0.5F, Math.min(1.6F, 8.0F / Math.max(1.0F, values3[2])));
            String text2 = "GG";
            float amount10 = canvas3.b(g, text2);
            float[] values4 = enabled3 ? NametagsFeature.b(entity3.getId()) : null;
            if (values4 != null) {
               float amount11 = 8.0F * Math.min(1.0F, amount5 / 1.5F);
               values3[0] = values4[0] + values4[2] / 2.0F;
               values3[1] = values4[1] - (20.0F + amount11) * amount8 * amount9;
               if (values3[1] - 18.0F * amount8 * amount9 < 52.0F * amount8) {
                  values3[0] = values4[0] + values4[2] + (amount10 / 2.0F + 12.0F * amount8) * amount9;
                  values3[1] = values4[1] + values4[3] / 2.0F - amount11 * amount8 * amount9;
               }
            }

            Matrix3x2fStack matrices = canvas3.a_method108().getMatrices();
            matrices.pushMatrix();

            try {
               matrices.translate(values3[0], values3[1]);
               matrices.scale(amount9, amount9);
               float amount12 = 0.85F + 0.15F * (float)Math.sin(amount5 * 5.0);
               canvas3.b(
                  -amount10 / 2.0F - 10.0F * amount8,
                  -16.0F * amount8,
                  amount10 + 20.0F * amount8,
                  32.0F * amount8,
                  16.0F * amount8,
                  ThemeColors.w(Math.round(128.0F * amount6 * amount12)),
                  16.0F
               );
               canvas3.a(g, text2, -amount10 / 2.0F, canvas3.a(g, 0.0F), Canvas.a(ThemeColors.a(ThemeColors.ws, -1, 0.35F), amount6));
            } finally {
               matrices.popMatrix();
            }
         }
      }
   }

   private static void ap() {
      mk++;
      NotificationQueue.a_method204(
         IslandNotification.a(
            "mercury.emotes",
            45,
            2.0F,
            IslandNotification.Preset.COMPACT,
            "emotes",
            Translations.y("morevisuals.feature.cosmetic.emotes"),
            Translations.y("morevisuals.emotes.fighting"),
            IslandNotification.Mode.INFO
         )
      );
   }

   public static void bl() {
      if (!aw) {
         aw = true;
         MvHooks.pose = EmotesFeature::a;
      }
   }

   public static @Nullable AnimationPose a_method9() {
      return a;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      bl();
      subscriptions.a(ClientTickChannel.a, EmotesFeature::av);
   }

   private static void j() {
      if (a != null && eh == 0L) {
         a(a, false);
      }

      a = null;
      eh = 0L;
      MinecraftClient instance5 = MinecraftClient.getInstance();
      if (am) {
         if (b_recovered1 != null && instance5.options.getPerspective() == Perspective.THIRD_PERSON_FRONT) {
            instance5.options.setPerspective(b_recovered1);
         }

         am = false;
         b_recovered1 = null;
      }
   }
}
