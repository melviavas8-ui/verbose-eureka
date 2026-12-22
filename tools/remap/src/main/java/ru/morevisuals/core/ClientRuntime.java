package ru.morevisuals.core;

import ru.morevisuals.config.ConfigFiles;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.events.EventBus;
import ru.morevisuals.policy.PolicyManager;

public final class ClientRuntime {
   private static volatile ClientRuntime.Data a;

   public static ConfigManager a_method244() {
      return a_method250().settings();
   }

   public static StartupTracker a_method245() {
      return a_method250().safeMode();
   }

   public static EventBus a_method246() {
      return a_method250().bus();
   }

   public static void a(ClientRuntime.Data data) {
      if (a != null) {
         throw new IllegalStateException("MoreVisuals is already started");
      }

      a = data;
   }

   private ClientRuntime() {
   }

   public static boolean u() {
      return a != null;
   }

   public static ConfigFiles a_method247() {
      return a_method250().config();
   }

   public static PolicyManager a_method248() {
      return a_method250().policy();
   }

   public static FeatureRegistry a_method249() {
      return a_method250().features();
   }

   private static ClientRuntime.Data a_method250() {
      ClientRuntime.Data data2 = a;
      if (data2 == null) {
         throw new IllegalStateException("MoreVisuals is not started yet");
      } else {
         return data2;
      }
   }

   public record Data(ConfigFiles config, ConfigManager settings, EventBus bus, PolicyManager policy, FeatureRegistry features, StartupTracker safeMode) {
   }
}
