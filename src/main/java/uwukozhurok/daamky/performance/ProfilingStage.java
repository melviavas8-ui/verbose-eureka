package uwukozhurok.daamky.performance;

public enum ProfilingStage {
      TICK("F0", "tick"),
      FRAME_BEGIN("F1", "frame_begin"),
      WORLD("F2", "world"),
      POST_WORLD("F3", "post_world"),
      GUI_EXTRACT("F4", "gui_extract"),
      GUI_RENDER("F5", "gui_render"),
      OVERLAY("F6", "overlay"),
      CAPTURE("F7", "capture");

   public static final ProfilingStage[] b = values();
   public static final int md = b.length;
   public final String fa;
   public final String es;

   ProfilingStage(String text, String text2) {
      this.fa = text;
      this.es = text2;
   }
}
