package ru.morevisuals.loader.mixin;

import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.morevisuals.loader.ItemPhysicsAccess;

@Mixin(ItemEntityRenderState.class)
public abstract class ItemEntityRenderStateMixin implements ItemPhysicsAccess {
   @Unique
   private boolean morevisuals$ground;
   @Unique
   private boolean morevisuals$fluid;

   @Override
   public void morevisuals$set(boolean onGround, boolean inFluid) {
      this.morevisuals$ground = onGround;
      this.morevisuals$fluid = inFluid;
   }

   @Override
   public boolean morevisuals$onGround() {
      return this.morevisuals$ground;
   }

   @Override
   public boolean morevisuals$inFluid() {
      return this.morevisuals$fluid;
   }
}
