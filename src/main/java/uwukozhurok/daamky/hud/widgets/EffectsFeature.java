package uwukozhurok.daamky.hud.widgets;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;

public final class EffectsFeature extends Feature implements HudRenderer {
   private static final float pf = 30.0F;
   private VanillaHudLayout.Entry d;
   private final HudText.Entry e = new HudText.Entry();
   private static final float au = 15.0F;
   private SettingTypes.BooleanSetting cn;
   public static final String gj = "hud.effects";
   private static final float nv = 12.5F;
   private static final float rf = 4.0F;
   private static final float ai = 2.2F;
   private static final float li = 16.0F;
   private static final float o = 9.0F;
   private final float[] m;
   private final Map<Object, EffectsFeature.Entry> ba = new HashMap();
   private static final float hs = 6.0F;
   private static final float rc = 14.0F;
   private static final float hl = 10.0F;
   private static final float rr = 12.0F;

   public EffectsFeature() {
      super(FeatureDescriptor.b("hud.effects").a(FeatureCategory.RENDER).a("drop").a(0, 0).c("potions", "potion hud", "effects", "эффекты", "зелья").a(true).a());
      this.m = new float[4];
   }

   @Override
   protected void ah() {
      QjangleHooks.hideVanillaEffects = false;
      this.ba.clear();
   }

   private static String b(MobEffectInstance statusEffectInstance) {
      String string = statusEffectInstance.getEffect().value().getDisplayName().getString();
      return statusEffectInstance.getAmplifier() > 0 ? string + " " + HudText.a(statusEffectInstance.getAmplifier() + 1) : string;
   }

   private static float a(Canvas canvas2, MobEffectInstance statusEffectInstance2, float amount) {
      return 38.0F + canvas2.b(HudText.ai, b(statusEffectInstance2)) / amount + 14.0F + canvas2.b(HudText.d, a_method228(statusEffectInstance2)) / amount + 12.0F;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.cn = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hide_vanilla", true));
      this.d = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 150.0F, 66.0F, (amount2, amount3, amount4) -> new float[]{amount2 - 150.0F * amount4, amount3 * 0.3F});
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.e.br();
      this.ba.clear();
   }

   @Override
   public void a(Canvas canvas3, DeltaTracker tickCounter) {
      float amount5 = this.e.bg();
      QjangleHooks.hideVanillaEffects = (Boolean)this.cn.a();
      LocalPlayer player2 = Minecraft.getInstance().player;
      if (player2 != null) {
         ArrayList<net.minecraft.world.effect.MobEffectInstance> items = new ArrayList();

         for (MobEffectInstance statusEffectInstance3 : player2.getActiveEffects()) {
            if (statusEffectInstance3.showIcon()) {
               items.add(statusEffectInstance3);
            }
         }

         items.sort(Comparator.comparingInt(statusEffectInstance4 -> statusEffectInstance4.isInfiniteDuration() ? Integer.MAX_VALUE : statusEffectInstance4.getDuration()));

         for (EffectsFeature.Entry entry : this.ba.values()) {
            entry.g = false;
         }

         float amount6 = canvas3.d(1.0F);
         this.m[0] = this.m[1] = Float.MAX_VALUE;
         this.m[2] = this.m[3] = -Float.MAX_VALUE;

         for (int index = 0; index < items.size(); index++) {
            MobEffectInstance statusEffectInstance5 = (MobEffectInstance)items.get(index);
            EffectsFeature.Entry entry2 = (EffectsFeature.Entry)this.ba.get(statusEffectInstance5.getEffect());
            boolean enabled = entry2 == null;
            if (enabled) {
               entry2 = new EffectsFeature.Entry();
               this.ba.put(statusEffectInstance5.getEffect(), entry2);
               entry2.ah.a_method1(index * 36.0F);
            }

            entry2.g = true;
            entry2.a = statusEffectInstance5;
            if (statusEffectInstance5.getDuration() > entry2.mg) {
               entry2.mg = statusEffectInstance5.getDuration();
            }

            entry2.ap.c(1.0F);
            entry2.ah.c(index * 36.0F);
            float amount7 = a(canvas3, statusEffectInstance5, amount6);
            if (enabled) {
               entry2.al.a_method1(amount7);
            }

            entry2.al.c(amount7);
         }

         Iterator iterator2 = this.ba.values().iterator();

         while (iterator2.hasNext()) {
            EffectsFeature.Entry entry3 = (EffectsFeature.Entry)iterator2.next();
            if (!entry3.g) {
               entry3.ap.c(0.0F);
               if (entry3.ap.eg < 0.01F && entry3.ap.bo == 0.0F) {
                  iterator2.remove();
                  continue;
               }
            }

            for (SpringAnimation springAnimation : new SpringAnimation[]{entry3.ap, entry3.ah, entry3.al}) {
               HudText.a(springAnimation, amount5);
            }

            this.a(canvas3, entry3, amount6);
         }

         if (this.m[2] > this.m[0]) {
            VanillaHudLayout.a(this.featureId(), this.m[0], this.m[1], this.m[2] - this.m[0], this.m[3] - this.m[1]);
         }
      }
   }

   private void a(Canvas canvas4, EffectsFeature.Entry entry4, float amount8) {
      MobEffectInstance statusEffectInstance6 = entry4.a;
      float amount9 = Math.max(0.0F, Math.min(1.0F, entry4.ap.eg));
      if (!(amount9 < 0.01F)) {
         float amount10 = entry4.al.eg * amount8;
         float amount11 = 30.0F * amount8;
         float amount12 = canvas4.b(canvas4.r() - amount10 + (1.0F - amount9) * 18.0F * amount8 + this.d.aj() * amount8);
         float amount13 = canvas4.b(canvas4.e() * 0.3F + (entry4.ah.eg + this.d.bl()) * amount8);
         this.m[0] = Math.min(this.m[0], amount12);
         this.m[1] = Math.min(this.m[1], amount13);
         this.m[2] = Math.max(this.m[2], amount12 + amount10);
         this.m[3] = Math.max(this.m[3], amount13 + amount11);
         canvas4.b(amount12, amount13, amount10, amount11, 15.0F * amount8, GlassStyle.b, amount9, 96);
         MobEffectCategory category = statusEffectInstance6.getEffect().value().getCategory();
         int value2 = category == MobEffectCategory.BENEFICIAL ? ThemeColors.nh : (category == MobEffectCategory.HARMFUL ? HudText.ba() : -3550757);
         canvas4.a(
            amount12 + amount10 - 2.2F * amount8,
            amount13 + 5.0F * amount8,
            2.2F * amount8,
            amount11 - 10.0F * amount8,
            1.1F * amount8,
            Canvas.a(value2, amount9 * 0.95F),
            Canvas.a(value2, amount9 * 0.35F),
            0,
            false
         );
         boolean enabled2 = statusEffectInstance6.isInfiniteDuration();
         float amount14 = enabled2 ? 1.0F : (entry4.mg <= 0 ? 1.0F : Math.max(0.02F, (float)statusEffectInstance6.getDuration() / entry4.mg));
         float amount15 = !enabled2 && statusEffectInstance6.getDuration() < 200 ? 0.5F + 0.5F * (float)Math.sin(this.e.ec * 3.1415926535897936 * 4.0) : 1.0F;
         float amount16 = amount12 + 16.5F * amount8;
         float amount17 = amount13 + amount11 / 2.0F;
         canvas4.a(amount16, amount17, 12.5F * amount8, 2.2F * amount8, 1.0F, Canvas.a(738197503, amount9));
         canvas4.a(amount16, amount17, 12.5F * amount8, 2.2F * amount8, amount14, Canvas.a(value2, amount9 * amount15));
         float amount18 = canvas4.a(16.0F * amount8, 18);
         canvas4.a(Gui.getMobEffectSprite(statusEffectInstance6.getEffect()), amount16 - amount18 / 2.0F, amount17 - amount18 / 2.0F, amount18, Canvas.a(-1, amount9));
         float amount19 = canvas4.a(HudText.ai, amount17);
         canvas4.a(HudText.ai, b(statusEffectInstance6), amount12 + 38.0F * amount8, amount19, Canvas.a(-657414, amount9));
         String text = a_method228(statusEffectInstance6);
         float amount20 = canvas4.b(HudText.d, text);
         canvas4.a(HudText.d, text, amount12 + amount10 - 12.0F * amount8 - amount20, canvas4.a(HudText.d, amount17), Canvas.a(-521934609, amount9 * (0.4F + 0.6F * amount15)));
      }
   }

   private static String a_method228(MobEffectInstance statusEffectInstance7) {
      return statusEffectInstance7.isInfiniteDuration() ? "∞" : HudText.b(statusEffectInstance7.getDuration());
   }

   private static final class Entry {
      MobEffectInstance a;
      final SpringAnimation ap = SpringAnimation.b(0.0F, SpringPreset.SOFT);
      final SpringAnimation al;
      final SpringAnimation ah = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      int mg;
      boolean g;

      private Entry() {
         this.al = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      }
   }
}
