package com.aetherium.rangos;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AetheriumRanksPlugin extends JavaPlugin {
    private RankService rankService;
    private TeamOrderService teamOrderService;
    private PvpColiseumService pvpColiseumService;
    private GuildService guildService;
    private AnnouncementService announcementService;
    private ArtisanService artisanService;
    private MilitaryService militaryService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().addDefault("artisans.thresholds", java.util.List.of(0, 100, 300, 600, 1000, 1500, 2200, 3000));
        getConfig().addDefault("artisans.daily-xp-cap", 200);
        getConfig().addDefault("artisans.show-progress-messages", true);
        getConfig().options().copyDefaults(true);
        saveConfig();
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
        this.artisanService = new ArtisanService(this);
        this.artisanService.load();
        this.militaryService = new MilitaryService(this);
        this.militaryService.load();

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
        registerCommand("artesano", new ArtisanCommand(artisanService));
        MilitaryCommand militaryCommand = new MilitaryCommand(militaryService);
        registerCommand("militar", militaryCommand);
        registerCommand("militaradmin", militaryCommand);

        getServer().getPluginManager().registerEvents(new RankListener(this, rankService), this);
        getServer().getPluginManager().registerEvents(new ColiseumListener(pvpColiseumService), this);
        getServer().getPluginManager().registerEvents(new ArtisanListener(artisanService), this);
        getServer().getScheduler().runTaskTimer(this, pvpColiseumService::settleExpiredSeason, 1200L, 1200L);
        getServer().getScheduler().runTaskLater(this, pvpColiseumService::reloadEconomy, 40L);

        getLogger().info("AETHERIUM-RANGOS-Y-TITULOS habilitado. Heraldos, equipo, Coliseo PvP, gremios, artesanos y anuncios.");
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
        if (artisanService != null) artisanService.save();
        if (militaryService != null) militaryService.save();
    }

    public RankService getRankService() { return rankService; }
    public TeamOrderService getTeamOrderService() { return teamOrderService; }
    public PvpColiseumService getPvpColiseumService() { return pvpColiseumService; }
    public GuildService getGuildService() { return guildService; }
    public AnnouncementService getAnnouncementService() { return announcementService; }
    public ArtisanService getArtisanService() { return artisanService; }
    public MilitaryService getMilitaryService() { return militaryService; }

    public static String color(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}
