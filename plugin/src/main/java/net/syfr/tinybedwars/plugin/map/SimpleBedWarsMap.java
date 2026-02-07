package net.syfr.tinybedwars.plugin.map;

import lombok.*;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.plugin.TinyBedWars;
import net.syfr.tinybedwars.plugin.loot.location.SimpleBedWarsLootLocation;
import net.syfr.tinybedwars.api.map.IBedWarsMap;
import net.syfr.tinybedwars.plugin.team.template.BedWarsTemplateTeam;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Set;

@Getter
@Builder
@ToString
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsMap implements IBedWarsMap {

    private static SimpleBedWarsMap instance;

    String name;
    World world;

    int maxHeight;
    int deathHeight;

    Location lobbyLocation;
    Location spectatorLocation;

    Set<Location> shops;
    Set<BedWarsTemplateTeam> templateTeams;
    Set<SimpleBedWarsLootLocation> lootLocations;

    public static synchronized SimpleBedWarsMap getInstance() {
        if (instance == null) {
            instance = SimpleBedWarsMapFactory.createBedWarsMap(TinyBedWars.getInstance().getConfigurationFile("map.yml"));
        }
        return instance;
    }

}
