package net.syfr.tinybedwars.plugin.player;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.api.player.state.IPlayerState;
import net.syfr.tinybedwars.plugin.player.state.AbstractPlayerState;
import net.syfr.tinybedwars.plugin.player.state.impl.LobbyPlayerState;
import net.syfr.tinybedwars.plugin.utils.Pair;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.util.BlockVector;

import java.util.UUID;

@Getter
@Setter
@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SimpleBedWarsPlayer implements IBedWarsPlayer {

    @EqualsAndHashCode.Include UUID uuid;

    SimpleBedWarsStats stats = new SimpleBedWarsStats(this);
    Pair<SimpleBedWarsPlayer, Long> lastDamager = new Pair<>();

    @NonFinal String username;
    @NonFinal Player player;
    @NonFinal AbstractPlayerState state = new LobbyPlayerState(this);
    @NonFinal ItemStack skull;

    public SimpleBedWarsPlayer(UUID uuid, String username) {
        this.uuid = uuid;
        this.username = username;
        this.stats.load();
    }

    public SimpleBedWarsPlayer setPlayer(Player player) {
        this.player = player;

        if (this.player != null) {
            this.username = player.getName();
            this.skull = null;
        }
        return this;
    }

    public SimpleBedWarsPlayer setStateAndPrepare(IPlayerState state) {
        this.state = (AbstractPlayerState) state;
        this.state.prepare();
        return this;
    }

    public Location getLocation() {
        if (!this.isOnline()) {
            return null;
        }

        return this.player.getLocation();
    }

    public SimpleBedWarsPlayer sendMessage(String message) {
        if (this.isOnline()) {
            this.player.sendMessage(message);
        }
        return this;
    }

    public SimpleBedWarsPlayer teleport(Location location) {
        if (this.isOnline()) {
            this.player.setFallDistance(0.0F);
            this.player.teleport(location);
        }
        return this;
    }

    public SimpleBedWarsPlayer kick(String reason) {
        if (this.isOnline()) {
            this.player.kickPlayer(reason);
        }
        return this;
    }

    public SimpleBedWarsPlayer setItem(int slot, ItemStack itemStack) {
        if (this.isOnline()) {
            this.player.getInventory().setItem(slot, itemStack);
        }
        return this;
    }

    public SimpleBedWarsPlayer addItem(ItemStack itemStack) {
        if (this.isOnline()) {
            this.player.getInventory().addItem(itemStack);
        }
        return this;
    }

    public SimpleBedWarsPlayer showPlayer(IBedWarsPlayer otherPlayer) {
        if (this.isOnline() && otherPlayer.isOnline()) {
            this.player.showPlayer(otherPlayer.getPlayer());
        }
        return this;
    }

    public SimpleBedWarsPlayer hidePlayer(IBedWarsPlayer otherPlayer) {
        if (this.isOnline() && otherPlayer.isOnline()) {
            this.player.hidePlayer(otherPlayer.getPlayer());
        }
        return this;
    }

    public SimpleBedWarsPlayer setFly(boolean fly) {
        if (this.isOnline()) {
            this.player.setAllowFlight(fly);
            this.player.setFlying(fly);
        }
        return this;
    }

    public SimpleBedWarsPlayer setPlayerListName(String name) {
        if (this.isOnline()) {
            this.player.setPlayerListName(name);
        }
        return this;
    }

    public SimpleBedWarsPlayer setCollideWithEntities(boolean collide) {
        if (this.isOnline()) {
            this.player.spigot().setCollidesWithEntities(collide);
        }
        return this;
    }

    public SimpleBedWarsPlayer setScoreboard(Scoreboard scoreboard) {
        if (this.isOnline()) {
            this.player.setScoreboard(scoreboard);
        }
        return this;
    }

    public ItemStack getSkull() {
        if (this.skull == null) {
            this.skull = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
            SkullMeta meta = (SkullMeta) this.skull.getItemMeta();
            meta.setOwner(this.username);
            this.skull.setItemMeta(meta);
        }

        return this.skull.clone();
    }

    public double getHealth() {
        if (this.isOnline()) {
            return this.player.getHealth();
        }
        return 0.0D;
    }

    public Inventory getInventory() {
        if (this.isOnline()) {
            return this.player.getInventory();
        }
        return null;
    }

    public boolean isOnline() {
        return this.player != null;
    }

    public SimpleBedWarsPlayer resetPlayer() {
        if (this.isOnline()) {
            this.player.getInventory().clear();
            this.player.getInventory().setHelmet(null);
            this.player.getInventory().setChestplate(null);
            this.player.getInventory().setLeggings(null);
            this.player.getInventory().setBoots(null);
            this.player.getActivePotionEffects().forEach(effect -> this.player.removePotionEffect(effect.getType()));
            this.player.setFireTicks(0);
            this.player.setFallDistance(0);
            this.player.setHealth(this.player.getMaxHealth());
            this.player.setFoodLevel(20);
            this.player.setSaturation(5);
            this.player.closeInventory();
            this.player.setItemOnCursor(null);
            this.player.setNoDamageTicks(10);
            this.player.setTotalExperience(0);
            this.player.setGameMode(GameMode.SURVIVAL);
            this.player.setVelocity(new BlockVector(0, 0, 0));
            this.setFly(false);
            this.setCollideWithEntities(true);
        }
        return this;
    }

}
