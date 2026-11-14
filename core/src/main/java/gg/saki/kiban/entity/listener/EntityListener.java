package gg.saki.kiban.entity.listener;

import gg.saki.kiban.util.bukkit.ColorUtil;
import gg.saki.kiban.Kiban;
import gg.saki.kiban.entity.Entity;
import gg.saki.kiban.entity.EntityModule;
import gg.saki.kiban.entity.EntityVisibility;
import gg.saki.kiban.entity.type.hologram.Hologram;
import gg.saki.kiban.entity.type.npc.NPC;
import gg.saki.kiban.util.bukkit.VectorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

/**
 * @author ROH0N
 */
public class EntityListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        Kiban.getInstance().getModule(EntityModule.class).getAllEntities().stream()
                .filter(it -> it.getViewers().contains(event.getPlayer().getUniqueId()))
                .forEach(it -> {
                    it.getViewers().remove(event.getPlayer().getUniqueId());
                });
    }

    @EventHandler(priority = EventPriority.HIGH)
    private void onPlayerInteractEvent(PlayerInteractEvent event) {
        if (event.getPlayer().getInventory().getItemInMainHand() == null || !(event.getAction() == Action.RIGHT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_AIR)) {
            return;
        }

        if (!this.isMoveTool(event.getPlayer().getInventory().getItemInMainHand())) {
            return;
        }

        Entity entity = Kiban.getInstance().getModule(EntityModule.class).getEntityById(Integer.parseInt(ColorUtil.stripColor(event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getLore().get(0)).replace(Entity.MOVE_ITEM_LORE_KEY_PLAIN, "")));
        if (entity == null) {
            return;
        }

        Location location;

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            location = event.getClickedBlock().getLocation().clone().add(0.5, Entity.BLOCK_HEIGHTS.getOrDefault(event.getClickedBlock().getType(), 1.0), 0.5);

            if (entity instanceof NPC) {
                location.setYaw(VectorUtil.convertYawFromVectors(event.getPlayer().getLocation().toVector(), location.toVector()));
                location.setPitch(location.clone().setDirection(event.getPlayer().getLocation().clone().subtract(location.clone()).toVector()).getPitch());
            }
        } else {
            location = event.getPlayer().getLocation().clone();
        }

        if (entity instanceof Hologram) {
            Location playerLocation = event.getPlayer().getLocation();

            if (playerLocation.getWorld().equals(location.getWorld()) && location.distanceSquared(playerLocation) > 0.04) {
                location.setYaw(VectorUtil.convertYawFromVectors(playerLocation.toVector(), location.toVector()));
            } else {
                location.setYaw(playerLocation.getYaw());
            }

            location.setPitch(0.0f);
        }

        entity.updateLocation(location);
        entity.updateVisibility(EntityVisibility.VISIBLE);

        event.getPlayer().getInventory().setItemInHand(null);
        event.getPlayer().updateInventory();
    }

    @EventHandler(priority = EventPriority.NORMAL)
    private void onInventoryClickEvent(InventoryClickEvent event) {
        if (event.getAction().name().contains("DROP") && this.isMoveTool(event.getCurrentItem())) {
            event.setCancelled(true);
        }

    }

    @EventHandler(priority = EventPriority.NORMAL)
    private void onInventoryDragEvent(InventoryDragEvent event) {
        if (event.getCursor() == null || !this.isMoveTool(event.getCursor())) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.NORMAL)
    private void onPlayerDeathEvent(PlayerDeathEvent event) {
        event.getDrops().removeIf(this::isMoveTool);
    }

    @EventHandler(priority = EventPriority.NORMAL)
    private void onPlayerDropItem(PlayerDropItemEvent event) {
        if (!this.isMoveTool(event.getItemDrop().getItemStack())) {
            return;
        }

        event.setCancelled(true);

        Bukkit.getServer().getScheduler().runTaskLater(Kiban.getInstance(), () -> {

            if (!event.getPlayer().isOnline()) {
                return;
            }

            this.clearInventoryOfTool(event.getPlayer());
        }, 1L);

    }

    @EventHandler(priority = EventPriority.NORMAL)
    private void onPlayerQuitEvent(PlayerQuitEvent event) {
        this.clearInventoryOfTool(event.getPlayer());
    }

    private boolean isMoveTool(ItemStack item) {
        return item != null
                && item.getType() == Entity.MOVE_ITEM_TYPE
                && item.hasItemMeta()
                && (item.getItemMeta().hasDisplayName() && item.getItemMeta().hasLore())
                && ColorUtil.stripColor(item.getItemMeta().getDisplayName()).equals(Entity.MOVE_ITEM_NAME_PLAIN)
                && ColorUtil.stripColor(item.getItemMeta().getLore().get(0)).startsWith(Entity.MOVE_ITEM_LORE_KEY_PLAIN);
    }

    private void clearInventoryOfTool(Player player) {
        ItemStack[] contents = player.getInventory().getContents();

        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];

            if (this.isMoveTool(item)) {
                Entity entity = Kiban.getInstance().getModule(EntityModule.class).getEntityById(Integer.parseInt(ColorUtil.stripColor(item.getItemMeta().getLore().get(0)).replace(Entity.MOVE_ITEM_LORE_KEY_PLAIN, "")));

                if (entity == null) {
                    continue;
                }

                player.getInventory().setItem(i, null);
                player.getInventory().getContents()[i] = null;
                player.updateInventory();

                entity.updateVisibility(EntityVisibility.VISIBLE);
            }
        }
    }

}
