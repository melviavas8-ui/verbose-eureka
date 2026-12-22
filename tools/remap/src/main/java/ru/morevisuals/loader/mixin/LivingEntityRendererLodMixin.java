package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.morevisuals.loader.MvHooks;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererLodMixin {
   @WrapWithCondition(
      method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/feature/FeatureRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/EntityRenderState;FF)V"
      ),
      require = 0
   )
   private boolean morevisuals$layer(
      FeatureRenderer<?, ?> layer, MatrixStack pose, OrderedRenderCommandQueue nodes, int light, EntityRenderState state, float yRot, float xRot
   ) {
      MvHooks.Optimize o = MvHooks.optimize;
      return !(o != null && state instanceof LivingEntityRenderState living) || o.layer(layer, living);
   }
}
