package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
   @Shadow
   protected @Nullable Slot hoveredSlot;

   @Inject(
      method = "renderBackground",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V")
   )
   private void qjangle$panelIn(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      QjangleHooks.Inventory inv = QjangleHooks.inventory;
      if (inv != null) {
         inv.begin(graphics, (Screen)(Object)this);
      }
   }

   @Inject(method = "renderBackground", at = @At("RETURN"))
   private void qjangle$panelOut(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      QjangleHooks.Inventory inv = QjangleHooks.inventory;
      if (inv != null) {
         inv.end(graphics, (Screen)(Object)this);
      }
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void qjangle$contentsIn(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      QjangleHooks.Inventory inv = QjangleHooks.inventory;
      if (inv != null) {
         inv.begin(graphics, (Screen)(Object)this);
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void qjangle$contentsOut(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
      QjangleHooks.Inventory inv = QjangleHooks.inventory;
      if (inv != null) {
         inv.end(graphics, (Screen)(Object)this);
      }
   }

   @Inject(method = "renderSlotHighlightBack", at = @At("HEAD"), cancellable = true)
   private void qjangle$slotBack(GuiGraphics graphics, CallbackInfo ci) {
      QjangleHooks.Inventory inv = QjangleHooks.inventory;
      Slot s = this.hoveredSlot;
      if (inv != null && s != null && s.isHighlightable() && inv.slot(graphics, s, false)) {
         ci.cancel();
      }
   }

   @Inject(method = "renderSlotHighlightFront", at = @At("HEAD"), cancellable = true)
   private void qjangle$slotFront(GuiGraphics graphics, CallbackInfo ci) {
      QjangleHooks.Inventory inv = QjangleHooks.inventory;
      Slot s = this.hoveredSlot;
      if (inv != null && s != null && s.isHighlightable() && inv.slot(graphics, s, true)) {
         ci.cancel();
      }
   }
}
