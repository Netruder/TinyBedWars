package net.syfr.tinybedwars.plugin.utils;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.plugin.TinyBedWars;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;

@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class LanguageProvider {

    private static LanguageProvider instance;

    FileConfiguration configuration;
    Map<String, String> cachedFormattedMessages = new HashMap<>();

    private LanguageProvider(File languageFile) {
        this.configuration = YamlConfiguration.loadConfiguration(languageFile);
    }

    public String getMessage(String key) {
        return cachedFormattedMessages.computeIfAbsent(key, k -> {
            String message = this.configuration.getString(key);
            if (message == null) {
                return "not_found_" + key;
            }

            return ChatColor.translateAlternateColorCodes('&', message);
        });
    }

    public String getMessage(String key, Object... values) {
        String message = this.getMessage(key);

        if (values == null || values.length == 0) {
            return message;
        }

        return MessageFormat.format(message, values);
    }

    public static synchronized LanguageProvider getInstance() {
        if (instance == null) {
            instance = new LanguageProvider(TinyBedWars.getInstance().getConfigurationFile("lang.yml"));
        }
        return instance;
    }

}
