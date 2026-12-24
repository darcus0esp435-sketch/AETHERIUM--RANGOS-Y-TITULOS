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
            sender.sendMessage(AetheriumRanksPlugin.color("&e/coliseoadmin pos1|pos2|activar"));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "pos1", "pos2" -> {
                coliseum.setRegionCorner(args[0], player.getLocation());
                player.sendMessage(AetheriumRanksPlugin.color("&a" + args[0] + " guardada en " + player.getWorld().getName() + ". Define la otra esquina y luego usa /coliseoadmin activar."));
            }
            case "activar" -> {
                if (coliseum.enableRegion()) player.sendMessage(AetheriumRanksPlugin.color("&aZona oficial del Coliseo activada."));
                else player.sendMessage(AetheriumRanksPlugin.color("&cFaltan las dos esquinas de la región."));
            }
            case "desactivar" -> {
                plugin.getConfig().set("coliseum.region.enabled", false);
                plugin.saveConfig();
                player.sendMessage(AetheriumRanksPlugin.color("&eZona PvP del Coliseo desactivada."));
            }
            default -> player.sendMessage(AetheriumRanksPlugin.color("&e/coliseoadmin pos1|pos2|activar|desactivar"));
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
    }

    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("coliseoadmin")) {
            if (args.length == 1) return java.util.List.of("pos1", "pos2", "activar", "desactivar");
            return java.util.List.of();
        }
        if (args.length == 1) return java.util.List.of("perfil", "top", "tributo", "cobrar", "ayuda");
        if (args.length == 2 && args[0].equalsIgnoreCase("tributo")) return java.util.List.of("objeto", "dinero");
        return java.util.List.of();
    }
}
