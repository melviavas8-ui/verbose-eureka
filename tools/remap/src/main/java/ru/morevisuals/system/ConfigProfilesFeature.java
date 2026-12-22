package ru.morevisuals.system;

import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.events.Subscriptions;

public final class ConfigProfilesFeature extends Feature {
   public static final String ed = "system.configs";

   @Override
   protected void a(Subscriptions subscriptions) {
   }

   public ConfigProfilesFeature() {
      super(
         FeatureDescriptor.b("system.configs").a(FeatureCategory.SETTINGS).a("grid").a(0, 0).b(false).a(true).c("configs", "конфиги", "профили", "профиль", "код", "profiles").a()
      );
   }

   @Override
   protected void a(ConfigManager configManager) {
   }
}
