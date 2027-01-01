package uwukozhurok.daamky.hud.widgets;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.combat.CombatEvents;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.policy.PolicyCapability;

public final class TargetFeature extends Feature implements HudRenderer {
   public static final String dw = "hud.target";
   private static final float hx = 11.0F;
   private static final EquipmentSlot[] a_recovered1 = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
   };
   private static final float qo = 18.0F;
   private static final float im = 44.0F;
   private @Nullable LivingEntity a_recovered2;
   private static final float rk = 6.0F;
   private SettingTypes.BooleanSetting ba;
   private static final float fw = 66.0F;
   private VanillaHudLayout.Entry h;
   private final SpringAnimation ak;
   private static final float tz = 24.0F;
   private float ky;
   private static final float lg = 11.0F;
   private final HudText.Entry b = new HudText.Entry();
   private static final float pz = 236.0F;
   private final SpringAnimation k;
   private static final float lk = 30.0F;
   private final SpringAnimation x;
   private SettingTypes.EnumSetting av;
   private final SpringAnimation w;
   private final SpringAnimation s;
   private float oa;

   private static float b(LivingEntity livingEntity) {
      return p(livingEntity.getAbsorptionAmount() / Math.max(1.0F, livingEntity.getMaxHealth()));
   }

   public @Nullable LivingEntity b() {
      return this.ak.bo > 0.5F ? this.a_recovered2 : null;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      CombatEvents.hj();
      this.b.br();
      this.ak.a_method1(0.0F);
      this.a_recovered2 = null;
      this.ky = -1.0F;
   }

   private static float p(float amount) {
      return Math.max(0.0F, Math.min(1.0F, amount));
   }

   static boolean dp() {
      return !ClientRuntime.a_method248().a().denied().contains(PolicyCapability.COMBAT_INFO);
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.av = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".who", TargetFeature.Mode.class, TargetFeature.Mode.ALL));
      this.ba = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".numbers", true));
      this.h = VanillaHudLayout.a(
         configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 236.0F, 66.0F, (amount2, amount3, amount4) -> new float[]{amount2 / 2.0F + 30.0F * amount4, amount3 / 2.0F + 24.0F * amount4}
      );
   }

   static String c(Canvas canvas2, FontStyle fontStyle, String text2, float amount5) {
      if (canvas2.b(fontStyle, text2) <= amount5) {
         return text2;
      }

      int value = text2.length();

      while (value > 1 && canvas2.b(fontStyle, text2.substring(0, value) + "…") > amount5) {
         value--;
      }

      return text2.substring(0, value) + "…";
   }

   private @Nullable LivingEntity a(Minecraft client2) {
      return CombatEvents.targetForHud(client2, this.av.a() == TargetFeature.Mode.PLAYERS);
   }

   @Override
   protected void ah() {
      this.a_recovered2 = null;
   }

   public TargetFeature() {
      super(FeatureDescriptor.b("hud.target").a(FeatureCategory.RENDER).a("target").a(0, 0).c("targethud", "target hud", "таргет", "таргетхуд", "карта цели").a(true).a());
      this.ak = this.b.a(0.0F, SpringPreset.SOFT);
      this.w = this.b.a(0.0F, SpringPreset.SNAPPY);
      this.k = this.b.a(0.0F, SpringPreset.SOFT);
      this.x = this.b.a(0.0F, SpringPreset.SNAPPY);
      this.s = this.b.a(0.0F, SpringPreset.BOUNCY);
      this.ky = -1.0F;
   }

   private static void a(Canvas canvas3, Minecraft client3, LivingEntity livingEntity2, float amount6, float amount7, float amount8, float amount9, float amount10) {
      float amount11 = 4.0F * amount9;
      float amount12 = amount8 - 2.0F * amount11;
      if (livingEntity2 instanceof AbstractClientPlayer abstractClientPlayerEntity) {
         Identifier identifier = abstractClientPlayerEntity.getSkin().body().texturePath();
         TextureSetup textureSetup = TextureSetup.singleTexture(
            client3.getTextureManager().getTexture(identifier).getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)
         );
         int value2 = Canvas.a(-1, amount10);
         canvas3.a(textureSetup, amount6 + amount11, amount7 + amount11, amount12, amount12, 8.0F * amount9, value2, 0.125F, 0.125F, 0.25F, 0.25F);
         canvas3.a(textureSetup, amount6 + amount11, amount7 + amount11, amount12, amount12, 8.0F * amount9, value2, 0.625F, 0.125F, 0.75F, 0.25F);
      } else if (client3.screen == null && !(amount10 < 0.6F)) {
         int value3 = Math.round(amount6 + amount11 * 0.5F);
         int value4 = Math.round(amount7 + amount11 * 0.5F);
         int value5 = Math.round(amount6 + amount8 - amount11 * 0.5F);
         int value6 = Math.round(amount7 + amount8 - amount11 * 0.5F);
         float amount13 = Math.max(0.6F, Math.min(1.1F, livingEntity2.getBbHeight() * 0.55F));
         int value7 = Math.max(1, Math.round((value6 - value4) / amount13));
         float amount14 = livingEntity2.getEyeHeight() - 0.12F - livingEntity2.getBbHeight() / 2.0F;
         InventoryScreen.renderEntityInInventoryFollowsMouse(canvas3.a_method108(), value3, value4, value5, value6, value7, amount14, (value3 + value5) / 2.0F - 120.0F, (value4 + value6) / 2.0F, livingEntity2);
      }
   }

   private static int a_method229(LivingEntity livingEntity3) {
      int value8 = livingEntity3.getTeamColor() & 16777215;
      return value8 == 16777215 ? -657414 : 0xFF000000 | value8;
   }

   @Override
   public void a(Canvas canvas4, DeltaTracker tickCounter) {
      Minecraft instance = Minecraft.getInstance();
      this.b.bg();
      LivingEntity livingEntity4 = this.a(instance);
      if (livingEntity4 != null) {
         if (livingEntity4 != this.a_recovered2) {
            this.a_recovered2 = livingEntity4;
            float amount15 = a_method230(livingEntity4);
            this.w.a_method1(amount15);
            this.k.a_method1(amount15);
            this.x.a_method1(b(livingEntity4));
            this.ky = livingEntity4.getHealth();
         }

         this.ak.c(1.0F);
      } else {
         this.ak.c(0.0F);
      }

      LivingEntity a_recovered22 = this.a_recovered2;
      if (a_recovered22 != null && instance.player != null) {
         float amount16 = Math.max(0.0F, Math.min(1.0F, this.ak.eg));
         if (amount16 < 0.01F) {
            if (livingEntity4 == null) {
               this.a_recovered2 = null;
            }
         } else {
            float amount17 = a_recovered22.isAlive() ? a_recovered22.getHealth() : 0.0F;
            float amount18 = Math.max(1.0F, a_recovered22.getMaxHealth());
            float amount19 = Math.max(0.0F, Math.min(1.0F, amount17 / amount18));
            if (this.ky >= 0.0F && amount17 < this.ky - 0.01F) {
               this.oa = this.b.ec + 0.25F;
               this.s.b(-240.0F);
            }

            if (amount19 > this.k.eg) {
               this.k.a_method1(amount19);
            }

            this.ky = amount17;
            this.w.c(amount19);
            if (this.b.ec >= this.oa) {
               this.k.c(amount19);
            }

            this.x.c(b(a_recovered22));
            float amount20 = canvas4.d(1.0F);
            float amount21 = (1.0F - amount16) * 12.0F;
            float amount22 = 236.0F * amount20;
            float amount23 = 66.0F * amount20;
            float amount24 = canvas4.b(VanillaHudLayout.o(canvas4.r() / 2.0F + (30.0F + amount21 + this.s.eg + this.h.aj()) * amount20, amount22, canvas4.r()));
            float amount25 = canvas4.b(VanillaHudLayout.o(canvas4.e() / 2.0F + (24.0F + this.h.bl()) * amount20, amount23, canvas4.e()));
            VanillaHudLayout.a(this.featureId(), amount24, amount25, amount22, amount23);
            canvas4.b(amount24, amount25, amount22, amount23, 18.0F * amount20, GlassStyle.b, amount16, 16);
            canvas4.a(
               amount24 + 1.5F * amount20,
               amount25 + 9.0F * amount20,
               2.4F * amount20,
               amount23 - 18.0F * amount20,
               1.2F * amount20,
               Canvas.a(ThemeColors.ws, amount16),
               Canvas.a(ThemeColors.w(0), amount16),
               0,
               false
            );
            float amount26 = 44.0F * amount20;
            float amount27 = amount24 + 11.0F * amount20;
            float amount28 = amount25 + (amount23 - amount26) / 2.0F;
            canvas4.a(amount27, amount28, amount26, amount26, 12.0F * amount20, Canvas.a(822083583, amount16), Canvas.a(285212671, amount16), Math.round(34.0F * amount16), false);
            a(canvas4, instance, a_recovered22, amount27, amount28, amount26, amount20, amount16);
            boolean enabled = (Boolean)this.ba.a() && dp();
            float amount29 = amount27 + amount26 + 11.0F * amount20;
            float amount30 = amount24 + amount22 - 11.0F * amount20;
            float amount31 = amount25 + 22.0F * amount20;
            String text3 = enabled ? HudText.e(amount17) : null;
            String text4 = enabled ? "/" + HudText.e(amount18) : null;
            float amount32 = enabled ? canvas4.b(HudText.d, text3) + 2.0F * amount20 + canvas4.b(HudText.w, text4) : 0.0F;
            String text5 = c(canvas4, HudText.dq, a_recovered22.getDisplayName().getString(), amount30 - amount29 - amount32 - 8.0F * amount20);
            canvas4.a(HudText.dq, text5, amount29, amount31, Canvas.a(a_method229(a_recovered22), amount16));
            if (enabled) {
               float amount33 = canvas4.a(HudText.d, text3, amount30 - amount32, amount31, Canvas.a(-657414, amount16));
               canvas4.a(HudText.w, text4, amount33 + 2.0F * amount20, amount31, Canvas.a(-1714037788, amount16));
            }

            float amount34 = amount29;
            float amount35 = amount30 - amount29;
            float amount36 = amount25 + 30.0F * amount20;
            float amount37 = 6.0F * amount20;
            canvas4.a(amount34, amount36, amount35, amount37, amount37 / 2.0F, Canvas.a(738197503, amount16), Canvas.a(738197503, amount16), 0, false);
            float amount38 = p(this.k.eg);
            float amount39 = p(this.w.eg);
            float amount40 = p(this.x.eg);
            if (amount38 > amount39 + 0.002F) {
               canvas4.a(amount34, amount36, amount35 * amount38, amount37, amount37 / 2.0F, Canvas.a(-922746881, amount16), Canvas.a(-1711276033, amount16), 0, false);
            }

            if (amount39 > 0.002F) {
               int value9 = HudText.g(amount39);
               canvas4.a(
                  amount34,
                  amount36,
                  amount35 * amount39,
                  amount37,
                  amount37 / 2.0F,
                  Canvas.a(ThemeColors.a(value9, -1, 0.25F), amount16),
                  Canvas.a(ThemeColors.a(value9, -16777216, 0.18F), amount16),
                  0,
                  false
               );
               canvas4.a(
                  amount34 + amount37 * 0.3F,
                  amount36 + amount37 * 0.14F,
                  Math.max(0.0F, amount35 * amount39 - amount37 * 0.6F),
                  amount37 * 0.3F,
                  amount37 * 0.15F,
                  Canvas.a(1728053247, amount16),
                  Canvas.a(285212671, amount16),
                  0,
                  false
               );
            }

            if (amount40 > 0.002F) {
               canvas4.a(amount34, amount36 - 4.5F * amount20, amount35 * amount40, 2.5F * amount20, 1.25F * amount20, Canvas.a(-10133, amount16), Canvas.a(-10133, amount16), 0, false);
            }

            float amount41 = canvas4.a(15.0F * amount20, 16);
            float amount42 = amount25 + amount23 - 9.0F * amount20 - amount41;
            float amount43 = amount29;
            if (amount16 > 0.6F) {
               for (EquipmentSlot equipmentSlot : a_recovered1) {
                  ItemStack equippedStack = a_recovered22.getItemBySlot(equipmentSlot);
                  if (!equippedStack.isEmpty()) {
                     canvas4.a(equippedStack, amount43, amount42, amount41);
                     amount43 += amount41 + 3.0F * amount20;
                  }
               }
            }

            if (enabled) {
               String text6 = HudText.e(instance.player.distanceTo(a_recovered22));
               String text7 = Translations.y("qjangle.unit.m");
               float amount44 = canvas4.b(HudText.cd, text6) + 2.0F * amount20 + canvas4.b(HudText.w, text7);
               float amount45 = canvas4.a(HudText.cd, amount42 + amount41 / 2.0F);
               float amount46 = canvas4.a(HudText.cd, text6, amount30 - amount44, amount45, Canvas.a(-521934609, amount16));
               canvas4.a(HudText.w, text7, amount46 + 2.0F * amount20, amount45, Canvas.a(-1714037788, amount16));
            }
         }
      }
   }

   private static float a_method230(LivingEntity livingEntity5) {
      return p(livingEntity5.getHealth() / Math.max(1.0F, livingEntity5.getMaxHealth()));
   }

   public enum Mode {
      ALL,
      PLAYERS;
   }
}
