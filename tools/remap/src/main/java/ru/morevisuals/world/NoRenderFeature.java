package ru.morevisuals.world;

import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.fog.BlindnessEffectFogModifier;
import net.minecraft.client.render.fog.DarknessEffectFogModifier;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.policy.PolicyCapability;

public final class NoRenderFeature extends Feature implements MvHooks.NoRender {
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
            .a(FeatureCategory.WORLD)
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
      boolean enabled2 = (result instanceof BlindnessEffectFogModifier ? (Boolean)this.as.a() : result instanceof DarknessEffectFogModifier && (Boolean)this.cb.a())
         && this.cd();
      if (enabled2) {
         this.dl++;
      }

      return enabled2;
   }

   @Override
   public boolean clearFluidFog() {
      CameraSubmersionType submersionType = MinecraftClient.getInstance().gameRenderer.getCamera().getSubmersionType();
      boolean enabled3 = (submersionType == CameraSubmersionType.LAVA ? (Boolean)this.y.a() : submersionType == CameraSubmersionType.WATER && (Boolean)this.bm.a()) && this.cd();
      if (enabled3) {
         this.td++;
      }

      return enabled3;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      MvHooks.noRender = this;
   }

   @Override
   protected void ah() {
      if (MvHooks.noRender == this) {
         MvHooks.noRender = null;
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
   public boolean dropBlend(RegistryEntry registryEntry) {
      if (registryEntry == StatusEffects.NAUSEA) {
         boolean enabled5 = (Boolean)this.bs.a() && this.cd();
         if (enabled5) {
            this.yt++;
         }

         return enabled5;
      } else {
         if (registryEntry != StatusEffects.DARKNESS) {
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
