package gg.saki.kiban.util.listener;

import gg.saki.kiban.util.bukkit.ColorUtil;
import gg.saki.kiban.util.bukkit.SpawnerUtil;
import org.bukkit.Material;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

/**
 * @author ROH0N
 */
public class SpawnerListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    private void onBlockPlace(BlockPlaceEvent event) {

        if (event.isCancelled()) {
            return;
        }

        if (!SpawnerUtil.isSpawner(event.getItemInHand())) {
            return;
        }

        event.getBlock().setType(Material.SPAWNER);

        EntityType entity = EntityType.valueOf(ColorUtil.stripColor(event.getItemInHand().getItemMeta().getLore().get(0)));
        CreatureSpawner spawner = (CreatureSpawner) event.getBlock().getState();

        int delay;
        try {
            String delayText = ColorUtil.stripColor(event.getItemInHand().getItemMeta().getLore().get(1));
            Integer parsed = Integer.parseInt(delayText);
            delay = (parsed != null) ? parsed : 20;
        } catch (NumberFormatException | IndexOutOfBoundsException | NullPointerException e) {
            delay = 20;
        }

        spawner.setDelay(delay);
        spawner.setSpawnedType(entity);
        spawner.update(true, true);
    }

}
