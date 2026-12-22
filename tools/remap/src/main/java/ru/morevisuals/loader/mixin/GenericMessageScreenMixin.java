package ru.morevisuals.loader.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import ru.morevisuals.loader.MvHooks;

@Mixin(MessageScreen.class)
public abstract class GenericMessageScreenMixin extends Screen {
   protected GenericMessageScreenMixin(Text title) {
      super(title);
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      if (!MvHooks.loadingScreen.render(this, context, mouseX, mouseY, deltaTicks)) {
         super.render(context, mouseX, mouseY, deltaTicks);
      }
   }
}
