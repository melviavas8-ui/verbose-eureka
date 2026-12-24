package uwukozhurok.daamky.events;

@FunctionalInterface
public interface Subscription extends AutoCloseable {
   @Override
   void close();
}
