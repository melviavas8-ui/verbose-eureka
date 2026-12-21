package daamky.ua.mixin;

import daamky.gui.GuiStyle;
import daamky.mv.MvMainMenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class TitleScreenMixin {
   public TitleScreenMixin() {
   }

   @Inject(
      method = {"setScreen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void replaceVanillaTitleScreen(Screen screen, CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      // The client's own ClickGUI opened from the main menu closes with setScreen(null);
      // with no world loaded vanilla would show its own title screen, so return to ours.
      boolean backFromGui = screen == null && mc.level == null && mc.screen != null && GuiStyle.isClientGui(mc.screen);
      if (screen instanceof TitleScreen || backFromGui) {
         ci.cancel();
         mc.setScreen(new MvMainMenuScreen());
      }
   }
}
