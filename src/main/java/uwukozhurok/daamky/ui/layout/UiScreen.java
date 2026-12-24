package uwukozhurok.daamky.ui.layout;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.loader.NarratorDuck;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;

public abstract class UiScreen extends Screen {
   protected @Nullable UiInput c;
   private long df;

   @Override
   public boolean mouseReleased(MouseButtonEvent click) {
      return this.c != null && this.c.a(a(click.x()), a(click.y()), click.button(), this.g(click.modifiers()));
   }

   protected int bm() {
      return 0;
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
      if (this.c != null) {
         this.c.q(this.g(click.modifiers()));
         this.c.d_method61(a(click.x()), a(click.y()));
      }

      return true;
   }

   private static float a(double amount) {
      return (float)(amount / Canvas.j());
   }

   @Override
   public void render(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      RenderBudget.a(this.bm(), ProfilingStage.GUI_EXTRACT);

      try {
         this.a(context);
      } finally {
         RenderBudget.ht();
      }
   }

   private void a(GuiGraphics context2) {
      long timestamp = System.nanoTime();
      float amount2 = this.df == 0L ? 0.0F : Math.min(0.05F, (float)(timestamp - this.df) / 1.0E9F);
      this.df = timestamp;
      UiInput uiInput = this.c;
      if (uiInput != null) {
         Canvas canvas2 = new Canvas(context2);
         float amount3 = canvas2.d(1.0F);
         uiInput.a(this.width / amount3, this.height / amount3);
         uiInput.h(amount2);
         this.a(context2, canvas2, amount2);
         uiInput.c(canvas2, amount3, this.minecraft.getWindow().getGuiScale());
      }
   }

   @Override
   public boolean charTyped(CharacterEvent input) {
      return this.c != null && this.c.h(input.codepoint()) || super.charTyped(input);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      return this.c != null && this.c.b(a(click.x()), a(click.y()), click.button(), this.g(click.modifiers()));
   }

   @Override
   protected void init() {
      this.df = 0L;
      if (this.c == null) {
         this.c = new UiInput(this.g());
         this.c.b(text2 -> {
            if (this.minecraft != null) {
               if (ClientSettings.t) {
                  ClientSettings.lh++;
                  if (this.minecraft.getNarrator() instanceof NarratorDuck narratorDuck && narratorDuck.qjangle$speak(text2)) {
                     return;
                  }
               }

               this.minecraft.getNarrator().saySystemNow(Component.literal(text2));
            }
         });
      }

      this.c.b.io();
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      return this.c != null && this.c.a(a(mouseX), a(mouseY), (float)verticalAmount);
   }

   protected void a(GuiGraphics context3, Canvas canvas3, float amount4) {
   }

   protected final int g(int value) {
      int value2 = value;
      if (this.minecraft != null) {
         if (this.minecraft.hasShiftDown()) {
            value2 |= 1;
         }

         if (this.minecraft.hasControlDown()) {
            value2 |= 2;
         }

         if (this.minecraft.hasAltDown()) {
            value2 |= 4;
         }
      }

      return value2;
   }

   protected abstract Element g();

   @Override
   public void mouseMoved(double mouseX, double mouseY) {
      if (this.c != null) {
         this.c.q(this.g(0));
         this.c.d_method61(a(mouseX), a(mouseY));
      }
   }

   public @Nullable UiInput input() {
      return this.c;
   }

   protected UiScreen(Component text3) {
      super(text3);
   }

   @Override
   public boolean keyPressed(KeyEvent input) {
      return this.c != null && this.c.a(input.key(), this.g(input.modifiers())) ? true : super.keyPressed(input);
   }
}
