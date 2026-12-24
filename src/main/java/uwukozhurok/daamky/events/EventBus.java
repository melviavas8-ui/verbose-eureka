package uwukozhurok.daamky.events;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;

public final class EventBus {
   private final Map<Object, EventBus.Entry[]> u = new IdentityHashMap();
   private static final EventBus.Entry[] a = new EventBus.Entry[0];
   private long bb;

   public int a(EventKey eventKey) {
      EventBus.Entry[] values2 = (EventBus.Entry[])this.u.get(eventKey);
      return values2 == null ? 0 : values2.length;
   }

   private void a(EventBus.Entry entry) {
      if (!entry.eb) {
         entry.eb = true;
         EventBus.Entry[] orDefault = this.u.getOrDefault(entry.b_recovered2, a);
         int value = Arrays.asList(orDefault).indexOf(entry);
         if (value >= 0) {
            EventBus.Entry[] values3 = new EventBus.Entry[orDefault.length - 1];
            System.arraycopy(orDefault, 0, values3, 0, value);
            System.arraycopy(orDefault, value + 1, values3, value, orDefault.length - value - 1);
            if (values3.length == 0) {
               this.u.remove(entry.b_recovered2);
            } else {
               this.u.put(entry.b_recovered2, values3);
            }
         }
      }
   }

   public <T> Subscription a(EventKey<T> eventKey2, int value2, Consumer<T> consumer) {
      EventBus.Entry entry2 = new EventBus.Entry(eventKey2, value2, this.bb++, consumer);
      EventBus.Entry[] orDefault2 = this.u.getOrDefault(eventKey2, a);
      EventBus.Entry[] values4 = Arrays.copyOf(orDefault2, orDefault2.length + 1);
      values4[orDefault2.length] = entry2;
      Arrays.sort(values4, (entry3, entry4) -> entry3.le != entry4.le ? Integer.compare(entry4.le, entry3.le) : Long.compare(entry3.dq, entry4.dq));
      this.u.put(eventKey2, values4);
      return () -> this.a(entry2);
   }

   public <T> Subscription a(EventKey<T> eventKey3, Consumer<T> consumer2) {
      return this.a(eventKey3, 0, consumer2);
   }

   public int ag() {
      int value3 = 0;

      for (EventBus.Entry[] values5 : this.u.values()) {
         value3 += values5.length;
      }

      return value3;
   }

   public void a(EventKey eventKey4, Object result) {
      EventBus.Entry[] values6 = (EventBus.Entry[])this.u.get(eventKey4);
      if (values6 != null) {
         for (EventBus.Entry entry5 : values6) {
            if (!entry5.eb) {
               entry5.b_recovered1.accept(result);
            }
         }
      }
   }

   private static final class Entry {
      final int le;
      final long dq;
      final Consumer b_recovered1;
      boolean eb;
      final EventKey b_recovered2;

      Entry(EventKey eventKey5, int value4, long time, Consumer consumer3) {
         this.b_recovered2 = eventKey5;
         this.le = value4;
         this.dq = time;
         this.b_recovered1 = consumer3;
      }
   }
}
