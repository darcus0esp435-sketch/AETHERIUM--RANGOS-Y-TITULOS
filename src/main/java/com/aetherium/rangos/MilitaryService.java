package com.aetherium.rangos;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class MilitaryService {
    public enum Branch {
        GUARDIA_REAL("guardia_real", "Guardia Real", List.of(
                new Rank("aspirante_guardia_real", "Aspirante de la Guardia Real", "aspirante_guardia_real_reconocido"),
                new Rank("guardia_real", "Guardia Real", "guardia_real_reconocido"),
                new Rank("guardia_real_veterano", "Guardia Real Veterano", "guardia_real_veterano_reconocido"),
                new Rank("sargento_guardia_real", "Sargento de la Guardia Real", "sargento_guardia_real_reconocido"),
                new Rank("teniente_guardia_real", "Teniente de la Guardia Real", "teniente_guardia_real_reconocido"),
                new Rank("capitan_guardia_real", "Capitán de la Guardia Real", "capitan_guardia_real_reconocido"),
                new Rank("comandante_guardia_real", "Comandante de la Guardia Real", "comandante_guardia_real_reconocido"),
                new Rank("lord_comandante_guardia_real", "Lord Comandante de la Guardia Real", "lord_comandante_guardia_real_reconocido")
        )),
        FUERZAS_IMPERIALES("fuerzas_imperiales", "Fuerzas Imperiales", List.of(
                new Rank("legionario_imperial", "Legionario Imperial", "legionario_imperial_reconocido"),
                new Rank("soldado_imperial", "Soldado Imperial", "soldado_imperial_reconocido"),
                new Rank("centurion_imperial", "Centurión Imperial", "centurion_imperial_reconocido"),
                new Rank("tribuno_imperial", "Tribuno Imperial", "tribuno_imperial_reconocido"),
                new Rank("prefecto_imperial", "Prefecto Imperial", "prefecto_imperial_reconocido"),
                new Rank("legado_imperial", "Legado Imperial", "legado_imperial_reconocido"),
                new Rank("mariscal_imperial", "Mariscal Imperial", "mariscal_imperial_reconocido"),
                new Rank("alto_mariscal_imperial", "Alto Mariscal Imperial", "alto_mariscal_imperial_reconocido")
        ));

        private final String id;
        private final String displayName;
        private final List<Rank> ranks;

        Branch(String id, String displayName, List<Rank> ranks) {
            this.id = id;
            this.displayName = displayName;
            this.ranks = ranks;
        }
        public String id() { return id; }
        public String displayName() { return displayName; }
        public List<Rank> ranks() { return ranks; }
        public Rank rank(String rankId) {
            return ranks.stream().filter(r -> r.id().equalsIgnoreCase(rankId)).findFirst().orElse(null);
        }
        public static Branch fromId(String id) {
            if (id == null) return null;
            return Arrays.stream(values()).filter(b -> b.id.equalsIgnoreCase(id)).findFirst().orElse(null);
        }
    }

    public record Rank(String id, String displayName, String announcementId) {}
    public record Assignment(String branchId, String rankId) {}

    private final AetheriumRanksPlugin plugin;
    private final File dataFile;
    private final Map<UUID, Assignment> assignments = new HashMap<>();

    public MilitaryService(AetheriumRanksPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "military-data.yml");
    }

    public void load() {
        assignments.clear();
        if (!dataFile.exists()) return;
        YamlConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection players = data.getConfigurationSection("players");
        if (players == null) return;
        for (String uuidText : players.getKeys(false)) {
            try {
                String branchId = players.getString(uuidText + ".branch");
                String rankId = players.getString(uuidText + ".rank");
                Branch branch = Branch.fromId(branchId);
                if (branch != null && branch.rank(rankId) != null) {
                    assignments.put(UUID.fromString(uuidText), new Assignment(branch.id(), rankId));
                }
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Registro militar ignorado por UUID inválido: " + uuidText);
            }
        }
    }

    public void save() {
        YamlConfiguration data = new YamlConfiguration();
        for (Map.Entry<UUID, Assignment> entry : assignments.entrySet()) {
            data.set("players." + entry.getKey() + ".branch", entry.getValue().branchId());
            data.set("players." + entry.getKey() + ".rank", entry.getValue().rankId());
        }
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            data.save(dataFile);
        } catch (IOException exception) {
            plugin.getLogger().severe("No se pudieron guardar los rangos militares: " + exception.getMessage());
        }
    }

    public Assignment getAssignment(UUID playerId) { return assignments.get(playerId); }
    public Branch getBranch(UUID playerId) {
        Assignment assignment = getAssignment(playerId);
        return assignment == null ? null : Branch.fromId(assignment.branchId());
    }
    public Rank getRank(UUID playerId) {
        Assignment assignment = getAssignment(playerId);
        Branch branch = getBranch(playerId);
        return assignment == null || branch == null ? null : branch.rank(assignment.rankId());
    }

    public boolean assign(Player target, Branch branch, Rank rank) {
        if (target == null || branch == null || rank == null || branch.rank(rank.id()) == null) return false;
        Assignment previous = assignments.put(target.getUniqueId(), new Assignment(branch.id(), rank.id()));
        save();
        plugin.getAnnouncementService().send(rank.announcementId(), target.getName(), rank.displayName());
        if (previous != null && !previous.branchId().equals(branch.id())) {
            target.sendMessage(AetheriumRanksPlugin.color("&eTu rama militar ha cambiado a &6" + branch.displayName() + "&e."));
        } else {
            target.sendMessage(AetheriumRanksPlugin.color("&aTu rango militar ahora es: &6" + rank.displayName()));
        }
        return true;
    }

    public boolean remove(UUID playerId) {
        boolean removed = assignments.remove(playerId) != null;
        if (removed) save();
        return removed;
    }

    public Collection<Branch> branches() { return List.of(Branch.values()); }
}
