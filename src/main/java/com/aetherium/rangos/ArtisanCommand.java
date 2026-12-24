package com.aetherium.rangos;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class ArtisanCommand implements CommandExecutor, TabCompleter {
    private final ArtisanService artisans;

    public ArtisanCommand(ArtisanService artisans) {
        this.artisans = artisans;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("perfil")) {
            OfflinePlayer target;
            if (args.length >= 2) {
                target = Bukkit.getOfflinePlayer(args[1]);
            } else if (sender instanceof Player player) {
                target = player;
            } else {
                sender.sendMessage(AetheriumRanksPlugin.color("&eUso: /artesano perfil <jugador>"));
                return true;
            }
            showProfile(sender, target.getUniqueId(), target.getName() == null ? "Jugador" : target.getName());
            return true;
        }
        if (args[0].equalsIgnoreCase("oficios")) {
            sender.sendMessage(AetheriumRanksPlugin.color("&6&lOficios artesanales de AETHERIUM"));
            for (String id : artisans.getProfessionIds()) {
                sender.sendMessage(AetheriumRanksPlugin.color("&8- &f" + id));
            }
            return true;
        }
        sender.sendMessage(AetheriumRanksPlugin.color("&e/artesano perfil [jugador] &7- Consulta el progreso de los oficios."));
        sender.sendMessage(AetheriumRanksPlugin.color("&e/artesano oficios &7- Lista las especializaciones."));
        return true;
    }

    private void showProfile(CommandSender sender, UUID uuid, String name) {
        sender.sendMessage(AetheriumRanksPlugin.color("&6&l༺ OFICIOS DE " + name.toUpperCase(Locale.ROOT) + " ༻"));
        for (String id : artisans.getProfessionIds()) {
            int xp = artisans.getExperience(uuid, id);
            int level = artisans.getLevel(uuid, id);
            if (level == 0) {
                sender.sendMessage(AetheriumRanksPlugin.color("&8- &7" + id + ": &8Sin iniciar"));
                continue;
            }
            ArtisanService.ArtisanRank rank = artisans.getCurrentRank(uuid, id);
            String progress = level >= 8 ? "MAX" : xp + "/" + artisans.getNextThreshold(uuid, id);
            sender.sendMessage(AetheriumRanksPlugin.color("&8- &f" + id + ": &e" + rank.name()
                    + " &7(Nivel " + level + "/8, " + progress + " EXP)"));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return filter(List.of("perfil", "oficios"), args[0]);
        if (args.length == 2 && args[0].equalsIgnoreCase("perfil")) {
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        }
        return new ArrayList<>();
    }

    private List<String> filter(List<String> values, String input) {
        return values.stream().filter(value -> value.toLowerCase(Locale.ROOT)
                .startsWith(input.toLowerCase(Locale.ROOT))).toList();
    }
}
