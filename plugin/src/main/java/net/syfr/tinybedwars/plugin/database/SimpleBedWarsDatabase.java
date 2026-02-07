package net.syfr.tinybedwars.plugin.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import net.syfr.tinybedwars.api.database.IBedWarsDatabase;
import net.syfr.tinybedwars.api.player.IBedWarsStats;
import net.syfr.tinybedwars.plugin.TinyBedWars;
import net.syfr.tinybedwars.plugin.utils.ConfigurationProvider;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

@Getter
@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SimpleBedWarsDatabase implements IBedWarsDatabase {

    private static SimpleBedWarsDatabase instance;
    private static final String STATS_TABLE_NAME = "tinybedwars_stats";

    HikariDataSource dataSource;

    String username;
    String password;

    private SimpleBedWarsDatabase(ConfigurationProvider provider) {
        FileConfiguration configuration = provider.getConfiguration();

        String url = "jdbc:mysql://" +
                configuration.getString("database.host") + ":" +
                configuration.getString("database.port") + "/" +
                configuration.getString("database.database");

        this.username = configuration.getString("database.username");
        this.password = configuration.getString("database.password");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(this.username);
        config.setPassword(this.password);

        this.dataSource = new HikariDataSource(config);
    }

    public void initializeTables() {
        TinyBedWars.getInstance().runAsync(() -> {
            try (PreparedStatement statement = this.dataSource.getConnection()
                    .prepareStatement("CREATE TABLE IF NOT EXISTS " + STATS_TABLE_NAME +
                            " (uuid VARCHAR(36), games INT, wins INT, kills INT, broken_beds INT);")) {

                    statement.executeUpdate();
            } catch (SQLException e) {
                TinyBedWars.getInstance().getLogger().warning(ChatColor.RED + "Не удалось создать таблицу статистики!");
                e.printStackTrace();
            }
        });
    }

    @Override
    public void loadStats(UUID uuid, Consumer<Map<String, Integer>> callback) {
        TinyBedWars.getInstance().runAsync(() -> {
            try (PreparedStatement statement = this.dataSource.getConnection()
                    .prepareStatement("SELECT * FROM " + STATS_TABLE_NAME + " WHERE uuid=? LIMIT 1;")) {

                statement.setString(1, uuid.toString());

                ResultSet set = statement.executeQuery();
                ResultSetMetaData metaData = set.getMetaData();

                if (!set.next()) {
                    callback.accept(null);
                    return;
                }

                Map<String, Integer> stats = new HashMap<>();

                for (int i = 2; i <= metaData.getColumnCount(); i++) {
                    stats.put(metaData.getColumnName(i), set.getInt(i));
                }

                callback.accept(stats);
            } catch (SQLException e) {
                TinyBedWars.getInstance().getLogger().warning(ChatColor.RED + "Не удалось загрузить статистику!");
                e.printStackTrace();
            }
        });
    }

    @Override
    public void insertStats(IBedWarsStats stats) {
        TinyBedWars.getInstance().runAsync(() -> {
            try (PreparedStatement statement = this.dataSource.getConnection()
                    .prepareStatement("INSERT INTO " + STATS_TABLE_NAME +
                            " (uuid, games, wins, kills, broken_beds) VALUES (?, ?, ?, ?, ?);")) {

                statement.setString(1, stats.getPlayer().getUuid().toString());
                statement.setInt(2, stats.getGames().get());
                statement.setInt(3, stats.getWins().get());
                statement.setInt(4, stats.getKills().get());
                statement.setInt(5, stats.getBrokenBeds().get());

                statement.executeUpdate();
            } catch (SQLException e) {
                TinyBedWars.getInstance().getLogger().warning(ChatColor.RED + "Не удалось вставить статистику!");
                e.printStackTrace();
            }
        });
    }

    @Override
    public void updateStats(IBedWarsStats stats) {
        TinyBedWars.getInstance().runAsync(() -> {
            try (PreparedStatement statement = this.dataSource.getConnection()
                    .prepareStatement("UPDATE " + STATS_TABLE_NAME + " SET " +
                            "games=?, wins=?, kills=?, broken_beds=? WHERE uuid=?;")) {

                statement.setInt(1, stats.getGames().get());
                statement.setInt(2, stats.getWins().get());
                statement.setInt(3, stats.getKills().get());
                statement.setInt(4, stats.getBrokenBeds().get());
                statement.setString(5, stats.getPlayer().getUuid().toString());

                statement.executeUpdate();
            } catch (SQLException e) {
                TinyBedWars.getInstance().getLogger().warning(ChatColor.RED + "Не удалось обновить статистику!");
                e.printStackTrace();
            }
        });
    }

    public static synchronized SimpleBedWarsDatabase getInstance() {
        if (instance == null) {
            instance = new SimpleBedWarsDatabase(ConfigurationProvider.getInstance());
        }
        return instance;
    }

}
