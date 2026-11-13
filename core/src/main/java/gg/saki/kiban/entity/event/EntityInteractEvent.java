package gg.saki.kiban.entity.event;

import gg.saki.kiban.entity.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * @author ROH0N
 */
@Getter
@AllArgsConstructor
public class EntityInteractEvent extends Event {

    private final Entity entity;
    private final Player player;
    private final EntityInteractAction action;

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    private static final HandlerList handlerList = new HandlerList();

    public static HandlerList getHandlerList() {
        return handlerList;
    }

    public enum EntityInteractAction {
        RIGHT_CLICK,
        LEFT_CLICK
    }

}
