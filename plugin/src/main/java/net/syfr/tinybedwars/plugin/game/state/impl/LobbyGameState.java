package net.syfr.tinybedwars.plugin.game.state.impl;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.game.state.AbstractGameState;
import net.syfr.tinybedwars.plugin.game.state.GameState;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class LobbyGameState extends AbstractGameState {

    public LobbyGameState(SimpleBedWarsGame game) {
        super(GameState.LOBBY, game);
    }

    @Override
    public void start() {
        this.getGame().getPlayersHandler().broadcastMessage(LanguageProvider.getInstance().getMessage("game.state.lobby_started"));
    }

}
