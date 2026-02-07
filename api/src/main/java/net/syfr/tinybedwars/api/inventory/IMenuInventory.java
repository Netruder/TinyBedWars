package net.syfr.tinybedwars.api.inventory;

import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.function.Consumer;

public interface IMenuInventory {

    Inventory getInventory();

    HashMap<Integer, Consumer<InventoryClickEvent>> getItemConsumers();

    IMenuInventory unregister();

    void update();

    IMenuInventory setItem(int slot, ItemStack itemStack);

    IMenuInventory setItem(int slot, ItemStack itemStack, Consumer<InventoryClickEvent> consumer);

    IMenuInventory open(IBedWarsPlayer bedWarsPlayer);

    void onClick(InventoryClickEvent event);

}
