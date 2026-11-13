package gg.saki.kiban.timer.event;

import gg.saki.kiban.timer.TimerType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * @author ROH0N
 */
@Getter
@RequiredArgsConstructor
public class TimerExpireEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final TimerType timer;
    private UUID playerId;
    private Player player;

    public TimerExpireEvent(TimerType timer, UUID playerId) {
        this.timer = timer;
        this.playerId = playerId;
    }

    public TimerExpireEvent(TimerType timer, Player player) {
        this(timer, player.getUniqueId());
        this.player = player;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
