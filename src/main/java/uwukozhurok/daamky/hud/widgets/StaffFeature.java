package uwukozhurok.daamky.hud.widgets;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.ui.layout.ThemeColors;

public final class StaffFeature extends Feature implements HudRenderer {
   private static final String[] WORDS = {"helper", "moder", "admin", "staff", "хелпер", "модер", "админ", "куратор", "стажер", "стажёр"};
   private VanillaHudLayout.Entry place;

   public StaffFeature() {
      super(FeatureDescriptor.b("hud.staff").a(FeatureCategory.RENDER).a("shield").a(0, 0).c("staff", "персонал", "админы").a(false).a());
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.place = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 170F, 60F,
         (screenW, screenH, scale) -> new float[]{8.0F, screenH * 0.4F});
   }

   @Override
   public void a(Canvas canvas, DeltaTracker tickCounter) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player == null || mc.level == null) {
         return;
      }

      float s = canvas.d(1.0F);
      if (mc.getConnection() == null) {
         return;
      }

      List<String> names = new ArrayList<>();
      List<Boolean> hidden = new ArrayList<>();
      for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
         String name = info.getProfile().name();
         if (name.equals(player.getGameProfile().name()) || names.size() >= 10) {
            continue;
         }

         PlayerTeam team = mc.level.getScoreboard().getPlayersTeam(name);
         String tag = ((team == null ? "" : team.getPlayerPrefix().getString())
            + (info.getTabListDisplayName() == null ? "" : info.getTabListDisplayName().getString())).toLowerCase(Locale.ROOT);
         for (String word : WORDS) {
            if (tag.contains(word)) {
               names.add(name);
               hidden.add(info.getGameMode() == GameType.SPECTATOR);
               break;
            }
         }
      }

      float row = 18.0F * s;
      float w = 170.0F * s;
      float h = 30.0F * s + Math.max(1, names.size()) * row;
      float x = canvas.b(VanillaHudLayout.o(8.0F * s + this.place.aj() * s, w, canvas.r()));
      float y = canvas.b(VanillaHudLayout.o(canvas.e() * 0.4F + this.place.bl() * s, h, canvas.e()));
      VanillaHudLayout.a(this.featureId(), x, y, w, h);
      canvas.a(x, y, w, h, 10.0F * s, GlassStyle.b, 1.0F);
      canvas.a(HudText.dq, "Staff", x + 12.0F * s, canvas.a(HudText.dq, y + 14.0F * s), ThemeColors.nh);
      if (names.isEmpty()) {
         canvas.a(HudText.w, "Никого нет", x + 12.0F * s, canvas.a(HudText.w, y + 26.0F * s + row / 2.0F), 0xFF8A8F9C);
      }

      for (int i = 0; i < names.size(); i++) {
         float cy = y + 26.0F * s + i * row + row / 2.0F;
         canvas.a(HudText.ai, names.get(i), x + 12.0F * s, canvas.a(HudText.ai, cy), -1);
         String mark = hidden.get(i) ? "vanish" : "online";
         canvas.a(HudText.w, mark, x + w - 12.0F * s - canvas.b(HudText.w, mark), canvas.a(HudText.w, cy), hidden.get(i) ? 0xFFFF6B6B : 0xFF6BE3A0);
      }
   }
}
