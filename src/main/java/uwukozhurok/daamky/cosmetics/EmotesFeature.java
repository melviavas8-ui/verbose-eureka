package uwukozhurok.daamky.cosmetics;

import java.util.function.BiConsumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.world.NametagsFeature;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.geometry.WorldProjection;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.island.IslandNotification;
import uwukozhurok.daamky.island.NotificationQueue;

public final class EmotesFeature extends Feature implements HudRenderer {
   public static final String cv = "cosmetic.emotes";
   private static @Nullable AnimationPose a;
   public static int mk;
   public static int jg;
   private static long eh;
   private static final FontStyle g = new FontStyle(FontFace.UNBOUNDED_800, 26.0F, -0.010000001F, false);
   private static @Nullable CameraType b_recovered1;
   private static boolean aw;
   private SettingTypes.BooleanSetting bt;
   public static volatile @Nullable BiConsumer<AnimationPose, Boolean> b_recovered2;
   private static final float dj = 0.25F;
   private static boolean am;
   private static long fe;

   private static boolean a(LocalPlayer player2) {
      int value = Math.max(player2.getLastHurtByMobTimestamp(), player2.getLastHurtMobTimestamp());
      return player2.hurtTime > 0 || value > 0 && player2.tickCount - value < 100;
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
      Minecraft instance = Minecraft.getInstance();
      if (a_method8() != null && instance.player != null && instance.screen == null) {
         if (a(instance.player)) {
            ap();
         } else {
            instance.setScreen(new EmoteScreen());
         }
      }
   }

   private static void a(PlayerModel playerEntityModel, AvatarRenderState playerEntityRenderState) {
      Minecraft instance2 = Minecraft.getInstance();
      LocalPlayer player3 = instance2.player;
      if (player3 != null) {
         if (playerEntityRenderState.id == player3.getId()) {
            AnimationPose animationPose = a;
            if (animationPose != null && a_method8() != null) {
               animationPose.a(playerEntityModel, (float)(System.nanoTime() - fe) / 1.0E9F, av());
               AnimationPose.a(playerEntityModel);
            }
         } else if (instance2.level != null) {
            Entity entityById = instance2.level.getEntity(playerEntityRenderState.id);
            if (entityById instanceof Player || CosmeticStateCache.at && entityById instanceof Avatar) {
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
      Minecraft instance3 = Minecraft.getInstance();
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
               b_recovered1 = instance3.options.getCameraType();
               instance3.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
               am = true;
            }
         }
      }
   }

   private static void av(Minecraft client2) {
      AnimationPose animationPose4 = a;
      LocalPlayer player4 = client2.player;
      if (animationPose4 != null) {
         if (player4 == null) {
            j();
         } else {
            float amount4 = (float)(System.nanoTime() - fe) / 1.0E9F;
            Input playerInput2 = player4.input.keyPresses;
            boolean enabled = playerInput2.forward() || playerInput2.backward() || playerInput2.left() || playerInput2.right() || playerInput2.jump();
            if (animationPose4.gb > 0.0F && amount4 >= animationPose4.gb - 0.25F || !animationPose4.fz && enabled || player4.swinging || player4.hurtTime > 0) {
               co();
            }

            if (eh != 0L && (float)(System.nanoTime() - eh) / 1.0E9F >= 0.25F) {
               j();
            }
         }
      }
   }

   @Override
   public void a(Canvas canvas2, DeltaTracker tickCounter) {
      Minecraft instance4 = Minecraft.getInstance();
      LocalPlayer player5 = instance4.player;
      if (player5 != null && instance4.level != null) {
         float tickProgress = tickCounter.getGameTimeDeltaPartialTick(false);
         if (a == AnimationPose.GG) {
            a(canvas2, player5, (float)(System.nanoTime() - fe) / 1.0E9F, av(), tickProgress, false);
         }

         for (AbstractClientPlayer abstractClientPlayerEntity : instance4.level.players()) {
            if (abstractClientPlayerEntity != player5 && CosmeticTextureCache.a_method5(abstractClientPlayerEntity.getUUID()) == AnimationPose.GG) {
               float[] values = CosmeticTextureCache.a_method6(abstractClientPlayerEntity.getUUID());
               if (values != null) {
                  a(canvas2, abstractClientPlayerEntity, values[0], values[1], tickProgress, true);
               }
            }
         }

         if (CosmeticStateCache.at) {
            for (Entity entity2 : instance4.level.entitiesForRendering()) {
               if (entity2 instanceof Avatar && !(entity2 instanceof Player) && CosmeticTextureCache.a_method5(entity2.getUUID()) == AnimationPose.GG) {
                  float[] values2 = CosmeticTextureCache.a_method6(entity2.getUUID());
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
         Vec3 vec3d = entity3.getEyePosition(amount7).add(0.0, 0.6200000000000001 + 0.10000000000000002 * Math.min(1.0F, amount5 / 1.5F), 0.0);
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

            Matrix3x2fStack matrices = canvas3.a_method108().pose();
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
            Translations.y("qjangle.feature.cosmetic.emotes"),
            Translations.y("qjangle.emotes.fighting"),
            IslandNotification.Mode.INFO
         )
      );
   }

   public static void bl() {
      if (!aw) {
         aw = true;
         QjangleHooks.pose = EmotesFeature::a;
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
      Minecraft instance5 = Minecraft.getInstance();
      if (am) {
         if (b_recovered1 != null && instance5.options.getCameraType() == CameraType.THIRD_PERSON_FRONT) {
            instance5.options.setCameraType(b_recovered1);
         }

         am = false;
         b_recovered1 = null;
      }
   }
}
