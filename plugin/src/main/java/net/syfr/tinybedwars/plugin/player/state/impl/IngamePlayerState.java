package net.syfr.tinybedwars.plugin.player.state.impl;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.player.state.AbstractPlayerState;
import net.syfr.tinybedwars.plugin.player.state.PlayerState;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class IngamePlayerState extends AbstractPlayerState {

    public IngamePlayerState(IBedWarsPlayer bedWarsPlayer) {
        super(PlayerState.INGAME, bedWarsPlayer);
    }

    @Override
    public void prepare() {
        IBedWarsPlayer bedWarsPlayer = this.getBedWarsPlayer();

        bedWarsPlayer.resetPlayer();

        SimpleBedWarsGame game = SimpleBedWarsGame.getInstance();
        game.getPlayersHandler().getSpectators().forEach(spectator -> {
            bedWarsPlayer.hidePlayer(spectator);
            spectator.showPlayer(bedWarsPlayer);
        });
    }

}
