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
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@ToString
@EqualsAndHashCode(callSuper = false)
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class BedWarsEndTimer extends AbstractBedWarsTimer {

    private final static long END_DELAY = 15;

    SimpleBedWarsGame game;
    boolean shutdown;

    @NonFinal long secondsLeft = END_DELAY;

    public BedWarsEndTimer(JavaPlugin plugin, SimpleBedWarsGame game, boolean shutdown) {
        super(plugin, 20, 20);
        this.game = game;
        this.shutdown = shutdown;
    }

    @Override
    public void run() {
        if (this.secondsLeft == 0) {
            this.game.getMap().getWorld().getEntities().forEach(Entity::remove);

            String message = LanguageProvider.getInstance().getMessage("game.players.server_shutdown");
            this.game.getPlayersHandler().getAllPlayers().forEach(player -> {
                player.kick(message);
            });

            Bukkit.getScheduler().runTaskLater(this.getPlugin(), () -> {
                Bukkit.unloadWorld(this.game.getMap().getWorld(), false);

                if (this.shutdown) {
                    Bukkit.getServer().shutdown();
                }
            }, 15L);
            return;
        }

        if (this.secondsLeft <= 10) {
            String message = LanguageProvider.getInstance().getMessage("game.timer.end", this.secondsLeft);
            this.game.getPlayersHandler().broadcastMessage(message);
        }

        this.secondsLeft--;
    }

}
