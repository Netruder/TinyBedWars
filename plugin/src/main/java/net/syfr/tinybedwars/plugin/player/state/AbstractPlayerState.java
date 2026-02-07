package net.syfr.tinybedwars.plugin.player.state;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.api.player.state.IPlayerState;

@Getter
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public abstract class AbstractPlayerState implements IPlayerState {

    PlayerState enumState;
    IBedWarsPlayer bedWarsPlayer;

}
