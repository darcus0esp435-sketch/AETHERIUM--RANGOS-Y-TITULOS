package com.aetherium.rangos;

import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumRanksPlugin extends JavaPlugin {
    private RankService rankService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.rankService = new RankService(this);
        this.rankService.load();

        RankCommands commands = new RankCommands(this, rankService);
        registerCommand("rangos", commands);
        registerCommand("rangoadmin", commands);
        getServer().getPluginManager().registerEvents(new RankListener(this, rankService), this);

        getLogger().info("AETHERIUM-RANGOS-Y-TITULOS 1.0.0 habilitado. Sistema honorifico independiente.");
    }

    private void registerCommand(String name, RankCommands executor) {
        PluginCommand command = getCommand(name);
        if (command != null) {
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        } else {
            getLogger().severe("No se encontro el comando " + name + " en plugin.yml");
        }
    }

    @Override
    public void onDisable() {
        if (rankService != null) rankService.save();
    }

    public RankService getRankService() {
        return rankService;
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}
