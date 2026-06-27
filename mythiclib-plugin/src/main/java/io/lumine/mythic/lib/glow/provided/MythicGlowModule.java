package io.lumine.mythic.lib.glow.provided;

import io.lumine.mythic.lib.MythicLib;
import io.lumine.mythic.lib.glow.GlowModule;
import io.lumine.mythic.lib.util.lang3.Validate;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashMap;
import java.util.Map;

public class MythicGlowModule implements GlowModule {

    /**
     * One team per color
     */
    private final Map<ChatColor, Team> scoreboardTeams = new HashMap<>();

    /**
     * Glow color is saved at this location in the entity NBT tag
     */
    private static final NamespacedKey COLOR_TAG_PATH = new NamespacedKey(MythicLib.plugin, "glow_color");

    private int counter;

    @Override
    public void enable() {
        Scoreboard scoreboard = Bukkit.getServer().getScoreboardManager().getMainScoreboard();

        // Register teams. Folia (and some Paper forks) forbid editing the main
        // scoreboard, in which case colored glowing is gracefully disabled
        try {
            for (ChatColor color : ChatColor.values())
                if (color.isColor()) {
                    final String teamName = getTeamName(color);
                    final Team team = scoreboard.getTeam(teamName) == null ? scoreboard.registerNewTeam(teamName) : scoreboard.getTeam(teamName);
                    team.setColor(color);
                    scoreboardTeams.put(color, team);
                }
        } catch (UnsupportedOperationException exception) {
            scoreboardTeams.clear();
            MythicLib.plugin.getLogger().warning("Could not register glow teams (unsupported on this server), colored glowing is disabled");
        }
    }

    private String getTeamName(ChatColor color) {
        Validate.isTrue(color.isColor(), "Not a color");
        return "ml_glow_" + counter++;
    }

    @Override
    public void disable() {
        scoreboardTeams.forEach((color, team) -> team.unregister());
    }

    @Override
    public void setGlowing(Entity entity, ChatColor color) {
        Validate.isTrue(color.isColor(), "Not a color");
        final Team team = scoreboardTeams.get(color);
        if (team != null)
            team.addEntry(entity.getUniqueId().toString());
        entity.getPersistentDataContainer().set(COLOR_TAG_PATH, PersistentDataType.STRING, color.name());
        entity.setGlowing(true);
    }

    @Override
    public void disableGlowing(Entity entity) {
        entity.getPersistentDataContainer().remove(COLOR_TAG_PATH);
        entity.setGlowing(false);
    }
}
