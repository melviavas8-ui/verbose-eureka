package ru.morevisuals.weather;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.biome.Biome.Precipitation;
import net.minecraft.world.dimension.DimensionType;
import org.joml.Quaternionf;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.ClientSettings;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.render.world.EffectRenderContext;
import ru.morevisuals.render.world.LightCache;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;
import ru.morevisuals.policy.PolicyCapability;
import ru.morevisuals.player.HandRenderState;

public final class WeatherFeature extends Feature {
   public static final String fq = "world.weather";
   public static volatile boolean gt;
   private static boolean ef;
   private SettingTypes.EnumSetting a_recovered1;
   private SettingTypes.FloatSetting v;
   private float an;
   private float pk;
   private SettingTypes.BooleanSetting z;
   private long cn;
   private final WeatherTextures c_recovered1;
   private float kr;
   private WeatherParticleKind[] c_recovered2;
   private float fr;
   private int ui;
   private final WeatherRenderer b_recovered1;
   private final WeatherParticles a_recovered2;
   private float dn;
   private WeatherTextures b_recovered2;
   private int gh;
   private final WeatherSurface a_recovered3 = new WeatherSurface();
   private SettingTypes.FloatSetting as;
   private int[] ba;
   private final WeatherRenderer.Entry a_recovered4 = new WeatherRenderer.Entry();
   private int jz;
   private SettingTypes.BooleanSetting cu;
   private SettingTypes.FloatSetting ah;
   private SettingTypes.BooleanSetting be;
   private float sc;

   public static boolean dz() {
      return ClientRuntime.a_method249().c("world.weather");
   }

   public WeatherFeature() {
      super(
         FeatureDescriptor.b("world.weather")
            .a(FeatureCategory.WORLD)
            .a("globe")
            .a(1, 1)
            .a(new PolicyCapability[]{PolicyCapability.WORLD_CLIENT})
            .c("weather", "погода", "дождь", "гроза", "ад", "пекло", "сакура", "звездопад", "затмение", "кровавая луна", "биолюминесценция")
            .a()
      );
      this.c_recovered1 = new WeatherTextures();
      this.b_recovered2 = new WeatherTextures();
      this.c_recovered2 = new WeatherParticleKind[0];
      this.ba = new int[0];
      this.a_recovered2 = new WeatherParticles();
      this.b_recovered1 = new WeatherRenderer("world.weather");
      this.ui = 120;
      this.gh = -1;
      this.sc = 99.0F;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.a_recovered1 = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".mode", WeatherPreset.class, WeatherPreset.SERVER));
      this.v = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".haze", 0.0F, 1.0F, 0.6F, 0.05F).a(result -> Math.round(result * 100.0F) + " %"));
      this.be = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".drops", true));
      this.ah = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".density", 0.25F, 1.5F, 1.0F, 0.05F).a(result2 -> Math.round(result2 * 100.0F) + " %")
      );
      this.as = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".wind", 0.0F, 2.0F, 1.0F, 0.05F).a(result3 -> Math.round(result3 * 100.0F) + " %"));
      this.cu = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".ground", true));
      this.z = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".lightning", true));
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      HandRenderState.ce();
      MvHooks.weather = new MvHooks.Weather() {
         @Override
         public boolean ownClouds() {
            return WeatherFeature.this.bg() >= 1 || WeatherFeature.this.c_recovered1.br[36] > 0.8F && WeatherFeature.bi();
         }

         @Override
         public boolean coversFootDust(double amount, double amount2, double amount3) {
            return false;
         }

         @Override
         public float rain(float amount4) {
            return WeatherFeature.this.a_recovered1.a() == WeatherPreset.SERVER ? amount4 : Math.max(0.0F, Math.min(1.0F, WeatherFeature.this.c_recovered1.br[34]));
         }

         @Override
         public boolean ownPrecipitation() {
            return true;
         }

         @Override
         public float thunder(float amount5) {
            return WeatherFeature.this.a_recovered1.a() == WeatherPreset.SERVER ? amount5 : Math.max(0.0F, Math.min(1.0F, WeatherFeature.this.c_recovered1.br[35]));
         }

         @Override
         public void fog(Vector4f vector4f) {
            WeatherFeature.this.a_recovered4.fq = vector4f.x;
            WeatherFeature.this.a_recovered4.qm = vector4f.y;
            WeatherFeature.this.a_recovered4.es = vector4f.z;
            float[] values = WeatherFeature.this.c();
            if (values != null) {
               vector4f.set(values[0], values[1], values[2], vector4f.w);
            }
         }
      };
      HandRenderState.g(this::il);
      EffectRenderContext.cc();
      EffectRenderContext.bu = true;
      subscriptions.a(ClientTickChannel.a, this::au);
      if (!ef) {
         ef = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext -> {
            if (ClientRuntime.a_method249().b("world.weather") instanceof WeatherFeature weatherFeature && ClientRuntime.a_method249().c("world.weather")) {
               weatherFeature.o(worldRenderContext);
            }
         });
      }
   }

   @Override
   protected void ah() {
      MvHooks.weather = null;
      EffectRenderContext.bu = false;
      HandRenderState.g(null);
      this.a_recovered2.bs();
      this.a_recovered3.hf();
      this.b_recovered1.ec();
      SkyFeature.eg();
   }

   int bg() {
      if (!bi()) {
         return 0;
      }

      if (this.b_recovered2.hs != 0) {
         return this.b_recovered2.hs;
      }

      int value2 = SkyFeature.v();
      return value2 > 0 ? value2 : 1;
   }

   public static int u() {
      WeatherFeature weatherFeature2 = a();
      return weatherFeature2 != null && dz() ? weatherFeature2.bg() : 0;
   }

   static boolean bi() {
      MinecraftClient instance = MinecraftClient.getInstance();
      if (instance.world == null) {
         return false;
      }

      DimensionType dimension2 = instance.world.getDimension();
      return dimension2.hasSkyLight() && !dimension2.hasCeiling();
   }

   private float @Nullable [] c() {
      int value3 = this.bg();
      float[] values2 = this.c_recovered1.br;
      float amount6 = values2[3];
      if (value3 < 1 && amount6 < 0.01F) {
         return null;
      }

      float[] values3 = a(value3, this.a_recovered4, this.dn);
      float amount7 = values3[0];
      float amount8 = values3[1];
      float amount9 = values3[2];
      float amount10 = value3 <= 1 ? amount6 : amount6 * values2[36];
      float amount11 = Math.max(j(0.02F, 0.85F, this.a_recovered4.or), values2[58]);
      float amount12 = f(0.08499999F, 1.0F, amount11);
      float amount13 = f(0.1F, 1.0F, amount11);
      float amount14 = f(0.15999998F, 1.0F, amount11);
      amount7 = f(amount7, values2[4] * amount12, amount10);
      amount8 = f(amount8, values2[5] * amount13, amount10);
      amount9 = f(amount9, values2[6] * amount14, amount10);
      float amount15 = values2[57];
      if (amount15 > 0.001F) {
         amount7 = f(amount7, 0.42F, amount15);
         amount8 = f(amount8, 0.08F, amount15);
         amount9 = f(amount9, 0.03F, amount15);
      }

      float amount16 = Math.min(1.0F, values2[11] * 70.0F);
      return new float[]{f(amount7, values2[8] * amount12, amount16), f(amount8, values2[9] * amount13, amount16), f(amount9, values2[10] * amount14, amount16)};
   }

   static float[] a(int value4, WeatherRenderer.Entry entry, float amount17) {
      float amount18 = entry.fq;
      float amount19 = entry.qm;
      float amount20 = entry.es;
      switch (value4) {
         case 1:
         case 2:
         case 3:
            float amount21 = entry.pl;
            float amount22 = j(-0.10000001F, 0.25F, amount21);
            float amount23 = (float)Math.exp(-(amount21 * 4.5F) * (amount21 * 4.5F));
            amount18 = f(0.025000002F, 0.6F, amount22);
            amount19 = f(0.034999996F, 0.75F, amount22);
            amount20 = f(0.07500001F, 0.95F, amount22);
            float amount24 = amount23 * 0.43000004F;
            amount18 = f(amount18, 1.0F, amount24) * 0.92F;
            amount19 = f(amount19, 0.45F, amount24) * 0.92F;
            amount20 = f(amount20, 0.18F, amount24) * 0.92F;
            break;
         case 4:
            amount18 = 0.95F;
            amount19 = 0.55F;
            amount20 = 0.38000003F;
            break;
         case 5:
         case 6:
            amount18 = 0.03F;
            amount19 = 0.040000003F;
            amount20 = 0.08F;
            break;
         case 7:
            amount18 = 0.040000003F;
            amount19 = 0.025000002F;
            amount20 = 0.08F;
            break;
         case 8:
            amount18 = 0.75F;
            amount19 = 0.3F;
            amount20 = 0.45F;
            break;
         case 9:
            amount18 = 0.03F;
            amount19 = 0.25F;
            amount20 = 0.33000004F;
            break;
         case 10:
            amount18 = 0.5F;
            amount19 = 0.22999999F;
            amount20 = 0.10999999F;
            break;
         case 11:
            amount18 = 0.32000002F;
            amount19 = 0.03F;
            amount20 = 0.025000002F;
            break;
         case 12:
            amount18 = 0.02F;
            amount19 = 0.15999998F;
            amount20 = 0.2F;
            break;
         default:
            float[] values4 = SkyFeature.a(value4, entry.pl, amount17);
            if (values4 != null) {
               return values4;
            }
      }

      return new float[]{amount18, amount19, amount20};
   }

   private static float f(float amount25, float amount26, float amount27) {
      return amount25 + (amount26 - amount25) * amount27;
   }

   private static float j(float amount28, float amount29, float amount30) {
      float amount31 = Math.max(0.0F, Math.min(1.0F, (amount30 - amount28) / (amount29 - amount28)));
      return amount31 * amount31 * (3.0F - 2.0F * amount31);
   }

   static WeatherFeature a() {
      return ClientRuntime.a_method249().b("world.weather") instanceof WeatherFeature weatherFeature3 ? weatherFeature3 : null;
   }

   private void at(MinecraftClient client2) {
      WeatherPreset weatherPreset = bi() ? (WeatherPreset)this.a_recovered1.a() : WeatherPreset.CLEAR;
      float amount32 = bi() ? 1.0F : 0.0F;
      boolean enabled = false;
      if (weatherPreset == WeatherPreset.SERVER) {
         ClientWorld world2 = client2.world;
         float amount33 = world2 == null ? 0.0F : world2.getRainGradient(1.0F);
         float amount34 = world2 == null ? 0.0F : world2.getThunderGradient(1.0F);
         weatherPreset = WeatherPreset.CLEAR;
         if (world2 != null && amount33 > 0.05F) {
            BlockPos blockPos = BlockPos.ofFloored(HandRenderState.k);
            Precipitation precipitation = world2.getBiome(blockPos).value().getPrecipitation(blockPos, world2.getSeaLevel());
            if (precipitation == Precipitation.SNOW) {
               enabled = true;
            } else if (precipitation == Precipitation.RAIN) {
               weatherPreset = amount34 > 0.5F ? WeatherPreset.THUNDER : WeatherPreset.RAIN;
            }

            amount32 = amount33;
         }
      }

      WeatherPreset.Data data = enabled ? WeatherPreset.b() : weatherPreset.a_method84();
      this.b_recovered2 = new WeatherTextures();
      this.b_recovered2.a(data.look(), amount32);
      this.b_recovered2.hs = data.look().hs;
      if (!(Boolean)this.cu.a()) {
         this.b_recovered2.br[7] = 0.0F;
      }

      this.c_recovered2 = data.species();
      this.ba = new int[data.counts().length];

      for (int index = 0; index < this.ba.length; index++) {
         this.ba[index] = Math.round(data.counts()[index] * (Float)this.ah.a() * amount32 * (gt ? 0.5F : 1.0F));
      }
   }

   private void au(MinecraftClient client3) {
      if (client3.world != null) {
         this.at(client3);
         Vec3d vec3d = HandRenderState.k;
         if (this.b_recovered2.br[7] > 0.01F) {
            this.a_recovered3.a(client3.world, vec3d);
         }

         this.a_method91(client3, vec3d);
         this.b(client3, vec3d);
      }
   }

   private void il() {
      try {
         this.im();
      } finally {
         MinecraftClient instance2 = MinecraftClient.getInstance();
         if (instance2.world != null) {
            Vec3d vec3d2 = HandRenderState.k;
            Quaternionf rotation = instance2.gameRenderer.getCamera().getRotation();
            RenderBudget.a(RenderBudget.b("world.weather"), ProfilingStage.POST_WORLD);

            try {
               EffectRenderContext.a(HandRenderState.d, data2 -> {
                  this.a_recovered2.a(data2.pose(), data2.buffers(), vec3d2, rotation, this.kr, this.pk, 1.0F);
                  LightCache.a(data2.pose(), data2.buffers(), vec3d2, rotation);
               });
            } catch (RuntimeException exception) {
               ClientRuntime.a_method249().a("world.weather", exception);
            } finally {
               RenderBudget.ht();
            }
         }
      }
   }

   private void b(MinecraftClient client4, Vec3d vec3d3) {
      if (this.a(WeatherParticleKind.RAIN) && !(this.b_recovered2.br[34] < 0.15F) && --this.jz <= 0) {
         ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
         this.jz = 4 + threadLocalRandom.nextInt(5);
         double amount35 = vec3d3.x + threadLocalRandom.nextInt(17) - 8.0;
         double amount36 = vec3d3.z + threadLocalRandom.nextInt(17) - 8.0;
         int topY = client4.world.getTopY(Type.MOTION_BLOCKING, (int)Math.floor(amount35), (int)Math.floor(amount36));
         boolean enabled2 = topY > vec3d3.y + 1.0;
         float amount37 = this.b_recovered2.br[34] * (0.6F + 0.4F * this.b_recovered2.br[35]);
         client4.world
            .playSoundClient(
               amount35,
               topY,
               amount36,
               enabled2 ? SoundEvents.WEATHER_RAIN_ABOVE : SoundEvents.WEATHER_RAIN,
               SoundCategory.WEATHER,
               (enabled2 ? 0.1F : 0.2F) * amount37,
               enabled2 ? 0.5F : 1.0F,
               false
            );
      }
   }

   public static int ad() {
      WeatherFeature weatherFeature4 = a();
      return weatherFeature4 == null ? 0 : weatherFeature4.b_recovered1.dz;
   }

   private void ac(MinecraftClient client5) {
      a(client5, this.a_recovered4);
   }

   public static void fv() {
      WeatherFeature weatherFeature5 = a();
      if (weatherFeature5 != null) {
         weatherFeature5.x(MinecraftClient.getInstance());
      }
   }

   private float bf_method89() {
      float amount38 = this.sc;
      if (amount38 > 0.6F) {
         return 0.0F;
      }

      float amount39 = amount38 < 0.12F ? 1.0F - amount38 / 0.12F : 0.0F;
      float amount40 = amount38 > 0.2F && amount38 < 0.42F ? 0.75F * (1.0F - (amount38 - 0.2F) / 0.21999998F) : 0.0F;
      return Math.max(amount39, amount40);
   }

   private void o(WorldRenderContext worldRenderContext2) {
      MinecraftClient instance3 = MinecraftClient.getInstance();
      if (instance3.world != null) {
         RenderBudget.a(RenderBudget.b("world.weather"), ProfilingStage.WORLD);

         try {
            long timestamp = System.nanoTime();
            float amount41 = this.cn == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.cn) / 1.0E9F);
            this.cn = timestamp;
            if (instance3.isPaused()) {
               amount41 = 0.0F;
            }

            this.dn += amount41;
            this.sc += amount41;
            this.c_recovered1.a(this.b_recovered2, 1.0F - (float)Math.exp(-amount41 / 1.6F));
            float amount42 = this.c_recovered1.br[14] * (Float)this.as.a();
            float amount43 = this.c_recovered1.br[15]
               * (Float)this.as.a()
               * (float)(0.5 + 0.5 * Math.sin(this.dn * 0.6999999999999998) * Math.sin(this.dn * 0.23000000000000004 + 1.3000000000000003));
            double amount44 = this.dn * 0.02 + 0.6000000000000001;
            this.kr = (float)Math.cos(amount44) * (amount42 + amount43);
            this.pk = (float)Math.sin(amount44) * (amount42 + amount43);
            Vec3d vec3d4 = worldRenderContext2.worldState().cameraRenderState.pos;
            this.ac(instance3);
            this.a_recovered2.a(instance3.world, vec3d4, this.c_recovered2, this.ba, this.kr, this.pk, amount41);
            this.a_recovered2.am = Math.max(a_method92(instance3, vec3d4), this.c_recovered1.br[58]);
         } finally {
            RenderBudget.ht();
         }
      }
   }

   static int d(int value5, float amount45) {
      int value6 = Math.round((value5 >> 16 & 0xFF) * amount45);
      int value7 = Math.round((value5 >> 8 & 0xFF) * amount45);
      int value8 = Math.round((value5 & 0xFF) * amount45);
      return value6 << 16 | value7 << 8 | value8;
   }

   private void im() {
      float amount46 = this.bf_method89();
      int value9 = this.bg();
      if (this.c_recovered1.g() || !(amount46 <= 0.0F) || value9 >= 1 || !((Float)this.v.a() <= 0.0F)) {
         MinecraftClient instance4 = MinecraftClient.getInstance();
         RenderBudget.a(RenderBudget.b("world.weather"), ProfilingStage.POST_WORLD);

         try {
            this.a_recovered4.re = this.dn;
            this.a_recovered4.fc = this.kr;
            this.a_recovered4.gs = this.pk;
            this.a_recovered4.rb = ClientSettings.r(amount46);
            this.a_recovered4.pv = amount46;
            this.a_recovered4.ie = this.an;
            this.a_recovered4.mo = this.fr;
            this.a_recovered4.ko = 0.0F;
            this.a_recovered4.js = 0.0F;
            this.a_recovered4.ri = value9;
            this.a_recovered4.hk = (Float)this.v.a();
            this.ac(instance4);
            this.a_recovered4.ob = a_method92(instance4, HandRenderState.k);
            boolean enabled3 = this.a(WeatherParticleKind.RAIN) || this.a(WeatherParticleKind.ACID);
            this.a_recovered4.ct = enabled3 ? (this.c_recovered1.br[34] > 0.0F ? Math.max(0.5F, this.c_recovered1.br[34]) : 0.7F) : 0.0F;
            float amount47 = 0.0F;
            if ((Boolean)this.be.a() && enabled3 && instance4.world != null) {
               Vec3d vec3d5 = HandRenderState.k;
               int topY2 = instance4.world.getTopY(Type.MOTION_BLOCKING, (int)Math.floor(vec3d5.x), (int)Math.floor(vec3d5.z));
               if (vec3d5.y >= topY2) {
                  amount47 = 1.0F;
               }
            }

            this.a_recovered4.bs = this.a_recovered4.bs + (amount47 - this.a_recovered4.bs) * 0.03F;
            if (gt) {
               this.a_recovered4.bs = 0.0F;
               this.a_recovered4.ct = 0.0F;
            }

            float amount48 = this.c_recovered1.br[11] * 22.0F + this.c_recovered1.br[34] * 0.25F + (this.a(WeatherParticleKind.SNOW) ? 0.15F : 0.0F);
            this.a_recovered4.fs = gt ? 0.0F : Math.min(0.85F, (Float)this.v.a() * 0.45F + amount48);
            this.b_recovered1.a(this.c_recovered1, this.a_recovered4, this.a_recovered3);
         } catch (RuntimeException exception2) {
            ClientRuntime.a_method249().a("world.weather", exception2);
         } finally {
            RenderBudget.ht();
         }
      }
   }

   public static int bf_method90() {
      WeatherFeature weatherFeature6 = a();
      return weatherFeature6 == null ? 0 : weatherFeature6.a_recovered2.be();
   }

   public static void aw() {
      WeatherFeature weatherFeature7 = a();
      if (weatherFeature7 != null) {
         weatherFeature7.c_recovered1.a(weatherFeature7.b_recovered2, 1.0F);
      }
   }

   public static float @Nullable [] b() {
      WeatherFeature weatherFeature8 = a();
      return weatherFeature8 != null && dz() ? new float[]{weatherFeature8.kr, weatherFeature8.pk} : null;
   }

   public static float ay() {
      WeatherFeature weatherFeature9 = a();
      return weatherFeature9 == null ? 0.0F : weatherFeature9.a_recovered4.pl;
   }

   static void a(MinecraftClient client6, WeatherRenderer.Entry entry2) {
      if (client6.world != null) {
         double amount49 = client6.world.getTimeOfDay() / 24000.0 - 0.25;
         amount49 -= Math.floor(amount49);
         double amount50 = 0.5 - Math.cos(amount49 * 3.1415926535897936) / 2.0;
         double amount51 = (amount49 * 2.0 + amount50) / 3.0 * 3.1415926535897936 * 2.0;
         entry2.ip = (float)(-Math.sin(amount51));
         entry2.pl = (float)Math.cos(amount51);
         entry2.oq = 0.12F;
         entry2.or = Math.max(0.0F, Math.min(1.0F, 1.0F - client6.world.getAmbientDarkness() / 11.0F));
      }
   }

   private void x(MinecraftClient client7) {
      ThreadLocalRandom threadLocalRandom2 = ThreadLocalRandom.current();
      this.ui = 100 + threadLocalRandom2.nextInt(260);
      this.sc = 0.0F;
      this.an = (float)(threadLocalRandom2.nextDouble() * 3.1415926535897936 * 2.0);
      this.fr = threadLocalRandom2.nextFloat() * 100.0F;
      this.gh = 8 + threadLocalRandom2.nextInt(30);
      if (client7.world != null && !ClientSettings.em) {
         client7.world.setLightningTicksLeft(2);
      }
   }

   private boolean a(WeatherParticleKind... values5) {
      for (WeatherParticleKind weatherParticleKind : this.c_recovered2) {
         for (WeatherParticleKind weatherParticleKind2 : values5) {
            if (weatherParticleKind == weatherParticleKind2) {
               return true;
            }
         }
      }

      return false;
   }

   private void a_method91(MinecraftClient client8, Vec3d vec3d6) {
      if (this.gh > 0 && --this.gh == 0) {
         float amount52 = 0.75F + ThreadLocalRandom.current().nextFloat() * 0.2F;
         client8.world
            .playSoundClient(
               vec3d6.x + Math.sin(this.an) * 30.0,
               vec3d6.y + 20.0,
               vec3d6.z + Math.cos(this.an) * 30.0,
               SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
               SoundCategory.WEATHER,
               2.5F,
               amount52,
               false
            );
      }

      if (!(this.b_recovered2.br[35] < 0.5F) && (Boolean)this.z.a()) {
         if (--this.ui <= 0) {
            if (!ClientSettings.d()) {
               this.ui = 20;
            } else {
               this.x(client8);
            }
         }
      }
   }

   static float a_method92(MinecraftClient client9, Vec3d vec3d7) {
      if (client9.world == null) {
         return 1.0F;
      }

      BlockPos blockPos2 = BlockPos.ofFloored(vec3d7);
      float amount53 = Math.max(0.0F, Math.min(1.0F, 1.0F - client9.world.getAmbientDarkness() / 11.0F));
      float amount54 = client9.world.getLightLevel(LightType.SKY, blockPos2) / 15.0F;
      float amount55 = client9.world.getLightLevel(LightType.BLOCK, blockPos2) / 15.0F;
      return Math.max(0.12F, Math.max(amount54 * (0.18F + 0.82000005F * amount53), amount55 * 0.9F));
   }
}
