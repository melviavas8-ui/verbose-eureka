package ru.morevisuals.weather;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.block.BlockState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.LightType;
import net.minecraft.world.Heightmap.Type;
import org.jspecify.annotations.Nullable;

final class WeatherSurface {
   private long dm;
   private int ww = Integer.MIN_VALUE;
   static final int dr = 128;
   private int br;
   private @Nullable NativeImageBackedTexture d;

   GpuSampler c() {
      return RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
   }

   @Nullable GpuTextureView a() {
      return this.d != null && this.ww != Integer.MIN_VALUE ? this.d.getGlTextureView() : null;
   }

   float g(Vec3d vec3d) {
      return (float)(this.br - vec3d.z);
   }

   void hf() {
      if (this.d != null) {
         this.d.close();
      }

      this.d = null;
      this.ww = Integer.MIN_VALUE;
   }

   void a(ClientWorld world2, Vec3d vec3d2) {
      int value = (int)Math.floor(vec3d2.x) - 64;
      int value2 = (int)Math.floor(vec3d2.z) - 64;
      long timestamp = System.nanoTime();
      boolean enabled = Math.abs(value - this.ww) > 8 || Math.abs(value2 - this.br) > 8;
      if (enabled || timestamp - this.dm >= 1000000000L) {
         this.dm = timestamp;
         this.ww = value;
         this.br = value2;
         if (this.d == null) {
            this.d = new NativeImageBackedTexture(() -> "MoreVisuals weather surface", 128, 128, false);
         }

         NativeImage image = this.d.getImage();
         if (image != null) {
            Mutable mutable = new Mutable();

            for (int index = 0; index < 128; index++) {
               for (int index2 = 0; index2 < 128; index2++) {
                  int value3 = value + index2;
                  int value4 = value2 + index;
                  int value5 = world2.getTopY(Type.MOTION_BLOCKING, value3, value4) - 1;
                  mutable.set(value3, value5, value4);
                  BlockState blockState = world2.getBlockState(mutable);
                  FluidState fluidState = blockState.getFluidState();
                  boolean enabled2 = fluidState.isIn(FluidTags.WATER) || fluidState.isIn(FluidTags.LAVA);
                  int value6 = value5 + 1 & 0xFF;
                  mutable.set(value3, value5 + 1, value4);
                  int lightLevel = world2.getLightLevel(LightType.SKY, mutable);
                  int lightLevel2 = world2.getLightLevel(LightType.BLOCK, mutable);
                  image.setColorArgb(index2, index, 0xFF000000 | (enabled2 ? 255 : 0) << 16 | value6 << 8 | lightLevel << 4 | lightLevel2);
               }
            }

            this.d.upload();
         }
      }
   }

   float e(Vec3d vec3d3) {
      return (float)(this.ww - vec3d3.x);
   }
}
