package net.syfr.tinybedwars.plugin.game.state;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.game.state.IGameState;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;

@Getter
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public abstract class AbstractGameState implements IGameState {

    GameState enumState;
    SimpleBedWarsGame game;

}
