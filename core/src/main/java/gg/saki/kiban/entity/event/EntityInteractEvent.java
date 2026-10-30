package gg.saki.kiban.entity.event;

import gg.saki.kiban.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class EntityInteractEvent extends Event {

    private final Entity entity;
    private final Player player;
    private final EntityInteractAction action;

    public EntityInteractEvent(Entity entity, Player player, EntityInteractAction action) {
        this.entity = entity;
        this.player = player;
        this.action = action;
    }

    public Entity getEntity() {
        return entity;
    }

    public Player getPlayer() {
        return player;
    }

    public EntityInteractAction getAction() {
        return action;
    }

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
