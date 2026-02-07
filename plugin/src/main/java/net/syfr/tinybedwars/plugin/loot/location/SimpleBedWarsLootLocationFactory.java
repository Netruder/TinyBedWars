package net.syfr.tinybedwars.plugin.loot.location;

import net.syfr.tinybedwars.plugin.loot.LootType;
import net.syfr.tinybedwars.plugin.loot.SimpleBedWarsLootManager;
import net.syfr.tinybedwars.plugin.utils.LocationAdapter;
import org.bukkit.Location;

import java.util.Optional;

public class SimpleBedWarsLootLocationFactory {

    public static Optional<SimpleBedWarsLootLocation> createBedWarsLootLocation(String configurationString) {
        String[] values = configurationString.split(":");

        if (values.length != 2) {
            return Optional.empty();
        }

        String type = values[0].toUpperCase();
        LootType lootType;
        try {
            lootType = LootType.valueOf(type);
        } catch (Exception exception) {
            return Optional.empty();
        }

        Location location = LocationAdapter.fromString(values[1]);
        if (location == null) {
            return Optional.empty();
        }

        return Optional.of(
                SimpleBedWarsLootLocation.builder()
                        .ticksSinceLastSpawn(0)
                        .location(location)
                        .settings(SimpleBedWarsLootManager.getInstance().getLootSettings(lootType))
                        .build()
        );
    }

}
