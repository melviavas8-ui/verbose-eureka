package uwukozhurok.daamky.world;

import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.fog.environment.BlindnessFogEnvironment;
import net.minecraft.client.renderer.fog.environment.DarknessFogEnvironment;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.policy.PolicyCapability;

public final class NoRenderFeature extends Feature implements QjangleHooks.NoRender {
   public int wn;
   public static final String bx = "world.norender";
   private SettingTypes.BooleanSetting bs;
   public int td;
   private SettingTypes.BooleanSetting y;
   public int dl;
   public int bl;
   public int yt;
   private SettingTypes.BooleanSetting ay;
   private SettingTypes.BooleanSetting as;
   private SettingTypes.BooleanSetting bg;
   public int hv;
   private SettingTypes.BooleanSetting cb;
   private SettingTypes.BooleanSetting bm;

   public NoRenderFeature() {
      super(
         FeatureDescriptor.b("world.norender")
            .a(FeatureCategory.RENDER)
            .a("eye")
            .a(0, 0)
            .c(
               "norender",
               "no render",
               "clean screen",
               "no fire",
               "no fog",
               "pumpkin",
               "blindness",
               "darkness",
               "nausea",
               "чистый экран",
               "без огня",
               "без тумана",
               "тыква",
               "слепота",
               "тьма",
               "тошнота",
               "туман",
               "лава",
               "вода"
            )
            .a()
      );
   }

   @Override
   public boolean fire() {
      boolean enabled = (Boolean)this.bg.a() && this.cd();
      if (enabled) {
         this.bl++;
      }

      return enabled;
   }

   @Override
   public boolean dropFog(Object result) {
      boolean enabled2 = (result instanceof BlindnessFogEnvironment ? (Boolean)this.as.a() : result instanceof DarknessFogEnvironment && (Boolean)this.cb.a())
         && this.cd();
      if (enabled2) {
         this.dl++;
      }

      return enabled2;
   }

   @Override
   public boolean clearFluidFog() {
      FogType submersionType = Minecraft.getInstance().gameRenderer.getMainCamera().getFluidInCamera();
      boolean enabled3 = (submersionType == FogType.LAVA ? (Boolean)this.y.a() : submersionType == FogType.WATER && (Boolean)this.bm.a()) && this.cd();
      if (enabled3) {
         this.td++;
      }

      return enabled3;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      QjangleHooks.noRender = this;
   }

   @Override
   protected void ah() {
      if (QjangleHooks.noRender == this) {
         QjangleHooks.noRender = null;
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.bg = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".fire", true));
      this.ay = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".pumpkin", true));
      this.bs = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".nausea", true));
      this.as = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".blindness", true));
      this.cb = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".darkness", true));
      this.y = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".lava", true));
      this.bm = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".water", true));
   }

   private boolean cd() {
      return ClientRuntime.a_method249().c("world.norender") && !ClientRuntime.a_method248().a().denied().contains(PolicyCapability.NORENDER);
   }

   @Override
   public boolean worn() {
      boolean enabled4 = (Boolean)this.ay.a() && this.cd();
      if (enabled4) {
         this.hv++;
      }

      return enabled4;
   }

   @Override
   public boolean dropBlend(Holder registryEntry) {
      if (registryEntry == MobEffects.NAUSEA) {
         boolean enabled5 = (Boolean)this.bs.a() && this.cd();
         if (enabled5) {
            this.yt++;
         }

         return enabled5;
      } else {
         if (registryEntry != MobEffects.DARKNESS) {
            return false;
         }

         boolean enabled6 = (Boolean)this.cb.a() && this.cd();
         if (enabled6) {
            this.wn++;
         }

         return enabled6;
      }
   }
}
