package uwukozhurok.daamky.fog;

import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.player.HandRenderState;

public final class FogFeature extends Feature {
   private SettingTypes.FloatSetting o;
   private long eu;
   private final FogRenderer a_recovered1 = new FogRenderer();
   private float fu;
   private SettingTypes.FloatSetting aa;
   public static final String dz = "world.fog";
   private SettingTypes.BooleanSetting cw;
   private final FogRevealRenderer a_recovered2;
   private final FogRenderer.Entry a_recovered3 = new FogRenderer.Entry();

   private void di() {
      Minecraft instance = Minecraft.getInstance();
      if (instance.level != null && c(instance)) {
         RenderBudget.a(RenderBudget.b("world.fog"), ProfilingStage.POST_WORLD);

         try {
            long timestamp = System.nanoTime();
            float amount = this.eu == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.eu) / 1.0E9F);
            this.eu = timestamp;
            if (!instance.isPaused()) {
               this.fu += amount;
            }

            Vec3 vec3d = HandRenderState.k;
            int clampedViewDistance = instance.options.getEffectiveRenderDistance();
            this.a_recovered2.a(instance, vec3d, clampedViewDistance, timestamp);
            this.a_recovered3.kj = this.fu;
            this.a_recovered3.eh = (Float)this.o.a();
            this.a_recovered3.gf = (Float)this.aa.a();
            this.a_recovered3.fs = (Boolean)this.cw.a();
            this.a_recovered3.gx = clampedViewDistance * 16.0F;
            this.a_recovered3.sz = QjangleHooks.fogColour.x;
            this.a_recovered3.fg = QjangleHooks.fogColour.y;
            this.a_recovered3.qp = QjangleHooks.fogColour.z;
            this.bg(instance);
            int topY = instance.level.getHeight(Types.MOTION_BLOCKING, (int)Math.floor(vec3d.x), (int)Math.floor(vec3d.z));
            this.a_recovered3.jr = (float)Math.max(-60.0, Math.min(-2.0, topY - vec3d.y - 6.0));
            this.a_recovered3.tf = this.a_recovered2.f(vec3d);
            this.a_recovered3.bi = this.a_recovered2.d(vec3d);
            this.a_recovered3.cf = 72.0F;
            this.a_recovered1.a(this.a_recovered3, this.a_recovered2.b());
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("world.fog", exception);
         } finally {
            RenderBudget.ht();
         }
      }
   }

   private static boolean c(Minecraft client2) {
      if (client2.level == null) {
         return false;
      }

      DimensionType dimension2 = client2.level.dimensionType();
      return dimension2.hasSkyLight() && !dimension2.hasCeiling();
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      HandRenderState.ce();
      HandRenderState.n(this::di);
      this.eu = 0L;
      subscriptions.a(ClientTickChannel.a, client3 -> QjangleHooks.volumeFog = ClientRuntime.a_method249().c("world.fog") && c(client3));
   }

   private void bg(Minecraft client4) {
      double amount2 = client4.level.getDayTime() / 24000.0 - 0.25;
      amount2 -= Math.floor(amount2);
      double amount3 = 0.5 - Math.cos(amount2 * 3.1415926535897936) / 2.0;
      double amount4 = (amount2 * 2.0 + amount3) / 3.0 * 3.1415926535897936 * 2.0;
      this.a_recovered3.sk = (float)(-Math.sin(amount4));
      this.a_recovered3.ub = (float)Math.cos(amount4);
      this.a_recovered3.n = 0.12F;
      this.a_recovered3.sq = Math.max(0.0F, Math.min(1.0F, 1.0F - client4.level.getSkyDarken() / 11.0F));
      float amount5 = Math.max(0.0F, Math.min(1.0F, this.a_recovered3.ub * 3.0F));
      this.a_recovered3.ax = 1.0F;
      this.a_recovered3.tg = 0.55F + 0.41000003F * amount5;
      this.a_recovered3.ib = 0.3F + 0.5799999F * amount5;
   }

   @Override
   protected void ah() {
      QjangleHooks.volumeFog = false;
      HandRenderState.n(null);
      this.a_recovered1.ak();
      this.a_recovered2.gd();
   }

   public FogFeature() {
      super(
         FeatureDescriptor.b("world.fog")
            .a(FeatureCategory.RENDER)
            .a("globe")
            .a(1, 1)
            .c("fog", "volumetric fog", "3d fog", "distant fog", "туман", "объёмный туман", "3d туман", "дымка", "прогрузка чанков", "чанки")
            .a()
      );
      this.a_recovered2 = new FogRevealRenderer();
   }

   public static int af() {
      return ClientRuntime.a_method249().b("world.fog") instanceof FogFeature fogFeature ? fogFeature.a_recovered1.qm : 0;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.o = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".density", 0.3F, 2.0F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %")
      );
      this.aa = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".start", 0.3F, 0.9F, 0.62F, 0.02F).a(result2 -> Math.round(result2 * 100.0F) + " %")
      );
      this.cw = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".reveal", true));
   }

   public static int[] a() {
      return ClientRuntime.a_method249().b("world.fog") instanceof FogFeature fogFeature2 ? fogFeature2.a_recovered2.c() : new int[]{0, 0};
   }
}
