package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
   private static final String UPDATE = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V";

   @ModifyArg(
      method = "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 5
   )
   private float qjangle$renderStart(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      float start = QjangleHooks.fog.renderStart(renderStart, renderEnd);
      return QjangleHooks.volumeFog ? renderEnd * 4.0F + 64.0F : start;
   }

   @ModifyArg(
      method = "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 6
   )
   private float qjangle$renderEnd(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      return QjangleHooks.volumeFog ? renderEnd * 4.0F + 64.0F : renderEnd;
   }

   @ModifyArg(
      method = "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 2
   )
   private Vector4f qjangle$fogColour(Vector4f color) {
      QjangleHooks.Weather w = QjangleHooks.weather;
      if (w != null) {
         w.fog(color);
      }

      QjangleHooks.fogColour.set(color);
      return color;
   }

   @WrapOperation(
      method = {
            "computeFogColor",
            "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;"
      },
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;isApplicable(Lnet/minecraft/world/level/material/FogType;Lnet/minecraft/world/entity/Entity;)Z"
      )
   )
   private boolean qjangle$fogApplies(FogEnvironment environment, @Nullable FogType type, Entity entity, Operation<Boolean> original) {
      boolean applies = (Boolean)original.call(new Object[]{environment, type, entity});
      QjangleHooks.NoRender n = QjangleHooks.noRender;
      return applies && (n == null || !n.dropFog(environment));
   }

   @ModifyArg(
      method = "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 3
   )
   private float qjangle$fluidStart(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      QjangleHooks.NoRender n = QjangleHooks.noRender;
      return n != null && n.clearFluidFog() ? Math.max(envStart, renderEnd * 2.0F) : envStart;
   }

   @ModifyArg(
      method = "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 4
   )
   private float qjangle$fluidEnd(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      QjangleHooks.NoRender n = QjangleHooks.noRender;
      return n != null && n.clearFluidFog() ? Math.max(envEnd, renderEnd * 2.0F + 32.0F) : envEnd;
   }

   @ModifyArg(
      method = "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 7
   )
   private float qjangle$fluidSky(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      QjangleHooks.NoRender n = QjangleHooks.noRender;
      return n != null && n.clearFluidFog() ? Math.max(skyEnd, renderEnd) : skyEnd;
   }

   @ModifyArg(
      method = "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 8
   )
   private float qjangle$fluidClouds(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      QjangleHooks.NoRender n = QjangleHooks.noRender;
      return n != null && n.clearFluidFog() ? Math.max(cloudEnd, renderEnd) : cloudEnd;
   }
}
