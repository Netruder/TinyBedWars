package net.syfr.tinybedwars.plugin.loot;

import lombok.AccessLevel;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.plugin.utils.ConfigurationProvider;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;

@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsLootManager {

    private static SimpleBedWarsLootManager instance;

    HashMap<LootType, SimpleBedWarsLootSettings> lootItems = new HashMap<>();

    private SimpleBedWarsLootManager(ConfigurationProvider provider) {
        this.load(provider);
    }

    public void load(ConfigurationProvider provider) {
        ConfigurationSection section = provider.getConfiguration().getConfigurationSection("loot");
        if (section == null) {
            return;
        }

        this.lootItems.clear();

        section.getKeys(false).forEach(key -> {
            LootType type = LootType.valueOf(key.toUpperCase());

            SimpleBedWarsLootSettings.SimpleBedWarsLootSettingsBuilder builder = SimpleBedWarsLootSettings.builder()
                    .spawnDelay(section.getInt(key + ".spawn_delay"))
                    .item(provider.createItemStackBuilder("loot." + key + ".item").build());

            this.lootItems.put(type, builder.build());
        });
    }

    public void setLootItem(LootType type, SimpleBedWarsLootSettings settings) {
        this.lootItems.put(type, settings);
    }

    public SimpleBedWarsLootSettings getLootSettings(LootType type) {
        return this.lootItems.get(type);
    }

    public static synchronized SimpleBedWarsLootManager getInstance() {
        if (instance == null) {
            instance = new SimpleBedWarsLootManager(ConfigurationProvider.getInstance());
        }
        return instance;
    }

}
