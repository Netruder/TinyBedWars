package net.syfr.tinybedwars.plugin.game.handlers.players;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.game.handlers.players.IBedWarsPlayersHandler;
import net.syfr.tinybedwars.api.player.IBedWarsPlayer;
import net.syfr.tinybedwars.plugin.TinyBedWars;
import net.syfr.tinybedwars.plugin.game.SimpleBedWarsGame;
import net.syfr.tinybedwars.plugin.game.state.GameState;
import net.syfr.tinybedwars.plugin.game.timer.impl.BedWarsLobbyTimer;
import net.syfr.tinybedwars.plugin.player.SimpleBedWarsPlayer;
import net.syfr.tinybedwars.plugin.player.state.PlayerState;
import net.syfr.tinybedwars.plugin.player.state.impl.IngamePlayerState;
import net.syfr.tinybedwars.plugin.player.state.impl.LobbyPlayerState;
import net.syfr.tinybedwars.plugin.player.state.impl.SpectatorPlayerState;
import net.syfr.tinybedwars.plugin.team.SimpleBedWarsTeam;
import net.syfr.tinybedwars.plugin.utils.LanguageProvider;
import net.syfr.tinybedwars.plugin.utils.Pair;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.HashSet;
import java.util.Set;

@Getter
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsPlayersHandler implements IBedWarsPlayersHandler {

    SimpleBedWarsGame game;
    Set<SimpleBedWarsTeam> teams;

    Set<SimpleBedWarsPlayer> noTeamPlayers = new HashSet<>();
    Set<SimpleBedWarsPlayer> spectators = new HashSet<>();

    Set<Block> placedBlocks = new HashSet<>();

    @Override
    public SimpleBedWarsPlayersHandler addPlayer(IBedWarsPlayer bedWarsPlayer, boolean teleport) {
        SimpleBedWarsPlayer simpleBedWarsPlayer = (SimpleBedWarsPlayer) bedWarsPlayer;

        simpleBedWarsPlayer.getLastDamager().clear();
        simpleBedWarsPlayer.setScoreboard(this.game.getScoreboard());

        if (this.game.getState().getEnumState() == GameState.LOBBY) {
            int maximalPlayers = this.getMaximalPlayers();

            if (this.getAllPlayers().size() >= maximalPlayers) {
                simpleBedWarsPlayer.kick(LanguageProvider.getInstance().getMessage("game.players.no_available_slots"));
                return this;
            }

            this.noTeamPlayers.add(simpleBedWarsPlayer);
            simpleBedWarsPlayer.setStateAndPrepare(new LobbyPlayerState(simpleBedWarsPlayer));

            if (teleport) {
                simpleBedWarsPlayer.teleport(this.game.getMap().getLobbyLocation());
            }
            this.broadcastMessage(LanguageProvider.getInstance().getMessage("game.players.joined",
                    simpleBedWarsPlayer.getUsername(),
                    this.getAllPlayers().size(),
                    maximalPlayers));

            if (this.game.getTimer() instanceof BedWarsLobbyTimer) {
                ((BedWarsLobbyTimer) this.game.getTimer()).update();
            } else if (this.game.getTimer() == null && this.getAllPlayers().size() >= this.getMinimalPlayers()) {
                this.game.startTimer(new BedWarsLobbyTimer(TinyBedWars.getInstance(), this.game));
            }

            return this;
        }

        SimpleBedWarsTeam team = (SimpleBedWarsTeam) this.getTeamByMember(simpleBedWarsPlayer);
        if (team == null || team.getState() != SimpleBedWarsTeam.State.ALIVE ||
                simpleBedWarsPlayer.getState().getEnumState() == PlayerState.SPECTATOR) {

            if (team != null) {
                team.removeMember(simpleBedWarsPlayer, true);
            }

            this.spectators.add(simpleBedWarsPlayer);
            simpleBedWarsPlayer.setStateAndPrepare(new SpectatorPlayerState(simpleBedWarsPlayer));

            if (teleport) {
                simpleBedWarsPlayer.teleport(this.game.getMap().getSpectatorLocation());
            }
        } else {
            simpleBedWarsPlayer.setStateAndPrepare(new IngamePlayerState(simpleBedWarsPlayer));

            if (teleport) {
                simpleBedWarsPlayer.teleport(team.getSpawnLocation());
            }

            this.broadcastMessage(LanguageProvider.getInstance().getMessage("game.players.joined_ingame",
                    team.getChatColor() + simpleBedWarsPlayer.getUsername()));
            team.updateScoreboard();
        }

        this.game.getMenusHandler().getTeleporterMenu().update();

        return this;
    }

    @Override
    public IBedWarsPlayersHandler removePlayer(IBedWarsPlayer bedWarsPlayer) {
        SimpleBedWarsPlayer simpleBedWarsPlayer = (SimpleBedWarsPlayer) bedWarsPlayer;
        SimpleBedWarsTeam team = (SimpleBedWarsTeam) this.getTeamByMember(bedWarsPlayer);

        simpleBedWarsPlayer.getStats().save();

        if (this.game.getState().getEnumState() == GameState.LOBBY) {
            if (team != null) {
                team.removeMember(simpleBedWarsPlayer, false);
                this.game.getMenusHandler().getTeleporterMenu().update();
                this.game.getMenusHandler().getTeamSelectionMenu().update();
            } else {
                this.noTeamPlayers.remove(simpleBedWarsPlayer);
            }

            if (this.game.getTimer() instanceof BedWarsLobbyTimer) {
                ((BedWarsLobbyTimer) this.game.getTimer()).update();
            }

            this.broadcastMessage(LanguageProvider.getInstance().getMessage("game.players.left",
                    simpleBedWarsPlayer.getUsername(),
                    this.getAllPlayers().size(),
                    this.getMaximalPlayers()));

            return this;
        }

        if (simpleBedWarsPlayer.getState().getEnumState() == PlayerState.SPECTATOR) {
            this.spectators.remove(simpleBedWarsPlayer);
            return this;
        }

        if (team == null) {
            return this;
        }

        if (!simpleBedWarsPlayer.isOnline()) {
            this.broadcastMessage(LanguageProvider.getInstance().getMessage("game.players.left_ingame",
                    team.getChatColor() + simpleBedWarsPlayer.getUsername()));
        }

        if (team.getState() != SimpleBedWarsTeam.State.ALIVE) {
            team.removeMember(simpleBedWarsPlayer, true);

            this.spectators.add(simpleBedWarsPlayer);
            simpleBedWarsPlayer.teleport(this.game.getMap().getSpectatorLocation());
            simpleBedWarsPlayer.setStateAndPrepare(new SpectatorPlayerState(simpleBedWarsPlayer));
        } else {
            if (team.getActiveMembers().isEmpty()) {
                team.breakBed();
                team.eliminate();
            }
        }

        this.broadcastMessage(LanguageProvider.getInstance().getMessage("game.gameplay.players_left",
                team.getColoredName(), team.getActiveMembers().size()));

        this.game.getMenusHandler().getTeleporterMenu().update();
        team.updateScoreboard();

        if (team.getState() == SimpleBedWarsTeam.State.ELIMINATED) {
            this.broadcastMessage(LanguageProvider.getInstance().getMessage("game.gameplay.eliminated",
                    team.getColoredName()));

            SimpleBedWarsTeam winner = this.game.calculateWinner();
            if (winner != null) {
                this.game.finish(winner);
            }
        }

        return this;
    }

    @Override
    public IBedWarsPlayersHandler onPlayerDeath(IBedWarsPlayer bedWarsPlayer) {
        if (this.game.getState().getEnumState() == GameState.LOBBY) {
            bedWarsPlayer.teleport(this.game.getMap().getLobbyLocation());
            return this;
        }

        SimpleBedWarsPlayer simpleBedWarsPlayer = (SimpleBedWarsPlayer) bedWarsPlayer;

        if (simpleBedWarsPlayer.getState().getEnumState() == PlayerState.SPECTATOR) {
            simpleBedWarsPlayer.teleport(this.game.getMap().getSpectatorLocation());
            return this;
        }

        SimpleBedWarsTeam team = (SimpleBedWarsTeam) this.getTeamByMember(simpleBedWarsPlayer);
        if (team == null) {
            return this;
        }

        Pair<SimpleBedWarsPlayer, Long> lastDamager = simpleBedWarsPlayer.getLastDamager();
        SimpleBedWarsTeam otherTeam = null;

        if (lastDamager.getKey() != null) {
            otherTeam = (SimpleBedWarsTeam) this.getTeamByMember(lastDamager.getKey());
        }

        if (lastDamager.getKey() != null && lastDamager.getValue() != null && otherTeam != null &&
                System.currentTimeMillis() - lastDamager.getValue() < 5000L) {

            this.broadcastMessage(LanguageProvider.getInstance().getMessage("game.gameplay.killed",
                    team.getChatColor() + simpleBedWarsPlayer.getUsername(),
                    otherTeam.getChatColor() + lastDamager.getKey().getUsername()));

            lastDamager.getKey().getStats().addKill();
        } else {
            this.broadcastMessage(LanguageProvider.getInstance().getMessage("game.gameplay.died",
                    team.getChatColor() + simpleBedWarsPlayer.getUsername()));
        }

        if (team.canRespawn()) {
            simpleBedWarsPlayer.teleport(team.getSpawnLocation());
            simpleBedWarsPlayer.getState().prepare();
        } else {
            this.removePlayer(simpleBedWarsPlayer);
        }

        return this;
    }

    @Override
    public boolean onBlockBreak(IBedWarsPlayer bedWarsPlayer, Block block) {
        if (this.game.getState().getEnumState() == GameState.LOBBY ||
                ((SimpleBedWarsPlayer) bedWarsPlayer).getState().getEnumState() == PlayerState.SPECTATOR) {
            return true;
        }

        Location location = block.getLocation();
        for (Block placed : this.placedBlocks) {
            if (placed.getLocation().equals(location)) {
                return false;
            }
        }

        if (block.getType() == Material.BED_BLOCK) {
            SimpleBedWarsTeam team = (SimpleBedWarsTeam) this.getTeamByBedBlock(block);
            SimpleBedWarsTeam playerTeam = (SimpleBedWarsTeam) this.getTeamByMember(bedWarsPlayer);

            if (team == playerTeam) {
                return true;
            }

            team.breakBed();

            this.game.getMenusHandler().getTeleporterMenu().update();

            this.broadcastMessage(LanguageProvider.getInstance().getMessage("game.gameplay.bed_broken",
                    playerTeam.getChatColor() + bedWarsPlayer.getUsername(),
                    team.getColoredName()));

            bedWarsPlayer.getStats().addBrokenBed();
            return true;
        }

        return true;
    }

    @Override
    public boolean onBlockPlace(IBedWarsPlayer bedWarsPlayer, Block block) {
        if (this.game.getState().getEnumState() == GameState.LOBBY ||
                ((SimpleBedWarsPlayer) bedWarsPlayer).getState().getEnumState() == PlayerState.SPECTATOR) {
            return true;
        }

        if (block.getY() > this.game.getMap().getMaxHeight() || block.getY() < this.game.getMap().getDeathHeight()) {
            return true;
        }

        this.placedBlocks.add(block);
        return false;
    }

    @Override
    public boolean onPlayerHit(IBedWarsPlayer damager, IBedWarsPlayer target) {
        SimpleBedWarsPlayer damagerPlayer = (SimpleBedWarsPlayer) damager;
        SimpleBedWarsPlayer targetPlayer = (SimpleBedWarsPlayer) target;

        if (this.game.getState().getEnumState() == GameState.LOBBY ||
                targetPlayer.getState().getEnumState() == PlayerState.SPECTATOR ||
                damagerPlayer.getState().getEnumState() == PlayerState.SPECTATOR) {
            return true;
        }

        if (this.getTeamByMember(damager) == this.getTeamByMember(target)) {
            return true;
        }

        targetPlayer.getLastDamager().setKey(damagerPlayer);
        targetPlayer.getLastDamager().setValue(System.currentTimeMillis());

        return false;
    }

    @Override
    public boolean onPlayerDamage(IBedWarsPlayer bedWarsPlayer) {
        return this.game.getState().getEnumState() == GameState.LOBBY ||
                ((SimpleBedWarsPlayer) bedWarsPlayer).getState().getEnumState() == PlayerState.SPECTATOR;
    }

    @Override
    public boolean onEntityClick(IBedWarsPlayer bedWarsPlayer, Entity entity) {
        if (this.game.getState().getEnumState() != GameState.INGAME ||
                ((SimpleBedWarsPlayer) bedWarsPlayer).getState().getEnumState() != PlayerState.INGAME) {
            return true;
        }

        if (this.game.getShopEntities().contains(entity)) {
            SimpleBedWarsTeam team = (SimpleBedWarsTeam) this.getTeamByMember(bedWarsPlayer);
            if (team != null) {
                team.getShopMenu().open(bedWarsPlayer);
                return true;
            }
        }
        return false;
    }

    @Override
    public void onPlayerChat(IBedWarsPlayer bedWarsPlayer, AsyncPlayerChatEvent event) {
        SimpleBedWarsPlayer simpleBedWarsPlayer = (SimpleBedWarsPlayer) bedWarsPlayer;

        if (!this.getAllPlayers().contains(simpleBedWarsPlayer)) {
            return;
        }

        event.setCancelled(true);

        if (this.game.getState().getEnumState() == GameState.LOBBY) {
            String message = LanguageProvider.getInstance().getMessage("game.chat.lobby",
                    bedWarsPlayer.getUsername(),
                    event.getMessage());
            this.broadcastMessage(message);
            return;
        }

        if (this.spectators.contains(simpleBedWarsPlayer)) {
            String message = LanguageProvider.getInstance().getMessage("game.chat.spectator",
                    bedWarsPlayer.getUsername(),
                    event.getMessage());
            spectators.forEach(spectator -> spectator.sendMessage(message));
            return;
        }

        boolean global = false;
        if (event.getMessage().startsWith("!")) {
            global = true;
            event.setMessage(event.getMessage().substring(1));
        }

        SimpleBedWarsTeam team = (SimpleBedWarsTeam) this.getTeamByMember(simpleBedWarsPlayer);
        if (team.getActiveMembers().size() == 1) {
            global = true;
        }

        if (global) {
            String message = LanguageProvider.getInstance().getMessage("game.chat.global",
                    team.getChatColor() + bedWarsPlayer.getUsername(),
                    event.getMessage());
            this.broadcastMessage(message);
        } else {
            String message = LanguageProvider.getInstance().getMessage("game.chat.local",
                    team.getChatColor() + bedWarsPlayer.getUsername(),
                    event.getMessage());
            team.getActiveMembers().forEach(member -> member.sendMessage(message));
        }
    }

    @Override
    public Set<SimpleBedWarsPlayer> getAllPlayers() {
        Set<SimpleBedWarsPlayer> allPlayers = new HashSet<>(this.noTeamPlayers);

        allPlayers.addAll(this.spectators);
        this.teams.forEach(team -> allPlayers.addAll(team.getActiveMembers()));

        return allPlayers;
    }

    @Override
    public Location getSpawnLocation(IBedWarsPlayer bedWarsPlayer) {
        if (this.game.getState().getEnumState() == GameState.LOBBY) {
            return this.game.getMap().getLobbyLocation();
        }

        if (((SimpleBedWarsPlayer) bedWarsPlayer).getState().getEnumState() == PlayerState.SPECTATOR) {
            return this.game.getMap().getSpectatorLocation();
        }

        SimpleBedWarsTeam team = (SimpleBedWarsTeam) this.getTeamByMember(bedWarsPlayer);
        if (team != null) {
            return team.getSpawnLocation();
        }

        return this.game.getMap().getSpectatorLocation();
    }

    @Override
    public int getMinimalPlayers() {
        return this.teams.stream().findAny().map(bedWarsTeam -> bedWarsTeam.getMaxMembers() + 1)
                .orElse(0);
    }

    @Override
    public int getMaximalPlayers() {
        return this.teams.stream().findAny().map(bedWarsTeam -> bedWarsTeam.getMaxMembers() * this.teams.size())
                .orElse(0);
    }

}
