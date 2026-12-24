package uwukozhurok.daamky.combat;

import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import uwukozhurok.daamky.animation.ExponentialAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;

public final class CrosshairFeature extends Feature implements HudRenderer {
   private final ExponentialAnimation e = new ExponentialAnimation(120, 0.1F);
   private final SpringAnimation at;
   private SettingTypes.EnumSetting ap;
   private SettingTypes.FloatSetting ab;
   private SettingTypes.EnumSetting f;
   public static final String bs = "combat.crosshair";
   private SettingTypes.FloatSetting h;
   private long cf;
   private SettingTypes.FloatSetting c;
   private SettingTypes.BooleanSetting ck;
   private final SpringAnimation n = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);

   @Override
   public void a(Canvas canvas2, DeltaTracker tickCounter) {
      Minecraft instance = Minecraft.getInstance();
      LocalPlayer player2 = instance.player;
      if (player2 != null
         && instance.options.getCameraType().isFirstPerson()
         && (instance.gameMode == null || instance.gameMode.getPlayerMode() != GameType.SPECTATOR)) {
         if (!QjangleHooks.debugCrosshair) {
            long timestamp = System.nanoTime();
            float amount = this.cf == 0L ? 0.0F : (float)(timestamp - this.cf) / 1.0E9F;
            this.cf = timestamp;
            float attackCooldownProgress = player2.getAttackStrengthScale(0.0F);
            boolean enabled = instance.crosshairPickEntity instanceof LivingEntity livingEntity && livingEntity.isAlive();
            this.n.c(this.ck.a() ? 1.0F - attackCooldownProgress : 0.0F);
            this.at.c(enabled && attackCooldownProgress >= 1.0F ? 1.0F : 0.0F);

            for (int index = this.e.j(amount); index > 0; index--) {
               this.n.s(this.e.bo());
               this.at.s(this.e.bo());
            }

            float amount2 = canvas2.d(1.0F);
            float amount3 = canvas2.b(canvas2.r() / 2.0F);
            float amount4 = canvas2.b(canvas2.e() / 2.0F);
            float amount5 = (Float)this.h.a() * amount2;
            float amount6 = ((Float)this.ab.a() + Math.max(0.0F, this.n.eg) * 6.0F) * amount2;
            float amount7 = (Float)this.c.a() * amount2;
            CrosshairFeature.Mode mode = (CrosshairFeature.Mode)this.f.a();
            int value = ThemeColors.a(mode.uo, mode.vb, Math.max(0.0F, Math.min(1.0F, this.at.eg)));
            int value2 = -1946157056;
            CrosshairFeature.Mode2 mode2 = (CrosshairFeature.Mode2)this.ap.a();
            if (mode2 == CrosshairFeature.Mode2.CROSS || mode2 == CrosshairFeature.Mode2.CROSS_DOT) {
               a(canvas2, amount3 - amount6 - amount5, amount4 - amount7 / 2.0F, amount5, amount7, value, value2, amount2);
               a(canvas2, amount3 + amount6, amount4 - amount7 / 2.0F, amount5, amount7, value, value2, amount2);
               a(canvas2, amount3 - amount7 / 2.0F, amount4 - amount6 - amount5, amount7, amount5, value, value2, amount2);
               a(canvas2, amount3 - amount7 / 2.0F, amount4 + amount6, amount7, amount5, value, value2, amount2);
            }

            if (mode2 == CrosshairFeature.Mode2.DOT || mode2 == CrosshairFeature.Mode2.CROSS_DOT) {
               float amount8 = Math.max(amount7 * 0.75F, 1.2F * amount2);
               canvas2.a(amount3, amount4, amount8 + 1.0F * amount2, value2, value2, 0);
               canvas2.a(amount3, amount4, amount8, value, value, 0);
            }

            if (mode2 == CrosshairFeature.Mode2.RING) {
               float amount9 = amount6 + amount5 * 0.6F + amount7;
               canvas2.a(amount3, amount4, amount9 + 0.8F * amount2, amount7 + 1.6F * amount2, 1.0F, 1493172224);
               canvas2.a(amount3, amount4, amount9, amount7, 1.0F, Canvas.a(value, 0.35F));
               canvas2.a(amount3, amount4, amount9, amount7, Math.max(0.02F, attackCooldownProgress), value);
               canvas2.a(amount3, amount4, Math.max(1.0F * amount2, amount7 * 0.6F), value, value, 0);
            }
         }
      }
   }

   public CrosshairFeature() {
      super(FeatureDescriptor.b("combat.crosshair").a(FeatureCategory.RENDER).a("crosshair").a(0, 0).c("crosshair", "кроссхейр", "прицел", "перекрестие").a());
      this.at = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ap = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".shape", CrosshairFeature.Mode2.class, CrosshairFeature.Mode2.CROSS_DOT));
      this.f = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".color", CrosshairFeature.Mode.class, CrosshairFeature.Mode.WHITE));
      this.h = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".size", 4.0F, 20.0F, 9.0F, 1.0F).a(result -> Math.round(result) + ""));
      this.ab = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".gap", 0.0F, 10.0F, 3.0F, 1.0F).a(result2 -> Math.round(result2) + ""));
      this.c = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".thickness", 1.0F, 4.0F, 2.0F, 0.5F)
            .a(result3 -> (result3.floatValue() == Math.rint(result3.floatValue()) ? Integer.toString(Math.round(result3)) : Float.toString(result3)).replace('.', ','))
      );
      this.ck = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".dynamic", true));
   }

   private static void a(Canvas canvas3, float amount10, float amount11, float amount12, float amount13, int value3, int value4, float amount14) {
      float amount15 = 1.0F * amount14;
      float amount16 = Math.min(amount12, amount13) / 2.0F;
      canvas3.a(amount10 - amount15, amount11 - amount15, amount12 + 2.0F * amount15, amount13 + 2.0F * amount15, amount16 + amount15, value4, value4, 0, false);
      canvas3.a(amount10, amount11, amount12, amount13, amount16, value3, value3, 0, false);
   }

   @Override
   protected void ah() {
      QjangleHooks.hideVanillaCrosshair = false;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      QjangleHooks.hideVanillaCrosshair = true;
      this.cf = 0L;
   }

   public enum Mode {
      WHITE(-788999, -8395777),
      ICE(-8395777, -788999),
      GOLD(-10133, -788999),
      MINT(-10754917, -788999);

      final int vb;
      final int uo;

      Mode(int value5, int value6) {
         this.uo = value5;
         this.vb = value6;
      }
   }

   public enum Mode2 {
      CROSS,
      DOT,
      CROSS_DOT,
      RING;
   }
}
