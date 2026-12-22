package ru.morevisuals.performance;

import it.unimi.dsi.fastutil.objects.Reference2BooleanOpenHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CampfireBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.LecternBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.client.render.entity.feature.DolphinHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.feature.FoxHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.feature.PandaHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.feature.SaddleFeatureRenderer;
import net.minecraft.client.render.entity.feature.ShoulderParrotFeatureRenderer;
import net.minecraft.client.render.entity.feature.StuckObjectsFeatureRenderer;
import net.minecraft.client.render.entity.feature.VillagerHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Leashable;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.decoration.DisplayEntity.RenderState;
import net.minecraft.entity.decoration.DisplayEntity.TextDisplayEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.math.AffineTransformation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3fc;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.ClientTickChannel;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.visibility.VisibilityCache;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.loader.ZakoBridge;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.player.HandRenderState;

public final class OptimizeFeature extends Feature implements MvHooks.Optimize {
   private static final int pe = 0;
   public static final String aa_recovered2 = "system.optimize";
   private boolean ap;
   private SettingTypes.FloatSetting aw;
   private long bf;
   private final VisibilityCache a_recovered1 = new VisibilityCache();
   private SettingTypes.BooleanSetting ca;
   private final Reference2BooleanOpenHashMap a_recovered2;
   private static final long[] m = new long[OptimizeFeature.Mode.values().length];
   private final Reference2BooleanOpenHashMap b_recovered1 = new Reference2BooleanOpenHashMap();
   private SettingTypes.FloatSetting ax;
   private static final int dd = 2;
   private SettingTypes.BooleanSetting af;
   static final String[] g = new String[]{"zakoopt.entity_lod", "zakoopt.player_lod", "zakoopt.display_cull"};
   private SettingTypes.BooleanSetting ah;
   private static final int aa_recovered1 = 3;
   private static final double[][] b_recovered2 = new double[][]{
      null,
      {0.10000000000000002, -0.09999999999999999, 1.6000000000000003},
      {0.6000000000000001, -0.09999999999999999, 1.6000000000000003},
      {0.10000000000000002, -1.0999999999999999, 2.0999999999999996}
   };
   private SettingTypes.BooleanSetting ai;
   private static final int xg = 1;

   public OptimizeFeature() {
      super(
         FeatureDescriptor.b("system.optimize")
            .a(FeatureCategory.SETTINGS)
            .a("gauge")
            .a(0, 0)
            .a(true)
            .c("optimization", "оптимизация", "fps", "фпс", "лаги", "тормозит", "производительность", "буст", "culling")
            .a()
      );
      this.a_recovered2 = new Reference2BooleanOpenHashMap();
      this.bf = Long.MIN_VALUE;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ai = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".walls", true));
      this.af = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".lod", true));
      this.ax = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".mob_distance", 16.0F, 96.0F, 32.0F, 4.0F).a(OptimizeFeature::f));
      this.ax.a((java.util.function.BooleanSupplier)this.af::a);
      this.aw = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".player_distance", 24.0F, 128.0F, 64.0F, 4.0F).a(OptimizeFeature::f));
      this.aw.a((java.util.function.BooleanSupplier)this.af::a);
      this.ca = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".items", true));
      this.ah = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".displays", true));
   }

   @Override
   public void blockChanged(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
      if (blockState != blockState2 && blockState.isOpaqueFullCube() && !blockState2.isOpaqueFullCube()) {
         this.a_recovered1.k();
      }
   }

   public static int au() {
      return ClientRuntime.a_method249().b("system.optimize") instanceof OptimizeFeature optimizeFeature ? optimizeFeature.a_recovered1.mz : 0;
   }

   @Override
   protected void ah() {
      if (MvHooks.optimize == this) {
         MvHooks.optimize = null;
      }

      a(false);
      this.a_recovered1.g();
      this.b_recovered1.clear();
      this.a_recovered2.clear();
   }

   private static String f(float amount) {
      return Math.round(amount) + " " + Translations.y("morevisuals.unit.m");
   }

   private static int a(BlockEntity blockEntity) {
      if (blockEntity instanceof BannerBlockEntity) {
         return 3;
      } else if (blockEntity instanceof SkullBlockEntity) {
         return 2;
      } else {
         return !(blockEntity instanceof SignBlockEntity)
               && !(blockEntity instanceof ChestBlockEntity)
               && !(blockEntity instanceof EnderChestBlockEntity)
               && !(blockEntity instanceof ShulkerBoxBlockEntity)
               && !(blockEntity instanceof DecoratedPotBlockEntity)
               && !(blockEntity instanceof CampfireBlockEntity)
               && !(blockEntity instanceof LecternBlockEntity)
            ? 0
            : 1;
      }
   }

   @Override
   public double displayReach(DisplayEntity displayEntity) {
      if (!(Boolean)this.ah.a()) {
         return 0.0;
      }

      RenderState renderState = displayEntity.getRenderState();
      if (renderState == null) {
         return 0.0;
      }

      AffineTransformation affineTransformation = renderState.transformation().interpolate(1.0F);
      Vector3fc scale = affineTransformation.getScale();
      Vector3fc translation = affineTransformation.getTranslation();
      double amount2 = Math.max(Math.abs(scale.x()), Math.max(Math.abs(scale.y()), Math.abs(scale.z())));
      double amount3 = (displayEntity instanceof TextDisplayEntity ? 6.0 : 2.0) * Math.max(amount2, 0.25) + translation.length();
      if (amount3 > 48.0) {
         return 0.0;
      }

      a_method165(OptimizeFeature.Mode.DISPLAYS);
      return amount3;
   }

   private static boolean b(Object result) {
      return result instanceof CapeFeatureRenderer || result instanceof ShoulderParrotFeatureRenderer || result instanceof StuckObjectsFeatureRenderer;
   }

   @Override
   public boolean plainSkin(double amount4) {
      if (!(Boolean)this.af.a()) {
         return false;
      }

      float amount5 = (Float)this.aw.a();
      boolean enabled = amount4 > amount5 * amount5;
      if (enabled) {
         a_method165(OptimizeFeature.Mode.SKIN);
      }

      return enabled;
   }

   public static int bk() {
      return ClientRuntime.a_method249().b("system.optimize") instanceof OptimizeFeature optimizeFeature2 ? optimizeFeature2.a_recovered1.tk : 0;
   }

   @Override
   public boolean blockEntityHidden(BlockEntity blockEntity2) {
      MinecraftClient instance = MinecraftClient.getInstance();
      Vec3d cameraPos = instance.gameRenderer.getCamera().getCameraPos();
      if (!this.a(instance, cameraPos.x, cameraPos.y, cameraPos.z)) {
         return false;
      }

      int value = a(blockEntity2);
      if (value == 0) {
         return false;
      }

      double[] values2 = b_recovered2[value];
      boolean enabled2 = this.a_recovered1.a(instance.world, HandRenderState.bq, blockEntity2.getPos(), values2[0], values2[1], values2[2], cameraPos.x, cameraPos.y, cameraPos.z);
      if (enabled2) {
         a_method165(OptimizeFeature.Mode.WALLS);
      }

      return enabled2;
   }

   public static boolean e(int value2) {
      return ClientRuntime.a_method249().b("system.optimize") instanceof OptimizeFeature optimizeFeature3 && optimizeFeature3.a_recovered1.g(value2);
   }

   public static long a_method164(OptimizeFeature.Mode mode) {
      return m[mode.ordinal()];
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      HandRenderState.ce();
      MvHooks.optimize = this;
      a(true);
      subscriptions.a(ClientTickChannel.a, client2 -> {
         if (client2.world == null) {
            this.a_recovered1.g();
         }
      });
   }

   @Override
   public boolean layer(Object result2, LivingEntityRenderState livingEntityRenderState) {
      if (!(Boolean)this.af.a()) {
         return true;
      }

      boolean enabled3 = livingEntityRenderState instanceof PlayerEntityRenderState;
      float amount6 = enabled3 ? (Float)this.aw.a() : (Float)this.ax.a();
      if (livingEntityRenderState.squaredDistanceToCamera <= amount6 * amount6) {
         return true;
      }

      Reference2BooleanOpenHashMap reference2BooleanOpenHashMap = enabled3 ? this.a_recovered2 : this.b_recovered1;
      if (reference2BooleanOpenHashMap.size() > 4096) {
         reference2BooleanOpenHashMap.clear();
      }

      boolean enabled4;
      if (reference2BooleanOpenHashMap.containsKey(result2)) {
         enabled4 = reference2BooleanOpenHashMap.getBoolean(result2);
      } else {
         reference2BooleanOpenHashMap.put(result2, enabled4 = enabled3 ? b(result2) : a(result2));
      }

      if (enabled4) {
         a_method165(OptimizeFeature.Mode.LAYERS);
      }

      return !enabled4;
   }

   private static boolean a(Entity entity2, MinecraftClient client3) {
      return entity2 instanceof PlayerLikeEntity
         || entity2 instanceof DisplayEntity
         || entity2 instanceof LightningEntity
         || entity2 instanceof GuardianEntity
         || entity2 instanceof EndCrystalEntity
         || entity2.isGlowing()
         || entity2.hasCustomName()
         || entity2 == client3.getCameraEntity()
         || entity2 instanceof Leashable leashable && leashable.isLeashed();
   }

   private static boolean a(Object result3) {
      return result3 instanceof ArmorFeatureRenderer
         || result3 instanceof HeldItemFeatureRenderer
         || result3 instanceof HeadFeatureRenderer
         || result3 instanceof StuckObjectsFeatureRenderer
         || result3 instanceof VillagerHeldItemFeatureRenderer
         || result3 instanceof FoxHeldItemFeatureRenderer
         || result3 instanceof DolphinHeldItemFeatureRenderer
         || result3 instanceof PandaHeldItemFeatureRenderer
         || result3 instanceof SaddleFeatureRenderer
         || result3 instanceof ElytraFeatureRenderer;
   }

   static void a(boolean enabled5) {
      System.setProperty("zakoopt.all", Boolean.toString(enabled5));

      for (String text2 : g) {
         System.setProperty(text2, "false");
      }
   }

   private static void a_method165(OptimizeFeature.Mode mode2) {
      m[mode2.ordinal()]++;
   }

   @Override
   public boolean entityHidden(Entity entity3, double amount7, double amount8, double amount9) {
      MinecraftClient instance2 = MinecraftClient.getInstance();
      if (this.a(instance2, amount7, amount8, amount9) && !a(entity3, instance2)) {
         Box boundingBox = entity3.getBoundingBox();
         if (!(boundingBox.getLengthX() > 6.0) && !(boundingBox.getLengthY() > 6.0) && !(boundingBox.getLengthZ() > 6.0)) {
            boolean enabled6 = this.a_recovered1.a(instance2.world, HandRenderState.bq, entity3.getId(), boundingBox, amount7, amount8, amount9);
            if (enabled6) {
               a_method165(OptimizeFeature.Mode.WALLS);
            }

            return enabled6;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public int itemCopies(int value3, Entity entity4) {
      if ((Boolean)this.ca.a() && value3 > 1) {
         Vec3d cameraPos2 = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
         if (entity4.squaredDistanceTo(cameraPos2) <= 64.0) {
            return value3;
         }

         a_method165(OptimizeFeature.Mode.ITEMS);
         return 1;
      } else {
         return value3;
      }
   }

   private boolean a(MinecraftClient client4, double amount10, double amount11, double amount12) {
      long time = HandRenderState.bq;
      if (time != this.bf) {
         this.bf = time;
         ClientWorld world2 = client4.world;
         this.ap = (Boolean)this.ai.a()
            && world2 != null
            && client4.player != null
            && !client4.player.isSpectator()
            && !world2.getBlockState(BlockPos.ofFloored(amount10, amount11, amount12)).isOpaqueFullCube();
      }

      return this.ap;
   }

   public static boolean ar() {
      return ZakoBridge.present();
   }

   public enum Mode {
      WALLS,
      LAYERS,
      SKIN,
      ITEMS,
      DISPLAYS;
   }
}
