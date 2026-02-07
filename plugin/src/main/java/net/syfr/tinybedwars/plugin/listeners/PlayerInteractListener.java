package net.syfr.tinybedwars.plugin.listeners;

import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import net.syfr.tinybedwars.plugin.player.state.PlayerState;
import net.syfr.tinybedwars.plugin.utils.ConfigurationProvider;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerInteractListener implements Listener {

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (item == null || (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)) {
            return;
        }

        SimpleBedWarsPlayer bedWarsPlayer = SimpleBedWarsPlayerManager.getInstance().getPlayer(event.getPlayer());

        if (bedWarsPlayer.getState().getEnumState() == PlayerState.SPECTATOR &&
                item.equals(ConfigurationProvider.getInstance().createItemStackBuilder("items.teleporter").build())) {

            event.setCancelled(true);
            SimpleBedWarsGame.getInstance().getMenusHandler().getTeleporterMenu().open(bedWarsPlayer);
            return;
        }

        if (item.equals(ConfigurationProvider.getInstance().createItemStackBuilder("items.leave").build())) {
            event.setCancelled(true);
            bedWarsPlayer.kick(LanguageProvider.getInstance().getMessage("game.players.you_left"));
            return;
        }

        if (bedWarsPlayer.getState().getEnumState() == PlayerState.LOBBY &&
                item.equals(ConfigurationProvider.getInstance().createItemStackBuilder("items.team_selector").build())) {

            event.setCancelled(true);
            SimpleBedWarsGame.getInstance().getMenusHandler().getTeamSelectionMenu().open(bedWarsPlayer);
        }
    }

}
