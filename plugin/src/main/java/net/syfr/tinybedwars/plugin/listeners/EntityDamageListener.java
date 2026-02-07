package net.syfr.tinybedwars.plugin.listeners;

import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class EntityDamageListener implements Listener {

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK || event.getEntityType() != EntityType.PLAYER) {
            return;
        }

        SimpleBedWarsPlayer bedWarsPlayer = SimpleBedWarsPlayerManager.getInstance().getPlayer((Player) event.getEntity());

        event.setCancelled(SimpleBedWarsGame.getInstance().getPlayersHandler().onPlayerDamage(bedWarsPlayer));
        if (!event.isCancelled()) {
            if (event.getFinalDamage() >= bedWarsPlayer.getHealth()) {
                event.setCancelled(true);
                SimpleBedWarsGame.getInstance().getPlayersHandler().onPlayerDeath(bedWarsPlayer);
            }
        }
    }

}
