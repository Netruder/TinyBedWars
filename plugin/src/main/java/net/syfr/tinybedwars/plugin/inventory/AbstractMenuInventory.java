package net.syfr.tinybedwars.plugin.inventory;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.inventory.IMenuInventory;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.function.Consumer;

@Getter
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public abstract class AbstractMenuInventory implements Listener, IMenuInventory {

    private static final int[] SIZES = {9, 18, 27, 36, 45, 54};

    Inventory inventory;
    HashMap<Integer, Consumer<InventoryClickEvent>> itemConsumers = new HashMap<>();

    public AbstractMenuInventory(Inventory inventory, JavaPlugin plugin) {
        this.inventory = inventory;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public AbstractMenuInventory(int size, String title, JavaPlugin plugin) {
        this(Bukkit.createInventory(null, findNearestInventorySize(size), title), plugin);
    }

    public AbstractMenuInventory unregister() {
        HandlerList.unregisterAll(this);
        return this;
    }

    public abstract void update();

    public AbstractMenuInventory setItem(int slot, ItemStack itemStack) {
        return this.setItem(slot, itemStack, null);
    }

    public AbstractMenuInventory setItem(int slot, ItemStack itemStack, Consumer<InventoryClickEvent> consumer) {
        this.inventory.setItem(slot, itemStack);
        this.itemConsumers.put(slot, consumer);
        return this;
    }

    public IMenuInventory open(IBedWarsPlayer bedWarsPlayer) {
        if (bedWarsPlayer.isOnline()) {
            bedWarsPlayer.getPlayer().openInventory(this.inventory);
        }
        return this;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getClickedInventory().equals(this.inventory)) {
            event.setCancelled(true);

            Consumer<InventoryClickEvent> consumer = this.itemConsumers.get(event.getRawSlot());
            if (consumer != null) {
                consumer.accept(event);
            }
        }
    }

    public static int findNearestInventorySize(int size) {
        for (int s : SIZES) {
            if (s >= size) {
                return s;
            }
        }
        return 54;
    }

}
