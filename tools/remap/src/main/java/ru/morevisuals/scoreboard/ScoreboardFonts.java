package ru.morevisuals.scoreboard;

import java.util.Optional;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.resource.Resource;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.StyleSpriteSource.Font;
import net.minecraft.util.Identifier;
import net.minecraft.util.Unit;

public final class ScoreboardFonts {
   static final int fs = 20;
   private static final Set a = Set.of("minecraft:default", "minecraft:uniform", "minecraft:alt", "minecraft:illageralt", "minecraft:include/space");
   static final int oc = 12;
   private static boolean o;
   private static final String[] c = new String[]{"pink", "blue", "red", "green", "yellow", "purple", "white"};
   private static int dn = Integer.MIN_VALUE;

   private ScoreboardFonts() {
   }

   static boolean a(Style style, int value) {
      return style.getFont() instanceof Font font2 && !a.contains(font2.id().toString()) ? true : value >= 57344 && value <= 63743 || value >= 983040;
   }

   public static boolean a(Text text2, TextRenderer textRenderer) {
      int[] values = new int[]{0};
      boolean[] values2 = new boolean[]{false};
      text2.visit((style2, text3) -> {
         int value2 = 0;

         while (value2 < text3.length()) {
            int value3 = text3.codePointAt(value2);
            value2 += Character.charCount(value3);
            if (a(style2, value3)) {
               int width = textRenderer.getWidth(StringVisitable.styled(new String(Character.toChars(value3)), style2));
               if (width < 0) {
                  values[0] -= width;
               }

               if (width > 20 || values[0] > 12) {
                  values2[0] = true;
                  return Optional.of(Unit.INSTANCE);
               }
            }
         }

         return Optional.empty();
      }, Style.EMPTY);
      return values2[0];
   }

   public static boolean eh() {
      MinecraftClient instance = MinecraftClient.getInstance();
      int value4 = instance.getResourcePackManager().getEnabledIds().hashCode();
      if (value4 != dn) {
         dn = value4;
         o = false;

         for (String text4 : c) {
            for (String text5 : new String[]{"_background", "_progress"}) {
               Identifier identifier = Identifier.ofVanilla("textures/gui/sprites/boss_bar/" + text4 + text5 + ".png");
               Optional resource2 = instance.getResourceManager().getResource(identifier);
               if (resource2.isPresent() && !"vanilla".equals(((Resource)resource2.get()).getPackId())) {
                  o = true;
               }
            }
         }
      }

      return o;
   }
}
