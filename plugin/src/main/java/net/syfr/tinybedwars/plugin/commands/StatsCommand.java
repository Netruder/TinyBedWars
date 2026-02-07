package net.syfr.tinybedwars.plugin.commands;

import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsStats;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class StatsCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        if (!(commandSender instanceof Player)) {
            return true;
        }

        SimpleBedWarsPlayer player = SimpleBedWarsPlayerManager.getInstance().getPlayer((Player) commandSender);
        SimpleBedWarsStats stats = player.getStats();
        LanguageProvider language = LanguageProvider.getInstance();

        if (!stats.getLoaded().get()) {
            player.sendMessage(language.getMessage("game.stats.not_loaded"));
            return true;
        }

        player.sendMessage(language.getMessage("game.stats.title"));
        player.sendMessage(language.getMessage("game.stats.games", stats.getGames().get()));
        player.sendMessage(language.getMessage("game.stats.wins", stats.getWins().get()));
        player.sendMessage(language.getMessage("game.stats.kills", stats.getKills().get()));
        player.sendMessage(language.getMessage("game.stats.broken_beds", stats.getBrokenBeds().get()));

        return true;
    }

}
