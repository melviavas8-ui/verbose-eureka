package uwukozhurok.daamky.tab;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType;
import org.joml.Matrix3x2fStack;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.LogoTexture;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.performance.RenderBudget;
import uwukozhurok.daamky.performance.ProfilingStage;
import uwukozhurok.daamky.system.StreamerFeature;

public final class TabFeature extends Feature {
   public static final String gk = "ui.tab";
   public int zb;
   private SettingTypes.BooleanSetting ap;
   private FontStyle bv;
   private final SpringAnimation l = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
   private static final float mk = 9.0F;
   public int ff;
   private static final float b = 3.0F;
   private static final Comparator c = Comparator.<PlayerInfo>comparingInt(playerListEntry -> -playerListEntry.getTabListOrder())
      .thenComparingInt(playerListEntry2 -> playerListEntry2.getGameMode() == GameType.SPECTATOR ? 1 : 0)
      .thenComparing(playerListEntry3 -> Optional.ofNullable(playerListEntry3.getTeam()).map(PlayerTeam::getName).orElse(""))
      .thenComparing(playerListEntry4 -> playerListEntry4.getProfile().name(), String::compareToIgnoreCase);
   private long dt;
   public static volatile boolean fv;
   public int qo;
   private SettingTypes.EnumSetting p_recovered1;
   private FontStyle ds;
   private float p_recovered2;

   @Override
   protected void ah() {
      QjangleHooks.tab = null;
   }

   private boolean b(GuiGraphics context) {
      Minecraft instance = Minecraft.getInstance();
      if (instance.level != null && instance.player != null) {
         RenderBudget.a(RenderBudget.b("ui.tab"), ProfilingStage.GUI_EXTRACT);

         try {
            Scoreboard scoreboard2 = instance.level.getScoreboard();
            Objective objectiveForSlot = scoreboard2.getDisplayObjective(DisplaySlot.LIST);
            ArrayList items = new ArrayList<>(instance.player.connection.getListedOnlinePlayers());
            boolean enabled = fv || instance.options.keyPlayerList.isDown() && (!instance.isLocalServer() || items.size() > 1 || objectiveForSlot != null);
            PlayerTabOverlay playerListHud = instance.gui.getTabList();
            playerListHud.setVisible(enabled);
            long timestamp = System.nanoTime();
            float amount = this.dt == 0L ? 0.0F : Math.min(0.05F, (float)(timestamp - this.dt) / 1.0E9F);
            this.dt = timestamp;
            this.l.c(enabled ? 1.0F : 0.0F);
            this.l.s(amount);
            float amount2 = Math.max(0.0F, Math.min(1.0F, this.l.eg));
            if (amount2 < 0.01F) {
               return true;
            }

            this.a(context, instance, playerListHud, scoreboard2, objectiveForSlot, items, amount2);
            this.zb++;
            return true;
         } finally {
            RenderBudget.ht();
         }
      } else {
         return false;
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.p_recovered1 = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".sort", TabFeature.Mode.class, TabFeature.Mode.SERVER));
      this.ap = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".ms", true));
   }

   public TabFeature() {
      super(FeatureDescriptor.b("ui.tab").a(FeatureCategory.MISC).a("grid").a(0, 0).c("tab", "tablist", "player list", "таб", "список игроков", "пинг").a(true).a());
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.l.a_method1(0.0F);
      this.dt = 0L;
      QjangleHooks.tab = this::b;
   }

   private void a(
      Canvas canvas2,
      GuiGraphics context2,
      Font textRenderer2,
      TabFeature.Data data,
      float amount3,
      float amount4,
      float amount5,
      float amount6,
      float amount7,
      boolean enabled2,
      int value,
      float amount8
   ) {
      if (data.self()) {
         canvas2.b(amount3 + 2.0F, amount4 + 1.0F, amount5 - 4.0F, amount6 - 2.0F, 4.0F, ThemeColors.w(64), 8.0F);
         canvas2.a(amount3, amount4, amount5, amount6, 4.0F, ThemeColors.w(58), ThemeColors.w(30), 0, false);
      } else {
         canvas2.a(amount3, amount4, amount5, amount6, 4.0F, 251658239, 150994943, 0, false);
      }

      float amount9 = amount3 + 4.0F;
      float amount10 = amount4 + (amount6 - amount7) / 2.0F;
      AbstractTexture texture2 = Minecraft.getInstance().getTextureManager().getTexture(data.info().getSkin().body().texturePath());
      TextureSetup textureSetup = TextureSetup.singleTexture(texture2.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
      int value2 = data.spectator() ? -1711276033 : -1;
      canvas2.a(textureSetup, amount9, amount10, amount7, amount7, 2.0F, value2, 0.125F, 0.125F, 0.25F, 0.25F);
      if (data.info().showHat()) {
         canvas2.a(textureSetup, amount9, amount10, amount7, amount7, 2.0F, value2, 0.625F, 0.125F, 0.75F, 0.25F);
      }

      float amount11 = amount9 + amount7 + 5.0F;
      int value3 = (data.spectator() ? -1862270977 : -1) & 16777215 | value;
      context2.drawString(textRenderer2, data.name(), Math.round(amount11), Math.round(amount4 + (amount6 - 8.0F) / 2.0F), value3, true);
      if (data.mv()) {
         LogoTexture.h(canvas2, Math.round(amount11) + textRenderer2.width(data.name()) + 3.0F, amount4 + (amount6 - 9.0F) / 2.0F, 9.0F, data.spectator() ? 0.6F : 1.0F);
         this.qo++;
      }

      int latency = data.info().getLatency();
      float amount12 = amount3 + amount5 - 4.0F;
      if ((Boolean)this.ap.a()) {
         String text2 = latency < 0 ? "—" : Integer.toString(Math.min(999, latency));
         float amount13 = canvas2.b(this.ds, text2);
         canvas2.a(this.ds, text2, amount12 - amount13, canvas2.a(this.ds, amount4 + amount6 / 2.0F), ThemeColors.na);
         amount12 -= canvas2.b(this.ds, "999") + 4.0F;
      }

      int value4 = latency < 0 ? 0 : (latency < 75 ? 4 : (latency < 150 ? 3 : (latency < 300 ? 2 : 1)));
      int value5 = latency < 0 ? 1090519039 : (latency < 150 ? -9706598 : (latency < 300 ? -11930 : (latency < 600 ? -24742 : -41876)));

      for (int index = 0; index < 4; index++) {
         float amount14 = 2.5F + index * 1.6F;
         float amount15 = 2.0F;
         float amount16 = amount12 - 13.0F + index * 3.2F;
         canvas2.a(amount16, amount4 + amount6 / 2.0F + 3.6F - amount14, amount15, amount14, 0.8F, index < value4 ? value5 : 788529151, index < value4 ? value5 : 788529151, 0, false);
      }

      if (!data.scoreText().isEmpty()) {
         float amount17 = amount12 - 13.0F - 8.0F;
         float amount18 = canvas2.b(this.ds, data.scoreText());
         if (enabled2) {
            canvas2.a(this.ds, data.scoreText(), amount17 - amount18, canvas2.a(this.ds, amount4 + amount6 / 2.0F), -30053);
            c(canvas2, amount17 - amount18 - 6.0F, amount4 + amount6 / 2.0F, 2.6F);
         } else {
            canvas2.a(this.ds, data.scoreText(), amount17 - amount18, canvas2.a(this.ds, amount4 + amount6 / 2.0F), ThemeColors.ws);
         }
      }
   }

   private static void c(Canvas canvas3, float amount19, float amount20, float amount21) {
      int value6 = -41865;
      canvas3.a(amount19 - amount21 * 0.5F, amount20 - amount21 * 0.25F, amount21 * 0.55F, value6, value6, 0);
      canvas3.a(amount19 + amount21 * 0.5F, amount20 - amount21 * 0.25F, amount21 * 0.55F, value6, value6, 0);
      Matrix3x2fStack matrices = canvas3.a_method108().pose();
      matrices.pushMatrix();

      try {
         matrices.translate(amount19, amount20 + amount21 * 0.15F);
         matrices.rotate(0.7853981F);
         canvas3.a(-amount21 * 0.62F, -amount21 * 0.62F, amount21 * 1.2400001F, amount21 * 1.2400001F, amount21 * 0.15F, value6, value6, 0, false);
      } finally {
         matrices.popMatrix();
      }
   }

   private void a(GuiGraphics context3, Minecraft client2, PlayerTabOverlay playerListHud2, Scoreboard scoreboard3, Objective scoreboardObjective, List<PlayerInfo> items2, float amount22) {
      Font textRenderer3 = client2.font;
      Canvas canvas4 = new Canvas(context3);
      float amount23 = canvas4.d(1.0F);
      if (this.ds == null || this.p_recovered2 != amount23) {
         this.ds = new FontStyle(FontFace.MONO_500, 8.0F / amount23, -0.020000001F, true);
         this.bv = FontStyle.a(FontFace.GOLOS_500, 7.5F / amount23);
         this.p_recovered2 = amount23;
      }

      switch ((TabFeature.Mode)this.p_recovered1.a()) {
         case NAME:
            items2.sort(Comparator.comparing(playerListEntry5 -> playerListEntry5.getProfile().name(), String::compareToIgnoreCase));
            break;
         case PING:
            items2.sort(Comparator.comparingInt(playerListEntry6 -> playerListEntry6.getLatency() < 0 ? Integer.MAX_VALUE : playerListEntry6.getLatency()));
            break;
         default:
            items2.sort(c);
      }

      if (items2.size() > 80) {
         items2 = items2.subList(0, 80);
      }

      boolean enabled3 = scoreboardObjective != null && scoreboardObjective.getRenderType() == RenderType.HEARTS;
      ArrayList items3 = new ArrayList();
      float amount24 = 0.0F;
      float amount25 = 0.0F;

      for (PlayerInfo playerListEntry7 : items2) {
         Component text3 = StreamerFeature.dl() ? Component.literal(StreamerFeature.a(playerListEntry7.getProfile().id(), playerListEntry7.getProfile().name())) : playerListHud2.getNameForDisplay(playerListEntry7);
         int value7 = 0;
         String text4 = "";
         if (scoreboardObjective != null) {
            ReadOnlyScoreInfo score2 = scoreboard3.getPlayerScoreInfo(ScoreHolder.fromGameProfile(playerListEntry7.getProfile()), scoreboardObjective);
            if (score2 != null) {
               value7 = score2.value();
            }

            if (!enabled3) {
               NumberFormat numberFormatOr = scoreboardObjective.numberFormatOrDefault(StyledFormat.PLAYER_LIST_DEFAULT);
               text4 = ReadOnlyScoreInfo.safeFormatValue(score2, numberFormatOr).getString();
            } else {
               text4 = Integer.toString(value7);
            }
         }

         boolean enabled4 = playerListEntry7.getProfile().id().equals(client2.player.getUUID());
         boolean enabled5 = false;
         items3.add(new TabFeature.Data(playerListEntry7, text3, value7, text4, enabled4, playerListEntry7.getGameMode() == GameType.SPECTATOR, enabled5));
         amount24 = Math.max(amount24, textRenderer3.width(text3) + (enabled5 ? 12.0F : 0.0F));
         if (!text4.isEmpty()) {
            amount25 = Math.max(amount25, canvas4.b(this.ds, text4) + (enabled3 ? 9.0F : 0.0F));
         }
      }

      this.ff = items3.size();
      this.qo = 0;
      int value8 = Math.max(1, items3.size());
      int value9 = 1;

      int value10;
      for (value10 = value8; value10 > 20; value10 = (value8 + value9 - 1) / value9) {
         value9++;
      }

      float amount26 = 12.0F;
      float amount27 = 9.0F;
      float amount28 = 13.0F + (this.ap.a() ? canvas4.b(this.ds, "999") + 4.0F : 0.0F);
      float amount29 = 4.0F + amount27 + 5.0F + amount24 + (amount25 > 0.0F ? 8.0F + amount25 : 0.0F) + 8.0F + amount28 + 4.0F;
      float amount30 = 6.0F;
      float amount31 = 7.0F;
      float scaledWindowWidth = context3.guiWidth();
      float amount32 = scaledWindowWidth - 30.0F;
      if (value9 * amount29 + (value9 - 1) * amount30 + 2.0F * amount31 > amount32) {
         amount29 = (amount32 - 2.0F * amount31 - (value9 - 1) * amount30) / value9;
      }

      float amount33 = value9 * amount29 + (value9 - 1) * amount30;
      Component header2 = playerListHud2.header;
      Component footer2 = playerListHud2.footer;
      List<FormattedCharSequence> items4 = header2 == null ? List.of() : textRenderer3.split(header2, (int)Math.max(60.0F, amount32 - 2.0F * amount31));
      List<FormattedCharSequence> items5 = footer2 == null ? List.of() : textRenderer3.split(footer2, (int)Math.max(60.0F, amount32 - 2.0F * amount31));
      float amount34 = 0.0F;

      for (FormattedCharSequence orderedText : items4) {
         amount34 = Math.max(amount34, textRenderer3.width(orderedText));
      }

      for (FormattedCharSequence orderedText2 : items5) {
         amount34 = Math.max(amount34, textRenderer3.width(orderedText2));
      }

      float amount35 = Math.max(amount33, amount34) + 2.0F * amount31;
      float amount36 = items4.isEmpty() ? 0.0F : items4.size() * 10.0F + 6.0F;
      float amount37 = items5.isEmpty() ? 0.0F : items5.size() * 10.0F + 6.0F;
      float amount38 = amount31 + amount36 + value10 * amount26 + amount37 + amount31 + 9.0F;
      float amount39 = (ClientRuntime.a_method249().c("hud.island") ? 46.0F * amount23 : 10.0F) - (1.0F - amount22) * 8.0F;
      float amount40 = (scaledWindowWidth - amount35) / 2.0F;
      float amount41 = Canvas.sa;
      Canvas.sa = amount41 * amount22;
      int value11 = Math.round(255.0F * amount22) << 24;

      try {
         canvas4.b(amount40 + 10.0F, amount39 + 10.0F, amount35 - 20.0F, amount38 - 10.0F, 9.0F * amount23, ThemeColors.w(38), 18.0F);
         canvas4.a(amount40, amount39, amount35, amount38, 9.0F * amount23, GlassStyle.b, 1.0F);
         canvas4.a(amount40 + 12.0F * amount23, amount39, amount35 - 24.0F * amount23, 1.6F * amount23, 0.8F * amount23, ThemeColors.j(204), ThemeColors.w(64), 0, false);
         float amount42 = amount39 + amount31;

         for (FormattedCharSequence orderedText3 : items4) {
            context3.drawString(textRenderer3, orderedText3, Math.round(amount40 + (amount35 - textRenderer3.width(orderedText3)) / 2.0F), Math.round(amount42), 16777215 | value11, true);
            amount42 += 10.0F;
         }

         if (!items4.isEmpty()) {
            amount42 += 2.0F;
            canvas4.a(amount40 + amount35 / 2.0F - amount35 * 0.4F, amount42, amount35 * 0.4F, 1.0F, ThemeColors.w(0), ThemeColors.w(179));
            canvas4.a(amount40 + amount35 / 2.0F, amount42, amount35 * 0.4F, 1.0F, ThemeColors.w(179), ThemeColors.w(0));
            amount42 += 4.0F;
         }

         float amount43 = amount40 + (amount35 - amount33) / 2.0F;

         for (int index2 = 0; index2 < items3.size(); index2++) {
            TabFeature.Data data2 = (TabFeature.Data)items3.get(index2);
            int value12 = index2 / value10;
            int value13 = index2 % value10;
            float amount44 = amount43 + value12 * (amount29 + amount30);
            float amount45 = amount42 + value13 * amount26;
            this.a(canvas4, context3, textRenderer3, data2, amount44, amount45, amount29, amount26, amount27, enabled3, value11, amount23);
         }

         amount42 += value10 * amount26 + 3.0F;
         if (!items5.isEmpty()) {
            canvas4.a(amount40 + amount35 / 2.0F - amount35 * 0.4F, amount42, amount35 * 0.4F, 1.0F, ThemeColors.w(0), ThemeColors.w(128));
            canvas4.a(amount40 + amount35 / 2.0F, amount42, amount35 * 0.4F, 1.0F, ThemeColors.w(128), ThemeColors.w(0));
            amount42 += 4.0F;

            for (FormattedCharSequence orderedText4 : items5) {
               context3.drawString(textRenderer3, orderedText4, Math.round(amount40 + (amount35 - textRenderer3.width(orderedText4)) / 2.0F), Math.round(amount42), 16777215 | value11, true);
               amount42 += 10.0F;
            }
         }

         String text5 = Translations.a("qjangle.tab.count", items3.size());
         canvas4.a(this.bv, text5, amount40 + amount35 - amount31 - canvas4.b(this.bv, text5), canvas4.a(this.bv, amount39 + amount38 - 6.0F), ThemeColors.na);
      } finally {
         Canvas.sa = amount41;
      }
   }

   private record Data(PlayerInfo info, Component name, int score, String scoreText, boolean self, boolean spectator, boolean mv) {
   }

   public enum Mode {
      SERVER,
      NAME,
      PING;
   }
}
