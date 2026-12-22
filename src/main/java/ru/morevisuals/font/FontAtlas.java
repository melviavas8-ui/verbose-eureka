package ru.morevisuals.font;

import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.render.TextureSetup;

public final class FontAtlas {
   private int yr;
   private GpuTexture j;
   private final Map aw;
   public final float gu;
   public final float fp;
   private final TrueTypeReader a_recovered1;
   public final float mz;
   public final FontFace a_recovered2;
   private final Map s = new HashMap();
   public final float nh;
   private GlyphRasterizer.Data3 a_recovered3;
   private TextureSetup d;
   public final int mr;
   public final float na;
   public final float dt;
   private GpuTextureView l;
   private int cj;

   public GlyphRasterizer.Data2 a(int value) {
      return (GlyphRasterizer.Data2)this.aw.get(value);
   }

   public int am() {
      return this.yr;
   }

   public float a(int value2, int value3) {
      int value4 = value2 << 16 | value3 & 65535;
      Integer result = (Integer)this.s.get(value4);
      if (result == null) {
         result = this.a_recovered1.e(value2, value3);
         this.s.put(value4, result);
      }

      return (float)result.intValue() / this.a_recovered1.dp;
   }

   FontAtlas(FontFace fontFace, TrueTypeReader trueTypeReader, GlyphRasterizer.Data3 data3) {
      this.a_recovered2 = fontFace;
      this.a_recovered1 = trueTypeReader;
      this.aw = data3.glyphs();
      this.a_recovered3 = data3;
      float amount = trueTypeReader.dp;
      this.mz = trueTypeReader.uj / amount;
      this.gu = trueTypeReader.cd / amount;
      this.dt = trueTypeReader.qu / amount;
      this.na = trueTypeReader.nn / amount;
      float amount2 = 0.0F;

      for (int index = 48; index <= 57; index++) {
         GlyphRasterizer.Data2 data2 = (GlyphRasterizer.Data2)this.aw.get(index);
         if (data2 != null) {
            amount2 = Math.max(amount2, data2.advance());
         }
      }

      this.fp = amount2;
      GlyphRasterizer.Data2 data22 = (GlyphRasterizer.Data2)this.aw.get(32);
      this.nh = data22 != null ? data22.advance() : 0.25F;
      this.mr = this.aw.size();
   }

   public boolean cc() {
      return this.d != null;
   }

   void gt() {
      if (this.d == null && this.a_recovered3 != null) {
         GlyphRasterizer.Data3 a_recovered32 = this.a_recovered3;
         GpuDevice device = RenderSystem.getDevice();
         this.j = device.createTexture(() -> "MoreVisuals font " + this.a_recovered2.dv, 5, TextureFormat.RED8, a_recovered32.width(), a_recovered32.height(), 1, 1);
         device.createCommandEncoder().writeToTexture(this.j, a_recovered32.pixels(), Format.LUMINANCE, 0, 0, 0, 0, a_recovered32.width(), a_recovered32.height());
         this.l = device.createTextureView(this.j);
         this.d = TextureSetup.singleTexture(this.l, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
         this.yr = a_recovered32.width();
         this.cj = a_recovered32.height();
         this.a_recovered3 = null;
      }
   }

   void de() {
      if (this.l != null) {
         this.l.close();
      }

      if (this.j != null) {
         this.j.close();
      }

      this.l = null;
      this.j = null;
      this.d = null;
   }

   public TextureSetup a() {
      return this.d;
   }

   public int az() {
      return this.cj;
   }
}
