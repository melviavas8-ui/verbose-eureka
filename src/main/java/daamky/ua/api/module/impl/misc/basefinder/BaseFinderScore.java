package daamky.ua.api.module.impl.misc.basefinder;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public final class BaseFinderScore {
    private static final String MISSING = "\u043d\u0435\u0442";

    private BaseFinderScore() {
    }

    public static String read(Minecraft client) {
        try {
            return BaseFinderScore.title(client);
        }
        catch (Exception ignored) {
            return MISSING;
        }
    }

    private static String title(Minecraft client) {
        if (client == null || client.level == null) {
            return MISSING;
        }
        Scoreboard scoreboard = client.level.getScoreboard();
        Objective objective = BaseFinderScore.objective(client, scoreboard);
        if (objective == null) {
            return MISSING;
        }
        Component display = objective.getDisplayName();
        if (display == null) {
            return MISSING;
        }
        String plain = display.getString();
        if (plain == null) {
            return MISSING;
        }
        String stripped = ChatFormatting.stripFormatting((String)plain);
        String text = (stripped == null ? plain : stripped).trim();
        return text.isEmpty() ? MISSING : text;
    }

    private static Objective objective(Minecraft client, Scoreboard scoreboard) {
        Objective colored;
        DisplaySlot slot;
        PlayerTeam team;
        LocalPlayer player = client.player;
        if (player != null && (team = scoreboard.getPlayersTeam(player.getScoreboardName())) != null && (slot = DisplaySlot.teamColorToSlot((ChatFormatting)team.getColor())) != null && (colored = scoreboard.getDisplayObjective(slot)) != null) {
            return colored;
        }
        return scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
    }
}

