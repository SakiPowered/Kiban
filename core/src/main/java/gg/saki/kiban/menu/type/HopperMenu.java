package gg.saki.kiban.menu.type;

import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.button.Button;
import gg.saki.kiban.util.bukkit.ChatUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

import java.util.Map;

/**
 * @author ROH0N
 */
public abstract class HopperMenu extends Menu {

    public static final int[][] FANCY_SLOTS = {
            {2},
            {1, 3},
            {1, 2, 3},
            {0, 1, 3, 4},
            {0, 1, 2, 3, 4}
    };

    @Override
    public int getSize(Player player, Map<Integer, Button> buttons) {
        return 5;
    }

    @Override
    public int getMaxSize() {
        return 5;
    }

    @Override
    public Inventory createInventory(Player player, int size, String title) {
        return Bukkit.createInventory(player, InventoryType.HOPPER, ChatUtil.legacy(title));
    }
}
