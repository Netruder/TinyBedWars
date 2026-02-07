package net.syfr.tinybedwars.plugin.game.timer.impl;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.game.timer.AbstractBedWarsTimer;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.TimeUnit;

@Getter
@ToString
@EqualsAndHashCode(callSuper = false)
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class BedWarsGameTimer extends AbstractBedWarsTimer {

    private final static long GAME_DURATION = TimeUnit.HOURS.toSeconds(1);

    SimpleBedWarsGame game;

    @EqualsAndHashCode.Exclude @NonFinal long ticks = 0;

    public BedWarsGameTimer(JavaPlugin plugin, SimpleBedWarsGame game) {
        super(plugin, 2, 2);
        this.game = game;
    }

    @Override
    public void run() {
        this.ticks += 2;

        long seconds = this.ticks / 20;
        long difference = GAME_DURATION - seconds;

        if (difference <= 0) {
            this.game.finish(null);
            return;
        }

        this.game.getLootLocations().forEach(location -> location.tick(2).spawnIfNeeded());
        this.game.getPlayersHandler().getAllPlayers().stream()
                .filter(player -> player.getLocation() != null &&
                        player.getLocation().getY() <= this.game.getMap().getDeathHeight())
                .forEach(player -> this.game.getPlayersHandler().onPlayerDeath(player));

        if (this.ticks % 20 != 0) {
            return;
        }

        if (difference <= 10) {
            String message = LanguageProvider.getInstance().getMessage("game.timer.game_seconds", difference);
            this.game.getPlayersHandler().broadcastMessage(message);
        } else if (this.ticks % 1200 == 0) {
            long minutes = difference / 60;
            if (minutes % 10 == 0 && minutes > 0) {
                String message = LanguageProvider.getInstance().getMessage("game.timer.game_minutes", minutes);
                this.game.getPlayersHandler().broadcastMessage(message);
            }
        }
    }

}
