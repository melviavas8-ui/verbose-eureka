package daamky.ua.mixin;

import daamky.ua.api.module.impl.visual.InventoryPreview;
import java.util.Optional;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackPreviewMixin {
   @Inject(method = "getTooltipImage", at = @At("RETURN"), cancellable = true)
   private void daamky$shulkerPreview(CallbackInfoReturnable<Optional<TooltipComponent>> cir) {
      // Do not replace vanilla or another mod's tooltip component.
      if (cir.getReturnValue().isEmpty()) {
         InventoryPreview.tooltipFor((ItemStack)(Object)this).ifPresent(preview -> cir.setReturnValue(Optional.of(preview)));
      }
   }
}
