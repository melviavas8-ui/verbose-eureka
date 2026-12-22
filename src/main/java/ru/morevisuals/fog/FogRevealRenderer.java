package ru.morevisuals.fog;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

final class FogRevealRenderer {
   private static final long ds = 1600000000L;
   private int kf;
   private int cg;
   private int em;
   private long ah;
   private @Nullable DynamicTexture a_recovered1;
   private @Nullable ClientLevel b;
   private int wc;
   private int gd;
   private final Long2LongOpenHashMap a_recovered2 = new Long2LongOpenHashMap();
   static final int ck = 72;

   private static boolean a(Minecraft client2, ClientLevel world2, int value, int value2, MutableBlockPos mutable) {
      if (!world2.hasChunk(value, value2)) {
         return false;
      }

      int value3 = (value << 4) + 8;
      int value4 = (value2 << 4) + 8;
      int value5 = world2.getHeight(Types.WORLD_SURFACE, value3, value4) - 1;
      value5 = Math.max(world2.getMinY(), Math.min(world2.getMinY() + world2.getHeight() - 1, value5));
      mutable.set(value3, value5, value4);

      try {
         return client2.levelRenderer.isSectionCompiledAndVisible(mutable);
      } catch (RuntimeException exception) {
         return false;
      }
   }

   GpuTextureView b() {
      if (this.a_recovered1 == null) {
         this.a_recovered1 = new DynamicTexture(() -> "MoreVisuals fog reveal", 72, 72, false);
      }

      return this.a_recovered1.getTextureView();
   }

   void gd() {
      if (this.a_recovered1 != null) {
         this.a_recovered1.close();
      }

      this.a_recovered1 = null;
      this.a_recovered2.clear();
      this.ah = 0L;
      this.b = null;
   }

   float f(Vec3 vec3d) {
      return (float)(this.kf * 16.0 - vec3d.x);
   }

   float d(Vec3 vec3d2) {
      return (float)(this.gd * 16.0 - vec3d2.z);
   }

   void a(Minecraft client3, Vec3 vec3d3, int value6, long time) {
      ClientLevel world3 = client3.level;
      if (world3 != null) {
         if (world3 != this.b) {
            this.a_recovered2.clear();
            this.ah = 0L;
            this.em = 0;
            this.b = world3;
         }

         int value7 = (int)Math.floor(vec3d3.x) >> 4;
         int value8 = (int)Math.floor(vec3d3.z) >> 4;
         this.kf = value7 - 36;
         this.gd = value8 - 36;
         int value9 = Math.min(value6 + 1, 35);
         int value10 = 2 * value9 + 1;
         int value11 = value10 * value10;
         boolean enabled = this.ah < value11;
         int value12 = Math.max(256, value11 / 5);
         MutableBlockPos mutable2 = new MutableBlockPos();

         for (int index = 0; index < value12 && index < value11; index++) {
            int value13 = (this.em + index) % value11;
            int value14 = value7 - value9 + value13 % value10;
            int value15 = value8 - value9 + value13 / value10;
            long time2 = ChunkPos.asLong(value14, value15);
            if (a(client3, world3, value14, value15, mutable2)) {
               if (!this.a_recovered2.containsKey(time2)) {
                  this.a_recovered2.put(time2, enabled ? time - 1600000000L : time);
               }
            } else {
               this.a_recovered2.remove(time2);
            }
         }

         this.em = (this.em + value12) % Math.max(1, value11);
         this.ah = this.ah + Math.min(value12, value11);
         if (this.a_recovered2.size() > value11 * 2) {
            int value16 = value9 + 2;
            this.a_recovered2
               .long2LongEntrySet()
               .removeIf(
                  entry -> Math.abs(ChunkPos.getX(entry.getLongKey()) - value7) > value16 || Math.abs(ChunkPos.getZ(entry.getLongKey()) - value8) > value16
               );
         }

         if (this.a_recovered1 == null) {
            this.a_recovered1 = new DynamicTexture(() -> "MoreVisuals fog reveal", 72, 72, false);
         }

         NativeImage image = this.a_recovered1.getPixels();
         if (image != null) {
            int value17 = 0;
            int value18 = 0;

            for (int index2 = 0; index2 < 72; index2++) {
               for (int index3 = 0; index3 < 72; index3++) {
                  int value19 = this.kf + index3;
                  int value20 = this.gd + index2;
                  long time3 = ChunkPos.asLong(value19, value20);
                  int value21 = 0;
                  if (this.a_recovered2.containsKey(time3)) {
                     float amount = Math.max(0.0F, Math.min(1.0F, (float)(time - this.a_recovered2.get(time3)) / 1.6E9F));
                     amount = amount * amount * (3.0F - 2.0F * amount);
                     value21 = Math.round(amount * 255.0F);
                     if (value21 >= 255) {
                        value17++;
                     } else {
                        value18++;
                     }
                  } else if (Math.abs(value19 - value7) <= value6 && Math.abs(value20 - value8) <= value6) {
                     value18++;
                  }

                  image.setPixel(index3, index2, 0xFF000000 | value21 << 16);
               }
            }

            this.cg = value17;
            this.wc = value18;
            this.a_recovered1.upload();
         }
      }
   }

   int[] c() {
      return new int[]{this.cg, this.wc};
   }
}
