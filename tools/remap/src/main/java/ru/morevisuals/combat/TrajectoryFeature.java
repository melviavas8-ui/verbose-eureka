package ru.morevisuals.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.ThrowablePotionItem;
import net.minecraft.item.TridentItem;
import net.minecraft.item.WindChargeItem;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.render.world.EffectRenderLayers;
import ru.morevisuals.icons.Icon;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.render.canvas.GlassStyle;
import ru.morevisuals.render.geometry.WorldProjection;
import ru.morevisuals.render.geometry.EffectColor;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.hud.HudRenderer;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;
import ru.morevisuals.policy.PolicyCapability;

public final class TrajectoryFeature extends Feature implements HudRenderer {
   private SettingTypes.ColorChoiceSetting g_recovered1;
   public volatile @Nullable Boolean a_recovered1;
   private SettingTypes.EnumSetting at;
   public static final String bb = "combat.trajectory";
   private volatile TrajectoryFeature.@Nullable Data4 a_recovered2;
   private SettingTypes.FloatSetting p;
   private SettingTypes.BooleanSetting o;
   private static final int qp = 150;
   public static volatile int be = -1;
   private static boolean gl;
   public int va;
   private static final FontStyle df = new FontStyle(FontFace.MONO_500, 12.5F, -0.020000001F, true);
   private SettingTypes.BooleanSetting cl;
   public volatile float @Nullable [] bc;
   public int co;
   public volatile boolean ce;
   public volatile @Nullable Vec3d g_recovered2;
   private static final FontStyle cu = FontStyle.a(FontFace.GOLOS_500, 11.0F);
   private SettingTypes.BooleanSetting cj;

   public TrajectoryFeature() {
      super(
         FeatureDescriptor.b("combat.trajectory")
            .a(FeatureCategory.COMBAT)
            .a("target")
            .a(0, 0)
            .a(new PolicyCapability[]{PolicyCapability.TRAJECTORY})
            .c(
               "trajectory",
               "trajectories",
               "projectile",
               "bow",
               "pearl",
               "траектория",
               "траектории",
               "снаряд",
               "лук",
               "арбалет",
               "трезубец",
               "жемчуг",
               "снежок",
               "зелье",
               "ветряной заряд"
            )
            .a()
      );
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.at = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", TrajectoryFeature.Mode.class, TrajectoryFeature.Mode.NEON));
      this.g_recovered1 = (SettingTypes.ColorChoiceSetting)configManager.a_method105(new SettingTypes.ColorChoiceSetting(this.featureId() + ".color", EffectColor.class, EffectColor.ICE));
      this.p = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting(this.featureId() + ".width", 0.5F, 2.0F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %"));
      this.cj = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".impact", true));
      this.o = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".screen", true));
      this.cl = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hint", false));
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.g_recovered2 = null;
      this.ce = false;
      if (!gl) {
         gl = true;
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)worldRenderContext -> {
            if (ClientRuntime.a_method249().b("combat.trajectory") instanceof TrajectoryFeature trajectoryFeature && ClientRuntime.a_method249().c("combat.trajectory")) {
               trajectoryFeature.p(worldRenderContext);
            }
         });
      }
   }

   private static TrajectoryFeature.@Nullable Data3 a(ClientPlayerEntity player2) {
      int value = be;
      if (value >= 0 && player2.getMainHandStack().getItem() instanceof BowItem) {
         float pullProgress = BowItem.getPullProgress(value);
         return pullProgress < 0.1F
            ? null
            : new TrajectoryFeature.Data3(
               new TrajectoryFeature.Data(pullProgress * 3.0, 0.0F, 0.05000000000000001, 0.9900000000000001, 0.6000000000000001, true, false, 0.10000000000000002, true),
               Hand.MAIN_HAND,
               a(player2, player2.getMainHandStack()),
               true
            );
      }

      if (player2.isUsingItem()) {
         ItemStack activeItem = player2.getActiveItem();
         int itemUseTime = player2.getItemUseTime();
         if (activeItem.getItem() instanceof BowItem) {
            float pullProgress2 = BowItem.getPullProgress(itemUseTime);
            return pullProgress2 < 0.1F
               ? null
               : new TrajectoryFeature.Data3(
                  new TrajectoryFeature.Data(pullProgress2 * 3.0, 0.0F, 0.05000000000000001, 0.9900000000000001, 0.6000000000000001, true, false, 0.10000000000000002, true),
                  player2.getActiveHand(),
                  a(player2, activeItem),
                  true
               );
         } else if (activeItem.getItem() instanceof TridentItem) {
            return itemUseTime >= 10 && !(EnchantmentHelper.getTridentSpinAttackStrength(activeItem, player2) > 0.0F)
               ? new TrajectoryFeature.Data3(
                  new TrajectoryFeature.Data(2.5, 0.0F, 0.05000000000000001, 0.9900000000000001, 0.9900000000000001, true, false, 0.10000000000000002, true),
                  player2.getActiveHand(),
                  activeItem.copyWithCount(1),
                  true
               )
               : null;
         } else {
            return null;
         }
      } else {
         for (Hand hand2 : Hand.values()) {
            ItemStack stackInHand = player2.getStackInHand(hand2);
            TrajectoryFeature.Data data = a(stackInHand);
            if (data != null) {
               if (!(stackInHand.getItem() instanceof CrossbowItem)) {
                  return new TrajectoryFeature.Data3(data, hand2, stackInHand.copyWithCount(1), false);
               }

               ChargedProjectilesComponent chargedProjectilesComponent = stackInHand.get(DataComponentTypes.CHARGED_PROJECTILES);
               ItemStack itemStack = chargedProjectilesComponent != null && !chargedProjectilesComponent.isEmpty() ? chargedProjectilesComponent.getProjectiles().getFirst() : new ItemStack(Items.ARROW);
               return new TrajectoryFeature.Data3(data, hand2, itemStack, true);
            }
         }

         return null;
      }
   }

   private static ItemStack a(ClientPlayerEntity player3, ItemStack itemStack2) {
      ItemStack projectileType = player3.getProjectileType(itemStack2);
      return projectileType.isEmpty() ? new ItemStack(Items.ARROW) : projectileType.copyWithCount(1);
   }

   private static TrajectoryFeature.@Nullable Data a(ItemStack itemStack3) {
      Item item2 = itemStack3.getItem();
      if (item2 instanceof CrossbowItem) {
         if (!CrossbowItem.isCharged(itemStack3)) {
            return null;
         }

         ChargedProjectilesComponent chargedProjectilesComponent2 = itemStack3.get(DataComponentTypes.CHARGED_PROJECTILES);
         return chargedProjectilesComponent2 != null && chargedProjectilesComponent2.contains(Items.FIREWORK_ROCKET)
            ? null
            : new TrajectoryFeature.Data(
               3.1499999999999995, 0.0F, 0.05000000000000001, 0.9900000000000001, 0.6000000000000001, true, false, 0.10000000000000002, false
            );
      } else if (item2 instanceof SnowballItem || item2 instanceof EggItem || item2 instanceof EnderPearlItem) {
         return new TrajectoryFeature.Data(1.5, 0.0F, 0.029999999999999995, 0.9900000000000001, 0.7999999999999999, false, false, 0.10000000000000002, true);
      } else if (item2 instanceof ThrowablePotionItem) {
         return new TrajectoryFeature.Data(0.5, -20.0F, 0.05000000000000001, 0.9900000000000001, 0.7999999999999999, false, false, 0.10000000000000002, true);
      } else if (item2 instanceof ExperienceBottleItem) {
         return new TrajectoryFeature.Data(
            0.6999999999999998, -20.0F, 0.07000000000000002, 0.9900000000000001, 0.7999999999999999, false, false, 0.10000000000000002, true
         );
      } else {
         return item2 instanceof WindChargeItem ? new TrajectoryFeature.Data(1.5, 0.0F, 0.0, 1.0, 1.0, false, true, 0.0, true) : null;
      }
   }

   private static TrajectoryFeature.Data5 a(World world2, ClientPlayerEntity player4, TrajectoryFeature.Data data2, float amount) {
      Vec3d cameraPosVec = player4.getCameraPosVec(amount);
      Vec3d vec3d = new Vec3d(cameraPosVec.x, cameraPosVec.y - data2.under(), cameraPosVec.z);
      double amount2 = 0.017453292519943292;
      float yaw = player4.getYaw(amount);
      float pitch = player4.getPitch(amount);
      Vec3d vec3d2 = new Vec3d(
            -Math.sin(yaw * amount2) * Math.cos(pitch * amount2), -Math.sin((pitch + data2.tilt()) * amount2), Math.cos(yaw * amount2) * Math.cos(pitch * amount2)
         )
         .normalize()
         .multiply(data2.speed());
      if (data2.carried()) {
         Vec3d movement = player4.getMovement();
         vec3d2 = vec3d2.add(movement.x, player4.isOnGround() ? 0.0 : movement.y, movement.z);
      }

      ArrayList items = new ArrayList(64);
      items.add(vec3d);
      double amount3 = world2.getBottomY() - 16;

      for (int index = 0; index < 150; index++) {
         if (!data2.arrow() && !data2.straight()) {
            vec3d2 = vec3d2.add(0.0, -data2.fall(), 0.0).multiply(a(world2, vec3d) ? data2.water() : data2.air());
         }

         Vec3d vec3d3 = vec3d.add(vec3d2);
         TrajectoryFeature.Data2 data22 = a(world2, player4, vec3d, vec3d3);
         if (data22 != null) {
            items.add(data22.at());
            return new TrajectoryFeature.Data5(items, data22);
         }

         items.add(vec3d3);
         vec3d = vec3d3;
         if (data2.arrow()) {
            vec3d2 = vec3d2.multiply(a(world2, vec3d) ? data2.water() : data2.air()).add(0.0, -data2.fall(), 0.0);
         }

         if (vec3d.y < amount3) {
            break;
         }
      }

      return new TrajectoryFeature.Data5(items, null);
   }

   private static double a(double amount4, double amount5, double amount6, double amount7, double amount8, double amount9, double amount10) {
      return 0.5
         * (2.0 * amount5 + (amount6 - amount4) * amount8 + (2.0 * amount4 - 5.0 * amount5 + 4.0 * amount6 - amount7) * amount9 + (3.0 * amount5 - amount4 - 3.0 * amount6 + amount7) * amount10);
   }

   private static @Nullable LivingEntity a(World world3, ClientPlayerEntity player5, float amount11) {
      Vec3d cameraPosVec2 = player5.getCameraPosVec(amount11);
      Vec3d rotationVec = player5.getRotationVec(amount11);
      Entity rootVehicle = player5.getRootVehicle();
      LivingEntity livingEntity = null;
      double amount12 = Math.cos(Math.toRadians(12.0));

      for (Entity entity2 : world3.getOtherEntities(
         player5,
         player5.getBoundingBox().expand(96.0),
         entity3 -> entity3 instanceof LivingEntity && entity3.isAlive() && !entity3.isSpectator() && !entity3.isInvisibleTo(player5) && entity3.getRootVehicle() != rootVehicle
      )) {
         Vec3d vec3d4 = entity2.getBoundingBox().getCenter().subtract(cameraPosVec2);
         double amount13 = vec3d4.length();
         if (!(amount13 < 1.0) && !(amount13 > 96.0)) {
            double amount14 = vec3d4.dotProduct(rotationVec) / amount13;
            if (amount14 > amount12) {
               amount12 = amount14;
               livingEntity = (LivingEntity)entity2;
            }
         }
      }

      return livingEntity;
   }

   private static boolean a(World world4, Vec3d vec3d5) {
      return world4.getFluidState(BlockPos.ofFloored(vec3d5)).isIn(FluidTags.WATER);
   }

   private static void a(MatrixStack matrices2, VertexConsumer vertexConsumer, TrajectoryFeature.Data2 data23, Vec3d vec3d6, int value2, float amount15) {
      float amount16 = m((float)data23.at().distanceTo(vec3d6), 8.0F);
      matrices2.push();
      a(matrices2, data23, vec3d6);
      float amount17 = amount15 * 0.9F % 1.0F;
      EffectRenderLayers.a(matrices2.peek(), vertexConsumer, 0.0F, 0.0F, 0.0F, 0.45F * amount16, 0.0F, EffectRenderLayers.c(value2, 0.9F), 25, amount17, amount17, 0.0F, 0.0F);
      matrices2.pop();
   }

   private static List a(ClientPlayerEntity player6, Hand hand3, List items2, float amount18) {
      boolean enabled = hand3 == Hand.MAIN_HAND == (player6.getMainArm() == Arm.RIGHT);
      double amount19 = 0.017453292519943292;
      double amount20 = player6.getYaw(amount18) * amount19;
      double amount21 = player6.getPitch(amount18) * amount19;
      Vec3d vec3d7 = new Vec3d(-Math.sin(amount20) * Math.cos(amount21), -Math.sin(amount21), Math.cos(amount20) * Math.cos(amount21));
      Vec3d vec3d8 = new Vec3d(-Math.cos(amount20), 0.0, -Math.sin(amount20));
      Vec3d vec3d9 = vec3d8.crossProduct(vec3d7).normalize();
      Vec3d vec3d10 = vec3d8.multiply(enabled ? 0.30000000000000004 : -0.29999999999999993)
         .add(vec3d9.multiply(-0.19999999999999998))
         .add(vec3d7.multiply(0.30000000000000004));
      ArrayList items3 = new ArrayList(items2.size());
      double amount22 = 0.0;

      for (int index2 = 0; index2 < items2.size(); index2++) {
         if (index2 > 0) {
            amount22 += ((Vec3d)items2.get(index2)).distanceTo((Vec3d)items2.get(index2 - 1));
         }

         double amount23 = Math.max(0.0, 1.0 - amount22 / 2.0);
         amount23 = amount23 * amount23 * (3.0 - 2.0 * amount23);
         items3.add(((Vec3d)items2.get(index2)).add(vec3d10.multiply(amount23)));
      }

      return items3;
   }

   private void a(WorldRenderContext worldRenderContext2, List items4, TrajectoryFeature.@Nullable Data2 data24, boolean enabled2) {
      Vec3d vec3d11 = worldRenderContext2.worldState().cameraRenderState.pos;
      MatrixStack matrices3 = worldRenderContext2.matrices();
      Entry entry = matrices3.peek();
      int value3 = items4.size();
      float[] values2 = new float[value3];
      float[] values3 = new float[value3];
      float[] values4 = new float[value3];
      float[] values5 = new float[value3];

      for (int index3 = 0; index3 < value3; index3++) {
         Vec3d vec3d12 = (Vec3d)items4.get(index3);
         values2[index3] = (float)(vec3d12.x - vec3d11.x);
         values3[index3] = (float)(vec3d12.y - vec3d11.y);
         values4[index3] = (float)(vec3d12.z - vec3d11.z);
         if (index3 > 0) {
            float amount24 = values2[index3] - values2[index3 - 1];
            float amount25 = values3[index3] - values3[index3 - 1];
            float amount26 = values4[index3] - values4[index3 - 1];
            values5[index3] = values5[index3 - 1] + (float)Math.sqrt(amount24 * amount24 + amount25 * amount25 + amount26 * amount26);
         }
      }

      float amount27 = Math.max(0.001F, values5[value3 - 1]);
      int value4 = this.g_recovered1.f();
      float amount28 = (float)(System.nanoTime() % 60000000000L) / 1.0E9F;
      float amount29 = 0.042000003F * (Float)this.p.a();
      float amount30 = enabled2 ? 1.2F : 0.25F;
      TrajectoryFeature.Mode mode = (TrajectoryFeature.Mode)this.at.a();
      boolean enabled3 = data24 != null && (Boolean)this.cj.a();
      VertexConsumer buffer = worldRenderContext2.consumers().getBuffer(EffectRenderLayers.a);
      if (mode == TrajectoryFeature.Mode.NEON) {
         a(entry, buffer, values2, values3, values4, values5, amount27, amount29, value4, amount28 * 0.6F, 9, amount30);
      } else if (mode == TrajectoryFeature.Mode.DASHES) {
         a(entry, buffer, values2, values3, values4, values5, amount27, amount29, value4, amount28, amount30);
      }

      if (enabled3) {
         a(matrices3, buffer, data24, vec3d11, value4, amount28);
      }

      if (mode == TrajectoryFeature.Mode.MERCURY || enabled3) {
         VertexConsumer buffer2 = worldRenderContext2.consumers().getBuffer(EffectRenderLayers.c);
         if (mode == TrajectoryFeature.Mode.MERCURY) {
            a(entry, buffer2, values2, values3, values4, values5, amount27, amount29 * 1.4F, value4, amount28 * 0.3F, 6, amount30);
         }

         if (enabled3) {
            b(matrices3, buffer2, data24, vec3d11, value4, amount28);
         }
      }
   }

   private static void a(MatrixStack matrices4, TrajectoryFeature.Data2 data25, Vec3d vec3d13) {
      Vec3d vec3d14 = data25.at().subtract(vec3d13);
      Direction direction = data25.face();
      if (direction != null) {
         matrices4.translate(vec3d14.x + direction.getOffsetX() * 0.02, vec3d14.y + direction.getOffsetY() * 0.02, vec3d14.z + direction.getOffsetZ() * 0.02);
         switch (direction) {
            case DOWN:
               matrices4.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
               break;
            case NORTH:
               matrices4.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
               break;
            case SOUTH:
               matrices4.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
               break;
            case WEST:
               matrices4.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
               break;
            case EAST:
               matrices4.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-90.0F));
         }
      } else {
         Vector3f vector3f = new Vector3f((float)(-vec3d14.x), (float)(-vec3d14.y), (float)(-vec3d14.z));
         if (vector3f.lengthSquared() > 1.0E-6F) {
            vector3f.normalize();
         } else {
            vector3f.set(0.0F, 1.0F, 0.0F);
         }

         matrices4.translate(vec3d14.x + vector3f.x * 0.05000000000000001, vec3d14.y + vector3f.y * 0.05000000000000001, vec3d14.z + vector3f.z * 0.05000000000000001);
         matrices4.multiply(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, vector3f.x, vector3f.y, vector3f.z));
      }
   }

   private static float @Nullable [] a(TrajectoryFeature.Data data3, ClientPlayerEntity player7, Vec3d vec3d15, float amount31) {
      Vec3d cameraPosVec3 = player7.getCameraPosVec(amount31);
      Vec3d vec3d16 = new Vec3d(cameraPosVec3.x, cameraPosVec3.y - data3.under(), cameraPosVec3.z);
      double amount32 = vec3d15.x - vec3d16.x;
      double amount33 = vec3d15.z - vec3d16.z;
      double amount34 = Math.sqrt(amount32 * amount32 + amount33 * amount33);
      if (amount34 < 0.5) {
         return null;
      }

      float yaw2 = player7.getYaw(amount31);
      float pitch2 = player7.getPitch(amount31);
      float amount35 = (float)Math.toDegrees(Math.atan2(-amount32, amount33));
      Vec3d vec3d17 = Vec3d.ZERO;
      if (data3.carried()) {
         Vec3d movement2 = player7.getMovement();
         vec3d17 = new Vec3d(movement2.x, player7.isOnGround() ? 0.0 : movement2.y, movement2.z);
      }

      float amount36 = Float.NaN;
      double amount37 = Double.NaN;

      for (int index4 = -89; index4 <= 89; index4++) {
         double amount38 = a(data3, vec3d16, amount35, index4, vec3d17, amount32 / amount34, amount33 / amount34, amount34) - vec3d15.y;
         if (!Double.isNaN(amount37) && !Double.isNaN(amount38) && amount37 > 0.0 != amount38 > 0.0) {
            float amount39 = index4 - 1;
            float amount40 = index4;

            for (int index5 = 0; index5 < 14; index5++) {
               float amount41 = (amount39 + amount40) * 0.5F;
               double amount42 = a(data3, vec3d16, amount35, amount41, vec3d17, amount32 / amount34, amount33 / amount34, amount34) - vec3d15.y;
               if (Double.isNaN(amount42)) {
                  break;
               }

               if (amount42 > 0.0 == amount37 > 0.0) {
                  amount39 = amount41;
               } else {
                  amount40 = amount41;
               }
            }

            float amount43 = (amount39 + amount40) * 0.5F;
            if (Float.isNaN(amount36) || Math.abs(amount43 - pitch2) < Math.abs(amount36 - pitch2)) {
               amount36 = amount43;
            }
         }

         amount37 = amount38;
      }

      return Float.isNaN(amount36) ? null : new float[]{MathHelper.wrapDegrees(amount35 - yaw2), amount36 - pitch2};
   }

   private static void a(
      Entry entry2,
      VertexConsumer vertexConsumer2,
      float[] values6,
      float[] values7,
      float[] values8,
      float[] values9,
      float amount44,
      float amount45,
      int value5,
      float amount46,
      int value6,
      float amount47
   ) {
      int length2 = values6.length;
      float amount48 = 0.0F;
      float amount49 = 0.0F;
      float amount50 = 0.0F;

      for (int index6 = 0; index6 < length2; index6++) {
         int value7 = Math.max(0, index6 - 1);
         int value8 = Math.min(length2 - 1, index6 + 1);
         float amount51 = values6[value8] - values6[value7];
         float amount52 = values7[value8] - values7[value7];
         float amount53 = values8[value8] - values8[value7];
         float amount54 = -values6[index6];
         float amount55 = -values7[index6];
         float amount56 = -values8[index6];
         float amount57 = amount52 * amount56 - amount53 * amount55;
         float amount58 = amount53 * amount54 - amount51 * amount56;
         float amount59 = amount51 * amount55 - amount52 * amount54;
         float amount60 = (float)Math.sqrt(amount57 * amount57 + amount58 * amount58 + amount59 * amount59);
         float amount61 = amount45 * 0.5F * m((float)Math.sqrt(amount54 * amount54 + amount55 * amount55 + amount56 * amount56), 4.0F);
         if (amount60 < 1.0E-6F) {
            amount57 = amount48;
            amount58 = amount49;
            amount59 = amount50;
         } else {
            amount57 = amount57 / amount60 * amount61;
            amount58 = amount58 / amount60 * amount61;
            amount59 = amount59 / amount60 * amount61;
            if (index6 > 0 && amount57 * amount48 + amount58 * amount49 + amount59 * amount50 < 0.0F) {
               amount57 = -amount57;
               amount58 = -amount58;
               amount59 = -amount59;
            }
         }

         if (index6 > 0) {
            EffectRenderLayers.a(
               entry2,
               vertexConsumer2,
               values6[index6 - 1],
               values7[index6 - 1],
               values8[index6 - 1],
               amount48,
               amount49,
               amount50,
               values6[index6],
               values7[index6],
               values8[index6],
               amount57,
               amount58,
               amount59,
               values9[index6 - 1] / amount44,
               values9[index6] / amount44,
               value5,
               c(values9[index6 - 1], amount47),
               c(values9[index6], amount47),
               amount46,
               value6
            );
         }

         amount48 = amount57;
         amount49 = amount58;
         amount50 = amount59;
      }
   }

   private static TrajectoryFeature.@Nullable Data2 a(World world5, Entity entity4, Vec3d vec3d18, Vec3d vec3d19) {
      BlockHitResult blockHitResult = world5.raycast(new RaycastContext(vec3d18, vec3d19, ShapeType.COLLIDER, FluidHandling.NONE, entity4));
      boolean enabled4 = blockHitResult.getType() != Type.MISS;
      Vec3d vec3d20 = enabled4 ? blockHitResult.getPos() : vec3d19;
      Entity rootVehicle2 = entity4.getRootVehicle();
      Vec3d vec3d21 = null;
      Entity entity5 = null;
      double amount62 = Double.MAX_VALUE;

      for (Entity entity6 : world5.getOtherEntities(
         entity4,
         new Box(vec3d18, vec3d20).expand(1.0),
         entity7 -> entity7.isAlive() && entity7.canHit() && !entity7.isSpectator() && !entity7.isInvisible() && entity7.getRootVehicle() != rootVehicle2
      )) {
         Optional optional = entity6.getBoundingBox().expand(0.30000000000000004).raycast(vec3d18, vec3d20);
         if (optional.isPresent()) {
            double amount63 = vec3d18.squaredDistanceTo((Vec3d)optional.get());
            if (amount63 < amount62) {
               amount62 = amount63;
               vec3d21 = (Vec3d)optional.get();
               entity5 = entity6;
            }
         }
      }

      if (vec3d21 != null) {
         return new TrajectoryFeature.Data2(vec3d21, null, true, entity5);
      } else {
         return enabled4 ? new TrajectoryFeature.Data2(blockHitResult.getPos(), blockHitResult.getSide(), false, null) : null;
      }
   }

   private static void a(
      Entry entry3, VertexConsumer vertexConsumer3, float[] values10, float[] values11, float[] values12, float[] values13, float amount64, float amount65, int value9, float amount66, float amount67
   ) {
      float amount68 = 0.5F;
      Vector3f vector3f2 = new Vector3f();
      int value10 = 1;

      for (float index7 = amount66 * 1.6F % 0.5F; index7 < amount64; index7 += 0.5F) {
         while (value10 < values13.length - 1 && values13[value10] < index7) {
            value10++;
         }

         float amount69 = Math.max(1.0E-4F, values13[value10] - values13[value10 - 1]);
         float amount70 = Math.max(0.0F, Math.min(1.0F, (index7 - values13[value10 - 1]) / amount69));
         vector3f2.set(values10[value10] - values10[value10 - 1], values11[value10] - values11[value10 - 1], values12[value10] - values12[value10 - 1]);
         if (!(vector3f2.lengthSquared() < 1.0E-10F)) {
            vector3f2.normalize();
            float amount71 = c(index7, amount67);
            if (!(amount71 < 0.02F)) {
               float amount72 = values10[value10 - 1] + (values10[value10] - values10[value10 - 1]) * amount70;
               float amount73 = values11[value10 - 1] + (values11[value10] - values11[value10 - 1]) * amount70;
               float amount74 = values12[value10 - 1] + (values12[value10] - values12[value10 - 1]) * amount70;
               float amount75 = m((float)Math.sqrt(amount72 * amount72 + amount73 * amount73 + amount74 * amount74), 4.0F);
               EffectRenderLayers.a(entry3, vertexConsumer3, amount72, amount73, amount74, vector3f2, 0.1F * Math.min(amount75, 2.5F), amount65 * 0.9F * amount75, EffectRenderLayers.c(value9, amount71), index7 / amount64);
            }
         }
      }
   }

   @Override
   public void a(Canvas canvas2, RenderTickCounter tickCounter) {
      TrajectoryFeature.Data4 a_recovered22 = this.a_recovered2;
      if (a_recovered22 != null && (Boolean)this.o.a()) {
         float[] values14 = WorldProjection.a(a_recovered22.at());
         if (values14 != null) {
            float amount76 = canvas2.d(1.0F);
            float amount77 = values14[0];
            float amount78 = values14[1];
            String text2 = Integer.toString(Math.round(a_recovered22.distance()));
            String text3 = " " + Translations.y("morevisuals.trajectory.m");
            float amount79 = 7.0F * amount76;
            float amount80 = 26.0F * amount76;
            float amount81 = 16.0F * amount76;
            float amount82 = 6.0F * amount76;
            float amount83 = 13.0F * amount76;
            float amount84 = canvas2.b(df, text2) + canvas2.b(cu, text3);
            String text4 = null;
            if (a_recovered22.turn() != null) {
               float amount85 = (float)Math.sqrt(a_recovered22.turn()[0] * a_recovered22.turn()[0] + a_recovered22.turn()[1] * a_recovered22.turn()[1]);
               text4 = amount85 < 10.0F ? String.format(Locale.ROOT, "%.1f°", amount85) : Math.round(amount85) + "°";
               if (Translations.a() == Translations.Mode.RU) {
                  text4 = text4.replace('.', ',');
               }
            } else if (a_recovered22.far()) {
               text4 = Translations.y("morevisuals.trajectory.far");
            }

            float amount86 = amount79
               + amount81
               + amount82
               + amount84
               + (a_recovered22.meets() != null ? amount82 + amount83 : 0.0F)
               + (text4 != null ? amount82 + (a_recovered22.turn() != null ? amount83 + 3.0F * amount76 : 0.0F) + canvas2.b(cu, text4) : 0.0F)
               + amount79;
            boolean enabled5 = amount77 + 6.0F * amount76 + amount86 > canvas2.r() - 4.0F * amount76;
            boolean enabled6 = amount78 - 6.0F * amount76 - amount80 < 4.0F * amount76;
            float amount87 = enabled5 ? amount77 - 6.0F * amount76 - amount86 : amount77 + 6.0F * amount76;
            float amount88 = enabled6 ? amount78 + 6.0F * amount76 : amount78 - 6.0F * amount76 - amount80;
            int value11 = enabled6 ? (enabled5 ? 32 : 16) : (enabled5 ? 64 : 128);
            canvas2.a(amount77, amount78, 2.4F * amount76, ThemeColors.w(255), ThemeColors.w(179), 0);
            canvas2.b(amount87, amount88, amount86, amount80, amount80 / 2.0F, GlassStyle.b, 1.0F, value11);
            float amount89 = amount88 + amount80 / 2.0F;
            float amount90 = amount87 + amount79;
            canvas2.a(a_recovered22.item(), amount90, amount89 - amount81 / 2.0F, amount81);
            amount90 += amount81 + amount82;
            amount90 = canvas2.a(df, text2, amount90, canvas2.a(df, amount89), -657414);
            amount90 = canvas2.a(cu, text3, amount90, canvas2.a(df, amount89), -1714037788);
            if (a_recovered22.meets() != null) {
               amount90 += amount82;
               int value12 = a_recovered22.meets() ? ThemeColors.ju : ThemeColors.ek;
               canvas2.a(a_recovered22.meets() ? Icon.CHECK : Icon.CLOSE, amount90, amount89 - amount83 / 2.0F, amount83, value12);
               amount90 += amount83;
            }

            if (text4 != null) {
               amount90 += amount82;
               if (a_recovered22.turn() != null) {
                  Matrix3x2fStack matrices5 = canvas2.a_method108().getMatrices();
                  matrices5.pushMatrix();

                  try {
                     matrices5.translate(amount90 + amount83 / 2.0F, amount89);
                     matrices5.rotate((float)Math.atan2(a_recovered22.turn()[1], a_recovered22.turn()[0]));
                     canvas2.a(Icon.ARROW_RIGHT, -amount83 / 2.0F, -amount83 / 2.0F, amount83, ThemeColors.nh);
                  } finally {
                     matrices5.popMatrix();
                  }

                  amount90 += amount83 + 3.0F * amount76;
               }

               canvas2.a(cu, text4, amount90, canvas2.a(cu, amount89), a_recovered22.turn() != null ? ThemeColors.nh : -1714037788);
            }

            this.va++;
         }
      }
   }

   private void p(WorldRenderContext worldRenderContext3) {
      this.a_recovered2 = null;
      MinecraftClient instance = MinecraftClient.getInstance();
      ClientPlayerEntity player8 = instance.player;
      if (player8 != null && instance.world != null && !player8.isSpectator()) {
         TrajectoryFeature.Data3 data32 = a(player8);
         if (data32 != null) {
            RenderBudget.a(RenderBudget.b("combat.trajectory"), ProfilingStage.WORLD);

            try {
               float tickProgress = instance.getRenderTickCounter().getTickProgress(false);
               TrajectoryFeature.Data5 data5 = a(instance.world, player8, data32.flight(), tickProgress);
               this.g_recovered2 = data5.hit() == null ? null : data5.hit().at();
               this.ce = data5.hit() != null && data5.hit().creature();
               if (data5.points().size() >= 2) {
                  if (data5.hit() != null) {
                     this.a_recovered2 = this.a(instance.world, player8, data32, data5.hit(), tickProgress);
                  }

                  boolean enabled7 = instance.options.getPerspective().isFirstPerson();
                  List items5 = b(data5.points());
                  if (enabled7) {
                     items5 = a(player8, data32.hand(), items5, tickProgress);
                  }

                  this.a(worldRenderContext3, items5, data5.hit(), enabled7);
                  this.co++;
                  return;
               }
            } catch (RuntimeException exception) {
               ClientRuntime.a_method249().a("combat.trajectory", exception);
               return;
            } finally {
               RenderBudget.ht();
            }
         }
      }
   }

   private static void b(MatrixStack matrices6, VertexConsumer vertexConsumer4, TrajectoryFeature.Data2 data26, Vec3d vec3d22, int value13, float amount91) {
      float amount92 = m((float)data26.at().distanceTo(vec3d22), 8.0F);
      matrices6.push();
      a(matrices6, data26, vec3d22);
      EffectRenderLayers.a(matrices6.peek(), vertexConsumer4, 0.0F, 0.0F, 0.0F, 0.2F * amount92, 0.034999996F * amount92, 0.08F, amount91 * 0.25F, EffectRenderLayers.c(value13, 1.0F));
      matrices6.pop();
   }

   private static float c(float amount93, float amount94) {
      float amount95 = Math.min(1.0F, Math.max(0.0F, amount93 / amount94));
      return amount95 * amount95 * (3.0F - 2.0F * amount95);
   }

   private static List b(List items6) {
      int value14 = items6.size();
      if (value14 < 3) {
         return items6;
      }

      ArrayList items7 = new ArrayList(value14 * 4);

      for (int index8 = 0; index8 + 1 < value14; index8++) {
         Vec3d vec3d23 = (Vec3d)items6.get(Math.max(0, index8 - 1));
         Vec3d vec3d24 = (Vec3d)items6.get(index8);
         Vec3d vec3d25 = (Vec3d)items6.get(index8 + 1);
         Vec3d vec3d26 = (Vec3d)items6.get(Math.min(value14 - 1, index8 + 2));
         int value15 = (int)Math.min(8.0, Math.max(1.0, Math.ceil(vec3d24.distanceTo(vec3d25) / 0.4000000000000001)));

         for (int index9 = 0; index9 < value15; index9++) {
            double amount96 = (double)index9 / value15;
            double amount97 = amount96 * amount96;
            double amount98 = amount97 * amount96;
            items7.add(
               new Vec3d(
                  a(vec3d23.x, vec3d24.x, vec3d25.x, vec3d26.x, amount96, amount97, amount98),
                  a(vec3d23.y, vec3d24.y, vec3d25.y, vec3d26.y, amount96, amount97, amount98),
                  a(vec3d23.z, vec3d24.z, vec3d25.z, vec3d26.z, amount96, amount97, amount98)
               )
            );
         }
      }

      items7.add((Vec3d)items6.get(value14 - 1));
      return items7;
   }

   private static float m(float amount99, float amount100) {
      return Math.max(1.0F, Math.min(14.0F, amount99 / amount100));
   }

   private static double a(TrajectoryFeature.Data data4, Vec3d vec3d27, float amount101, float amount102, Vec3d vec3d28, double amount103, double amount104, double amount105) {
      double amount106 = 0.017453292519943292;
      Vec3d vec3d29 = new Vec3d(
            -Math.sin(amount101 * amount106) * Math.cos(amount102 * amount106), -Math.sin((amount102 + data4.tilt()) * amount106), Math.cos(amount101 * amount106) * Math.cos(amount102 * amount106)
         )
         .normalize()
         .multiply(data4.speed())
         .add(vec3d28);
      Vec3d vec3d30 = vec3d27;
      double amount107 = 0.0;

      for (int index10 = 0; index10 < 150; index10++) {
         if (!data4.arrow() && !data4.straight()) {
            vec3d29 = vec3d29.add(0.0, -data4.fall(), 0.0).multiply(data4.air());
         }

         Vec3d vec3d31 = vec3d30.add(vec3d29);
         double amount108 = (vec3d31.x - vec3d27.x) * amount103 + (vec3d31.z - vec3d27.z) * amount104;
         if (amount108 >= amount105) {
            double amount109 = (amount105 - amount107) / Math.max(1.0000000000000003E-9, amount108 - amount107);
            return vec3d30.y + (vec3d31.y - vec3d30.y) * amount109;
         }

         if (amount108 <= amount107 && index10 > 2) {
            return Double.NaN;
         }

         vec3d30 = vec3d31;
         amount107 = amount108;
         if (data4.arrow()) {
            vec3d29 = vec3d29.multiply(data4.air()).add(0.0, -data4.fall(), 0.0);
         }
      }

      return Double.NaN;
   }

   private TrajectoryFeature.Data4 a(World world6, ClientPlayerEntity player9, TrajectoryFeature.Data3 data33, TrajectoryFeature.Data2 data27, float amount110) {
      float amount111 = (float)data27.at().distanceTo(player9.getCameraPosVec(amount110));
      Boolean result2 = null;
      float[] values15 = null;
      boolean enabled8 = false;
      if (data33.weapon()) {
         LivingEntity livingEntity2 = a(world6, player9, amount110);
         if (livingEntity2 != null) {
            result2 = data27.entity() == livingEntity2;
            if (!result2 && (Boolean)this.cl.a() && !ClientRuntime.a_method248().a().denied().contains(PolicyCapability.AIM_HINT)) {
               values15 = a(data33.flight(), player9, livingEntity2.getBoundingBox().getCenter(), amount110);
               enabled8 = values15 == null;
            }
         }
      }

      this.a_recovered1 = result2;
      this.bc = values15;
      return new TrajectoryFeature.Data4(data27.at(), data33.shown(), amount111, result2, values15, enabled8);
   }

   record Data(double speed, float tilt, double fall, double air, double water, boolean arrow, boolean straight, double under, boolean carried) {
   }

   private record Data2(Vec3d at, @Nullable Direction face, boolean creature, @Nullable Entity entity) {
   }

   private record Data3(TrajectoryFeature.Data flight, Hand hand, ItemStack shown, boolean weapon) {
   }

   public enum Mode {
      NEON,
      DASHES,
      MERCURY;
   }

   private record Data4(Vec3d at, ItemStack item, float distance, @Nullable Boolean meets, float @Nullable [] turn, boolean far) {
   }

   private record Data5(List points, TrajectoryFeature.@Nullable Data2 hit) {
   }
}
