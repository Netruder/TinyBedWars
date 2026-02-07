package net.syfr.tinybedwars.api.loot.location;

import net.syfr.tinybedwars.api.loot.IBedWarsLootSettings;
import org.bukkit.Location;

public interface IBedWarsLootLocation {

    IBedWarsLootSettings getSettings();

    Location getLocation();

    int getTicksSinceLastSpawn();

    IBedWarsLootLocation tick(int ticks);

    IBedWarsLootLocation spawn();

    boolean shouldSpawn();

    default IBedWarsLootLocation spawnIfNeeded() {
        if (this.shouldSpawn()) {
            this.spawn();
        }
        return this;
    }

}
