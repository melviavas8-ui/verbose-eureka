package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
   @Shadow
   public @Nullable ClientLevel level;
   @Shadow
   private boolean clientLevelTeardownInProgress;

   @Shadow
   public abstract void setScreen(@Nullable Screen screen2);

   @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At("HEAD"))
   private void qjangle$leavingWorld(Screen next, boolean keepResourcePacks, boolean stopSound, CallbackInfo ci) {
      if (this.level != null) {
         try {
            QjangleHooks.leavingWorld.run();
         } catch (RuntimeException | LinkageError exception) {
         }
      }
   }

   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void qjangle$screen(@Nullable Screen screen, CallbackInfo ci) {
      boolean titleIfNull = screen == null && this.level == null && !this.clientLevelTeardownInProgress;
      Screen replacement = QjangleHooks.screen.replace(screen, titleIfNull);
      if (replacement != screen) {
         ci.cancel();
         this.setScreen(replacement);
      }
   }
}
