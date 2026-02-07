package net.syfr.tinybedwars.plugin.utils;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;

import java.util.HashMap;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class NMSHelper {

    String version;
    HashMap<String, Class<?>> classes;

    public NMSHelper() {
        this.version = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
        this.classes = new HashMap<>();
    }

    public Class<?> getClass(String path) {
        return this.classes.computeIfAbsent(path, k -> {
            String classPath = k.replace("%version%", this.version);
            try {
                return Class.forName(classPath);
            } catch (ClassNotFoundException ignored) {
                return null;
            }
        });
    }

}
