package net.syfr.tinybedwars.plugin.listeners;

import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import net.syfr.tinybedwars.plugin.player.state.PlayerState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class InventoryClickListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        SimpleBedWarsPlayer bedWarsPlayer = SimpleBedWarsPlayerManager.getInstance().getPlayer((Player) event.getWhoClicked());

        if (bedWarsPlayer.getState().getEnumState() != PlayerState.INGAME) {
            event.setCancelled(true);
        }
    }

}
