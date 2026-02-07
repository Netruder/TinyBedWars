package net.syfr.tinybedwars.plugin.inventory.menus;

import lombok.AccessLevel;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.plugin.inventory.AbstractMenuInventory;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import net.syfr.tinybedwars.plugin.player.state.PlayerState;
import net.syfr.tinybedwars.plugin.shop.BedWarsShopManager;
import net.syfr.tinybedwars.plugin.team.SimpleBedWarsTeam;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.atomic.AtomicInteger;

@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ShopMenu extends AbstractMenuInventory {

    SimpleBedWarsTeam team;

    public ShopMenu(JavaPlugin plugin, SimpleBedWarsTeam team) {
        super(BedWarsShopManager.getInstance().getShopItems().size(),
                LanguageProvider.getInstance().getMessage("menus.shop.title"),
                plugin);
        this.team = team;

        this.update();
    }

    @Override
    public void update() {
        this.getInventory().clear();
        this.getItemConsumers().clear();

        AtomicInteger slot = new AtomicInteger(0);
        BedWarsShopManager.getInstance().getShopItems().forEach(item -> {
            ItemStack itemStack = item.getIconItemStack();

            if (itemStack.getType() == Material.WOOL) {
                ItemStack colored = new ItemStack(Material.WOOL, itemStack.getAmount(), this.team.getDyeColor().getWoolData());
                colored.setItemMeta(itemStack.getItemMeta());

                itemStack = colored;
            }

            this.setItem(slot.getAndIncrement(), itemStack, event -> {
                SimpleBedWarsPlayer player = SimpleBedWarsPlayerManager.getInstance().getPlayer((Player) event.getWhoClicked());
                if (player.isOnline() && player.getState().getEnumState() == PlayerState.INGAME) {
                    item.buy(player, event.isShiftClick());
                }
            });
        });
    }

}
