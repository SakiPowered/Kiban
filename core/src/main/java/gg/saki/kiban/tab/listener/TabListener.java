package gg.saki.kiban.tab.listener;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.tab.TabModule;
import gg.saki.kiban.tab.event.PlayerTabCreateEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * @author ROH0N
 */
public class TabListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerJoin(PlayerJoinEvent event) {
        PlayerTabCreateEvent tabCreateEvent = new PlayerTabCreateEvent(event.getPlayer());

        Bukkit.getServer().getPluginManager().callEvent(tabCreateEvent);

        if (tabCreateEvent.isCancelled()) {
            return;
        }

        Kiban.getInstance().getModule(TabModule.class).create(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        Kiban.getInstance().getModule(TabModule.class).remove(event.getPlayer());
    }
}
