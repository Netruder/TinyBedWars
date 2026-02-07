package net.syfr.tinybedwars.api.team;

import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public interface IBedWarsTeam {

    boolean addMember(IBedWarsPlayer bedWarsPlayer);

    IBedWarsTeam removeMember(IBedWarsPlayer bedWarsPlayer, boolean checkElimination);

    IBedWarsTeam breakBed();

    IBedWarsTeam eliminate();

    boolean canRespawn();

    void updateScoreboard();

    Set<? extends IBedWarsPlayer> getActiveMembers();

    String getName();

    ChatColor getChatColor();

    String getColoredName();

    DyeColor getDyeColor();

    int getMaxMembers();

    Location getSpawnLocation();

    Set<Block> getBedBlocks();

    Set<? extends IBedWarsPlayer> getMembers();

    ItemStack getIcon();

    default boolean isFull() {
        return this.getMembers().size() >= this.getMaxMembers();
    }

    default boolean hasMember(IBedWarsPlayer bedWarsPlayer) {
        return this.getMembers().contains(bedWarsPlayer);
    }
}
