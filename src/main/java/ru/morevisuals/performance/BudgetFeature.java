package ru.morevisuals.performance;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.render.ModRenderPipelines;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;

public final class BudgetFeature extends Feature {
   public static final String ey = "system.budget";
   private static SettingTypes.FloatSetting ar;
   private static final Logger i = LoggerFactory.getLogger("MoreVisuals");
   private static final MvHooks.GuiDraw a = new MvHooks.GuiDraw() {
      @Override
      public void passEnd() {
         try {
            GpuTimer.a_recovered1.eu();
         } catch (RuntimeException exception) {
            BudgetFeature.a(exception);
         }
      }

      @Override
      public void draw(RenderPipeline renderPipeline) {
         try {
            GpuTimer.a_recovered1.j(ModRenderPipelines.a(renderPipeline));
         } catch (RuntimeException exception2) {
            BudgetFeature.a(exception2);
         }
      }
   };

   @Override
   protected void ah() {
      MvHooks.frame = MvHooks.NO_FRAME;
      MvHooks.guiDraw = MvHooks.NO_GUI_DRAW;
      RenderBudget.fy();
   }

   public static float z() {
      return ar == null ? 3.0F : (Float)ar.a();
   }

   public BudgetFeature() {
      super(
         FeatureDescriptor.b("system.budget")
            .a(FeatureCategory.SETTINGS)
            .a("gauge")
            .a(0, 0)
            .b(false)
            .c("бюджет кадра", "что тормозит", "производительность", "фпс", "frame budget", "what lags", "performance", "fps")
            .a(true)
            .a()
      );
   }

   private static void hd() {
      try {
         RenderBudget.c();
      } catch (RuntimeException exception3) {
         a(exception3);
      }
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      RenderBudget.is();
      MvHooks.frame = BudgetFeature::hd;
      MvHooks.guiDraw = a;
   }

   @Override
   protected void a(ConfigManager configManager) {
      ar = (SettingTypes.FloatSetting)configManager.a_method105(new SettingTypes.FloatSetting("system.budget.limit", 1.0F, 8.0F, 3.0F, 0.5F));
   }

   private static void a(RuntimeException exception4) {
      i.error("MoreVisuals: the frame budget failed and was switched off", exception4);
      MvHooks.frame = MvHooks.NO_FRAME;
      MvHooks.guiDraw = MvHooks.NO_GUI_DRAW;
      ClientRuntime.a_method249().a("system.budget", exception4);
   }

   public static SettingTypes.FloatSetting b() {
      return ar;
   }
}
