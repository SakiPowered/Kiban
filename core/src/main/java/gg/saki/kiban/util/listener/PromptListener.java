package gg.saki.kiban.util.listener;

import gg.saki.kiban.util.player.prompt.PromptHandler;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * @author ROH0N
 */
public class PromptListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    private void onChat(AsyncChatEvent event) {
        if (PromptHandler.handle(event.getPlayer(), event.signedMessage().message())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    private void onQuit(PlayerQuitEvent event) {
        PromptHandler.cancel(event.getPlayer());
    }
}
