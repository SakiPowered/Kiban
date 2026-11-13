package gg.saki.kiban.tab.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * @author ROH0N
 */
@Getter
@RequiredArgsConstructor
public class PlayerTabCreateEvent extends Event implements Cancellable {

    private final Player player;
    @Setter private boolean cancelled = false;

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    private static final HandlerList handlerList = new HandlerList();

    public static HandlerList getHandlerList() {
        return handlerList;
    }
}
