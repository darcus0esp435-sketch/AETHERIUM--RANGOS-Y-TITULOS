package com.aetherium.rangos;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.*;

public final class TeamOrderService {
    public record TeamRank(String id, String name, String epithet, int level) {}
    private final AetheriumRanksPlugin plugin;
    private final File ranksFile;
    private final File disciplineFile;
    private final Map<UUID, String> assignments = new HashMap<>();
    private final Map<String, TeamRank> ranks = new LinkedHashMap<>();

    public TeamOrderService(AetheriumRanksPlugin plugin) {
        this.plugin = plugin;
        this.ranksFile = new File(plugin.getDataFolder(), "team-ranks.yml");
        this.disciplineFile = new File(plugin.getDataFolder(), "team-discipline.yml");
        register("auralis", "Auralis", "El Despertado", 1);
        register("vaelion", "Vaelion", "El Elevado", 2);
        register("eryndor", "Eryndor", "El Custodio de los Reinos", 3);
        register("aethyron", "Aethyron", "El Soberano Astral", 4);
        register("zypharion", "Zypharion", "El Regente del Firmamento", 5);
        register("omnaryth", "Omnaryth", "El Primordial Regente", 6);
    }

    private void register(String id, String name, String epithet, int level) {
        ranks.put(id, new TeamRank(id, name, epithet, level));
    }

    public void load() {
        assignments.clear();
        if (!ranksFile.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(ranksFile);
        var section = yaml.getConfigurationSection("members");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            try {
                String id = section.getString(key);
                if (id != null && ranks.containsKey(id)) assignments.put(UUID.fromString(key), id);
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("UUID invalido en team-ranks.yml: " + key);
            }
        }
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        assignments.forEach((uuid, rank) -> yaml.set("members." + uuid, rank));
        try {
            plugin.getDataFolder().mkdirs();
            yaml.save(ranksFile);
        } catch (IOException ex) {
            plugin.getLogger().severe("No se pudieron guardar los rangos del equipo: " + ex.getMessage());
        }
    }

    public TeamRank get(String id) { return id == null ? null : ranks.get(id.toLowerCase(Locale.ROOT)); }
    public TeamRank get(UUID uuid) { return get(assignments.get(uuid)); }
    public Collection<TeamRank> all() { return Collections.unmodifiableCollection(ranks.values()); }
    public boolean assign(UUID uuid, String id) {
        if (get(id) == null) return false;
        assignments.put(uuid, id.toLowerCase(Locale.ROOT));
        save();
        return true;
    }
    public boolean remove(UUID uuid) {
        boolean changed = assignments.remove(uuid) != null;
        if (changed) save();
        return changed;
    }

    public void log(String action, UUID target, String targetName, String actor, String reason, String from, String to) {
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(disciplineFile);
        List<Map<String, Object>> entries = new ArrayList<>(yaml.getMapList("history"));
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("timestamp", Instant.now().toString());
        entry.put("action", action);
        entry.put("target-uuid", target.toString());
        entry.put("target-name", targetName);
        entry.put("actor", actor);
        entry.put("reason", reason);
        entry.put("from", from == null ? "" : from);
        entry.put("to", to == null ? "" : to);
        entries.add(entry);
        yaml.set("history", entries);
        try {
            plugin.getDataFolder().mkdirs();
            yaml.save(disciplineFile);
        } catch (IOException ex) {
            plugin.getLogger().severe("No se pudo guardar el historial disciplinario: " + ex.getMessage());
        }
    }
}
