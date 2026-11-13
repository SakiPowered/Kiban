package gg.saki.kiban.scoreboard.listener;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.scoreboard.ScoreboardModule;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * @author ROH0N
 */
public class ScoreboardListener implements Listener {

    @EventHandler(priority = EventPriority.NORMAL)
    private void onPlayerJoin(PlayerJoinEvent event) {
        new BukkitRunnable() {
            @Override
            public void run() {
                Kiban.getInstance().getModule(ScoreboardModule.class).create(event.getPlayer());
            }
        }.runTaskLater(Kiban.getInstance(), 10L);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    private void onPlayerQuit(PlayerQuitEvent event) {
        Kiban.getInstance().getModule(ScoreboardModule.class).remove(event.getPlayer());
    }
}
