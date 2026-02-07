package net.syfr.tinybedwars.api.game;

import net.syfr.tinybedwars.api.game.handlers.menus.IBedWarsMenusHandler;
import net.syfr.tinybedwars.api.game.handlers.players.IBedWarsPlayersHandler;
import net.syfr.tinybedwars.api.game.state.IGameState;
import net.syfr.tinybedwars.api.game.timer.IBedWarsTimer;
import net.syfr.tinybedwars.api.loot.location.IBedWarsLootLocation;
import net.syfr.tinybedwars.api.map.IBedWarsMap;
import net.syfr.tinybedwars.api.team.IBedWarsTeam;
import org.bukkit.entity.Entity;
import org.bukkit.scoreboard.Scoreboard;

import java.util.Set;

public interface IBedWarsGame {

    IBedWarsGame start();

    IBedWarsGame finish(IBedWarsTeam winner);

    IBedWarsTeam calculateWinner();

    String getUniqueId();

    IBedWarsMap getMap();

    IBedWarsPlayersHandler getPlayersHandler();

    IBedWarsMenusHandler getMenusHandler();

    Set<? extends IBedWarsLootLocation> getLootLocations();

    Set<Entity> getShopEntities();

    Scoreboard getScoreboard();

    IGameState getState();

    IBedWarsTimer getTimer();

    void setState(IGameState state);

    void setTimer(IBedWarsTimer timer);

    default IBedWarsGame setStateAndStart(IGameState state) {
        this.setState(state);
        this.getState().start();
        return this;
    }

    default IBedWarsGame startTimer(IBedWarsTimer timer) {
        this.stopTimer();
        this.setTimer(timer);
        this.getTimer().start();
        return this;
    }

    default IBedWarsGame stopTimer() {
        if (this.getTimer() != null) {
            this.getTimer().stop();
        }
        return this;
    }

}
