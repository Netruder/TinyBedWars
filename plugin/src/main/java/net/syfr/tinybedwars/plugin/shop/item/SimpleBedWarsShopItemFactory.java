package net.syfr.tinybedwars.plugin.shop.item;

import net.syfr.tinybedwars.plugin.loot.SimpleBedWarsLootManager;
import net.syfr.tinybedwars.plugin.loot.LootType;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class SimpleBedWarsShopItemFactory {

    public static SimpleBedWarsShopItem createBedWarsShopItem(ItemStack item, String priceString) {
        SimpleBedWarsShopItem.SimpleBedWarsShopItemBuilder builder = SimpleBedWarsShopItem.builder()
                .realItemStack(item);

        Map<LootType, Integer> price = new LinkedHashMap<>();
        for (String element : priceString.split(";")) {
            String[] values = element.split(":");
            price.put(LootType.valueOf(values[0].toUpperCase()), Integer.parseInt(values[1]));
        }

        List<String> lore = new LinkedList<>();
        lore.add(LanguageProvider.getInstance().getMessage("menus.shop.price"));
        price.forEach((type, amount) -> {
            lore.add(LanguageProvider.getInstance().getMessage("menus.shop.price_string",
                    amount,
                    SimpleBedWarsLootManager.getInstance().getLootSettings(type).getItem().getItemMeta().getDisplayName()));
        });

        ItemStack iconItemStack = item.clone();
        ItemMeta meta = iconItemStack.getItemMeta();
        meta.setLore(lore);
        iconItemStack.setItemMeta(meta);

        return builder
                .price(price)
                .iconItemStack(iconItemStack)
                .build();
    }

}
