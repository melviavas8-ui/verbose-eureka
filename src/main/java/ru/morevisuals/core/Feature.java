package ru.morevisuals.core;

import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.events.Subscriptions;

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
