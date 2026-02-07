package net.syfr.tinybedwars.plugin.listeners;

import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import net.syfr.tinybedwars.plugin.player.state.PlayerState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPickupItemEvent;

public class PlayerPickupItemListener implements Listener {

    @EventHandler
    public void onPickup(PlayerPickupItemEvent event) {
        SimpleBedWarsPlayer bedWarsPlayer = SimpleBedWarsPlayerManager.getInstance().getPlayer(event.getPlayer());
        if (bedWarsPlayer.getState().getEnumState() != PlayerState.INGAME) {
            event.setCancelled(true);
        }
    }

}
