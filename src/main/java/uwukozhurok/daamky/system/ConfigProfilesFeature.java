package uwukozhurok.daamky.system;

import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.events.Subscriptions;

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
