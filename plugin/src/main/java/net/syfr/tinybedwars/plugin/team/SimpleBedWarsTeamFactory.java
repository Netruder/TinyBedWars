package net.syfr.tinybedwars.plugin.team;

import net.syfr.tinybedwars.plugin.team.template.BedWarsTemplateTeam;

import java.util.HashSet;

public class SimpleBedWarsTeamFactory {

    public static SimpleBedWarsTeam createBedWarsTeam(BedWarsTemplateTeam templateTeam) {
        return new SimpleBedWarsTeam(
                templateTeam.getName(),
                templateTeam.getChatColor(),
                templateTeam.getDyeColor(),
                templateTeam.getMaxMembers(),
                templateTeam.getSpawnLocation().clone(),
                new HashSet<>(templateTeam.getBedBlocks())
        );
    }

}
