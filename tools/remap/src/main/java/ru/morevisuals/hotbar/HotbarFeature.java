package ru.morevisuals.hotbar;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.AttackIndicator;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Formatting;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.render.canvas.GlassStyle;
import ru.morevisuals.animation.SpringPreset;
import ru.morevisuals.animation.SpringAnimation;
import ru.morevisuals.animation.ExponentialAnimation;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.hud.VanillaHudLayout;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public final class HotbarFeature extends Feature {
   private final ExponentialAnimation d = new ExponentialAnimation(120, 0.1F);
   private float hz;
   private long bz;
   private final FontStyle[] a_recovered1;
   private ItemStack a_recovered2;
   private VanillaHudLayout.Entry n;
   private boolean f;
   private final FontStyle[] b_recovered1;
   private final SpringAnimation bs;
   private long bx;
   public int di;
   private float ao;
   private SettingTypes.EnumSetting b_recovered2;
   private SettingTypes.BooleanSetting bi;
   private final SpringAnimation p = SpringAnimation.b(0.0F, SpringPreset.BOUNCY);
   public static final String fe = "ui.hotbar";

   private static int i(float amount) {
      amount = Math.max(0.0F, Math.min(1.0F, amount));
      return amount > 0.5F ? ThemeColors.a(-14249, -10754917, (amount - 0.5F) * 2.0F) : ThemeColors.a(-38022, -14249, amount * 2.0F);
   }

   private void bt() {
      long timestamp = System.nanoTime();
      float amount2 = this.bx == 0L ? 0.0F : (float)(timestamp - this.bx) / 1.0E9F;
      this.bx = timestamp;

      for (int index = this.d.j(amount2); index > 0; index--) {
         float amount3 = this.d.bo();
         this.p.s(amount3);
         this.bs.s(amount3);
      }
   }

   private void b(Canvas canvas2, float amount4, float amount5) {
      float amount6 = Math.min(1.0F, Math.abs(this.p.jt) * 0.040000003F);
      float amount7 = 20.0F + amount6 * 10.0F;
      float amount8 = 20.0F - amount6 * 2.5F;
      float amount9 = amount4 + 1.0F + this.p.eg * 20.0F + (20.0F - amount7) / 2.0F;
      float amount10 = amount5 + 1.0F + (20.0F - amount8) / 2.0F;
      canvas2.a(amount9, amount10, amount7, amount8, 6.0F, ThemeColors.w(56), ThemeColors.w(20), 0, false);
      canvas2.a(amount9, amount10, amount7, amount8, 6.0F, canvas2.d(1.6F), ThemeColors.j(230));
      canvas2.a(amount9 + 3.0F, amount10 + 1.2F, amount7 - 6.0F, 1.6F, 0.8F, -1711276033, 16777215, 0, false);
   }

   private FontStyle a(Canvas canvas3) {
      float amount11 = 5.0F / canvas3.d(1.0F);
      if (this.b_recovered1[0] == null || this.hz != amount11) {
         this.b_recovered1[0] = new FontStyle(FontFace.MONO_500, amount11, 0.0F, true);
         this.hz = amount11;
      }

      return this.b_recovered1[0];
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.f = false;
      this.bx = 0L;
      MvHooks.hotbar = this::b;
      MvHooks.itemName = this::a;
   }

   private FontStyle b(Canvas canvas4) {
      float amount12 = 6.5F / canvas4.d(1.0F);
      if (this.a_recovered1[0] == null || this.ao != amount12) {
         this.a_recovered1[0] = new FontStyle(FontFace.MONO_700, amount12, -0.020000001F, true);
         this.ao = amount12;
      }

      return this.a_recovered1[0];
   }

   private void a(Canvas canvas5, PlayerEntity player2, ItemStack itemStack, float amount13, float amount14, float amount15, int value) {
      if ((Boolean)this.bi.a() && value >= 0) {
         FontStyle fontStyle = this.a(canvas5);
         canvas5.a(fontStyle, Integer.toString(value + 1), amount13 - 8.5F, amount14 - 4.5F, -2131495431);
      }

      if (!itemStack.isEmpty()) {
         if (itemStack.isDamageable() && itemStack.isDamaged()) {
            float amount16 = 1.0F - (float)itemStack.getDamage() / Math.max(1, itemStack.getMaxDamage());
            canvas5.a(amount13, amount14, 9.599999F, 1.1F, 1.0F, 872415231);
            canvas5.a(amount13, amount14, 9.599999F, 1.1F, Math.max(0.03F, amount16), i(amount16));
         }

         canvas5.a(itemStack, amount13 - 8.0F, amount14 - 8.0F, 16.0F);
         float cooldownProgress = player2.getItemCooldownManager().getCooldownProgress(itemStack, amount15);
         if (cooldownProgress > 0.0F) {
            canvas5.a(amount13, amount14, 8.0F, 8.0F, cooldownProgress, -1945431520);
         }

         if (itemStack.getCount() > 1) {
            FontStyle fontStyle2 = this.b(canvas5);
            String text = Integer.toString(itemStack.getCount());
            float amount17 = canvas5.b(fontStyle2, text);
            float amount18 = amount13 + 9.0F - amount17;
            float amount19 = amount14 + 8.5F;
            canvas5.a(fontStyle2, text, amount18 + 0.5F, amount19 + 0.5F, -1291845632);
            canvas5.a(fontStyle2, text, amount18, amount19, -657414);
         }
      }
   }

   private boolean b(DrawContext context, @Nullable RenderTickCounter tickCounter) {
      MinecraftClient instance = MinecraftClient.getInstance();
      PlayerEntity player3 = a(instance);
      if (player3 == null) {
         return false;
      }

      RenderBudget.a(RenderBudget.b("ui.hotbar"), ProfilingStage.GUI_EXTRACT);

      try {
         Canvas canvas6 = new Canvas(context);
         int selectedSlot = player3.getInventory().getSelectedSlot();
         if (!this.f) {
            this.f = true;
            this.p.a_method1(selectedSlot);
         }

         this.p.c(selectedSlot);
         this.bt();
         float amount20 = VanillaHudLayout.o(context.getScaledWindowWidth() / 2.0F - 91.0F + this.n.aj(), 182.0F, context.getScaledWindowWidth());
         float amount21 = VanillaHudLayout.o(context.getScaledWindowHeight() - 22.0F + this.n.bl(), 22.0F, context.getScaledWindowHeight());
         float amount22 = amount20 + 91.0F;
         float amount23 = amount21 + 22.0F;
         boolean enabled = this.b_recovered2.a() == HotbarFeature.Mode.GLASS;
         if (enabled) {
            boolean enabled2 = amount21 + 22.0F >= context.getScaledWindowHeight() - 0.5F;
            canvas6.b(amount20, amount21, 182.0F, enabled2 ? 24.0F : 22.0F, 9.0F, GlassStyle.b, 1.0F, enabled2 ? 192 : 0);

            for (int index2 = 1; index2 < 9; index2++) {
               canvas6.a(amount20 + 1.0F + index2 * 20.0F, amount21 + 11.0F, 0.6F, 1090519039, 1090519039, 0);
            }
         }

         this.b(canvas6, amount20, amount21);
         float tickProgress = instance.getRenderTickCounter().getTickProgress(false);

         for (int index3 = 0; index3 < 9; index3++) {
            this.a(canvas6, player3, player3.getInventory().getStack(index3), amount20 + 11.0F + index3 * 20.0F, amount21 + 11.0F, tickProgress, index3);
         }

         ItemStack offHandStack = player3.getOffHandStack();
         boolean enabled3 = player3.getMainArm().getOpposite() == Arm.LEFT;
         if (!offHandStack.isEmpty()) {
            float amount24 = enabled3 ? amount20 - 27.0F : amount20 + 182.0F + 5.0F;
            boolean enabled4 = amount21 + 22.0F >= context.getScaledWindowHeight() - 0.5F;
            if (enabled) {
               canvas6.b(amount24, amount21, 22.0F, enabled4 ? 24.0F : 22.0F, 8.0F, GlassStyle.b, 1.0F, enabled4 ? 192 : 0);
            }

            this.a(canvas6, player3, offHandStack, amount24 + 11.0F, amount21 + 11.0F, tickProgress, -1);
         }

         if (instance.options.getAttackIndicator().getValue() == AttackIndicator.HOTBAR) {
            float attackCooldownProgress = player3.getAttackCooldownProgress(0.0F);
            if (attackCooldownProgress < 1.0F) {
               float amount25 = enabled3 ? amount20 + 182.0F + 16.0F : amount20 - 16.0F;
               float amount26 = amount21 + 11.0F;
               canvas6.a(amount25, amount26, 7.0F, 1.6F, 1.0F, 1090519039);
               canvas6.a(amount25, amount26, 7.0F, 1.6F, Math.max(0.02F, attackCooldownProgress), ThemeColors.nh);
            }
         }

         this.di++;
         return true;
      } finally {
         RenderBudget.ht();
      }
   }

   @Override
   protected void ah() {
      MvHooks.hotbar = null;
      MvHooks.itemName = null;
   }

   private static @Nullable PlayerEntity a(MinecraftClient client2) {
      return client2.getCameraEntity() instanceof PlayerEntity player4 ? player4 : null;
   }

   public float cg() {
      return this.p.eg;
   }

   private boolean a(DrawContext context2, @Nullable RenderTickCounter tickCounter2) {
      MinecraftClient instance2 = MinecraftClient.getInstance();
      PlayerEntity player5 = a(instance2);
      if (player5 == null) {
         return false;
      }

      ItemStack selectedStack = player5.getInventory().getSelectedStack();
      long timestamp2 = System.nanoTime();
      if (!ItemStack.areItemsAndComponentsEqual(selectedStack, this.a_recovered2)) {
         this.a_recovered2 = selectedStack.copy();
         this.bz = selectedStack.isEmpty() ? 0L : timestamp2;
      }

      float amount27 = this.bz == 0L ? 99.0F : (float)(timestamp2 - this.bz) / 1.0E9F;
      this.bs.c(amount27 < 1.8F ? 1.0F : 0.0F);
      if (!(this.bs.eg < 0.01F) && !this.a_recovered2.isEmpty()) {
         RenderBudget.a(RenderBudget.b("ui.hotbar"), ProfilingStage.GUI_EXTRACT);

         try {
            Canvas canvas7 = new Canvas(context2);
            float amount28 = Math.max(0.0F, Math.min(1.0F, this.bs.eg));
            FontStyle fontStyle3 = FontStyle.a(FontFace.GOLOS_500, 8.0F / canvas7.d(1.0F));
            String string = this.a_recovered2.getName().getString();
            Integer colorValue = this.a_recovered2.getRarity().getFormatting().getColorValue();
            int value2 = colorValue != null && this.a_recovered2.getRarity().getFormatting() != Formatting.WHITE ? 0xFF000000 | colorValue : -657414;
            float amount29 = canvas7.b(fontStyle3, string);
            float amount30 = amount29 + 14.0F;
            float amount31 = 12.0F;
            float amount32 = context2.getScaledWindowWidth() / 2.0F - amount30 / 2.0F;
            float amount33 = context2.getScaledWindowHeight() - 61.0F + (1.0F - amount28) * 4.0F;
            canvas7.a(amount32, amount33, amount30, amount31, amount31 / 2.0F, GlassStyle.b, amount28);
            canvas7.a(fontStyle3, string, amount32 + 7.0F, canvas7.a(fontStyle3, amount33 + amount31 / 2.0F), Canvas.a(value2, amount28));
            return true;
         } finally {
            RenderBudget.ht();
         }
      } else {
         return true;
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.b_recovered2 = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", HotbarFeature.Mode.class, HotbarFeature.Mode.GLASS));
      this.bi = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".numbers", false));
      this.n = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 182.0F, 22.0F, (amount34, amount35, amount36) -> new float[]{amount34 / 2.0F - 91.0F, amount35 - 22.0F}).a();
   }

   public HotbarFeature() {
      super(FeatureDescriptor.b("ui.hotbar").a(FeatureCategory.INTERFACE).a("grid").a(0, 0).c("hotbar", "хотбар", "панель предметов").a(true).a());
      this.bs = SpringAnimation.b(0.0F, SpringPreset.SOFT);
      this.a_recovered2 = ItemStack.EMPTY;
      this.a_recovered1 = new FontStyle[1];
      this.b_recovered1 = new FontStyle[1];
      this.ao = -1.0F;
      this.hz = -1.0F;
   }

   public enum Mode {
      GLASS,
      MINIMAL;
   }
}
