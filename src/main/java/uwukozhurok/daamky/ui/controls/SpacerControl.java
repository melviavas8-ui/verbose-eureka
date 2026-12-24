package uwukozhurok.daamky.ui.controls;

import java.util.function.Supplier;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.ElementStyle;
import uwukozhurok.daamky.ui.layout.TextMetrics;

public class SpacerControl extends Element {
   private String dc;
   private boolean c;
   private int ag;
   private FontStyle cm;
   private ElementStyle.Alignment d = ElementStyle.Alignment.START;
   private final Supplier g;
   private String fo = "";

   public SpacerControl a(FontStyle fontStyle) {
      this.cm = fontStyle;
      this.io();
      return this;
   }

   @Override
   public String ci() {
      return (String)this.g.get();
   }

   public SpacerControl(Supplier supplier, FontStyle fontStyle2, int value) {
      this.dc = "";
      this.g = supplier;
      this.cm = fontStyle2;
      this.ag = value;
   }

   @Override
   protected void a(float amount, float amount2, float[] values) {
      this.fo = (String)this.g.get();
      this.c = TextMetrics.a_method38(this.cm);
      values[0] = TextMetrics.a(this.cm, this.fo);
      values[1] = this.cm.size() * 1.3F;
   }

   public String t() {
      return (String)this.g.get();
   }

   private String b(String text, float amount3) {
      if (TextMetrics.a(this.cm, text) <= amount3 + 0.5F) {
         return text;
      }

      int value2 = text.length();

      while (value2 > 1 && TextMetrics.a(this.cm, text.substring(0, value2) + "…") > amount3) {
         value2--;
      }

      return text.substring(0, value2).stripTrailing() + "…";
   }

   public static SpacerControl a(String text2, FontStyle fontStyle3, int value3) {
      return new SpacerControl(() -> text2, fontStyle3, value3);
   }

   @Override
   public void p_method191(float amount4) {
      String text3 = (String)this.g.get();
      if (!text3.equals(this.fo) || !this.c && TextMetrics.a_method38(this.cm)) {
         this.io();
      }

      super.p_method191(amount4);
   }

   public SpacerControl a(int value4) {
      this.ag = value4;
      return this;
   }

   public SpacerControl a(ElementStyle.Alignment alignment) {
      this.d = alignment;
      return this;
   }

   @Override
   protected void r_method50() {
      this.dc = this.b(this.fo, this.bounds.qu);
   }

   @Override
   protected void e(UiContext uiContext) {
      if (TextMetrics.a_method38(this.cm)) {
         Canvas canvas2 = uiContext.a;
         float amount5 = uiContext.gr;
         float amount6 = TextMetrics.a(this.cm, this.dc);

         float amount7 = switch (this.d) {
            case CENTER -> this.bounds.tx + (this.bounds.qu - amount6) * 0.5F;
            case END -> this.bounds.ba() - amount6;
            default -> this.bounds.tx;
         };
         canvas2.a(this.cm, this.dc, amount7 * amount5, canvas2.a(this.cm, this.bounds.r() * amount5), this.co() ? 1123284473 : this.ag);
      }
   }
}
