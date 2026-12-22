package ru.morevisuals.loader.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.world.ClientWorld;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(MinecraftClient.class)
public abstract class MinecraftMixin {
   @Shadow
   public @Nullable ClientWorld world;
   @Shadow
   private boolean disconnecting;

   @Shadow
   public abstract void setScreen(@Nullable Screen screen2);

   @Inject(method = "disconnect(Lnet/minecraft/client/gui/screen/Screen;ZZ)V", at = @At("HEAD"))
   private void morevisuals$leavingWorld(Screen next, boolean keepResourcePacks, boolean stopSound, CallbackInfo ci) {
      if (this.world != null) {
         try {
            MvHooks.leavingWorld.run();
         } catch (RuntimeException | LinkageError exception) {
         }
      }
   }

   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void morevisuals$screen(@Nullable Screen screen, CallbackInfo ci) {
      boolean titleIfNull = screen == null && this.world == null && !this.disconnecting;
      Screen replacement = MvHooks.screen.replace(screen, titleIfNull);
      if (replacement != screen) {
         ci.cancel();
         this.setScreen(replacement);
      }
   }
}
