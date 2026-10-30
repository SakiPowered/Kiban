package gg.saki.kiban.entity.event;

import gg.saki.kiban.entity.event.EntityInteractEvent.EntityInteractAction;
import gg.saki.kiban.entity.type.hologram.Hologram;
import gg.saki.kiban.entity.type.hologram.line.HologramLine;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
public class HologramLineClickEvent extends Event implements Cancellable {

    private static final HandlerList handlerList = new HandlerList();

    private final Player player;
    private final Hologram hologram;
    private final HologramLine line;
    private final int index;
    private final EntityInteractAction action;

    @Setter
    private boolean cancelled;

    public HologramLineClickEvent(Player player, Hologram hologram, HologramLine line, int index, EntityInteractAction action) {
        this.player = player;
        this.hologram = hologram;
        this.line = line;
        this.index = index;
        this.action = action;
    }

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }
}
