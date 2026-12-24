package com.aetherium.rangos;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public final class ArtisanService {
    public record ArtisanRank(String name, String epithet) {}
    private final AetheriumRanksPlugin plugin;
    private final File dataFile;
    private final Map<String, List<ArtisanRank>> professions = new LinkedHashMap<>();
    private final Map<UUID, Map<String, Integer>> experience = new HashMap<>();
    private final Map<UUID, Map<String, Integer>> dailyExperience = new HashMap<>();
    private String currentDay = LocalDate.now().toString();

    public ArtisanService(AetheriumRanksPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "artisan-data.yml");
        defineProfessions();
    }

    private void defineProfessions() {
        add("herrero",
                "Aprendiz de Herrero|El Aprendiz de la Forja",
                "Herrero|El Trabajador del Metal",
                "Herrero Experimentado|El Forjador de Herramientas",
                "Herrero Veterano|El Maestro del Yunque",
                "Especialista Metalúrgico|El Artífice de Armas y Armaduras",
                "Gran Herrero|El Forjador de Reliquias",
                "Maestro Herrero|El Señor de la Forja",
                "Herrero Legendario|Aquel que Forja Leyendas");
        add("alquimista",
                "Aprendiz de Alquimista|El Recolector de Esencias",
                "Alquimista|El Preparador de Mezclas",
                "Alquimista Experimentado|El Conocedor de Reacciones",
                "Alquimista Veterano|El Maestro de las Pociones",
                "Especialista Alquímico|El Creador de Elixires",
                "Gran Alquimista|El Destilador de Esencias Raras",
                "Maestro Alquimista|El Señor de la Transmutación",
                "Alquimista Legendario|Aquel que Domina lo Imposible");
        add("constructor",
                "Aprendiz de Constructor|El Primer Ladrillo",
                "Constructor|El Levantador de Estructuras",
                "Constructor Experimentado|El Diseñador de Edificaciones",
                "Constructor Veterano|El Maestro de las Obras",
                "Especialista en Construcción|El Arquitecto de Grandes Proyectos",
                "Gran Constructor|El Creador de Monumentos",
                "Maestro Constructor|El Señor de las Construcciones",
                "Constructor Legendario|Aquel que Da Forma a los Reinos");
        add("cocinero",
                "Aprendiz de Cocinero|El Primer Plato",
                "Cocinero|El Preparador de Banquetes",
                "Cocinero Experimentado|El Creador de Recetas",
                "Cocinero Veterano|El Maestro de la Cocina",
                "Especialista Culinario|El Artífice de Sabores",
                "Gran Cocinero|El Proveedor de Grandes Mesas",
                "Maestro Cocinero|El Señor de los Fogones",
                "Cocinero Legendario|Aquel que Alimenta Leyendas");
        add("joyero",
                "Aprendiz de Joyero|El Buscador de Gemas",
                "Joyero|El Tallador de Piedras Preciosas",
                "Joyero Experimentado|El Creador de Joyas",
                "Joyero Veterano|El Maestro de los Metales Nobles",
                "Especialista en Gemas|El Artífice de Tesoros",
                "Gran Joyero|El Creador de Reliquias",
                "Maestro Joyero|El Señor de las Joyas",
                "Joyero Legendario|Aquel que Da Brillo a las Leyendas");
        add("carpintero",
                "Aprendiz de Carpintero|El Aprendiz de la Madera",
                "Carpintero|El Tallador de Maderas",
                "Carpintero Experimentado|El Creador de Muebles",
                "Carpintero Veterano|El Maestro de la Ebanistería",
                "Especialista en Madera|El Diseñador de Obras de Madera",
                "Gran Carpintero|El Artífice de Grandes Estructuras",
                "Maestro Carpintero|El Señor de la Madera",
                "Carpintero Legendario|Aquel que Da Forma a la Eternidad");
        add("sastre",
                "Aprendiz de Sastre|El Aprendiz de los Tejidos",
                "Sastre|El Tejedor de Vestimentas",
                "Sastre Experimentado|El Creador de Finas Prendas",
                "Sastre Veterano|El Maestro de las Costuras",
                "Especialista Textil|El Diseñador de Obras Únicas",
                "Gran Sastre|El Artífice de Vestiduras Nobles",
                "Maestro Sastre|El Señor de los Tejidos",
                "Sastre Legendario|Aquel que Viste a las Leyendas");
        add("curtidor",
                "Aprendiz de Curtidor|El Aprendiz de las Pieles",
                "Curtidor|El Trabajador del Cuero",
                "Curtidor Experimentado|El Preparador de Materiales",
                "Curtidor Veterano|El Maestro del Curtido",
                "Especialista en Pieles|El Artesano de Materiales Nobles",
                "Gran Curtidor|El Forjador del Cuero",
                "Maestro Curtidor|El Señor de las Pieles",
                "Curtidor Legendario|Aquel que Domina la Piel de las Bestias");
        add("agricultor",
                "Aprendiz de Agricultor|El Sembrador de Esperanzas",
                "Agricultor|El Cultivador de la Tierra",
                "Agricultor Experimentado|El Guardián de las Cosechas",
                "Agricultor Veterano|El Maestro de los Cultivos",
                "Especialista Agrícola|El Protector de los Campos",
                "Gran Agricultor|El Señor de las Grandes Cosechas",
                "Maestro Agricultor|El Sustento de los Reinos",
                "Agricultor Legendario|Aquel que Hace Florecer la Tierra");
        add("encantador",
                "Aprendiz de Encantador|El Buscador de Runas",
                "Encantador|El Lector de los Misterios",
                "Encantador Experimentado|El Intérprete de Runas",
                "Encantador Veterano|El Maestro de los Encantamientos",
                "Especialista Arcano|El Tejedor de Poderes",
                "Gran Encantador|El Artífice de Reliquias",
                "Maestro Encantador|El Señor de las Runas",
                "Encantador Legendario|Aquel que Desafía los Límites de la Magia");
        add("ingeniero",
                "Aprendiz de Ingeniero|El Explorador de Mecanismos",
                "Ingeniero|El Creador de Dispositivos",
                "Ingeniero Experimentado|El Diseñador de Sistemas",
                "Ingeniero Veterano|El Maestro de los Mecanismos",
                "Especialista Mecánico|El Arquitecto de Máquinas",
                "Gran Ingeniero|El Forjador de Grandes Ingenios",
                "Maestro Ingeniero|El Señor de la Ingeniería",
                "Ingeniero Legendario|Aquel que Transforma lo Imposible");
    }

    private void add(String id, String... ranks) {
        List<ArtisanRank> list = new ArrayList<>();
        for (String rank : ranks) {
            String[] parts = rank.split("\\|", 2);
            list.add(new ArtisanRank(parts[0], parts.length > 1 ? parts[1] : ""));
        }
        professions.put(id, List.copyOf(list));
    }

    public void load() {
        experience.clear();
        dailyExperience.clear();
        currentDay = LocalDate.now().toString();
        if (!dataFile.exists()) return;
        YamlConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection players = data.getConfigurationSection("players");
        if (players != null) {
            for (String uuidText : players.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidText);
                    ConfigurationSection section = players.getConfigurationSection(uuidText);
                    if (section == null) continue;
                    Map<String, Integer> values = new HashMap<>();
                    for (String id : professions.keySet()) {
                        int xp = section.getInt(id, 0);
                        if (xp > 0) values.put(id, xp);
                    }
                    experience.put(uuid, values);
                } catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("UUID inválido en artisan-data.yml: " + uuidText);
                }
            }
        }
        ConfigurationSection daily = data.getConfigurationSection("daily." + currentDay);
        if (daily != null) {
            for (String uuidText : daily.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidText);
                    ConfigurationSection section = daily.getConfigurationSection(uuidText);
                    if (section == null) continue;
                    Map<String, Integer> values = new HashMap<>();
                    for (String id : professions.keySet()) {
                        int xp = section.getInt(id, 0);
                        if (xp > 0) values.put(id, xp);
                    }
                    dailyExperience.put(uuid, values);
                } catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("UUID inválido en daily artisan data: " + uuidText);
                }
            }
        }
    }

    public synchronized void save() {
        YamlConfiguration data = new YamlConfiguration();
        for (Map.Entry<UUID, Map<String, Integer>> entry : experience.entrySet()) {
            for (Map.Entry<String, Integer> xp : entry.getValue().entrySet()) {
                data.set("players." + entry.getKey() + "." + xp.getKey(), xp.getValue());
            }
        }
        for (Map.Entry<UUID, Map<String, Integer>> entry : dailyExperience.entrySet()) {
            for (Map.Entry<String, Integer> xp : entry.getValue().entrySet()) {
                data.set("daily." + currentDay + "." + entry.getKey() + "." + xp.getKey(), xp.getValue());
            }
        }
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            data.save(dataFile);
        } catch (IOException exception) {
            plugin.getLogger().severe("No se pudo guardar el progreso artesanal: " + exception.getMessage());
        }
    }

    public Set<String> getProfessionIds() {
        return Collections.unmodifiableSet(professions.keySet());
    }

    public List<ArtisanRank> getRanks(String profession) {
        return professions.getOrDefault(normalize(profession), List.of());
    }

    public int getExperience(UUID uuid, String profession) {
        return experience.getOrDefault(uuid, Map.of()).getOrDefault(normalize(profession), 0);
    }

    public int getLevel(UUID uuid, String profession) {
        int xp = getExperience(uuid, profession);
        if (xp <= 0) return 0;
        List<Integer> thresholds = thresholds();
        int level = 1;
        for (int i = 1; i < thresholds.size(); i++) {
            if (xp >= thresholds.get(i)) level = i + 1;
        }
        return Math.min(level, 8);
    }

    public ArtisanRank getCurrentRank(UUID uuid, String profession) {
        int level = getLevel(uuid, profession);
        List<ArtisanRank> ranks = getRanks(profession);
        return level <= 0 || ranks.size() < level ? null : ranks.get(level - 1);
    }

    public void addExperience(Player player, String profession, int amount) {
        if (player == null || amount <= 0 || !professions.containsKey(normalize(profession))) return;
        if (player.getGameMode().name().equals("CREATIVE") || player.getGameMode().name().equals("SPECTATOR")) return;
        rolloverDay();
        String id = normalize(profession);
        UUID uuid = player.getUniqueId();
        int cap = Math.max(1, plugin.getConfig().getInt("artisans.daily-xp-cap", 200));
        Map<String, Integer> daily = dailyExperience.computeIfAbsent(uuid, ignored -> new HashMap<>());
        int earned = daily.getOrDefault(id, 0);
        int accepted = Math.min(amount, Math.max(0, cap - earned));
        if (accepted <= 0) return;

        int oldLevel = getLevel(uuid, id);
        experience.computeIfAbsent(uuid, ignored -> new HashMap<>()).merge(id, accepted, Integer::sum);
        daily.put(id, earned + accepted);
        int newLevel = getLevel(uuid, id);
        save();

        if (oldLevel == 0 && newLevel >= 1) {
            String announcementId = id + "_novato";
            plugin.getAnnouncementService().send(announcementId, player.getName(), getRanks(id).get(0).name());
        } else if (newLevel > oldLevel) {
            ArtisanRank rank = getCurrentRank(uuid, id);
            if (rank != null) plugin.getAnnouncementService().send("artesano_ascenso", player.getName(), rank.name());
        }

        if (accepted > 0 && plugin.getConfig().getBoolean("artisans.show-progress-messages", true)) {
            int next = newLevel >= 8 ? thresholds().get(7) : thresholds().get(newLevel);
            player.sendMessage(AetheriumRanksPlugin.color("&8[&6Artesanía&8] &7+" + accepted + " EXP en &f" + id
                    + "&7. Progreso: &e" + getExperience(uuid, id) + "&7/&e" + next + " EXP."));
        }
    }

    public int getNextThreshold(UUID uuid, String profession) {
        int level = getLevel(uuid, profession);
        List<Integer> values = thresholds();
        return level >= 8 ? values.get(7) : values.get(level);
    }

    private void rolloverDay() {
        String now = LocalDate.now().toString();
        if (!now.equals(currentDay)) {
            currentDay = now;
            dailyExperience.clear();
        }
    }

    private List<Integer> thresholds() {
        List<Integer> configured = plugin.getConfig().getIntegerList("artisans.thresholds");
        if (configured.size() == 8 && configured.get(0) == 0) return configured;
        return List.of(0, 100, 300, 600, 1000, 1500, 2200, 3000);
    }

    private String normalize(String id) {
        return id == null ? "" : id.toLowerCase(Locale.ROOT);
    }
}
