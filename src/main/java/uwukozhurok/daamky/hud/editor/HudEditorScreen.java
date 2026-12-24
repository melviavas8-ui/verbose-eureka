package uwukozhurok.daamky.hud.editor;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.hud.HudElement;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.ui.navigation.ScreenRouter;

public final class HudEditorScreen extends Screen {
   private static final FontStyle o = FontStyle.a(FontFace.GOLOS_400, 12.5F);
   private final float[] z;
   private static final FontStyle dx = FontStyle.a(FontFace.GOLOS_500, 13.0F);
   private final float[] cj = new float[4];
   private final @Nullable Screen c;
   private final HudElement a;

   @Override
   public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
      return this.a.a(click.x(), click.y(), click.modifiers()) || super.mouseDragged(click, offsetX, offsetY);
   }

   private void a(Canvas canvas2, int value, int value2) {
      float amount = canvas2.d(1.0F);
      String text2 = Translations.y("qjangle.hudedit.hint");
      String text3 = Translations.y("qjangle.hudedit.reset");
      String text4 = Translations.y("qjangle.hudedit.done");
      float amount2 = 26.0F * amount;
      float amount3 = 14.0F * amount;
      float amount4 = 10.0F * amount;
      float amount5 = canvas2.b(dx, text3) + 26.0F * amount;
      float amount6 = canvas2.b(dx, text4) + 30.0F * amount;
      float amount7 = canvas2.b(o, text2);
      float amount8 = amount3 + amount7 + amount4 * 2.0F + amount5 + amount4 + amount6 + amount3 / 2.0F;
      float amount9 = amount2 + 14.0F * amount;
      float amount10 = (canvas2.r() - amount8) / 2.0F;
      float amount11 = canvas2.e() / 2.0F + 40.0F * amount;
      canvas2.c(amount10, amount11, amount8, amount9, amount9 / 2.0F, 2, 0.0F);
      canvas2.a(o, text2, amount10 + amount3, canvas2.a(o, amount11 + amount9 / 2.0F), -420219399);
      float amount12 = amount10 + amount3 + amount7 + amount4 * 2.0F;
      float amount13 = amount11 + (amount9 - amount2) / 2.0F;
      a(this.cj, amount12, amount13, amount5, amount2);
      boolean enabled = b(this.cj, value, value2);
      canvas2.a(amount12, amount13, amount5, amount2, amount2 / 2.0F, enabled ? 872415231 : 536870911, enabled ? 654311423 : 352321535, 30, false);
      canvas2.a(dx, text3, amount12 + 13.0F * amount, canvas2.a(dx, amount13 + amount2 / 2.0F), -788999);
      float amount14 = amount12 + amount5 + amount4;
      a(this.z, amount14, amount13, amount6, amount2);
      boolean enabled2 = b(this.z, value, value2);
      canvas2.b(amount14, amount13, amount6, amount2, amount2 / 2.0F, ThemeColors.w(enabled2 ? 179 : 128), enabled2 ? 14.0F : 10.0F);
      canvas2.a(amount14, amount13, amount6, amount2, amount2 / 2.0F, ThemeColors.a(enabled2 ? ThemeColors.ws : ThemeColors.nh, ThemeColors.ws, 0.3F), ThemeColors.z, 60, false);
      canvas2.a(dx, text4, amount14 + 15.0F * amount, canvas2.a(dx, amount13 + amount2 / 2.0F), ThemeColors.uy);
   }

   public HudEditorScreen(@Nullable Screen screen2) {
      super(Component.literal("Daamky HUD"));
      this.z = new float[4];
      this.c = screen2;
      this.a = new HudElement(HudElement.Mode.EDITOR, text5 -> this.minecraft.setScreen(ScreenRouter.a(this, text5)));
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent click) {
      return this.a.da() || super.mouseReleased(click);
   }

   @Override
   public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
   }

   private static boolean b(float[] values, double amount15, double amount16) {
      return amount15 >= values[0] && amount15 <= values[0] + values[2] && amount16 >= values[1] && amount16 <= values[1] + values[3];
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      if (click.button() == 0 && b(this.z, click.x(), click.y())) {
         this.onClose();
         return true;
      }

      if (click.button() == 0 && b(this.cj, click.x(), click.y())) {
         for (VanillaHudLayout.Entry entry : VanillaHudLayout.a()) {
            entry.gp();
         }

         UiFeedback.a(UiFeedback.State.COLLAPSE);
         return true;
      } else {
         return this.a.a(click.x(), click.y(), click.button(), click.modifiers()) || super.mouseClicked(click, doubled);
      }
   }

   @Override
   public boolean keyPressed(KeyEvent input) {
      VanillaHudLayout.Entry entry2 = this.a.b();
      if (entry2 != null) {
         float amount17 = (input.modifiers() & 1) != 0 ? 8.0F : 1.0F;
         float amount18 = input.key() == 263 ? -amount17 : (input.key() == 262 ? amount17 : 0.0F);
         float amount19 = input.key() == 265 ? -amount17 : (input.key() == 264 ? amount17 : 0.0F);
         if (amount18 != 0.0F || amount19 != 0.0F) {
            entry2.a(entry2.aj() + amount18, entry2.bl() + amount19);
            return true;
         }

         if (input.key() == 261 || input.key() == 259) {
            entry2.gp();
            UiFeedback.a(UiFeedback.State.COLLAPSE);
            return true;
         }
      }

      return super.keyPressed(input);
   }

   @Override
   protected void init() {
      VanillaHudLayout.au = true;
   }

   @Override
   public void removed() {
      VanillaHudLayout.au = false;
      this.a.cancelDrag();
      super.removed();
   }

   private static void a(float[] values2, float amount20, float amount21, float amount22, float amount23) {
      values2[0] = amount20;
      values2[1] = amount21;
      values2[2] = amount22;
      values2[3] = amount23;
   }

   @Override
   public void onClose() {
      UiFeedback.a(UiFeedback.State.CLOSE);
      this.minecraft.setScreen(this.c);
   }

   @Override
   public void render(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      super.render(context, mouseX, mouseY, deltaTicks);
      this.a.a(context, mouseX, mouseY);
      this.a(new Canvas(context), mouseX, mouseY);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }
}
