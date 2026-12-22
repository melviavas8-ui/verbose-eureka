package ru.morevisuals.core;

import java.util.function.BiConsumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil.Type;
import ru.morevisuals.config.SettingTypes;

public final class KeyNames {
   private final FeatureRegistry a_recovered1;
   public static volatile BiConsumer<String, Boolean> a_recovered2 = (text, result) -> {};

   public void b(int value, int value2, int value3) {
      if (value2 == 1 && (value3 & 6) == 0) {
         MinecraftClient instance = MinecraftClient.getInstance();
         if (instance.currentScreen == null && instance.player != null) {
            for (Feature feature : this.a_recovered1.b()) {
               SettingTypes.KeybindSetting keybindSetting = this.a_recovered1.a_method253(feature.featureId());
               if (keybindSetting != null && (Integer)keybindSetting.a() == value) {
                  boolean enabled = !this.a_recovered1.l(feature.featureId());
                  this.a_recovered1.g(feature.featureId(), enabled);
                  a_recovered2.accept(feature.featureId(), enabled);
               }
            }
         }
      }
   }

   public KeyNames(FeatureRegistry featureRegistry) {
      this.a_recovered1 = featureRegistry;
   }

   public static String f(int value4) {
      if (value4 == -1) {
         return "—";
      } else {
         return (value4 < 65 || value4 > 90) && (value4 < 48 || value4 > 57)
            ? Type.KEYSYM.createFromCode(value4).getLocalizedText().getString()
            : String.valueOf((char)value4);
      }
   }
}
