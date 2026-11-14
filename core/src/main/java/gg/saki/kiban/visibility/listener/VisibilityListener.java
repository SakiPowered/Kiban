package gg.saki.kiban.visibility.listener;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.visibility.VisibilityModule;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * @author ROH0N
 */
public class VisibilityListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerJoin(PlayerJoinEvent event) {
        Kiban.getInstance().getModule(VisibilityModule.class).updateAll(event.getPlayer());
    }
}
