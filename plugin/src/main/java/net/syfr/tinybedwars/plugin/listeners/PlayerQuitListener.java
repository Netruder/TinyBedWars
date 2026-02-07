package net.syfr.tinybedwars.plugin.listeners;

import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        SimpleBedWarsPlayer bedWarsPlayer = SimpleBedWarsPlayerManager.getInstance().getPlayer(event.getPlayer());
        bedWarsPlayer.setPlayer(null);

        SimpleBedWarsGame.getInstance().getPlayersHandler().removePlayer(bedWarsPlayer);

        event.setQuitMessage(null);
    }

}
