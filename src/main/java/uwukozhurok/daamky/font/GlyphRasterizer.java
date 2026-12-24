package uwukozhurok.daamky.font;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;

public final class GlyphRasterizer {
   public static final int tm = 8;
   static final int qg = 1024;
   static final int re = 2;
   public static final float qe = 16.0F;
   public static final int py = 128;

   public static GlyphRasterizer.Data3 a(ByteBuffer byteBuffer, TrueTypeReader trueTypeReader, int value, int[] values) {
      STBTTFontinfo sTBTTFontinfo = STBTTFontinfo.create();
      if (!STBTruetype.stbtt_InitFont(sTBTTFontinfo, byteBuffer)) {
         throw new IllegalArgumentException("stb_truetype cannot read this font");
      }

      float amount = STBTruetype.stbtt_ScaleForMappingEmToPixels(sTBTTFontinfo, value);
      float amount2 = trueTypeReader.dp;
      int[] values2 = new int[1];
      int[] values3 = new int[1];
      int[] values4 = new int[1];
      int[] values5 = new int[1];
      HashMap entries = new HashMap();
      ArrayList<GlyphRasterizer.Data> items = new ArrayList();

      for (int value2 : values) {
         int value3 = trueTypeReader.s(value2);
         if (value3 != 0) {
            float amount3 = trueTypeReader.a_method155(value3) / amount2;
            ByteBuffer byteBuffer2 = STBTruetype.stbtt_GetGlyphSDF(sTBTTFontinfo, amount, value3, 8, (byte)-128, 16.0F, values2, values3, values4, values5);
            if (byteBuffer2 != null && values2[0] > 0 && values3[0] > 0) {
               byte[] values6 = new byte[values2[0] * values3[0]];
               byteBuffer2.get(0, values6);
               STBTruetype.stbtt_FreeSDF(byteBuffer2);
               items.add(new GlyphRasterizer.Data(value2, value3, amount3, values2[0], values3[0], values4[0], values5[0], values6, new int[2]));
            } else {
               entries.put(value2, new GlyphRasterizer.Data2(value2, value3, amount3, false, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               if (byteBuffer2 != null) {
                  STBTruetype.stbtt_FreeSDF(byteBuffer2);
               }
            }
         }
      }

      items.sort((data, data2) -> data2.h - data.h);
      int value4 = 2;
      int value5 = 2;
      int value6 = 0;

      for (GlyphRasterizer.Data data3 : items) {
         if (data3.w + 4 > 1024) {
            throw new IllegalStateException("glyph wider than the atlas: U+" + Integer.toHexString(data3.cp));
         }

         if (value4 + data3.w + 2 > 1024) {
            value4 = 2;
            value5 += value6 + 2;
            value6 = 0;
         }

         data3.at[0] = value4;
         data3.at[1] = value5;
         value4 += data3.w + 2;
         value6 = Math.max(value6, data3.h);
      }

      int value7 = value5 + value6 + 2 + 3 & -4;
      ByteBuffer byteBuffer3 = BufferUtils.createByteBuffer(1024 * value7);

      for (GlyphRasterizer.Data data4 : items) {
         for (int index = 0; index < data4.h; index++) {
            byteBuffer3.put((data4.at[1] + index) * 1024 + data4.at[0], data4.px, index * data4.w, data4.w);
         }

         entries.put(
            data4.cp,
            new GlyphRasterizer.Data2(
               data4.cp,
               data4.glyph,
               data4.advance,
               true,
               (float)data4.xo / value,
               (float)data4.yo / value,
               (float)(data4.xo + data4.w) / value,
               (float)(data4.yo + data4.h) / value,
               data4.at[0] / 1024.0F,
               (float)data4.at[1] / value7,
               (data4.at[0] + data4.w) / 1024.0F,
               (float)(data4.at[1] + data4.h) / value7
            )
         );
      }

      return new GlyphRasterizer.Data3(1024, value7, byteBuffer3, entries);
   }

   private GlyphRasterizer() {
   }

   private record Data(int cp, int glyph, float advance, int w, int h, int xo, int yo, byte[] px, int[] at) {
   }

   public record Data2(
      int codepoint, int glyphId, float advance, boolean visible, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1
   ) {
   }

   public record Data3(int width, int height, ByteBuffer pixels, Map glyphs) {
   }
}
