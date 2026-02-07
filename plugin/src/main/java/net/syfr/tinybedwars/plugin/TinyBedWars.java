package net.syfr.tinybedwars.plugin;

import lombok.Getter;
import net.syfr.tinybedwars.plugin.commands.StartCommand;
import net.syfr.tinybedwars.plugin.commands.StatsCommand;
import net.syfr.tinybedwars.plugin.database.SimpleBedWarsDatabase;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.game.state.impl.LobbyGameState;
import net.syfr.tinybedwars.plugin.listeners.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class TinyBedWars extends JavaPlugin {

    @Getter
    private static TinyBedWars instance;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        PluginManager manager = Bukkit.getPluginManager();
        manager.registerEvents(new AsyncPlayerChatListener(), this);
        manager.registerEvents(new BlockBreakListener(), this);
        manager.registerEvents(new BlockPlaceListener(), this);
        manager.registerEvents(new CraftItemListener(), this);
        manager.registerEvents(new EntityDamageByEntityListener(), this);
        manager.registerEvents(new EntityDamageListener(), this);
        manager.registerEvents(new EntitySpawnListener(), this);
        manager.registerEvents(new FoodLevelChangeListener(), this);
        manager.registerEvents(new InventoryClickListener(), this);
        manager.registerEvents(new PlayerDropItemListener(), this);
        manager.registerEvents(new PlayerInteractEntityListener(), this);
        manager.registerEvents(new PlayerInteractListener(), this);
        manager.registerEvents(new PlayerJoinListener(), this);
        manager.registerEvents(new PlayerPickupItemListener(), this);
        manager.registerEvents(new PlayerQuitListener(), this);
        manager.registerEvents(new PlayerSpawnLocationListener(), this);
        manager.registerEvents(new WeatherChangeListener(), this);

        getCommand("start").setExecutor(new StartCommand());
        getCommand("stats").setExecutor(new StatsCommand());

        SimpleBedWarsDatabase.getInstance().initializeTables();

        try {
            SimpleBedWarsGame.getInstance().setStateAndStart(new LobbyGameState(SimpleBedWarsGame.getInstance()));
        } catch (Exception e) {
            this.getLogger().warning(ChatColor.RED + "Произошла ошибка при старте игры:");
            e.printStackTrace();

            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        this.getLogger().info(ChatColor.GREEN + "Плагин включен.");
    }

    @Override
    public void onDisable() {
        SimpleBedWarsDatabase.getInstance().getDataSource().close();
        this.getLogger().info(ChatColor.GREEN + "Плагин выключен.");
    }

    public File getConfigurationFile(String name) {
        File file = new File(this.getDataFolder(), name);

        if (!file.exists()) {
            this.saveResource(name, false);
        }

        return file;
    }

    public void runAsync(Runnable runnable) {
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            synchronized (this) {
                runnable.run();
            }
        });
    }

}
