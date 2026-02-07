package net.syfr.tinybedwars.plugin.game.timer;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.syfr.tinybedwars.api.game.timer.IBedWarsTimer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

@Getter
@ToString
@EqualsAndHashCode
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public abstract class AbstractBedWarsTimer implements IBedWarsTimer, Runnable {

    JavaPlugin plugin;
    int delay;
    int period;

    @EqualsAndHashCode.Exclude @NonFinal BukkitTask task;

    public AbstractBedWarsTimer start() {
        this.stop();
        this.task = Bukkit.getScheduler().runTaskTimer(this.plugin, this, this.delay, this.period);
        return this;
    }

    public AbstractBedWarsTimer stop() {
        if (this.task != null) {
            this.task.cancel();
            this.task = null;
        }
        return this;
    }

    public boolean isRunning() {
        return this.task != null;
    }

}
