package uwukozhurok.daamky.loader.mixin;

import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import uwukozhurok.daamky.loader.ItemPhysicsAccess;

@Mixin(ItemEntityRenderState.class)
public abstract class ItemEntityRenderStateMixin implements ItemPhysicsAccess {
   @Unique
   private boolean qjangle$ground;
   @Unique
   private boolean qjangle$fluid;

   @Override
   public void qjangle$set(boolean onGround, boolean inFluid) {
      this.qjangle$ground = onGround;
      this.qjangle$fluid = inFluid;
   }

   @Override
   public boolean qjangle$onGround() {
      return this.qjangle$ground;
   }

   @Override
   public boolean qjangle$inFluid() {
      return this.qjangle$fluid;
   }
}
