package uwukozhurok.daamky.font;

public enum FontFace {
      GOLOS_400("GolosText-Regular.ttf", 48),
      GOLOS_500("GolosText-Medium.ttf", 48),
      GOLOS_700("GolosText-Bold.ttf", 48),
      UNBOUNDED_800("Unbounded-ExtraBold.ttf", 56),
      MONO_500("JetBrainsMono-Medium.ttf", 48),
      MONO_700("JetBrainsMono-Bold.ttf", 48);

   public final int kv;
   public final String dv;

   FontFace(String text, int value) {
      this.dv = text;
      this.kv = value;
   }

   public String ad() {
      return "/assets/qjangle/fonts/" + this.dv;
   }
}
