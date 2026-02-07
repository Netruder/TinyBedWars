package net.syfr.tinybedwars.plugin.loot;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.loot.IBedWarsLootSettings;
import org.bukkit.inventory.ItemStack;

@Getter
@Builder
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsLootSettings implements IBedWarsLootSettings {

    int spawnDelay;
    ItemStack item;

}
