package net.syfr.tinybedwars.api.game.handlers.players;

import net.syfr.tinybedwars.api.game.IBedWarsGame;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.api.team.IBedWarsTeam;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Optional;
import java.util.Set;

public interface IBedWarsPlayersHandler {

    IBedWarsGame getGame();

    IBedWarsPlayersHandler addPlayer(IBedWarsPlayer bedWarsPlayer, boolean teleport);

    IBedWarsPlayersHandler removePlayer(IBedWarsPlayer bedWarsPlayer);

    IBedWarsPlayersHandler onPlayerDeath(IBedWarsPlayer bedWarsPlayer);

    boolean onBlockBreak(IBedWarsPlayer bedWarsPlayer, Block block);

    boolean onBlockPlace(IBedWarsPlayer bedWarsPlayer, Block block);

    boolean onPlayerHit(IBedWarsPlayer damager, IBedWarsPlayer target);

    boolean onPlayerDamage(IBedWarsPlayer bedWarsPlayer);

    boolean onEntityClick(IBedWarsPlayer bedWarsPlayer, Entity entity);

    void onPlayerChat(IBedWarsPlayer bedWarsPlayer, AsyncPlayerChatEvent event);

    Set<? extends IBedWarsPlayer> getAllPlayers();

    Set<? extends IBedWarsTeam> getTeams();

    Set<? extends IBedWarsPlayer> getNoTeamPlayers();

    Set<? extends IBedWarsPlayer> getSpectators();

    Location getSpawnLocation(IBedWarsPlayer bedWarsPlayer);

    int getMinimalPlayers();

    int getMaximalPlayers();

    default IBedWarsPlayersHandler broadcastMessage(String message) {
        this.getAllPlayers().forEach(player -> player.sendMessage(message));
        return this;
    }

    default IBedWarsTeam getTeamByMember(IBedWarsPlayer bedWarsPlayer) {
        for (IBedWarsTeam team : this.getTeams()) {
            if (team.hasMember(bedWarsPlayer)) {
                return team;
            }
        }
        return null;
    }

    default IBedWarsTeam getTeamByBedBlock(Block block) {
        for (IBedWarsTeam team : this.getTeams()) {
            for (Block bedBlock : team.getBedBlocks()) {
                if (bedBlock.getLocation().equals(block.getLocation())) {
                    return team;
                }
            }
        }

        return null;
    }

    default IBedWarsTeam getLowestTeam() {
        Optional<? extends IBedWarsTeam> optionalTeam = this.getTeams().stream().findAny();
        if (!optionalTeam.isPresent()) {
            return null;
        }

        IBedWarsTeam team = optionalTeam.get();

        for (IBedWarsTeam bedWarsTeam : this.getTeams()) {
            if (bedWarsTeam.getActiveMembers().size() < team.getActiveMembers().size()) {
                team = bedWarsTeam;
            }
        }

        return team;
    }

    default boolean hasPlayer(IBedWarsPlayer bedWarsPlayer) {
        return this.getAllPlayers().contains(bedWarsPlayer);
    }

}
