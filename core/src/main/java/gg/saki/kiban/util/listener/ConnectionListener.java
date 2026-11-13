package gg.saki.kiban.util.listener;

import gg.saki.kiban.util.bukkit.ChatUtil;
import gg.saki.kiban.Kiban;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

/**
 * @author ROH0N
 */
public class ConnectionListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    private void onAsyncPreLogin(AsyncPlayerPreLoginEvent event) {

        if (!Kiban.getInstance().isAlive()) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, ChatUtil.translate("<red>You connected too fast, please reconnect."));
            return;
        }

        Player player = Bukkit.getServer().getPlayer(event.getUniqueId());

        if (player == null) {
            return;
        }

        event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, ChatUtil.translate("<red>You connected too fast, please reconnect."));

        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> {
            player.kick(ChatUtil.translate("<red>Duplicated login"));
        });

    }
}
