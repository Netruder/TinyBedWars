package net.syfr.tinybedwars.plugin.game.state.impl;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.plugin.TinyBedWars;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.game.state.AbstractGameState;
import net.syfr.tinybedwars.plugin.game.state.GameState;
import net.syfr.tinybedwars.plugin.game.timer.impl.BedWarsGameTimer;
import net.syfr.tinybedwars.plugin.player.state.impl.IngamePlayerState;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import net.syfr.tinybedwars.plugin.utils.LivingEntityHelper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class IngameGameState extends AbstractGameState {

    public IngameGameState(SimpleBedWarsGame game) {
        super(GameState.INGAME, game);
    }

    @Override
    public void start() {
        this.getGame().startTimer(new BedWarsGameTimer(TinyBedWars.getInstance(), this.getGame()));
        this.getGame().getPlayersHandler().broadcastMessage(LanguageProvider.getInstance().getMessage("game.state.start"));

        this.getGame().getPlayersHandler().getTeams().forEach(team -> team.getActiveMembers().forEach(player -> {
            player.resetPlayer();
            player.teleport(team.getSpawnLocation());
            player.setStateAndPrepare(new IngamePlayerState(player));
        }));

        this.getGame().getMap().getShops().forEach(shop -> {
            shop.getChunk().load();

            LivingEntity entity = (LivingEntity) shop.getWorld().spawnEntity(shop, EntityType.VILLAGER);
            LivingEntityHelper.removePathfinder(entity);
            entity.setRemoveWhenFarAway(false);

            this.getGame().getShopEntities().add(entity);
        });

        this.getGame().getMap().getWorld().getEntities().stream()
                .filter(k -> k.getType() != EntityType.PLAYER && k.getType() != EntityType.VILLAGER)
                .forEach(Entity::remove);

        this.getGame().getMenusHandler().getTeleporterMenu().update();
    }

}
