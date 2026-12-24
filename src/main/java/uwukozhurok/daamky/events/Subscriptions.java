package uwukozhurok.daamky.events;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class Subscriptions implements AutoCloseable {
   private final List<Subscription> p = new ArrayList();
   private boolean du;
   private final EventBus a;

   public Subscriptions(EventBus eventBus) {
      this.a = eventBus;
   }

   public boolean bm() {
      return this.du;
   }

   public <T> Subscriptions a(EventKey<T> eventKey, int value, Consumer<T> consumer) {
      if (this.du) {
         throw new IllegalStateException("scope is closed");
      }

      this.p.add(this.a.a(eventKey, value, consumer));
      return this;
   }

   @Override
   public void close() {
      if (!this.du) {
         this.du = true;

         for (int index = this.p.size() - 1; index >= 0; index--) {
            ((Subscription)this.p.get(index)).close();
         }

         this.p.clear();
      }
   }

   public Subscriptions a(Subscription subscription) {
      if (this.du) {
         subscription.close();
         return this;
      } else {
         this.p.add(subscription);
         return this;
      }
   }

   public <T> Subscriptions a(EventKey<T> eventKey2, Consumer<T> consumer2) {
      return this.a(eventKey2, 0, consumer2);
   }
}
