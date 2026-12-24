package com.aetherium.rangos;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumRanksPlugin extends JavaPlugin {
    private RankService rankService;
    private TeamOrderService teamOrderService;
    private PvpColiseumService pvpColiseumService;
    private GuildService guildService;
    private AnnouncementService announcementService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!new java.io.File(getDataFolder(), "announcements.yml").exists()) {
            saveResource("announcements.yml", false);
        }
        this.rankService = new RankService(this);
        this.rankService.load();
        this.teamOrderService = new TeamOrderService(this);
        this.teamOrderService.load();
        this.pvpColiseumService = new PvpColiseumService(this);
        this.pvpColiseumService.load();
        this.guildService = new GuildService(this);
        this.guildService.load();
        this.announcementService = new AnnouncementService(this);
        this.announcementService.load();

        RankCommands commands = new RankCommands(this, rankService);
        registerCommand("rangos", commands);
        registerCommand("rangoadmin", commands);
        OrderCommands orderCommands = new OrderCommands(this, teamOrderService);
        registerCommand("ordenadmin", orderCommands);
        ColiseumCommands coliseumCommands = new ColiseumCommands(this, pvpColiseumService);
        registerCommand("coliseo", coliseumCommands);
        registerCommand("coliseoadmin", coliseumCommands);
        registerCommand("gremio", new GuildCommand(this, guildService));
        registerCommand("anuncios", new AnnouncementCommand(announcementService));

        getServer().getPluginManager().registerEvents(new RankListener(this, rankService), this);
        getServer().getPluginManager().registerEvents(new ColiseumListener(pvpColiseumService), this);
        getServer().getScheduler().runTaskTimer(this, pvpColiseumService::settleExpiredSeason, 1200L, 1200L);
        getServer().getScheduler().runTaskLater(this, pvpColiseumService::reloadEconomy, 40L);

        getLogger().info("AETHERIUM-RANGOS-Y-TITULOS habilitado. Heraldos, equipo, Coliseo PvP, gremios y anuncios.");
    }

    private void registerCommand(String name, org.bukkit.command.CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command != null) {
            command.setExecutor(executor);
            if (executor instanceof org.bukkit.command.TabCompleter completer) command.setTabCompleter(completer);
        } else {
            getLogger().severe("No se encontro el comando " + name + " en plugin.yml");
        }
    }

    @Override
    public void onDisable() {
        if (rankService != null) rankService.save();
        if (teamOrderService != null) teamOrderService.save();
        if (pvpColiseumService != null) pvpColiseumService.save();
        if (guildService != null) guildService.save();
    }

    public RankService getRankService() { return rankService; }
    public TeamOrderService getTeamOrderService() { return teamOrderService; }
    public PvpColiseumService getPvpColiseumService() { return pvpColiseumService; }
    public GuildService getGuildService() { return guildService; }
    public AnnouncementService getAnnouncementService() { return announcementService; }

    public static String color(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}
