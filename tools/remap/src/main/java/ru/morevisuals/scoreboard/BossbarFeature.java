package ru.morevisuals.scoreboard;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.entity.boss.BossBar.Color;
import net.minecraft.entity.boss.BossBar.Style;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.font.FontFace;
import ru.morevisuals.font.FontStyle;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.render.canvas.GlassStyle;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.hud.VanillaHudLayout;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;

public final class BossbarFeature extends Feature {
   public int lk;
   public int qc;
   private static final float qh = 182.0F;
   private SettingTypes.BooleanSetting av;
   private static final float qb = 22.0F;
   private static final float dr = 6.0F;
   private final Map<java.util.UUID, BossbarFeature.Entry> at = new HashMap();
   public static final String aj = "ui.bossbar";
   private static final FontStyle dn = new FontStyle(FontFace.MONO_500, 10.0F, -0.020000001F, true);
   private SettingTypes.BooleanSetting i;

   static int a(Color color) {
      return switch (color) {
         case PINK -> -33352;
         case BLUE -> -10573569;
         case RED -> -41876;
         case GREEN -> -10754917;
         case YELLOW -> -14249;
         case PURPLE -> -4944641;
         case WHITE -> -1117449;
      };
   }

   private boolean a(DrawContext context) {
      Map<java.util.UUID, ClientBossBar> bossBars2 = MinecraftClient.getInstance().inGameHud.getBossBarHud().bossBars;
      if (bossBars2.isEmpty()) {
         return true;
      }

      if ((Boolean)this.av.a() && a(bossBars2)) {
         this.qc++;
         return false;
      }

      RenderBudget.a(RenderBudget.b("ui.bossbar"), ProfilingStage.GUI_EXTRACT);

      try {
         MinecraftClient instance = MinecraftClient.getInstance();
         TextRenderer textRenderer2 = instance.textRenderer;
         Canvas canvas2 = new Canvas(context);
         float amount = canvas2.d(1.0F);
         float amount2 = context.getScaledWindowWidth() / 2.0F - 91.0F;
         float amount3 = 3.0F;
         float[] values2 = MvHooks.shift.at("game.bossbar");
         if (values2 != null) {
            amount2 += values2[0];
            amount3 += values2[1];
         }

         float amount4 = bossBars2.size() * 22.0F;
         amount2 = VanillaHudLayout.o(amount2, 182.0F, context.getScaledWindowWidth());
         amount3 = VanillaHudLayout.o(amount3, amount4, context.getScaledWindowHeight());
         VanillaHudLayout.a("game.bossbar", amount2, amount3, 182.0F, amount4);
         long timestamp = System.nanoTime();
         int value = 0;

         for (ClientBossBar clientBossBar : bossBars2.values()) {
            float amount5 = amount3 + value * 22.0F;
            if (amount5 > context.getScaledWindowHeight() / 3.0F) {
               break;
            }

            int value2 = a(clientBossBar.getColor());
            float amount6 = Math.max(0.0F, Math.min(1.0F, clientBossBar.getPercent()));
            BossbarFeature.Entry entry = this.at.computeIfAbsent(clientBossBar.getUuid(), uUID -> {
               BossbarFeature.Entry entry2 = new BossbarFeature.Entry();
               entry2.ki = entry2.on = amount6;
               entry2.fh = timestamp;
               return entry2;
            });
            if (amount6 < entry.on - 5.0E-4F) {
               entry.fh = timestamp;
            }

            entry.on = amount6;
            if (amount6 >= entry.ki) {
               entry.ki = amount6;
            } else if (timestamp - entry.fh > 500000000L) {
               entry.ki = entry.ki + (amount6 - entry.ki) * 0.08F;
            }

            int width = textRenderer2.getWidth(clientBossBar.getName());
            context.drawText(textRenderer2, clientBossBar.getName(), Math.round(amount2 + 91.0F - width / 2.0F), Math.round(amount5), -1, true);
            float amount7 = amount5 + 10.0F;
            canvas2.a(amount2, amount7, 182.0F, 8.0F, 4.0F, GlassStyle.c, 1.0F);
            float amount8 = amount2 + 1.0F;
            float amount9 = 180.0F;
            float amount10 = amount7 + 1.0F;
            if (entry.ki > amount6) {
               canvas2.a(
                  amount8 + amount9 * amount6,
                  amount10,
                  amount9 * (entry.ki - amount6),
                  6.0F,
                  3.0F,
                  Canvas.a(ThemeColors.a(value2, -1, 0.55F), 0.55F),
                  Canvas.a(ThemeColors.a(value2, -1, 0.4F), 0.4F),
                  0,
                  false
               );
            }

            if (amount6 > 0.002F) {
               canvas2.a(amount8, amount10, amount9 * amount6, 6.0F, 3.0F, ThemeColors.a(value2, -1, 0.18F), ThemeColors.a(value2, -16777216, 0.21999998F), 50, false);
               canvas2.a(amount8 + 2.0F, amount10 + 0.6F, Math.max(0.0F, amount9 * amount6 - 4.0F), 1.4F, 0.7F, -1929379841, 16777215, 0, false);
               canvas2.a(amount8 + amount9 * amount6 - 3.0F, amount10 + 3.0F, 3.6F, Canvas.a(ThemeColors.a(value2, -1, 0.6F), 0.9F), Canvas.a(value2, 0.6F), 0);
            }

            int value3 = a(clientBossBar.getStyle());

            for (int index = 1; index < value3; index++) {
               canvas2.a(amount8 + amount9 * index / value3 - 0.4F, amount10, 0.8F, 6.0F, 0.0F, -1945432556, -1945432556, 0, false);
            }

            if ((Boolean)this.i.a()) {
               String text = Math.round(amount6 * 100.0F) + "%";
               canvas2.a(dn, text, amount2 + 182.0F + 4.0F * amount, canvas2.a(dn, amount10 + 3.0F), Canvas.a(ThemeColors.a(value2, -1, 0.35F), 0.95F));
            }

            value++;
         }

         this.at.keySet().retainAll(bossBars2.keySet());
         this.lk++;
         return true;
      } finally {
         RenderBudget.ht();
      }
   }

   static int a(Style style) {
      return switch (style) {
         case PROGRESS -> 0;
         case NOTCHED_6 -> 6;
         case NOTCHED_10 -> 10;
         case NOTCHED_12 -> 12;
         case NOTCHED_20 -> 20;
      };
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.at.clear();
      MvHooks.bossbar = this::a;
   }

   @Override
   protected void ah() {
      MvHooks.bossbar = null;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.i = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".percent", true));
      this.av = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".server_art", true));
   }

   public BossbarFeature() {
      super(FeatureDescriptor.b("ui.bossbar").a(FeatureCategory.INTERFACE).a("gauge").a(0, 0).c("bossbar", "боссбар", "босс", "полоса босса").a(true).a());
   }

   private static boolean a(Map<java.util.UUID, ClientBossBar> entries) {
      if (ScoreboardFonts.eh()) {
         return true;
      }

      TextRenderer textRenderer3 = MinecraftClient.getInstance().textRenderer;

      for (ClientBossBar clientBossBar2 : entries.values()) {
         if (ScoreboardFonts.a(clientBossBar2.getName(), textRenderer3)) {
            return true;
         }
      }

      return false;
   }

   private static final class Entry {
      float on;
      float ki;
      long fh;
   }
}
