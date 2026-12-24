package uwukozhurok.daamky.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.Setting;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.audio.SoundSynthesizer;
import uwukozhurok.daamky.audio.UiAudio;

public final class HitSoundFeature extends Feature {
   private final List a_recovered1 = new ArrayList();
   private final Random a_recovered2 = new Random();
   private static final long cm = 600000000L;
   private SettingTypes.BooleanSetting bj;
   private SettingTypes.EnumSetting o;
   private static boolean fn;
   public static final String eb = "combat.hit_sound";
   private SettingTypes.FloatSetting ag;
   public int ho;

   private void a(Minecraft client2, boolean enabled) {
      float amount = (Float)this.ag.a() * client2.options.getSoundSourceVolume(SoundSource.MASTER) * client2.options.getSoundSourceVolume(SoundSource.PLAYERS);

      UiFeedback.State state = switch ((HitSoundFeature.Mode)this.o.a()) {
         case GLASS -> UiFeedback.State.HIT_GLASS;
         case PUNCH -> UiFeedback.State.HIT_PUNCH;
         case DROP -> UiFeedback.State.HIT_DROP;
         case ZAP -> UiFeedback.State.HIT_ZAP;
      };
      Setting setting = ClientRuntime.a_method244().b("system.ui_sounds.set");
      SoundSynthesizer.Mode mode = setting != null && setting.a() instanceof SoundSynthesizer.Mode mode2 ? mode2 : SoundSynthesizer.Mode.GLASS;
      float amount2 = 0.94000006F + this.a_recovered2.nextFloat() * 0.12F;
      UiAudio.a_recovered1.a(state, mode, amount2 * (enabled ? 1.08F : 1.0F), amount);
      if (enabled && (Boolean)this.bj.a()) {
         UiAudio.a_recovered1.a(UiFeedback.State.HIT_CRIT, mode, amount2, amount * 0.8F);
      }

      this.ho++;
   }

   private void an(Minecraft client3) {
      long timestamp = System.nanoTime();
      Iterator iterator2 = this.a_recovered1.iterator();

      while (iterator2.hasNext()) {
         HitSoundFeature.Data data = (HitSoundFeature.Data)iterator2.next();
         LivingEntity livingEntity = data.target();
         if (timestamp - data.at() > 600000000L || livingEntity.isRemoved() || client3.level == null || livingEntity.level() != client3.level) {
            iterator2.remove();
         } else if (livingEntity.hurtTime > 0 && (livingEntity.hurtTime > data.hurtBefore() || livingEntity.hurtTime >= livingEntity.hurtDuration - 1)) {
            this.a(client3, data.crit());
            iterator2.remove();
         }
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.o = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", HitSoundFeature.Mode.class, HitSoundFeature.Mode.GLASS));
      this.ag = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".volume", 0.0F, 1.0F, 0.8F, 0.05F).a(result -> Math.round(result * 100.0F) + " %")
      );
      this.bj = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".crit", true));
   }

   public HitSoundFeature() {
      super(FeatureDescriptor.b("combat.hit_sound").a(FeatureCategory.RENDER).a("wave").a(0, 0).c("hit sound", "hitsound", "звук удара", "хитсаунд", "звуки").a());
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.a_recovered1.clear();
      if (!fn) {
         fn = true;
         CombatEvents.a((livingEntity2, enabled2) -> {
            if (ClientRuntime.a_method249().b("combat.hit_sound") instanceof HitSoundFeature hitSoundFeature && ClientRuntime.a_method249().c("combat.hit_sound")) {
               hitSoundFeature.a_recovered1.add(new HitSoundFeature.Data(livingEntity2, System.nanoTime(), enabled2, livingEntity2.hurtTime));
            }
         });
      }

      subscriptions.a(ClientTickChannel.a, client4 -> {
         RenderBudget.a(RenderBudget.b("combat.hit_sound"), ProfilingStage.TICK);

         try {
            this.an(client4);
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("combat.hit_sound", exception);
         } finally {
            RenderBudget.ht();
         }
      });
   }

   public enum Mode {
      GLASS,
      PUNCH,
      DROP,
      ZAP;
   }

   private record Data(LivingEntity target, long at, boolean crit, int hurtBefore) {
   }
}
