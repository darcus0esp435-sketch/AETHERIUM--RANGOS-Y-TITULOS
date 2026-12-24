package com.aetherium.rangos;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public final class OrderCommands implements CommandExecutor, TabCompleter {
    private final AetheriumRanksPlugin plugin;
    private final TeamOrderService service;

    public OrderCommands(AetheriumRanksPlugin plugin, TeamOrderService service) {
        this.plugin = plugin;
        this.service = service;
    }

    private String c(String text) { return AetheriumRanksPlugin.color(text); }
    private String reason(String[] args, int start) { return String.join(" ", Arrays.copyOfRange(args, start, args.length)).trim(); }
    private void privateLog(CommandSender sender, String action, String player, String reason) {
        sender.sendMessage(c("&8[&5AETHERIUM&8] &7Registro privado: &f" + action + " &7a &f" + player + "&7. Motivo: &f" + reason));
    }
    private void broadcast(String... lines) {
        for (String line : lines) Bukkit.broadcastMessage(c(line));
    }
    private OfflinePlayer target(CommandSender sender, String name) {
        OfflinePlayer p = Bukkit.getOfflinePlayer(name);
        if (!p.hasPlayedBefore() && !p.isOnline()) sender.sendMessage(c("&cNo se encontró ese jugador."));
        return p.hasPlayedBefore() || p.isOnline() ? p : null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("aetherium.orden.admin")) {
            sender.sendMessage(c("&cNo tienes permiso para administrar la jerarquía."));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(c("&e/ordenadmin <ascender|degradar|expulsar|advertir|suspender|ver|lista>"));
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("lista")) {
            sender.sendMessage(c("&6Jerarquía del equipo de AETHERIUM:"));
            for (var rank : service.all()) sender.sendMessage(c("&8- &f" + rank.name() + " &7— " + rank.epithet() + " &8(" + rank.id() + ")"));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(c("&eUso: /ordenadmin " + action + " <jugador> ..."));
            return true;
        }
        OfflinePlayer target = target(sender, args[1]);
        if (target == null) return true;
        String playerName = target.getName() == null ? args[1] : target.getName();
        TeamOrderService.TeamRank current = service.get(target.getUniqueId());

        if (action.equals("ver")) {
            sender.sendMessage(c("&6" + playerName + ": " + (current == null ? "&7Sin rango de equipo." : "&f" + current.name() + " &7— " + current.epithet())));
            return true;
        }
        if (action.equals("ascender") || action.equals("degradar")) {
            if (args.length < 3) {
                sender.sendMessage(c("&e/ordenadmin " + action + " <jugador> <rango>"));
                return true;
            }
            TeamOrderService.TeamRank next = service.get(args[2]);
            if (next == null) { sender.sendMessage(c("&cRango desconocido. Usa /ordenadmin lista.")); return true; }
            if (current != null && (action.equals("ascender") ? next.level() <= current.level() : next.level() >= current.level())) {
                sender.sendMessage(c("&cEl nuevo rango no corresponde a un " + action + "."));
                return true;
            }
            if (action.equals("degradar") && args.length < 4) {
                sender.sendMessage(c("&eIncluye el motivo: /ordenadmin degradar <jugador> <rango> <motivo>"));
                return true;
            }
            String why = action.equals("degradar") ? reason(args, 3) : "Ascenso reconocido por Aevian, El Arquitecto";
            String oldName = current == null ? "Sin rango" : current.name();
            service.assign(target.getUniqueId(), next.id());
            service.log(action, target.getUniqueId(), playerName, sender.getName(), why, oldName, next.name());
            if (action.equals("ascender")) {
                broadcast("&5✦━━━━━━━━━━━━━━━━━━━━✦", "&d✧ UNA NUEVA ELEVACIÓN EN AETHERIUM ✧",
                        "&fLos cielos han sido testigos de una nueva elevación.",
                        "&7Por voluntad de &dAevian, El Arquitecto&7, &f" + playerName + " &7ha recibido una nueva posición.",
                        "&f" + oldName + " &8→ &d" + next.name(),
                        "&7Que sus actos estén a la altura de la distinción recibida.",
                        "&5El Arquitecto ha hablado.", "&5✦━━━━━━━━━━━━━━━━━━━━✦");
            } else {
                broadcast("&8✦━━━━━━━━━━━━━━━━━━━━✦", "&e✧ RETROCESO EN LA JERARQUÍA ✧",
                        "&fLa posición de " + playerName + " ha sido reconsiderada.",
                        "&f" + oldName + " &8→ &e" + next.name(),
                        "&7Sus responsabilidades serán ajustadas a su nueva posición.",
                        "&7La confianza se construye con actos.", "&8✦━━━━━━━━━━━━━━━━━━━━✦");
            }
            privateLog(sender, action, playerName, why);
            if (target.isOnline()) target.getPlayer().sendMessage(c(action.equals("ascender")
                    ? "&dHas sido elevado al rango &f" + next.name() + "&d."
                    : "&eTu rango ha cambiado a &f" + next.name() + "&e. Motivo: " + why));
            return true;
        }
        if (action.equals("advertir") || action.equals("suspender") || action.equals("expulsar")) {
            if (args.length < 3) {
                sender.sendMessage(c("&e/ordenadmin " + action + " <jugador> <motivo>"));
                return true;
            }
            String why = reason(args, 2);
            if (action.equals("advertir")) {
                service.log(action, target.getUniqueId(), playerName, sender.getName(), why, current == null ? "" : current.name(), current == null ? "" : current.name());
                privateLog(sender, action, playerName, why);
                if (target.isOnline()) target.getPlayer().sendMessage(c("&e✧ ADVERTENCIA DEL ARQUITECTO ✧\n&7Se ha registrado una falta: &f" + why + "\n&7Se te concede la oportunidad de corregir tu conducta."));
                return true;
            }
            if (current == null) { sender.sendMessage(c("&cEse jugador no tiene un rango de equipo asignado.")); return true; }
            if (action.equals("suspender")) {
                service.log(action, target.getUniqueId(), playerName, sender.getName(), why, current.name(), current.name() + " (suspendido)");
                privateLog(sender, action, playerName, why);
                if (target.isOnline()) target.getPlayer().sendMessage(c("&cTus funciones del equipo han sido suspendidas temporalmente. Motivo: " + why));
                sender.sendMessage(c("&eSuspensión registrada. IMPORTANTE: retira manualmente los permisos operativos mientras dure."));
                return true;
            }
            service.remove(target.getUniqueId());
            service.log("expulsion", target.getUniqueId(), playerName, sender.getName(), why, current.name(), "Expulsado");
            broadcast("&4✦━━━━━━━━━━━━━━━━━━━━✦", "&c✧ REVOCACIÓN DEL MANDATO ✧",
                    "&fEl nombre de " + playerName + " ha sido retirado de la jerarquía de AETHERIUM.",
                    "&cRango revocado: &f" + current.name(),
                    "&7Sus responsabilidades y privilegios como integrante del equipo quedan revocados.",
                    "&7Ningún título está por encima de la integridad de quienes habitan estos mundos.",
                    "&4El Arquitecto ha dictado su decisión.", "&4✦━━━━━━━━━━━━━━━━━━━━✦");
            privateLog(sender, action, playerName, why);
            if (target.isOnline()) target.getPlayer().sendMessage(c("&cTu pertenencia al equipo de AETHERIUM ha sido revocada."));
            return true;
        }
        sender.sendMessage(c("&e/ordenadmin <ascender|degradar|expulsar|advertir|suspender|ver|lista>"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return filter(List.of("ascender", "degradar", "expulsar", "advertir", "suspender", "ver", "lista"), args[0]);
        if (args.length == 2 && !args[0].equalsIgnoreCase("lista")) return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()), args[1]);
        if (args.length == 3 && List.of("ascender", "degradar").contains(args[0].toLowerCase(Locale.ROOT))) return filter(service.all().stream().map(TeamOrderService.TeamRank::id).collect(Collectors.toList()), args[2]);
        return Collections.emptyList();
    }
    private List<String> filter(List<String> values, String input) {
        return values.stream().filter(v -> v.toLowerCase(Locale.ROOT).startsWith(input.toLowerCase(Locale.ROOT))).toList();
    }
}
