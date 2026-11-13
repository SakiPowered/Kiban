package gg.saki.kiban.bossbar.listener;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.bossbar.BossBarModule;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/**
 * @author ROH0N
 */
public class BossBarListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerJoin(PlayerJoinEvent event) {
        Kiban.getInstance().getModule(BossBarModule.class).reset(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        Kiban.getInstance().getModule(BossBarModule.class).destroy(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerRespawn(PlayerRespawnEvent event) {
        this.resend(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        this.resend(event.getPlayer());
    }

    private void resend(Player player) {
        BossBarModule module = Kiban.getInstance().getModule(BossBarModule.class);

        module.pause(player);

        Bukkit.getServer().getScheduler().runTaskLater(Kiban.getInstance(), () -> {
            if (player.isOnline()) {
                module.reset(player);
            }
        }, 1L);
    }
}
