package uwukozhurok.daamky.player;

import java.util.Locale;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;

public final class AspectFeature extends Feature {
   private SettingTypes.FloatSetting az;
   private SettingTypes.BooleanSetting h;
   public static final String ec = "player.aspect";
   private SettingTypes.EnumSetting ah;

   @Override
   protected void a(Subscriptions subscriptions) {
      HandRenderState.ce();
      this.cg();
      subscriptions.a(ClientTickChannel.a, client -> this.cg());
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ah = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".ratio", AspectFeature.Mode.class, AspectFeature.Mode.R4_3));
      this.az = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".custom", 1.0F, 2.2F, 1.25F, 0.01F).a(result -> String.format(Locale.ROOT, "%.2f : 1", result))
      );
      this.az.a(() -> this.ah.a() == AspectFeature.Mode.CUSTOM);
      this.h = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hands", true));
   }

   public AspectFeature() {
      super(
         FeatureDescriptor.b("player.aspect")
            .a(FeatureCategory.PLAYER)
            .a("monitor")
            .a(0, 0)
            .c("stretch", "stretched", "stretched res", "aspect", "4:3", "растяг", "растяжение", "разрешение")
            .a()
      );
   }

   @Override
   protected void ah() {
      HandRenderState.lo = 0.0F;
      QjangleHooks.stretchX = 1.0F;
      QjangleHooks.handStretch = 1.0F;
   }

   private void cg() {
      AspectFeature.Mode mode = (AspectFeature.Mode)this.ah.a();
      HandRenderState.lo = mode == AspectFeature.Mode.CUSTOM ? (Float)this.az.a() : mode.rj;
      HandRenderState.dp = (Boolean)this.h.a();
   }

   public enum Mode {
      R4_3(1.3333333F),
      R5_4(1.25F),
      R16_10(1.6F),
      R3_2(1.5F),
      CUSTOM(0.0F);

      final float rj;

      Mode(float amount) {
         this.rj = amount;
      }
   }
}
