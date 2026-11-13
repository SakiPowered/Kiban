package gg.saki.kiban.entity.type.hologram.interact;

import gg.saki.kiban.entity.event.EntityInteractEvent.EntityInteractAction;
import org.bukkit.entity.Player;

/**
 * @author ROH0N
 */
@FunctionalInterface
public interface HologramClickAction {

    void onClick(Player player, EntityInteractAction action);
}
