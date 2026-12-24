package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(GenericMessageScreen.class)
public abstract class GenericMessageScreenMixin extends Screen {
   protected GenericMessageScreenMixin(Component title) {
      super(title);
   }

   @Override
   public void render(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
      if (!QjangleHooks.loadingScreen.render(this, context, mouseX, mouseY, deltaTicks)) {
         super.render(context, mouseX, mouseY, deltaTicks);
      }
   }
}
