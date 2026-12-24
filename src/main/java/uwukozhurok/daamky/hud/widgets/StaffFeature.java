package uwukozhurok.daamky.hud.widgets;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.render.canvas.Canvas;

public final class StaffFeature extends Feature implements HudRenderer {
   private static final String[] WORDS = {"admin", "moder", "helper", "owner", "curator", "staff", "dev", "support",
      "админ", "модер", "хелпер", "куратор", "стаж", "владел", "разработ", "саппорт"};
   private VanillaHudLayout.Entry place;
   private List<HudListPanel.Row> rows = List.of();
   private final HudListPanel panel = new HudListPanel();
   private Object lastConnection;
   private long nextRefresh;

   public StaffFeature() {
      super(FeatureDescriptor.b("hud.staff").a(FeatureCategory.RENDER).a("shield").a(0, 0)
         .c("staff", "персонал", "админы").a(true).a());
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.place = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 140F, 49F,
         (w, h, s) -> new float[]{8.0F * s, h * 0.4F});
   }

   private void refresh(Minecraft mc) {
      if (mc.player == null || mc.level == null || mc.getConnection() == null) {
         rows = List.of();
         return;
      }
      List<HudListPanel.Row> updated = new ArrayList<>();
      for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
         String name = info.getProfile().name();
         if (name.equals(mc.player.getGameProfile().name())) continue;
         PlayerTeam team = mc.level.getScoreboard().getPlayersTeam(name);
         String tag = ((team == null ? "" : team.getPlayerPrefix().getString()) + " " +
            (info.getTabListDisplayName() == null ? "" : info.getTabListDisplayName().getString()))
            .toLowerCase(Locale.ROOT).replace(name.toLowerCase(Locale.ROOT), "");
         for (String word : WORDS) {
            if (!tag.contains(word)) continue;
            boolean spectator = info.getGameMode() == GameType.SPECTATOR;
            updated.add(new HudListPanel.Row(name, spectator ? "spectator" : "online", spectator ? 0xFFFF6B6B : 0xFF6BE3A0));
            break;
         }
      }
      updated.sort(Comparator.comparing(HudListPanel.Row::name, String.CASE_INSENSITIVE_ORDER));
      rows = List.copyOf(updated);
   }

   @Override
   public void a(Canvas canvas, DeltaTracker tickCounter) {
      Minecraft mc = Minecraft.getInstance();
      long now = System.nanoTime();
      if (lastConnection != mc.getConnection() || now >= nextRefresh) {
         lastConnection = mc.getConnection();
         refresh(mc);
         nextRefresh = now + 250_000_000L;
      }
      panel.draw(canvas, featureId(), "Staff", place, rows, false, false, "Nobody online");
   }
}
