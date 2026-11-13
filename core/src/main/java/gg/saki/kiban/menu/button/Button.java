package gg.saki.kiban.menu.button;

import gg.saki.kiban.Kiban;
import gg.saki.kiban.menu.Menu;
import gg.saki.kiban.menu.MenuModule;
import gg.saki.kiban.menu.button.type.ItemButton;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

/**
 * @author ROH0N
 */
public abstract class Button {

    final String id = this.getClass().getSimpleName();

    public void onClick(Player player, InventoryClickEvent event) {
    }

    public boolean isRefresh(Player player) {
        return false;
    }

    public boolean isAllowedToInteract(Player player) {
        return false;
    }

    public abstract ItemStack getItem(Player player);

    public static final String BAR = "<gray><st>" + StringUtils.repeat(" ", 38) + "</st></gray>";
    public static final Button EMPTY = new ItemButton(new ItemStack(Material.AIR));

    public void onRefresh() {
    }

    public boolean isRefreshDominant() {
        return false;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Button && Objects.equals(((Button) other).id, this.id);
    }

    public void queueUpdate(Player player) {
        Menu menu = Kiban.getInstance().getModule(MenuModule.class).getMenuById(player.getUniqueId());

        if (menu != null) {
            menu.setRequiresUpdate(true);
        }
    }

}
