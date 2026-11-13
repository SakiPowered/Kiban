package gg.saki.kiban.timer.listener;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.common.icon.ItemStackIcon;
import com.lunarclient.apollo.module.cooldown.Cooldown;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.timer.TimerModule;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.time.Duration;

/**
 * @author ROH0N
 */
public class TimerListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        TimerModule timerModule = Kiban.getInstance().getModule(TimerModule.class);

        if (timerModule.getModule() == null) {
            return;
        }

        Apollo.getPlayerManager().getPlayer(event.getPlayer().getUniqueId()).ifPresent(apolloPlayer ->
                timerModule.getAllTimersByPlayer(event.getPlayer()).stream()
                        .filter(timer -> timer.getType().getIcon() != null)
                        .forEach(timer -> timerModule.getModule().displayCooldown(apolloPlayer, Cooldown.builder()
                                .name(timer.getType().getId())
                                .icon(ItemStackIcon.builder().itemName(timer.getType().getIcon().name()).build())
                                .duration(Duration.ofMillis(timer.getRemaining()))
                                .build()
                        ))
        );
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        TimerModule timerModule = Kiban.getInstance().getModule(TimerModule.class);

        if (timerModule.getModule() == null) {
            return;
        }

        Apollo.getPlayerManager().getPlayer(event.getPlayer().getUniqueId()).ifPresent(apolloPlayer ->
                timerModule.getAllTimersByPlayer(event.getPlayer()).stream()
                        .filter(timer -> timer.getType().getIcon() != null)
                        .forEach(timer -> timerModule.getModule().displayCooldown(apolloPlayer, Cooldown.builder()
                                .name(timer.getType().getId())
                                .icon(ItemStackIcon.builder().itemName(timer.getType().getIcon().name()).build())
                                .duration(Duration.ofMillis(1L))
                                .build()
                        ))
        );
    }
}
