package ru.morevisuals.world;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAttachmentType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.cosmetics.CosmeticStateCache;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.canvas.LogoTexture;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.render.canvas.GlassStyle;
import ru.morevisuals.render.geometry.WorldProjection;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.hud.HudRenderer;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;
import ru.morevisuals.system.StreamerFeature;
import ru.morevisuals.policy.PolicyCapability;

public final class NametagsFeature extends Feature implements HudRenderer {
   public static final String eh = "world.nametags";
   private final MvHooks.Nametag a;
   private final Map<Object, NametagsFeature.Data> ax = new HashMap();
   private SettingTypes.FloatSetting ap;
   public int lp;
   private SettingTypes.BooleanSetting f;
   private static final FontStyle k = new FontStyle(FontFace.MONO_700, 11.0F, -0.020000001F, true);
   public int kk;
   public int oi;
   private static final Map y = new HashMap();
   private SettingTypes.BooleanSetting bc;
   private SettingTypes.BooleanSetting ac;

   private static int a(Entity entity2) {
      Team team = entity2.getScoreboardTeam() instanceof Team team2 ? team2 : null;
      if (team != null && team.getColor().getColorValue() != null) {
         TextColor textColor = TextColor.fromFormatting(team.getColor());
         if (textColor != null) {
            return 0xFF000000 | textColor.getRgb();
         }
      }

      return ThemeColors.nh;
   }

   @Override
   protected void ah() {
      if (MvHooks.nametag == this.a) {
         MvHooks.nametag = null;
      }

      this.ax.clear();
   }

   @Override
   public void a(Canvas canvas2, RenderTickCounter tickCounter) {
      MinecraftClient instance = MinecraftClient.getInstance();
      if (instance.world != null && instance.player != null && !this.ax.isEmpty()) {
         RenderBudget.a(RenderBudget.b("world.nametags"), ProfilingStage.GUI_EXTRACT);

         try {
            long timestamp = System.nanoTime();
            float tickProgress = tickCounter.getTickProgress(false);
            Vec3d cameraPos = instance.gameRenderer.getCamera().getCameraPos();
            ArrayList<Object[]> items2 = new ArrayList();

            for (NametagsFeature.Data data : this.ax.values()) {
               if (timestamp - data.at() <= 150000000L) {
                  Entity entityById = instance.world.getEntityById(data.id());
                  if (entityById != null) {
                     Vec3d pointNullable = entityById.getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, entityById.getLerpedYaw(tickProgress));
                     Vec3d vec3d = entityById.getLerpedPos(tickProgress).add(pointNullable == null ? new Vec3d(0.0, entityById.getHeight(), 0.0) : pointNullable).add(0.0, 0.5, 0.0);
                     float[] values2 = WorldProjection.a(vec3d);
                     if (values2 != null) {
                        items2.add(new Object[]{data, entityById, values2, vec3d});
                     }
                  }
               }
            }

            this.ax.values().removeIf(data2 -> timestamp - data2.at() > 1000000000L);
            items2.sort(Comparator.comparingDouble(values3 -> -((float[])values3[2])[2]));

            for (Object[] values4 : items2) {
               this.a(canvas2, instance, (NametagsFeature.Data)values4[0], (Entity)values4[1], (float[])values4[2], (Vec3d)values4[3], cameraPos);
            }
         } finally {
            RenderBudget.ht();
         }
      }
   }

   private static String i(float amount) {
      float amount2 = Math.round(amount * 2.0F) / 2.0F;
      String text2 = amount2 == Math.rint(amount2) ? Integer.toString(Math.round(amount2)) : String.valueOf(amount2);
      return Translations.cl() ? text2.replace('.', ',') : text2;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ac = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".health", true));
      this.bc = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".items", true));
      this.f = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".ping", true));
      this.ap = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".scale", 0.7F, 1.4F, 1.0F, 0.05F).a(result -> Math.round(result * 100.0F) + " %")
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.ax.clear();
      WorldProjection.ep();
      MvHooks.nametag = this.a;
   }

   public static float @Nullable [] b(int value) {
      NametagsFeature.Data2 data22 = (NametagsFeature.Data2)y.get(value);
      return data22 != null && System.nanoTime() - data22.at() < 150000000L ? new float[]{data22.x(), data22.y(), data22.w(), data22.h()} : null;
   }

   private static void a(Canvas canvas3, LivingEntity livingEntity, float amount3, float amount4, float amount5, float amount6) {
      ArrayList<ItemStack> items3 = new ArrayList(5);

      for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack equippedStack = livingEntity.getEquippedStack(equipmentSlot);
         if (!equippedStack.isEmpty()) {
            items3.add(equippedStack);
         }
      }

      if (!livingEntity.getMainHandStack().isEmpty()) {
         items3.add(livingEntity.getMainHandStack());
      }

      if (!items3.isEmpty()) {
         float amount7 = canvas3.a(14.0F * amount5 * amount6, 16);
         float amount8 = 3.0F * amount5 * amount6;
         float amount9 = items3.size() * amount7 + (items3.size() - 1) * amount8;
         float amount10 = amount3 - amount9 / 2.0F;
         canvas3.a(amount10 - 4.0F * amount5 * amount6, amount4, amount9 + 8.0F * amount5 * amount6, amount7 + 6.0F * amount5 * amount6, (amount7 + 6.0F * amount5 * amount6) / 2.0F, GlassStyle.b, 1.0F);

         for (ItemStack itemStack : items3) {
            canvas3.a(itemStack, amount10, amount4 + 3.0F * amount5 * amount6, amount7);
            amount10 += amount7 + amount8;
         }
      }
   }

   private static void a(Canvas canvas4, int value2, float amount11, float amount12, float amount13, float amount14) {
      int value3 = value2 < 0 ? 0 : (value2 < 75 ? 4 : (value2 < 150 ? 3 : (value2 < 300 ? 2 : 1)));
      int value4 = value2 < 0
         ? 1090519039
         : (value2 < 150 ? ThemeColors.ju : (value2 < 300 ? ThemeColors.rn_recovered2 : (value2 < 600 ? ThemeColors.a(ThemeColors.rn_recovered2, ThemeColors.ek, 0.5F) : ThemeColors.ek)));

      for (int index = 0; index < 4; index++) {
         float amount15 = (3.0F + index * 2.0F) * amount13 * amount14;
         float amount16 = 2.2F * amount13 * amount14;
         float amount17 = amount11 + index * 3.2F * amount13 * amount14;
         int value5 = index < value3 ? value4 : 788529151;
         canvas4.a(amount17, amount12 + 5.0F * amount13 * amount14 - amount15, amount16, amount15, amount16 / 2.0F, value5, value5, 0, false);
      }
   }

   public NametagsFeature() {
      super(FeatureDescriptor.b("world.nametags").a(FeatureCategory.WORLD).a("user").a(1, 0).c("nametags", "nametag", "ники", "таблички", "ник над головой", "names").a());
      this.a = (entity3, text3, text4, enabled) -> {
         if (entity3 instanceof PlayerEntity player2 && StreamerFeature.dl()) {
            text3 = Text.literal(StreamerFeature.a(player2.getUuid(), player2.getGameProfile().name()));
            text4 = null;
         }

         this.ax.put(entity3.getId(), new NametagsFeature.Data(entity3.getId(), text3, text4, enabled, System.nanoTime()));
         return true;
      };
   }

   private static int l(float amount18) {
      int value6 = ThemeColors.ju;
      int rn_recovered22 = ThemeColors.rn_recovered2;
      int value7 = ThemeColors.ek;
      return amount18 > 0.5F ? ThemeColors.a(rn_recovered22, value6, (amount18 - 0.5F) * 2.0F) : ThemeColors.a(value7, rn_recovered22, amount18 * 2.0F);
   }

   private void a(Canvas canvas5, MinecraftClient client2, NametagsFeature.Data data3, Entity entity4, float[] values5, Vec3d vec3d2, Vec3d vec3d3) {
      float amount19 = values5[2];
      boolean enabled2 = client2.world
            .raycast(new RaycastContext(vec3d3, vec3d2.add(0.0, -0.3499999999999999, 0.0), ShapeType.VISUAL, FluidHandling.NONE, client2.player))
            .getType()
         == Type.MISS;
      if (!data3.discrete() || enabled2) {
         float amount20 = canvas5.d(1.0F);
         float amount21 = (Float)this.ap.a() * Math.max(12.0F, Math.min(22.0F, 96.0F / Math.max(0.5F, amount19))) / 16.0F;
         float amount22 = amount19 < 40.0F ? 1.0F : Math.max(0.0F, 1.0F - (amount19 - 40.0F) / 24.0F);
         if (!(amount22 <= 0.02F)) {
            TextRenderer textRenderer2 = client2.textRenderer;
            DrawContext context = canvas5.a_method108();
            float amount23 = 16.0F * amount21 * amount20 / 9.0F;
            boolean enabled3 = false;
            float amount24 = 9.0F * amount23;
            float amount25 = 3.0F * amount23;
            float amount26 = textRenderer2.getWidth(data3.name()) * amount23 + (enabled3 ? amount25 + amount24 : 0.0F);
            float amount27 = data3.below() == null ? 0.0F : textRenderer2.getWidth(data3.below()) * amount23 * 0.8F;
            PlayerListEntry playerListEntry = entity4 instanceof PlayerEntity player3 && client2.getNetworkHandler() != null
               ? client2.getNetworkHandler().getPlayerListEntry(player3.getUuid())
               : null;
            boolean enabled4 = (Boolean)this.f.a() && playerListEntry != null;
            float amount28 = 9.0F * amount21 * amount20;
            float amount29 = 3.0F * amount21 * amount20;
            float amount30 = enabled4 ? 14.0F * amount21 * amount20 : 0.0F;
            float amount31 = Math.max(amount26, amount27) + 2.0F * amount28 + amount29 + amount30;
            LivingEntity livingEntity2 = entity4 instanceof LivingEntity livingEntity3 ? livingEntity3 : null;
            boolean enabled5 = enabled2 && (Boolean)this.ac.a() && livingEntity2 != null;
            float amount32 = 9.0F * amount23;
            float amount33 = amount28 * 0.9F
               + amount32
               + (data3.below() == null ? 0.0F : amount32 * 0.8F + 2.0F * amount21 * amount20)
               + (enabled5 ? 10.0F * amount21 * amount20 : 0.0F)
               + amount28 * 0.8F;
            float amount34 = values5[0] - amount31 / 2.0F;
            float amount35 = values5[1] - amount33;
            if (y.size() > 256) {
               y.clear();
            }

            y.put(entity4.getId(), new NametagsFeature.Data2(amount34, amount35, amount31, amount33, System.nanoTime()));
            float amount36 = Canvas.sa;
            Canvas.sa = amount36 * amount22;
            int value8 = Math.round(255.0F * amount22 * amount36) << 24;

            try {
               int value9 = a(entity4);
               canvas5.b(
                  amount34 + 4.0F * amount20,
                  amount35 + 4.0F * amount20,
                  amount31 - 8.0F * amount20,
                  amount33 - 8.0F * amount20,
                  amount33 / 2.0F,
                  Canvas.a(value9 & 16777215 | 1426063360, 1.0F),
                  10.0F
               );
               canvas5.a(amount34, amount35, amount31, amount33, Math.min(amount33 / 2.0F, 12.0F * amount21 * amount20), GlassStyle.b, 1.0F);
               canvas5.a(
                  amount34 + amount28 * 0.55F,
                  amount35 + amount33 * 0.21999998F,
                  amount29,
                  amount33 * 0.56000006F,
                  amount29 / 2.0F,
                  value9,
                  ThemeColors.a(value9, -16777216, 0.25F),
                  0,
                  false
               );
               float amount37 = amount34 + amount28 + amount29;
               float amount38 = amount35 + amount28 * 0.9F;
               Matrix3x2fStack matrices = context.getMatrices();
               matrices.pushMatrix();

               try {
                  matrices.translate(amount37, amount38);
                  matrices.scale(amount23, amount23);
                  context.drawText(textRenderer2, data3.name(), 0, 0, 16777215 | value8, true);
                  if (enabled3) {
                     LogoTexture.h(canvas5, textRenderer2.getWidth(data3.name()) + 3.0F, -0.5F, 9.0F, 1.0F);
                     this.oi++;
                  }

                  if (data3.below() != null) {
                     matrices.translate(0.0F, 10.0F);
                     matrices.scale(0.8F, 0.8F);
                     context.drawText(textRenderer2, data3.below(), 0, 0, 14739182 | value8, true);
                  }
               } finally {
                  matrices.popMatrix();
               }

               if (enabled4) {
                  a(canvas5, playerListEntry.getLatency(), amount34 + amount31 - amount28 - amount30 + 3.0F * amount21 * amount20, amount35 + amount28 * 0.9F + amount32 * 0.5F, amount21, amount20);
               }

               if (enabled5) {
                  float amount39 = 4.0F * amount21 * amount20;
                  float amount40 = amount35 + amount33 - amount28 * 0.8F - amount39;
                  float amount41 = Math.max(0.0F, Math.min(1.0F, livingEntity2.getHealth() / Math.max(1.0F, livingEntity2.getMaxHealth())));
                  int value10 = l(amount41);
                  float absorptionAmount = livingEntity2.getAbsorptionAmount();
                  boolean enabled6 = !ClientRuntime.a_method248().a().denied().contains(PolicyCapability.COMBAT_INFO);
                  String text5 = enabled6 ? i(livingEntity2.getHealth() + absorptionAmount) : "";
                  float amount42 = enabled6 ? canvas5.b(k, text5) * amount21 : 0.0F;
                  float amount43 = amount31 - 2.0F * amount28 - (enabled6 ? amount42 + 5.0F * amount21 * amount20 : 0.0F);
                  canvas5.a(amount34 + amount28, amount40, amount43, amount39, amount39 / 2.0F, 872415231, 654311423, 0, false);
                  canvas5.a(amount34 + amount28, amount40, Math.max(amount39, amount43 * amount41), amount39, amount39 / 2.0F, value10, ThemeColors.a(value10, -16777216, 0.2F), 0, false);
                  if (absorptionAmount > 0.0F) {
                     float amount44 = Math.min(1.0F, absorptionAmount / Math.max(1.0F, livingEntity2.getMaxHealth()));
                     canvas5.a(amount34 + amount28, amount40, amount43 * amount44, amount39, amount39 / 2.0F, -855649190, -1711287206, 0, false);
                  }

                  if (enabled6) {
                     Matrix3x2fStack matrices2 = context.getMatrices();
                     matrices2.pushMatrix();

                     try {
                        matrices2.translate(amount34 + amount31 - amount28 - amount42, amount40 + amount39 / 2.0F);
                        matrices2.scale(amount21, amount21);
                        canvas5.a(k, text5, 0.0F, canvas5.a(k, 0.0F), value10);
                     } finally {
                        matrices2.popMatrix();
                     }
                  }
               }

               if (enabled2 && (Boolean)this.bc.a() && livingEntity2 != null) {
                  a(canvas5, livingEntity2, values5[0], amount35 + amount33 + 3.0F * amount21 * amount20, amount21, amount20);
               }

               this.lp++;
               if (enabled2) {
                  this.kk++;
               }
            } finally {
               Canvas.sa = amount36;
            }
         }
      }
   }

   private record Data(int id, Text name, @Nullable Text below, boolean discrete, long at) {
   }

   private record Data2(float x, float y, float w, float h, long at) {
   }
}
