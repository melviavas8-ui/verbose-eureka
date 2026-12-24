package uwukozhurok.daamky.weather;

import net.minecraft.client.Minecraft;
import org.joml.Vector4f;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.policy.PolicyCapability;
import uwukozhurok.daamky.player.HandRenderState;

public final class SkyFeature extends Feature {
   private final WeatherRenderer a_recovered1 = new WeatherRenderer("world.sky");
   private boolean as;
   public static final String fd = "world.sky";
   private final QjangleHooks.Weather a_recovered2;
   private float qr;
   private final WeatherTextures a_recovered3;
   private SettingTypes.EnumSetting ao;
   private long d;
   private SettingTypes.FloatSetting m;
   private final WeatherRenderer.Entry b_recovered1 = new WeatherRenderer.Entry();
   private final WeatherSurface b_recovered2;

   private void fx() {
      Minecraft instance = Minecraft.getInstance();
      if (instance.level != null && WeatherFeature.bi()) {
         long timestamp = System.nanoTime();
         float amount = this.d == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.d) / 1.0E9F);
         this.d = timestamp;
         if (!instance.isPaused()) {
            this.qr += amount;
         }

         RenderBudget.a(RenderBudget.b("world.sky"), ProfilingStage.POST_WORLD);

         try {
            this.b_recovered1.re = this.qr;
            this.b_recovered1.fc = 0.0F;
            this.b_recovered1.gs = 0.0F;
            this.b_recovered1.rb = 0.0F;
            this.b_recovered1.pv = 0.0F;
            this.b_recovered1.ko = 0.0F;
            this.b_recovered1.js = 0.0F;
            this.b_recovered1.ri = ((SkyFeature.Mode)this.ao.a()).mn;
            this.b_recovered1.hk = (Float)this.m.a();
            WeatherFeature.a(instance, this.b_recovered1);
            this.b_recovered1.ob = WeatherFeature.a_method92(instance, HandRenderState.k);
            this.b_recovered1.ct = 0.0F;
            this.b_recovered1.bs = 0.0F;
            this.b_recovered1.fs = 0.0F;
            this.a_recovered1.a(this.a_recovered3, this.b_recovered1, this.b_recovered2);
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("world.sky", exception);
         } finally {
            RenderBudget.ht();
         }
      }
   }

   private static float[] a(float[] values, float amount2) {
      return new float[]{values[0] * amount2, values[1] * amount2, values[2] * amount2};
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      HandRenderState.ce();
      this.d = 0L;
      if (!WeatherFeature.dz()) {
         this.dn();
      }
   }

   private void dn() {
      QjangleHooks.weather = this.a_recovered2;
      HandRenderState.g(this::fx);
      this.as = true;
   }

   private void fp() {
      if (this.as && QjangleHooks.weather == this.a_recovered2) {
         QjangleHooks.weather = null;
         HandRenderState.g(null);
      }

      this.as = false;
   }

   public static boolean cj() {
      SkyFeature skyFeature = a();
      return skyFeature != null && skyFeature.as && QjangleHooks.weather == skyFeature.a_recovered2;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ao = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", SkyFeature.Mode.class, SkyFeature.Mode.IRIDESCENT));
      this.m = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".haze", 0.0F, 1.0F, 0.3F, 0.05F).a(result -> Math.round(result * 100.0F) + " %"));
   }

   public static int n() {
      SkyFeature skyFeature2 = a();
      return skyFeature2 == null ? 0 : skyFeature2.a_recovered1.dz;
   }

   @Override
   protected void ah() {
      this.fp();
      this.a_recovered1.ec();
   }

   static void eg() {
      SkyFeature skyFeature3 = a();
      if (skyFeature3 != null && ClientRuntime.a_method249().c("world.sky")) {
         skyFeature3.dn();
      }
   }

   private static SkyFeature a() {
      return ClientRuntime.a_method249().b("world.sky") instanceof SkyFeature skyFeature4 ? skyFeature4 : null;
   }

   static int v() {
      SkyFeature skyFeature5 = a();
      return skyFeature5 != null && ClientRuntime.a_method249().c("world.sky") && WeatherFeature.bi() ? ((SkyFeature.Mode)skyFeature5.ao.a()).mn : 0;
   }

   public SkyFeature() {
      super(
         FeatureDescriptor.b("world.sky")
            .a(FeatureCategory.RENDER)
            .a("moon")
            .a(0, 1)
            .a(new PolicyCapability[]{PolicyCapability.WORLD_CLIENT})
            .c("sky", "skybox", "небо", "небеса", "перелив", "опал", "голограмма", "пастель", "закат", "звёзды", "космос", "сияние", "синтвейв")
            .a()
      );
      this.a_recovered3 = new WeatherTextures();
      this.b_recovered2 = new WeatherSurface();
      this.a_recovered2 = new QjangleHooks.Weather() {
         @Override
         public float thunder(float amount3) {
            return amount3;
         }

         @Override
         public void fog(Vector4f vector4f) {
            SkyFeature.this.b_recovered1.fq = vector4f.x;
            SkyFeature.this.b_recovered1.qm = vector4f.y;
            SkyFeature.this.b_recovered1.es = vector4f.z;
            if (WeatherFeature.bi()) {
               float[] values2 = WeatherFeature.a(((SkyFeature.Mode)SkyFeature.this.ao.a()).mn, SkyFeature.this.b_recovered1, SkyFeature.this.qr);
               vector4f.set(values2[0], values2[1], values2[2], vector4f.w);
            }
         }

         @Override
         public float rain(float amount4) {
            return amount4;
         }

         @Override
         public boolean coversFootDust(double amount5, double amount6, double amount7) {
            return false;
         }

         @Override
         public boolean ownClouds() {
            return WeatherFeature.bi();
         }

         @Override
         public boolean ownPrecipitation() {
            return false;
         }
      };
   }

   static float[] a(int value, float amount8, float amount9) {
      float amount10 = Math.max(0.0F, Math.min(1.0F, (amount8 + 0.1F) / 0.35F));
      float amount11 = amount10 * amount10 * (3.0F - 2.0F * amount10);

      return switch (value) {
         case 13 -> new float[]{0.15999998F, 0.12F, 0.3F};
         case 14 -> a(new float[]{0.7F, 0.7200001F, 0.8F}, 0.45F + 0.55F * amount11);
         case 15 -> a(new float[]{0.8F, 0.82000005F, 0.9F}, 0.4F + 0.6F * amount11);
         case 16 -> {
            double amount12 = amount9 * 0.02;
            double amount13 = 6.283185307179585;
            yield a(
               new float[]{
                  (float)(0.6999999999999998 + 0.25 * Math.cos(amount13 * (amount12 + 0.35000000000000003))),
                  (float)(0.6999999999999998 + 0.25 * Math.cos(amount13 * (amount12 + 0.6000000000000001))),
                  (float)(0.6999999999999998 + 0.25 * Math.cos(amount13 * (amount12 + 0.8499999999999999)))
               },
               0.45F + 0.55F * amount11
            );
         }
         default -> null;
      };
   }

   public enum Mode {
      IRIDESCENT(13),
      OPAL(14),
      HOLO(15),
      PASTEL(16),
      DAY(2),
      CLOUDS(3),
      SUNSET(4),
      STARRY(5),
      AURORA(6),
      SPACE(7),
      RETRO(8),
      ECLIPSE(10),
      BLOOD_MOON(11),
      GLOW(12);

      final int mn;

      Mode(int value2) {
         this.mn = value2;
      }

      public int z() {
         return this.mn;
      }
   }
}
