package net.syfr.tinybedwars.plugin.team.template;

import lombok.*;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.team.template.IBedWarsTemplateTeam;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.Set;

@Getter
@Builder
@ToString
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class BedWarsTemplateTeam implements IBedWarsTemplateTeam {

    String name;
    ChatColor chatColor;
    DyeColor dyeColor;
    int maxMembers;
    Location spawnLocation;
    Set<Block> bedBlocks;

}
