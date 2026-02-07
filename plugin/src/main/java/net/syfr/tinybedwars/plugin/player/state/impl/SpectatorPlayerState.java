package net.syfr.tinybedwars.plugin.player.state.impl;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.player.state.AbstractPlayerState;
import net.syfr.tinybedwars.plugin.player.state.PlayerState;
import net.syfr.tinybedwars.plugin.utils.ConfigurationProvider;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SpectatorPlayerState extends AbstractPlayerState {

    public SpectatorPlayerState(IBedWarsPlayer bedWarsPlayer) {
        super(PlayerState.SPECTATOR, bedWarsPlayer);
    }

    @Override
    public void prepare() {
        IBedWarsPlayer bedWarsPlayer = this.getBedWarsPlayer();

        bedWarsPlayer.resetPlayer();
        bedWarsPlayer.setPlayerListName(bedWarsPlayer.getUsername());
        bedWarsPlayer.setFly(true);
        bedWarsPlayer.setCollideWithEntities(false);

        bedWarsPlayer.setItem(0,
                ConfigurationProvider.getInstance().createItemStackBuilder("items.teleporter").build());
        bedWarsPlayer.setItem(8,
                ConfigurationProvider.getInstance().createItemStackBuilder("items.leave").build());

        SimpleBedWarsGame game = SimpleBedWarsGame.getInstance();

        game.getPlayersHandler().getSpectators().forEach(spectator -> {
            spectator.hidePlayer(bedWarsPlayer);
            bedWarsPlayer.hidePlayer(spectator);
        });

        game.getPlayersHandler().getTeams().forEach(team -> team.getActiveMembers().forEach(player -> {
            player.hidePlayer(bedWarsPlayer);
            bedWarsPlayer.showPlayer(player);
        }));
    }

}
