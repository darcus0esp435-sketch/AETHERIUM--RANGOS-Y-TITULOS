package com.aetherium.rangos;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public final class GuildCommand implements CommandExecutor, TabCompleter {
    private final AetheriumRanksPlugin plugin;
    private final GuildService guilds;
    public GuildCommand(AetheriumRanksPlugin plugin, GuildService guilds) { this.plugin = plugin; this.guilds = guilds; }
    private String c(String s) { return AetheriumRanksPlugin.color("&8[&5Gremios&8] &f" + s); }
    private Player player(CommandSender sender) {
        if (sender instanceof Player p) return p;
        sender.sendMessage(c("&cEste comando requiere un jugador."));
        return null;
    }
    private Player online(CommandSender sender, String name) {
        Player p = Bukkit.getPlayerExact(name);
        if (p == null) sender.sendMessage(c("&cEse jugador debe estar conectado."));
        return p;
    }
    private void broadcast(GuildService.Guild guild, String message) {
        for (UUID id : guild.members().keySet()) {
            Player p = Bukkit.getPlayer(id);
            if (p != null) p.sendMessage(c(message));
        }
    }
    private void help(CommandSender s) {
        s.sendMessage(c("&6Comandos:"));
        s.sendMessage(c("&e/gremio crear <nombre> &7| crear tu gremio"));
        s.sendMessage(c("&e/gremio invitar <jugador> &7| invitar a alguien"));
        s.sendMessage(c("&e/gremio aceptar &7| aceptar invitacion (2 minutos)"));
        s.sendMessage(c("&e/gremio rechazar &7| rechazar invitacion"));
        s.sendMessage(c("&e/gremio info [nombre] &7| ver informacion"));
        s.sendMessage(c("&e/gremio miembros &7| ver integrantes y rangos"));
        s.sendMessage(c("&e/gremio ascender/degradar <jugador> &7| cambiar un nivel"));
        s.sendMessage(c("&e/gremio expulsar <jugador> &7| retirar un integrante"));
        s.sendMessage(c("&e/gremio transferir <jugador> &7| transferir liderazgo"));
        s.sendMessage(c("&e/gremio salir | disolver &7| abandonar o cerrar el gremio"));
    }
    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("ayuda")) { help(sender); return true; }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("crear")) {
            Player p = player(sender); if (p == null) return true;
            if (args.length < 2) { sender.sendMessage(c("&eUso: /gremio crear <nombre> (3-16 caracteres, sin espacios)")); return true; }
            if (!guilds.create(p.getUniqueId(), args[1])) sender.sendMessage(c("&cNo se pudo crear. Ya perteneces a un gremio, el nombre existe o no cumple 3-16 caracteres."));
            else sender.sendMessage(c("&aHas fundado el gremio &6" + args[1] + "&a. Tu rango es Maestro de Gremio."));
            return true;
        }
        if (sub.equals("aceptar") || sub.equals("rechazar")) {
            Player p = player(sender); if (p == null) return true;
            boolean ok = sub.equals("aceptar") ? guilds.accept(p.getUniqueId()) : guilds.decline(p.getUniqueId());
            sender.sendMessage(c(ok ? (sub.equals("aceptar") ? "&aTe has unido como Aspirante." : "&eInvitacion rechazada.") : "&cNo tienes una invitacion valida o el gremio esta lleno."));
            return true;
        }
        if (sub.equals("info")) {
            GuildService.Guild g = args.length > 1 ? guilds.byName(args[1]) : (sender instanceof Player p ? guilds.of(p.getUniqueId()) : null);
            if (g == null) { sender.sendMessage(c("&cNo se encontro ese gremio o no perteneces a uno.")); return true; }
            sender.sendMessage(c("&6" + g.name() + " &7- &f" + g.members().size() + "/30 integrantes"));
            sender.sendMessage(c("&7Maestro: &f" + Bukkit.getOfflinePlayer(g.owner()).getName()));
            sender.sendMessage(c("&7Lema: &fUnidos por un mismo legado."));
            return true;
        }
        if (sub.equals("miembros")) {
            Player p = player(sender); if (p == null) return true;
            GuildService.Guild g = guilds.of(p.getUniqueId());
            if (g == null) { sender.sendMessage(c("&cNo perteneces a un gremio.")); return true; }
            sender.sendMessage(c("&6Integrantes de " + g.name() + ":"));
            for (var e : g.members().entrySet()) sender.sendMessage(c("&7- &f" + Optional.ofNullable(Bukkit.getOfflinePlayer(e.getKey()).getName()).orElse(e.getKey().toString().substring(0, 8)) + " &8| &d" + e.getValue().display() + " &7- " + e.getValue().epithet()));
            return true;
        }
        if (sub.equals("salir")) {
            Player p = player(sender); if (p == null) return true;
            if (!guilds.leave(p.getUniqueId())) sender.sendMessage(c("&cNo puedes salir: no perteneces a un gremio o eres el Maestro. Transfiere el liderazgo o disuelve el gremio."));
            else sender.sendMessage(c("&eHas abandonado tu gremio."));
            return true;
        }
        if (sub.equals("disolver")) {
            Player p = player(sender); if (p == null) return true;
            GuildService.Guild g = guilds.of(p.getUniqueId());
            if (g == null || !guilds.disband(p.getUniqueId())) sender.sendMessage(c("&cSolo el Maestro puede disolver su gremio."));
            else sender.sendMessage(c("&cEl gremio ha sido disuelto."));
            return true;
        }
        if (sub.equals("invitar") || sub.equals("expulsar") || sub.equals("ascender") || sub.equals("degradar") || sub.equals("transferir")) {
            Player actor = player(sender); if (actor == null) return true;
            if (args.length < 2) { sender.sendMessage(c("&eUso: /gremio " + sub + " <jugador>")); return true; }
            Player target = online(sender, args[1]); if (target == null) return true;
            UUID a = actor.getUniqueId(), t = target.getUniqueId();
            switch (sub) {
                case "invitar" -> {
                    if (!guilds.invite(a, t)) { sender.sendMessage(c("&cNo puedes invitar: necesitas ser Maestro/Submaestro, el jugador ya pertenece a un gremio o no es valido.")); return true; }
                    sender.sendMessage(c("&aInvitacion enviada a &f" + target.getName() + "&a. Expira en 2 minutos."));
                    target.sendMessage(c("&eHas sido invitado al gremio. Usa &f/gremio aceptar &eo &f/gremio rechazar&e."));
                }
                case "expulsar" -> {
                    GuildService.Guild g = guilds.of(a);
                    if (!guilds.kick(a, t)) { sender.sendMessage(c("&cNo tienes autoridad para expulsar a ese integrante.")); return true; }
                    sender.sendMessage(c("&eHas expulsado a &f" + target.getName() + "&e."));
                    target.sendMessage(c("&cHas sido expulsado del gremio &f" + (g == null ? "" : g.name()) + "&c."));
                    if (g != null) broadcast(g, "&e" + target.getName() + " ya no forma parte del gremio.");
                }
                case "ascender", "degradar" -> {
                    GuildService.Guild g = guilds.of(a);
                    if (!guilds.changeRole(a, t, sub.equals("ascender"))) { sender.sendMessage(c("&cNo puedes cambiar ese rango. Solo Maestro/Submaestro pueden gestionar rangos inferiores.")); return true; }
                    GuildService.Role role = g.role(t);
                    broadcast(g, "&f" + target.getName() + " &aha sido " + (sub.equals("ascender") ? "ascendido" : "degradado") + " a &d" + role.display() + "&a.");
                }
                case "transferir" -> {
                    GuildService.Guild g = guilds.of(a);
                    if (g == null || !guilds.transfer(a, t)) { sender.sendMessage(c("&cSolo el Maestro puede transferir el liderazgo a un integrante del mismo gremio.")); return true; }
                    broadcast(g, "&6" + target.getName() + " &aes ahora el Maestro de Gremio. El liderazgo ha sido transferido.");
                }
            }
            return true;
        }
        sender.sendMessage(c("&cSubcomando desconocido. Usa /gremio ayuda."));
        return true;
    }
    @Override public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return filter(List.of("crear","invitar","aceptar","rechazar","info","miembros","ascender","degradar","expulsar","transferir","salir","disolver","ayuda"), args[0]);
        if (args.length == 2 && List.of("invitar","ascender","degradar","expulsar","transferir").contains(args[0].toLowerCase(Locale.ROOT)))
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()), args[1]);
        return List.of();
    }
    private List<String> filter(List<String> values, String input) { return values.stream().filter(v -> v.toLowerCase(Locale.ROOT).startsWith(input.toLowerCase(Locale.ROOT))).toList(); }
}
