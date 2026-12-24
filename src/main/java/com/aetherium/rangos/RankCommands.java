package com.aetherium.rangos;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class RankCommands implements CommandExecutor, TabCompleter {
    private final AetheriumRanksPlugin plugin;
    private final RankService ranks;

    public RankCommands(AetheriumRanksPlugin plugin, RankService ranks) {
        this.plugin = plugin;
        this.ranks = ranks;
    }

    private String msg(String key) {
        return AetheriumRanksPlugin.color(plugin.getConfig().getString("messages." + key, "&c" + key));
    }

    private void showRank(CommandSender sender, Player target) {
        RankDefinition rank = ranks.getRank(target);
        if (rank == null) {
            sender.sendMessage(msg("no-rank"));
            return;
        }
        sender.sendMessage(AetheriumRanksPlugin.color("&8&m------------------------------"));
        sender.sendMessage(AetheriumRanksPlugin.color(rank.displayName() + " &8- " + rank.epithet()));
        for (String line : rank.lore()) sender.sendMessage(AetheriumRanksPlugin.color(line));
        sender.sendMessage(AetheriumRanksPlugin.color("&8&m------------------------------"));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("rangos")) {
            if (!sender.hasPermission("aetherium.rangos.view")) {
                sender.sendMessage(msg("no-permission"));
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("ver")) {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("&cUsa /rangos ver <jugador> desde consola.");
                    return true;
                }
                showRank(sender, player);
                return true;
            }
            if (args[0].equalsIgnoreCase("lista")) {
                sender.sendMessage(AetheriumRanksPlugin.color("&6Rangos honorificos de AETHERIUM:"));
                for (RankDefinition rank : ranks.getRanks()) {
                    sender.sendMessage(AetheriumRanksPlugin.color(" &8- " + rank.displayName() + " &7(" + rank.id() + ")"));
                }
                return true;
            }
            sender.sendMessage(AetheriumRanksPlugin.color("&eUso: /rangos [ver|lista]"));
            return true;
        }

        if (!sender.hasPermission("aetherium.rangos.admin")) {
            sender.sendMessage(msg("no-permission"));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(AetheriumRanksPlugin.color("&e/rangoadmin <dar|quitar|ver|lista>"));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "dar" -> {
                if (args.length < 3) {
                    sender.sendMessage(AetheriumRanksPlugin.color("&e/rangoadmin dar <jugador> <id-rango>"));
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if (!target.hasPlayedBefore() && !target.isOnline()) {
                    sender.sendMessage(msg("player-not-found"));
                    return true;
                }
                if (!ranks.assign(target.getUniqueId(), args[2])) {
                    sender.sendMessage(msg("invalid-rank"));
                    return true;
                }
                RankDefinition rank = ranks.getRank(args[2]);
                sender.sendMessage(AetheriumRanksPlugin.color("&aRango concedido a &f" + args[1] + "&a: " + rank.displayName()));
                if (target.isOnline()) {
                    Player online = target.getPlayer();
                    ranks.refreshPlayer(online);
                    online.sendMessage(msg("assigned").replace("%rank%", AetheriumRanksPlugin.color(rank.displayName())));
                }
            }
            case "quitar" -> {
                if (args.length < 2) {
                    sender.sendMessage(AetheriumRanksPlugin.color("&e/rangoadmin quitar <jugador>"));
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if (!ranks.remove(target.getUniqueId())) {
                    sender.sendMessage(msg("no-rank"));
                    return true;
                }
                if (target.isOnline()) {
                    ranks.refreshPlayer(target.getPlayer());
                    target.getPlayer().sendMessage(msg("removed"));
                }
                sender.sendMessage(AetheriumRanksPlugin.color("&eTitulo retirado de &f" + args[1]));
            }
            case "ver" -> {
                if (args.length < 2) {
                    sender.sendMessage(AetheriumRanksPlugin.color("&e/rangoadmin ver <jugador>"));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage(msg("player-not-found"));
                    return true;
                }
                showRank(sender, target);
            }
            case "lista" -> {
                sender.sendMessage(AetheriumRanksPlugin.color("&6Rangos honorificos de AETHERIUM:"));
                for (RankDefinition rank : ranks.getRanks()) {
                    sender.sendMessage(AetheriumRanksPlugin.color(" &8- " + rank.displayName() + " &7(" + rank.id() + ")"));
                }
            }
            default -> sender.sendMessage(AetheriumRanksPlugin.color("&e/rangoadmin <dar|quitar|ver|lista>"));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("rangoadmin")) {
            if (args.length == 1) return filter(List.of("dar", "quitar", "ver", "lista"), args[0]);
            if (args.length == 2 && List.of("dar", "quitar", "ver").contains(args[0].toLowerCase(Locale.ROOT))) {
                return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()), args[1]);
            }
            if (args.length == 3 && args[0].equalsIgnoreCase("dar")) {
                return filter(ranks.getRanks().stream().map(RankDefinition::id).collect(Collectors.toList()), args[2]);
            }
        } else if (args.length == 1) {
            return filter(List.of("ver", "lista"), args[0]);
        }
        return new ArrayList<>();
    }

    private List<String> filter(List<String> values, String input) {
        return values.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(input.toLowerCase(Locale.ROOT))).toList();
    }
}
