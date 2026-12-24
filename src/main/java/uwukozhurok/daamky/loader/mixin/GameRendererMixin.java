package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.CachedPerspectiveProjectionMatrixBuffer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   @WrapOperation(
      method = "renderLevel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;getEffectBlendFactor(Lnet/minecraft/core/Holder;F)F"
      )
   )
   private float qjangle$nauseaWobble(LocalPlayer player, Holder<MobEffect> effect, float partial, Operation<Float> original) {
      float blend = (Float)original.call(new Object[]{player, effect, partial});
      QjangleHooks.NoRender n = QjangleHooks.noRender;
      return blend > 0.0F && n != null && n.dropBlend(effect) ? 0.0F : blend;
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void qjangle$frame(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
      QjangleHooks.frame.run();
   }

   @ModifyExpressionValue(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;getProjectionMatrix(F)Lorg/joml/Matrix4f;")
   )
   private Matrix4f qjangle$projection(Matrix4f m) {
      return QjangleHooks.projection.adjust(m);
   }

   @WrapOperation(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CachedPerspectiveProjectionMatrixBuffer;getBuffer(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;")
   )
   private GpuBufferSlice qjangle$hands(CachedPerspectiveProjectionMatrixBuffer buffer, int width, int height, float fov, Operation<GpuBufferSlice> original) {
      return (GpuBufferSlice)original.call(new Object[]{buffer, QjangleHooks.d(width), height, fov});
   }

   @Inject(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/CommandEncoder;clearDepthTexture(Lcom/mojang/blaze3d/textures/GpuTexture;D)V")
   )
   private void qjangle$beforeHand(DeltaTracker delta, CallbackInfo ci) {
      QjangleHooks.beforeHand.run();
   }

   @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
   private void qjangle$fov(Camera camera, float partial, boolean world, CallbackInfoReturnable<Float> cir) {
      QjangleHooks.Fov h = QjangleHooks.fov;
      if (h != QjangleHooks.NO_FOV) {
         cir.setReturnValue(h.adjust(cir.getReturnValueF(), world));
      }
   }
}
