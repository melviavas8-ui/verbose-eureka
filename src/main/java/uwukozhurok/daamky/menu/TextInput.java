package uwukozhurok.daamky.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class TextInput {
   static final int es = 24;
   private long bm;
   public boolean cv;
   private final StringBuilder a = new StringBuilder();
   private final int qa;

   public boolean aj() {
      return this.cv && (System.currentTimeMillis() - this.bm) / 530L % 2L == 0L;
   }

   public TextInput() {
      this(24);
   }

   public boolean b(CharacterEvent charInput) {
      if (!this.cv) {
         return false;
      }

      int value = charInput.codepoint();
      if (!Character.isISOControl(value) && !Character.isWhitespace(value)) {
         if (this.a.length() < this.qa) {
            this.a.appendCodePoint(value);
         }

         this.bm = System.currentTimeMillis();
         return true;
      } else {
         return true;
      }
   }

   public String as() {
      return this.a.toString();
   }

   public void af(String text) {
      this.a.setLength(0);
      this.a.append(text, 0, Math.min(text.length(), this.qa));
      this.bm = System.currentTimeMillis();
   }

   public boolean a(KeyEvent keyInput) {
      if (!this.cv) {
         return false;
      }

      boolean enabled = (keyInput.modifiers() & 10) != 0;
      switch (keyInput.key()) {
         case 86:
            if (!enabled) {
               return true;
            }

            String clipboard = Minecraft.getInstance().keyboardHandler.getClipboard();
            int value2 = 0;

            while (value2 < clipboard.length() && this.a.length() < this.qa) {
               int value3 = clipboard.codePointAt(value2);
               value2 += Character.charCount(value3);
               if (!Character.isISOControl(value3) && !Character.isWhitespace(value3)) {
                  this.a.appendCodePoint(value3);
               }
            }
            break;
         case 256:
         case 257:
         case 335:
            return false;
         case 259:
            if (enabled) {
               this.a.setLength(0);
            } else if (this.a.length() > 0) {
               this.a.setLength(this.a.offsetByCodePoints(this.a.length(), -1));
            }
            break;
         default:
            return true;
      }

      this.bm = System.currentTimeMillis();
      return true;
   }

   public void b() {
      this.a.setLength(0);
      this.bm = System.currentTimeMillis();
   }

   public TextInput(int value4) {
      this.bm = System.currentTimeMillis();
      this.qa = value4;
   }
}
