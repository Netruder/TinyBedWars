package net.syfr.tinybedwars.plugin.loot.location;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.syfr.tinybedwars.api.loot.location.IBedWarsLootLocation;
import net.syfr.tinybedwars.plugin.loot.SimpleBedWarsLootSettings;
import org.bukkit.Location;

@Getter
@Builder
@ToString
@EqualsAndHashCode
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsLootLocation implements IBedWarsLootLocation {

    SimpleBedWarsLootSettings settings;
    Location location;

    @EqualsAndHashCode.Exclude @NonFinal int ticksSinceLastSpawn;

    public SimpleBedWarsLootLocation tick(int ticks) {
        this.ticksSinceLastSpawn += ticks;
        return this;
    }

    public SimpleBedWarsLootLocation spawn() {
        this.ticksSinceLastSpawn = 0;
        this.location.getWorld().dropItemNaturally(this.location, this.settings.getItem());
        return this;
    }

    public boolean shouldSpawn() {
        return this.ticksSinceLastSpawn >= this.settings.getSpawnDelay();
    }

    @Override
    public SimpleBedWarsLootLocation clone() {
        return new SimpleBedWarsLootLocation(this.settings, this.location, 0);
    }

}
