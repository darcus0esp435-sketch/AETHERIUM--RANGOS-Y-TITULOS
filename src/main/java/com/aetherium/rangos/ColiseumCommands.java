package com.aetherium.rangos;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

public final class ColiseumCommands implements CommandExecutor, TabCompleter {
    private final AetheriumRanksPlugin plugin;
    private final PvpColiseumService coliseum;

    public ColiseumCommands(AetheriumRanksPlugin plugin, PvpColiseumService coliseum) {
        this.plugin = plugin;
        this.coliseum = coliseum;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("coliseoadmin")) return admin(sender, args);
        if (command.getName().equalsIgnoreCase("cyl")) {
            String[] cylinderArgs = new String[args.length + 1];
            cylinderArgs[0] = "cyl";
            System.arraycopy(args, 0, cylinderArgs, 1, args.length);
            return admin(sender, cylinderArgs);
        }
        // /pvp es alias de /coliseo: los subcomandos de configuración se enrutan aquí.
        if (args.length > 0 && java.util.Set.of("pos1", "pos2", "cyl", "cilindro", "activar", "desactivar").contains(args[0].toLowerCase(Locale.ROOT))) {
            return admin(sender, args);
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solo puede usarlo un jugador.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("perfil")) {
            coliseum.showProfile(player);
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "top", "clasificacion" -> coliseum.showTop(player);
            case "tributo" -> tribute(player, args);
            case "cobrar" -> {
                coliseum.claimPending(player);
                player.sendMessage(AetheriumRanksPlugin.color("&aSe revisaron tus premios pendientes del Coliseo."));
            }
            case "ayuda" -> help(player);
            default -> help(player);
        }
        return true;
    }

    private void tribute(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(AetheriumRanksPlugin.color("&eUsa: &f/coliseo tributo objeto &7(o &f/coliseo tributo dinero <cantidad>&7)"));
            return;
        }
        if (coliseum.hasTributed(player.getUniqueId())) {
            player.sendMessage(AetheriumRanksPlugin.color("&cYa entregaste tu tributo para esta competición de 24 horas."));
            return;
        }
        if (args[1].equalsIgnoreCase("objeto")) {
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (hand.getType().isAir()) {
                player.sendMessage(AetheriumRanksPlugin.color("&cDebes sostener el objeto que deseas ofrecer."));
                return;
            }
            ItemStack offered = hand.clone();
            if (!coliseum.depositItem(player, offered)) {
                player.sendMessage(AetheriumRanksPlugin.color("&cNo se pudo registrar tu tributo."));
                return;
            }
            player.getInventory().setItemInMainHand(null);
            player.sendMessage(AetheriumRanksPlugin.color("&8[&6COLISEO&8] &eLas deidades han aceptado tu ofrenda: &f"
                    + offered.getAmount() + "x " + offered.getType().name() + "&e. No tendrás que volver a pagar durante esta competición."));
            return;
        }
        if (args[1].equalsIgnoreCase("dinero")) {
            if (args.length < 3) {
                player.sendMessage(AetheriumRanksPlugin.color("&cIndica una cantidad. Ejemplo: /coliseo tributo dinero 100"));
                return;
            }
            if (!coliseum.canUseMoneyTribute()) {
                player.sendMessage(AetheriumRanksPlugin.color("&cEl tributo monetario requiere Vault y un plugin de economía compatible."));
                return;
            }
            double amount;
            try { amount = Double.parseDouble(args[2]); }
            catch (NumberFormatException ex) {
                player.sendMessage(AetheriumRanksPlugin.color("&cCantidad inválida."));
                return;
            }
            if (!coliseum.depositMoney(player, amount)) {
                player.sendMessage(AetheriumRanksPlugin.color("&cNo se pudo cobrar el tributo. Revisa tu saldo y la cantidad."));
                return;
            }
            player.sendMessage(AetheriumRanksPlugin.color("&8[&6COLISEO&8] &eLas deidades han aceptado tu tributo de &6"
                    + String.format(Locale.US, "%.2f", amount) + "&e. No tendrás que volver a pagar durante esta competición."));
            return;
        }
        player.sendMessage(AetheriumRanksPlugin.color("&cTipo de tributo desconocido."));
    }

    private boolean admin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("aetherium.coliseum.admin")) {
            sender.sendMessage(AetheriumRanksPlugin.color("&cNo tienes permiso."));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando debe ejecutarse dentro del juego.");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(AetheriumRanksPlugin.color("&eConfigura con /pvp pos1, /pvp pos2 o /pvp cyl <radio> <altura> <arriba|abajo|centrado>; luego /pvp activar."));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "pos1", "pos2" -> {
                coliseum.setRegionCorner(args[0], player.getLocation());
                player.sendMessage(AetheriumRanksPlugin.color("&a" + args[0] + " guardada en " + player.getWorld().getName() + ". Define la otra esquina y luego usa /coliseoadmin activar."));
            }
            case "cyl", "cilindro" -> {
                if (args.length < 3 || args.length > 4) {
                    player.sendMessage(AetheriumRanksPlugin.color("&eUsa: &f/pvp cyl <radio> <altura> <arriba|abajo|centrado>"));
                    player.sendMessage(AetheriumRanksPlugin.color("&7Ejemplo: &f/pvp cyl 30 20 arriba &7(círculo de radio 30 y 20 bloques hacia arriba desde tu posición)."));
                    return true;
                }
                int radius;
                int height;
                try {
                    radius = Integer.parseInt(args[1]);
                    height = Integer.parseInt(args[2]);
                } catch (NumberFormatException ex) {
                    player.sendMessage(AetheriumRanksPlugin.color("&cEl radio y la altura deben ser números enteros."));
                    return true;
                }
                String direction = args.length == 4 ? args[3].toLowerCase(Locale.ROOT) : "arriba";
                if (!java.util.Set.of("arriba", "abajo", "centrado").contains(direction)) {
                    player.sendMessage(AetheriumRanksPlugin.color("&cDirección inválida. Usa arriba, abajo o centrado."));
                    return true;
                }
                if (!coliseum.setCylinder(player.getLocation(), radius, height, direction)) {
                    player.sendMessage(AetheriumRanksPlugin.color("&cNo se pudo crear el cilindro. Radio: 1-500; altura: 1-384; revisa los límites del mundo."));
                    return true;
                }
                player.sendMessage(AetheriumRanksPlugin.color("&aCilindro PvP definido alrededor de tu posición: &fradio " + radius
                        + " &ay &faltura " + height + " &a(" + direction + ")."));
                player.sendMessage(AetheriumRanksPlugin.color("&eLa zona quedó desactivada mientras se define. Ejecuta &f/pvp activar &epara habilitarla."));
            }
            case "activar" -> {
                if (coliseum.enableRegion()) player.sendMessage(AetheriumRanksPlugin.color("&aZona oficial del Coliseo activada."));
                else player.sendMessage(AetheriumRanksPlugin.color("&cLa región no está completa. Usa /pvp pos1 y /pvp pos2, o define un cilindro con /pvp cyl."));
            }
            case "desactivar" -> {
                plugin.getConfig().set("coliseum.region.enabled", false);
                plugin.saveConfig();
                player.sendMessage(AetheriumRanksPlugin.color("&eZona PvP del Coliseo desactivada."));
            }
            default -> player.sendMessage(AetheriumRanksPlugin.color("&eComandos: &f/pvp pos1 &7| &f/pvp pos2 &7| &f/pvp cyl <radio> <altura> <arriba|abajo|centrado> &7| &f/pvp activar &7| &f/pvp desactivar"));
        }
        return true;
    }

    private void help(Player player) {
        player.sendMessage(AetheriumRanksPlugin.color("&8&m---------------- &6&lCOLISEO DE AETHERIUM &8&m----------------"));
        player.sendMessage(AetheriumRanksPlugin.color("&e/coliseo perfil &7- Tu rango y eliminaciones permanentes."));
        player.sendMessage(AetheriumRanksPlugin.color("&e/coliseo top &7- Clasificación de la competición actual."));
        player.sendMessage(AetheriumRanksPlugin.color("&e/coliseo tributo objeto &7- Ofrece el objeto de tu mano."));
        player.sendMessage(AetheriumRanksPlugin.color("&e/coliseo tributo dinero <cantidad> &7- Ofrece dinero (requiere Vault)."));
        player.sendMessage(AetheriumRanksPlugin.color("&e/coliseo cobrar &7- Reclama premios pendientes."));
        if (player.hasPermission("aetherium.coliseum.admin")) {
            player.sendMessage(AetheriumRanksPlugin.color("&6Administración: &f/pvp pos1 &7| &f/pvp pos2 &7| &f/pvp cyl <radio> <altura> <arriba|abajo|centrado> &7| &f/pvp activar &7| &f/pvp desactivar"));
        }
    }

    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("coliseoadmin") || (args.length > 0 && java.util.Set.of("pos1", "pos2", "cyl", "cilindro", "activar", "desactivar").contains(args[0].toLowerCase(Locale.ROOT)))) {
            if (args.length == 1) return java.util.List.of("pos1", "pos2", "cyl", "activar", "desactivar");
            if (args.length == 4 && args[0].equalsIgnoreCase("cyl")) return java.util.List.of("arriba", "abajo", "centrado");
            return java.util.List.of();
        }
        if (args.length == 1) return java.util.List.of("perfil", "top", "tributo", "cobrar", "ayuda");
        if (args.length == 2 && args[0].equalsIgnoreCase("tributo")) return java.util.List.of("objeto", "dinero");
        return java.util.List.of();
    }
}
