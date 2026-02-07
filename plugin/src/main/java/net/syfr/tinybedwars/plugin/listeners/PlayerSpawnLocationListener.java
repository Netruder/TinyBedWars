package net.syfr.tinybedwars.plugin.listeners;

import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

public class PlayerSpawnLocationListener implements Listener {

    @EventHandler
    public void onSpawn(PlayerSpawnLocationEvent event) {
        event.setSpawnLocation(SimpleBedWarsGame.getInstance().getPlayersHandler().getSpawnLocation(
                SimpleBedWarsPlayerManager.getInstance().getPlayer(event.getPlayer())));
    }

}
