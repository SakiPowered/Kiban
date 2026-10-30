package gg.saki.kiban.timer.event;

import gg.saki.kiban.timer.TimerType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

public class TimerRemoveEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final TimerType timer;
    private UUID playerId;
    private Player player;

    public TimerRemoveEvent(TimerType timer) {
        this.timer = timer;
    }

    public TimerRemoveEvent(TimerType timer, UUID playerId) {
        this.timer = timer;
        this.playerId = playerId;
    }

    public TimerRemoveEvent(TimerType timer, Player player) {
        this(timer, player.getUniqueId());
        this.player = player;
    }

    public TimerType getTimer() {
        return this.timer;
    }

    public UUID getPlayerId() {
        return this.playerId;
    }

    public Player getPlayer() {
        return this.player;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
