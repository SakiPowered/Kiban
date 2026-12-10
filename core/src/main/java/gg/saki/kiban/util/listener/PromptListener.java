package gg.saki.kiban.util.listener;

import gg.saki.kiban.util.player.prompt.PromptHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * @author ROH0N
 */
public class PromptListener implements Listener {

    @SuppressWarnings("deprecation")
    @EventHandler(priority = EventPriority.LOWEST)
    private void onLegacyChat(AsyncPlayerChatEvent event) {
        if (PromptHandler.handle(event.getPlayer(), event.getMessage())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    private void onQuit(PlayerQuitEvent event) {
        PromptHandler.cancel(event.getPlayer());
    }
}
