package net.syfr.tinybedwars.api.game.state;

import net.syfr.tinybedwars.api.game.IBedWarsGame;

public interface IGameState {

    IBedWarsGame getGame();

    void start();

}
