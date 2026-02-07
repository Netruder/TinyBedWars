package net.syfr.tinybedwars.plugin.shop;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.plugin.utils.ConfigurationProvider;
import net.syfr.tinybedwars.plugin.shop.item.SimpleBedWarsShopItem;
import net.syfr.tinybedwars.plugin.shop.item.SimpleBedWarsShopItemFactory;
import org.bukkit.configuration.ConfigurationSection;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class BedWarsShopManager {

    private static BedWarsShopManager instance;

    Set<SimpleBedWarsShopItem> shopItems = new LinkedHashSet<>();

    private BedWarsShopManager(ConfigurationProvider provider) {
        this.load(provider);
    }

    public void load(ConfigurationProvider provider) {
        ConfigurationSection section = provider.getConfiguration().getConfigurationSection("shop");
        if (section == null) {
            return;
        }

        this.shopItems.clear();

        section.getKeys(false).forEach(key -> this.shopItems.add(SimpleBedWarsShopItemFactory.createBedWarsShopItem(
                provider.createItemStackBuilder("shop." + key + ".item").build(),
                section.getString(key + ".price")
        )));
    }

    public static synchronized BedWarsShopManager getInstance() {
        if (instance == null) {
            instance = new BedWarsShopManager(ConfigurationProvider.getInstance());
        }
        return instance;
    }

}
