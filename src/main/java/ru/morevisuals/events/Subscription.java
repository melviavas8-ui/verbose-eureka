package ru.morevisuals.events;

@FunctionalInterface
public interface Subscription extends AutoCloseable {
   @Override
   void close();
}
