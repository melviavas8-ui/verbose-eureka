package ru.morevisuals.loader;

import java.util.Locale;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

public final class ConnectionMessages {
   public static int vi;

   private ConnectionMessages() {
   }

   public static boolean a(Text text2) {
      if (!b(text2)) {
         return false;
      }

      vi++;
      return true;
   }

   static boolean b(Text text3) {
      if (text3.getContent() instanceof TranslatableTextContent translatableTextContent && translatableTextContent.getKey().startsWith("zakoopt.guard")) {
         return true;
      } else {
         String text4 = text3.getString().toLowerCase(Locale.ROOT);
         return text4.contains("zakoopt") && (text4.contains("ошибк") || text4.contains("error") || text4.contains("latest.log"));
      }
   }
}
