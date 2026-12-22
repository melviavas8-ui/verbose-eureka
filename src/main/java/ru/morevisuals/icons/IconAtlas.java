package ru.morevisuals.icons;

import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.nio.ByteBuffer;
import java.util.List;
import net.minecraft.client.gui.render.TextureSetup;
import org.lwjgl.BufferUtils;

public final class IconAtlas {
   static final int hu = 8;
   private final TextureSetup c;
   static final int eg = 8;
   private final GpuTextureView j;
   static final int sb = 2;
   static final int yy = 64;
   private final float[] bl = new float[Icon.values().length * 4];
   public static final float mv = 4.0F;
   private static IconAtlas a;
   private final GpuTexture p;

   public float a(Icon icon) {
      return this.bl[icon.ordinal() * 4];
   }

   public static IconAtlas a() {
      if (a == null) {
         a = new IconAtlas();
      }

      return a;
   }

   public TextureSetup b() {
      return this.c;
   }

   private IconAtlas() {
      Icon[] values2 = Icon.values();
      int value = (values2.length + 8 - 1) / 8;
      short value2 = 512;
      int value3 = value * 64;
      ByteBuffer byteBuffer = a(values2, value2, value3);

      for (Icon icon2 : values2) {
         int value4 = icon2.ordinal() % 8;
         int value5 = icon2.ordinal() / 8;
         int value6 = icon2.ordinal() * 4;
         this.bl[value6] = (float)(value4 * 64) / value2;
         this.bl[value6 + 1] = (float)(value5 * 64) / value3;
         this.bl[value6 + 2] = (float)((value4 + 1) * 64) / value2;
         this.bl[value6 + 3] = (float)((value5 + 1) * 64) / value3;
      }

      GpuDevice device = RenderSystem.getDevice();
      this.p = device.createTexture(() -> "MoreVisuals icons", 5, TextureFormat.RED8, value2, value3, 1, 1);
      device.createCommandEncoder().writeToTexture(this.p, byteBuffer, Format.LUMINANCE, 0, 0, 0, 0, value2, value3);
      this.j = device.createTextureView(this.p);
      this.c = TextureSetup.singleTexture(this.j, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
   }

   public float c(Icon icon3) {
      return this.bl[icon3.ordinal() * 4 + 2];
   }

   public float d(Icon icon4) {
      return this.bl[icon4.ordinal() * 4 + 1];
   }

   static ByteBuffer a(Icon[] values3, int value7, int value8) {
      ByteBuffer byteBuffer2 = BufferUtils.createByteBuffer(value7 * value8);

      for (Icon icon5 : values3) {
         List<Icon.Handler> items = icon5.a_method252();
         int value9 = icon5.ordinal() % 8 * 64;
         int value10 = icon5.ordinal() / 8 * 64;

         for (int index = 0; index < 64; index++) {
            for (int index2 = 0; index2 < 64; index2++) {
               float amount = (index2 + 0.5F - 8.0F) / 2.0F;
               float amount2 = (index + 0.5F - 8.0F) / 2.0F;
               float amount3 = Float.MAX_VALUE;

               for (Icon.Handler handler : items) {
                  amount3 = Math.min(amount3, handler.d(amount, amount2));
               }

               float amount4 = -amount3 * 2.0F;
               int value11 = Math.round(128.0F + 16.0F * amount4);
               byteBuffer2.put((value10 + index) * value7 + value9 + index2, (byte)Math.max(0, Math.min(255, value11)));
            }
         }
      }

      return byteBuffer2;
   }

   public float b(Icon icon6) {
      return this.bl[icon6.ordinal() * 4 + 3];
   }
}
