package gg.saki.kiban.items.listener;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.items.ItemModule;
import gg.saki.kiban.items.data.item.Item;
import gg.saki.kiban.items.data.item.ItemMetadata;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;

/**
 * @author ROH0N
 */
public class ItemListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!event.getAction().name().contains("RIGHT_")) {
            return;
        }

        if (event.getPlayer().getItemInHand() == null) {
            return;
        }

        Item item = Kiban.getInstance().getModule(ItemModule.class).getItem(event.getPlayer(), event.getPlayer().getItemInHand());

        if (item == null) {
            return;
        }

        if (event.getClickedBlock() != null && !event.getClickedBlock().getType().isBlock()) {
            event.setCancelled(true);
        }

        item.onPlayerInteract(event);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player)) {
            return;
        }

        if (event.getPlayer().getItemInHand() == null) {
            return;
        }

        Item item = Kiban.getInstance().getModule(ItemModule.class).getItem(event.getPlayer(), event.getPlayer().getItemInHand());

        if (item == null) {
            return;
        }

        item.onPlayerInteractEntity(event);

        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if (event.getPlayer().getItemInHand() == null) {
            return;
        }

        Item item = Kiban.getInstance().getModule(ItemModule.class).getItem(event.getPlayer(), event.getPlayer().getItemInHand());

        if (item == null) {
            return;
        }

        if (item.hasMetadata(ItemMetadata.CAN_DROP)) {
            return;
        }

        event.setCancelled(true);
    }
}
