package net.syfr.tinybedwars.plugin.utils;

import lombok.Getter;
import net.syfr.tinybedwars.plugin.TinyBedWars;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigurationProvider {

    private static ConfigurationProvider instance;

    @Getter
    FileConfiguration configuration;
    Map<String, ItemStackBuilder> cachedItemBuilders = new HashMap<>();

    private ConfigurationProvider(File configurationFile) {
        this.configuration = YamlConfiguration.loadConfiguration(configurationFile);
    }

    public ItemStackBuilder createItemStackBuilder(String path) {
        return this.cachedItemBuilders.computeIfAbsent(path, k -> {
            ConfigurationSection section = this.getConfiguration().getConfigurationSection(path);

            Material material = Material.valueOf(section.getString("material").toUpperCase());
            ItemStackBuilder builder = new ItemStackBuilder(material);

            int data = section.getInt("data");
            if (data > 0) {
                builder.data((byte) data);
            }

            int amount = section.getInt("amount");
            if (amount > 0) {
                builder.amount(amount);
            }

            String name = section.getString("name");
            if (name != null) {
                builder.name(name);
            }

            List<String> lore = section.getStringList("lore");
            if (!lore.isEmpty()) {
                builder.lore(lore);
            }

            List<String> enchantments = section.getStringList("enchantments");
            if (!enchantments.isEmpty()) {
                enchantments.forEach(builder::addEnchantment);
            }

            return builder;
        }).clone();
    }

    public static synchronized ConfigurationProvider getInstance() {
        if (instance == null) {
            instance = new ConfigurationProvider(TinyBedWars.getInstance().getConfigurationFile("config.yml"));
        }
        return instance;
    }

}
