package net.syfr.tinybedwars.api.player;

import net.syfr.tinybedwars.api.player.state.IPlayerState;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.Scoreboard;

import java.util.UUID;

public interface IBedWarsPlayer {

    UUID getUuid();

    String getUsername();

    IBedWarsStats getStats();

    IPlayerState getState();

    Player getPlayer();

    ItemStack getSkull();

    double getHealth();

    Inventory getInventory();

    IBedWarsPlayer resetPlayer();

    IBedWarsPlayer setPlayer(Player player);

    IBedWarsPlayer setStateAndPrepare(IPlayerState state);

    Location getLocation();

    IBedWarsPlayer sendMessage(String message);

    IBedWarsPlayer teleport(Location location);

    IBedWarsPlayer kick(String reason);

    IBedWarsPlayer setItem(int slot, ItemStack itemStack);

    IBedWarsPlayer addItem(ItemStack itemStack);

    IBedWarsPlayer showPlayer(IBedWarsPlayer otherPlayer);

    IBedWarsPlayer hidePlayer(IBedWarsPlayer otherPlayer);

    IBedWarsPlayer setFly(boolean fly);

    IBedWarsPlayer setPlayerListName(String name);

    IBedWarsPlayer setCollideWithEntities(boolean collide);

    IBedWarsPlayer setScoreboard(Scoreboard scoreboard);

    default boolean isOnline() {
        return this.getPlayer() != null;
    }

}
