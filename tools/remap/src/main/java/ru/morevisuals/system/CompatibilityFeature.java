package ru.morevisuals.system;

import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.events.Subscriptions;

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
