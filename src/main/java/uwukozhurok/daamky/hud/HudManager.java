package uwukozhurok.daamky.hud;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontManager;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public final class HudManager {
   private final int[] z;
   private final List e = new ArrayList();
   private final FeatureRegistry b;
   private static @Nullable HudManager a;

   public HudManager(FeatureRegistry featureRegistry) {
      this.b = featureRegistry;

      for (Feature feature : featureRegistry.b()) {
         if (feature instanceof HudRenderer) {
            this.e.add(feature);
         }
      }

      this.z = new int[this.e.size()];

      for (int index = 0; index < this.z.length; index++) {
         this.z[index] = RenderBudget.b(((Feature)this.e.get(index)).featureId());
      }

      a = this;
   }

   public void a(GuiGraphics context, DeltaTracker tickCounter, boolean enabled) {
      RenderBudget.a(0, ProfilingStage.GUI_EXTRACT);

      try {
         try {
            FontManager.ct();
         } catch (RuntimeException exception) {
         }

         if (!enabled && Minecraft.getInstance().options.hideGui) {
            return;
         }

         Canvas canvas2 = null;
         boolean editing = VanillaHudLayout.editing();

         for (int index2 = 0; index2 < this.e.size(); index2++) {
            Feature feature2 = (Feature)this.e.get(index2);
            boolean active = this.b.c(feature2.featureId());
            if (editing || !active) VanillaHudLayout.clearBounds(feature2.featureId());
            if (active) {
               if (canvas2 == null) {
                  canvas2 = new Canvas(context);
               }

               RenderBudget.a(this.z[index2], ProfilingStage.GUI_EXTRACT);

               try {
                  ((HudRenderer)feature2).a(canvas2, tickCounter);
               } catch (RuntimeException exception2) {
                  this.b.a(feature2.featureId(), exception2);
               } finally {
                  RenderBudget.ht();
               }
            }
         }
      } finally {
         RenderBudget.ht();
      }
   }

   public void d(GuiGraphics context2, DeltaTracker tickCounter2) {
      this.a(context2, tickCounter2, false);
   }

   public static @Nullable HudManager a() {
      return a;
   }
}
