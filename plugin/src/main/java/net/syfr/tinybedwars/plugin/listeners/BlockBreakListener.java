package net.syfr.tinybedwars.plugin.listeners;

import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockBreakListener implements Listener {

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        event.setCancelled(SimpleBedWarsGame.getInstance().getPlayersHandler().onBlockBreak(
                SimpleBedWarsPlayerManager.getInstance().getPlayer(event.getPlayer()), event.getBlock()));
    }

}
