package gg.saki.kiban.menu.item.listener;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.item.ItemEditorMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryDragEvent;

/**
 * @author ROH0N
 */
public class ItemMenuListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    private void onInventoryDrag(InventoryDragEvent event) {

        if (!(event.getView().getPlayer() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getView().getPlayer();
        Menu menu = Kiban.getInstance().getModule(MenuModule.class).getMenuById(player.getUniqueId());

        if (menu == null || !(menu instanceof ItemEditorMenu)) {
            return;
        }

        ItemEditorMenu<?> itemEditorMenu = (ItemEditorMenu<?>) menu;

        if (event.getInventory() != itemEditorMenu.getInventory()) {
            return;
        }

        event.getNewItems().forEach((slot, item) -> {

            if (slot > (itemEditorMenu.getSize() + 8)) {
                return;
            }

            itemEditorMenu.addItem(slot, item, event);
        });
    }

}
