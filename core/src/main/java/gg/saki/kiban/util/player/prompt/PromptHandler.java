package gg.saki.kiban.util.player.prompt;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author ROH0N
 */
@UtilityClass
public class PromptHandler {

    private final Map<UUID, ActivePrompt> prompts = new ConcurrentHashMap<>();

    public void start(Player player, EzPrompt<?> prompt, int timeout, Plugin plugin) {
        cancel(player);

        BukkitTask expiry = Bukkit.getServer().getScheduler().runTaskLater(plugin, () -> expire(player), timeout * 20L);
        prompts.put(player.getUniqueId(), new ActivePrompt(prompt, plugin, expiry));

        prompt.sendPromptText(player);
    }

    public boolean isPrompting(Player player) {
        return prompts.containsKey(player.getUniqueId());
    }

    public void cancel(Player player) {
        ActivePrompt active = prompts.remove(player.getUniqueId());

        if (active != null) {
            active.expiry.cancel();
        }
    }

    public boolean handle(Player player, String input) {
        ActivePrompt active = prompts.remove(player.getUniqueId());

        if (active == null) {
            return false;
        }

        active.expiry.cancel();

        Bukkit.getServer().getScheduler().runTask(active.plugin, () -> {
            if (player.isOnline()) {
                active.prompt.accept(player, input);
            }
        });

        return true;
    }

    private void expire(Player player) {
        ActivePrompt active = prompts.remove(player.getUniqueId());

        if (active != null && player.isOnline()) {
            active.prompt.expire(player);
        }
    }

    private static class ActivePrompt {

        private final EzPrompt<?> prompt;
        private final Plugin plugin;
        private final BukkitTask expiry;

        private ActivePrompt(EzPrompt<?> prompt, Plugin plugin, BukkitTask expiry) {
            this.prompt = prompt;
            this.plugin = plugin;
            this.expiry = expiry;
        }
    }
}
