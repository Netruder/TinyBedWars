package net.syfr.tinybedwars.api.game.timer;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public interface IBedWarsTimer {

    IBedWarsTimer start();

    IBedWarsTimer stop();

    JavaPlugin getPlugin();

    int getDelay();

    int getPeriod();

    BukkitTask getTask();

    void run();

    default boolean isRunning() {
        return this.getTask() != null;
    }

}
