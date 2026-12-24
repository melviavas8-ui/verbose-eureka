package uwukozhurok.daamky.player;

import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;

public final class AutoSprintFeature extends Feature {
   public static volatile boolean en;
   public int iy;
   public static final String cc = "player.auto_sprint";

   @Override
   protected void ah() {
      QjangleHooks.sprint = null;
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
      QjangleHooks.sprint = new QjangleHooks.Sprint() {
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
