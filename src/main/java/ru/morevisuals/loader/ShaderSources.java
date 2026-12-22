package ru.morevisuals.loader;

import com.mojang.blaze3d.shaders.ShaderType;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.jspecify.annotations.Nullable;

public final class ShaderSources {
   private ShaderSources() {
   }

   public static @Nullable String c(Identifier identifier, ShaderType shaderType) {
      Identifier identifier2 = shaderType.idConverter().idToFile(identifier);

      try {
         if ("minecraft".equals(identifier.getNamespace())) {
            Optional resource2 = Minecraft.getInstance().getVanillaPackResources().asProvider().getResource(identifier2);
            if (resource2.isEmpty()) {
               return null;
            }

            try (BufferedReader reader = ((Resource)resource2.get()).openAsReader()) {
               return a(reader);
            }
         }

         if ("morevisuals".equals(identifier.getNamespace())) {
            try (InputStream resourceAsStream = ShaderSources.class.getClassLoader().getResourceAsStream("assets/" + identifier2.getNamespace() + "/" + identifier2.getPath())) {
               return resourceAsStream == null ? null : new String(resourceAsStream.readAllBytes(), StandardCharsets.UTF_8);
            }
         }
      } catch (IOException | RuntimeException exception) {
         org.slf4j.LoggerFactory.getLogger("MoreVisuals").warn("MoreVisuals: no startup source for {} shader {}: {}", new Object[]{shaderType, identifier, exception.toString()});
      }

      return null;
   }

   private static String a(Reader reader2) throws IOException {
      StringBuilder stringBuilder = new StringBuilder();
      char[] values = new char[4096];

      int value;
      while ((value = reader2.read(values)) > 0) {
         stringBuilder.append(values, 0, value);
      }

      return stringBuilder.toString();
   }
}
