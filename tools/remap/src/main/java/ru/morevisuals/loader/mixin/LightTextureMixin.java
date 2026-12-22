package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.morevisuals.loader.MvHooks;

@Mixin(LightmapTextureManager.class)
public abstract class LightTextureMixin {
   private static final String PUT = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;";

   @WrapOperation(
      method = "update",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getEffectFadeFactor(Lnet/minecraft/registry/entry/RegistryEntry;F)F"
      )
   )
   private float morevisuals$darkness(ClientPlayerEntity player, RegistryEntry<StatusEffect> effect, float partial, Operation<Float> original) {
      float blend = (Float)original.call(new Object[]{player, effect, partial});
      MvHooks.NoRender n = MvHooks.noRender;
      return blend > 0.0F && n != null && n.dropBlend(effect) ? 0.0F : blend;
   }

   @ModifyArg(
      method = "update",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 0)
   )
   private float morevisuals$ambient(float v) {
      return MvHooks.light.adjust(0, v);
   }

   @ModifyArg(
      method = "update",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 3)
   )
   private float morevisuals$nightVision(float v) {
      return MvHooks.light.adjust(3, v);
   }

   @ModifyArg(
      method = "update",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;", ordinal = 6)
   )
   private float morevisuals$brightness(float v) {
      return MvHooks.light.adjust(6, v);
   }
}
