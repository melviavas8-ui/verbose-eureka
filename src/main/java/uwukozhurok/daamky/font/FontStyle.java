package uwukozhurok.daamky.font;

import uwukozhurok.daamky.core.ClientSettings;

public record FontStyle(FontFace face, float size, float tracking, boolean tabular) {
   public float size() {
      return this.size * ClientSettings.tw;
   }

   public FontStyle a(float amount) {
      return new FontStyle(this.face, this.size, amount, this.tabular);
   }

   public FontStyle a() {
      return new FontStyle(this.face, this.size, this.tracking, true);
   }

   public static FontStyle a(FontFace fontFace, float amount2) {
      return new FontStyle(fontFace, amount2, 0.0F, false);
   }
}
