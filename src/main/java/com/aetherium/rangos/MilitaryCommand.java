package com.aetherium.rangos;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public final class MilitaryCommand implements CommandExecutor, TabCompleter {
    private final MilitaryService military;

    public MilitaryCommand(MilitaryService military) { this.military = military; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("militaradmin")) {
            if (!sender.hasPermission("aetherium.military.admin")) {
                sender.sendMessage(AetheriumRanksPlugin.color("&cNo tienes permiso."));
                return true;
            }
            if (args.length == 0) { help(sender); return true; }
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "asignar" -> {
                    if (args.length < 4) {
                        sender.sendMessage(AetheriumRanksPlugin.color("&eUso: /militaradmin asignar <jugador> <guardia_real|fuerzas_imperiales> <id-rango>"));
                        return true;
                    }
                    Player target = Bukkit.getPlayerExact(args[1]);
                    if (target == null) {
                        sender.sendMessage(AetheriumRanksPlugin.color("&cEl jugador debe estar conectado para recibir una asignación."));
                        return true;
                    }
                    MilitaryService.Branch branch = MilitaryService.Branch.fromId(args[2]);
                    MilitaryService.Rank rank = branch == null ? null : branch.rank(args[3]);
                    if (branch == null || rank == null) {
                        sender.sendMessage(AetheriumRanksPlugin.color("&cRama o rango inválido. Usa /militaradmin lista."));
                        return true;
                    }
                    military.assign(target, branch, rank);
                    sender.sendMessage(AetheriumRanksPlugin.color("&aAsignaste a &f" + target.getName() + " &ael rango &6" + rank.displayName() + "&a."));
                }
                case "quitar" -> {
                    if (args.length < 2) { sender.sendMessage("&eUso: /militaradmin quitar <jugador>"); return true; }
                    OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                    if (!military.remove(target.getUniqueId())) sender.sendMessage(AetheriumRanksPlugin.color("&cEse jugador no tiene una asignación militar."));
                    else {
                        if (target.isOnline()) target.getPlayer().sendMessage(AetheriumRanksPlugin.color("&cTu rango militar ha sido retirado."));
                        sender.sendMessage(AetheriumRanksPlugin.color("&eAsignación militar retirada de &f" + args[1] + "&e."));
                    }
                }
                case "lista" -> list(sender);
                default -> help(sender);
            }
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("perfil")) {
            Player target;
            if (args.length >= 2 && sender.hasPermission("aetherium.military.admin")) target = Bukkit.getPlayerExact(args[1]);
            else target = sender instanceof Player p ? p : null;
            if (target == null) { sender.sendMessage(AetheriumRanksPlugin.color("&cJugador no disponible o especifica uno conectado como administrador.")); return true; }
            MilitaryService.Branch branch = military.getBranch(target.getUniqueId());
            MilitaryService.Rank rank = military.getRank(target.getUniqueId());
            if (branch == null || rank == null) {
                sender.sendMessage(AetheriumRanksPlugin.color("&7" + target.getName() + " no pertenece actualmente a una rama militar."));
            } else {
                sender.sendMessage(AetheriumRanksPlugin.color("&8&m--------------------------------"));
                sender.sendMessage(AetheriumRanksPlugin.color("&6&lPERFIL MILITAR DE " + target.getName()));
                sender.sendMessage(AetheriumRanksPlugin.color("&7Rama: &f" + branch.displayName()));
                sender.sendMessage(AetheriumRanksPlugin.color("&7Rango: &6" + rank.displayName()));
                sender.sendMessage(AetheriumRanksPlugin.color("&8&m--------------------------------"));
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("lista")) { list(sender); return true; }
        sender.sendMessage(AetheriumRanksPlugin.color("&eUsa /militar [perfil|lista]."));
        return true;
    }

    private void list(CommandSender sender) {
        for (MilitaryService.Branch branch : military.branches()) {
            sender.sendMessage(AetheriumRanksPlugin.color("&6" + branch.displayName() + " &7(" + branch.id() + ")"));
            for (MilitaryService.Rank rank : branch.ranks()) {
                sender.sendMessage(AetheriumRanksPlugin.color("&8- &f" + rank.displayName() + " &7(" + rank.id() + ")"));
            }
        }
    }
    private void help(CommandSender sender) {
        sender.sendMessage(AetheriumRanksPlugin.color("&6&lAETHERIUM - Administración Militar"));
        sender.sendMessage(AetheriumRanksPlugin.color("&e/militaradmin asignar <jugador> <rama> <rango>"));
        sender.sendMessage(AetheriumRanksPlugin.color("&e/militaradmin quitar <jugador>"));
        sender.sendMessage(AetheriumRanksPlugin.color("&e/militaradmin lista"));
    }
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("militaradmin")) {
            if (args.length == 1) return filter(List.of("asignar", "quitar", "lista"), args[0]);
            if (args.length == 2 && List.of("asignar", "quitar").contains(args[0].toLowerCase(Locale.ROOT)))
                return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
            if (args.length == 3 && args[0].equalsIgnoreCase("asignar"))
                return filter(military.branches().stream().map(MilitaryService.Branch::id).toList(), args[2]);
            if (args.length == 4 && args[0].equalsIgnoreCase("asignar")) {
                MilitaryService.Branch branch = MilitaryService.Branch.fromId(args[2]);
                if (branch != null) return filter(branch.ranks().stream().map(MilitaryService.Rank::id).toList(), args[3]);
            }
        } else if (args.length == 1) return filter(List.of("perfil", "lista"), args[0]);
        return List.of();
    }
    private List<String> filter(List<String> values, String input) {
        return values.stream().filter(v -> v.toLowerCase(Locale.ROOT).startsWith(input.toLowerCase(Locale.ROOT))).collect(Collectors.toList());
    }
}
