package uwukozhurok.daamky.policy;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;

public record PolicyRules(Set<PolicyCapability> denied, Map<String, Double> caps, Set<String> disabled, String message) {
   public static final PolicyRules b = new PolicyRules(EnumSet.noneOf(PolicyCapability.class), Map.of(), Set.of(), "");
   private static final int bx = 128;

   private static PolicyCapability a(String text) {
      try {
         return PolicyCapability.valueOf(text.toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException illegalArgumentException) {
         return null;
      }
   }

   public PolicyRules(Set<PolicyCapability> denied, Map<String, Double> caps, Set<String> disabled, String message) {
      denied = denied.isEmpty() ? Collections.unmodifiableSet(EnumSet.noneOf(PolicyCapability.class)) : Collections.unmodifiableSet(EnumSet.copyOf(denied));
      caps = Map.copyOf(caps);
      disabled = Set.copyOf(disabled);
      message = message == null ? "" : (message.length() > 128 ? message.substring(0, 128) : message);
      this.denied = denied;
      this.caps = caps;
      this.disabled = disabled;
      this.message = message;
   }

   public boolean di() {
      return this.denied.isEmpty() && this.caps.isEmpty() && this.disabled.isEmpty();
   }

   public static PolicyRules a(JsonObject jsonObject) {
      EnumSet enumSet = EnumSet.noneOf(PolicyCapability.class);
      HashMap entries = new HashMap();
      HashSet items = new HashSet();
      String text2 = "";
      if (jsonObject.has("flags")
         && ((jsonObject.get("flags").isJsonObject()))) {
         {
            Iterator iterator2 = jsonObject.getAsJsonObject("flags").entrySet().iterator();
         }

         for (Entry entry : jsonObject.getAsJsonObject("flags").entrySet()) {
            PolicyCapability policyCapability = a((String)entry.getKey());
            JsonElement jsonElement = (JsonElement)entry.getValue();
            if (policyCapability != null && jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isBoolean() && !jsonElement.getAsBoolean()) {
               {
                  enumSet.add(policyCapability);
               }
            }
         }
      }

      if (jsonObject.has("caps") && jsonObject.get("caps").isJsonObject()) {
         for (Entry entry2 : jsonObject.getAsJsonObject("caps").entrySet()) {
            JsonElement jsonElement2 = (JsonElement)entry2.getValue();
            if (jsonElement2.isJsonPrimitive() && jsonElement2.getAsJsonPrimitive().isNumber()) {
               entries.put((String)entry2.getKey(), jsonElement2.getAsDouble());
            }
         }
      }

      if (jsonObject.has("disabled") && jsonObject.get("disabled").isJsonArray()) {
         for (JsonElement jsonElement3 : jsonObject.getAsJsonArray("disabled")) {
            if (jsonElement3.isJsonPrimitive()) {
               {
                  items.add(jsonElement3.getAsString());
               }
            }
         }
      }

      if (jsonObject.has("message") && jsonObject.get("message").isJsonPrimitive()) {
         text2 = jsonObject.get("message").getAsString();
      }

      return new PolicyRules(enumSet, entries, items, text2);
   }
}
