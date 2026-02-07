package net.syfr.tinybedwars.plugin.shop.item;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.api.shop.item.IBedWarsShopItem;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.loot.LootType;
import net.syfr.tinybedwars.plugin.loot.SimpleBedWarsLootManager;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Builder
@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsShopItem implements IBedWarsShopItem {

    ItemStack iconItemStack;
    ItemStack realItemStack;
    Map<LootType, Integer> price;

    public void buy(@NotNull IBedWarsPlayer bedWarsPlayer, boolean shift) {
        Inventory inventory = bedWarsPlayer.getInventory();
        if (inventory == null || !this.hasEmptySlot(inventory)) {
            return;
        }

        List<Integer> available = new LinkedList<>();
        this.price.forEach((type, price) -> {
            available.add(this.getAvailableItems(
                    SimpleBedWarsLootManager.getInstance().getLootSettings(type).getItem(), inventory) / price);
        });
        available.sort(Comparator.naturalOrder());

        int availablePurchases = available.get(0);
        if (availablePurchases == 0) {
            return;
        }

        if (realItemStack.getType().isBlock() && shift) {
            int withShift = 64 / realItemStack.getAmount();
            availablePurchases = Math.min(availablePurchases, withShift);
        } else {
            availablePurchases = 1;
        }

        int purchases = availablePurchases;

        this.price.forEach((type, price) -> {
            this.removeItems(SimpleBedWarsLootManager.getInstance().getLootSettings(type).getItem(),
                    price * purchases,
                    inventory);
        });

        ItemStack finalItem = realItemStack.clone();
        if (finalItem.getType() == Material.WOOL) {
            ItemStack colored = new ItemStack(Material.WOOL,
                    finalItem.getAmount(),
                    SimpleBedWarsGame.getInstance().getPlayersHandler().getTeamByMember(bedWarsPlayer).getDyeColor().getWoolData());
            colored.setItemMeta(finalItem.getItemMeta());

            finalItem = colored;
        }

        for (int i = 0; i < purchases; i++) {
            inventory.addItem(finalItem);
        }
    }

    private boolean hasEmptySlot(Inventory inventory) {
        for (ItemStack item : inventory.getContents()) {
            if (item == null) {
                return true;
            }
        }
        return false;
    }

    private int getAvailableItems(ItemStack loot, Inventory inventory) {
        int result = 0;

        for (ItemStack item : inventory.getContents()) {
            if (item == null) {
                continue;
            }

            if (item.isSimilar(loot)) {
                result += item.getAmount();
            }
        }

        return result;
    }

    private void removeItems(ItemStack loot, int amount, @NotNull Inventory inventory) {
        for (int slot = 0; slot < 36; slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item == null) {
                continue;
            }

            if (item.isSimilar(loot)) {
                int itemAmount = item.getAmount();

                if (amount < itemAmount) {
                    item.setAmount(itemAmount - amount);
                } else {
                    inventory.setItem(slot, null);

                    if (itemAmount < amount) {
                        amount -= item.getAmount();
                        this.removeItems(loot, amount, inventory);
                        return;
                    }

                }
                return;
            }

            if (amount == 0) {
                return;
            }
        }
    }

    public ItemStack getRealItemStack() {
        return this.realItemStack.clone();
    }

    public ItemStack getIconItemStack() {
        return this.iconItemStack.clone();
    }

}
