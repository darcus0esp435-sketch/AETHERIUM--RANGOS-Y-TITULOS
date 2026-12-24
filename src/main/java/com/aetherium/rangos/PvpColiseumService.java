package com.aetherium.rangos;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class PvpColiseumService {
    public record PvpRank(String id, String name, int kills) {}
    private final AetheriumRanksPlugin plugin;
    private final File dataFile;
    private final Map<UUID, Integer> kills = new HashMap<>();
    private final Map<UUID, Integer> seasonScores = new HashMap<>();
    private final Map<String, List<Long>> pairKills = new HashMap<>();
    private final Set<UUID> tributedPlayers = new HashSet<>();
    private final List<ItemStack> tributeItems = new ArrayList<>();
    private double tributeMoney;
    private long seasonStarted;
    private Object economy;

    private static final long HOUR = 3_600_000L;
    private static final long DAY = 86_400_000L;
    private static final List<PvpRank> RANKS = List.of(
            new PvpRank("aspirante", "&7Aspirante", 0),
            new PvpRank("duelista", "&fDuelista", 10),
            new PvpRank("gladiador", "&6Gladiador", 30),
            new PvpRank("campeon", "&cCampeón", 75),
            new PvpRank("senor_guerra", "&5Señor de Guerra", 150),
            new PvpRank("soberano_guerra", "&eSoberano de Guerra", 300)
    );

    public PvpColiseumService(AetheriumRanksPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "coliseum-data.yml");
    }

    public void load() {
        reloadEconomy();
        if (!dataFile.exists()) {
            seasonStarted = System.currentTimeMillis();
            save();
            return;
        }
        YamlConfiguration data = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection permanent = data.getConfigurationSection("kills");
        if (permanent != null) for (String id : permanent.getKeys(false)) {
            try { kills.put(UUID.fromString(id), permanent.getInt(id)); } catch (IllegalArgumentException ignored) {}
        }
        ConfigurationSection scores = data.getConfigurationSection("season.scores");
        if (scores != null) for (String id : scores.getKeys(false)) {
            try { seasonScores.put(UUID.fromString(id), scores.getInt(id)); } catch (IllegalArgumentException ignored) {}
        }
        ConfigurationSection pairs = data.getConfigurationSection("anti-farm");
        if (pairs != null) for (String key : pairs.getKeys(false)) {
            List<Long> times = new ArrayList<>();
            for (Object value : pairs.getList(key, List.of())) if (value instanceof Number n) times.add(n.longValue());
            pairKills.put(key, times);
        }
        for (String id : data.getStringList("season.tributed-players")) {
            try { tributedPlayers.add(UUID.fromString(id)); } catch (IllegalArgumentException ignored) {}
        }
        for (Object value : data.getList("season.tribute-items", List.of())) {
            if (value instanceof ItemStack item && !item.getType().isAir()) tributeItems.add(item.clone());
        }
        tributeMoney = data.getDouble("season.tribute-money", 0.0);
        seasonStarted = data.getLong("season.started", System.currentTimeMillis());
        if (seasonStarted <= 0) seasonStarted = System.currentTimeMillis();
        settleExpiredSeason();
    }

    public void reloadEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            economy = null;
            return;
        }
        try {
            var vault = Bukkit.getPluginManager().getPlugin("Vault");
            if (vault == null) { economy = null; return; }
            Class<?> economyClass = Class.forName("net.milkbowl.vault.economy.Economy", true, vault.getClass().getClassLoader());
            @SuppressWarnings({"rawtypes", "unchecked"})
            var registration = Bukkit.getServicesManager().getRegistration((Class) economyClass);
            economy = registration == null ? null : registration.getProvider();
        } catch (ReflectiveOperationException ex) {
            economy = null;
            plugin.getLogger().warning("Vault está presente, pero no se pudo enlazar su proveedor de economía: " + ex.getMessage());
        }
    }

    public void save() {
        YamlConfiguration data = new YamlConfiguration();
        for (var entry : kills.entrySet()) data.set("kills." + entry.getKey(), entry.getValue());
        for (var entry : seasonScores.entrySet()) data.set("season.scores." + entry.getKey(), entry.getValue());
        for (var entry : pairKills.entrySet()) data.set("anti-farm." + entry.getKey(), entry.getValue());
        data.set("season.tributed-players", tributedPlayers.stream().map(UUID::toString).toList());
        data.set("season.tribute-items", tributeItems);
        data.set("season.tribute-money", tributeMoney);
        data.set("season.started", seasonStarted);
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            data.save(dataFile);
        } catch (IOException ex) {
            plugin.getLogger().severe("No se pudo guardar coliseum-data.yml: " + ex.getMessage());
        }
    }

    public boolean isInside(Player player) {
        if (player == null || !plugin.getConfig().getBoolean("coliseum.region.enabled", false)) return false;
        ConfigurationSection region = plugin.getConfig().getConfigurationSection("coliseum.region");
        if (region == null) return false;
        String worldName = region.getString("world", "");
        if (worldName.isBlank() || !player.getWorld().getName().equals(worldName)) return false;
        Location loc = player.getLocation();
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
        String shape = region.getString("shape", "CUBOID");
        if ("CYLINDER".equalsIgnoreCase(shape)) {
            if (!region.contains("cylinder.center-x") || !region.contains("cylinder.center-z")
                    || !region.contains("cylinder.radius") || !region.contains("cylinder.min-y")
                    || !region.contains("cylinder.max-y")) return false;
            double dx = x - region.getInt("cylinder.center-x");
            double dz = z - region.getInt("cylinder.center-z");
            double radius = region.getDouble("cylinder.radius");
            return dx * dx + dz * dz <= radius * radius
                    && y >= region.getInt("cylinder.min-y") && y <= region.getInt("cylinder.max-y");
        }
        if (!region.contains("pos1.x") || !region.contains("pos2.x")) return false;
        String worldOne = region.getString("pos1.world", worldName);
        String worldTwo = region.getString("pos2.world", worldName);
        if (!Objects.equals(worldOne, worldTwo)) return false;
        int minX = Math.min(region.getInt("pos1.x"), region.getInt("pos2.x"));
        int maxX = Math.max(region.getInt("pos1.x"), region.getInt("pos2.x"));
        int minY = Math.min(region.getInt("pos1.y"), region.getInt("pos2.y"));
        int maxY = Math.max(region.getInt("pos1.y"), region.getInt("pos2.y"));
        int minZ = Math.min(region.getInt("pos1.z"), region.getInt("pos2.z"));
        int maxZ = Math.max(region.getInt("pos1.z"), region.getInt("pos2.z"));
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    public String recordKill(Player killer, Player victim) {
        if (killer == null || victim == null || killer.equals(victim)) return "invalid";
        if (!isInside(killer) || !isInside(victim)) return "outside";
        long now = System.currentTimeMillis();
        pairKills.entrySet().removeIf(entry -> {
            entry.getValue().removeIf(time -> now - time >= HOUR || time > now);
            return entry.getValue().isEmpty();
        });
        String key = killer.getUniqueId() + "_" + victim.getUniqueId();
        List<Long> recent = pairKills.computeIfAbsent(key, ignored -> new ArrayList<>());
        recent.removeIf(time -> now - time >= HOUR || time > now);
        if (recent.size() >= 3) {
            save();
            return "farm-blocked";
        }
        recent.add(now);
        int total = kills.merge(killer.getUniqueId(), 1, Integer::sum);
        seasonScores.merge(killer.getUniqueId(), 1, Integer::sum);
        save();
        PvpRank before = rankForKills(total - 1);
        PvpRank after = rankForKills(total);
        if (!before.id().equals(after.id())) {
            killer.sendMessage(AetheriumRanksPlugin.color("&8[&6COLISEO&8] &e¡Has ascendido! Ahora eres &f" + after.name() + "&e."));
            Bukkit.broadcastMessage(AetheriumRanksPlugin.color("&8[&6COLISEO&8] &6✦ &f" + killer.getName()
                    + " &eha alcanzado el rango &f" + after.name() + "&e. ¡La arena reconoce su gloria!"));
        }
        return "counted";
    }

    public int getKills(UUID player) { return kills.getOrDefault(player, 0); }
    public int getSeasonScore(UUID player) { return seasonScores.getOrDefault(player, 0); }
    public PvpRank getRank(UUID player) { return rankForKills(getKills(player)); }
    public List<PvpRank> getRanks() { return RANKS; }
    public PvpRank rankForKills(int count) {
        PvpRank selected = RANKS.get(0);
        for (PvpRank rank : RANKS) if (count >= rank.kills()) selected = rank;
        return selected;
    }

    public boolean hasTributed(UUID player) { return tributedPlayers.contains(player); }
    public boolean canUseMoneyTribute() {
        if (economy == null) return false;
        try { return Boolean.TRUE.equals(economy.getClass().getMethod("isEnabled").invoke(economy)); }
        catch (ReflectiveOperationException ex) { return false; }
    }

    private boolean economyHas(OfflinePlayer player, double amount) {
        try { return Boolean.TRUE.equals(economy.getClass().getMethod("has", OfflinePlayer.class, double.class).invoke(economy, player, amount)); }
        catch (ReflectiveOperationException ex) { return false; }
    }

    private boolean economyWithdraw(OfflinePlayer player, double amount) {
        try {
            Object response = economy.getClass().getMethod("withdrawPlayer", OfflinePlayer.class, double.class).invoke(economy, player, amount);
            return Boolean.TRUE.equals(response.getClass().getMethod("transactionSuccess").invoke(response));
        } catch (ReflectiveOperationException ex) { return false; }
    }

    private void economyDeposit(OfflinePlayer player, double amount) {
        try { economy.getClass().getMethod("depositPlayer", OfflinePlayer.class, double.class).invoke(economy, player, amount); }
        catch (ReflectiveOperationException ex) { plugin.getLogger().severe("No se pudo entregar el tributo monetario: " + ex.getMessage()); }
    }
    public double getTributeMoney() { return tributeMoney; }
    public int getTributeItemCount() { return tributeItems.stream().mapToInt(ItemStack::getAmount).sum(); }
    public long getSeasonEndsAt() { return seasonStarted + DAY; }
    public long getSeasonRemaining() { return Math.max(0L, getSeasonEndsAt() - System.currentTimeMillis()); }

    public boolean depositItem(Player player, ItemStack item) {
        settleExpiredSeason();
        if (hasTributed(player.getUniqueId()) || item == null || item.getType().isAir()) return false;
        ItemStack stored = item.clone();
        stored.setAmount(item.getAmount());
        tributeItems.add(stored);
        tributedPlayers.add(player.getUniqueId());
        save();
        return true;
    }

    public boolean depositMoney(Player player, double amount) {
        settleExpiredSeason();
        if (!canUseMoneyTribute() || hasTributed(player.getUniqueId()) || amount <= 0
                || !Double.isFinite(amount) || !economyHas(player, amount)) return false;
        if (!economyWithdraw(player, amount)) return false;
        tributeMoney += amount;
        tributedPlayers.add(player.getUniqueId());
        save();
        return true;
    }

    public Map<UUID, Integer> getLeaderboard() {
        Map<UUID, Integer> sorted = new LinkedHashMap<>();
        seasonScores.entrySet().stream()
                .sorted(Map.Entry.<UUID, Integer>comparingByValue().reversed()
                        .thenComparing(e -> e.getKey().toString()))
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    public void settleExpiredSeason() {
        if (System.currentTimeMillis() < seasonStarted + DAY) return;
        if (!seasonScores.isEmpty() && (!tributeItems.isEmpty() || tributeMoney > 0)) {
            distributePrize();
            tributeItems.clear();
            if (tributeMoney == 0 || canUseMoneyTribute()) tributeMoney = 0;
        }
        // Si nadie obtuvo puntos, el premio permanece en custodia y pasa a la siguiente jornada.
        // Si Vault no está disponible al cierre, el dinero también permanece protegido.
        seasonScores.clear();
        tributedPlayers.clear();
        seasonStarted = System.currentTimeMillis();
        save();
        Bukkit.broadcastMessage(AetheriumRanksPlugin.color("&8[&6COLISEO&8] &eUna nueva competición de tributos de 24 horas ha comenzado."));
    }

    private void distributePrize() {
        int best = seasonScores.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        List<UUID> winners = seasonScores.entrySet().stream().filter(e -> e.getValue() == best).map(Map.Entry::getKey).toList();
        if (winners.isEmpty() || best <= 0) return;
        int index = 0;
        for (ItemStack item : tributeItems) {
            ItemStack remaining = item.clone();
            while (remaining.getAmount() > 0) {
                int amount = Math.min(remaining.getAmount(), remaining.getMaxStackSize());
                ItemStack stack = remaining.clone();
                stack.setAmount(amount);
                UUID winnerId = winners.get(index++ % winners.size());
                giveOrStore(winnerId, stack);
                remaining.setAmount(remaining.getAmount() - amount);
            }
        }
        if (tributeMoney > 0 && canUseMoneyTribute()) {
            double share = tributeMoney / winners.size();
            for (UUID winner : winners) {
                OfflinePlayer offline = Bukkit.getOfflinePlayer(winner);
                economyDeposit(offline, share);
            }
            tributeMoney = 0;
        }
        String names = String.join(", ", winners.stream().map(id -> {
            OfflinePlayer p = Bukkit.getOfflinePlayer(id);
            return p.getName() == null ? id.toString().substring(0, 8) : p.getName();
        }).toList());
        Bukkit.broadcastMessage(AetheriumRanksPlugin.color("&8[&6COLISEO&8] &6✦ VEREDICTO DE LAS DEIDADES ✦"));
        Bukkit.broadcastMessage(AetheriumRanksPlugin.color("&eCampeón(es): &f" + names + " &7| Puntuación: &f" + best));
        Bukkit.broadcastMessage(AetheriumRanksPlugin.color("&eLas deidades han entregado los tributos custodiados a los vencedores."));
    }

    private void giveOrStore(UUID playerId, ItemStack item) {
        Player online = Bukkit.getPlayer(playerId);
        if (online != null) {
            Map<Integer, ItemStack> overflow = online.getInventory().addItem(item);
            for (ItemStack left : overflow.values()) online.getWorld().dropItemNaturally(online.getLocation(), left);
            return;
        }
        YamlConfiguration pending = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "coliseum-pending.yml"));
        List<ItemStack> list = new ArrayList<>(pending.getList("items." + playerId, List.of()).stream()
                .filter(ItemStack.class::isInstance).map(ItemStack.class::cast).toList());
        list.add(item);
        pending.set("items." + playerId, list);
        savePending(pending);
    }

    public void claimPending(Player player) {
        File file = new File(plugin.getDataFolder(), "coliseum-pending.yml");
        YamlConfiguration pending = YamlConfiguration.loadConfiguration(file);
        List<?> raw = pending.getList("items." + player.getUniqueId(), List.of());
        for (Object value : raw) if (value instanceof ItemStack item) {
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
            for (ItemStack left : overflow.values()) player.getWorld().dropItemNaturally(player.getLocation(), left);
        }
        pending.set("items." + player.getUniqueId(), null);
        savePending(pending);
    }

    private void savePending(YamlConfiguration pending) {
        try { pending.save(new File(plugin.getDataFolder(), "coliseum-pending.yml")); }
        catch (IOException ex) { plugin.getLogger().severe("No se pudieron guardar premios pendientes: " + ex.getMessage()); }
    }

    public boolean setRegionCorner(String corner, Location location) {
        if (!corner.equalsIgnoreCase("pos1") && !corner.equalsIgnoreCase("pos2")) return false;
        String path = "coliseum.region." + corner;
        plugin.getConfig().set("coliseum.region.shape", "CUBOID");
        plugin.getConfig().set(path + ".world", location.getWorld().getName());
        plugin.getConfig().set("coliseum.region.world", location.getWorld().getName());
        plugin.getConfig().set(path + ".x", location.getBlockX());
        plugin.getConfig().set(path + ".y", location.getBlockY());
        plugin.getConfig().set(path + ".z", location.getBlockZ());
        plugin.getConfig().set("coliseum.region.enabled", false);
        plugin.saveConfig();
        return true;
    }

    public boolean setCylinder(Location center, int radius, int height, String direction) {
        if (center == null || center.getWorld() == null || radius < 1 || radius > 500 || height < 1 || height > 384) return false;
        int baseY = center.getBlockY();
        int minY;
        int maxY;
        switch (direction.toLowerCase(Locale.ROOT)) {
            case "abajo" -> { minY = baseY - height + 1; maxY = baseY; }
            case "centrado" -> { minY = baseY - (height - 1) / 2; maxY = minY + height - 1; }
            default -> { minY = baseY; maxY = baseY + height - 1; }
        }
        minY = Math.max(center.getWorld().getMinHeight(), minY);
        maxY = Math.min(center.getWorld().getMaxHeight() - 1, maxY);
        if (minY > maxY) return false;
        plugin.getConfig().set("coliseum.region.enabled", false);
        plugin.getConfig().set("coliseum.region.shape", "CYLINDER");
        plugin.getConfig().set("coliseum.region.world", center.getWorld().getName());
        plugin.getConfig().set("coliseum.region.cylinder.center-x", center.getBlockX());
        plugin.getConfig().set("coliseum.region.cylinder.center-z", center.getBlockZ());
        plugin.getConfig().set("coliseum.region.cylinder.radius", radius);
        plugin.getConfig().set("coliseum.region.cylinder.min-y", minY);
        plugin.getConfig().set("coliseum.region.cylinder.max-y", maxY);
        plugin.saveConfig();
        return true;
    }

    public boolean enableRegion() {
        ConfigurationSection region = plugin.getConfig().getConfigurationSection("coliseum.region");
        if (region == null) return false;
        String shape = region.getString("shape", "CUBOID");
        boolean valid;
        if ("CYLINDER".equalsIgnoreCase(shape)) {
            valid = region.contains("cylinder.center-x") && region.contains("cylinder.center-z")
                    && region.contains("cylinder.radius") && region.getInt("cylinder.radius") >= 1
                    && region.contains("cylinder.min-y") && region.contains("cylinder.max-y")
                    && region.getInt("cylinder.min-y") <= region.getInt("cylinder.max-y")
                    && !region.getString("world", "").isBlank();
        } else {
            valid = region.contains("pos1.x") && region.contains("pos2.x")
                    && Objects.equals(region.getString("pos1.world"), region.getString("pos2.world"));
        }
        if (!valid) return false;
        plugin.getConfig().set("coliseum.region.enabled", true);
        plugin.saveConfig();
        return true;
    }

    public void showProfile(Player player) {
        int total = getKills(player.getUniqueId());
        PvpRank rank = getRank(player.getUniqueId());
        player.sendMessage(AetheriumRanksPlugin.color("&8&m---------------- &6&lCOLOSSEO &8&m----------------"));
        player.sendMessage(AetheriumRanksPlugin.color("&eRango: &f" + rank.name()));
        player.sendMessage(AetheriumRanksPlugin.color("&eEliminaciones válidas históricas: &f" + total));
        player.sendMessage(AetheriumRanksPlugin.color("&eProgreso al siguiente rango: &f" + progressText(total)));
        player.sendMessage(AetheriumRanksPlugin.color("&ePuntos de competición actual: &f" + getSeasonScore(player.getUniqueId())));
        player.sendMessage(AetheriumRanksPlugin.color("&eTributo entregado: &f" + (hasTributed(player.getUniqueId()) ? "Sí" : "No")));
    }

    private String progressText(int total) {
        PvpRank current = rankForKills(total);
        int index = RANKS.indexOf(current);
        if (index >= RANKS.size() - 1) return "Rango máximo alcanzado";
        PvpRank next = RANKS.get(index + 1);
        return Math.max(0, next.kills() - total) + " eliminaciones para " + next.name();
    }

    public void showTop(Player viewer) {
        viewer.sendMessage(AetheriumRanksPlugin.color("&8&m---------------- &6&lCLASIFICACIÓN DEL COLISEO &8&m----------------"));
        int position = 1;
        for (var entry : getLeaderboard().entrySet()) {
            OfflinePlayer p = Bukkit.getOfflinePlayer(entry.getKey());
            viewer.sendMessage(AetheriumRanksPlugin.color("&e#" + position++ + " &f"
                    + (p.getName() == null ? "Desconocido" : p.getName()) + " &7- &6" + entry.getValue() + " eliminaciones"));
            if (position > 10) break;
        }
        viewer.sendMessage(AetheriumRanksPlugin.color("&7Tiempo restante: &f" + formatTime(getSeasonRemaining())));
        viewer.sendMessage(AetheriumRanksPlugin.color("&7Tributos: &f" + getTributeItemCount() + " objetos &7+ &6" + String.format(Locale.US, "%.2f", tributeMoney)));
    }

    public static String formatTime(long millis) {
        long seconds = Math.max(0, millis / 1000);
        return String.format(Locale.US, "%02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60);
    }
}
