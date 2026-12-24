package com.aetherium.rangos;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class RankService {
    private final AetheriumRanksPlugin plugin;
    private final Map<String, RankDefinition> definitions = new LinkedHashMap<>();
    private final Map<UUID, String> playerRanks = new HashMap<>();
    private final File dataFile;

    public RankService(AetheriumRanksPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "players.yml");
    }

    public void load() {
        definitions.clear();
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("ranks");
        if (section != null) {
            for (String id : section.getKeys(false)) {
                ConfigurationSection rank = section.getConfigurationSection(id);
                if (rank == null) continue;
                definitions.put(id.toLowerCase(Locale.ROOT), new RankDefinition(
                        id.toLowerCase(Locale.ROOT),
                        rank.getString("display-name", id),
                        rank.getString("epithet", ""),
                        rank.getInt("priority", 0),
                        rank.getString("prefix", ""),
                        rank.getStringList("lore")
                ));
            }
        }

        playerRanks.clear();
        if (dataFile.exists()) {
            YamlConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
            ConfigurationSection players = data.getConfigurationSection("players");
            if (players != null) {
                for (String uuid : players.getKeys(false)) {
                    String rank = players.getString(uuid);
                    if (rank != null && definitions.containsKey(rank.toLowerCase(Locale.ROOT))) {
                        playerRanks.put(UUID.fromString(uuid), rank.toLowerCase(Locale.ROOT));
                    }
                }
            }
        }
    }

    public void save() {
        YamlConfiguration data = new YamlConfiguration();
        for (Map.Entry<UUID, String> entry : playerRanks.entrySet()) {
            data.set("players." + entry.getKey(), entry.getValue());
        }
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            data.save(dataFile);
        } catch (IOException exception) {
            plugin.getLogger().severe("No se pudieron guardar los rangos: " + exception.getMessage());
        }
    }

    public Collection<RankDefinition> getRanks() {
        return Collections.unmodifiableCollection(definitions.values());
    }

    public RankDefinition getRank(String id) {
        return id == null ? null : definitions.get(id.toLowerCase(Locale.ROOT));
    }

    public RankDefinition getRank(Player player) {
        return player == null ? null : getRank(playerRanks.get(player.getUniqueId()));
    }

    public String getRankId(UUID playerId) {
        return playerRanks.get(playerId);
    }

    public boolean assign(UUID playerId, String rankId) {
        if (!definitions.containsKey(rankId.toLowerCase(Locale.ROOT))) return false;
        playerRanks.put(playerId, rankId.toLowerCase(Locale.ROOT));
        save();
        return true;
    }

    public boolean remove(UUID playerId) {
        boolean removed = playerRanks.remove(playerId) != null;
        if (removed) save();
        return removed;
    }

    public String getPrefix(Player player) {
        RankDefinition rank = getRank(player);
        return rank == null ? "" : AetheriumRanksPlugin.color(rank.prefix());
    }

    public void refreshPlayer(Player player) {
        RankDefinition rank = getRank(player);
        boolean showList = plugin.getConfig().getBoolean("settings.show-rank-in-player-list", true);
        boolean showDisplay = plugin.getConfig().getBoolean("settings.show-rank-in-display-name", true);
        String base = player.getName();
        if (rank == null) {
            player.setPlayerListName(base);
            player.setDisplayName(base);
            return;
        }
        String prefix = AetheriumRanksPlugin.color(rank.prefix());
        if (showList) player.setPlayerListName(prefix + base);
        if (showDisplay) player.setDisplayName(prefix + base);
    }
}
