package net.syfr.tinybedwars.api.map;

import net.syfr.tinybedwars.api.loot.location.IBedWarsLootLocation;
import net.syfr.tinybedwars.api.team.template.IBedWarsTemplateTeam;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Set;

public interface IBedWarsMap {

    String getName();

    World getWorld();

    int getMaxHeight();

    int getDeathHeight();

    Location getLobbyLocation();

    Location getSpectatorLocation();

    Set<Location> getShops();

    Set<? extends IBedWarsTemplateTeam> getTemplateTeams();

    Set<? extends IBedWarsLootLocation> getLootLocations();

}
