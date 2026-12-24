package com.aetherium.rangos;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public final class ColiseumListener implements Listener {
    private final PvpColiseumService coliseum;

    public ColiseumListener(PvpColiseumService coliseum) {
        this.coliseum = coliseum;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;
        String result = coliseum.recordKill(killer, victim);
        if ("farm-blocked".equals(result)) {
            killer.sendMessage(AetheriumRanksPlugin.color("&8[&6COLISEO&8] &cYa has obtenido el máximo de 3 eliminaciones válidas contra "
                    + victim.getName() + " durante la última hora. Esta muerte no suma puntos."));
        } else if ("outside".equals(result) && (coliseum.isInside(killer) || coliseum.isInside(victim))) {
            killer.sendMessage(AetheriumRanksPlugin.color("&8[&6COLISEO&8] &cEsta eliminación no cuenta: ambos jugadores deben estar dentro de la zona oficial."));
        } else if ("counted".equals(result)) {
            killer.sendMessage(AetheriumRanksPlugin.color("&8[&6COLISEO&8] &aEliminación válida registrada. &7Total: &f"
                    + coliseum.getKills(killer.getUniqueId()) + " &7| Temporada: &f" + coliseum.getSeasonScore(killer.getUniqueId())));
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        coliseum.claimPending(event.getPlayer());
    }
}
