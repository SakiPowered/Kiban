package gg.saki.kiban.timer.player;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.timer.Timer;
import gg.saki.kiban.timer.TimerModule;
import gg.saki.kiban.timer.event.TimerExpireEvent;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * @author ROH0N
 */
public class PlayerTimer extends Timer<PlayerTimerType> {

    @Getter private final UUID player;

    public PlayerTimer(long duration, PlayerTimerType type, UUID player) {
        super(duration, type);

        this.player = player;
    }

    @Override
    public void run() {
        if (this.isPaused()) {
            return;
        }

        if (--this.remainingTicks > 0L) {
            return;
        }

        this.cancel();

        Kiban.getInstance().getModule(TimerModule.class).destroy(this.player, this.getType());

        Player player = Bukkit.getServer().getPlayer(this.player);
        TimerExpireEvent event;

        if (player != null) {
            event = new TimerExpireEvent(this.getType(), player);
            this.getType().onTimerExpire(player);
        } else {
            event = new TimerExpireEvent(this.getType(), this.player);
        }

        Bukkit.getServer().getScheduler().runTask(Kiban.getInstance(), () -> Bukkit.getServer().getPluginManager().callEvent(event));
    }
}
