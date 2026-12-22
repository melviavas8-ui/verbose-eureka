package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.nio.ByteBuffer;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.fog.FogModifier;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.entity.Entity;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.morevisuals.loader.MvHooks;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
   private static final String UPDATE = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V";

   @ModifyArg(
      method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 5
   )
   private float morevisuals$renderStart(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      float start = MvHooks.fog.renderStart(renderStart, renderEnd);
      return MvHooks.volumeFog ? renderEnd * 4.0F + 64.0F : start;
   }

   @ModifyArg(
      method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 6
   )
   private float morevisuals$renderEnd(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      return MvHooks.volumeFog ? renderEnd * 4.0F + 64.0F : renderEnd;
   }

   @ModifyArg(
      method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 2
   )
   private Vector4f morevisuals$fogColour(Vector4f color) {
      MvHooks.Weather w = MvHooks.weather;
      if (w != null) {
         w.fog(color);
      }

      MvHooks.fogColour.set(color);
      return color;
   }

   @WrapOperation(
      method = {
            "getFogColor",
            "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;"
      },
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/fog/FogModifier;shouldApply(Lnet/minecraft/block/enums/CameraSubmersionType;Lnet/minecraft/entity/Entity;)Z"
      )
   )
   private boolean morevisuals$fogApplies(FogModifier environment, @Nullable CameraSubmersionType type, Entity entity, Operation<Boolean> original) {
      boolean applies = (Boolean)original.call(new Object[]{environment, type, entity});
      MvHooks.NoRender n = MvHooks.noRender;
      return applies && (n == null || !n.dropFog(environment));
   }

   @ModifyArg(
      method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 3
   )
   private float morevisuals$fluidStart(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      MvHooks.NoRender n = MvHooks.noRender;
      return n != null && n.clearFluidFog() ? Math.max(envStart, renderEnd * 2.0F) : envStart;
   }

   @ModifyArg(
      method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 4
   )
   private float morevisuals$fluidEnd(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      MvHooks.NoRender n = MvHooks.noRender;
      return n != null && n.clearFluidFog() ? Math.max(envEnd, renderEnd * 2.0F + 32.0F) : envEnd;
   }

   @ModifyArg(
      method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 7
   )
   private float morevisuals$fluidSky(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      MvHooks.NoRender n = MvHooks.noRender;
      return n != null && n.clearFluidFog() ? Math.max(skyEnd, renderEnd) : skyEnd;
   }

   @ModifyArg(
      method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"),
      index = 8
   )
   private float morevisuals$fluidClouds(
      ByteBuffer buffer, int offset, Vector4f color, float envStart, float envEnd, float renderStart, float renderEnd, float skyEnd, float cloudEnd
   ) {
      MvHooks.NoRender n = MvHooks.noRender;
      return n != null && n.clearFluidFog() ? Math.max(cloudEnd, renderEnd) : cloudEnd;
   }
}
