package ru.morevisuals.hud;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.FeatureRegistry;
import ru.morevisuals.core.Feature;
import ru.morevisuals.font.FontManager;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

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

   public void a(DrawContext context, RenderTickCounter tickCounter, boolean enabled) {
      RenderBudget.a(0, ProfilingStage.GUI_EXTRACT);

      try {
         try {
            FontManager.ct();
         } catch (RuntimeException exception) {
         }

         if (!enabled && MinecraftClient.getInstance().options.hudHidden) {
            return;
         }

         Canvas canvas2 = null;

         for (int index2 = 0; index2 < this.e.size(); index2++) {
            Feature feature2 = (Feature)this.e.get(index2);
            if (this.b.c(feature2.featureId())) {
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

   public void d(DrawContext context2, RenderTickCounter tickCounter2) {
      this.a(context2, tickCounter2, false);
   }

   public static @Nullable HudManager a() {
      return a;
   }
}
