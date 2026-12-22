package ru.morevisuals.player;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;
import ru.morevisuals.policy.PolicyCapability;

public final class FreelookFeature extends Feature {
   public int ed;
   private long ep;
   public int wa;
   private SettingTypes.BooleanSetting c_recovered1;
   private SettingTypes.KeybindSetting a_recovered1;
   public static volatile boolean dz;
   private SettingTypes.FloatSetting a_recovered2;
   private static final double h = 0.14999999999999997;
   public static final String dl = "player.freelook";
   private @Nullable Perspective c_recovered2;
   private long aq;
   private boolean fb;
   private float kg;
   private boolean ad;
   private final MvHooks.Orbit a_recovered3 = this::b;
   private final MvHooks.Look a_recovered4 = this::c;
   private float fk;

   @Override
   protected void ah() {
      if (this.ad) {
         this.ba(MinecraftClient.getInstance());
      }

      if (MvHooks.look == this.a_recovered4) {
         MvHooks.look = MvHooks.NO_LOOK;
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      MvHooks.look = this.a_recovered4;
      subscriptions.a(ClientTickChannel.a, client2 -> {
         RenderBudget.a(RenderBudget.b("player.freelook"), ProfilingStage.TICK);

         try {
            this.q(client2);
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("player.freelook", exception);
         } finally {
            RenderBudget.ht();
         }
      });
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.a_recovered1 = (SettingTypes.KeybindSetting)configManager.a_method105(new SettingTypes.KeybindSetting(this.featureId() + ".hold"));
      this.a_recovered2 = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".sensitivity", 0.5F, 2.0F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %")
      );
      this.c_recovered1 = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".smooth", true));
   }

   private void ba(MinecraftClient client3) {
      this.ad = false;
      this.fb = false;
      this.fk = 0.0F;
      this.kg = 0.0F;
      if (MvHooks.orbit == this.a_recovered3) {
         MvHooks.orbit = null;
      }

      Perspective c_recovered22 = this.c_recovered2;
      this.c_recovered2 = null;
      if (c_recovered22 != null && client3.options.getPerspective() != c_recovered22) {
         client3.options.setPerspective(c_recovered22);
      }
   }

   private void g(MinecraftClient client4) {
      if (!this.ad) {
         this.fk = 0.0F;
         this.kg = 0.0F;
         this.c_recovered2 = client4.options.getPerspective();
         if (this.c_recovered2.isFirstPerson()) {
            client4.options.setPerspective(Perspective.THIRD_PERSON_BACK);
         }

         this.ep = 0L;
      }

      this.ad = true;
      this.fb = false;
      this.aq = System.nanoTime();
      MvHooks.orbit = this.a_recovered3;
   }

   private boolean c(double amount, double amount2) {
      if (this.ad && !this.fb) {
         MinecraftClient instance = MinecraftClient.getInstance();
         float amount3 = (Float)this.a_recovered2.a();
         float amount4 = instance.player != null ? instance.player.getPitch() : 0.0F;
         this.fk += (float)(amount * 0.14999999999999997 * amount3);
         this.kg = Math.max(-90.0F - amount4, Math.min(90.0F - amount4, this.kg + (float)(amount2 * 0.14999999999999997 * amount3)));
         this.ed++;
         return true;
      } else {
         return false;
      }
   }

   private void q(MinecraftClient client5) {
      boolean enabled = dz && client5.currentScreen == null && client5.player != null || this.b(client5);
      if (!enabled || this.ad && !this.fb) {
         if (!enabled && this.ad && !this.fb) {
            if ((Boolean)this.c_recovered1.a()) {
               this.fb = true;
            } else {
               this.ba(client5);
            }
         }
      } else {
         this.g(client5);
      }

      if (this.ad && this.fb && System.nanoTime() - this.aq > 250000000L) {
         this.ba(client5);
      }
   }

   public float an() {
      return (float)Math.hypot(this.fk, this.kg);
   }

   private float @Nullable [] b(float amount5, float amount6) {
      long timestamp = System.nanoTime();
      float amount7 = this.ep == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.ep) / 1.0E9F);
      this.ep = timestamp;
      this.aq = timestamp;
      if (this.fb) {
         float amount8 = 1.0F - (float)Math.exp(-amount7 * 9.0F);
         this.fk = this.fk + (0.0F - this.fk) * amount8;
         this.kg = this.kg + (0.0F - this.kg) * amount8;
         if (Math.abs(this.fk) < 0.4F && Math.abs(this.kg) < 0.4F) {
            MinecraftClient.getInstance().execute(() -> {
               if (this.fb) {
                  this.ba(MinecraftClient.getInstance());
               }
            });
         }
      }

      this.wa++;
      return new float[]{amount5 + this.fk, Math.max(-90.0F, Math.min(90.0F, amount6 + this.kg))};
   }

   private boolean b(MinecraftClient client6) {
      int value = (Integer)this.a_recovered1.a();
      return value != -1 && client6.currentScreen == null && client6.player != null && InputUtil.isKeyPressed(client6.getWindow(), value);
   }

   public FreelookFeature() {
      super(
         FeatureDescriptor.b("player.freelook")
            .a(FeatureCategory.PLAYER)
            .a("user")
            .a(0, 0)
            .a(new PolicyCapability[]{PolicyCapability.CAMERA_DETACH})
            .c("freelook", "free look", "perspective mod", "свободный обзор", "оглянуться", "камера", "обзор")
            .a()
      );
   }

   public boolean dw() {
      return this.ad;
   }
}
