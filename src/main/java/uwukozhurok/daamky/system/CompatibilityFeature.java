package uwukozhurok.daamky.system;

import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.events.Subscriptions;

public final class CompatibilityFeature extends Feature {
   public static final String fj = "system.compat";

   @Override
   protected void a(ConfigManager configManager) {
   }

   @Override
   protected void a(Subscriptions subscriptions) {
   }

   public CompatibilityFeature() {
      super(
         FeatureDescriptor.b("system.compat")
            .a(FeatureCategory.SETTINGS)
            .a("monitor")
            .a(0, 0)
            .b(false)
            .a(true)
            .c("compat", "совместимость", "моды", "конфликты", "sodium", "iris", "optifabric", "mods")
            .a()
      );
   }
}
