package net.syfr.tinybedwars.plugin.player;

import org.bukkit.entity.Player;

public class SimpleBedWarsPlayerFactory {

    public static SimpleBedWarsPlayer createBedWarsPlayer(Player player) {
        return new SimpleBedWarsPlayer(player.getUniqueId(), player.getName());
    }

}
