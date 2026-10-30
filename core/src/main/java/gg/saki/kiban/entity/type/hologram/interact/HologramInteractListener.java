package gg.saki.kiban.entity.type.hologram.interact;

import gg.saki.kiban.entity.event.EntityInteractEvent.EntityInteractAction;
import gg.saki.kiban.entity.type.hologram.line.HologramLine;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class HologramInteractListener implements Listener {

    @EventHandler(priority = EventPriority.LOW)
    private void onPlayerInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action == Action.PHYSICAL) {
            return;
        }

        HologramLine target = HologramInteractions.getTarget(event.getPlayer());
        if (target == null || !target.isClickable()) {
            return;
        }

        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);

        boolean left = action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK;
        HologramInteractions.click(event.getPlayer(), target, left ? EntityInteractAction.LEFT_CLICK : EntityInteractAction.RIGHT_CLICK);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        HologramInteractions.forget(event.getPlayer().getUniqueId());
    }
}
