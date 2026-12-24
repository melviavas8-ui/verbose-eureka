package uwukozhurok.daamky.core;

import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.events.Subscriptions;

public abstract class Feature {
   private final FeatureDescriptor a;

   public final String featureId() {
      return this.a.e;
   }

   public final FeatureDescriptor descriptor() {
      return this.a;
   }

   @Override
   public String toString() {
      return "Feature[" + this.a.e + "]";
   }

   protected void a(Subscriptions subscriptions) {
   }

   protected Feature(FeatureDescriptor featureDescriptor) {
      this.a = featureDescriptor;
   }

   protected void a(ConfigManager configManager) {
   }

   protected void ah() {
   }
}
