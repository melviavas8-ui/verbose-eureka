package uwukozhurok.daamky.animation;

public enum SpringPreset {
      SOFT(170.0F, 26.0F),
      SNAPPY(380.0F, 30.0F),
      BOUNCY(260.0F, 16.0F),
      JELLY(140.0F, 9.0F),
      STIFF(600.0F, 48.0F);

   public final float fl;
   public final float rx;

   SpringPreset(float amount, float amount2) {
      this.rx = amount;
      this.fl = amount2;
   }
}
