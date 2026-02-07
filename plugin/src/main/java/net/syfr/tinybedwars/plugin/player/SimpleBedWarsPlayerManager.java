package net.syfr.tinybedwars.plugin.player;

import lombok.AccessLevel;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsPlayerManager {

    private static SimpleBedWarsPlayerManager instance;

    Map<UUID, SimpleBedWarsPlayer> bedWarsPlayers = new HashMap<>();

    public SimpleBedWarsPlayer createAndSavePlayer(Player player) {
        SimpleBedWarsPlayer bedWarsPlayer = SimpleBedWarsPlayerFactory.createBedWarsPlayer(player);
        this.bedWarsPlayers.put(bedWarsPlayer.getUuid(), bedWarsPlayer);
        return bedWarsPlayer;
    }

    public SimpleBedWarsPlayer getPlayer(Player player) {
        return this.bedWarsPlayers.computeIfAbsent(player.getUniqueId(), k -> this.createAndSavePlayer(player));
    }

    public SimpleBedWarsPlayer getPlayer(UUID uuid) {
        return this.bedWarsPlayers.computeIfAbsent(uuid, k -> {
            Player player = Bukkit.getPlayer(k);

            if (player == null) {
                return null;
            }

            return this.createAndSavePlayer(player);
        });
    }

    public static SimpleBedWarsPlayerManager getInstance() {
        if (instance == null) {
            instance = new SimpleBedWarsPlayerManager();
        }
        return instance;
    }

}
