package uwukozhurok.daamky.render.geometry;

import uwukozhurok.daamky.ui.layout.ThemeColors;

public enum EffectColor implements ColorProvider {
   CHROME(13226979),
   ICE(8381439),
   GOLD(16762458),
   ROSE(16744360),
   MINT(6219444),
   VIOLET(11832575),
   EMBER(16747084),
   THEME(-1),
   RAINBOW(-2);

   private final int xd;

   EffectColor(int value) {
      this.xd = value;
   }

   @Override
   public int aa() {
      return switch (this) {
         case THEME -> ThemeColors.nh & 16777215;
         case VIOLET -> ThemeColors.a((float)(System.nanoTime() / 1.0E9 * 0.07999999999999999 % 1.0), 0.55F, 1.0F) & 16777215;
         default -> this.xd;
      };
   }
}
