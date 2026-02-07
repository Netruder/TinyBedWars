package net.syfr.tinybedwars.api.shop.item;

import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import org.bukkit.inventory.ItemStack;

public interface IBedWarsShopItem {

    void buy(IBedWarsPlayer bedWarsPlayer, boolean shift);

    ItemStack getRealItemStack();

    ItemStack getIconItemStack();

}
