package gg.saki.kiban.entity.type.hologram.interact;

import gg.saki.kiban.entity.event.EntityInteractEvent.EntityInteractAction;
import org.bukkit.entity.Player;

@FunctionalInterface
public interface HologramClickAction {

    void onClick(Player player, EntityInteractAction action);
}
