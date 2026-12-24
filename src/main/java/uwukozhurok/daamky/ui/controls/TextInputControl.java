package uwukozhurok.daamky.ui.controls;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.icons.Icon;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.Element;
import uwukozhurok.daamky.ui.layout.UiContext;
import uwukozhurok.daamky.ui.layout.TextMetrics;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.LayoutMetrics;

public class TextInputControl extends Element {
   private float cw;
   private @Nullable Consumer<Boolean> c_recovered1;
   private final Consumer<String> d;
   private static final FontStyle ed = FontStyle.a(FontFace.GOLOS_500, 14.0F);
   private int qq;
   private final SpringAnimation t;
   private static final float lh = 38.0F;
   private int vw;
   private static final float rz = 36.0F;
   private final @Nullable Icon a;
   private static final float l = 14.0F;
   private int on;
   private long cl;
   private final StringBuilder c_recovered2 = new StringBuilder();
   private int gu;
   private final Supplier<String> j;
   private long dh;

   @Override
   public boolean a_method57(LayoutMetrics layoutMetrics) {
      if (layoutMetrics.ey != 0) {
         return false;
      }

      this.c(this.k(layoutMetrics.bm), layoutMetrics.bg());
      return true;
   }

   private int n(int value) {
      int value2 = value;

      while (value2 > 0 && !Character.isLetterOrDigit(this.c_recovered2.charAt(value2 - 1))) {
         value2--;
      }

      while (value2 > 0 && Character.isLetterOrDigit(this.c_recovered2.charAt(value2 - 1))) {
         value2--;
      }

      return value2;
   }

   public String d() {
      return this.c_recovered2.toString();
   }

   @Override
   public boolean c(int value3) {
      if (this.vw != 0) {
         boolean enabled = value3 == this.vw && System.currentTimeMillis() < this.dh;
         this.vw = 0;
         if (enabled) {
            return true;
         }
      }

      if (Character.isISOControl(value3)) {
         return false;
      }

      this.v(new String(Character.toChars(value3)));
      return true;
   }

   @Override
   public boolean e(int value4, int value5) {
      boolean enabled2 = (value5 & 2) != 0 || (value5 & 8) != 0;
      boolean enabled3 = (value5 & 1) != 0;
      switch (value4) {
         case 65:
            if (!enabled2) {
               return true;
            }

            this.on = 0;
            this.gu = this.c_recovered2.length();
            break;
         case 67:
         case 88:
            if (!enabled2) {
               return true;
            }

            if (this.i()) {
               Minecraft.getInstance().keyboardHandler.setClipboard(this.c_recovered2.substring(Math.min(this.gu, this.on), Math.max(this.gu, this.on)));
               if (value4 == 88) {
                  this.el();
                  this.dq();
               }
            }
            break;
         case 86:
            if (!enabled2) {
               return true;
            }

            String text = Minecraft.getInstance().keyboardHandler.getClipboard().replaceAll("[\\r\\n\\t]+", " ");
            this.v(text);
            break;
         case 256:
            if (this.c_recovered2.length() == 0) {
               return false;
            }

            this.c_recovered2.setLength(0);
            this.gu = this.on = 0;
            this.dq();
            break;
         case 259:
            if (this.i()) {
               this.el();
            } else {
               if (this.gu <= 0) {
                  return true;
               }

               int value6 = enabled2 ? this.n(this.gu) : this.gu - 1;
               this.c_recovered2.delete(value6, this.gu);
               this.gu = this.on = value6;
            }

            this.dq();
            break;
         case 261:
            if (this.i()) {
               this.el();
            } else {
               if (this.gu >= this.c_recovered2.length()) {
                  return true;
               }

               this.c_recovered2.delete(this.gu, enabled2 ? this.h(this.gu) : this.gu + 1);
            }

            this.dq();
            break;
         case 262:
            this.c(this.i() && !enabled3 ? Math.max(this.gu, this.on) : (enabled2 ? this.h(this.gu) : this.gu + 1), enabled3);
            break;
         case 263:
            this.c(this.i() && !enabled3 ? Math.min(this.gu, this.on) : (enabled2 ? this.n(this.gu) : this.gu - 1), enabled3);
            break;
         case 268:
            this.c(0, enabled3);
            break;
         case 269:
            this.c(this.c_recovered2.length(), enabled3);
            break;
         default:
            return value4 >= 32 && value4 < 256 && !enabled2;
      }

      return true;
   }

   private void v(String text2) {
      if (this.i()) {
         this.el();
      }

      int value7 = this.qq - this.c_recovered2.length();
      if (value7 > 0) {
         String text3 = text2.length() > value7 ? text2.substring(0, value7) : text2;
         this.c_recovered2.insert(this.gu, text3);
         this.gu = this.gu + text3.length();
         this.on = this.gu;
         this.dq();
      }
   }

   private void dq() {
      this.cl = System.currentTimeMillis();
      this.d.accept(this.c_recovered2.toString());
   }

   private void el() {
      int value8 = Math.min(this.gu, this.on);
      int value9 = Math.max(this.gu, this.on);
      this.c_recovered2.delete(value8, value9);
      this.gu = this.on = value8;
   }

   @Override
   public void p_method191(float amount) {
      this.t.c(this.m_method54() ? 1.0F : 0.0F);
      this.t.s(amount);
      if (TextMetrics.a_method38(ed)) {
         float amount2 = Math.max(10.0F, this.bounds.qu - 38.0F - 14.0F);
         float amount3 = TextMetrics.a(ed, this.c_recovered2.substring(0, this.gu));
         if (amount3 - this.cw > amount2) {
            this.cw = amount3 - amount2;
         }

         if (amount3 - this.cw < 0.0F) {
            this.cw = amount3;
         }

         this.cw = Math.max(0.0F, Math.min(this.cw, Math.max(0.0F, TextMetrics.a(ed, this.c_recovered2.toString()) - amount2)));
      }

      super.p_method191(amount);
   }

   @Override
   public String ci() {
      return this.c_recovered2.length() > 0 ? this.c_recovered2.toString() : (String)this.j.get();
   }

   @Override
   public void m(boolean enabled4) {
      Consumer<Boolean> c_recovered12 = this.c_recovered1;
      if (c_recovered12 != null) {
         c_recovered12.accept(enabled4);
      }
   }

   private boolean i() {
      return this.gu != this.on;
   }

   @Override
   protected void a(float amount4, float amount5, float[] values) {
      values[0] = 240.0F;
      values[1] = 36.0F;
   }

   private int h(int value10) {
      int value11 = value10;
      int value12 = this.c_recovered2.length();

      while (value11 < value12 && !Character.isLetterOrDigit(this.c_recovered2.charAt(value11))) {
         value11++;
      }

      while (value11 < value12 && Character.isLetterOrDigit(this.c_recovered2.charAt(value11))) {
         value11++;
      }

      return value11;
   }

   @Override
   public void a_method58(LayoutMetrics layoutMetrics2) {
      this.c(this.k(layoutMetrics2.bm), true);
   }

   @Override
   protected void e(UiContext uiContext) {
      Canvas canvas2 = uiContext.a;
      float amount6 = uiContext.gr;
      float amount7 = this.bounds.tx;
      float amount8 = this.bounds.r() - 18.0F;
      float amount9 = this.bounds.qu;
      float amount10 = Math.max(0.0F, this.t.eg);
      float amount11 = 18.0F;
      if (amount10 > 0.01F) {
         canvas2.b(amount7 * amount6, amount8 * amount6, amount9 * amount6, 36.0F * amount6, amount11 * amount6, ThemeColors.w(Math.round(85.0F * amount10)), 10.0F);
      }

      canvas2.a(
         amount7 * amount6, amount8 * amount6, amount9 * amount6, 36.0F * amount6, amount11 * amount6, ThemeColors.a(486539263, 620756991, amount10), ThemeColors.a(285212671, 385875967, amount10), 36, false
      );
      canvas2.c(amount7 * amount6, amount8 * amount6, amount9 * amount6, 36.0F * amount6, amount11 * amount6);
      if (amount10 > 0.01F) {
         canvas2.a(amount7 * amount6, amount8 * amount6, amount9 * amount6, 36.0F * amount6, amount11 * amount6, 1.3F * amount6, ThemeColors.w(Math.round(179.0F * amount10)));
      }

      if (this.a != null) {
         float amount12 = 17.0F;
         canvas2.a(this.a, (amount7 + 14.0F) * amount6, (this.bounds.r() - amount12 / 2.0F) * amount6, amount12 * amount6, ThemeColors.a(ThemeColors.ua, ThemeColors.nh, amount10));
      }

      if (TextMetrics.a_method38(ed)) {
         float amount13 = amount7 + 38.0F;
         float amount14 = Math.max(10.0F, amount9 - 38.0F - 14.0F);
         float amount15 = canvas2.a(ed, this.bounds.r() * amount6);
         canvas2.b(amount13 * amount6, amount8 * amount6, amount14 * amount6, 36.0F * amount6);

         try {
            if (this.c_recovered2.length() == 0) {
               canvas2.a(ed, (String)this.j.get(), amount13 * amount6, amount15, ThemeColors.na);
            } else {
               String text4 = this.c_recovered2.toString();
               if (this.i()) {
                  float amount16 = TextMetrics.a(ed, text4.substring(0, Math.min(this.gu, this.on))) - this.cw;
                  float amount17 = TextMetrics.a(ed, text4.substring(0, Math.max(this.gu, this.on))) - this.cw;
                  canvas2.a(
                     (amount13 + amount16) * amount6,
                     (this.bounds.r() - 10.0F) * amount6,
                     (amount17 - amount16) * amount6,
                     20.0F * amount6,
                     3.0F * amount6,
                     ThemeColors.w(89),
                     ThemeColors.w(77),
                     0,
                     false
                  );
               }

               canvas2.a(ed, text4, (amount13 - this.cw) * amount6, amount15, -788999);
            }

            boolean enabled5 = (System.currentTimeMillis() - this.cl) / 530L % 2L == 0L;
            if (this.m_method54() && enabled5) {
               float amount18 = TextMetrics.a(ed, this.c_recovered2.substring(0, this.gu)) - this.cw;
               canvas2.a(
                  (amount13 + amount18 - 0.8F) * amount6, (this.bounds.r() - 9.0F) * amount6, 1.8F * amount6, 18.0F * amount6, 0.9F * amount6, ThemeColors.ws, ThemeColors.nh, 0, false
               );
            }
         } finally {
            canvas2.bm();
         }
      }
   }

   private void c(int value13, boolean enabled6) {
      this.gu = Math.max(0, Math.min(this.c_recovered2.length(), value13));
      if (!enabled6) {
         this.on = this.gu;
      }

      this.cl = System.currentTimeMillis();
   }

   public void l(int value14) {
      this.vw = value14;
      this.dh = System.currentTimeMillis() + 300L;
   }

   public void as(String text5) {
      this.c_recovered2.setLength(0);
      this.c_recovered2.append(text5, 0, Math.min(text5.length(), this.qq));
      this.gu = this.on = this.c_recovered2.length();
      this.dq();
   }

   private int k(float amount19) {
      float amount20 = amount19 - (this.bounds.tx + 38.0F) + this.cw;
      if (!(amount20 <= 0.0F) && TextMetrics.a_method38(ed)) {
         for (int index = 1; index <= this.c_recovered2.length(); index++) {
            float amount21 = TextMetrics.a(ed, this.c_recovered2.substring(0, index - 1));
            float amount22 = TextMetrics.a(ed, this.c_recovered2.substring(0, index));
            if (amount20 < (amount21 + amount22) * 0.5F) {
               return index - 1;
            }
         }

         return this.c_recovered2.length();
      } else {
         return 0;
      }
   }

   public TextInputControl a(Consumer<Boolean> consumer) {
      this.c_recovered1 = consumer;
      return this;
   }

   public TextInputControl(Supplier<String> supplier, @Nullable Icon icon, Consumer<String> consumer2) {
      this.t = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      this.qq = 64;
      this.cl = System.currentTimeMillis();
      this.j = supplier;
      this.a = icon;
      this.d = consumer2;
      this.c(true);
   }
}
