package gg.saki.kiban.util.listener;

import gg.saki.kiban.util.player.prompt.PromptHandler;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Paper fires the legacy {@link AsyncPlayerChatEvent} (every priority) before {@link AsyncChatEvent},
 * so prompt input is captured on the legacy event first. Otherwise any plugin cancelling the legacy
 * event would hide the message from prompts and the chat would go through untouched.
 *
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

    @EventHandler(priority = EventPriority.LOWEST)
    private void onChat(AsyncChatEvent event) {
        String input = PlainTextComponentSerializer.plainText().serialize(event.originalMessage());

        if (PromptHandler.handle(event.getPlayer(), input)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    private void onQuit(PlayerQuitEvent event) {
        PromptHandler.cancel(event.getPlayer());
    }
}
