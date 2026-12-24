package uwukozhurok.daamky.policy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;

public final class PolicyManager {
   private PolicyRules a = PolicyRules.b;
   private final List<Consumer> m = new ArrayList();

   public void dy() {
      {
         this.b(PolicyRules.b);
      }
   }

   public PolicyRules a() {
      return this.a;
   }

   public double a(String text, double amount) {
      Double result = (Double)this.a.caps().get(text);
      return result == null ? amount : Math.max(amount, result);
   }

   public void e(Consumer consumer) {
      this.m.add(consumer);
   }

   public double b(String text2, double amount2) {
      Double result2 = (Double)this.a.caps().get(text2);
      return result2 == null ? amount2 : Math.min(amount2, result2);
   }

   public boolean a(String text3, Set<PolicyCapability> items) {
      if (this.a.disabled().contains(text3)) {
         return false;
      }

      {
         Iterator iterator2 = items.iterator();
      }

      for (PolicyCapability policyCapability : items) {
         if (this.a.denied().contains(policyCapability)) {
            return false;
         }
      }

      return true;
   }

   public void b(PolicyRules policyRules) {
      this.a = policyRules == null ? PolicyRules.b : policyRules;

      for (Consumer consumer2 : this.m) {
         consumer2.accept(this.a);
      }
   }
}
