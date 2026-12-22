package ru.morevisuals.loader.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(HandledScreen.class)
public abstract class AbstractContainerScreenMixin {
   @Shadow
   protected @Nullable Slot focusedSlot;

   @Inject(
      method = "renderBackground",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/ingame/HandledScreen;drawBackground(Lnet/minecraft/client/gui/DrawContext;FII)V")
   )
   private void morevisuals$panelIn(DrawContext graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      MvHooks.Inventory inv = MvHooks.inventory;
      if (inv != null) {
         inv.begin(graphics, (Screen)(Object)this);
      }
   }

   @Inject(method = "renderBackground", at = @At("RETURN"))
   private void morevisuals$panelOut(DrawContext graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      MvHooks.Inventory inv = MvHooks.inventory;
      if (inv != null) {
         inv.end(graphics, (Screen)(Object)this);
      }
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void morevisuals$contentsIn(DrawContext graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      MvHooks.Inventory inv = MvHooks.inventory;
      if (inv != null) {
         inv.begin(graphics, (Screen)(Object)this);
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void morevisuals$contentsOut(DrawContext graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      MvHooks.Inventory inv = MvHooks.inventory;
      if (inv != null) {
         inv.end(graphics, (Screen)(Object)this);
      }
   }

   @Inject(method = "drawSlotHighlightBack", at = @At("HEAD"), cancellable = true)
   private void morevisuals$slotBack(DrawContext graphics, CallbackInfo ci) {
      MvHooks.Inventory inv = MvHooks.inventory;
      Slot s = this.focusedSlot;
      if (inv != null && s != null && s.canBeHighlighted() && inv.slot(graphics, s, false)) {
         ci.cancel();
      }
   }

   @Inject(method = "drawSlotHighlightFront", at = @At("HEAD"), cancellable = true)
   private void morevisuals$slotFront(DrawContext graphics, CallbackInfo ci) {
      MvHooks.Inventory inv = MvHooks.inventory;
      Slot s = this.focusedSlot;
      if (inv != null && s != null && s.canBeHighlighted() && inv.slot(graphics, s, true)) {
         ci.cancel();
      }
   }
}
