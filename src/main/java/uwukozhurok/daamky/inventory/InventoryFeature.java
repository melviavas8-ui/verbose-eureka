package uwukozhurok.daamky.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.Slot;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.system.ThemeFeature;

public final class InventoryFeature extends Feature implements QjangleHooks.Inventory {
   private SettingTypes.BooleanSetting bb;
   public static final String cw = "ui.inventory";
   private SettingTypes.BooleanSetting bz;
   private SettingTypes.BooleanSetting ao;
   private long fb;
   private static final float is = 0.21999998F;
   public int tp;
   private @Nullable Screen e;
   public int uv;

   @Override
   protected void a(Subscriptions subscriptions) {
      this.e = null;
      QjangleHooks.inventory = this;
   }

   @Override
   public boolean slot(GuiGraphics context, Slot slot2, boolean enabled) {
      if (!(Boolean)this.bz.a()) {
         return false;
      }

      if (enabled) {
         return true;
      }

      Canvas canvas2 = new Canvas(context);
      float amount = slot2.x - 1.0F;
      float amount2 = slot2.y - 1.0F;
      float amount3 = 18.0F;
      canvas2.b(amount, amount2, amount3, amount3, 3.5F, ThemeColors.w(112), 9.0F);
      canvas2.a(amount, amount2, amount3, amount3, 3.5F, 1090519039, 452984831, 60, false);
      canvas2.a(amount, amount2, amount3, amount3, 3.5F, 0.8F, ThemeColors.j(179));
      this.tp++;
      return true;
   }

   @Override
   protected void ah() {
      if (QjangleHooks.inventory == this) {
         QjangleHooks.inventory = null;
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.bb = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".blur", true));
      this.ao = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".grow", true));
      this.bz = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".slot", true));
   }

   @Override
   public void begin(GuiGraphics context2, Screen screen2) {
      float amount4 = this.ao.a() ? this.a(screen2) : 1.0F;
      float amount5 = 0.96000004F + 0.040000003F * amount4;
      Matrix3x2fStack matrices = context2.pose();
      matrices.pushMatrix();
      if (amount4 < 0.999F) {
         float amount6 = screen2.width / 2.0F;
         float amount7 = screen2.height / 2.0F;
         matrices.translate(amount6, amount7 + (1.0F - amount4) * 6.0F);
         matrices.scale(amount5, amount5);
         matrices.translate(-amount6, -amount7);
      }
   }

   @Override
   public boolean background(GuiGraphics context3, Screen screen3) {
      if (!(Boolean)this.bb.a()) {
         return false;
      }

      RenderBudget.a(RenderBudget.b("ui.inventory"), ProfilingStage.GUI_EXTRACT);

      try {
         ThemeFeature.Mode2 mode2 = ThemeFeature.a();
         new Canvas(context3).d(this.a(screen3), mode2 != ThemeFeature.Mode2.BLUR);
         this.uv++;
         return true;
      } finally {
         RenderBudget.ht();
      }
   }

   public InventoryFeature() {
      super(FeatureDescriptor.b("ui.inventory").a(FeatureCategory.MISC).a("grid").a(0, 1).c("inventory", "инвентарь", "сундук", "chest", "container", "blur").a(true).a());
   }

   private float a(Screen screen4) {
      long timestamp = System.nanoTime();
      if (screen4 != this.e) {
         this.e = screen4;
         this.fb = timestamp;
      }

      float amount8 = Math.min(1.0F, (float)(timestamp - this.fb) / 1.0E9F / 0.21999998F);
      return 1.0F - (1.0F - amount8) * (1.0F - amount8) * (1.0F - amount8);
   }

   @Override
   public void end(GuiGraphics context4, Screen screen5) {
      context4.pose().popMatrix();
   }
}
