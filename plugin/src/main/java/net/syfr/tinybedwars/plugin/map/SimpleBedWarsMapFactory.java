package net.syfr.tinybedwars.plugin.map;

import net.syfr.tinybedwars.plugin.loot.location.SimpleBedWarsLootLocation;
import net.syfr.tinybedwars.plugin.loot.location.SimpleBedWarsLootLocationFactory;
import net.syfr.tinybedwars.plugin.team.template.BedWarsTemplateTeamFactory;
import net.syfr.tinybedwars.plugin.team.template.BedWarsTemplateTeam;
import net.syfr.tinybedwars.api.throwables.BedWarsMapCreationException;
import net.syfr.tinybedwars.api.throwables.BedWarsTemplateTeamCreationException;
import net.syfr.tinybedwars.plugin.utils.LocationAdapter;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class SimpleBedWarsMapFactory {

    public static SimpleBedWarsMap createBedWarsMap(File file) throws BedWarsMapCreationException {
        FileConfiguration configuration = YamlConfiguration.loadConfiguration(file);

        SimpleBedWarsMap.SimpleBedWarsMapBuilder builder = SimpleBedWarsMap.builder();

        String name = configuration.getString("name");
        if (name == null) {
            throw new BedWarsMapCreationException("name is null");
        }
        builder.name(name);

        String worldName = configuration.getString("world");
        if (worldName == null) {
            throw new BedWarsMapCreationException("worldName is null");
        }

        World world = Bukkit.getWorld(worldName);
        if (world == null) {

            world = new WorldCreator(worldName)
                    .generateStructures(false)
                    .type(WorldType.FLAT)
                    .generator("2;0;1;")
                    .createWorld();
        }
        world.setWeatherDuration(0);
        world.setTime(1000);
        world.setDifficulty(Difficulty.EASY);
        world.setAutoSave(false);
        world.setGameRuleValue("doDaylightCycle", "false");

        builder.world(world);

        builder.maxHeight(configuration.getInt("max_height"));
        builder.deathHeight(configuration.getInt("death_height"));

        Location lobbyLocation = LocationAdapter.fromString(configuration.getString("lobby_location"));
        if (lobbyLocation == null) {
            throw new BedWarsMapCreationException("lobbyLocation is null (probably a wrong formatting)");
        }
        builder.lobbyLocation(lobbyLocation);

        Location spectatorLocation = LocationAdapter.fromString(configuration.getString("spectator_location"));
        if (spectatorLocation == null) {
            throw new BedWarsMapCreationException("spectatorLocation is null (probably a wrong formatting)");
        }
        builder.spectatorLocation(spectatorLocation);

        Set<Location> shops = configuration.getStringList("shops").stream()
                .map(LocationAdapter::fromString)
                .collect(Collectors.toSet());
        builder.shops(shops);

        ConfigurationSection teamsSection = configuration.getConfigurationSection("template_teams");
        if (teamsSection == null) {
            throw new BedWarsMapCreationException("teamsSection is null");
        }

        Set<BedWarsTemplateTeam> templateTeams = teamsSection.getKeys(false).stream()
                .map(k -> {
                    try {
                        return BedWarsTemplateTeamFactory.createBedWarsTeam(teamsSection.getConfigurationSection(k));
                    } catch (BedWarsTemplateTeamCreationException exception) {
                        throw new BedWarsMapCreationException("templateTeam " + k + " is null");
                    }
                })
                .collect(Collectors.toCollection(LinkedHashSet::new));
        builder.templateTeams(templateTeams);

        Set<SimpleBedWarsLootLocation> lootLocations = configuration.getStringList("loot_locations").stream()
                .map(k -> {
                    Optional<SimpleBedWarsLootLocation> lootLocation = SimpleBedWarsLootLocationFactory.createBedWarsLootLocation(k);
                    if (!lootLocation.isPresent()) {
                        throw new BedWarsMapCreationException("lootLocation " + k + " is null");
                    }
                    return lootLocation.get();
                })
                .collect(Collectors.toSet());
        builder.lootLocations(lootLocations);

        return builder.build();
    }

}
