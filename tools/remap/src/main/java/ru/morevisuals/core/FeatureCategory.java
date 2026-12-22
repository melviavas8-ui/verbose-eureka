package ru.morevisuals.core;

public enum FeatureCategory {
      HUD("HUD"),
      WORLD("Мир"),
      COMBAT("Бой"),
      PLAYER("Игрок"),
      COSMETICS("Косметика"),
      INTERFACE("Интерфейс"),
      SETTINGS("Настройки");

   public final String ft;

   FeatureCategory(String text) {
      this.ft = text;
   }
}
