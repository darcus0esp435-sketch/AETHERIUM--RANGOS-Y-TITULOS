package com.aetherium.rangos;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public final class AnnouncementService {
    private final AetheriumRanksPlugin plugin;
    private final File file;
    private YamlConfiguration data;

    public AnnouncementService(AetheriumRanksPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "announcements.yml");
    }

    public void load() {
        if (!file.exists()) {
            plugin.saveResource("announcements.yml", false);
        }
        data = YamlConfiguration.loadConfiguration(file);
    }

    public List<String> getAnnouncementIds() {
        ConfigurationSection section = data.getConfigurationSection("announcements");
        return section == null ? List.of() : section.getKeys(false).stream().sorted().toList();
    }

    public boolean send(String id, String playerName, String rankName) {
        if (data == null || id == null) return false;
        String key = id.toLowerCase(Locale.ROOT);
        ConfigurationSection section = data.getConfigurationSection("announcements." + key);
        if (section == null) return false;
        List<String> lines = section.getStringList("lines");
        if (lines.isEmpty()) return false;

        String player = playerName == null || playerName.isBlank() ? "un nuevo noble" : playerName;
        String rank = rankName == null || rankName.isBlank() ? "Nobleza de AETHERIUM" : rankName;
        for (String line : lines) {
            String rendered = line.replace("%player%", player).replace("%rank%", rank);
            Bukkit.broadcastMessage(AetheriumRanksPlugin.color(rendered));
        }
        return true;
    }

    public void broadcastCustom(String message) {
        if (message == null || message.isBlank()) return;
        Bukkit.broadcastMessage(AetheriumRanksPlugin.color(message));
    }

    public void reload() {
        data = YamlConfiguration.loadConfiguration(file);
    }
}
