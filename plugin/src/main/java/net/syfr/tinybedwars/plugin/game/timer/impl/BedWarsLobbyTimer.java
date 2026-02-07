package net.syfr.tinybedwars.plugin.game.timer.impl;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.game.state.GameState;
import net.syfr.tinybedwars.plugin.game.timer.AbstractBedWarsTimer;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

@Getter
@ToString
@EqualsAndHashCode(callSuper = false)
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class BedWarsLobbyTimer extends AbstractBedWarsTimer {

    private final static long INITIAL_START_TIME = 60;
    private final static long SHORTENED_START_TIME = 10;

    SimpleBedWarsGame game;

    int minimalNeededPlayers;
    int maximalPlayers;

    @NonFinal long secondsLeft = 60;

    public BedWarsLobbyTimer(JavaPlugin plugin, @NotNull SimpleBedWarsGame game) {
        super(plugin, 0, 20);
        this.game = game;

        this.minimalNeededPlayers = this.game.getPlayersHandler().getMinimalPlayers();
        this.maximalPlayers = this.game.getPlayersHandler().getMaximalPlayers();
    }

    public void update() {
        if (this.game.getState().getEnumState() != GameState.LOBBY) {
            this.stop();
        }

        int players = this.game.getPlayersHandler().getAllPlayers().size();

        if (this.isRunning()) {
            if (players < this.minimalNeededPlayers) {
                this.secondsLeft = INITIAL_START_TIME;
                this.stop();
            } else if (players >= maximalPlayers && this.secondsLeft > SHORTENED_START_TIME) {
                this.secondsLeft = SHORTENED_START_TIME;
            }
        } else {
            if (players >= this.minimalNeededPlayers) {
                this.secondsLeft = INITIAL_START_TIME;
                this.start();
            }
        }
    }

    @Override
    public void run() {
        this.update();

        if (this.secondsLeft == 0) {
            this.game.start();
            return;
        }

        if (this.secondsLeft % 10 == 0 || this.secondsLeft <= 10) {
            String message = LanguageProvider.getInstance().getMessage("game.timer.start", this.secondsLeft);
            this.game.getPlayersHandler().broadcastMessage(message);
        }

        this.secondsLeft--;
    }

}
