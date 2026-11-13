package gg.saki.kiban.timer.event;

import gg.saki.kiban.timer.TimerType;
import lombok.Data;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * @author ROH0N
 */
@Data
public class TimerAddEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final TimerType timer;
    private final Player player;
    private long duration;
    private boolean paused = false;
    private boolean cancelled = false;

    public TimerAddEvent(TimerType timer, Player player, long duration) {
        this.timer = timer;
        this.player = player;
        this.duration = duration;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
