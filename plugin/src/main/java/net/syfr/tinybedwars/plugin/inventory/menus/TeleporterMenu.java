package net.syfr.tinybedwars.plugin.inventory.menus;

import lombok.AccessLevel;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.inventory.AbstractMenuInventory;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicInteger;

@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class TeleporterMenu extends AbstractMenuInventory {

    SimpleBedWarsGame game;

    public TeleporterMenu(JavaPlugin plugin, @NotNull SimpleBedWarsGame game) {
        super(game.getPlayersHandler().getMaximalPlayers(),
                LanguageProvider.getInstance().getMessage("menus.teleporter.title"),
                plugin);
        this.game = game;

        this.update();
    }

    @Override
    public void update() {
        this.getInventory().clear();
        this.getItemConsumers().clear();

        AtomicInteger slot = new AtomicInteger(0);

        this.game.getPlayersHandler().getTeams().forEach(team -> team.getActiveMembers().forEach(player -> {
            ItemStack skull = player.getSkull();
            ItemMeta meta = skull.getItemMeta();
            meta.setDisplayName(team.getChatColor() + player.getUsername());
            skull.setItemMeta(meta);

            this.setItem(slot.getAndIncrement(), skull, event -> this.onHeadClick((Player) event.getWhoClicked(), player));
        }));
    }

    private void onHeadClick(@NotNull Player player, @NotNull IBedWarsPlayer target) {
        player.closeInventory();

        Location location = target.getLocation();
        if (location != null) {
            player.teleport(location);
        }
    }

}
