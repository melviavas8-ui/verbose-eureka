package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.ProjectionMatrix3;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.entry.RegistryEntry;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.morevisuals.loader.MvHooks;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   @WrapOperation(
      method = "renderWorld",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getEffectFadeFactor(Lnet/minecraft/registry/entry/RegistryEntry;F)F"
      )
   )
   private float morevisuals$nauseaWobble(ClientPlayerEntity player, RegistryEntry<StatusEffect> effect, float partial, Operation<Float> original) {
      float blend = (Float)original.call(new Object[]{player, effect, partial});
      MvHooks.NoRender n = MvHooks.noRender;
      return blend > 0.0F && n != null && n.dropBlend(effect) ? 0.0F : blend;
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void morevisuals$frame(RenderTickCounter delta, boolean renderLevel, CallbackInfo ci) {
      MvHooks.frame.run();
   }

   @ModifyExpressionValue(
      method = "renderWorld",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;getBasicProjectionMatrix(F)Lorg/joml/Matrix4f;")
   )
   private Matrix4f morevisuals$projection(Matrix4f m) {
      return MvHooks.projection.adjust(m);
   }

   @WrapOperation(
      method = "renderWorld",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/ProjectionMatrix3;set(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;")
   )
   private GpuBufferSlice morevisuals$hands(ProjectionMatrix3 buffer, int width, int height, float fov, Operation<GpuBufferSlice> original) {
      return (GpuBufferSlice)original.call(new Object[]{buffer, MvHooks.d(width), height, fov});
   }

   @Inject(
      method = "renderWorld",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/CommandEncoder;clearDepthTexture(Lcom/mojang/blaze3d/textures/GpuTexture;D)V")
   )
   private void morevisuals$beforeHand(RenderTickCounter delta, CallbackInfo ci) {
      MvHooks.beforeHand.run();
   }

   @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
   private void morevisuals$fov(Camera camera, float partial, boolean world, CallbackInfoReturnable<Float> cir) {
      MvHooks.Fov h = MvHooks.fov;
      if (h != MvHooks.NO_FOV) {
         cir.setReturnValue(h.adjust(cir.getReturnValueF(), world));
      }
   }
}
