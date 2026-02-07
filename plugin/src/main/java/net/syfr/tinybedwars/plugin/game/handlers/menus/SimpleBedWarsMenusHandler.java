package net.syfr.tinybedwars.plugin.game.handlers.menus;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.game.handlers.menus.IBedWarsMenusHandler;
import net.syfr.tinybedwars.plugin.TinyBedWars;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.inventory.menus.TeamSelectionMenu;
import net.syfr.tinybedwars.plugin.inventory.menus.TeleporterMenu;

@Getter
@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsMenusHandler implements IBedWarsMenusHandler {

    SimpleBedWarsGame game;

    TeamSelectionMenu teamSelectionMenu;
    TeleporterMenu teleporterMenu;

    public SimpleBedWarsMenusHandler(SimpleBedWarsGame game) {
        this.game = game;

        this.teamSelectionMenu = new TeamSelectionMenu(TinyBedWars.getInstance(), game);
        this.teleporterMenu = new TeleporterMenu(TinyBedWars.getInstance(), game);
    }

}
