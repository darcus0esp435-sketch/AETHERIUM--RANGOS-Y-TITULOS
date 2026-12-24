package com.aetherium.rangos;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AnnouncementCommand implements CommandExecutor, TabCompleter {
    private final AnnouncementService announcements;

    public AnnouncementCommand(AnnouncementService announcements) {
        this.announcements = announcements;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("aetherium.announcements.admin")) {
            sender.sendMessage(AetheriumRanksPlugin.color("&cNo tienes permiso para publicar anuncios."));
            return true;
        }
        if (args.length == 0) {
            help(sender);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "lista" -> {
                sender.sendMessage(AetheriumRanksPlugin.color("&6Anuncios disponibles:"));
                for (String id : announcements.getAnnouncementIds()) {
                    sender.sendMessage(AetheriumRanksPlugin.color("&8- &f" + id));
                }
            }
            case "enviar" -> {
                if (args.length < 2) {
                    sender.sendMessage(AetheriumRanksPlugin.color("&eUso: /anuncios enviar <id> [jugador] [rango]"));
                    return true;
                }
                String player = args.length >= 3 ? args[2] : null;
                String rank = args.length >= 4 ? String.join(" ", java.util.Arrays.copyOfRange(args, 3, args.length)) : null;
                if (!announcements.send(args[1], player, rank)) {
                    sender.sendMessage(AetheriumRanksPlugin.color("&cNo existe ese anuncio o no contiene líneas. Usa /anuncios lista."));
                    return true;
                }
                sender.sendMessage(AetheriumRanksPlugin.color("&aAnuncio publicado: &f" + args[1]));
            }
            case "texto" -> {
                if (args.length < 2) {
                    sender.sendMessage(AetheriumRanksPlugin.color("&eUso: /anuncios texto <mensaje>"));
                    return true;
                }
                announcements.broadcastCustom(String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)));
                sender.sendMessage(AetheriumRanksPlugin.color("&aAnuncio personalizado publicado."));
            }
            case "recargar" -> {
                announcements.reload();
                sender.sendMessage(AetheriumRanksPlugin.color("&aAnuncios recargados desde announcements.yml."));
            }
            default -> help(sender);
        }
        return true;
    }

    private void help(CommandSender sender) {
        sender.sendMessage(AetheriumRanksPlugin.color("&6&lAETHERIUM &8- &fAnuncios"));
        sender.sendMessage(AetheriumRanksPlugin.color("&e/anuncios lista &7- Lista mensajes guardados."));
        sender.sendMessage(AetheriumRanksPlugin.color("&e/anuncios enviar <id> [jugador] [rango] &7- Publica un mensaje guardado."));
        sender.sendMessage(AetheriumRanksPlugin.color("&e/anuncios texto <mensaje> &7- Publica un mensaje personalizado."));
        sender.sendMessage(AetheriumRanksPlugin.color("&e/anuncios recargar &7- Recarga announcements.yml."));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return filter(List.of("lista", "enviar", "texto", "recargar"), args[0]);
        if (args.length == 2 && args[0].equalsIgnoreCase("enviar")) {
            return filter(announcements.getAnnouncementIds(), args[1]);
        }
        return new ArrayList<>();
    }

    private List<String> filter(List<String> values, String input) {
        return values.stream()
                .filter(value -> value.toLowerCase(Locale.ROOT).startsWith(input.toLowerCase(Locale.ROOT)))
                .toList();
    }
}
