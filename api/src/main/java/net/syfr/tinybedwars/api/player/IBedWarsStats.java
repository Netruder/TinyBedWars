package net.syfr.tinybedwars.api.player;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public interface IBedWarsStats {

    IBedWarsPlayer getPlayer();

    AtomicBoolean getLoaded();

    AtomicInteger getGames();

    AtomicInteger getWins();

    AtomicInteger getKills();

    AtomicInteger getBrokenBeds();

    IBedWarsStats addGame();

    IBedWarsStats addWin();

    IBedWarsStats addKill();

    IBedWarsStats addBrokenBed();

    IBedWarsStats load();

    IBedWarsStats save();

}
