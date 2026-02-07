package net.syfr.tinybedwars.plugin.inventory.menus;

import lombok.AccessLevel;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.game.state.GameState;
import net.syfr.tinybedwars.plugin.inventory.AbstractMenuInventory;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayerManager;
import net.syfr.tinybedwars.plugin.team.SimpleBedWarsTeam;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicInteger;

@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class TeamSelectionMenu extends AbstractMenuInventory {

    SimpleBedWarsGame game;

    public TeamSelectionMenu(JavaPlugin plugin, @NotNull SimpleBedWarsGame game) {
        super(game.getPlayersHandler().getTeams().size(),
                LanguageProvider.getInstance().getMessage("menus.team_selection.title"),
                plugin);
        this.game = game;

        this.update();
    }

    @Override
    public void update() {
        AtomicInteger slot = new AtomicInteger(0);
        this.game.getPlayersHandler().getTeams().forEach(team -> this.setItem(slot.getAndIncrement(), team.getIcon(),
                event -> this.onWoolClick((Player) event.getWhoClicked(), team)));
    }

    private void onWoolClick(Player player, SimpleBedWarsTeam team) {
        if (this.game.getState().getEnumState() != GameState.LOBBY) {
            player.closeInventory();
            return;
        }

        if (team.isFull()) {
            return;
        }

        SimpleBedWarsPlayer bedWarsPlayer = SimpleBedWarsPlayerManager.getInstance().getPlayer(player);
        SimpleBedWarsTeam oldTeam = (SimpleBedWarsTeam) this.game.getPlayersHandler().getTeamByMember(bedWarsPlayer);

        if (oldTeam == team) {
            return;
        }

        player.closeInventory();

        this.game.getPlayersHandler().getNoTeamPlayers().remove(bedWarsPlayer);
        if (oldTeam != null) {
            oldTeam.removeMember(bedWarsPlayer, false);
        }
        team.addMember(bedWarsPlayer);

        this.update();

        bedWarsPlayer.sendMessage(LanguageProvider.getInstance().getMessage(
                "game.team.joined",
                team.getColoredName()
        ));
    }

}
