package net.syfr.tinybedwars.api.team.template;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.Set;

public interface IBedWarsTemplateTeam {

    String getName();

    ChatColor getChatColor();

    DyeColor getDyeColor();

    int getMaxMembers();

    Location getSpawnLocation();

    Set<Block> getBedBlocks();

}
