package uwukozhurok.daamky.hud.widgets;
import java.util.Iterator;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.core.ClientRuntime;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.system.StreamerFeature;
import uwukozhurok.daamky.policy.PolicyCapability;

public final class NearbyFeature extends Feature implements HudRenderer {
   private SettingTypes.BooleanSetting n_recovered1;
   private long ai;
   private SettingTypes.EnumSetting aa;
   private List x;
   public int xx;
   private final HudText.Entry a = new HudText.Entry();
   private static final float he = 14.0F;
   public int hr;
   private final Map<Object, NearbyFeature.Entry> n_recovered2 = new LinkedHashMap();
   private static final float in = 11.0F;
   private static final float ff = 18.0F;
   private static final float cg = 26.0F;
   public static final String fr = "hud.nearby";
   private SettingTypes.BooleanSetting bv;
   private VanillaHudLayout.Entry m;
   private SettingTypes.FloatSetting at;
   private static final float fb = 176.0F;
   public static volatile @Nullable List ar;
   private static final float lp = 28.0F;
   private SettingTypes.FloatSetting y;
   private static final float jq = 2.0F;

   @Override
   public void a(Canvas canvas2, DeltaTracker tickCounter) {
      float amount = this.a.bg();
      Minecraft instance = Minecraft.getInstance();
      LocalPlayer player2 = instance.player;
      if (player2 != null && instance.level != null) {
         this.b(instance, player2);

         for (NearbyFeature.Entry entry : this.n_recovered2.values()) {
            entry.fg = false;
         }

         for (int index = 0; index < this.x.size(); index++) {
            NearbyFeature.Data data = (NearbyFeature.Data)this.x.get(index);
            NearbyFeature.Entry entry2 = (NearbyFeature.Entry)this.n_recovered2.get(data.id());
            if (entry2 == null) {
               entry2 = new NearbyFeature.Entry();
               entry2.bo.a_method1(index * 30.0F);
               this.n_recovered2.put(data.id(), entry2);
            }

            entry2.fg = true;
            entry2.a = data;
            entry2.ac.c(1.0F);
            entry2.bo.c(index * 30.0F);
         }

         Iterator iterator2 = this.n_recovered2.values().iterator();

         while (iterator2.hasNext()) {
            NearbyFeature.Entry entry3 = (NearbyFeature.Entry)iterator2.next();
            if (!entry3.fg) {
               entry3.ac.c(0.0F);
               if (entry3.ac.eg < 0.01F && entry3.ac.bo == 0.0F) {
                  iterator2.remove();
                  continue;
               }
            }

            HudText.a(entry3.ac, amount);
            HudText.a(entry3.bo, amount);
         }

         float amount2 = canvas2.d(1.0F);
         boolean enabled = this.aa.a() == NearbyFeature.Mode.CARD;
         boolean enabled2 = (Boolean)this.bv.a();
         boolean enabled3 = (Boolean)this.n_recovered1.a() && !ClientRuntime.a_method248().a().denied().contains(PolicyCapability.NEARBY_DIRECTION);
         float yaw = player2.getViewYRot(tickCounter.getGameTimeDeltaPartialTick(false));
         float amount3 = 176.0F * amount2;

         for (NearbyFeature.Entry entry4 : this.n_recovered2.values()) {
            amount3 = Math.max(amount3, a(canvas2, entry4.a, amount2, enabled2) + (enabled3 ? 16.0F * amount2 : 0.0F));
         }

         float amount4 = enabled ? 26.0F * amount2 : 0.0F;
         float amount5 = this.x.isEmpty() ? (enabled ? 22.0F * amount2 : 0.0F) : (this.x.size() * 30.0F - 2.0F) * amount2;
         float amount6 = amount4 + amount5 + (enabled ? 8.0F * amount2 : 0.0F);
         float[] values2 = this.m.c(canvas2.r(), canvas2.e(), amount2);
         float amount7 = VanillaHudLayout.o(values2[0] + this.m.aj() * amount2, amount3, canvas2.r());
         float amount8 = VanillaHudLayout.o(values2[1] + this.m.bl() * amount2, Math.max(amount6, 28.0F * amount2), canvas2.e());
         VanillaHudLayout.a(this.featureId(), amount7, amount8, amount3, Math.max(amount6, 28.0F * amount2));
         boolean enabled4 = amount7 + amount3 / 2.0F < canvas2.r() / 2.0F;
         if (enabled) {
            canvas2.b(amount7, amount8, amount3, amount6, 14.0F * amount2, GlassStyle.b, 1.0F, enabled4 ? 16 : 32);
            float amount9 = amount8 + 26.0F * amount2 / 2.0F + 1.0F * amount2;
            canvas2.a(amount7 + 11.0F * amount2 + 2.5F * amount2, amount9, 2.6F * amount2, ThemeColors.w(255), ThemeColors.w(179), 0);
            canvas2.a(HudText.ai, Translations.y("qjangle.nearby.title"), amount7 + 11.0F * amount2 + 10.0F * amount2, canvas2.a(HudText.ai, amount9), -521934609);
            String text2 = Integer.toString(this.x.size());
            canvas2.a(HudText.cd, text2, amount7 + amount3 - 11.0F * amount2 - canvas2.b(HudText.cd, text2), canvas2.a(HudText.cd, amount9), -1714037788);
            canvas2.a(
               amount7 + 11.0F * amount2, amount8 + 26.0F * amount2 - 1.0F * amount2, amount3 - 22.0F * amount2, 1.0F * amount2, 0.5F * amount2, 536870911, 352321535, 0, false
            );
            if (this.x.isEmpty()) {
               canvas2.a(HudText.w, Translations.y("qjangle.nearby.none"), amount7 + 11.0F * amount2, canvas2.a(HudText.w, amount8 + amount4 + 11.0F * amount2), -1714037788);
            }
         }

         float amount10 = Math.max(1.0F, (Float)this.y.a());

         for (NearbyFeature.Entry entry5 : this.n_recovered2.values()) {
            this.a(canvas2, entry5, amount7, amount8 + amount4, amount3, amount2, enabled, enabled2, amount10, enabled3, yaw);
         }

         this.hr = this.x.size();
         this.xx++;
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.aa = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".look", NearbyFeature.Mode.class, NearbyFeature.Mode.CARD));
      this.at = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".count", 1.0F, 8.0F, 5.0F, 1.0F).a(result -> Integer.toString(Math.round(result)))
      );
      this.y = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".radius", 8.0F, 128.0F, 48.0F, 4.0F).a(result2 -> Math.round(result2) + " " + Translations.y("qjangle.nearby.m"))
      );
      this.bv = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".faces", true));
      this.n_recovered1 = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".direction", false));
      this.m = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 176.0F, 110.0F, (amount11, amount12, amount13) -> new float[]{14.0F * amount13, amount12 * 0.36000004F});
   }

   @Override
   protected void ah() {
      this.n_recovered2.clear();
   }

   private void b(Minecraft client2, LocalPlayer player3) {
      long timestamp = System.nanoTime();
      if (this.ai == 0L || timestamp - this.ai >= 250000000L) {
         this.ai = timestamp;
         int value = Math.round((Float)this.at.a());
         ArrayList items = new ArrayList();
         List items2 = ar;
         if (items2 != null) {
            items.addAll(items2);
         } else if (client2.level != null) {
            float amount14 = (Float)this.y.a();

            for (AbstractClientPlayer abstractClientPlayerEntity : client2.level.players()) {
               if (abstractClientPlayerEntity != player3 && !abstractClientPlayerEntity.isSpectator() && !abstractClientPlayerEntity.isInvisibleTo(player3)) {
                  float amount15 = player3.distanceTo(abstractClientPlayerEntity);
                  if (!(amount15 > amount14)) {
                     items.add(
                        new NearbyFeature.Data(
                           abstractClientPlayerEntity.getUUID(),
                           StreamerFeature.a(abstractClientPlayerEntity.getUUID(), abstractClientPlayerEntity.getName().getString()),
                           amount15,
                           abstractClientPlayerEntity.getSkin(),
                           abstractClientPlayerEntity.isModelPartShown(PlayerModelPart.HAT),
                           abstractClientPlayerEntity.getTeamColor(),
                           (float)(abstractClientPlayerEntity.getX() - player3.getX()),
                           (float)(abstractClientPlayerEntity.getZ() - player3.getZ())
                        )
                     );
                  }
               }
            }
         }

         items.sort(Comparator.comparingDouble(NearbyFeature.Data::distance));
         this.x = items.size() > value ? List.copyOf(items.subList(0, value)) : List.copyOf(items);
      }
   }

   private static void a(Canvas canvas3, PlayerSkin skinTextures, boolean enabled5, float amount16, float amount17, float amount18, float amount19, int value2) {
      AbstractTexture texture2 = Minecraft.getInstance().getTextureManager().getTexture(skinTextures.body().texturePath());
      TextureSetup textureSetup = TextureSetup.singleTexture(texture2.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
      canvas3.a(textureSetup, amount16, amount17, amount18, amount18, amount19, value2, 0.125F, 0.125F, 0.25F, 0.25F);
      if (enabled5) {
         canvas3.a(textureSetup, amount16, amount17, amount18, amount18, amount19, value2, 0.625F, 0.125F, 0.75F, 0.25F);
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.a.br();
      this.n_recovered2.clear();
      this.x = List.of();
      this.ai = 0L;
   }

   public NearbyFeature() {
      super(
         FeatureDescriptor.b("hud.nearby")
            .a(FeatureCategory.RENDER)
            .a("user")
            .a(0, 0)
            .a(new PolicyCapability[]{PolicyCapability.NEARBY})
            .c("nearby", "nearby players", "players near", "ближайшие игроки", "игроки рядом", "рядом", "кто рядом")
            .a()
      );
      this.x = List.of();
   }

   private static float a(Canvas canvas4, NearbyFeature.Data data2, float amount20, boolean enabled6) {
      float amount21 = enabled6 ? 26.0F * amount20 : 0.0F;
      float amount22 = data2.team() != 16777215 ? 7.0F * amount20 : 0.0F;
      return 11.0F * amount20
         + amount21
         + amount22
         + canvas4.b(HudText.ai, data2.name())
         + 18.0F * amount20
         + canvas4.b(HudText.d, "999")
         + canvas4.b(HudText.w, " " + Translations.y("qjangle.nearby.m"))
         + 11.0F * amount20;
   }

   private void a(
      Canvas canvas5, NearbyFeature.Entry entry6, float amount23, float amount24, float amount25, float amount26, boolean enabled7, boolean enabled8, float amount27, boolean enabled9, float amount28
   ) {
      NearbyFeature.Data data3 = entry6.a;
      float amount29 = Math.max(0.0F, Math.min(1.0F, entry6.ac.eg));
      if (!(amount29 < 0.01F)) {
         float amount30 = amount24 + entry6.bo.eg * amount26;
         float amount31 = 28.0F * amount26;
         float amount32 = amount30 + amount31 / 2.0F - 1.5F * amount26;
         float amount33 = (1.0F - amount29) * 14.0F * amount26 * (amount23 + amount25 / 2.0F < canvas5.r() / 2.0F ? -1.0F : 1.0F);
         float amount34 = amount23 + amount33;
         if (!enabled7) {
            canvas5.a(amount34, amount30, amount25, amount31, amount31 / 2.0F, Canvas.a(1494225944, amount29), Canvas.a(1074795544, amount29), 0, false);
         }

         float amount35 = amount34 + 11.0F * amount26;
         if (enabled8 && data3.skin() != null) {
            float amount36 = 18.0F * amount26;
            a(canvas5, data3.skin(), data3.hat(), amount35, amount32 - amount36 / 2.0F, amount36, 4.0F * amount26, Canvas.a(-1, amount29));
            amount35 += amount36 + 8.0F * amount26;
         }

         if (data3.team() != 16777215) {
            canvas5.a(amount35 + 2.0F * amount26, amount32, 2.2F * amount26, Canvas.a(0xFF000000 | data3.team(), amount29), Canvas.a(0xFF000000 | data3.team(), amount29), 0);
            amount35 += 7.0F * amount26;
         }

         canvas5.a(HudText.ai, data3.name(), amount35, canvas5.a(HudText.ai, amount32), Canvas.a(-657414, amount29));
         String text3 = " " + Translations.y("qjangle.nearby.m");
         String text4 = l(data3.distance());
         float amount37 = canvas5.b(HudText.w, text3);
         float amount38 = canvas5.b(HudText.d, text4);
         float amount39 = amount34 + amount25 - 11.0F * amount26;
         int value3 = data3.distance() <= 8.0F ? ThemeColors.nh : (data3.distance() <= 24.0F ? -521934609 : -1714037788);
         canvas5.a(HudText.w, text3, amount39 - amount37, canvas5.a(HudText.d, amount32), Canvas.a(-1714037788, amount29));
         canvas5.a(HudText.d, text4, amount39 - amount37 - amount38, canvas5.a(HudText.d, amount32), Canvas.a(value3, amount29));
         if (enabled9) {
            float amount40 = (float)Math.toDegrees(Math.atan2(-data3.dx(), data3.dz())) - amount28;
            float amount41 = 11.0F * amount26;
            float amount42 = amount39 - amount37 - amount38 - 5.0F * amount26 - amount41 / 2.0F;
            Matrix3x2fStack matrices = canvas5.a_method108().pose();
            matrices.pushMatrix();

            try {
               matrices.translate(amount42, amount32);
               matrices.rotate((float)Math.toRadians(amount40 - 90.0F));
               canvas5.a(Icon.ARROW_RIGHT, -amount41 / 2.0F, -amount41 / 2.0F, amount41, Canvas.a(value3, amount29));
            } finally {
               matrices.popMatrix();
            }
         }

         float amount43 = amount35;
         float amount44 = amount39 - amount43;
         float amount45 = amount30 + amount31 - 6.5F * amount26;
         float amount46 = Math.max(0.040000003F, Math.min(1.0F, 1.0F - data3.distance() / amount27));
         canvas5.a(amount43, amount45, amount44, 1.6F * amount26, 0.8F * amount26, Canvas.a(452984831, amount29), Canvas.a(318767103, amount29), 0, false);
         canvas5.a(amount43, amount45, amount44 * amount46, 1.6F * amount26, 0.8F * amount26, Canvas.a(ThemeColors.w(230), amount29), Canvas.a(ThemeColors.w(102), amount29), 0, false);
      }
   }

   private static String l(float amount47) {
      return Integer.toString(Math.round(amount47));
   }

   public record Data(UUID id, String name, float distance, @Nullable PlayerSkin skin, boolean hat, int team, float dx, float dz) {
   }

   private static final class Entry {
      boolean fg;
      final SpringAnimation ac = SpringAnimation.b(0.0F, SpringPreset.SOFT);
      final SpringAnimation bo = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      NearbyFeature.Data a;
   }

   public enum Mode {
      CARD,
      MINIMAL;
   }
}
