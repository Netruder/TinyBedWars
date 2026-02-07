package net.syfr.tinybedwars.plugin.player.state.impl;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.state.AbstractPlayerState;
import net.syfr.tinybedwars.plugin.player.state.PlayerState;
import net.syfr.tinybedwars.plugin.utils.ConfigurationProvider;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class LobbyPlayerState extends AbstractPlayerState {

    public LobbyPlayerState(IBedWarsPlayer bedWarsPlayer) {
        super(PlayerState.LOBBY, bedWarsPlayer);
    }

    @Override
    public void prepare() {
        IBedWarsPlayer bedWarsPlayer = this.getBedWarsPlayer();

        bedWarsPlayer.resetPlayer();
        bedWarsPlayer.setPlayerListName(bedWarsPlayer.getUsername());

        bedWarsPlayer.setItem(0,
                ConfigurationProvider.getInstance().createItemStackBuilder("items.team_selector").build());
        bedWarsPlayer.setItem(8,
                ConfigurationProvider.getInstance().createItemStackBuilder("items.leave").build());
    }

}
