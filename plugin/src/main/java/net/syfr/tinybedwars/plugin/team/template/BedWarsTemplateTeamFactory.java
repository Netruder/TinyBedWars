package net.syfr.tinybedwars.plugin.team.template;

import net.syfr.tinybedwars.api.throwables.BedWarsTemplateTeamCreationException;
import net.syfr.tinybedwars.plugin.utils.LocationAdapter;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Set;
import java.util.stream.Collectors;

public class BedWarsTemplateTeamFactory {

    public static BedWarsTemplateTeam createBedWarsTeam(ConfigurationSection configuration) throws BedWarsTemplateTeamCreationException {
        BedWarsTemplateTeam.BedWarsTemplateTeamBuilder builder = BedWarsTemplateTeam.builder();

        String name = configuration.getString("name");
        if (name == null) {
            throw new BedWarsTemplateTeamCreationException("name is null");
        }
        builder.name(name);

        try {
            ChatColor chatColor = ChatColor.valueOf(configuration.getString("chat_color").toUpperCase());
            builder.chatColor(chatColor);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BedWarsTemplateTeamCreationException("chatColor is null/unknown");
        }

        try {
            DyeColor dyeColor = DyeColor.valueOf(configuration.getString("dye_color").toUpperCase());
            builder.dyeColor(dyeColor);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BedWarsTemplateTeamCreationException("dyeColor is null/unknown");
        }

        builder.maxMembers(configuration.getInt("max_members"));

        Location spawnLocation = LocationAdapter.fromString(configuration.getString("spawn_location"));
        if (spawnLocation == null) {
            throw new BedWarsTemplateTeamCreationException("spawnLocation is null (probably a wrong formatting)");
        }
        builder.spawnLocation(spawnLocation);

        Set<Block> bedBlocks = configuration.getStringList("bed_blocks").stream()
                .map(k -> LocationAdapter.fromString(k).getBlock())
                .collect(Collectors.toSet());
        builder.bedBlocks(bedBlocks);

        return builder.build();
    }

}
