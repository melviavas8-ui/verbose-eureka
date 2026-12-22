package ru.morevisuals.weather;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

final class WeatherSurface {
   private long dm;
   private int ww = Integer.MIN_VALUE;
   static final int dr = 128;
   private int br;
   private @Nullable DynamicTexture d;

   GpuSampler c() {
      return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
   }

   @Nullable GpuTextureView a() {
      return this.d != null && this.ww != Integer.MIN_VALUE ? this.d.getTextureView() : null;
   }

   float g(Vec3 vec3d) {
      return (float)(this.br - vec3d.z);
   }

   void hf() {
      if (this.d != null) {
         this.d.close();
      }

      this.d = null;
      this.ww = Integer.MIN_VALUE;
   }

   void a(ClientLevel world2, Vec3 vec3d2) {
      int value = (int)Math.floor(vec3d2.x) - 64;
      int value2 = (int)Math.floor(vec3d2.z) - 64;
      long timestamp = System.nanoTime();
      boolean enabled = Math.abs(value - this.ww) > 8 || Math.abs(value2 - this.br) > 8;
      if (enabled || timestamp - this.dm >= 1000000000L) {
         this.dm = timestamp;
         this.ww = value;
         this.br = value2;
         if (this.d == null) {
            this.d = new DynamicTexture(() -> "MoreVisuals weather surface", 128, 128, false);
         }

         NativeImage image = this.d.getPixels();
         if (image != null) {
            MutableBlockPos mutable = new MutableBlockPos();

            for (int index = 0; index < 128; index++) {
               for (int index2 = 0; index2 < 128; index2++) {
                  int value3 = value + index2;
                  int value4 = value2 + index;
                  int value5 = world2.getHeight(Types.MOTION_BLOCKING, value3, value4) - 1;
                  mutable.set(value3, value5, value4);
                  BlockState blockState = world2.getBlockState(mutable);
                  FluidState fluidState = blockState.getFluidState();
                  boolean enabled2 = fluidState.is(FluidTags.WATER) || fluidState.is(FluidTags.LAVA);
                  int value6 = value5 + 1 & 0xFF;
                  mutable.set(value3, value5 + 1, value4);
                  int lightLevel = world2.getBrightness(LightLayer.SKY, mutable);
                  int lightLevel2 = world2.getBrightness(LightLayer.BLOCK, mutable);
                  image.setPixel(index2, index, 0xFF000000 | (enabled2 ? 255 : 0) << 16 | value6 << 8 | lightLevel << 4 | lightLevel2);
               }
            }

            this.d.upload();
         }
      }
   }

   float e(Vec3 vec3d3) {
      return (float)(this.ww - vec3d3.x);
   }
}
