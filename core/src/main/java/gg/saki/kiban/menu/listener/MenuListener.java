package gg.saki.kiban.menu.listener;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.menu.item.ItemEditorMenu;
import gg.saki.kiban.menu.item.button.ItemEditButton;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

/**
 * @author ROH0N
 */
public class MenuListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    private void onInventoryClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();

        Menu menu = Kiban.getInstance().getModule(MenuModule.class).getMenuById(player.getUniqueId());
        if (menu == null) {
            return;
        }

        if (event.getCurrentItem() != null && event.getCurrentItem().equals(Menu.BLANK_BUTTON_ITEM)) {
            event.setCancelled(true);
            return;
        }

        if (!(menu instanceof ItemEditorMenu)) {

            boolean inventoryMechanic = menu.isInventoryMechanicAllowed(player);

            if (event.getClickedInventory() == player.getInventory() && (!inventoryMechanic || event.getClick() == ClickType.DOUBLE_CLICK)) {
                event.setCancelled(true);
                return;
            }

            boolean shiftInserting = event.getSlot() != event.getRawSlot() && (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT);
            boolean normalInserting = event.getCursor() != null && event.getCursor().getType() != Material.AIR && (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.MIDDLE) && event.getClickedInventory() == event.getView().getTopInventory();

            if (shiftInserting || normalInserting) {

                if (shiftInserting) {
                    event.setCancelled(true);
                    return;
                }

                ItemStack item = event.getCursor();

                if (item != null && menu.isAllowedToInsertItem(player, event.getRawSlot(), item, shiftInserting)) {
                    return;
                }

                event.setCancelled(true);
                return;
            }

        }

        Button button = menu.getButton(event.getRawSlot());

        if (button == null) {

            if (menu instanceof ItemEditorMenu) {

                if (event.getClick() == ClickType.UNKNOWN) {
                    return;
                }

                if (!((ItemEditorMenu<?>) menu).isEditing()) {
                    event.setCancelled(true);
                    return;
                }

                ((ItemEditorMenu<?>) menu).handleItems(player, event);
                return;
            }

            return;
        }

        button.onClick(player, event);

        if (event.getWhoClicked().getOpenInventory() != event.getView()) {
            event.setCancelled(true);
            return;
        }

        if (!(button instanceof ItemEditButton) && (!menu.isAutoRefresh() || button.isRefreshDominant()) && button.isRefresh(player)) {
            menu.update(player);
        }

        if (button.isAllowedToInteract(player)) {

            if (menu instanceof ItemEditorMenu) {

                if (event.getClick() == ClickType.UNKNOWN) {
                    return;
                }

                if (!((ItemEditorMenu<?>) menu).isEditing()) {
                    event.setCancelled(true);
                    return;
                }

                ((ItemEditorMenu<?>) menu).handleItems(player, event);
                return;
            }
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onInventoryClose(InventoryCloseEvent event) {

        if (!(event.getPlayer() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getPlayer();

        MenuModule module = Kiban.getInstance().getModule(MenuModule.class);
        Menu menu = module.getMenuById(player.getUniqueId());
        if (menu == null) {
            return;
        }

        if (menu.isReopening()) {
            return;
        }

        module.removeMenu(player.getUniqueId());
        menu.setClosed(true);

        if (menu instanceof ItemEditorMenu) {
            ((ItemEditorMenu<?>) menu).removeViewer(player);
        }

        Bukkit.getServer().getScheduler().runTaskLater(Kiban.getInstance(), new Runnable() {
            @Override
            public void run() {

                if (player.getOpenInventory() != null && player.getOpenInventory().getType() == InventoryType.CHEST) {
                    return;
                }

                menu.onClose(player);
            }
        }, 2L);

    }
}
