package uwukozhurok.daamky.system;

import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;
import uwukozhurok.daamky.events.Subscriptions;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import uwukozhurok.daamky.audio.SoundSynthesizer;
import uwukozhurok.daamky.audio.UiAudio;

public final class UiSoundsFeature extends Feature {
   private final UiAudio b = UiAudio.a_recovered1;
   public static final String fh = "system.ui_sounds";
   private SettingTypes.FloatSetting t;
   private SettingTypes.BooleanSetting bn;
   private SettingTypes.EnumSetting s;
   private long as;
   private long ap;

   public UiSoundsFeature() {
      super(FeatureDescriptor.b("system.ui_sounds").a(FeatureCategory.SETTINGS).a("wave").a(0, 0).b(false).a(true).c("sounds", "звуки", "звук", "щелчки", "ui sounds").a());
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      UiFeedback.a = this::d;
   }

   private void d(UiFeedback.State state, float amount) {
      Minecraft instance = Minecraft.getInstance();
      if (!instance.isSameThread()) {
         {
            instance.execute(() -> {
               {
                  this.d(state, amount);
               }
            });
         }
      } else {
         long time;
         label55: {
            {
               time = System.nanoTime();
               if (state != UiFeedback.State.SLIDER_TICK) {
                  break label55;
               }
            }

            if (time - this.as < 33000000L) {
               return;
            }

            {
               this.as = time;
            }
         }

         if (state == UiFeedback.State.HOVER) {
            if (!(Boolean)this.bn.a()
               || (
                  (time - this.ap < 40000000L)
               )) {
               return;
            }

            this.ap = time;
         }

         {
            float amount2 = (Float)this.t.a() * instance.options.getSoundSourceVolume(SoundSource.MASTER) * instance.options.getSoundSourceVolume(SoundSource.UI);
            this.b.a(state, (SoundSynthesizer.Mode)this.s.a(), amount, amount2);
         }
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.s = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".set", SoundSynthesizer.Mode.class, SoundSynthesizer.Mode.GLASS));
      this.t = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".volume", 0.0F, 1.0F, 0.7F, 0.05F).a(result -> Math.round(result * 100.0F) + " %")
      );
      this.bn = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hover", true));
   }

   public int bq() {
      return this.b.de;
   }

   @Override
   protected void ah() {
      UiFeedback.a = UiFeedback.b;
   }
}
