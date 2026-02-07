package net.syfr.tinybedwars.plugin.team;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.api.team.IBedWarsTeam;
import net.syfr.tinybedwars.plugin.TinyBedWars;
import net.syfr.tinybedwars.plugin.inventory.menus.ShopMenu;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.team.template.BedWarsTemplateTeam;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@ToString
@EqualsAndHashCode(callSuper = false)
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsTeam extends BedWarsTemplateTeam implements IBedWarsTeam {

    String coloredName;
    ShopMenu shopMenu = new ShopMenu(TinyBedWars.getInstance(), this);
    @EqualsAndHashCode.Exclude Set<SimpleBedWarsPlayer> members = new LinkedHashSet<>();

    @NonFinal ItemStack icon;
    @NonFinal State state = State.ALIVE;
    @NonFinal Team nameTagTeam;

    @NonFinal @Setter Objective scoreboardObjective;
    @NonFinal @Setter Team scoreboardTeam;

    public SimpleBedWarsTeam(String name, ChatColor chatColor, DyeColor dyeColor, int maxMembers, Location spawnLocation, Set<Block> bedLocations) {
        super(name, chatColor, dyeColor, maxMembers, spawnLocation, bedLocations);
        this.coloredName = this.getChatColor() + this.getName();
    }

    public boolean addMember(IBedWarsPlayer bedWarsPlayer) {
        if (!this.isFull() && !this.hasMember(bedWarsPlayer)) {
            this.members.add((SimpleBedWarsPlayer) bedWarsPlayer);

            bedWarsPlayer.setPlayerListName(this.getChatColor() + bedWarsPlayer.getUsername());
            this.nameTagTeam.addEntry(bedWarsPlayer.getUsername());
            this.updateScoreboard();
            return true;
        } else {
            return false;
        }
    }

    public SimpleBedWarsTeam removeMember(IBedWarsPlayer bedWarsPlayer, boolean checkElimination) {
        this.members.remove(bedWarsPlayer);
        this.updateScoreboard();

        bedWarsPlayer.setPlayerListName(bedWarsPlayer.getUsername());
        this.nameTagTeam.removeEntry(bedWarsPlayer.getUsername());

        if (checkElimination && this.getActiveMembers().isEmpty()) {
            this.eliminate();
        }
        return this;
    }

    public SimpleBedWarsTeam breakBed() {
        this.getBedBlocks().forEach(block -> block.setType(Material.AIR));
        this.members.removeIf(k -> !k.isOnline());

        if (this.state == State.ALIVE) {
            this.state = State.BROKEN;
            this.updateScoreboard();
        }

        return this;
    }

    public SimpleBedWarsTeam eliminate() {
        this.state = State.ELIMINATED;
        this.members.clear();
        this.updateScoreboard();
        return this;
    }

    public boolean canRespawn() {
        return this.state == State.ALIVE;
    }

    public Set<SimpleBedWarsPlayer> getActiveMembers() {
        return this.members.stream()
                .filter(IBedWarsPlayer::isOnline)
                .collect(Collectors.toSet());
    }

    public ItemStack getIcon() {
        ItemMeta meta;

        if (this.icon == null) {
            this.icon = new ItemStack(Material.WOOL, 1, this.getDyeColor().getWoolData());
            meta = this.icon.getItemMeta();
            meta.setDisplayName(this.coloredName);
        } else {
            meta = this.icon.getItemMeta();
        }

        List<String> lore = new LinkedList<>();
        lore.add(LanguageProvider.getInstance().getMessage("menus.team_selection.members",
                this.members.size(),
                this.getMaxMembers()));

        this.members.forEach(player -> lore.add(LanguageProvider.getInstance().getMessage(
                "menus.team_selection.member_string",
                player.getUsername())
        ));

        if (!this.isFull()) {
            lore.add(" ");
            lore.add(LanguageProvider.getInstance().getMessage("menus.team_selection.click_to_join"));
        }

        meta.setLore(lore);
        this.icon.setItemMeta(meta);
        return this.icon.clone();
    }

    public Team getNameTagTeam() {
        if (this.nameTagTeam == null) {
            Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
            String teamName = this.getColoredName() + "_";

            this.nameTagTeam = scoreboard.getTeam(teamName);

            if (this.nameTagTeam == null) {
                this.nameTagTeam = scoreboard.registerNewTeam(teamName);
            }

            this.nameTagTeam.setPrefix("§" + this.getChatColor().getChar());
        }

        return this.nameTagTeam;
    }

    public void updateScoreboard() {
        this.scoreboardObjective.getScore(ChatColor.COLOR_CHAR + String.valueOf(this.getChatColor().getChar())).setScore(this.getActiveMembers().size());
        this.scoreboardTeam.setPrefix(this.state.getScoreboardPrefix() + " " + this.getColoredName());
    }

    @Getter
    @AllArgsConstructor
    @FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
    public enum State {
        ALIVE(ChatColor.GREEN + "❤"),
        BROKEN(ChatColor.GRAY + "❤"),
        ELIMINATED(ChatColor.DARK_GRAY + "✘");

        String scoreboardPrefix;
    }

}
