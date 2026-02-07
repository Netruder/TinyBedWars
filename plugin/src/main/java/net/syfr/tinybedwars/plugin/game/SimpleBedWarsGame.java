package net.syfr.tinybedwars.plugin.game;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.syfr.tinybedwars.api.game.IBedWarsGame;
import net.syfr.tinybedwars.api.game.state.IGameState;
import net.syfr.tinybedwars.api.game.timer.IBedWarsTimer;
import net.syfr.tinybedwars.api.team.IBedWarsTeam;
import net.syfr.tinybedwars.plugin.TinyBedWars;
import net.syfr.tinybedwars.plugin.game.handlers.menus.SimpleBedWarsMenusHandler;
import net.syfr.tinybedwars.plugin.game.handlers.players.SimpleBedWarsPlayersHandler;
import net.syfr.tinybedwars.plugin.game.state.AbstractGameState;
import net.syfr.tinybedwars.plugin.game.state.impl.IngameGameState;
import net.syfr.tinybedwars.plugin.game.state.impl.LobbyGameState;
import net.syfr.tinybedwars.plugin.game.timer.impl.BedWarsEndTimer;
import net.syfr.tinybedwars.plugin.loot.location.SimpleBedWarsLootLocation;
import net.syfr.tinybedwars.plugin.map.SimpleBedWarsMap;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.state.impl.SpectatorPlayerState;
import net.syfr.tinybedwars.plugin.team.SimpleBedWarsTeam;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.entity.Entity;
import org.bukkit.scoreboard.Scoreboard;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@ToString
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsGame implements IBedWarsGame {

    private static SimpleBedWarsGame instance;

    String uniqueId;
    SimpleBedWarsMap map;

    Set<SimpleBedWarsLootLocation> lootLocations;
    Set<Entity> shopEntities = new HashSet<>();

    @NonFinal @Setter SimpleBedWarsPlayersHandler playersHandler;
    @NonFinal @Setter SimpleBedWarsMenusHandler menusHandler;

    @NonFinal @Setter Scoreboard scoreboard;

    @NonFinal @Setter AbstractGameState state = new LobbyGameState(this);
    @NonFinal @Setter IBedWarsTimer timer;

    @Override
    public SimpleBedWarsGame setStateAndStart(IGameState state) {
        this.state = (AbstractGameState) state;
        this.state.start();
        return this;
    }

    @Override
    public SimpleBedWarsGame start() {
        this.playersHandler.getNoTeamPlayers().forEach(player -> this.playersHandler.getLowestTeam().addMember(player));
        this.playersHandler.getNoTeamPlayers().clear();

        this.playersHandler.getTeams().forEach(team -> {
            Set<SimpleBedWarsPlayer> members = team.getActiveMembers();
            if (members.isEmpty()) {
                team.breakBed();
            } else {
                members.forEach(member -> {
                    member.getStats().addGame();
                });
            }
        });

        return this.setStateAndStart(new IngameGameState(this));
    }

    @Override
    public SimpleBedWarsGame finish(IBedWarsTeam winner) {
        if (winner == null) {
            this.getPlayersHandler().broadcastMessage(LanguageProvider.getInstance().getMessage("game.state.draw"));
        } else {
            winner.getActiveMembers().forEach(member -> member.getStats().addWin());
            this.getPlayersHandler().broadcastMessage(
                    LanguageProvider.getInstance().getMessage("game.state.winner", winner.getColoredName()));
        }

        this.playersHandler.getAllPlayers().forEach(player -> player.getStats().save());

        this.shopEntities.forEach(Entity::remove);
        this.shopEntities.clear();

        this.playersHandler.getTeams().forEach(team -> {
            team.getActiveMembers().forEach(player -> player.setStateAndPrepare(new SpectatorPlayerState((SimpleBedWarsPlayer) player)));
            this.getPlayersHandler().getSpectators().addAll(team.getActiveMembers().stream()
                    .map(k -> (SimpleBedWarsPlayer) k)
                    .collect(Collectors.toSet()));
            team.getMembers().clear();
        });

        this.menusHandler.getTeleporterMenu().update();
        this.startTimer(new BedWarsEndTimer(TinyBedWars.getInstance(), this, true));

        return this;
    }

    @Override
    public SimpleBedWarsTeam calculateWinner() {
        SimpleBedWarsTeam winner = null;

        for (SimpleBedWarsTeam team : this.getPlayersHandler().getTeams()) {
            if (team.getState() != SimpleBedWarsTeam.State.ELIMINATED) {
                if (winner == null) {
                    winner = team;
                } else {
                    return null;
                }
            }
        }

        return winner;
    }

    @Override
    public void setState(IGameState state) {
        this.state = (AbstractGameState) state;
    }

    public static synchronized SimpleBedWarsGame getInstance() {
        if (instance == null) {
            instance = SimpleBedWarsGameFactory.createBedWarsGame(SimpleBedWarsMap.getInstance());
        }
        return instance;
    }

}
