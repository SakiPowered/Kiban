package gg.saki.kiban.timer.event;

import gg.saki.kiban.timer.TimerType;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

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

    public TimerType getTimer() {
        return this.timer;
    }

    public Player getPlayer() {
        return this.player;
    }

    public long getDuration() {
        return this.duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public boolean isPaused() {
        return this.paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
