package ru.morevisuals.system;

import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.ui.layout.UiFeedback;
import ru.morevisuals.loader.internal.LoaderConstantBootstrap;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.audio.SoundSynthesizer;
import ru.morevisuals.audio.UiAudio;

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
      MinecraftClient instance = MinecraftClient.getInstance();
      if (!instance.isOnThread()) {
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
            float amount2 = (Float)this.t.a() * instance.options.getCategorySoundVolume(SoundCategory.MASTER) * instance.options.getCategorySoundVolume(SoundCategory.UI);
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
