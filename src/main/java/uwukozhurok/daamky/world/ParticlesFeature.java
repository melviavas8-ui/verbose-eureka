package uwukozhurok.daamky.world;

import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.ClientTickChannel;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.render.world.LightCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public final class ParticlesFeature extends Feature {
   private final RandomSource a = RandomSource.create();
   private final float[] az = new float[3];
   private SettingTypes.BooleanSetting bx;
   private SettingTypes.BooleanSetting ax;
   private SettingTypes.BooleanSetting ae;
   public static final String ad = "world.particles";
   private SettingTypes.FloatSetting k;

   @Override
   protected void a(ConfigManager configManager) {
      this.ae = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".fireflies", true));
      this.bx = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".snow", false));
      this.ax = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".pollen", true));
      this.k = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".density", 0.0F, 2.0F, 1.0F, 0.1F).a(result -> Math.round(result * 100.0F) + " %")
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      subscriptions.a(ClientTickChannel.a, client2 -> {
         RenderBudget.a(RenderBudget.b("world.particles"), ProfilingStage.TICK);

         try {
            this.bc(client2);
         } catch (RuntimeException exception) {
            ClientRuntime.a_method249().a("world.particles", exception);
         } finally {
            RenderBudget.ht();
         }
      });
   }

   public ParticlesFeature() {
      super(
         FeatureDescriptor.b("world.particles")
            .a(FeatureCategory.RENDER)
            .a("sparkles")
            .a(1, 1)
            .c("world particles", "ambient particles", "fireflies", "snow", "частицы", "светлячки", "снег")
            .a()
      );
   }

   private void a(ClientLevel world2, LocalPlayer player2, int value, float amount, ParticlesFeature.Mode mode, int value2) {
      this.az[value] = this.az[value] + amount;
      int value3 = (int)this.az[value];
      this.az[value] = this.az[value] - value3;

      for (int index = 0; index < value3; index++) {
         double amount2 = player2.getX() + (this.a.nextDouble() * 2.0 - 1.0) * value2;
         double amount3 = player2.getZ() + (this.a.nextDouble() * 2.0 - 1.0) * value2;
         int topY = world2.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(amount2), (int)Math.floor(amount3));
         if (mode == ParticlesFeature.Mode.SNOW) {
            double amount4 = player2.getY() + 2.0 + this.a.nextDouble() * 10.0;
            if (!(amount4 < topY)) {
               LightCache.a(
                  2,
                  amount2,
                  amount4,
                  amount3,
                  0.14999999999999997 + this.a.nextDouble() * 0.10000000000000002,
                  -0.39999999999999997,
                  0.05000000000000001,
                  0.054999996F + this.a.nextFloat() * 0.040000003F,
                  5.0F + this.a.nextFloat() * 2.0F,
                  15660799,
                  0.6F,
                  0.25F,
                  20
               );
            }
         } else if (!(Math.abs(topY - player2.getY()) > 10.0)) {
            BlockState blockState = world2.getBlockState(new BlockPos((int)Math.floor(amount2), topY - 1, (int)Math.floor(amount3)));
            if (blockState.is(BlockTags.DIRT) || blockState.is(BlockTags.LEAVES)) {
               double amount5 = topY + 0.30000000000000004 + this.a.nextDouble() * 2.1999999999999997;
               if (mode == ParticlesFeature.Mode.FIREFLY) {
                  LightCache.a(
                     0,
                     amount2,
                     amount5,
                     amount3,
                     (this.a.nextDouble() - 0.5) * 0.30000000000000004,
                     (this.a.nextDouble() - 0.5) * 0.14999999999999997,
                     (this.a.nextDouble() - 0.5) * 0.30000000000000004,
                     0.06999999F + this.a.nextFloat() * 0.03F,
                     3.5F + this.a.nextFloat() * 2.5F,
                     this.a.nextBoolean() ? 14090094 : 16769658,
                     0.0F,
                     0.4F,
                     22
                  );
               } else {
                  LightCache.a(0, amount2, amount5, amount3, 0.10000000000000002, 0.02, 0.05000000000000001, 0.027999999F, 5.0F, 16774098, -0.020000001F, 0.5F, 20);
               }
            }
         }
      }
   }

   private void bc(Minecraft client3) {
      ClientLevel world3 = client3.level;
      LocalPlayer player3 = client3.player;
      if (world3 != null && player3 != null && !client3.isPaused()) {
         ParticleStatus value4 = client3.options.particles().get();
         if (value4 != ParticleStatus.MINIMAL) {
            float amount6 = (Float)this.k.a() * (value4 == ParticleStatus.DECREASED ? 0.5F : 1.0F);
            long time = Math.floorMod(world3.getDayTime(), 24000L);
            boolean enabled = time > 12800L && time < 23200L;
            boolean enabled2 = world3.isRaining();
            if ((Boolean)this.ae.a() && enabled && !enabled2) {
               this.a(world3, player3, 0, 0.5F * amount6, ParticlesFeature.Mode.FIREFLY, 12);
            }

            if ((Boolean)this.ax.a() && !enabled && !enabled2) {
               this.a(world3, player3, 1, 0.3F * amount6, ParticlesFeature.Mode.POLLEN, 10);
            }

            if ((Boolean)this.bx.a()) {
               this.a(world3, player3, 2, 3.0F * amount6, ParticlesFeature.Mode.SNOW, 14);
            }
         }
      }
   }

   private enum Mode {
      FIREFLY,
      POLLEN,
      SNOW;
   }
}
