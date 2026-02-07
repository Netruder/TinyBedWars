package net.syfr.tinybedwars.plugin.listeners;

import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class PlayerInteractEntityListener implements Listener {

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        event.setCancelled(SimpleBedWarsGame.getInstance().getPlayersHandler().onEntityClick(
                SimpleBedWarsPlayerManager.getInstance().getPlayer(event.getPlayer()),
                event.getRightClicked()));
    }

}
