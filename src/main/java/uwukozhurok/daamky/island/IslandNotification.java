package uwukozhurok.daamky.island;

import org.jspecify.annotations.Nullable;

public final class IslandNotification {
   String c;
   public final int rz;
   final long dw;
   public final String et;
   IslandNotification.Mode a_recovered1;
   @Nullable String ch;
   long an;
   public final float kh;
   public final @Nullable String bz;
   public final IslandNotification.Preset a_recovered2;
   int nx = 1;

   public @Nullable String e() {
      return this.ch;
   }

   public int as() {
      return this.nx;
   }

   public IslandNotification.Mode a() {
      return this.a_recovered1;
   }

   public static IslandNotification a(
      String text, int value, float amount, IslandNotification.Preset preset, @Nullable String text2, String text3, @Nullable String text4, IslandNotification.Mode mode
   ) {
      return new IslandNotification(text, value, amount, preset, text2, text3, text4, mode);
   }

   private IslandNotification(String text5, int value2, float amount2, IslandNotification.Preset preset2, @Nullable String text6, String text7, @Nullable String text8, IslandNotification.Mode mode2) {
      this.dw = System.nanoTime();
      this.et = text5;
      this.rz = value2;
      this.kh = amount2;
      this.a_recovered2 = preset2;
      this.bz = text6;
      this.c = text7;
      this.ch = text8;
      this.a_recovered1 = mode2;
   }

   public String bk() {
      return this.c;
   }

   public enum Preset {
      COMPACT,
      REGULAR;
   }

   public enum Mode {
      SWITCH_ON,
      SWITCH_OFF,
      MENTION,
      INFO;
   }
}
