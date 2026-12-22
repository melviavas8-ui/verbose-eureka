package ru.morevisuals.ui.layout;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientSettings;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.loader.NarratorDuck;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public abstract class UiScreen extends Screen {
   protected @Nullable UiInput c;
   private long df;

   @Override
   public boolean mouseReleased(Click click) {
      return this.c != null && this.c.a(a(click.x()), a(click.y()), click.button(), this.g(click.modifiers()));
   }

   protected int bm() {
      return 0;
   }

   @Override
   public boolean mouseDragged(Click click, double offsetX, double offsetY) {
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
   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      RenderBudget.a(this.bm(), ProfilingStage.GUI_EXTRACT);

      try {
         this.a(context);
      } finally {
         RenderBudget.ht();
      }
   }

   private void a(DrawContext context2) {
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
         uiInput.c(canvas2, amount3, this.client.getWindow().getScaleFactor());
      }
   }

   @Override
   public boolean charTyped(CharInput input) {
      return this.c != null && this.c.h(input.codepoint()) || super.charTyped(input);
   }

   @Override
   public boolean mouseClicked(Click click, boolean doubled) {
      return this.c != null && this.c.b(a(click.x()), a(click.y()), click.button(), this.g(click.modifiers()));
   }

   @Override
   protected void init() {
      if (this.c == null) {
         this.c = new UiInput(this.g());
         this.c.b(text2 -> {
            if (this.client != null) {
               if (ClientSettings.t) {
                  ClientSettings.lh++;
                  if (this.client.getNarratorManager() instanceof NarratorDuck narratorDuck && narratorDuck.morevisuals$speak(text2)) {
                     return;
                  }
               }

               this.client.getNarratorManager().narrateSystemImmediately(Text.literal(text2));
            }
         });
      }

      this.c.b.io();
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      return this.c != null && this.c.a(a(mouseX), a(mouseY), (float)verticalAmount);
   }

   protected void a(DrawContext context3, Canvas canvas3, float amount4) {
   }

   protected final int g(int value) {
      int value2 = value;
      if (this.client != null) {
         if (this.client.isShiftPressed()) {
            value2 |= 1;
         }

         if (this.client.isCtrlPressed()) {
            value2 |= 2;
         }

         if (this.client.isAltPressed()) {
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

   protected UiScreen(Text text3) {
      super(text3);
   }

   @Override
   public boolean keyPressed(KeyInput input) {
      return this.c != null && this.c.a(input.key(), this.g(input.modifiers())) ? true : super.keyPressed(input);
   }
}
