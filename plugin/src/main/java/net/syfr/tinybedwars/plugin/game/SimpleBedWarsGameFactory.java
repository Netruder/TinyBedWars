package net.syfr.tinybedwars.plugin.game;

import net.syfr.tinybedwars.plugin.game.handlers.menus.SimpleBedWarsMenusHandler;
import net.syfr.tinybedwars.plugin.game.handlers.players.SimpleBedWarsPlayersHandler;
import net.syfr.tinybedwars.plugin.loot.location.SimpleBedWarsLootLocation;
import net.syfr.tinybedwars.plugin.map.SimpleBedWarsMap;
import net.syfr.tinybedwars.plugin.team.SimpleBedWarsTeam;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import net.syfr.tinybedwars.plugin.team.SimpleBedWarsTeamFactory;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class SimpleBedWarsGameFactory {

    private static final int UNIQUE_ID_SIZE = 6;
    private static final String UNIQUE_ID_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";

    public static SimpleBedWarsGame createBedWarsGame(SimpleBedWarsMap map) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();

        String scoreboardName = LanguageProvider.getInstance().getMessage("game.scoreboard.title");
        Objective objective = scoreboard.getObjective(scoreboardName);
        if (objective != null) {
            objective.unregister();
        }

        objective = scoreboard.registerNewObjective(
                LanguageProvider.getInstance().getMessage("game.scoreboard.title"),
                "dummy");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        scoreboard.getTeams().forEach(Team::unregister);

        Set<SimpleBedWarsTeam> teams = map.getTemplateTeams().stream()
                .map(SimpleBedWarsTeamFactory::createBedWarsTeam)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Objective finalObjective = objective;
        teams.forEach(team -> {
            Team scoreboardTeam = scoreboard.registerNewTeam(team.getColoredName());
            scoreboardTeam.addEntry(ChatColor.COLOR_CHAR + String.valueOf(team.getChatColor().getChar()));

            team.setScoreboardObjective(finalObjective);
            team.setScoreboardTeam(scoreboardTeam);

            team.updateScoreboard();
        });

        Set<SimpleBedWarsLootLocation> lootLocations = map.getLootLocations().stream()
                .map(SimpleBedWarsLootLocation::clone)
                .collect(Collectors.toSet());

        SimpleBedWarsGame game = new SimpleBedWarsGame(generateUniqueId(), map, lootLocations);

        game.setPlayersHandler(new SimpleBedWarsPlayersHandler(game, teams));
        game.setMenusHandler(new SimpleBedWarsMenusHandler(game));
        game.setScoreboard(scoreboard);

        return game;
    }

    private static String generateUniqueId() {
        Random random = new Random();
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < UNIQUE_ID_SIZE; i++) {
            builder.append(UNIQUE_ID_CHARS.charAt(random.nextInt(UNIQUE_ID_CHARS.length())));
        }

        return builder.toString();
    }

}
