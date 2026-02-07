package net.syfr.tinybedwars.api.player.state;

import net.syfr.tinybedwars.api.player.IBedWarsPlayer;

public interface IPlayerState {

    IBedWarsPlayer getBedWarsPlayer();

    void prepare();

}
