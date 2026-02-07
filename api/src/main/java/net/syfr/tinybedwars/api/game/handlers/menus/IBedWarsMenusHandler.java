package net.syfr.tinybedwars.api.game.handlers.menus;

import net.syfr.tinybedwars.api.game.IBedWarsGame;
import net.syfr.tinybedwars.api.inventory.IMenuInventory;

public interface IBedWarsMenusHandler {

    IBedWarsGame getGame();

    IMenuInventory getTeamSelectionMenu();

    IMenuInventory getTeleporterMenu();

}
