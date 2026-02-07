package net.syfr.tinybedwars.plugin.commands;

import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.game.state.GameState;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class StartCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        SimpleBedWarsGame game = SimpleBedWarsGame.getInstance();

        if (game.getState().getEnumState() != GameState.LOBBY) {
            commandSender.sendMessage(LanguageProvider.getInstance().getMessage("game.timer.already_started"));
            return true;
        }

        if (game.getPlayersHandler().getAllPlayers().size() < game.getPlayersHandler().getMinimalPlayers()) {
            commandSender.sendMessage(LanguageProvider.getInstance().getMessage("game.timer.cant_force_start"));
            return true;
        }

        game.getPlayersHandler().broadcastMessage(
                LanguageProvider.getInstance().getMessage("game.timer.force_started", commandSender.getName()));
        game.start();

        return true;
    }

}
