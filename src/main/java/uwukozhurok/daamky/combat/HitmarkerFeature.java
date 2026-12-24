package uwukozhurok.daamky.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3x2fStack;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.geometry.EffectColor;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public final class HitmarkerFeature extends Feature implements HudRenderer {
   public int yj;
   public int ux;
   private SettingTypes.FloatSetting av;
   private SettingTypes.FloatSetting bp;
   private static final long bi = 450000000L;
   private SettingTypes.FloatSetting bl;
   private SettingTypes.ColorChoiceSetting f;
   private final List<HitmarkerFeature.Entry> bg;
   public static final String cx = "combat.hitmarker";
   private static boolean bb;
   private final List n = new ArrayList();

   @Override
   public void a(Canvas canvas2, DeltaTracker tickCounter) {
      if (!this.bg.isEmpty()) {
         long timestamp = System.nanoTime();
         float amount = canvas2.d(1.0F);
         float amount2 = canvas2.b(canvas2.r() / 2.0F);
         float amount3 = canvas2.b(canvas2.e() / 2.0F);
         float amount4 = (Float)this.bl.a();
         Iterator iterator2 = this.bg.iterator();

         while (iterator2.hasNext()) {
            HitmarkerFeature.Entry entry = (HitmarkerFeature.Entry)iterator2.next();
            float amount5 = (float)(timestamp - entry.fd) / 1.0E9F;
            float amount6 = entry.z ? amount4 * 2.2F : amount4;
            if (amount5 > amount6) {
               iterator2.remove();
            } else {
               float amount7 = amount5 / amount6;
               float amount8 = 1.0F - (1.0F - amount7) * (1.0F - amount7);
               float amount9 = 1.0F - amount7 * amount7;
               float amount10 = entry.ct ? 1.3500001F : 1.0F;
               int value = entry.z ? -45730 : (entry.ct ? -11174 : 0xFF000000 | this.f.f());
               float amount11 = (Float)this.bp.a() * amount10 * amount * (1.0F - 0.25F * amount7);
               float amount12 = (Float)this.av.a() * amount10 * amount;
               float amount13 = (4.0F + 7.0F * amount8) * amount10 * amount;

               for (int index = 0; index < 4; index++) {
                  a(canvas2, amount2, amount3, 45.0F + 90.0F * index, amount13, amount11, amount12, value, amount9, amount);
               }

               if (entry.z) {
                  float amount14 = (9.0F + 4.0F * amount8) * amount;
                  float amount15 = amount9;
                  a(canvas2, amount2, amount3, 45.0F, -amount14, 2.0F * amount14, amount12 * 1.1500001F, -45730, amount15 * 0.9F, amount);
                  a(canvas2, amount2, amount3, 135.0F, -amount14, 2.0F * amount14, amount12 * 1.1500001F, -45730, amount15 * 0.9F, amount);
                  d(canvas2, amount2, amount3 - (24.0F + 8.0F * amount8) * amount, 6.5F * amount * (1.0F + 0.25F * (1.0F - amount7)), amount15);
               }
            }
         }
      }
   }

   private void dc() {
      Minecraft instance = Minecraft.getInstance();
      long timestamp2 = System.nanoTime();
      Iterator iterator3 = this.n.iterator();

      while (iterator3.hasNext()) {
         HitmarkerFeature.Data data = (HitmarkerFeature.Data)iterator3.next();
         LivingEntity livingEntity = data.target();
         if (timestamp2 - data.at() <= 450000000L && (!livingEntity.isRemoved() || livingEntity.isDeadOrDying()) && instance.level != null && livingEntity.level() == instance.level) {
            if (livingEntity.hurtTime > 0 && (livingEntity.hurtTime > data.hurtBefore() || livingEntity.hurtTime >= livingEntity.hurtDuration - 1) || livingEntity.isDeadOrDying()) {
               this.bg.add(new HitmarkerFeature.Entry(timestamp2, data.crit(), livingEntity));
               this.ux++;
               iterator3.remove();
            }
         } else {
            iterator3.remove();
         }
      }

      for (HitmarkerFeature.Entry entry2 : this.bg) {
         if (!entry2.z && (entry2.b.isDeadOrDying() || entry2.b.getHealth() <= 0.0F) && timestamp2 - entry2.fd < 600000000L) {
            entry2.z = true;
            this.yj++;
         }
      }
   }

   private static void a(Canvas canvas3, float amount16, float amount17, float amount18, float amount19, float amount20, float amount21, int value2, float amount22, float amount23) {
      Matrix3x2fStack matrices = canvas3.a_method108().pose();
      matrices.pushMatrix();

      try {
         matrices.translate(amount16, amount17);
         matrices.rotate((float)Math.toRadians(amount18));
         float amount24 = 0.9F * amount23;
         canvas3.a(
            amount19 - amount24,
            -amount21 / 2.0F - amount24,
            amount20 + 2.0F * amount24,
            amount21 + 2.0F * amount24,
            amount21 / 2.0F + amount24,
            Canvas.a(-1946157056, amount22),
            Canvas.a(-1946157056, amount22),
            0,
            false
         );
         canvas3.a(amount19, -amount21 / 2.0F, amount20, amount21, amount21 / 2.0F, Canvas.a(value2, amount22), Canvas.a(value2, amount22), 0, false);
      } finally {
         matrices.popMatrix();
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.bp = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".size", 4.0F, 14.0F, 7.0F, 0.5F).a(result -> String.valueOf(Math.round(result * 10.0F) / 10.0F).replace('.', ','))
      );
      this.av = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".thickness", 1.0F, 3.0F, 1.6F, 0.1F).a(result2 -> String.valueOf(Math.round(result2 * 10.0F) / 10.0F).replace('.', ','))
      );
      this.bl = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".duration", 0.15F, 0.6F, 0.25F, 0.05F).a(result3 -> Math.round(result3 * 1000.0F) + " мс")
      );
      this.f = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.CHROME));
   }

   public void a(LivingEntity livingEntity2, boolean enabled, boolean enabled2) {
      HitmarkerFeature.Entry entry3 = new HitmarkerFeature.Entry(System.nanoTime(), enabled, livingEntity2);
      entry3.z = enabled2;
      this.bg.add(entry3);
      this.ux++;
      if (enabled2) {
         this.yj++;
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.n.clear();
      this.bg.clear();
      if (!bb) {
         bb = true;
         CombatEvents.a((livingEntity3, enabled3) -> {
            if (ClientRuntime.a_method249().b("combat.hitmarker") instanceof HitmarkerFeature hitmarkerFeature && ClientRuntime.a_method249().c("combat.hitmarker")) {
               hitmarkerFeature.n.add(new HitmarkerFeature.Data(livingEntity3, System.nanoTime(), enabled3, livingEntity3.hurtTime));
            }
         });
      }

      subscriptions.a(ClientTickChannel.a, client2 -> {
         RenderBudget.a(RenderBudget.b("combat.hitmarker"), ProfilingStage.TICK);

         try {
            this.dc();
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("combat.hitmarker", exception);
         } finally {
            RenderBudget.ht();
         }
      });
   }

   public HitmarkerFeature() {
      super(FeatureDescriptor.b("combat.hitmarker").a(FeatureCategory.RENDER).a("crosshair").a(0, 0).c("hitmarker", "hit marker", "хитмаркер", "попадание", "маркер").a());
      this.bg = new ArrayList();
   }

   private static void d(Canvas canvas4, float amount25, float amount26, float amount27, float amount28) {
      int value3 = Canvas.a(-527894, amount28);
      int value4 = Canvas.a(-15069934, amount28);
      int value5 = Canvas.a(-1711321762, amount28);
      canvas4.b(amount25 - amount27, amount26 - amount27, 2.0F * amount27, 2.2F * amount27, amount27, value5, 10.0F);
      canvas4.a(amount25, amount26, amount27, value3, Canvas.a(-2502972, amount28), 40);
      canvas4.a(amount25 - amount27 * 0.62F, amount26 + amount27 * 0.55F, amount27 * 1.2400001F, amount27 * 0.62F, amount27 * 0.2F, value3, Canvas.a(-2502972, amount28), 0, false);
      canvas4.a(amount25 - amount27 * 0.38000003F, amount26 + amount27 * 0.05F, amount27 * 0.26999998F, value4, value4, 0);
      canvas4.a(amount25 + amount27 * 0.38000003F, amount26 + amount27 * 0.05F, amount27 * 0.26999998F, value4, value4, 0);

      for (int index2 = -1; index2 <= 1; index2++) {
         canvas4.a(amount25 + index2 * amount27 * 0.3F - amount27 * 0.05F, amount26 + amount27 * 0.7200001F, amount27 * 0.1F, amount27 * 0.42F, 0.0F, value4, value4, 0, false);
      }
   }

   private record Data(LivingEntity target, long at, boolean crit, int hurtBefore) {
   }

   private static final class Entry {
      final LivingEntity b;
      final boolean ct;
      final long fd;
      boolean z;

      Entry(long time, boolean enabled4, LivingEntity livingEntity4) {
         this.fd = time;
         this.ct = enabled4;
         this.b = livingEntity4;
      }
   }
}
