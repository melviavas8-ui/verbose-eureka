package uwukozhurok.daamky.ui.layout;

public final class UiFeedback {
   public static final UiFeedback.Handler b = (state, amount) -> {};
   public static volatile UiFeedback.Handler a = b;

   private UiFeedback() {
   }

   public static void a(UiFeedback.State state2) {
      a.b(state2, 1.0F);
   }

   public static void a(UiFeedback.State state3, float amount2) {
      a.b(state3, amount2);
   }

   @FunctionalInterface
   public interface Handler {
      void b(UiFeedback.State state4, float amount3);
   }

   public enum State {
      HOVER,
      PRESS,
      TOGGLE_ON,
      TOGGLE_OFF,
      SLIDER_TICK,
      EXPAND,
      COLLAPSE,
      OPEN,
      CLOSE,
      SNAP,
      SUCCESS,
      ERROR,
      DROP,
      HIT_GLASS,
      HIT_PUNCH,
      HIT_DROP,
      HIT_ZAP,
      HIT_CRIT;
   }
}
