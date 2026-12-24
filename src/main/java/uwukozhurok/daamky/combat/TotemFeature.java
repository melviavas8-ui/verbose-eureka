package uwukozhurok.daamky.combat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.render.world.EffectRenderLayers;
import uwukozhurok.daamky.render.world.LightCache;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.render.geometry.WorldProjection;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.island.IslandNotification;
import uwukozhurok.daamky.island.NotificationQueue;
import uwukozhurok.daamky.policy.PolicyCapability;

public final class TotemFeature extends Feature implements HudRenderer {
   private static final int wz = 16773552;
   private int tb;
   private final Map<Integer, Integer> be = new HashMap();
   private final List ax = new ArrayList();
   private SettingTypes.BooleanSetting cq;
   public static final String fu = "combat.totem";
   public int wv;
   private SettingTypes.BooleanSetting bo;
   private final QjangleHooks.Totem a = new QjangleHooks.Totem() {
      @Override
      public void used(Entity entity2) {
         TotemFeature.this.b_method189(entity2);
      }

      @Override
      public boolean replacesParticles() {
         return (Boolean)TotemFeature.this.cq.a();
      }
   };
   private SettingTypes.BooleanSetting j;
   private static final int jl = 16766042;
   public int ar;
   public int cr;
   private static final FontStyle db = new FontStyle(FontFace.MONO_700, 14.0F, -0.020000001F, true);
   private long ce;
   private static boolean cl;

   public int b_method188(Entity entity3) {
      return this.be.getOrDefault(entity3.getId(), 0);
   }

   private void a(Entity entity4) {
      ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
      Vec3 vec3d = entity4.position().add(0.0, entity4.getBbHeight() * 0.5499999999999999, 0.0);

      for (int index = 0; index < 46; index++) {
         double amount = threadLocalRandom.nextDouble() * 3.1415926535897936 * 2.0;
         double amount2 = threadLocalRandom.nextDouble() * 1.6000000000000003 - 0.30000000000000004;
         double amount3 = 2.1999999999999997 + threadLocalRandom.nextDouble() * 3.3999999999999995;
         LightCache.a(
            1,
            vec3d.x,
            vec3d.y,
            vec3d.z,
            Math.cos(amount) * amount3,
            amount2 * amount3 * 0.6999999999999998,
            Math.sin(amount) * amount3,
            0.089999996F + threadLocalRandom.nextFloat() * 0.059999995F,
            0.5F + threadLocalRandom.nextFloat() * 0.45F,
            threadLocalRandom.nextBoolean() ? 16766042 : 16773552,
            4.5F,
            0.12F,
            0
         );
      }

      for (int index2 = 0; index2 < 14; index2++) {
         double amount4 = threadLocalRandom.nextDouble() * 3.1415926535897936 * 2.0;
         double amount5 = 0.30000000000000004 + threadLocalRandom.nextDouble() * 0.6000000000000001;
         LightCache.a(
            3,
            vec3d.x + Math.cos(amount4) * amount5,
            vec3d.y + threadLocalRandom.nextDouble() * 1.0 - 0.30000000000000004,
            vec3d.z + Math.sin(amount4) * amount5,
            0.0,
            0.4000000000000001 + threadLocalRandom.nextDouble() * 0.5,
            0.0,
            0.10999999F + threadLocalRandom.nextFloat() * 0.08F,
            0.9F + threadLocalRandom.nextFloat() * 0.6F,
            16773552,
            -0.29999998F,
            0.6F,
            0
         );
      }

      for (int index3 = 0; index3 < 18; index3++) {
         double amount6 = threadLocalRandom.nextDouble() * 3.1415926535897936 * 2.0;
         double amount7 = 0.2 + threadLocalRandom.nextDouble() * 0.5;
         LightCache.a(
            0,
            vec3d.x + Math.cos(amount6) * amount7,
            entity4.getY() + threadLocalRandom.nextDouble() * 0.4000000000000001,
            vec3d.z + Math.sin(amount6) * amount7,
            0.0,
            0.7999999999999999 + threadLocalRandom.nextDouble() * 0.7999999999999999,
            0.0,
            0.059999995F + threadLocalRandom.nextFloat() * 0.05F,
            1.2F + threadLocalRandom.nextFloat() * 0.8F,
            16766042,
            -0.39999998F,
            0.5F,
            0
         );
      }

      this.ax.add(new TotemFeature.Data(entity4.position().add(0.0, 0.05000000000000001, 0.0), System.nanoTime()));
      this.cr++;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.j = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".flash", true));
      this.bo = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".counter", true));
      this.cq = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".burst", true));
   }

   @Override
   public void a(Canvas canvas2, DeltaTracker tickCounter) {
      Minecraft instance = Minecraft.getInstance();
      if (instance.player != null) {
         float amount8 = (float)(System.nanoTime() - this.ce) / 1.0E9F;
         if ((Boolean)this.j.a() && !ClientSettings.em && this.ce != 0L && amount8 < 0.9F) {
            float amount9 = amount8 < 0.12F ? amount8 / 0.12F : 1.0F - (amount8 - 0.12F) / 0.7799999F;
            amount9 = Math.max(0.0F, amount9) * Math.max(0.0F, amount9);
            float amount10 = canvas2.r();
            float amount11 = canvas2.e();
            float amount12 = Math.min(amount10, amount11) * 0.3F;
            int value = 16766042;
            canvas2.a(0.0F, 0.0F, amount10, amount12, 0.0F, EffectRenderLayers.c(value, 0.55F * amount9), EffectRenderLayers.c(value, 0.0F), 0, false);
            canvas2.a(0.0F, amount11 - amount12, amount10, amount12, 0.0F, EffectRenderLayers.c(value, 0.0F), EffectRenderLayers.c(value, 0.55F * amount9), 0, false);
            canvas2.a(0.0F, 0.0F, amount12, amount11, EffectRenderLayers.c(value, 0.5F * amount9), EffectRenderLayers.c(value, 0.0F));
            canvas2.a(amount10 - amount12, 0.0F, amount12, amount11, EffectRenderLayers.c(value, 0.0F), EffectRenderLayers.c(value, 0.5F * amount9));
         }

         if ((Boolean)this.bo.a() && !ClientRuntime.a_method248().a().denied().contains(PolicyCapability.COMBAT_INFO) && instance.level != null) {
            float amount13 = canvas2.d(1.0F);
            float tickProgress = tickCounter.getGameTimeDeltaPartialTick(false);

            for (Entry entry : this.be.entrySet()) {
               if (instance.level.getEntity((Integer)entry.getKey()) instanceof LivingEntity livingEntity && livingEntity != instance.player && !livingEntity.isInvisibleTo(instance.player)
                  )
                {
                  Vec3 vec3d2 = livingEntity.getPosition(tickProgress).add(0.0, livingEntity.getBbHeight() + 0.5499999999999999, 0.0);
                  float[] values = WorldProjection.a(vec3d2);
                  if (values != null && !(values[2] > 48.0F)) {
                     float amount14 = values[2] < 32.0F ? 1.0F : 1.0F - (values[2] - 32.0F) / 16.0F;
                     String text2 = "×" + entry.getValue();
                     float amount15 = canvas2.b(db, text2);
                     float amount16 = canvas2.a(16.0F * amount13, 16);
                     float amount17 = amount16 + amount15 + 18.0F * amount13;
                     float amount18 = 24.0F * amount13;
                     float amount19 = values[0] - amount17 / 2.0F;
                     float amount20 = values[1] - amount18;
                     canvas2.a(amount19, amount20, amount17, amount18, amount18 / 2.0F, GlassStyle.b, amount14);
                     canvas2.a(amount19, amount20, amount17, amount18, amount18 / 2.0F, 1.0F * amount13, Canvas.a(-855649190, amount14));
                     canvas2.b(
                        amount19 + 4.0F * amount13, amount20 + 4.0F * amount13, amount17 - 8.0F * amount13, amount18 - 8.0F * amount13, amount18 / 2.0F, Canvas.a(1728038973, amount14), 10.0F
                     );
                     canvas2.a(new ItemStack(Items.TOTEM_OF_UNDYING), amount19 + 6.0F * amount13, amount20 + (amount18 - amount16) / 2.0F, amount16);
                     canvas2.a(db, text2, amount19 + 8.0F * amount13 + amount16 + 2.0F * amount13, canvas2.a(db, amount20 + amount18 / 2.0F), Canvas.a(-8054, amount14));
                     this.ar++;
                  }
               }
            }
         }
      }
   }

   private void ak(Minecraft client2) {
      if (this.tb > 0 && --this.tb <= 0 && client2.player != null) {
         int value2 = a(client2.player);
         NotificationQueue.a_method204(
            IslandNotification.a(
               "combat.totem",
               90,
               3.2F,
               IslandNotification.Preset.REGULAR,
               null,
               Translations.y("qjangle.totem.title"),
               value2 > 0 ? Translations.a("qjangle.totem.left", value2) : Translations.y("qjangle.totem.none"),
               IslandNotification.Mode.INFO
            )
         );
      }
   }

   private void s(WorldRenderContext worldRenderContext) {
      if (!this.ax.isEmpty()) {
         RenderBudget.a(RenderBudget.b("combat.totem"), ProfilingStage.WORLD);

         try {
            long timestamp = System.nanoTime();
            Vec3 vec3d3 = worldRenderContext.worldState().cameraRenderState.pos;
            PoseStack matrices2 = worldRenderContext.matrices();
            VertexConsumer buffer = worldRenderContext.consumers().getBuffer(EffectRenderLayers.c);
            Iterator iterator2 = this.ax.iterator();

            while (iterator2.hasNext()) {
               TotemFeature.Data data = (TotemFeature.Data)iterator2.next();
               float amount21 = (float)(timestamp - data.born()) / 1.0E9F;
               if (amount21 > 1.1F) {
                  iterator2.remove();
               } else {
                  float amount22 = amount21 / 1.1F;
                  float amount23 = 1.0F - (1.0F - amount22) * (1.0F - amount22) * (1.0F - amount22);
                  float amount24 = 0.3F + 1.9F * amount23;
                  float amount25 = 0.15999998F * (1.0F - amount22) + 0.03F;
                  int value3 = EffectRenderLayers.c(16766042, 1.0F - amount22 * amount22);
                  EffectRenderLayers.a(
                     matrices2.last(),
                     buffer,
                     (float)(data.at().x - vec3d3.x),
                     (float)(data.at().y - vec3d3.y),
                     (float)(data.at().z - vec3d3.z),
                     amount24,
                     amount25,
                     0.18F * (1.0F - amount22),
                     amount21 * 0.6F,
                     value3
                  );
               }
            }
         } finally {
            RenderBudget.ht();
         }
      }
   }

   public TotemFeature() {
      super(FeatureDescriptor.b("combat.totem").a(FeatureCategory.RENDER).a("spark").a(0, 0).c("totem", "totem pop", "тотем", "тотем бессмертия", "счётчик тотемов").a(true).a());
   }

   public void b_method189(Entity entity5) {
      this.wv++;
      Minecraft instance2 = Minecraft.getInstance();
      this.be.merge(entity5.getId(), 1, Integer::sum);
      if ((Boolean)this.cq.a()) {
         this.a(entity5);
      }

      if (entity5 == instance2.player) {
         this.ce = System.nanoTime();
         this.tb = 4;
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.be.clear();
      this.ax.clear();
      QjangleHooks.totem = this.a;
      WorldProjection.ep();
      subscriptions.a(ClientTickChannel.a, client3 -> {
         this.ak(client3);
         if (client3.level == null) {
            this.be.clear();
         } else {
            this.be.keySet().removeIf(var1xx -> !(client3.level.getEntity(var1xx) instanceof LivingEntity livingEntity2 && !livingEntity2.isDeadOrDying() && !livingEntity2.isRemoved()));
         }
      });
      if (!cl) {
         cl = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext2 -> {
            if (ClientRuntime.a_method249().b("combat.totem") instanceof TotemFeature totemFeature && ClientRuntime.a_method249().c("combat.totem")) {
               totemFeature.s(worldRenderContext2);
            }
         });
      }
   }

   @Override
   protected void ah() {
      if (QjangleHooks.totem == this.a) {
         QjangleHooks.totem = null;
      }
   }

   private static int a(LocalPlayer player2) {
      int value4 = 0;
      Inventory inventory = player2.getInventory();

      for (int index4 = 0; index4 < inventory.getContainerSize(); index4++) {
         ItemStack stack = inventory.getItem(index4);
         if (stack.is(Items.TOTEM_OF_UNDYING)) {
            value4 += stack.getCount();
         }
      }

      return value4;
   }

   private record Data(Vec3 at, long born) {
   }
}
