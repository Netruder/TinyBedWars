package net.syfr.tinybedwars.plugin.player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.syfr.tinybedwars.api.player.IBedWarsStats;
import net.syfr.tinybedwars.plugin.database.SimpleBedWarsDatabase;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@Getter
@ToString
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsStats implements IBedWarsStats {

    SimpleBedWarsPlayer player;

    @NonFinal AtomicBoolean loaded = new AtomicBoolean(false);

    @NonFinal AtomicInteger games = new AtomicInteger();
    @NonFinal AtomicInteger wins = new AtomicInteger();
    @NonFinal AtomicInteger kills = new AtomicInteger();
    @NonFinal AtomicInteger brokenBeds = new AtomicInteger();

    public SimpleBedWarsStats load() {
        if (this.loaded.get()) {
            return this;
        }

        SimpleBedWarsDatabase.getInstance().loadStats(this.player.getUuid(), stats -> {
            if (stats == null) {
                SimpleBedWarsDatabase.getInstance().insertStats(this);
                this.loaded.set(true);
                return;
            }

            this.games.set(stats.get("games"));
            this.wins.set(stats.get("wins"));
            this.kills.set(stats.get("kills"));
            this.brokenBeds.set(stats.get("broken_beds"));

            this.loaded.set(true);
        });

        return this;
    }

    public SimpleBedWarsStats addGame() {
        this.games.incrementAndGet();
        return this;
    }

    public SimpleBedWarsStats addWin() {
        this.wins.incrementAndGet();
        return this;
    }

    public SimpleBedWarsStats addKill() {
        this.kills.incrementAndGet();
        return this;
    }

    public SimpleBedWarsStats addBrokenBed() {
        this.brokenBeds.incrementAndGet();
        return this;
    }

    public SimpleBedWarsStats save() {
        if (!this.loaded.get()) {
            return this;
        }

        SimpleBedWarsDatabase.getInstance().updateStats(this);

        return this;
    }

}
