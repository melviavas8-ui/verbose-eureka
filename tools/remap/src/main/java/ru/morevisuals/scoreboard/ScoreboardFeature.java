package ru.morevisuals.scoreboard;

import java.util.Comparator;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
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

public final class ScoreboardFeature extends Feature {
   public static final String aq = "ui.scoreboard";
   public int jn;
   private SettingTypes.EnumSetting aj;
   private FontStyle al;
   public int xv;
   private SettingTypes.BooleanSetting cx;
   private static final Comparator<ScoreboardEntry> b = Comparator.comparing(ScoreboardEntry::value)
      .reversed()
      .thenComparing(ScoreboardEntry::owner, String.CASE_INSENSITIVE_ORDER);
   private float no = -1.0F;

   @Override
   protected void ah() {
      MvHooks.scoreboard = null;
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      MvHooks.scoreboard = this::a;
   }

   private static void a(DrawContext context, TextRenderer textRenderer2, Text text2, List<ScoreboardFeature.Data> items, NumberFormat numberFormat) {
      int width = textRenderer2.getWidth(text2);
      int width2 = textRenderer2.getWidth(": ");

      for (ScoreboardFeature.Data data : items) {
         int value2 = data.plain().isEmpty() ? 0 : textRenderer2.getWidth(data.score());
         width = Math.max(width, textRenderer2.getWidth(data.name()) + (value2 > 0 ? width2 + value2 : 0));
      }

      int value3 = items.size() * 9;
      int value4 = context.getScaledWindowHeight() / 2 + value3 / 3;
      int value5 = context.getScaledWindowWidth() - width - 3;
      int value6 = context.getScaledWindowWidth() - 3 + 2;
      int value7 = value4 - value3;
      float amount = value5 - 2;
      float amount2 = value7 - 10;
      float amount3 = value6 - amount;
      float amount4 = value4 - amount2;
      float[] values = MvHooks.shift.at("game.scoreboard");
      if (values != null) {
         amount += values[0];
         amount2 += values[1];
      }

      VanillaHudLayout.a("game.scoreboard", amount, amount2, amount3, amount4);
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.aj = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".numbers", ScoreboardFeature.Mode.class, ScoreboardFeature.Mode.ACCENT));
      this.cx = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".server_art", true));
   }

   private boolean a(DrawContext context2, ScoreboardObjective scoreboardObjective) {
      RenderBudget.a(RenderBudget.b("ui.scoreboard"), ProfilingStage.GUI_EXTRACT);

      try {
         MinecraftClient instance = MinecraftClient.getInstance();
         TextRenderer textRenderer3 = instance.textRenderer;
         Scoreboard scoreboard2 = scoreboardObjective.getScoreboard();
         NumberFormat numberFormatOr = scoreboardObjective.getNumberFormatOr(StyledNumberFormat.RED);
         List<ScoreboardFeature.Data> items2 = scoreboard2.getScoreboardEntries(scoreboardObjective).stream().filter(scoreboardEntry -> !scoreboardEntry.hidden()).sorted(b).limit(15L).map(scoreboardEntry2 -> {
            Team scoreHolderTeam = scoreboard2.getScoreHolderTeam(scoreboardEntry2.owner());
            MutableText mutableText = scoreboardEntry2.formatted(numberFormatOr);
            return new ScoreboardFeature.Data(Team.decorateName(scoreHolderTeam, scoreboardEntry2.name()), mutableText, mutableText.getString());
         }).toList();
         Text displayName = scoreboardObjective.getDisplayName();
         if ((Boolean)this.cx.a() && a(textRenderer3, displayName, items2)) {
            a(context2, textRenderer3, displayName, items2, numberFormatOr);
            this.jn++;
            return false;
         }

         Canvas canvas2 = new Canvas(context2);
         float amount5 = canvas2.d(1.0F);
         if (this.al == null || this.no != amount5) {
            this.al = new FontStyle(FontFace.MONO_500, 8.5F / amount5, -0.020000001F, true);
            this.no = amount5;
         }

         FontStyle fontStyle = this.al;
         ScoreboardFeature.Mode mode = (ScoreboardFeature.Mode)this.aj.a();
         float amount6 = 0.0F;
         float amount7 = 0.0F;

         for (ScoreboardFeature.Data data2 : items2) {
            amount7 = Math.max(amount7, textRenderer3.getWidth(data2.name()));
            float amount8 = mode != ScoreboardFeature.Mode.HIDDEN && !data2.plain().isEmpty()
               ? (mode == ScoreboardFeature.Mode.ACCENT ? canvas2.b(fontStyle, data2.plain()) : textRenderer3.getWidth(data2.score()))
               : 0.0F;
            amount6 = Math.max(amount6, amount8);
         }

         float amount9 = 7.0F;
         float amount10 = 11.0F;
         float amount11 = 16.0F;
         float amount12 = Math.max(textRenderer3.getWidth(displayName) + 2.0F * amount9, amount7 + (amount6 > 0.0F ? 10.0F + amount6 : 0.0F) + 2.0F * amount9 + 3.0F);
         float amount13 = amount11 + items2.size() * amount10 + 6.0F;
         float amount14 = context2.getScaledWindowWidth() - amount12;
         float amount15 = context2.getScaledWindowHeight() / 2.0F - amount13 / 2.0F + items2.size() * 3.0F;
         float[] values2 = MvHooks.shift.at("game.scoreboard");
         if (values2 != null) {
            amount14 += values2[0];
            amount15 += values2[1];
         }

         amount14 = VanillaHudLayout.o(amount14, amount12, context2.getScaledWindowWidth());
         amount15 = VanillaHudLayout.o(amount15, amount13, context2.getScaledWindowHeight());
         VanillaHudLayout.a("game.scoreboard", amount14, amount15, amount12, amount13);
         boolean enabled = amount14 + amount12 >= context2.getScaledWindowWidth() - 0.5F;
         canvas2.b(amount14, amount15, amount12, amount13, 9.0F * amount5, GlassStyle.b, 1.0F, enabled ? 96 : 0);
         float amount16 = enabled ? amount14 + amount12 - 2.2F * amount5 : amount14;
         canvas2.a(amount16, amount15 + 6.0F * amount5, 2.2F * amount5, amount13 - 12.0F * amount5, 1.1F * amount5, ThemeColors.w(230), ThemeColors.w(64), 0, false);
         float width3 = textRenderer3.getWidth(displayName);
         context2.drawText(textRenderer3, displayName, Math.round(amount14 + (amount12 - width3) / 2.0F), Math.round(amount15 + 4.0F), -1, true);
         float amount17 = amount15 + amount11 - 2.5F;
         canvas2.a(amount14 + amount12 / 2.0F - amount12 * 0.42F, amount17, amount12 * 0.42F, 1.0F, ThemeColors.w(0), ThemeColors.w(204));
         canvas2.a(amount14 + amount12 / 2.0F, amount17, amount12 * 0.42F, 1.0F, ThemeColors.w(204), ThemeColors.w(0));

         for (int index = 0; index < items2.size(); index++) {
            ScoreboardFeature.Data data3 = (ScoreboardFeature.Data)items2.get(index);
            float amount18 = amount15 + amount11 + index * amount10;
            if (index % 2 == 1) {
               canvas2.a(amount14 + 3.0F, amount18 - 1.0F, amount12 - 6.0F, amount10, 3.0F, 218103807, 218103807, 0, false);
            }

            context2.drawText(textRenderer3, data3.name(), Math.round(amount14 + amount9), Math.round(amount18 + 1.0F), -1, true);
            if (mode != ScoreboardFeature.Mode.HIDDEN && !data3.plain().isEmpty()) {
               if (mode == ScoreboardFeature.Mode.ACCENT) {
                  float amount19 = canvas2.b(fontStyle, data3.plain());
                  canvas2.a(fontStyle, data3.plain(), amount14 + amount12 - amount9 - 3.0F - amount19, canvas2.a(fontStyle, amount18 + 4.5F), ThemeColors.ws);
               } else {
                  context2.drawText(
                     textRenderer3, data3.score(), Math.round(amount14 + amount12 - amount9 - 3.0F - textRenderer3.getWidth(data3.score())), Math.round(amount18 + 1.0F), -1, true
                  );
               }
            }
         }

         this.xv++;
         return true;
      } finally {
         RenderBudget.ht();
      }
   }

   private static boolean a(TextRenderer textRenderer4, Text text3, List<ScoreboardFeature.Data> items3) {
      if (ScoreboardFonts.a(text3, textRenderer4)) {
         return true;
      }

      for (ScoreboardFeature.Data data4 : items3) {
         if (ScoreboardFonts.a(data4.name(), textRenderer4) || ScoreboardFonts.a(data4.score(), textRenderer4)) {
            return true;
         }
      }

      return false;
   }

   public ScoreboardFeature() {
      super(FeatureDescriptor.b("ui.scoreboard").a(FeatureCategory.INTERFACE).a("grid").a(0, 0).c("scoreboard", "табло", "скорборд", "сайдбар").a(true).a());
   }

   public enum Mode {
      ACCENT,
      SERVER,
      HIDDEN;
   }

   private record Data(Text name, Text score, String plain) {
   }
}
