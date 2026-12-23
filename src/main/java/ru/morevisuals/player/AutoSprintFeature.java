package ru.morevisuals.player;

import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;

public final class AutoSprintFeature extends Feature {
   public static volatile boolean en;
   public int iy;
   public static final String cc = "player.auto_sprint";

   @Override
   protected void ah() {
      MvHooks.sprint = null;
   }

   public AutoSprintFeature() {
      super(
         FeatureDescriptor.b("player.auto_sprint")
            .a(FeatureCategory.MOVEMENT)
            .a("wave")
            .a(0, 0)
            .c("autosprint", "auto sprint", "toggle sprint", "sprint", "авто-бег", "автобег", "бег", "спринт")
            .a()
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      MvHooks.sprint = new MvHooks.Sprint() {
         @Override
         public boolean hold() {
            AutoSprintFeature.this.iy++;
            return true;
         }

         @Override
         public boolean forward() {
            return AutoSprintFeature.en;
         }
      };
   }
}
