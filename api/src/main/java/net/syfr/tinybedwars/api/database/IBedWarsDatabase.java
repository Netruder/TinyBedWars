package net.syfr.tinybedwars.api.database;

import net.syfr.tinybedwars.api.player.IBedWarsStats;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public interface IBedWarsDatabase {

    void loadStats(UUID uuid, Consumer<Map<String, Integer>> callback);

    void insertStats(IBedWarsStats stats);

    void updateStats(IBedWarsStats stats);

}
