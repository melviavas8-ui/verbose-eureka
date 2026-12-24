package uwukozhurok.daamky.events;

public final class EventKey<T> {
   private final String er;

   private EventKey(String text) {
      this.er = text;
   }

   public String bu() {
      return this.er;
   }

   @Override
   public String toString() {
      return "EventType[" + this.er + "]";
   }

   public static <T> EventKey<T> a(String text2) {
      return new EventKey<>(text2);
   }
}
