package net.syfr.tinybedwars.plugin.listeners;

import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class EntityDamageByEntityListener implements Listener {

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getEntityType() != EntityType.PLAYER) {
            event.setCancelled(true);
            return;
        }

        SimpleBedWarsPlayer target = SimpleBedWarsPlayerManager.getInstance().getPlayer((Player) event.getEntity());
        SimpleBedWarsPlayer damager = null;

        if (event.getDamager().getType() == EntityType.PLAYER) {
            damager = SimpleBedWarsPlayerManager.getInstance().getPlayer((Player) event.getDamager());
        } else if (event.getDamager() instanceof Projectile) {
            Projectile projectile = (Projectile) event.getDamager();
            if (projectile.getShooter() instanceof Player) {
                damager = SimpleBedWarsPlayerManager.getInstance().getPlayer((Player) projectile.getShooter());
            }
        }

        if (damager == null) {
            event.setCancelled(SimpleBedWarsGame.getInstance().getPlayersHandler().onPlayerDamage(target));
        } else {
            event.setCancelled(SimpleBedWarsGame.getInstance().getPlayersHandler().onPlayerHit(damager, target));
        }

        if (!event.isCancelled()) {
            if (event.getFinalDamage() >= target.getHealth()) {
                event.setCancelled(true);
                SimpleBedWarsGame.getInstance().getPlayersHandler().onPlayerDeath(target);
            }
        }
    }

}
