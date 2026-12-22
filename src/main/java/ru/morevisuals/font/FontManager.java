package ru.morevisuals.font;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import org.lwjgl.BufferUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.morevisuals.core.TaskExecutors;

public final class FontManager {
   private static final Logger s = LoggerFactory.getLogger("MoreVisuals");
   private static final Map m = new EnumMap<>(FontFace.class);
   private static final Map av = new EnumMap<>(FontFace.class);
   private static final Set g = EnumSet.noneOf(FontFace.class);

   public static void a(FontFace... values) {
      for (FontFace fontFace : values) {
         a_method110(fontFace);
      }
   }

   private FontManager() {
   }

   private static void a_method110(FontFace fontFace2) {
      if (!av.containsKey(fontFace2) && !m.containsKey(fontFace2) && !g.contains(fontFace2)) {
         m.put(fontFace2, CompletableFuture.supplyAsync(() -> c(fontFace2), TaskExecutors.a_method243()));
      }
   }

   public static boolean a_method111(FontFace fontFace3) {
      return av.containsKey(fontFace3);
   }

   public static FontAtlas b(FontFace fontFace4) {
      FontAtlas fontAtlas = (FontAtlas)av.get(fontFace4);
      if (fontAtlas == null) {
         a_method110(fontFace4);
      }

      return fontAtlas;
   }

   static FontAtlas c(FontFace fontFace5) {
      long timestamp = System.nanoTime();

      byte[] values2;
      try (InputStream resourceAsStream = FontManager.class.getResourceAsStream(fontFace5.ad())) {
         if (resourceAsStream == null) {
            throw new IllegalStateException("missing " + fontFace5.ad());
         }

         values2 = resourceAsStream.readAllBytes();
      } catch (IOException exception) {
         throw new UncheckedIOException(exception);
      }

      TrueTypeReader trueTypeReader = new TrueTypeReader(values2);
      ByteBuffer byteBuffer = BufferUtils.createByteBuffer(values2.length).put(values2).flip();
      GlyphRasterizer.Data3 data3 = GlyphRasterizer.a(byteBuffer, trueTypeReader, fontFace5.kv, GlyphLayout.bh);
      s.info(
         "MoreVisuals: font {} ready: {} glyphs, atlas {}x{}, {} ms",
         new Object[]{fontFace5.dv, data3.glyphs().size(), data3.width(), data3.height(), (System.nanoTime() - timestamp) / 1000000L}
      );
      return new FontAtlas(fontFace5, trueTypeReader, data3);
   }

   public static void ct() {
      if (!m.isEmpty()) {
         Iterator iterator2 = m.entrySet().iterator();

         while (iterator2.hasNext()) {
            Entry entry = (Entry)iterator2.next();
            FontFace fontFace6 = (FontFace)entry.getKey();
            CompletableFuture future = (CompletableFuture)entry.getValue();
            if (future.isDone()) {
               iterator2.remove();

               try {
                  FontAtlas fontAtlas2 = (FontAtlas)future.join();
                  fontAtlas2.gt();
                  av.put(fontFace6, fontAtlas2);
               } catch (RuntimeException exception2) {
                  g.add(fontFace6);
                  s.error("MoreVisuals: font {} failed to load, the game font is used instead", fontFace6, exception2);
               }
            }
         }
      }
   }
}
