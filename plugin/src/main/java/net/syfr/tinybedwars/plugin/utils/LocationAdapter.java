package net.syfr.tinybedwars.plugin.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

@UtilityClass
public class LocationAdapter {

    public Location fromString(String locationString) {
        if (locationString == null) {
            return null;
        }

        String[] values = locationString.split(";");

        if (values.length != 4 && values.length != 6) {
            return null;
        }

        World world = Bukkit.getWorld(values[0]);

        double x = Double.parseDouble(values[1]);
        double y = Double.parseDouble(values[2]);
        double z = Double.parseDouble(values[3]);

        float yaw = 0.0F;
        float pitch = 0.0F;

        if (values.length == 6) {
            yaw = Float.parseFloat(values[4]);
            pitch = Float.parseFloat(values[5]);
        }

        return new Location(world, x, y, z, yaw, pitch);
    }

    public String fromLocation(Location location) {
        if (location == null) {
            return null;
        }

        return location.getWorld().getName() + ";" +
                location.getX() + ";" +
                location.getY() + ";" +
                location.getZ() + ";" +
                location.getYaw() + ";" +
                location.getPitch();
    }

}
