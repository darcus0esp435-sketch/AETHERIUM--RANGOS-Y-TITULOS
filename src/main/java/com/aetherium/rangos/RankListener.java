package com.aetherium.rangos;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class RankListener implements Listener {
    private final AetheriumRanksPlugin plugin;
    private final RankService ranks;

    public RankListener(AetheriumRanksPlugin plugin, RankService ranks) {
        this.plugin = plugin;
        this.ranks = ranks;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        ranks.refreshPlayer(player);
        if (!plugin.getConfig().getBoolean("settings.announce-on-join", true)) return;
        RankDefinition rank = ranks.getRank(player);
        if (rank != null) {
            player.sendMessage(AetheriumRanksPlugin.color(
                    plugin.getConfig().getString("settings.chat-prefix", "&8[&5AETHERIUM&8] ")
                            + "&7Tu reconocimiento permanece en las crónicas: " + rank.displayName()
            ));
        }
    }
}
