package ru.morevisuals.core;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public final class TaskExecutors {
   private static final ScheduledExecutorService c = Executors.newSingleThreadScheduledExecutor(a("MoreVisuals IO", 5));
   private static final ExecutorService b = Executors.newFixedThreadPool(2, a("MoreVisuals Worker", 1));

   private TaskExecutors() {
   }

   private static ThreadFactory a(String text, int value) {
      AtomicInteger atomicInteger = new AtomicInteger();
      return runnable -> {
         Thread thread = new Thread(runnable, text + " #" + atomicInteger.incrementAndGet());
         thread.setDaemon(true);
         thread.setPriority(value);
         return thread;
      };
   }

   public static ScheduledExecutorService a_method242() {
      return c;
   }

   public static ExecutorService a_method243() {
      return b;
   }
}
