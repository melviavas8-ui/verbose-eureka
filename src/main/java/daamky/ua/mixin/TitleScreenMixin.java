package daamky.ua.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 1.3: the main menu now comes from the embedded MoreVisuals module, so Daamky no longer
 * replaces the title screen. The class is kept (empty) so mixins.json stays valid.
 */
@Mixin({Minecraft.class})
public abstract class TitleScreenMixin {
   public TitleScreenMixin() {
   }
}
